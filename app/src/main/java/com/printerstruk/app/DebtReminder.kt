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
import com.printerstruk.app.telegram.TelegramReporter
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

object DebtReminderScheduler {
    private const val ACTION_REMINDER = "com.printerstruk.app.DEBT_DUE_REMINDER"

    fun schedule(context: Context, debt: Debt) {
        if (debt.dueDate.isBlank() || debt.isPaid) return
        val parser = SimpleDateFormat("dd/MM/yyyy", Locale("id", "ID")).apply { isLenient = false }
        val due = runCatching { parser.parse(debt.dueDate) }.getOrNull() ?: return
        val dueCal = Calendar.getInstance().apply {
            time = due
            set(Calendar.HOUR_OF_DAY, 9); set(Calendar.MINUTE, 0); set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
        }
        val dayBefore = (dueCal.clone() as Calendar).apply { add(Calendar.DAY_OF_YEAR, -1) }
        val now = System.currentTimeMillis()
        if (dayBefore.timeInMillis > now) setAlarm(context, debt, 1, dayBefore.timeInMillis)
        if (dueCal.timeInMillis > now) {
            setAlarm(context, debt, 2, dueCal.timeInMillis)
        } else if (isSameDate(dueCal, Calendar.getInstance())) {
            // Hutang yang jatuh tempo hari ini tetap mendapat pemberitahuan saat baru dicatat.
            setAlarm(context, debt, 2, now + 60_000L)
        }
    }

    fun scheduleAll(context: Context) {
        DebtStore(context).all().filter { !it.isPaid && it.dueDate.isNotBlank() }.forEach { schedule(context, it) }
    }

    private fun isSameDate(a: Calendar, b: Calendar): Boolean =
        a.get(Calendar.YEAR) == b.get(Calendar.YEAR) && a.get(Calendar.DAY_OF_YEAR) == b.get(Calendar.DAY_OF_YEAR)

    private fun setAlarm(context: Context, debt: Debt, phase: Int, at: Long) {
        val intent = Intent(context, DebtReminderReceiver::class.java).apply {
            action = ACTION_REMINDER
            data = android.net.Uri.parse("kasim://debt/${debt.id}/$phase")
            putExtra("debt_id", debt.id)
            putExtra("phase", phase)
        }
        val pi = PendingIntent.getBroadcast(
            context, (debt.id.hashCode() * 31) + phase, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or if (Build.VERSION.SDK_INT >= 23) PendingIntent.FLAG_IMMUTABLE else 0
        )
        val alarm = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        alarm.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, pi)
    }
}

class DebtReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val debtId = intent.getLongExtra("debt_id", -1L)
        val phase = intent.getIntExtra("phase", 2)
        val debt = DebtStore(context).all().firstOrNull { it.id == debtId } ?: return
        if (debt.isPaid || debt.dueDate.isBlank()) return
        val title = if (phase == 1) "Pengingat: hutang jatuh tempo besok" else "Jatuh tempo hutang hari ini"
        val remainingText = "Rp ${String.format(Locale("id", "ID"), "%,d", debt.remaining).replace(',', '.')}"
        val body = "${debt.customerName} • ${debt.title}\nSisa tagihan: $remainingText"

        // Telegram memakai konfigurasi bot/chat yang sudah dihubungkan pada menu Telegram.
        // Reporter menyimpan antrean jika koneksi sedang tidak tersedia dan mengirim saat online.
        runCatching {
            TelegramReporter.init(context.applicationContext)
            val telegramMessage = buildString {
                append(if (phase == 1) "⏰ <b>Pengingat hutang: H-1</b>\n" else "🔔 <b>Hutang jatuh tempo hari ini</b>\n")
                append("Pelanggan: ${escapeTelegram(debt.customerName)}\n")
                if (debt.customerPhone.isNotBlank()) append("Nomor HP: ${escapeTelegram(debt.customerPhone)}\n")
                append("Keterangan: ${escapeTelegram(debt.title)}\n")
                append("Jatuh tempo: ${escapeTelegram(debt.dueDate)}\n")
                append("Sisa tagihan: <b>$remainingText</b>")
            }
            TelegramReporter.report(telegramMessage)
        }

        if (Build.VERSION.SDK_INT >= 33 &&
            ContextCompat.checkSelfPermission(context, android.Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) return
        val open = Intent(context, MainActivity::class.java)
        val contentIntent = PendingIntent.getActivity(
            context, debt.id.hashCode(), open,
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
        NotificationManagerCompat.from(context).notify((debt.id.hashCode() * 2) + phase, notification)
    }

    private fun escapeTelegram(value: String): String = value
        .replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")

    companion object {
        const val CHANNEL_ID = "debt_due_reminders"
    }
}

class DebtReminderBootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED) DebtReminderScheduler.scheduleAll(context)
    }
}
