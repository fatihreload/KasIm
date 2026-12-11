package com.printerstruk.app.store

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.Path
import android.graphics.Shader
import android.graphics.Movie
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Drawable
import android.os.SystemClock
import android.media.ExifInterface
import android.net.Uri
import java.io.File
import java.util.Random

/**
 * Latar belakang aplikasi: 10 tema gradasi, 5 foto contoh JPG/PNG, 5 GIF animasi,
 * atau gambar milik pengguna yang diunggah dari galeri. Pilihan disimpan per HP.
 */
class AppBackgroundStore(context: Context) {

    private val appContext = context.applicationContext
    private val prefs = appContext.getSharedPreferences("app_background", Context.MODE_PRIVATE)
    private val jpgFile = File(appContext.filesDir, "app_background.jpg")
    private val pngFile = File(appContext.filesDir, "app_background.png")
    private val gifFile = File(appContext.filesDir, "app_background.gif")
    private val file: File get() = when (prefs.getString(KEY_FORMAT, "jpg")) {
        "png" -> pngFile
        "gif" -> gifFile
        else -> jpgFile
    }
    private val cache = HashMap<String, Bitmap>()

    class Sample(val name: String, val top: Int, val mid: Int, val soft: Int, val light: Int)

    /** -1 = bawaan aplikasi, 0..9 = contoh, CUSTOM = gambar unggahan. */
    var selected: Int
        get() = prefs.getInt(KEY_SELECTED, DEFAULT).let { if (it == CUSTOM && !hasCustom()) DEFAULT else it }
        private set(value) { prefs.edit().putInt(KEY_SELECTED, value).apply() }

    fun hasCustom(): Boolean = file.exists() && file.length() > 0L

    fun selectDefault() { selected = DEFAULT }

    fun saveCustomSelected() { if (hasCustom()) selected = CUSTOM }

    fun selectSample(index: Int) { if (index in 0 until sampleCount()) selected = index }

    /** Menyimpan hanya JPEG/JPG, PNG, atau GIF. GIF disimpan utuh agar animasinya tetap bergerak. */
    fun saveCustom(uri: Uri) {
        val mime = appContext.contentResolver.getType(uri)?.lowercase().orEmpty()
        val ext = (uri.lastPathSegment ?: "").substringAfterLast('.', "").lowercase()
        val format = when {
            mime == "image/gif" || ext == "gif" -> "gif"
            mime == "image/png" || ext == "png" -> "png"
            mime == "image/jpeg" || mime == "image/jpg" || ext in listOf("jpg", "jpeg") -> "jpg"
            else -> throw IllegalArgumentException("Format tidak didukung. Pilih JPG, PNG, atau GIF.")
        }
        val target = when (format) { "gif" -> gifFile; "png" -> pngFile; else -> jpgFile }
        val staging = File(appContext.filesDir, "app_background.$format.tmp")
        try {
            if (format == "gif") {
                appContext.contentResolver.openInputStream(uri)?.use { input -> staging.outputStream().use { output -> input.copyTo(output) } }
                    ?: throw IllegalArgumentException("File gambar tidak dapat dibuka")
                val movie = staging.inputStream().use { Movie.decodeStream(it) }
                if (movie == null || movie.width() <= 0 || movie.height() <= 0) throw IllegalArgumentException("GIF tidak dapat dibaca")
            } else {
                val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                appContext.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, bounds) }
                if (bounds.outWidth <= 0 || bounds.outHeight <= 0) throw IllegalArgumentException("Gambar tidak dapat dibaca")
                var sample = 1
                while (maxOf(bounds.outWidth, bounds.outHeight) / (sample * 2) >= MAX_SIDE) sample *= 2
                val opts = BitmapFactory.Options().apply { inSampleSize = sample }
                var bitmap = appContext.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, opts) }
                    ?: throw IllegalArgumentException("Gambar tidak dapat dibaca")
                try {
                    if (format == "jpg") {
                        val orientation = runCatching {
                            appContext.contentResolver.openInputStream(uri)?.use {
                                ExifInterface(it).getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL)
                            }
                        }.getOrNull() ?: ExifInterface.ORIENTATION_NORMAL
                        val matrix = Matrix()
                        when (orientation) {
                            ExifInterface.ORIENTATION_ROTATE_90 -> matrix.postRotate(90f)
                            ExifInterface.ORIENTATION_ROTATE_180 -> matrix.postRotate(180f)
                            ExifInterface.ORIENTATION_ROTATE_270 -> matrix.postRotate(270f)
                            ExifInterface.ORIENTATION_FLIP_HORIZONTAL -> matrix.postScale(-1f, 1f)
                            ExifInterface.ORIENTATION_FLIP_VERTICAL -> matrix.postScale(1f, -1f)
                        }
                        if (!matrix.isIdentity) {
                            val rotated = Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true)
                            if (rotated !== bitmap) bitmap.recycle()
                            bitmap = rotated
                        }
                    }
                    staging.outputStream().use { out ->
                        val compression = if (format == "png") Bitmap.CompressFormat.PNG else Bitmap.CompressFormat.JPEG
                        if (!bitmap.compress(compression, 90, out)) throw IllegalStateException("Gagal menyimpan gambar")
                    }
                } finally { bitmap.recycle() }
            }
            if (!staging.renameTo(target)) staging.copyTo(target, overwrite = true)
            listOf(jpgFile, pngFile, gifFile).filter { it != target }.forEach { it.delete() }
            prefs.edit().putString(KEY_FORMAT, format).apply()
        } finally { staging.delete() }
        synchronized(cache) { cache.remove("custom")?.recycle() }
        selected = CUSTOM
    }

    fun isCustomGif(): Boolean = hasCustom() && prefs.getString(KEY_FORMAT, "jpg") == "gif"

    /** Drawable untuk latar belakang; GIF dianimasikan tanpa library tambahan. */
    fun loadCustomDrawable(): Drawable? {
        if (!hasCustom()) return null
        if (isCustomGif()) {
            val movie = runCatching { gifFile.inputStream().use { Movie.decodeStream(it) } }.getOrNull() ?: return null
            return MovieBackgroundDrawable(movie)
        }
        val bitmap = loadCustom() ?: return null
        return BitmapDrawable(appContext.resources, bitmap)
    }

    private class MovieBackgroundDrawable(private val movie: Movie) : Drawable() {
        private val paint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
        private var startedAt = 0L
        override fun draw(canvas: Canvas) {
            val b = bounds
            if (b.isEmpty) return
            if (startedAt == 0L) startedAt = SystemClock.uptimeMillis()
            val duration = movie.duration().takeIf { it > 0 } ?: 1000
            val rel = ((SystemClock.uptimeMillis() - startedAt) % duration).toInt()
            movie.setTime(rel)
            val sx = b.width().toFloat() / movie.width().coerceAtLeast(1)
            val sy = b.height().toFloat() / movie.height().coerceAtLeast(1)
            val scale = maxOf(sx, sy)
            val w = movie.width() * scale; val h = movie.height() * scale
            canvas.save(); canvas.clipRect(b)
            canvas.translate(b.left + (b.width() - w) / 2f, b.top + (b.height() - h) / 2f)
            canvas.scale(scale, scale); movie.draw(canvas, 0f, 0f, paint); canvas.restore()
            invalidateSelf()
            scheduleSelf({ invalidateSelf() }, SystemClock.uptimeMillis() + 16)
        }
        override fun setAlpha(alpha: Int) { paint.alpha = alpha }
        override fun setColorFilter(colorFilter: android.graphics.ColorFilter?) { paint.colorFilter = colorFilter }
        @Suppress("OVERRIDE_DEPRECATION") override fun getOpacity(): Int = android.graphics.PixelFormat.TRANSLUCENT
    }

    fun deleteCustom() {
        listOf(jpgFile, pngFile, gifFile).forEach { it.delete() }
        prefs.edit().remove(KEY_FORMAT).apply()
        synchronized(cache) { cache.remove("custom")?.recycle() }
        if (prefs.getInt(KEY_SELECTED, DEFAULT) == CUSTOM) selected = DEFAULT
    }

    /** Gambar latar yang sedang dipakai; null bila memakai latar bawaan. */
    fun loadSelected(width: Int, height: Int): Bitmap? = when (val s = selected) {
        DEFAULT -> null
        CUSTOM -> loadCustom()
        else -> sample(s, width, height)
    }

    fun loadCustom(): Bitmap? = synchronized(cache) {
        cache["custom"]?.let { if (!it.isRecycled) return it }
        val bmp = (if (isCustomGif()) {
            runCatching { gifFile.inputStream().use { input -> Movie.decodeStream(input)?.let { movie ->
                val frame = Bitmap.createBitmap(movie.width().coerceAtLeast(1), movie.height().coerceAtLeast(1), Bitmap.Config.ARGB_8888)
                movie.setTime(0); movie.draw(Canvas(frame), 0f, 0f); frame
            } } }.getOrNull()
        } else runCatching { BitmapFactory.decodeFile(file.absolutePath) }.getOrNull()) ?: return null
        cache["custom"] = bmp
        bmp
    }

    fun isSampleGif(index: Int = selected): Boolean = index in (SAMPLES.size + SAMPLE_IMAGE_NAMES.size) until sampleCount()

    fun sampleCount(): Int = SAMPLES.size + SAMPLE_IMAGE_NAMES.size + SAMPLE_GIF_NAMES.size

    fun sampleName(index: Int): String = when {
        index in SAMPLES.indices -> SAMPLES[index].name
        index in SAMPLES.size until (SAMPLES.size + SAMPLE_IMAGE_NAMES.size) -> "Foto • ${SAMPLE_IMAGE_NAMES[index - SAMPLES.size]}"
        index in (SAMPLES.size + SAMPLE_IMAGE_NAMES.size) until sampleCount() -> "GIF • ${SAMPLE_GIF_NAMES[index - SAMPLES.size - SAMPLE_IMAGE_NAMES.size]}"
        else -> "Contoh"
    }

    fun sample(index: Int, width: Int, height: Int): Bitmap = synchronized(cache) {
        val key = "s$index:$width:$height"
        cache[key]?.let { if (!it.isRecycled) return it }
        val bmp = when {
            index in SAMPLES.indices -> render(SAMPLES[index], index, width, height)
            index in SAMPLES.size until (SAMPLES.size + SAMPLE_IMAGE_NAMES.size) -> {
                val asset = SAMPLE_IMAGE_FILES[index - SAMPLES.size]
                appContext.assets.open("background_samples/$asset").use { input ->
                    BitmapFactory.decodeStream(input)?.let { source ->
                        val scaled = Bitmap.createScaledBitmap(source, width, height, true)
                        if (scaled !== source) source.recycle()
                        scaled
                    }
                } ?: render(SAMPLES[0], index, width, height)
            }
            isSampleGif(index) -> sampleGifFrame(index, width, height)
            else -> render(SAMPLES[0], index, width, height)
        }
        cache[key] = bmp
        bmp
    }

    fun loadSampleDrawable(index: Int = selected): Drawable? {
        if (!isSampleGif(index)) return null
        val asset = SAMPLE_GIF_FILES[index - SAMPLES.size - SAMPLE_IMAGE_NAMES.size]
        val movie = runCatching { appContext.assets.open("background_samples/$asset").use { Movie.decodeStream(it) } }.getOrNull() ?: return null
        return MovieBackgroundDrawable(movie)
    }

    private fun sampleGifFrame(index: Int, width: Int, height: Int): Bitmap {
        val asset = SAMPLE_GIF_FILES[index - SAMPLES.size - SAMPLE_IMAGE_NAMES.size]
        val movie = appContext.assets.open("background_samples/$asset").use { Movie.decodeStream(it) }
            ?: return render(SAMPLES[0], index, width, height)
        val frame = Bitmap.createBitmap(movie.width().coerceAtLeast(1), movie.height().coerceAtLeast(1), Bitmap.Config.ARGB_8888)
        movie.setTime(0); movie.draw(Canvas(frame), 0f, 0f)
        val scaled = Bitmap.createScaledBitmap(frame, width, height, true)
        if (scaled !== frame) frame.recycle()
        return scaled
    }

    private fun render(s: Sample, index: Int, w: Int, h: Int): Bitmap {
        val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val c = Canvas(bmp)
        val paint = Paint(Paint.ANTI_ALIAS_FLAG)
        paint.shader = LinearGradient(
            0f, 0f, 0f, h.toFloat(),
            intArrayOf(s.top, s.mid, s.soft, s.light), floatArrayOf(0f, 0.42f, 0.72f, 1f), Shader.TileMode.CLAMP
        )
        c.drawRect(0f, 0f, w.toFloat(), h.toFloat(), paint)
        paint.shader = null
        val rnd = Random(1000L + index * 37L)
        val fw = w.toFloat(); val fh = h.toFloat()
        // Lingkaran lembut
        repeat(4) {
            paint.color = Color.argb(14 + rnd.nextInt(14), 255, 255, 255)
            c.drawCircle(rnd.nextFloat() * fw, rnd.nextFloat() * fh * 0.7f, fw * (0.18f + rnd.nextFloat() * 0.3f), paint)
        }
        when (index % 3) {
            0 -> { // pita diagonal
                paint.color = Color.argb(20, 255, 255, 255)
                val p = Path().apply {
                    moveTo(0f, fh * 0.30f); lineTo(fw, fh * 0.14f); lineTo(fw, fh * 0.22f); lineTo(0f, fh * 0.40f); close()
                }
                c.drawPath(p, paint)
            }
            1 -> { // gelombang
                paint.color = Color.argb(22, 255, 255, 255)
                val p = Path().apply {
                    moveTo(0f, fh * 0.34f)
                    cubicTo(fw * 0.3f, fh * 0.24f, fw * 0.65f, fh * 0.46f, fw, fh * 0.32f)
                    lineTo(fw, fh * 0.42f)
                    cubicTo(fw * 0.65f, fh * 0.56f, fw * 0.3f, fh * 0.34f, 0f, fh * 0.46f)
                    close()
                }
                c.drawPath(p, paint)
            }
            else -> { // titik-titik
                paint.color = Color.argb(26, 255, 255, 255)
                val gap = fw / 9f
                var y = gap
                while (y < fh * 0.55f) {
                    var x = gap / 2f
                    while (x < fw) { c.drawCircle(x, y, fw * 0.006f, paint); x += gap }
                    y += gap
                }
            }
        }
        return bmp
    }

    companion object {
        const val DEFAULT = -1
        const val CUSTOM = 100
        private const val KEY_SELECTED = "selected"
        private const val KEY_FORMAT = "custom_format"
        private const val MAX_SIDE = 1600

        // Nama dan berkas aset contoh foto serta GIF di assets/background_samples.
        val SAMPLE_IMAGE_NAMES = listOf("Alam", "Neon", "Bunga", "Pantai", "Elegan")
        val SAMPLE_IMAGE_FILES = listOf(
            "sample_1_alam.jpg",
            "sample_2_neon.png",
            "sample_3_bunga.jpg",
            "sample_4_pantai.png",
            "sample_5_elegan.jpg"
        )
        val SAMPLE_GIF_NAMES = listOf("Partikel", "Love", "Daun", "Kupu-Kupu", "Galaksi")
        val SAMPLE_GIF_FILES = listOf(
            "sample_gif_1_alam.gif",
            "sample_gif_2_neon.gif",
            "sample_gif_3_bunga.gif",
            "sample_gif_4_pantai.gif",
            "sample_gif_5_elegan.gif"
        )

        val SAMPLES: List<Sample> = listOf(
            Sample("Biru Samudra", 0xFF0B3AD0.toInt(), 0xFF2F66F0.toInt(), 0xFF9DBBF9.toInt(), 0xFFEEF3FC.toInt()),
            Sample("Hijau Daun", 0xFF0B5D3B.toInt(), 0xFF1E9461.toInt(), 0xFFA6DDC1.toInt(), 0xFFEEF8F2.toInt()),
            Sample("Ungu Senja", 0xFF3A1B8C.toInt(), 0xFF6B45D6.toInt(), 0xFFC3B2F0.toInt(), 0xFFF3F0FC.toInt()),
            Sample("Oranye Fajar", 0xFFB23A05.toInt(), 0xFFEE7A1F.toInt(), 0xFFF9CFA3.toInt(), 0xFFFDF4EA.toInt()),
            Sample("Merah Marun", 0xFF6E0F1F.toInt(), 0xFFB4283C.toInt(), 0xFFE9A8B2.toInt(), 0xFFFBEFF1.toInt()),
            Sample("Tosca Laut", 0xFF06596B.toInt(), 0xFF139DB5.toInt(), 0xFF9ADCE7.toInt(), 0xFFEAF7FA.toInt()),
            Sample("Pink Sakura", 0xFF9B1F59.toInt(), 0xFFE0568F.toInt(), 0xFFF5B8D2.toInt(), 0xFFFDF0F6.toInt()),
            Sample("Abu Grafit", 0xFF1F2937.toInt(), 0xFF475569.toInt(), 0xFFB7C0CC.toInt(), 0xFFF1F3F6.toInt()),
            Sample("Emas Mewah", 0xFF6B4A06.toInt(), 0xFFBE8A12.toInt(), 0xFFEBD18E.toInt(), 0xFFFBF6E8.toInt()),
            Sample("Biru Malam", 0xFF081235.toInt(), 0xFF1B2F7A.toInt(), 0xFF8A98CC.toInt(), 0xFFECEFF8.toInt())
        )
    }
}
