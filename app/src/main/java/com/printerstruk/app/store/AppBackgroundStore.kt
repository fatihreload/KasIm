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
import android.media.ExifInterface
import android.net.Uri
import java.io.File
import java.util.Random

/**
 * Latar belakang aplikasi: salah satu dari 10 gambar contoh (digambar lewat kode, tanpa file gambar),
 * atau gambar milik pengguna yang diunggah dari galeri. Pilihan disimpan per HP.
 */
class AppBackgroundStore(context: Context) {

    private val appContext = context.applicationContext
    private val prefs = appContext.getSharedPreferences("app_background", Context.MODE_PRIVATE)
    private val file = File(appContext.filesDir, FILE_NAME)
    private val cache = HashMap<String, Bitmap>()

    class Sample(val name: String, val top: Int, val mid: Int, val soft: Int, val light: Int)

    /** -1 = bawaan aplikasi, 0..9 = contoh, CUSTOM = gambar unggahan. */
    var selected: Int
        get() = prefs.getInt(KEY_SELECTED, DEFAULT).let { if (it == CUSTOM && !hasCustom()) DEFAULT else it }
        private set(value) { prefs.edit().putInt(KEY_SELECTED, value).apply() }

    fun hasCustom(): Boolean = file.exists() && file.length() > 0L

    fun selectDefault() { selected = DEFAULT }

    fun saveCustomSelected() { if (hasCustom()) selected = CUSTOM }

    fun selectSample(index: Int) { if (index in SAMPLES.indices) selected = index }

    /** Menyimpan gambar unggahan (dikecilkan, diputar sesuai EXIF) dan langsung memakainya. */
    fun saveCustom(uri: Uri) {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        appContext.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, bounds) }
        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) throw IllegalArgumentException("Gambar tidak dapat dibaca")
        var sample = 1
        while (maxOf(bounds.outWidth, bounds.outHeight) / (sample * 2) >= MAX_SIDE) sample *= 2
        val opts = BitmapFactory.Options().apply { inSampleSize = sample }
        var bitmap = appContext.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, opts) }
            ?: throw IllegalArgumentException("Gambar tidak dapat dibaca")
        val orientation = runCatching {
            appContext.contentResolver.openInputStream(uri)?.use {
                ExifInterface(it).getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL)
            }
        }.getOrNull() ?: ExifInterface.ORIENTATION_NORMAL
        val m = Matrix()
        when (orientation) {
            ExifInterface.ORIENTATION_ROTATE_90 -> m.postRotate(90f)
            ExifInterface.ORIENTATION_ROTATE_180 -> m.postRotate(180f)
            ExifInterface.ORIENTATION_ROTATE_270 -> m.postRotate(270f)
            ExifInterface.ORIENTATION_FLIP_HORIZONTAL -> m.postScale(-1f, 1f)
            ExifInterface.ORIENTATION_FLIP_VERTICAL -> m.postScale(1f, -1f)
        }
        if (!m.isIdentity) {
            val rotated = Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, m, true)
            if (rotated !== bitmap) bitmap.recycle()
            bitmap = rotated
        }
        val staging = File(appContext.filesDir, "$FILE_NAME.tmp")
        try {
            staging.outputStream().use { out ->
                if (!bitmap.compress(Bitmap.CompressFormat.JPEG, 90, out)) throw IllegalStateException("Gagal menyimpan gambar")
            }
            if (!staging.renameTo(file)) staging.copyTo(file, overwrite = true)
        } finally {
            staging.delete()
            bitmap.recycle()
        }
        synchronized(cache) { cache.remove("custom")?.recycle() }
        selected = CUSTOM
    }

    fun deleteCustom() {
        file.delete()
        synchronized(cache) { cache.remove("custom") }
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
        val bmp = runCatching { BitmapFactory.decodeFile(file.absolutePath) }.getOrNull() ?: return null
        cache["custom"] = bmp
        bmp
    }

    fun sample(index: Int, width: Int, height: Int): Bitmap = synchronized(cache) {
        val key = "s$index:$width:$height"
        cache[key]?.let { if (!it.isRecycled) return it }
        val bmp = render(SAMPLES[index], index, width, height)
        cache[key] = bmp
        bmp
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
        private const val FILE_NAME = "app_background.jpg"
        private const val MAX_SIDE = 1600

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
