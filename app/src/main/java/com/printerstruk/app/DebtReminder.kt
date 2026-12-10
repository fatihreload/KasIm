package com.printerstruk.app

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.printerstruk.app.debt.Debt
import com.printerstruk.app.debt.DebtStore
import com.printerstruk.app.store.StoreType
import com.printerstruk.app.telegram.TelegramReporter
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

object DebtReminderScheduler {
    private const val ACTION_REMINDER = "com.printerstruk.app.DEBT_DUE_REMINDER"
    private val phases = listOf(-3, -1, 0, 1, 3, 7)

    fun schedule(context: Context, debt: Debt, type: String = StoreType.current) {
        if (debt.dueDate.isBlank() || debt.isPaid) return
        val parser = SimpleDateFormat("dd/MM/yyyy", Locale("id", "ID")).apply { isLenient = false }
        val due = runCatching { parser.parse(debt.dueDate) }.getOrNull() ?: return
        val dueCal = Calendar.getInstance().apply {
            time = due; set(Calendar.HOUR_OF_DAY, 9); set(Calendar.MINUTE, 0); set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
        }
        val now = System.currentTimeMillis()
        phases.forEach { offset ->
            val at = (dueCal.clone() as Calendar).apply { add(Calendar.DAY_OF_YEAR, offset) }.timeInMillis
            if (at > now) setAlarm(context, debt, offset, at, type)
        }
        // Alarm berikutnya setelah H+7 akan dijadwalkan berulang oleh receiver.
    }

    fun scheduleAll(context: Context) {
        // Hutang toko eceran dan grosir dipisah, keduanya tetap diingatkan.
        listOf(StoreType.GROSIR, StoreType.ECERAN).forEach { type ->
            DebtStore(context, type).all().filter { !it.isPaid && it.dueDate.isNotBlank() }.forEach { schedule(context, it, type) }
        }
    }

    private fun setAlarm(context: Context, debt: Debt, phase: Int, at: Long, type: String) {
        val intent = Intent(context, DebtReminderReceiver::class.java).apply {
            action = ACTION_REMINDER
            data = android.net.Uri.parse("kasim://debt/$type/${debt.id}/$phase")
            putExtra("debt_id", debt.id); putExtra("phase", phase); putExtra("store_type", type)
        }
        val pi = PendingIntent.getBroadcast(context, ("$type:${debt.id}".hashCode() * 31) + phase,
            intent, PendingIntent.FLAG_UPDATE_CURRENT or if (Build.VERSION.SDK_INT >= 23) PendingIntent.FLAG_IMMUTABLE else 0)
        val alarm = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        alarm.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, pi)
    }

    fun scheduleNextWeekly(context: Context, debt: Debt, type: String = StoreType.current) {
        if (debt.isPaid || debt.dueDate.isBlank()) return
        val parser = SimpleDateFormat("dd/MM/yyyy", Locale("id", "ID")).apply { isLenient = false }
        val due = runCatching { parser.parse(debt.dueDate) }.getOrNull() ?: return
        val next = Calendar.getInstance().apply { time = due; add(Calendar.DAY_OF_YEAR, 14); set(Calendar.HOUR_OF_DAY, 9); set(Calendar.MINUTE, 0); set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0) }
        while (next.timeInMillis <= System.currentTimeMillis()) next.add(Calendar.DAY_OF_YEAR, 7)
        val phase = ((next.timeInMillis - due.time) / 86_400_000L).toInt()
        setAlarm(context, debt, phase, next.timeInMillis, type)
    }
}

class DebtReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val debtId = intent.getLongExtra("debt_id", -1L)
        val phase = intent.getIntExtra("phase", 0)
        val type = intent.getStringExtra("store_type") ?: StoreType.GROSIR
        val debt = DebtStore(context, type).all().firstOrNull { it.id == debtId } ?: return
        if (debt.isPaid || debt.dueDate.isBlank()) return
        val title = when (phase) { -3 -> "Pengingat hutang H-3"; -1 -> "Pengingat hutang H-1"; 0 -> "Hutang jatuh tempo hari ini"; else -> "Peringatan hutang terlambat H+$phase" }
        val remainingText = "Rp ${String.format(Locale("id", "ID"), "%,d", debt.remaining).replace(',', '.')}"
        val body = "${debt.customerName} • ${debt.title}\nSisa tagihan: $remainingText"

        // Telegram memakai konfigurasi bot/chat yang sudah dihubungkan pada menu Telegram.
        // Reporter menyimpan antrean jika koneksi sedang tidak tersedia dan mengirim saat online.
        runCatching {
            TelegramReporter.init(context.applicationContext)
            val telegramMessage = buildString {
                append("⏰ <b>${escapeTelegram(title)}</b>\n")
                append("Pelanggan: ${escapeTelegram(debt.customerName)}\n")
                if (debt.customerPhone.isNotBlank()) append("Nomor HP: ${escapeTelegram(debt.customerPhone)}\n")
                append("Keterangan: ${escapeTelegram(debt.title)}\n")
                append("Jatuh tempo: ${escapeTelegram(debt.dueDate)}\n")
                append("Total hutang: Rp ${String.format(Locale("id", "ID"), "%,d", debt.principal).replace(',', '.')}\n")
                append("Terbayar: Rp ${String.format(Locale("id", "ID"), "%,d", debt.paid).replace(',', '.')}\n")
                append("Sisa tagihan: <b>$remainingText</b>\nStatus: BELUM LUNAS\n")
                append("Catatan: ${escapeTelegram(debt.note.ifBlank { "-" })}")
            }
            TelegramReporter.report(telegramMessage)
            if (phase >= 7) DebtReminderScheduler.scheduleNextWeekly(context, debt, type)
        }

        if (Build.VERSION.SDK_INT >= 33 &&
            ContextCompat.checkSelfPermission(context, android.Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) return
        val open = Intent(context, MainActivity::class.java)
        val contentIntent = PendingIntent.getActivity(
            context, "$type:${debt.id}".hashCode(), open,
            PendingIntent.FLAG_UPDATE_CURRENT or if (Build.VERSION.SDK_INT >= 23) PendingIntent.FLAG_IMMUTABLE else 0
        )
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(contentIntent)
            .build()
        NotificationManagerCompat.from(context).notify(("$type:${debt.id}".hashCode() * 2) + phase, notification)
    }

    private fun escapeTelegram(value: String): String = value
        .replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")

    companion object {
        const val CHANNEL_ID = "debt_due_reminders"
    }
}

class DebtReminderBootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED) {
            DebtReminderScheduler.scheduleAll(context)
            runCatching {
                StoreType.current = Prefs(context).storeType
                StoreSchedule.schedule(context)
            }
        }
    }
}
