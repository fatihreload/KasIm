package com.printerstruk.app

import android.animation.Animator
import android.animation.AnimatorListenerAdapter
import android.animation.ObjectAnimator
import android.animation.PropertyValuesHolder
import android.animation.ValueAnimator
import android.app.Activity
import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.drawable.GradientDrawable
import android.util.TypedValue
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.ViewConfiguration
import android.view.ViewGroup
import android.view.animation.AccelerateInterpolator
import android.view.animation.DecelerateInterpolator
import android.view.animation.LinearInterpolator
import android.view.animation.OvershootInterpolator
import android.view.animation.PathInterpolator
import android.webkit.WebView
import android.widget.AbsListView
import android.widget.CompoundButton
import android.widget.EditText
import android.widget.FrameLayout
import android.widget.SeekBar
import android.widget.TextView
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.core.view.doOnLayout
import kotlin.math.hypot
import kotlin.math.max

/**
 * Semua animasi antarmuka dikumpulkan di sini supaya durasi dan gayanya seragam.
 *
 * Ringkasan:
 *  - Membuka menu ........ [toggleMenu]        fade + slide
 *  - Tombol ditekan ...... [PressScale]        scale kecil
 *  - Kartu dashboard ..... [staggerIn]         fade-in bertahap
 *  - Pindah halaman ...... [pageIn]            slide halus
 *  - Membuka dialog ...... res/anim/dialog_*   zoom + fade (diatur lewat tema)
 *  - Angka penjualan ..... [countUp]           count-up
 *  - Notifikasi .......... [banner]            slide dari atas
 *  - Loading ............. [skeleton]          skeleton shimmer
 *  - Ganti siang/malam ... MainActivity        transisi warna lembut (cross-fade)
 *
 * Semua animasi mengikuti pengaturan "Skala durasi animasi" di HP; bila animasi
 * dimatikan di Opsi Pengembang/aksesibilitas, perubahan langsung selesai tanpa gerak.
 */
object Motion {

    /** Kurva "fast out, slow in" bawaan Material. */
    private val smooth = PathInterpolator(0.4f, 0f, 0.2f, 1f)

    private fun density(v: View) = v.resources.displayMetrics.density

    /** Mengambil animator milik View dalam keadaan bersih (tanpa sisa delay/listener lama). */
    private fun fresh(v: View) = v.animate().apply {
        cancel()
        setStartDelay(0L)
        setListener(null)
    }

    /** Mengembalikan View ke keadaan normal (dipakai bila animasi dibatalkan di tengah jalan). */
    fun reset(v: View) {
        v.animate().cancel()
        v.alpha = 1f
        v.translationX = 0f
        v.translationY = 0f
    }

    // ---------------------------------------------------------------------------------
    // Membuka menu: fade + slide
    // ---------------------------------------------------------------------------------

    /** Membuka/menutup panel menu yang bisa dilipat dengan fade + geser pendek. */
    fun toggleMenu(panel: View) {
        val pending = panel.getTag(R.id.tag_menu_anim) as? Boolean
        // Bila animasi sedang berjalan, ketukan berikutnya membalik arahnya.
        val opening = pending?.not() ?: (panel.visibility != View.VISIBLE)
        panel.setTag(R.id.tag_menu_anim, opening)
        val d = density(panel)
        if (opening) {
            if (panel.visibility != View.VISIBLE) {
                panel.alpha = 0f
                panel.translationY = -14f * d
                panel.visibility = View.VISIBLE
            }
            fresh(panel).alpha(1f).translationY(0f)
                .setDuration(240L).setInterpolator(smooth)
                .withEndAction { panel.setTag(R.id.tag_menu_anim, null) }
                .start()
        } else {
            fresh(panel).alpha(0f).translationY(-10f * d)
                .setDuration(160L).setInterpolator(AccelerateInterpolator())
                .withEndAction {
                    panel.visibility = View.GONE
                    panel.alpha = 1f
                    panel.translationY = 0f
                    panel.setTag(R.id.tag_menu_anim, null)
                }
                .start()
        }
    }

    // ---------------------------------------------------------------------------------
    // Perpindahan halaman: slide halus
    // ---------------------------------------------------------------------------------

    /** Konten halaman masuk dari kanan (maju) atau dari kiri (kembali) sambil memudar masuk. */
    fun pageIn(content: View, forward: Boolean) {
        val d = density(content)
        content.alpha = 0f
        content.translationX = (if (forward) 28f else -28f) * d
        fresh(content).alpha(1f).translationX(0f)
            .setDuration(280L).setInterpolator(smooth)
            .start()
    }

    // ---------------------------------------------------------------------------------
    // Kartu dashboard: fade-in bertahap
    // ---------------------------------------------------------------------------------

    /** Kartu muncul satu per satu dari atas ke bawah (naik 18dp sambil memudar masuk). */
    fun staggerIn(views: List<View>, stepMs: Long = 55L) {
        val d = views.firstOrNull()?.let { density(it) } ?: return
        views.forEachIndexed { index, v ->
            v.alpha = 0f
            v.translationY = 18f * d
            fresh(v).alpha(1f).translationY(0f)
                .setStartDelay(index * stepMs)
                .setDuration(320L)
                .setInterpolator(DecelerateInterpolator(1.8f))
                .withEndAction { v.animate().setStartDelay(0L) }
                .start()
        }
    }

    // ---------------------------------------------------------------------------------
    // Angka penjualan: count-up
    // ---------------------------------------------------------------------------------

    /**
     * Menghitung naik angka di [view] dari nilai yang sedang tampil menuju [target].
     * Pertama kali tampil dimulai dari 0. [format] mengubah angka menjadi teks.
     */
    fun countUp(view: TextView, target: Long, durationMs: Long = 700L, format: (Long) -> String) {
        val from = view.getTag(R.id.tag_count_value) as? Long ?: 0L
        (view.getTag(R.id.tag_count_anim) as? ValueAnimator)?.cancel()
        view.setTag(R.id.tag_count_anim, null)
        if (from == target) {
            view.text = format(target)
            view.setTag(R.id.tag_count_value, target)
            return
        }
        val anim = ValueAnimator.ofFloat(0f, 1f).apply {
            duration = durationMs
            interpolator = DecelerateInterpolator(2f)
            addUpdateListener { a ->
                val value = from + ((target - from).toDouble() * (a.animatedValue as Float)).toLong()
                view.text = format(value)
                view.setTag(R.id.tag_count_value, value)
            }
            addListener(object : AnimatorListenerAdapter() {
                private var cancelled = false
                override fun onAnimationCancel(animation: Animator) { cancelled = true }
                override fun onAnimationEnd(animation: Animator) {
                    if (cancelled) return
                    view.text = format(target)
                    view.setTag(R.id.tag_count_value, target)
                    view.setTag(R.id.tag_count_anim, null)
                }
            })
        }
        view.setTag(R.id.tag_count_anim, anim)
        anim.start()
    }

    // ---------------------------------------------------------------------------------
    // Notifikasi: slide dari atas
    // ---------------------------------------------------------------------------------

    /**
     * Pengganti Toast: banner meluncur dari atas layar, tertahan sebentar, lalu naik lagi.
     * Ketuk banner untuk menutupnya lebih cepat.
     *
     * Bila ada dialog yang sedang terbuka di atas layar (Activity tidak memegang fokus),
     * banner akan tertutup bayangan dialog, jadi pesan dialihkan ke Toast biasa.
     */
    fun banner(activity: Activity, message: CharSequence) {
        if (activity.isFinishing || activity.isDestroyed) return
        if (!activity.hasWindowFocus()) {
            Toast.makeText(activity, message, Toast.LENGTH_SHORT).show()
            return
        }
        val content = activity.findViewById<ViewGroup>(android.R.id.content) ?: run {
            Toast.makeText(activity, message, Toast.LENGTH_SHORT).show()
            return
        }
        content.findViewById<View>(R.id.kasim_top_banner)?.let { old ->
            old.animate().cancel()
            content.removeView(old)
        }

        val d = density(content)
        val banner = TextView(activity).apply {
            id = R.id.kasim_top_banner
            text = message
            maxLines = 3
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f)
            setTypeface(typeface, android.graphics.Typeface.BOLD)
            setTextColor(ContextCompat.getColor(activity, R.color.on_brand))
            gravity = Gravity.CENTER_VERTICAL
            setPadding((16 * d).toInt(), (13 * d).toInt(), (16 * d).toInt(), (13 * d).toInt())
            background = GradientDrawable().apply {
                cornerRadius = 16f * d
                setColor(ContextCompat.getColor(activity, R.color.brand))
            }
            elevation = 12f * d
            accessibilityLiveRegion = View.ACCESSIBILITY_LIVE_REGION_POLITE
            alpha = 0f // tersembunyi sampai ukurannya diketahui
        }
        val lp = FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.TOP
        ).apply {
            val side = (12 * d).toInt()
            setMargins(side, (10 * d).toInt(), side, 0)
        }
        content.addView(banner, lp)

        banner.doOnLayout {
            banner.translationY = -(banner.height + lp.topMargin).toFloat()
            banner.alpha = 1f
            fresh(banner).translationY(0f)
                .setDuration(320L).setInterpolator(OvershootInterpolator(0.9f))
                .start()
            val hold = (1700L + message.length * 25L).coerceAtMost(4500L)
            banner.postDelayed({ dismissBanner(banner) }, 320L + hold)
        }
        banner.setOnClickListener { dismissBanner(banner) }
    }

    private fun dismissBanner(banner: View) {
        val parent = banner.parent as? ViewGroup ?: return
        banner.isClickable = false
        val d = density(banner)
        fresh(banner).translationY(-(banner.height + 24f * d)).alpha(0f)
            .setDuration(220L).setInterpolator(AccelerateInterpolator())
            .withEndAction { parent.removeView(banner) }
            .start()
    }

    // ---------------------------------------------------------------------------------
    // Loading: skeleton shimmer
    // ---------------------------------------------------------------------------------

    /** Pegangan untuk membatalkan skeleton yang dijadwalkan/ditampilkan. */
    class SkeletonHandle internal constructor(
        private val container: ViewGroup,
        private val rows: Int,
        private val onShow: (() -> Unit)?
    ) {
        private var view: SkeletonView? = null
        private var cancelled = false
        private val showRunnable = Runnable {
            if (cancelled) return@Runnable
            val v = SkeletonView(container.context, rows)
            view = v
            container.addView(v, ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT))
            onShow?.invoke()
        }

        internal fun start(delayMs: Long) { container.postDelayed(showRunnable, delayMs) }

        /** Menghapus skeleton (atau membatalkan jadwalnya bila data sudah datang lebih dulu). */
        fun cancel() {
            cancelled = true
            container.removeCallbacks(showRunnable)
            view?.let { container.removeView(it) }
            view = null
        }
    }

    /**
     * Menampilkan baris skeleton berkilau di [container] bila data belum tiba setelah [delayMs].
     * Penundaan mencegah skeleton berkedip saat data lokal termuat sangat cepat.
     */
    fun skeleton(
        container: ViewGroup,
        rows: Int = 3,
        delayMs: Long = 160L,
        onShow: (() -> Unit)? = null
    ): SkeletonHandle = SkeletonHandle(container, rows, onShow).also { it.start(delayMs) }

    /** Kerangka baris daftar (ikon bulat + dua baris teks + angka di kanan) dengan kilau bergerak. */
    class SkeletonView(context: Context, private val rows: Int) : View(context) {
        private val d = resources.displayMetrics.density
        private val rowHeight = 64f * d
        private val shapes = Path()
        private val basePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = ContextCompat.getColor(context, R.color.text_secondary)
            alpha = 38
        }
        private val shimmerPaint = Paint(Paint.ANTI_ALIAS_FLAG)
        private val shimmerMatrix = Matrix()
        private val band = 160f * d
        private var shader: LinearGradient? = null
        private var progress = 0f
        private var animator: ValueAnimator? = null

        init {
            contentDescription = "Memuat data"
            importantForAccessibility = IMPORTANT_FOR_ACCESSIBILITY_YES
        }

        override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
            setMeasuredDimension(
                getDefaultSize(suggestedMinimumWidth, widthMeasureSpec),
                (rows * rowHeight).toInt()
            )
        }

        override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
            shapes.reset()
            val pad = 16f * d
            val radius = 6f * d
            val rect = RectF()
            for (i in 0 until rows) {
                val top = i * rowHeight
                val cy = top + rowHeight / 2f
                shapes.addCircle(pad + 20f * d, cy, 20f * d, Path.Direction.CW)
                val textLeft = pad + 40f * d + 14f * d
                val rightBar = 64f * d
                val textWidth = w - textLeft - pad - rightBar - 12f * d
                rect.set(textLeft, cy - 15f * d, textLeft + textWidth * 0.8f, cy - 3f * d)
                shapes.addRoundRect(rect, radius, radius, Path.Direction.CW)
                rect.set(textLeft, cy + 5f * d, textLeft + textWidth * 0.5f, cy + 15f * d)
                shapes.addRoundRect(rect, radius, radius, Path.Direction.CW)
                rect.set(w - pad - rightBar, cy - 7f * d, w - pad, cy + 7f * d)
                shapes.addRoundRect(rect, radius, radius, Path.Direction.CW)
            }
            shader = LinearGradient(
                0f, 0f, band, 0f,
                intArrayOf(Color.TRANSPARENT, Color.argb(120, 255, 255, 255), Color.TRANSPARENT),
                floatArrayOf(0f, 0.5f, 1f), Shader.TileMode.CLAMP
            )
            shimmerPaint.shader = shader
        }

        override fun onDraw(canvas: Canvas) {
            canvas.drawPath(shapes, basePaint)
            val s = shader ?: return
            // Pita cahaya bergerak dari kiri (di luar layar) ke kanan melewati seluruh lebar.
            shimmerMatrix.setTranslate(-band + (width + band) * progress, 0f)
            s.setLocalMatrix(shimmerMatrix)
            canvas.drawPath(shapes, shimmerPaint)
        }

        override fun onAttachedToWindow() {
            super.onAttachedToWindow()
            animator = ValueAnimator.ofFloat(0f, 1f).apply {
                duration = 1300L
                repeatCount = ValueAnimator.INFINITE
                interpolator = LinearInterpolator()
                addUpdateListener { progress = it.animatedValue as Float; invalidate() }
                start()
            }
        }

        override fun onDetachedFromWindow() {
            animator?.cancel()
            animator = null
            super.onDetachedFromWindow()
        }
    }

    // ---------------------------------------------------------------------------------
    // Tombol ditekan: scale kecil
    // ---------------------------------------------------------------------------------

    /**
     * Memberi efek mengecil sesaat pada tombol/kartu/baris yang disentuh, tanpa perlu
     * memasang listener di setiap View. Dipanggil dari Activity.dispatchTouchEvent().
     * Jari yang bergeser jauh (menggulir) langsung melepas efeknya.
     */
    class PressScale(private val activity: Activity) {
        private var target: View? = null
        private var running: ObjectAnimator? = null
        private var downX = 0f
        private var downY = 0f
        private val slop by lazy { ViewConfiguration.get(activity).scaledTouchSlop }

        fun onTouch(ev: MotionEvent) {
            when (ev.actionMasked) {
                MotionEvent.ACTION_DOWN -> {
                    release()
                    downX = ev.rawX
                    downY = ev.rawY
                    val decor = activity.window?.decorView ?: return
                    findTarget(decor, decor, ev.rawX, ev.rawY)?.let {
                        target = it
                        animateTo(it, scaleFor(it), 90L, DecelerateInterpolator())
                    }
                }
                MotionEvent.ACTION_MOVE ->
                    if (target != null && hypot(ev.rawX - downX, ev.rawY - downY) > slop) release()
                MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> release()
            }
        }

        private fun release() {
            val v = target ?: return
            target = null
            animateTo(v, 1f, 170L, OvershootInterpolator(2.2f))
        }

        private fun animateTo(v: View, scale: Float, durationMs: Long, ip: android.animation.TimeInterpolator) {
            running?.cancel()
            running = ObjectAnimator.ofPropertyValuesHolder(
                v,
                PropertyValuesHolder.ofFloat(View.SCALE_X, scale),
                PropertyValuesHolder.ofFloat(View.SCALE_Y, scale)
            ).apply {
                duration = durationMs
                interpolator = ip
                start()
            }
        }

        private fun scaleFor(v: View): Float {
            val d = density(v)
            val longest = max(v.width, v.height) / d
            return when {
                longest < 160f -> 0.93f   // ikon, tile, tombol kecil
                longest < 300f -> 0.96f   // tombol lebar sedang
                else -> 0.98f             // kartu dan baris selebar layar
            }
        }

        /** Mencari View yang bisa diketuk paling dalam di titik sentuh (urutan teratas lebih dulu). */
        private fun findTarget(decor: View, v: View, rx: Float, ry: Float): View? {
            if (v.visibility != View.VISIBLE) return null
            val loc = IntArray(2)
            v.getLocationOnScreen(loc)
            if (rx < loc[0] || rx > loc[0] + v.width || ry < loc[1] || ry > loc[1] + v.height) return null
            if (v is ViewGroup) {
                for (i in v.childCount - 1 downTo 0) {
                    findTarget(decor, v.getChildAt(i), rx, ry)?.let { return it }
                }
            }
            return if (isPressable(decor, v)) v else null
        }

        private fun isPressable(decor: View, v: View): Boolean {
            if (!v.isEnabled || !(v.isClickable || v.isLongClickable)) return false
            if (v is AbsListView || v is EditText || v is WebView || v is SeekBar || v is CompoundButton) return false
            // Lapisan layar penuh (mis. penutup transisi tema) tidak ikut mengecil.
            if (v.width >= decor.width * 0.95f && v.height >= decor.height * 0.5f) return false
            return true
        }
    }
}
