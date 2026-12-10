package com.printerstruk.app

import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.printerstruk.app.store.StoreType
import com.printerstruk.app.telegram.TelegramReporter
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

/**
 * Jadwal buka/tutup toko. [openMin] dan [closeMin] = menit sejak tengah malam,
 * [leadMin] = berapa menit sebelum buka/tutup pengingat muncul, [days] = hari buka (Calendar.DAY_OF_WEEK 1..7).
 */
data class ScheduleConfig(
    val enabled: Boolean = false,
    val openMin: Int = 8 * 60,
    val closeMin: Int = 21 * 60,
    val leadMin: Int = 15,
    val days: Set<Int> = (1..7).toSet()
)

/**
 * Jadwal buka/tutup toko, hasil cek harian, dan alarm pengingat.
 * Pengaturan disimpan terpisah untuk toko grosir dan eceran.
 */
object StoreSchedule {
    enum class Phase { OPEN, CLOSE }

    const val EXTRA_CHECKLIST = "open_store_checklist"
    const val CHANNEL_ID = "store_schedule_reminders"
    private const val ACTION = "com.printerstruk.app.STORE_SCHEDULE_REMINDER"

    private fun sp(c: Context) = c.getSharedPreferences("store_schedule", Context.MODE_PRIVATE)

    fun load(c: Context): ScheduleConfig {
        val s = sp(c); val t = StoreType.current
        val days = s.getString("days_$t", null)?.split(',')?.mapNotNull { it.toIntOrNull() }
            ?.filter { it in 1..7 }?.toSet()?.takeIf { it.isNotEmpty() } ?: (1..7).toSet()
        return ScheduleConfig(
            enabled = s.getBoolean("enabled_$t", false),
            openMin = s.getInt("open_$t", 8 * 60),
            closeMin = s.getInt("close_$t", 21 * 60),
            leadMin = s.getInt("lead_$t", 15),
            days = days
        )
    }

    fun save(c: Context, cfg: ScheduleConfig) {
        val t = StoreType.current
        sp(c).edit()
            .putBoolean("enabled_$t", cfg.enabled)
            .putInt("open_$t", cfg.openMin)
            .putInt("close_$t", cfg.closeMin)
            .putInt("lead_$t", cfg.leadMin)
            .putString("days_$t", cfg.days.sorted().joinToString(","))
            .apply()
    }

    fun fmt(min: Int): String = String.format(Locale.US, "%02d:%02d", min / 60, min % 60)

    /** Sebelum tengah-tengah jam buka dan jam tutup = cek buka; sesudahnya = cek tutup. */
    fun phaseNow(c: Context, now: Calendar = Calendar.getInstance()): Phase {
        val cfg = load(c)
        val nowMin = now.get(Calendar.HOUR_OF_DAY) * 60 + now.get(Calendar.MINUTE)
        return if (nowMin < (cfg.openMin + cfg.closeMin) / 2) Phase.OPEN else Phase.CLOSE
    }

    fun isOpenDay(cfg: ScheduleConfig, now: Calendar = Calendar.getInstance()): Boolean =
        now.get(Calendar.DAY_OF_WEEK) in cfg.days

    /**
     * Fase checklist hanya aktif mulai waktu pengingat yang dikonfigurasi
     * (jam buka/tutup dikurangi leadMin). Sebelum waktunya, tidak ada kartu
     * pengingat di Beranda.
     */
    fun activePhase(c: Context, now: Calendar = Calendar.getInstance()): Phase? {
        val cfg = load(c)
        if (!cfg.enabled || !isOpenDay(cfg, now)) return null

        val minuteNow = now.get(Calendar.HOUR_OF_DAY) * 60 + now.get(Calendar.MINUTE)
        val openReminderAt = cfg.openMin - cfg.leadMin
        val closeReminderAt = cfg.closeMin - cfg.leadMin

        return when {
            minuteNow < openReminderAt -> null
            minuteNow < closeReminderAt -> Phase.OPEN
            else -> Phase.CLOSE
        }
    }

    // ---------- Catatan hasil cek hari ini (otomatis dibuang esok hari) ----------

    private fun dayKey() = SimpleDateFormat("yyyyMMdd", Locale.US).format(Date())

    fun record(c: Context, phase: Phase, key: String, value: String) {
        val s = sp(c); val day = dayKey()
        val e = s.edit()
        s.all.keys.filter { it.startsWith("rec_") && it.split('_').getOrNull(2) != day }.forEach { e.remove(it) }
        e.putString("rec_${StoreType.current}_${day}_${phase.name}_$key", value).apply()
    }

    fun getRecord(c: Context, phase: Phase, key: String): String? =
        sp(c).getString("rec_${StoreType.current}_${dayKey()}_${phase.name}_$key", null)

    // ---------- Alarm pengingat ----------

    private fun pendingIntent(c: Context, phase: Phase): PendingIntent {
        val intent = Intent(c, StoreScheduleReceiver::class.java).apply {
            action = ACTION
            data = android.net.Uri.parse("kasim://store-schedule/${phase.name}")
            putExtra("phase", phase.name)
        }
        return PendingIntent.getBroadcast(
            c, 71000 + phase.ordinal, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or if (Build.VERSION.SDK_INT >= 23) PendingIntent.FLAG_IMMUTABLE else 0
        )
    }

    private fun nextTrigger(cfg: ScheduleConfig, phase: Phase, now: Long): Long? {
        val minute = if (phase == Phase.OPEN) cfg.openMin else cfg.closeMin
        for (offset in 0..7) {
            val cal = Calendar.getInstance().apply {
                timeInMillis = now
                add(Calendar.DAY_OF_YEAR, offset)
                set(Calendar.HOUR_OF_DAY, 0); set(Calendar.MINUTE, 0); set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
            }
            if (cal.get(Calendar.DAY_OF_WEEK) !in cfg.days) continue
            cal.add(Calendar.MINUTE, minute - cfg.leadMin)
            if (cal.timeInMillis > now) return cal.timeInMillis
        }
        return null
    }

    /** Pasang ulang alarm pengingat buka dan tutup sesuai jadwal toko saat ini. */
    fun schedule(c: Context) {
        val am = c.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        Phase.values().forEach { am.cancel(pendingIntent(c, it)) }
        val cfg = load(c)
        if (!cfg.enabled) return
        val now = System.currentTimeMillis()
        Phase.values().forEach { phase ->
            nextTrigger(cfg, phase, now)?.let { at ->
                am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, pendingIntent(c, phase))
            }
        }
    }

    fun ensureChannel(c: Context) {
        if (Build.VERSION.SDK_INT >= 26) {
            val manager = c.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            manager.createNotificationChannel(
                NotificationChannel(CHANNEL_ID, "Pengingat buka & tutup toko", NotificationManager.IMPORTANCE_HIGH)
                    .apply { description = "Pengingat cek stok dan lainnya sebelum toko buka dan sebelum toko tutup" }
            )
        }
    }
}

class StoreScheduleReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val phase = runCatching { StoreSchedule.Phase.valueOf(intent.getStringExtra("phase").orEmpty()) }.getOrNull() ?: return
        StoreType.current = Prefs(context).storeType
        // Jadwalkan pengingat berikutnya dulu, supaya tidak terputus bila notifikasi dilarang.
        StoreSchedule.schedule(context)
        val cfg = StoreSchedule.load(context)
        if (!cfg.enabled || !StoreSchedule.isOpenDay(cfg)) return

        val isOpen = phase == StoreSchedule.Phase.OPEN
        // Kirim juga ke Telegram (bot yang sudah dihubungkan). Tetap terkirim walau notifikasi HP dilarang;
        // bila sedang offline, pesan masuk antrean dan dikirim saat online.
        runCatching {
            TelegramReporter.init(context.applicationContext)
            val storeName = Prefs(context).storeName.trim().ifBlank { "Toko" }
            val checks = if (isOpen) listOf("Cek stok toko", "Modal kas hari ini", "Stok menipis / habis", "Produk kedaluwarsa", "Barang hilang", "Printer struk")
                else listOf("Cek stok akhir hari", "Uang di laci kas", "Hutang pelanggan", "Hutang supplier", "Pesanan nanti", "Rekap penjualan hari ini")
            val message = buildString {
                append(if (isOpen) "⏰ <b>Toko buka pukul ${StoreSchedule.fmt(cfg.openMin)} — cek dulu ya</b>\n"
                    else "⏰ <b>Toko tutup pukul ${StoreSchedule.fmt(cfg.closeMin)} — saatnya cek</b>\n")
                append("Toko: ${storeName.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")}\n\n")
                append("Yang perlu dicek:\n")
                checks.forEach { append("• $it\n") }
                append("\nBuka KasIm untuk melihat tanda ✓ / ✗ tiap item.")
            }
            TelegramReporter.report(message)
        }

        if (Build.VERSION.SDK_INT >= 33 &&
            ContextCompat.checkSelfPermission(context, android.Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) return
        StoreSchedule.ensureChannel(context)

        val open = phase == StoreSchedule.Phase.OPEN
        val title = if (open) "Toko buka pukul ${StoreSchedule.fmt(cfg.openMin)} — cek dulu ya"
            else "Toko tutup pukul ${StoreSchedule.fmt(cfg.closeMin)} — saatnya cek"
        val body = if (open) "Cek stok toko, modal kas, stok menipis, kedaluwarsa, barang hilang, dan printer. Ketuk untuk membuka daftar cek."
            else "Cek stok akhir, uang di laci, hutang jatuh tempo, pesanan nanti, dan rekap hari ini. Ketuk untuk membuka daftar cek."
        val tap = Intent(context, MainActivity::class.java).apply {
            putExtra(StoreSchedule.EXTRA_CHECKLIST, phase.name)
            addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP)
        }
        val contentIntent = PendingIntent.getActivity(
            context, 72000 + phase.ordinal, tap,
            PendingIntent.FLAG_UPDATE_CURRENT or if (Build.VERSION.SDK_INT >= 23) PendingIntent.FLAG_IMMUTABLE else 0
        )
        val notification = NotificationCompat.Builder(context, StoreSchedule.CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(contentIntent)
            .build()
        NotificationManagerCompat.from(context).notify(73000 + phase.ordinal, notification)
    }
}
