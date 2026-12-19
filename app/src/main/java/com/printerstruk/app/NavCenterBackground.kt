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

/**
 * Latar khusus menu Transaksi. Bentuk kapsul membulat yang sedikit menonjol,
 * sementara empat menu lain tetap sejajar pada garis navigasi yang sama.
 * Warna otomatis mengikuti resource mode siang/malam.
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
    private val outer = RectF()
    private val inner = RectF()
    private val clip = Path()

    override fun draw(canvas: Canvas) {
        val b = bounds
        if (b.width() <= 0 || b.height() <= 0) return
        val inset = dp(2f)
        outer.set(b.left + inset, b.top + inset, b.right - inset, b.bottom - inset)
        val radius = dp(28f)

        // Glow luar dan bingkai biru.
        paint.reset()
        paint.isAntiAlias = true
        paint.style = Paint.Style.FILL
        paint.color = glow
        canvas.drawRoundRect(outer, radius, radius, paint)

        paint.shader = LinearGradient(0f, outer.top, 0f, outer.bottom,
            ringTop, ringBottom, Shader.TileMode.CLAMP)
        canvas.drawRoundRect(outer, radius, radius, paint)
        paint.shader = null

        val border = dp(4f)
        inner.set(outer.left + border, outer.top + border, outer.right - border, outer.bottom - border)
        val innerRadius = dp(25f)
        paint.shader = LinearGradient(0f, inner.top, 0f, inner.bottom,
            coreTop, coreBottom, Shader.TileMode.CLAMP)
        canvas.drawRoundRect(inner, innerRadius, innerRadius, paint)
        paint.shader = null

        paint.style = Paint.Style.STROKE
        paint.strokeWidth = dp(1.2f)
        paint.color = strokeColor
        canvas.drawRoundRect(inner, innerRadius, innerRadius, paint)

        // Kilau lembut di bagian atas.
        paint.style = Paint.Style.FILL
        clip.reset()
        clip.addRoundRect(inner, innerRadius, innerRadius, Path.Direction.CW)
        val save = canvas.save()
        canvas.clipPath(clip)
        val shine = RectF(inner.left + dp(12f), inner.top, inner.right - dp(12f),
            inner.top + inner.height() * 0.48f)
        paint.shader = LinearGradient(0f, shine.top, 0f, shine.bottom,
            0x66FFFFFF, 0x00FFFFFF, Shader.TileMode.CLAMP)
        canvas.drawRoundRect(shine, dp(24f), dp(24f), paint)
        paint.shader = null
        canvas.restoreToCount(save)
    }

    override fun setAlpha(alpha: Int) {}
    override fun setColorFilter(colorFilter: ColorFilter?) {}
    @Suppress("OVERRIDE_DEPRECATION")
    override fun getOpacity(): Int = PixelFormat.TRANSLUCENT
}
