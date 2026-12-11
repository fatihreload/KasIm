package com.printerstruk.app

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.RectF
import android.util.AttributeSet
import android.view.MotionEvent
import android.view.ScaleGestureDetector
import android.view.View
import kotlin.math.max
import kotlin.math.min

/**
 * Tampilan untuk memotong gambar menjadi persegi: bingkai persegi tetap di tengah,
 * gambar bisa digeser (satu jari) dan di-zoom (cubit dua jari) di bawahnya.
 * Gambar selalu memenuhi bingkai, jadi hasil potongan tidak punya sisi kosong.
 */
class SquareCropView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null
) : View(context, attrs) {

    private var bitmap: Bitmap? = null
    private val matrix = Matrix()
    private val values = FloatArray(9)
    private val frame = RectF()
    private var minScale = 1f
    private var maxScale = 1f

    private val bitmapPaint = Paint(Paint.FILTER_BITMAP_FLAG or Paint.ANTI_ALIAS_FLAG)
    private val dimPaint = Paint().apply { color = Color.argb(150, 0, 0, 0) }
    private val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.WHITE
        style = Paint.Style.STROKE
        strokeWidth = resources.displayMetrics.density * 2f
    }
    private val gridPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.argb(110, 255, 255, 255)
        style = Paint.Style.STROKE
        strokeWidth = resources.displayMetrics.density
    }

    private var lastX = 0f
    private var lastY = 0f
    private var activePointerId = MotionEvent.INVALID_POINTER_ID

    private val scaleDetector = ScaleGestureDetector(context, object : ScaleGestureDetector.SimpleOnScaleGestureListener() {
        override fun onScale(detector: ScaleGestureDetector): Boolean {
            val current = currentScale()
            val target = (current * detector.scaleFactor).coerceIn(minScale, maxScale)
            val factor = target / current
            matrix.postScale(factor, factor, detector.focusX, detector.focusY)
            clampTranslation()
            invalidate()
            return true
        }
    })

    fun setBitmap(bmp: Bitmap) {
        bitmap = bmp
        resetToCover()
        invalidate()
    }

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)
        val margin = resources.displayMetrics.density * 12f
        val side = min(w, h) - 2 * margin
        val left = (w - side) / 2f
        val top = (h - side) / 2f
        frame.set(left, top, left + side, top + side)
        resetToCover()
    }

    /** Skala awal: gambar menutupi seluruh bingkai dan berada di tengah. */
    private fun resetToCover() {
        val bmp = bitmap ?: return
        if (frame.width() <= 0f) return
        minScale = max(frame.width() / bmp.width, frame.height() / bmp.height)
        maxScale = minScale * 5f
        matrix.reset()
        matrix.postScale(minScale, minScale)
        val dx = frame.centerX() - bmp.width * minScale / 2f
        val dy = frame.centerY() - bmp.height * minScale / 2f
        matrix.postTranslate(dx, dy)
    }

    private fun currentScale(): Float {
        matrix.getValues(values)
        return values[Matrix.MSCALE_X]
    }

    /** Menjaga agar gambar tidak bergeser sampai bingkai memperlihatkan sisi kosong. */
    private fun clampTranslation() {
        val bmp = bitmap ?: return
        val rect = RectF(0f, 0f, bmp.width.toFloat(), bmp.height.toFloat())
        matrix.mapRect(rect)
        var dx = 0f
        var dy = 0f
        if (rect.left > frame.left) dx = frame.left - rect.left
        if (rect.right < frame.right) dx = frame.right - rect.right
        if (rect.top > frame.top) dy = frame.top - rect.top
        if (rect.bottom < frame.bottom) dy = frame.bottom - rect.bottom
        matrix.postTranslate(dx, dy)
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        if (bitmap == null) return false
        parent?.requestDisallowInterceptTouchEvent(true)
        scaleDetector.onTouchEvent(event)
        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                activePointerId = event.getPointerId(0)
                lastX = event.x
                lastY = event.y
            }
            MotionEvent.ACTION_MOVE -> {
                if (!scaleDetector.isInProgress) {
                    val index = event.findPointerIndex(activePointerId)
                    if (index >= 0) {
                        val x = event.getX(index)
                        val y = event.getY(index)
                        matrix.postTranslate(x - lastX, y - lastY)
                        clampTranslation()
                        lastX = x
                        lastY = y
                        invalidate()
                    }
                }
            }
            MotionEvent.ACTION_POINTER_DOWN, MotionEvent.ACTION_POINTER_UP -> {
                // Setelah jumlah jari berubah, mulai ulang titik acuan agar gambar tidak melompat.
                val upIndex = if (event.actionMasked == MotionEvent.ACTION_POINTER_UP) event.actionIndex else -1
                val newIndex = (0 until event.pointerCount).firstOrNull { it != upIndex } ?: 0
                activePointerId = event.getPointerId(newIndex)
                lastX = event.getX(newIndex)
                lastY = event.getY(newIndex)
            }
            MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                activePointerId = MotionEvent.INVALID_POINTER_ID
                performClick()
            }
        }
        return true
    }

    override fun performClick(): Boolean = super.performClick()

    override fun onDraw(canvas: Canvas) {
        val bmp = bitmap ?: return
        canvas.drawBitmap(bmp, matrix, bitmapPaint)
        // Redupkan area di luar bingkai.
        canvas.drawRect(0f, 0f, width.toFloat(), frame.top, dimPaint)
        canvas.drawRect(0f, frame.bottom, width.toFloat(), height.toFloat(), dimPaint)
        canvas.drawRect(0f, frame.top, frame.left, frame.bottom, dimPaint)
        canvas.drawRect(frame.right, frame.top, width.toFloat(), frame.bottom, dimPaint)
        // Garis bantu sepertiga.
        val third = frame.width() / 3f
        for (i in 1..2) {
            canvas.drawLine(frame.left + third * i, frame.top, frame.left + third * i, frame.bottom, gridPaint)
            canvas.drawLine(frame.left, frame.top + third * i, frame.right, frame.top + third * i, gridPaint)
        }
        canvas.drawRect(frame, borderPaint)
    }

    /** Hasil potongan persegi berukuran [outSize] x [outSize] piksel. */
    fun getCropped(outSize: Int): Bitmap? {
        val bmp = bitmap ?: return null
        val out = Bitmap.createBitmap(outSize, outSize, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(out)
        val m = Matrix(matrix)
        m.postTranslate(-frame.left, -frame.top)
        val k = outSize / frame.width()
        m.postScale(k, k)
        canvas.drawColor(Color.WHITE)
        canvas.drawBitmap(bmp, m, bitmapPaint)
        return out
    }
}
