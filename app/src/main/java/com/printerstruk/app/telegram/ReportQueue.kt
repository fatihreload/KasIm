package com.printerstruk.app.telegram

import java.io.File

data class QueuedReport(val id: Long, val time: Long, val text: String)

/** Format file antrean: satu laporan per baris, isi teks di-escape agar tidak mengandung TAB / baris baru. */
object QueueCodec {

    const val HEADER = "#kasirpintar-antrean-telegram v1"

    fun escape(s: String): String = buildString(s.length + 8) {
        for (c in s) when (c) {
            '\\' -> append("\\\\")
            '\n' -> append("\\n")
            '\r' -> append("\\r")
            '\t' -> append("\\t")
            else -> append(c)
        }
    }

    fun unescape(s: String): String = buildString(s.length) {
        var i = 0
        while (i < s.length) {
            val c = s[i]
            if (c == '\\' && i + 1 < s.length) {
                when (s[i + 1]) {
                    'n' -> append('\n')
                    'r' -> append('\r')
                    't' -> append('\t')
                    '\\' -> append('\\')
                    else -> { append(c); append(s[i + 1]) }
                }
                i += 2
            } else {
                append(c)
                i++
            }
        }
    }

    fun encode(r: QueuedReport): String = "${r.id}\t${r.time}\t${escape(r.text)}\n"

    fun decode(text: String): List<QueuedReport> = text.lineSequence().mapNotNull { line ->
        if (line.isBlank() || line.startsWith("#")) return@mapNotNull null
        val parts = line.split('\t', limit = 3)
        if (parts.size < 3) return@mapNotNull null
        val id = parts[0].toLongOrNull() ?: return@mapNotNull null
        val time = parts[1].toLongOrNull() ?: return@mapNotNull null
        QueuedReport(id, time, unescape(parts[2]))
    }.toList()
}

/**
 * Antrean laporan yang belum terkirim ke Telegram, disimpan di file agar tidak hilang
 * walaupun aplikasi ditutup atau HP dimatikan. Panggil dari thread latar.
 */
class ReportQueue(private val file: File) {

    private var cache: MutableList<QueuedReport>? = null

    @Synchronized
    fun all(): List<QueuedReport> = loaded().toList()

    @Synchronized
    fun size(): Int = loaded().size

    @Synchronized
    fun add(text: String, now: Long = System.currentTimeMillis()): QueuedReport {
        val list = loaded()
        val maxId = list.maxOfOrNull { it.id } ?: 0L
        val report = QueuedReport(if (now > maxId) now else maxId + 1, now, text)
        list.add(report)
        // Batas agar file tidak membesar tanpa akhir bila Telegram lama tidak tersambung.
        while (list.size > MAX_SIZE) list.removeAt(0)
        write(list)
        return report
    }

    @Synchronized
    fun remove(ids: Set<Long>) {
        val list = loaded()
        if (list.removeAll { it.id in ids }) write(list)
    }

    @Synchronized
    fun clear() {
        val list = loaded()
        list.clear()
        write(list)
    }

    private fun loaded(): MutableList<QueuedReport> {
        cache?.let { return it }
        val list = try {
            if (file.exists()) QueueCodec.decode(file.readText(Charsets.UTF_8)).toMutableList() else mutableListOf()
        } catch (e: Exception) {
            mutableListOf()
        }
        cache = list
        return list
    }

    private fun write(list: List<QueuedReport>) {
        val tmp = File(file.parentFile, file.name + ".tmp")
        val text = buildString {
            append(QueueCodec.HEADER).append('\n')
            list.forEach { append(QueueCodec.encode(it)) }
        }
        try {
            tmp.writeText(text, Charsets.UTF_8)
            if (!tmp.renameTo(file)) {
                file.writeText(text, Charsets.UTF_8)
                tmp.delete()
            }
        } catch (e: Exception) {
            cache = null
            throw e
        }
    }

    companion object {
        const val MAX_SIZE = 3000
    }
}
