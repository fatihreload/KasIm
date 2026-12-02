package com.printerstruk.app.printer

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Color
import android.graphics.drawable.BitmapDrawable
import android.net.Uri
import android.widget.ImageView
import java.io.File
import java.io.FileOutputStream

/** Jembatan antara Bitmap Android dan [MonoImage]. */
object ImageUtils {

    private const val LOGO_FILE = "logo.png"

    /** Membaca gambar dari galeri dengan ukuran diperkecil agar hemat memori. */
    fun loadBitmap(context: Context, uri: Uri, maxSide: Int = 1600): Bitmap? {
        val resolver = context.contentResolver
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, bounds) }
        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null

        var sample = 1
        while (bounds.outWidth / (sample * 2) >= maxSide || bounds.outHeight / (sample * 2) >= maxSide) {
            sample *= 2
        }
        val options = BitmapFactory.Options().apply { inSampleSize = sample }
        return resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, options) }
    }

    /** Mengecilkan gambar ke [targetWidth] titik lalu mengubahnya menjadi hitam-putih. */
    fun toMono(src: Bitmap, targetWidth: Int, dither: Boolean, brightness: Int): MonoImage {
        val w = targetWidth.coerceAtLeast(8)
        val h = maxOf(1, (src.height.toLong() * w / src.width).toInt())
        val scaled = if (src.width == w && src.height == h) src else Bitmap.createScaledBitmap(src, w, h, true)
        val pixels = IntArray(w * h)
        scaled.getPixels(pixels, 0, w, 0, 0, w, h)
        if (scaled !== src) scaled.recycle()
        return MonoImage.fromArgb(pixels, w, h, dither, brightness)
    }

    fun toBitmap(img: MonoImage): Bitmap {
        val colors = IntArray(img.width * img.height) { if (img.pixels[it]) Color.BLACK else Color.WHITE }
        return Bitmap.createBitmap(colors, img.width, img.height, Bitmap.Config.ARGB_8888)
    }

    /** Menampilkan gambar hitam-putih dengan tepi tajam (tanpa efek blur saat diperbesar). */
    fun show(view: ImageView, img: MonoImage) {
        val drawable = BitmapDrawable(view.resources, toBitmap(img))
        drawable.setFilterBitmap(false)
        view.setImageDrawable(drawable)
    }

    fun saveLogo(context: Context, img: MonoImage) {
        val bmp = toBitmap(img)
        FileOutputStream(File(context.filesDir, LOGO_FILE)).use { bmp.compress(Bitmap.CompressFormat.PNG, 100, it) }
        bmp.recycle()
    }

    fun loadLogo(context: Context): MonoImage? {
        val file = File(context.filesDir, LOGO_FILE)
        if (!file.exists()) return null
        val bmp = BitmapFactory.decodeFile(file.absolutePath) ?: return null
        val pixels = IntArray(bmp.width * bmp.height)
        bmp.getPixels(pixels, 0, bmp.width, 0, 0, bmp.width, bmp.height)
        val img = MonoImage.fromArgb(pixels, bmp.width, bmp.height, dither = false)
        bmp.recycle()
        return img
    }

    fun deleteLogo(context: Context) {
        File(context.filesDir, LOGO_FILE).delete()
    }
}
