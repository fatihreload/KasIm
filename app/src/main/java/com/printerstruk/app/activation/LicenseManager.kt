package com.printerstruk.app.activation

import android.content.Context
import android.provider.Settings
import android.util.Base64
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.security.KeyFactory
import java.security.Signature
import java.security.spec.X509EncodedKeySpec

object LicenseManager {
    private const val PREFS = "kasir_pintar_license"
    private const val KEY_ACTIVATED = "activated_license"
    private const val KEY_TRIAL_STARTED = "server_trial_started"
    private const val KEY_TRIAL_EXPIRES_AT = "server_trial_expires_at"
    private const val API_BASE = "https://kasim-license-api.alfatih120114.workers.dev"
    const val TRIAL_DURATION_MS = 3L * 24L * 60L * 60L * 1000L

    data class TrialResult(
        val success: Boolean,
        val allowed: Boolean,
        val newTrial: Boolean = false,
        val remainingSeconds: Long = 0L,
        val message: String = ""
    )

    private const val PUBLIC_KEY = "MIIBIjANBgkqhkiG9w0BAQEFAAOCAQ8AMIIBCgKCAQEAuLbjFWWWZBgPx+5+NsM06Ut4DLu7rRcsYQr7YwElwKuUbCcZK/AKoDDCpy5D/hTGgq0jZTOZeWJfLkmhCIJtEupGXR6LbRsRZx9cCd8ZBTqybw3W3wGtO1Pi1u1jAgUMnjFNThZeZqqT96b3smXH7t/1cXZOGwaiHMZ3DWeOfkagoqv1laLZsrIrEMhr+1oJczXRPGSxT8Jc6HQkaKRvlJZ2OoiWIHCo2FgzMejh2UJaZ7iekjEz7dy2eO/9I7Zzjt/Z1hKidINlpn75w6rkXS464hNEeZSa2gatHnT3/pNhELS3KrbsOsvDSUfLDb1bBSzHZXjkUeXEyYjL2qBR9QIDAQAB"

    fun deviceId(context: Context): String {
        val raw = Settings.Secure.getString(context.contentResolver, Settings.Secure.ANDROID_ID) ?: "unknown"
        return raw.uppercase().chunked(4).joinToString("-")
    }

    private val EDITIONS = listOf("com.printerstruk.app", "com.printerstruk.app.lite")

    fun storedCode(context: Context): String? =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString(KEY_ACTIVATED, null)

    /** Ambil aktivasi dari edisi lain (jika terpasang). Kode tetap diverifikasi tanda tangannya. */
    fun syncFromOtherEdition(context: Context): Boolean {
        if (isActivated(context)) return true
        for (pkg in EDITIONS.filter { it != context.packageName }) {
            val code = runCatching {
                context.contentResolver
                    .call(android.net.Uri.parse("content://$pkg.license"), "getLicense", null, null)
                    ?.getString("code")
            }.getOrNull() ?: continue
            if (activate(context, code)) return true
        }
        return false
    }

    fun isActivated(context: Context): Boolean {
        val stored = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getString(KEY_ACTIVATED, null) ?: return false
        return verify(stored, deviceId(context))
    }

    private fun saveServerTrial(context: Context, remainingSeconds: Long) {
        val expiry = System.currentTimeMillis() + remainingSeconds.coerceAtLeast(0L) * 1000L
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
            .putBoolean(KEY_TRIAL_STARTED, true)
            .putLong(KEY_TRIAL_EXPIRES_AT, expiry)
            .apply()
    }

    suspend fun startTrialOnline(context: Context): TrialResult = requestTrial(context, "/trial/start")

    suspend fun refreshTrialStatus(context: Context): TrialResult = requestTrial(context, "/trial/status")

    private suspend fun requestTrial(context: Context, endpoint: String): TrialResult =
        withContext(Dispatchers.IO) {
            var connection: HttpURLConnection? = null
            try {
                val body = JSONObject().put("deviceId", deviceId(context)).toString()
                connection = (URL(API_BASE + endpoint).openConnection() as HttpURLConnection).apply {
                    requestMethod = "POST"
                    connectTimeout = 15000
                    readTimeout = 15000
                    doOutput = true
                    setRequestProperty("Content-Type", "application/json; charset=utf-8")
                }
                connection.outputStream.use { it.write(body.toByteArray(Charsets.UTF_8)) }
                val code = connection.responseCode
                val stream = if (code in 200..299) connection.inputStream else connection.errorStream
                val responseText = stream?.bufferedReader()?.use { it.readText() } ?: ""
                val json = JSONObject(responseText)
                val success = json.optBoolean("success", false)
                val allowed = json.optBoolean("allowed", false)
                val remaining = json.optLong("remainingSeconds", 0L).coerceAtLeast(0L)
                val result = TrialResult(
                    success = success,
                    allowed = allowed,
                    newTrial = json.optBoolean("newTrial", false),
                    remainingSeconds = remaining,
                    message = json.optString("message", "")
                )
                if (success && allowed && remaining > 0L) {
                    saveServerTrial(context, remaining)
                } else if (endpoint == "/trial/status" && success) {
                    context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
                        .putBoolean(KEY_TRIAL_STARTED, true)
                        .putLong(KEY_TRIAL_EXPIRES_AT, 0L)
                        .apply()
                }
                result
            } catch (e: Exception) {
                TrialResult(success = false, allowed = isTrialActive(context), remainingSeconds = remainingSeconds(context), message = e.message ?: "Tidak dapat menghubungi server.")
            } finally {
                connection?.disconnect()
            }
        }

    fun hasStartedTrial(context: Context): Boolean =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getBoolean(KEY_TRIAL_STARTED, false)

    fun remainingSeconds(context: Context): Long {
        val expiry = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getLong(KEY_TRIAL_EXPIRES_AT, 0L)
        return ((expiry - System.currentTimeMillis()) / 1000L).coerceAtLeast(0L)
    }

    fun isTrialActive(context: Context): Boolean =
        hasStartedTrial(context) && remainingSeconds(context) > 0L

    fun hasAccess(context: Context): Boolean = isActivated(context) || isTrialActive(context)

    fun activate(context: Context, code: String): Boolean {
        val normalized = code.trim().replace("\\s".toRegex(), "")
        if (!verify(normalized, deviceId(context))) return false
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit().putString(KEY_ACTIVATED, normalized).apply()
        return true
    }

    private fun verify(code: String, expectedDevice: String): Boolean {
        return try {
            val parts = code.split(".")
            if (parts.size != 2) return false
            val payloadBytes = Base64.decode(parts[0], Base64.URL_SAFE or Base64.NO_WRAP or Base64.NO_PADDING)
            val payload = String(payloadBytes, Charsets.UTF_8)
            val fields = payload.split("|")
            if (fields.size != 3 || fields[0] != expectedDevice || fields[1] != "LIFETIME") return false
            val keyBytes = Base64.decode(PUBLIC_KEY, Base64.DEFAULT)
            val key = KeyFactory.getInstance("RSA").generatePublic(X509EncodedKeySpec(keyBytes))
            val verifier = Signature.getInstance("SHA256withRSA")
            verifier.initVerify(key)
            verifier.update(payloadBytes)
            verifier.verify(Base64.decode(parts[1], Base64.URL_SAFE or Base64.NO_WRAP or Base64.NO_PADDING))
        } catch (_: Exception) {
            false
        }
    }
}
