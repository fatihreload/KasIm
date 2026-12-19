package com.printerstruk.app

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.text.SpannableString
import android.text.SpannableStringBuilder
import android.text.Spanned
import android.text.TextPaint
import android.text.style.CharacterStyle
import android.text.style.ForegroundColorSpan
import android.text.style.ReplacementSpan
import android.text.style.UpdateAppearance

/**
 * Pewarnaan nama toko di Beranda.
 * Contoh "Toko Al Fatih": kata pertama ("Toko") putih, sisanya ("Al Fatih") gradasi kuning ke emas.
 * Nama satu kata (mis. "Fatih") seluruhnya memakai gradasi kuning emas.
 */
object StoreNameStyle {

    // Kuning cerah -> kuning keemasan -> emas.
    private val GOLD_COLORS = intArrayOf(
        Color.parseColor("#FFF176"),
        Color.parseColor("#FFC62E"),
        Color.parseColor("#E09A00")
    )
    private val GOLD_STOPS = floatArrayOf(0f, 0.5f, 1f)

    fun apply(name: String): CharSequence {
        val text = name.trim()
        if (text.isEmpty()) return text
        val out = SpannableString(text)
        val firstSpace = text.indexOfFirst { it.isWhitespace() }

        if (firstSpace < 0) {
            // Satu kata: semuanya emas.
            out.setSpan(GoldGradientSpan(text, 0), 0, text.length, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
            return out
        }

        out.setSpan(ForegroundColorSpan(Color.WHITE), 0, firstSpace, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
        var goldStart = firstSpace
        while (goldStart < text.length && text[goldStart].isWhitespace()) goldStart++
        if (goldStart < text.length) {
            out.setSpan(GoldGradientSpan(text, goldStart), goldStart, text.length, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
        }
        return out
    }

    private const val BADGE_GROSIR = "#1E6BFF"
    private const val BADGE_ECERAN = "#12A57C"

    /**
     * Nama toko berwarna + lencana jenis toko (GROSIR / ECERAN) tepat di sebelahnya.
     * Lencana berada dalam teks yang sama, jadi bila nama terlalu panjang teks turun ke baris
     * berikutnya dan lencana ikut mengikuti di ujung nama.
     */
    fun applyWithBadge(name: String, typeLabel: String, isGrosir: Boolean): CharSequence {
        val styled = apply(name)
        if (styled.isEmpty()) return styled
        val out = SpannableStringBuilder(styled)
        out.append(' ')
        val start = out.length
        out.append(typeLabel.uppercase())
        val color = Color.parseColor(if (isGrosir) BADGE_GROSIR else BADGE_ECERAN)
        out.setSpan(TypeBadgeSpan(color), start, out.length, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
        return out
    }

    /** Lencana pil berwarna dengan tulisan putih; ukurannya mengikuti ukuran teks nama toko. */
    private class TypeBadgeSpan(private val fill: Int) : ReplacementSpan() {

        private fun chipPaint(base: Paint) = Paint(base).apply {
            clearShadowLayer()
            shader = null
            textSize = base.textSize * 0.4f
            typeface = Typeface.create(base.typeface, Typeface.BOLD)
            letterSpacing = 0.06f
            color = Color.WHITE
            isAntiAlias = true
        }

        override fun getSize(paint: Paint, text: CharSequence, start: Int, end: Int, fm: Paint.FontMetricsInt?): Int {
            val cp = chipPaint(paint)
            return (cp.measureText(text, start, end) + cp.textSize * 1.5f).toInt() + 1
        }

        override fun draw(
            canvas: Canvas, text: CharSequence, start: Int, end: Int,
            x: Float, top: Int, y: Int, bottom: Int, paint: Paint
        ) {
            val cp = chipPaint(paint)
            val w = cp.measureText(text, start, end) + cp.textSize * 1.4f
            val h = cp.textSize * 1.9f
            // Tengah lencana sejajar dengan tengah huruf kecil pada nama toko.
            val cy = y - paint.textSize * 0.30f
            val rect = RectF(x + cp.textSize * 0.05f, cy - h / 2f, x + cp.textSize * 0.05f + w, cy + h / 2f)
            val bg = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = fill }
            canvas.drawRoundRect(rect, h / 2f, h / 2f, bg)
            val fmi = cp.fontMetrics
            canvas.drawText(text, start, end, rect.left + cp.textSize * 0.7f, cy - (fmi.ascent + fmi.descent) / 2f, cp)
        }
    }

    /**
     * Gradasi horizontal yang membentang tepat di sepanjang tulisan emas
     * (dimulai dari lebar kata putih di depannya).
     */
    private class GoldGradientSpan(
        private val fullText: String,
        private val startIndex: Int
    ) : CharacterStyle(), UpdateAppearance {

        override fun updateDrawState(tp: TextPaint) {
            val x0 = tp.measureText(fullText, 0, startIndex)
            val width = tp.measureText(fullText, startIndex, fullText.length).coerceAtLeast(1f)
            tp.shader = LinearGradient(x0, 0f, x0 + width, 0f, GOLD_COLORS, GOLD_STOPS, Shader.TileMode.CLAMP)
            tp.color = Color.WHITE
        }
    }
}
