package com.printerstruk.app.print

import android.graphics.Bitmap
import android.graphics.Color
import android.graphics.Matrix
import android.graphics.pdf.PdfRenderer
import android.os.ParcelFileDescriptor
import com.printerstruk.app.printer.GrayImage
import com.printerstruk.app.printer.MonoImage
import java.io.File

/**
 * Mengubah halaman PDF (dokumen yang dikirim Chrome lewat sistem cetak Android) menjadi gambar abu-abu.
 * Halaman dirender per potongan (strip) supaya halaman panjang tidak menghabiskan memori.
 */
object PdfRasterizer {

    private const val STRIP_HEIGHT = 1024
    private const val MAX_PAGE_HEIGHT = 20000

    /**
     * @param renderWidth lebar hasil render dalam piksel.
     * @param onPage dipanggil untuk setiap halaman secara berurutan; kembalikan false untuk berhenti.
     */
    fun renderPages(file: File, renderWidth: Int, onPage: (GrayImage) -> Boolean) {
        val pfd = ParcelFileDescriptor.open(file, ParcelFileDescriptor.MODE_READ_ONLY)
        val renderer = try {
            PdfRenderer(pfd)
        } catch (e: Exception) {
            pfd.close()
            throw e
        }
        val strip = Bitmap.createBitmap(renderWidth, STRIP_HEIGHT, Bitmap.Config.ARGB_8888)
        val pixels = IntArray(renderWidth * STRIP_HEIGHT)
        try {
            for (index in 0 until renderer.pageCount) {
                val page = renderer.openPage(index)
                val gray: GrayImage
                try {
                    val scale = renderWidth.toFloat() / page.width
                    val fullHeight = (page.height * scale).toInt().coerceIn(1, MAX_PAGE_HEIGHT)
                    val data = ByteArray(renderWidth * fullHeight)
                    val matrix = Matrix()
                    var top = 0
                    while (top < fullHeight) {
                        val h = minOf(STRIP_HEIGHT, fullHeight - top)
                        strip.eraseColor(Color.WHITE)
                        matrix.setScale(scale, scale)
                        matrix.postTranslate(0f, -top.toFloat())
                        page.render(strip, null, matrix, PdfRenderer.Page.RENDER_MODE_FOR_PRINT)
                        strip.getPixels(pixels, 0, renderWidth, 0, 0, renderWidth, h)
                        val offset = top * renderWidth
                        for (i in 0 until renderWidth * h) {
                            data[offset + i] = MonoImage.luminance(pixels[i]).toInt().toByte()
                        }
                        top += h
                    }
                    gray = GrayImage(renderWidth, fullHeight, data)
                } finally {
                    page.close()
                }
                if (!onPage(gray)) break
            }
        } finally {
            strip.recycle()
            renderer.close()
            pfd.close()
        }
    }
}
