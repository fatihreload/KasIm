package com.printerstruk.app

import android.app.Activity
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import androidx.core.content.ContextCompat
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.android.material.card.MaterialCardView

/**
 * Mode Kaca: dasar warna mode malam, ditambah latar gradien dan kartu setengah transparan
 * dengan garis tepi tipis terang. Tidak memakai blur asli, jadi ringan di semua HP.
 * Kartu yang dibuat belakangan (daftar, hasil pencarian) ikut diberi gaya lewat [install].
 */
object GlassTheme {

    const val MODE = "glass"

    private val BG_START = 0xFF0B1030.toInt()
    private val BG_MID = 0xFF2B1A63.toInt()
    private val BG_END = 0xFF0F3A6B.toInt()

    private const val CARD_FILL = 0x1FFFFFFF      // putih 12%
    private const val CARD_STROKE = 0x3DFFFFFF    // putih 24%
    private const val BAR_FILL = 0x26FFFFFF       // putih 15%

    private fun dp(view: View, value: Int) = (value * view.resources.displayMetrics.density)

    private fun background() = GradientDrawable(
        GradientDrawable.Orientation.TL_BR, intArrayOf(BG_START, BG_MID, BG_END)
    )

    /** Memasang latar kaca dan menjaga kartu baru tetap bergaya kaca. Panggil sekali per Activity. */
    fun install(activity: Activity, root: ViewGroup) {
        root.background = background()
        activity.window.setBackgroundDrawable(background())
        activity.window.statusBarColor = BG_START
        activity.window.navigationBarColor = BG_END
        styleTree(root)

        val pending = Runnable { styleTree(root) }
        root.viewTreeObserver.addOnGlobalLayoutListener {
            root.removeCallbacks(pending)
            root.postDelayed(pending, 60L)
        }
    }

    private fun styleTree(view: View) {
        if (view.getTag(R.id.tag_glass_applied) != true) {
            when {
                view is MaterialCardView -> {
                    view.setCardBackgroundColor(CARD_FILL)
                    view.strokeColor = CARD_STROKE
                    view.strokeWidth = dp(view, 1).toInt().coerceAtLeast(1)
                    view.cardElevation = 0f
                    view.elevation = 0f
                    view.setTag(R.id.tag_glass_applied, true)
                }
                view is BottomNavigationView -> {
                    view.setBackgroundColor(BAR_FILL)
                    view.elevation = 0f
                    view.setTag(R.id.tag_glass_applied, true)
                }
                view.id == R.id.topBar -> {
                    view.background = GradientDrawable().apply {
                        setColor(BAR_FILL)
                        setStroke(dp(view, 1).toInt().coerceAtLeast(1), CARD_STROKE)
                        val r = dp(view, 26)
                        cornerRadii = floatArrayOf(0f, 0f, 0f, 0f, r, r, r, r)
                    }
                    view.elevation = 0f
                    view.setTag(R.id.tag_glass_applied, true)
                }
                view.id == R.id.tabProductActions -> {
                    // Tab + di bawah bilah judul: gaya kaca yang sama dengan bilah judul, garis atas disembunyikan.
                    val stroke = dp(view, 1).toInt().coerceAtLeast(1)
                    val r = dp(view, 22)
                    val shape = GradientDrawable().apply {
                        setColor(BAR_FILL)
                        setStroke(stroke, CARD_STROKE)
                        cornerRadii = floatArrayOf(0f, 0f, 0f, 0f, r, r, r, r)
                    }
                    view.background = android.graphics.drawable.LayerDrawable(arrayOf(shape)).apply {
                        setLayerInset(0, 0, -(stroke * 2), 0, 0)
                    }
                    view.setTag(R.id.tag_glass_applied, true)
                }
                view.id == R.id.imgHomeHeaderBg && view is ImageView -> {
                    // Latar header Beranda dibuat bening agar gradien kaca terlihat.
                    view.setImageDrawable(null)
                    view.setTag(R.id.tag_glass_applied, true)
                }
            }
        }
        if (view is ViewGroup) {
            for (i in 0 until view.childCount) styleTree(view.getChildAt(i))
        }
    }
}
