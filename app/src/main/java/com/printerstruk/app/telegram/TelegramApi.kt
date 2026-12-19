package com.printerstruk.app.telegram

import org.json.JSONObject
import java.io.File
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

class TelegramException(
    message: String,
    val kind: Kind,
    val retryAfterSec: Int = 0,
    val migrateToChatId: String? = null
) : Exception(message) {
    enum class Kind { NETWORK, RATE_LIMIT, BAD_TOKEN, CHAT, BAD_MESSAGE, OTHER }
}

/** Pemanggilan Bot API Telegram (https://core.telegram.org/bots/api). Jangan dipanggil dari thread utama. */
object TelegramApi {

    data class Chat(val id: String, val name: String, val type: String)

    private const val CONNECT_TIMEOUT_MS = 15_000
    private const val READ_TIMEOUT_MS = 20_000
    private const val UPLOAD_READ_TIMEOUT_MS = 120_000

    /** Mengecek token; mengembalikan username bot. */
    fun getMe(token: String): String {
        val result = call(token, "getMe", emptyMap()).optJSONObject("result")
        return result?.optString("username").orEmpty()
    }

    /** Chat terakhir yang mengirim pesan ke bot (akun pribadi atau grup). */
    fun findLatestChat(token: String): Chat? {
        val updates = call(token, "getUpdates", mapOf("limit" to "100", "timeout" to "0")).optJSONArray("result")
            ?: return null
        for (i in updates.length() - 1 downTo 0) {
            val update = updates.optJSONObject(i) ?: continue
            val key = listOf("message", "edited_message", "channel_post", "my_chat_member", "chat_member")
                .firstOrNull { update.has(it) } ?: continue
            val holder = update.optJSONObject(key) ?: continue
            if (key == "my_chat_member") {
                val status = holder.optJSONObject("new_chat_member")?.optString("status").orEmpty()
                if (status == "left" || status == "kicked") continue  // bot sudah dikeluarkan dari chat ini
            }
            val chat = holder.optJSONObject("chat") ?: continue
            if (!chat.has("id")) continue
            val id = chat.get("id").toString()
            val person = listOf(chat.optString("first_name"), chat.optString("last_name"))
                .filter { it.isNotBlank() }.joinToString(" ")
            val name = chat.optString("title").ifBlank { person }.ifBlank { chat.optString("username") }.ifBlank { id }
            return Chat(id, name, chat.optString("type"))
        }
        return null
    }

    fun sendMessage(token: String, chatId: String, text: String, html: Boolean) {
        val params = mutableMapOf(
            "chat_id" to chatId,
            "text" to text,
            "disable_web_page_preview" to "true"
        )
        if (html) params["parse_mode"] = "HTML"
        call(token, "sendMessage", params)
    }

    /** Mengirim satu file (ZIP backup) sebagai dokumen. Diunggah bertahap agar tidak memenuhi memori. */
    fun sendDocument(token: String, chatId: String, file: File, caption: String) {
        if (!TelegramFormat.isValidToken(token)) {
            throw TelegramException("Format token bot salah. Salin ulang token dari @BotFather.", TelegramException.Kind.BAD_TOKEN)
        }
        val boundary = "----KasIm" + System.currentTimeMillis()
        val crlf = "\r\n"
        val code: Int
        val text: String
        var conn: HttpURLConnection? = null
        try {
            conn = URL("https://api.telegram.org/bot${token.trim()}/sendDocument").openConnection() as HttpURLConnection
            conn.connectTimeout = CONNECT_TIMEOUT_MS
            conn.readTimeout = UPLOAD_READ_TIMEOUT_MS
            conn.requestMethod = "POST"
            conn.doOutput = true
            conn.setChunkedStreamingMode(64 * 1024)
            conn.setRequestProperty("Content-Type", "multipart/form-data; boundary=$boundary")
            conn.outputStream.use { out ->
                fun field(name: String, value: String) {
                    out.write(("--$boundary${crlf}Content-Disposition: form-data; name=\"$name\"$crlf$crlf").toByteArray(Charsets.UTF_8))
                    out.write(value.toByteArray(Charsets.UTF_8))
                    out.write(crlf.toByteArray(Charsets.UTF_8))
                }
                field("chat_id", chatId)
                if (caption.isNotBlank()) field("caption", caption)
                out.write(
                    ("--$boundary${crlf}Content-Disposition: form-data; name=\"document\"; filename=\"${file.name}\"$crlf" +
                        "Content-Type: application/zip$crlf$crlf").toByteArray(Charsets.UTF_8)
                )
                file.inputStream().buffered().use { it.copyTo(out) }
                out.write("$crlf--$boundary--$crlf".toByteArray(Charsets.UTF_8))
            }
            code = conn.responseCode
            val stream = if (code in 200..299) conn.inputStream else conn.errorStream
            text = stream?.bufferedReader(Charsets.UTF_8)?.use { it.readText() }.orEmpty()
        } catch (e: IOException) {
            throw TelegramException("tidak ada internet atau server Telegram tidak terjangkau", TelegramException.Kind.NETWORK)
        } finally {
            conn?.disconnect()
        }
        parseResult(code, text)
    }

    private fun encode(s: String): String = URLEncoder.encode(s, "UTF-8")

    private fun call(token: String, method: String, params: Map<String, String>): JSONObject {
        if (!TelegramFormat.isValidToken(token)) {
            throw TelegramException("Format token bot salah. Salin ulang token dari @BotFather.", TelegramException.Kind.BAD_TOKEN)
        }
        val body = params.entries.joinToString("&") { "${encode(it.key)}=${encode(it.value)}" }
        val code: Int
        val text: String
        var conn: HttpURLConnection? = null
        try {
            conn = URL("https://api.telegram.org/bot${token.trim()}/$method").openConnection() as HttpURLConnection
            conn.connectTimeout = CONNECT_TIMEOUT_MS
            conn.readTimeout = READ_TIMEOUT_MS
            conn.requestMethod = "POST"
            conn.doOutput = true
            conn.setRequestProperty("Content-Type", "application/x-www-form-urlencoded; charset=UTF-8")
            conn.outputStream.use { it.write(body.toByteArray(Charsets.UTF_8)) }
            code = conn.responseCode
            val stream = if (code in 200..299) conn.inputStream else conn.errorStream
            text = stream?.bufferedReader(Charsets.UTF_8)?.use { it.readText() }.orEmpty()
        } catch (e: IOException) {
            throw TelegramException("tidak ada internet atau server Telegram tidak terjangkau", TelegramException.Kind.NETWORK)
        } finally {
            conn?.disconnect()
        }

        return parseResult(code, text)
    }

    private fun parseResult(code: Int, text: String): JSONObject {
        val json = try {
            JSONObject(text)
        } catch (e: Exception) {
            if (code >= 500 || code == 0) {
                throw TelegramException("server Telegram sedang bermasalah ($code)", TelegramException.Kind.NETWORK)
            }
            throw TelegramException("Jawaban Telegram tidak dikenali ($code).", TelegramException.Kind.OTHER)
        }
        if (json.optBoolean("ok", false)) return json

        val description = json.optString("description")
        val parameters = json.optJSONObject("parameters")
        val lower = description.lowercase()
        throw when {
            parameters != null && parameters.has("migrate_to_chat_id") -> TelegramException(
                "Grup berubah menjadi supergrup.", TelegramException.Kind.CHAT,
                migrateToChatId = parameters.get("migrate_to_chat_id").toString()
            )
            code == 429 -> TelegramException(
                "Terlalu banyak pesan, menunggu sebentar.", TelegramException.Kind.RATE_LIMIT,
                retryAfterSec = parameters?.optInt("retry_after", 5) ?: 5
            )
            code == 401 || code == 404 -> TelegramException(
                "Token bot salah atau sudah diganti. Salin ulang token dari @BotFather.", TelegramException.Kind.BAD_TOKEN
            )
            code == 403 -> TelegramException(
                "Bot diblokir atau dikeluarkan dari grup. Buka bot di Telegram, tekan Start, lalu tekan Hubungkan lagi.",
                TelegramException.Kind.CHAT
            )
            "chat not found" in lower -> TelegramException(
                "Chat Telegram tidak ditemukan. Kirim /start ke bot, lalu tekan Hubungkan lagi.", TelegramException.Kind.CHAT
            )
            code == 400 -> TelegramException("Pesan ditolak Telegram: $description", TelegramException.Kind.BAD_MESSAGE)
            code >= 500 -> TelegramException("server Telegram sedang bermasalah ($code)", TelegramException.Kind.NETWORK)
            else -> TelegramException("Telegram: $description ($code)", TelegramException.Kind.OTHER)
        }
    }
}
