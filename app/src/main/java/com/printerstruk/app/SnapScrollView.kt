package com.printerstruk.app

import android.content.Context
import android.util.AttributeSet
import android.view.MotionEvent
import android.widget.HorizontalScrollView

/** Geser kiri/kanan per halaman penuh (lebar halaman = lebar tampilan ini). */
class SnapScrollView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null, defStyleAttr: Int = 0
) : HorizontalScrollView(context, attrs, defStyleAttr) {

    var onPageChanged: ((Int) -> Unit)? = null
    private var flung = false
    private var lastPage = -1

    private fun pageWidth() = width.coerceAtLeast(1)
    private fun maxPage(): Int = ((getChildAt(0)?.width ?: 0) / pageWidth() - 1).coerceAtLeast(0)

    fun currentPage(): Int = ((scrollX + pageWidth() / 2) / pageWidth()).coerceIn(0, maxPage())

    fun goToPage(page: Int, animate: Boolean = true) {
        val x = page.coerceIn(0, maxPage()) * pageWidth()
        if (animate) smoothScrollTo(x, 0) else scrollTo(x, 0)
    }

    override fun fling(velocityX: Int) {
        flung = true
        val w = pageWidth()
        val pos = scrollX.toFloat() / w
        val target = when {
            velocityX > 0 -> Math.floor(pos.toDouble()).toInt() + 1
            velocityX < 0 -> Math.ceil(pos.toDouble()).toInt() - 1
            else -> currentPage()
        }
        goToPage(target)
    }

    override fun onTouchEvent(ev: MotionEvent): Boolean {
        if (ev.actionMasked == MotionEvent.ACTION_DOWN) flung = false
        val handled = super.onTouchEvent(ev)
        if ((ev.actionMasked == MotionEvent.ACTION_UP || ev.actionMasked == MotionEvent.ACTION_CANCEL) && !flung) {
            goToPage(currentPage())
        }
        return handled
    }

    override fun onScrollChanged(l: Int, t: Int, oldl: Int, oldt: Int) {
        super.onScrollChanged(l, t, oldl, oldt)
        val page = currentPage()
        if (page != lastPage) {
            lastPage = page
            onPageChanged?.invoke(page)
        }
    }
}
