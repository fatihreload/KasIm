package com.printerstruk.app.sales

import android.content.Context
import android.speech.tts.TextToSpeech
import java.util.Locale

/** Pembaca suara kasir berbahasa Indonesia. Tidak membutuhkan rekaman suara. */
class CashierVoice(context: Context) : TextToSpeech.OnInitListener {
    private val appContext = context.applicationContext
    private var tts: TextToSpeech? = TextToSpeech(appContext, this)
    @Volatile private var ready = false

    override fun onInit(status: Int) {
        val engine = tts ?: return
        if (status == TextToSpeech.SUCCESS) {
            val result = engine.setLanguage(Locale("id", "ID"))
            ready = result != TextToSpeech.LANG_MISSING_DATA && result != TextToSpeech.LANG_NOT_SUPPORTED
            engine.setSpeechRate(0.95f)
            engine.setPitch(1.0f)
        }
    }

    fun announce(enabled: Boolean, productName: String, qty: Int, lineTotal: Long, cartTotal: Long) {
        if (!enabled || !ready) return
        val safeName = productName.trim().take(80)
        if (safeName.isEmpty()) return
        val qtyText = if (qty > 1) "${numberWords(qty.toLong())} buah. " else ""
        val message = "$safeName. $qtyText${rupiahWords(lineTotal)}. Total belanja ${rupiahWords(cartTotal)}."
        // FLUSH mencegah antrean ucapan lama menumpuk saat barcode dipindai cepat.
        tts?.speak(message, TextToSpeech.QUEUE_FLUSH, null, "kasir-${System.nanoTime()}")
    }

    fun speakTest() {
        if (ready) tts?.speak("Suara kasir aktif. Silakan pindai produk.", TextToSpeech.QUEUE_FLUSH, null, "kasir-test")
    }

    fun shutdown() {
        ready = false
        tts?.stop()
        tts?.shutdown()
        tts = null
    }

    private fun rupiahWords(value: Long): String = "${numberWords(value.coerceAtLeast(0L))} rupiah"

    private fun numberWords(value: Long): String {
        if (value == 0L) return "nol"
        val units = arrayOf("", "satu", "dua", "tiga", "empat", "lima", "enam", "tujuh", "delapan", "sembilan", "sepuluh", "sebelas")
        fun underThousand(n: Int): String = when {
            n < 12 -> units[n]
            n < 20 -> "${units[n - 10]} belas"
            n < 100 -> "${units[n / 10]} puluh ${if (n % 10 > 0) units[n % 10] else ""}".trim()
            n == 100 -> "seratus"
            n < 200 -> "seratus ${underThousand(n - 100)}".trim()
            else -> "${units[n / 100]} ratus ${if (n % 100 > 0) underThousand(n % 100) else ""}".trim()
        }
        fun convert(n: Long): String {
            if (n < 1000) return underThousand(n.toInt())
            if (n < 1_000_000) {
                val thousands = n / 1000
                val prefix = if (thousands == 1L) "seribu" else "${convert(thousands)} ribu"
                return "$prefix ${if (n % 1000 > 0) underThousand((n % 1000).toInt()) else ""}".trim()
            }
            if (n < 1_000_000_000) return "${convert(n / 1_000_000)} juta ${if (n % 1_000_000 > 0) convert(n % 1_000_000) else ""}".trim()
            return "${convert(n / 1_000_000_000)} miliar ${if (n % 1_000_000_000 > 0) convert(n % 1_000_000_000) else ""}".trim()
        }
        return convert(value)
    }
}
