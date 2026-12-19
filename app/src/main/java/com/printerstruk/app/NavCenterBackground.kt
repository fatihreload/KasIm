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

/** Tab Transaksi berbentuk panel menonjol dengan bahu melengkung, bukan tombol lingkaran. */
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
    private val outer = Path()
    private val inner = Path()
    private val rect = RectF()

    private fun makeTab(path: Path, r: RectF, inset: Float) {
        val shoulder = dp(18f) + inset
        val rise = dp(25f) + inset
        val corner = dp(12f) + inset
        path.reset()
        path.moveTo(r.left + corner, r.bottom)
        path.lineTo(r.left + corner, r.top + rise)
        path.cubicTo(r.left + corner, r.top + dp(7f), r.left + shoulder, r.top, r.left + shoulder + dp(10f), r.top)
        path.lineTo(r.right - shoulder - dp(10f), r.top)
        path.cubicTo(r.right - shoulder, r.top, r.right - corner, r.top + dp(7f), r.right - corner, r.top + rise)
        path.lineTo(r.right - corner, r.bottom)
        path.close()
    }

    override fun draw(canvas: Canvas) {
        val b = bounds
        if (b.width() <= 0 || b.height() <= 0) return
        val pad = dp(2f)
        rect.set(b.left + pad, b.top + pad, b.right - pad, b.bottom - pad)
        makeTab(outer, rect, 0f)

        paint.reset(); paint.isAntiAlias = true; paint.style = Paint.Style.FILL
        paint.color = glow
        canvas.drawPath(outer, paint)
        paint.shader = LinearGradient(0f, rect.top, 0f, rect.bottom, ringTop, ringBottom, Shader.TileMode.CLAMP)
        canvas.drawPath(outer, paint); paint.shader = null

        val inset = dp(4f)
        val innerRect = RectF(rect.left + inset, rect.top + inset, rect.right - inset, rect.bottom - inset)
        makeTab(inner, innerRect, inset * 0.15f)
        paint.shader = LinearGradient(0f, innerRect.top, 0f, innerRect.bottom, coreTop, coreBottom, Shader.TileMode.CLAMP)
        canvas.drawPath(inner, paint); paint.shader = null
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = dp(1.2f)
        paint.color = strokeColor
        canvas.drawPath(inner, paint)
    }

    override fun setAlpha(alpha: Int) {}
    override fun setColorFilter(colorFilter: ColorFilter?) {}
    @Suppress("OVERRIDE_DEPRECATION")
    override fun getOpacity(): Int = PixelFormat.TRANSLUCENT
}
