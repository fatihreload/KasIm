package com.printerstruk.app.activation

import androidx.activity.ComponentActivity
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.net.Uri
import android.view.Gravity
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch
import com.printerstruk.app.MainActivity

class ActivationActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        LicenseManager.syncFromOtherEdition(this)
        if (LicenseManager.hasAccess(this)) { openApp(); return }
        val pad = (22 * resources.displayMetrics.density).toInt()
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            setPadding(pad, pad * 2, pad, pad)
            setBackgroundColor(Color.rgb(245, 248, 253))
        }
        fun text(value: String, size: Float, color: Int = Color.rgb(25, 45, 75), bold: Boolean = false) =
            TextView(this).apply {
                text = value; textSize = size; setTextColor(color)
                if (bold) setTypeface(null, android.graphics.Typeface.BOLD)
                gravity = Gravity.CENTER
            }
        // Branding mengikuti ikon aplikasi: Kas berwarna biru, Im berwarna emas.
        val brandRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
        }
        val brandTypeface = android.graphics.Typeface.create("sans-serif-black", android.graphics.Typeface.BOLD_ITALIC)
        brandRow.addView(TextView(this).apply {
            text = "Kas"
            textSize = 30f
            setTextColor(Color.rgb(22, 91, 180))
            typeface = brandTypeface
            gravity = Gravity.CENTER
        })
        brandRow.addView(TextView(this).apply {
            text = if (packageName.endsWith(".lite")) "Im Lite" else "Im"
            textSize = 30f
            setTextColor(Color.rgb(245, 166, 25))
            typeface = brandTypeface
            gravity = Gravity.CENTER
        })
        root.addView(brandRow, LinearLayout.LayoutParams(-1, ViewGroup.LayoutParams.WRAP_CONTENT))
        root.addView(text("Kasir Impian", 17f, Color.rgb(22, 91, 180), true),
            LinearLayout.LayoutParams(-1, ViewGroup.LayoutParams.WRAP_CONTENT))
        root.addView(text("Aktivasi Lisensi Lifetime", 18f, Color.DKGRAY, true))
        root.addView(text("Aktivasi hanya berlaku untuk perangkat ini.", 14f, Color.GRAY))

        val trialInfo = if (LicenseManager.hasStartedTrial(this)) {
            "Masa uji coba 3 hari sudah digunakan atau telah berakhir. Silakan aktivasi untuk melanjutkan."
        } else {
            "Coba semua fitur gratis selama 3 hari. Waktu dimulai saat tombol ditekan dan hanya tersedia satu kali pada perangkat ini."
        }
        val trialInfoView = text(trialInfo, 14f, Color.rgb(75, 85, 105))
        root.addView(trialInfoView)
        val trialButton = Button(this).apply {
            text = if (LicenseManager.hasStartedTrial(this@ActivationActivity)) "TRIAL SUDAH DIGUNAKAN" else "COBA GRATIS 3 HARI"
            isAllCaps = false
            isEnabled = !LicenseManager.hasStartedTrial(this@ActivationActivity)
            setTextColor(Color.WHITE)
            setBackgroundColor(Color.rgb(25, 145, 90))
            setOnClickListener {
                isEnabled = false
                text = "MENGHUBUNGI SERVER..."
                lifecycleScope.launch {
                    val result = LicenseManager.startTrialOnline(this@ActivationActivity)
                    if (result.success && result.allowed) {
                        Toast.makeText(this@ActivationActivity, "Trial aktif. Sisa waktu ${result.remainingSeconds} detik.", Toast.LENGTH_SHORT).show()
                        openApp()
                    } else {
                        Toast.makeText(
                            this@ActivationActivity,
                            if (!result.success) "Tidak dapat menghubungi server. Periksa koneksi internet." else "Trial pada perangkat ini sudah digunakan atau telah berakhir.",
                            Toast.LENGTH_LONG
                        ).show()
                        recreate()
                    }
                }
            }
        }
        root.addView(trialButton, LinearLayout.LayoutParams(-1, ViewGroup.LayoutParams.WRAP_CONTENT).apply {
            topMargin = (14 * resources.displayMetrics.density).toInt()
        })
        val id = LicenseManager.deviceId(this)
        root.addView(text("ID PERANGKAT", 12f, Color.GRAY, true))
        root.addView(text(id, 16f, Color.rgb(20, 65, 120), true))
        val copy = Button(this).apply {
            text = "SALIN ID PERANGKAT"
            setOnClickListener {
                val clipboard = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                clipboard.setPrimaryClip(ClipData.newPlainText("ID Perangkat", id))
                Toast.makeText(this@ActivationActivity, "ID perangkat disalin", Toast.LENGTH_SHORT).show()
            }
        }
        root.addView(copy)

        // Tombol pembelian lisensi ditampilkan pada layar pertama saat aplikasi dibuka.
        val buyActivation = Button(this).apply {
            text = "BELI AKTIVASI APLIKASI"
            isAllCaps = false
            setTextColor(Color.WHITE)
            setBackgroundColor(Color.rgb(22, 91, 180))
            setOnClickListener {
                val message = Uri.encode("Hai, kak saya ingin membeli Lisensi KasIm")
                val whatsapp = Uri.parse("https://wa.me/6289643667444?text=$message")
                try {
                    startActivity(Intent(Intent.ACTION_VIEW, whatsapp))
                } catch (_: Exception) {
                    Toast.makeText(this@ActivationActivity, "Tidak dapat membuka WhatsApp atau browser.", Toast.LENGTH_LONG).show()
                }
            }
        }
        root.addView(buyActivation, LinearLayout.LayoutParams(-1, ViewGroup.LayoutParams.WRAP_CONTENT).apply {
            topMargin = (12 * resources.displayMetrics.density).toInt()
        })

        val input = EditText(this).apply {
            hint = "Tempel kode aktivasi"
            minLines = 2
            gravity = Gravity.CENTER
            setTextColor(Color.BLACK)
        }
        root.addView(input, LinearLayout.LayoutParams(-1, ViewGroup.LayoutParams.WRAP_CONTENT).apply { topMargin = pad })
        val activate = Button(this).apply {
            text = "AKTIVASI SEKARANG"
            setOnClickListener {
                if (LicenseManager.activate(this@ActivationActivity, input.text.toString())) openApp()
                else Toast.makeText(this@ActivationActivity, "Kode tidak valid atau bukan untuk perangkat ini.", Toast.LENGTH_LONG).show()
            }
        }
        root.addView(activate, LinearLayout.LayoutParams(-1, ViewGroup.LayoutParams.WRAP_CONTENT))
        root.addView(text("Hubungi penjual untuk mendapatkan kode aktivasi.", 13f, Color.GRAY))
        setContentView(ScrollView(this).apply {
            isFillViewport = true
            addView(root, ViewGroup.LayoutParams(-1, ViewGroup.LayoutParams.WRAP_CONTENT))
        })
        lifecycleScope.launch {
            val status = LicenseManager.refreshTrialStatus(this@ActivationActivity)
            if (isFinishing) return@launch
            if (status.success && status.allowed && status.remainingSeconds > 0L) {
                openApp()
            } else if (status.success && LicenseManager.hasStartedTrial(this@ActivationActivity)) {
                trialInfoView.text = "Masa uji coba pada perangkat ini sudah digunakan atau telah berakhir. Silakan aktivasi."
                trialButton.text = "TRIAL SUDAH DIGUNAKAN"
                trialButton.isEnabled = false
            } else if (!status.success && !LicenseManager.hasStartedTrial(this@ActivationActivity)) {
                trialInfoView.text = "Hubungkan internet untuk memeriksa dan memulai trial gratis 3 hari."
            }
        }
    }

    private fun openApp() {
        startActivity(Intent(this, MainActivity::class.java))
        finish()
    }
}
