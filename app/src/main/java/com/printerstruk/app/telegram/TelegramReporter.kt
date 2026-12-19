package com.printerstruk.app.telegram

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.os.Handler
import android.os.Looper
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.io.File

/** Pengaturan laporan Telegram. */
class TelegramSettings(context: Context) {

    private val sp = context.getSharedPreferences("telegram", Context.MODE_PRIVATE)

    var enabled: Boolean
        get() = sp.getBoolean("enabled", false)
        set(value) { sp.edit().putBoolean("enabled", value).commit() }

    var mode: TelegramMode
        get() = if (sp.getString("mode", "") == TelegramMode.OFFLINE.name) TelegramMode.OFFLINE else TelegramMode.ONLINE
        set(value) { sp.edit().putString("mode", value.name).commit() }

    var token: String
        get() = sp.getString("token", "") ?: ""
        set(value) { sp.edit().putString("token", value.trim()).apply() }

    var chatId: String
        get() = sp.getString("chat_id", "") ?: ""
        set(value) { sp.edit().putString("chat_id", value).apply() }

    var chatName: String
        get() = sp.getString("chat_name", "") ?: ""
        set(value) { sp.edit().putString("chat_name", value).apply() }

    var botName: String
        get() = sp.getString("bot_name", "") ?: ""
        set(value) { sp.edit().putString("bot_name", value).apply() }

    var showProfit: Boolean
        get() = sp.getBoolean("show_profit", true)
        set(value) { sp.edit().putBoolean("show_profit", value).apply() }

    var lastError: String?
        get() = sp.getString("last_error", null)
        set(value) { sp.edit().putString("last_error", value).apply() }

    var lastSentAt: Long
        get() = sp.getLong("last_sent_at", 0L)
        set(value) { sp.edit().putLong("last_sent_at", value).apply() }

    /** Backup otomatis harian ke Telegram. */
    var autoBackup: Boolean
        get() = sp.getBoolean("auto_backup", false)
        set(value) { sp.edit().putBoolean("auto_backup", value).commit() }

    var lastBackupAt: Long
        get() = sp.getLong("last_backup_at", 0L)
        set(value) { sp.edit().putLong("last_backup_at", value).apply() }

    var lastBackupAttemptAt: Long
        get() = sp.getLong("last_backup_attempt_at", 0L)
        set(value) { sp.edit().putLong("last_backup_attempt_at", value).apply() }

    var lastBackupError: String?
        get() = sp.getString("last_backup_error", null)
        set(value) { sp.edit().putString("last_backup_error", value).apply() }

    val isConnected: Boolean get() = token.isNotBlank() && chatId.isNotBlank()
}

/**
 * Mengirim laporan ke Telegram.
 * Semua laporan masuk antrean (file) dulu, jadi tidak ada yang hilang bila internet putus.
 * - Mode Online: antrean langsung dikirim, dan dicoba lagi otomatis saat internet tersambung.
 * - Mode Offline: laporan hanya disimpan; dikirim saat kembali ke mode Online atau saat "Kirim sekarang".
 */
object TelegramReporter {

    private const val FIRST_RETRY_MS = 30_000L
    private const val MAX_RETRY_MS = 10 * 60_000L

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val mutex = Mutex()
    private val mainHandler = Handler(Looper.getMainLooper())

    @Volatile private var initialized = false
    private lateinit var settings: TelegramSettings
    private lateinit var queue: ReportQueue
    private var retryJob: Job? = null
    @Volatile private var retryDelayMs = FIRST_RETRY_MS

    /** Jumlah laporan yang belum terkirim. */
    @Volatile var pending: Int = 0
        private set

    /** Dipanggil (di thread utama) setiap status berubah, untuk memperbarui tampilan. */
    @Volatile var onChanged: (() -> Unit)? = null

    @Synchronized
    fun init(context: Context) {
        if (initialized) return
        val app = context.applicationContext
        settings = TelegramSettings(app)
        queue = ReportQueue(File(app.filesDir, "telegram_queue.txt"))
        initialized = true
        registerNetworkCallback(app)
        scope.launch {
            pending = safeSize()
            notifyChanged()
            flush(force = false)
        }
    }

    fun settings(): TelegramSettings = settings

    /** Menambahkan laporan ke antrean. [sendNow] = kirim sekarang walaupun mode Offline. */
    fun report(text: String, sendNow: Boolean = false) {
        if (!initialized || !settings.enabled) return
        val readableText = TelegramFormat.wrapLongLines(text)
        scope.launch {
            if (enqueue(readableText)) flush(force = sendNow)
        }
    }

    /** Tombol "Kirim sekarang". */
    fun sendPending() {
        if (!initialized) return
        retryDelayMs = FIRST_RETRY_MS
        scope.launch { flush(force = true) }
    }

    /** Dipanggil saat aplikasi dibuka kembali. */
    fun onAppResumed() {
        if (!initialized || !settings.enabled || settings.mode != TelegramMode.ONLINE) return
        scope.launch { if (safeSize() > 0) flush(force = false) }
    }

    /** Pindah mode. [notice] dikirim ke Telegram agar pemilik tahu. */
    fun setMode(mode: TelegramMode, notice: String) {
        if (!initialized) return
        settings.mode = mode
        notifyChanged()
        val readableNotice = TelegramFormat.wrapLongLines(notice)
        scope.launch {
            if (settings.enabled && enqueue(readableNotice)) {
                // Pemberitahuan pindah mode langsung dicoba dikirim (bila ada internet).
                flush(force = true)
            }
        }
    }

    /** Aktif / nonaktif (dipanggil setelah PIN pemilik benar). */
    fun setEnabled(enabled: Boolean, notice: String) {
        if (!initialized) return
        if (enabled) {
            settings.enabled = true
            settings.lastError = null
            notifyChanged()
            val readableNotice = TelegramFormat.wrapLongLines(notice)
            scope.launch { if (enqueue(readableNotice)) flush(force = true) }
        } else {
            val wasEnabled = settings.enabled
            settings.enabled = false
            retryJob?.cancel()
            notifyChanged()
            if (wasEnabled) {
                // Pemberitahuan terakhir tetap dikirim walaupun laporan sudah dinonaktifkan.
                val readableNotice = TelegramFormat.wrapLongLines(notice)
                scope.launch { if (enqueue(readableNotice)) flush(force = true, ignoreEnabled = true) }
            }
        }
    }

    /** Pesan tes langsung (tanpa antrean). Melempar [TelegramException] bila gagal. */
    fun sendTest(token: String, chatId: String, text: String) {
        TelegramApi.sendMessage(token, chatId, TelegramFormat.wrapLongLines(text), html = true)
    }

    private fun safeSize(): Int = try { queue.size() } catch (e: Exception) { 0 }

    private fun enqueue(text: String): Boolean = try {
        queue.add(text)
        pending = safeSize()
        notifyChanged()
        true
    } catch (e: Exception) {
        settings.lastError = "Laporan gagal disimpan: ${e.message}"
        notifyChanged()
        false
    }

    private suspend fun flush(force: Boolean, ignoreEnabled: Boolean = false) {
        mutex.withLock {
            if (!ignoreEnabled && !settings.enabled) return
            if (!force && settings.mode == TelegramMode.OFFLINE) return
            val token = settings.token
            if (token.isBlank() || settings.chatId.isBlank()) {
                if (safeSize() > 0) {
                    settings.lastError = "Telegram belum terhubung. Buka Pengaturan Telegram."
                    notifyChanged()
                }
                return
            }
            while (true) {
                val all = try { queue.all() } catch (e: Exception) { emptyList() }
                if (all.isEmpty()) break
                val batch = ReportBatcher.take(all)
                try {
                    sendWithFallback(token, TelegramFormat.wrapLongLines(ReportBatcher.join(batch)))
                    removeSent(batch)
                    settings.lastError = null
                    settings.lastSentAt = System.currentTimeMillis()
                    retryDelayMs = FIRST_RETRY_MS
                    notifyChanged()
                } catch (e: TelegramException) {
                    when (e.kind) {
                        TelegramException.Kind.RATE_LIMIT -> delay(e.retryAfterSec.coerceIn(1, 60) * 1000L)
                        TelegramException.Kind.NETWORK -> {
                            settings.lastError = "Belum terkirim: ${e.message}. Akan dicoba lagi otomatis."
                            notifyChanged()
                            if (settings.enabled && settings.mode == TelegramMode.ONLINE) scheduleRetry()
                            return
                        }
                        TelegramException.Kind.BAD_MESSAGE -> {
                            // Pesan ini tidak bisa dikirim sama sekali: dilewati agar antrean tidak macet.
                            removeSent(batch)
                            settings.lastError = "${batch.size} laporan dilewati: ${e.message}"
                            notifyChanged()
                        }
                        else -> {
                            settings.lastError = e.message
                            notifyChanged()
                            return
                        }
                    }
                }
            }
        }
    }

    private fun removeSent(batch: List<QueuedReport>) {
        try {
            queue.remove(batch.map { it.id }.toSet())
        } catch (e: Exception) {
            // Gagal menulis file: laporan mungkin terkirim dua kali, tapi tidak hilang.
        }
        pending = safeSize()
    }

    private fun sendWithFallback(token: String, html: String) {
        val chatId = settings.chatId
        try {
            TelegramApi.sendMessage(token, chatId, html, html = true)
        } catch (e: TelegramException) {
            val migrated = e.migrateToChatId
            when {
                migrated != null -> {
                    settings.chatId = migrated
                    TelegramApi.sendMessage(token, migrated, html, html = true)
                }
                e.kind == TelegramException.Kind.BAD_MESSAGE ->
                    TelegramApi.sendMessage(token, chatId, TelegramFormat.toPlain(html).take(4000), html = false)
                else -> throw e
            }
        }
    }

    private fun scheduleRetry() {
        retryJob?.cancel()
        val wait = retryDelayMs
        retryDelayMs = (retryDelayMs * 2).coerceAtMost(MAX_RETRY_MS)
        retryJob = scope.launch {
            delay(wait)
            flush(force = false)
        }
    }

    private fun registerNetworkCallback(app: Context) {
        try {
            val cm = app.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager ?: return
            cm.registerDefaultNetworkCallback(object : ConnectivityManager.NetworkCallback() {
                override fun onAvailable(network: Network) {
                    if (settings.enabled && settings.mode == TelegramMode.ONLINE && pending > 0) {
                        retryDelayMs = FIRST_RETRY_MS
                        scope.launch { flush(force = false) }
                    }
                }
            })
        } catch (e: Exception) {
            // Tidak bisa memantau internet: laporan tetap dikirim saat aplikasi dibuka / transaksi berikutnya.
        }
    }

    private fun notifyChanged() {
        val callback = onChanged ?: return
        mainHandler.post { onChanged?.let { if (it === callback) it() } }
    }
}
