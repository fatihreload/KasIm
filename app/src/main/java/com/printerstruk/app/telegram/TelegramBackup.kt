package com.printerstruk.app.telegram

import android.content.Context
import android.os.Handler
import android.os.Looper
import androidx.work.BackoffPolicy
import androidx.work.Constraints
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.ListenableWorker
import androidx.work.NetworkType
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.Worker
import androidx.work.WorkerParameters
import com.printerstruk.app.Prefs
import com.printerstruk.app.management.LocalBackup
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicBoolean

/**
 * Backup data toko ke Telegram pemilik: file ZIP yang sama dengan "Download backup",
 * dikirim sebagai dokumen lewat bot yang sudah terhubung di menu Telegram.
 * Data di aplikasi TIDAK dihapus atau diubah; yang dikirim hanya salinan.
 */
object TelegramBackup {

    /** Batas unggah Bot API Telegram adalah 50 MB; disisakan sedikit ruang. */
    private const val MAX_UPLOAD_BYTES = 49L * 1024 * 1024
    private const val WORK_NAME = "kasim_telegram_backup"
    private const val OVERDUE_MS = 26L * 60 * 60 * 1000
    private const val MIN_RETRY_GAP_MS = 30L * 60 * 1000

    data class Outcome(val ok: Boolean, val message: String, val retry: Boolean = false)

    private val running = AtomicBoolean(false)

    /** Membuat dan mengirim backup. Blocking: jangan dipanggil dari thread utama. */
    fun send(context: Context): Outcome {
        val app = context.applicationContext
        val settings = TelegramSettings(app)
        if (!settings.isConnected) {
            return Outcome(false, "Telegram belum terhubung. Hubungkan dulu di menu Telegram.")
        }
        if (!running.compareAndSet(false, true)) return Outcome(false, "Backup sedang berjalan.")
        val stamp = SimpleDateFormat("yyyyMMdd-HHmm", Locale.US).format(Date())
        val zip = File(app.cacheDir, "KasIm-Backup-$stamp.zip")
        settings.lastBackupAttemptAt = System.currentTimeMillis()
        try {
            var withMedia = true
            LocalBackup.exportToFile(app, zip, includeMedia = true)
            if (zip.length() > MAX_UPLOAD_BYTES) {
                // Terlalu besar untuk Telegram: kirim tanpa foto (data transaksi, produk, stok tetap lengkap).
                withMedia = false
                LocalBackup.exportToFile(app, zip, includeMedia = false)
            }
            if (zip.length() > MAX_UPLOAD_BYTES) {
                return fail(settings, "Backup terlalu besar untuk Telegram (maks. 50 MB), bahkan tanpa foto.")
            }
            val size = zip.length()
            val store = runCatching { Prefs(app).storeName.trim() }.getOrDefault("").ifBlank { "Toko" }
            val whenText = SimpleDateFormat("d MMM yyyy HH:mm", Locale("id", "ID")).format(Date())
            val caption = buildString {
                append("Backup KasIm - ").append(store).append('\n')
                append(whenText).append(" - ").append(formatSize(size))
                if (!withMedia) append("\nTanpa foto (ukuran penuh melebihi batas Telegram)")
            }
            TelegramApi.sendDocument(settings.token, settings.chatId, zip, caption)
            settings.lastBackupAt = System.currentTimeMillis()
            settings.lastBackupError = null
            val note = if (withMedia) "" else ", tanpa foto"
            return Outcome(true, "Backup terkirim ke Telegram (${formatSize(size)}$note).")
        } catch (e: TelegramException) {
            val retry = e.kind == TelegramException.Kind.NETWORK || e.kind == TelegramException.Kind.RATE_LIMIT
            return fail(settings, e.message ?: "Gagal mengirim backup.", retry)
        } catch (e: Exception) {
            return fail(settings, "Gagal membuat backup: ${e.message}")
        } finally {
            zip.delete()
            running.set(false)
        }
    }

    private fun fail(settings: TelegramSettings, message: String, retry: Boolean = false): Outcome {
        settings.lastBackupError = message
        return Outcome(false, message, retry)
    }

    /** Menjalankan [send] di thread latar, lalu melaporkan hasilnya di thread utama. */
    fun sendAsync(context: Context, onDone: (Outcome) -> Unit = {}) {
        val app = context.applicationContext
        Thread({
            val result = send(app)
            Handler(Looper.getMainLooper()).post { onDone(result) }
        }, "kasim-telegram-backup").start()
    }

    /** Menjadwalkan backup tiap 24 jam (hanya jalan saat ada internet). */
    fun schedule(context: Context, replace: Boolean = false) {
        val request = PeriodicWorkRequestBuilder<TelegramBackupWorker>(24, TimeUnit.HOURS)
            .setConstraints(Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED).build())
            .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 15, TimeUnit.MINUTES)
            .build()
        WorkManager.getInstance(context.applicationContext).enqueueUniquePeriodicWork(
            WORK_NAME,
            if (replace) ExistingPeriodicWorkPolicy.UPDATE else ExistingPeriodicWorkPolicy.KEEP,
            request
        )
    }

    fun cancel(context: Context) {
        WorkManager.getInstance(context.applicationContext).cancelUniqueWork(WORK_NAME)
    }

    /**
     * Dipanggil saat aplikasi dibuka: memastikan jadwal aktif, dan mengirim backup segera
     * bila sudah lebih dari sehari tidak terkirim (misalnya HP sempat mati/hemat daya).
     */
    fun onAppResumed(context: Context) {
        val app = context.applicationContext
        val settings = TelegramSettings(app)
        if (!settings.autoBackup || !settings.isConnected) return
        schedule(app)
        val now = System.currentTimeMillis()
        val overdue = now - settings.lastBackupAt > OVERDUE_MS
        val recentlyTried = now - settings.lastBackupAttemptAt < MIN_RETRY_GAP_MS
        if (overdue && !recentlyTried) sendAsync(app)
    }

    private fun formatSize(bytes: Long): String {
        val mb = bytes / (1024.0 * 1024.0)
        return if (mb >= 1.0) String.format(Locale("id", "ID"), "%.1f MB", mb)
        else String.format(Locale("id", "ID"), "%d KB", (bytes / 1024).coerceAtLeast(1))
    }
}

/** Pekerjaan latar harian yang mengirim backup ke Telegram. */
class TelegramBackupWorker(context: Context, params: WorkerParameters) : Worker(context, params) {
    override fun doWork(): ListenableWorker.Result {
        val settings = TelegramSettings(applicationContext)
        if (!settings.autoBackup || !settings.isConnected) return ListenableWorker.Result.success()
        val outcome = TelegramBackup.send(applicationContext)
        return if (!outcome.ok && outcome.retry) ListenableWorker.Result.retry() else ListenableWorker.Result.success()
    }
}
