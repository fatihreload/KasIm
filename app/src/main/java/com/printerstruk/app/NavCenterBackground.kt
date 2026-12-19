package com.printerstruk.app

import android.content.Context
import android.graphics.Canvas
import android.graphics.ColorFilter
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.PixelFormat
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.drawable.Drawable
import androidx.core.content.ContextCompat
import kotlin.math.min

/**
 * Latar bulat tombol tengah menu bawah (Transaksi): cincin terang, inti biru bergradasi,
 * kilau di atas, dan cahaya lembut di sekelilingnya. Selalu berbentuk lingkaran sempurna
 * walaupun ukuran itemnya tidak persegi. Warna mengikuti mode siang / malam (colors.xml).
 */
class NavCenterBackground(private val context: Context) : Drawable() {

    private val density = context.resources.displayMetrics.density
    private fun dp(v: Float) = v * density
    private fun color(id: Int) = ContextCompat.getColor(context, id)

    private val glow = color(R.color.nav_center_glow)
    private val ringTop = color(R.color.nav_center_ring_top)
    private val ringBottom = color(R.color.nav_center_ring_bottom)
    private val coreTop = color(R.color.nav_center_core_top)
    private val coreBottom = color(R.color.nav_center_core_bottom)
    private val strokeColor = color(R.color.nav_center_stroke)

    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val clip = Path()
    private val box = RectF()

    override fun draw(canvas: Canvas) {
        val b = bounds
        val size = min(b.width(), b.height()).toFloat()
        if (size <= 0f) return
        val cx = b.exactCenterX()
        val cy = b.exactCenterY()
        val r = size / 2f

        // 1) Cahaya lembut di luar cincin
        paint.reset(); paint.isAntiAlias = true
        paint.style = Paint.Style.FILL
        paint.color = glow
        canvas.drawCircle(cx, cy, r, paint)

        // 2) Cincin luar (gradasi atas -> bawah)
        val ringR = r - dp(2f)
        paint.shader = LinearGradient(cx, cy - ringR, cx, cy + ringR, ringTop, ringBottom, Shader.TileMode.CLAMP)
        canvas.drawCircle(cx, cy, ringR, paint)
        paint.shader = null

        // 3) Inti biru
        val coreR = ringR - dp(4.5f)
        paint.shader = LinearGradient(cx, cy - coreR, cx, cy + coreR, coreTop, coreBottom, Shader.TileMode.CLAMP)
        canvas.drawCircle(cx, cy, coreR, paint)
        paint.shader = null

        // 4) Garis tepi tipis pada inti
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = dp(1.2f)
        paint.color = strokeColor
        canvas.drawCircle(cx, cy, coreR, paint)

        // 5) Kilau di bagian atas inti
        paint.style = Paint.Style.FILL
        clip.reset()
        clip.addCircle(cx, cy, coreR - dp(1f), Path.Direction.CW)
        val save = canvas.save()
        canvas.clipPath(clip)
        box.set(cx - coreR * 0.78f, cy - coreR * 1.05f, cx + coreR * 0.78f, cy - coreR * 0.05f)
        paint.shader = LinearGradient(cx, box.top, cx, box.bottom, 0x66FFFFFF, 0x00FFFFFF, Shader.TileMode.CLAMP)
        canvas.drawOval(box, paint)
        paint.shader = null
        canvas.restoreToCount(save)
    }

    override fun setAlpha(alpha: Int) { /* tidak dipakai */ }
    override fun setColorFilter(colorFilter: ColorFilter?) { /* tidak dipakai */ }
    @Suppress("OVERRIDE_DEPRECATION")
    override fun getOpacity(): Int = PixelFormat.TRANSLUCENT
}
