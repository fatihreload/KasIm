package com.printerstruk.app.store

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.media.ExifInterface
import android.net.Uri
import java.io.File
import java.io.InputStream

/**
 * Logo toko yang tampil di Beranda. Setiap toko (setiap HP) menyimpan logonya sendiri
 * sebagai satu file `store_logo.png` di folder aplikasi, sehingga ikut Backup & Restore.
 *
 * Logo dikecilkan (sisi terpanjang [MAX_SIDE] px) dan disimpan sebagai PNG agar latar
 * transparan pada logo tetap terjaga. Ini terpisah dari logo hitam-putih untuk struk
 * (lihat ImageUtils.saveLogo) yang dipakai printer thermal.
 */
class StoreLogoStore(context: Context) {

    private val appContext = context.applicationContext
    private val file = File(appContext.filesDir, FILE_NAME)

    private val lock = Any()
    private var cached: Bitmap? = null
    private var cachedStamp: Long = -1L

    fun has(): Boolean = file.exists() && file.length() > 0L

    /** Menyimpan gambar pilihan pengguna sebagai logo toko (menggantikan yang lama). */
    fun save(uri: Uri) {
        val decoded = decode(
            open = { appContext.contentResolver.openInputStream(uri) },
            orientation = { readOrientation { appContext.contentResolver.openInputStream(uri) } }
        ) ?: throw IllegalArgumentException("Gambar tidak dapat dibaca")
        // JPEG tidak punya transparansi: latar (biasanya putih) ikut tersimpan sebagai piksel.
        // Hapus latar polos yang tersambung ke tepi gambar sebelum disimpan sebagai PNG.
        val bitmap = removeUniformBackground(decoded)
        if (bitmap !== decoded) decoded.recycle()

        val staging = File(appContext.filesDir, "$FILE_NAME.tmp")
        try {
            staging.outputStream().use { out ->
                if (!bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)) {
                    throw IllegalStateException("Gagal menyimpan logo")
                }
            }
            if (!staging.renameTo(file)) {
                staging.copyTo(file, overwrite = true)
            }
        } finally {
            staging.delete()
            bitmap.recycle()
        }
        clearCache()
    }

    /** Membaca logo tersimpan; null bila belum ada logo atau file tidak bisa dibaca. */
    fun load(): Bitmap? = synchronized(lock) {
        if (!has()) return@synchronized null
        val stamp = file.lastModified() xor file.length()
        cached?.let { if (cachedStamp == stamp && !it.isRecycled) return@synchronized it }
        val bitmap = runCatching { BitmapFactory.decodeFile(file.absolutePath) }.getOrNull()
            ?: return@synchronized null
        cached = bitmap
        cachedStamp = stamp
        bitmap
    }

    fun delete() {
        file.delete()
        clearCache()
    }

    private fun clearCache() = synchronized(lock) {
        cached = null
        cachedStamp = -1L
    }

    /**
     * Membuat latar polos transparan. Warna latar diambil dari keempat sudut; bila sudut-sudutnya
     * sudah transparan atau warnanya berbeda-beda (latar bukan polos), gambar dikembalikan apa adanya.
     * Hanya piksel yang tersambung ke tepi gambar dan mirip warna latar yang dihapus, sehingga
     * warna putih di dalam logo (misalnya huruf atau isi lingkaran) tetap aman.
     */
    private fun removeUniformBackground(src: Bitmap): Bitmap {
        val w = src.width
        val h = src.height
        if (w < 2 || h < 2) return src
        val px = IntArray(w * h)
        src.getPixels(px, 0, w, 0, 0, w, h)

        // Warna latar = warna paling sering muncul di sepanjang tepi gambar.
        val border = ArrayList<Int>()
        for (x in 0 until w) { border.add(px[x]); border.add(px[(h - 1) * w + x]) }
        for (y in 0 until h) { border.add(px[y * w]); border.add(px[y * w + w - 1]) }
        if (border.count { (it ushr 24) < 16 } > border.size / 2) return src // sudah transparan
        val ref = border
            .groupingBy { ((it shr 20) and 0xF) * 256 + ((it shr 12) and 0xF) * 16 + ((it shr 4) and 0xF) }
            .eachCount().maxByOrNull { it.value }
            ?.let { top -> border.first { b ->
                ((b shr 20) and 0xF) * 256 + ((b shr 12) and 0xF) * 16 + ((b shr 4) and 0xF) == top.key } }
            ?: return src
        // Tepi harus didominasi warna latar; bila tidak, latar bukan polos.
        if (border.count { colorDistance(it, ref) <= BG_TOLERANCE } < border.size * 0.6) return src

        val removed = BooleanArray(w * h)
        val stack = IntArray(w * h)
        var top = 0
        fun push(i: Int) {
            if (!removed[i] && colorDistance(px[i], ref) <= BG_TOLERANCE) {
                removed[i] = true
                stack[top++] = i
            }
        }
        for (x in 0 until w) { push(x); push((h - 1) * w + x) }
        for (y in 0 until h) { push(y * w); push(y * w + w - 1) }
        while (top > 0) {
            val i = stack[--top]
            val x = i % w
            val y = i / w
            if (x > 0) push(i - 1)
            if (x < w - 1) push(i + 1)
            if (y > 0) push(i - w)
            if (y < h - 1) push(i + w)
        }

        var count = 0
        for (i in px.indices) if (removed[i]) { px[i] = 0; count++ }
        if (count == 0) return src

        val out = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        out.setPixels(px, 0, w, 0, 0, w, h)
        return out
    }

    private fun colorDistance(a: Int, b: Int): Int {
        val dr = ((a shr 16) and 0xFF) - ((b shr 16) and 0xFF)
        val dg = ((a shr 8) and 0xFF) - ((b shr 8) and 0xFF)
        val db = (a and 0xFF) - (b and 0xFF)
        return kotlin.math.abs(dr) + kotlin.math.abs(dg) + kotlin.math.abs(db)
    }

    private fun readOrientation(open: () -> InputStream?): Int = try {
        open()?.use { ExifInterface(it).getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL) }
            ?: ExifInterface.ORIENTATION_NORMAL
    } catch (e: Exception) {
        ExifInterface.ORIENTATION_NORMAL
    }

    private fun decode(open: () -> InputStream?, orientation: () -> Int): Bitmap? {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        open()?.use { BitmapFactory.decodeStream(it, null, bounds) }
        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null

        var sample = 1
        while (bounds.outWidth / (sample * 2) >= MAX_SIDE && bounds.outHeight / (sample * 2) >= MAX_SIDE) sample *= 2
        val raw = open()?.use { BitmapFactory.decodeStream(it, null, BitmapFactory.Options().apply { inSampleSize = sample }) }
            ?: return null

        val matrix = Matrix()
        when (orientation()) {
            ExifInterface.ORIENTATION_ROTATE_90 -> matrix.postRotate(90f)
            ExifInterface.ORIENTATION_ROTATE_180 -> matrix.postRotate(180f)
            ExifInterface.ORIENTATION_ROTATE_270 -> matrix.postRotate(270f)
        }
        val scale = minOf(1f, MAX_SIDE.toFloat() / maxOf(raw.width, raw.height))
        matrix.postScale(scale, scale)
        val result = Bitmap.createBitmap(raw, 0, 0, raw.width, raw.height, matrix, true)
        if (result !== raw) raw.recycle()
        return result
    }

    companion object {
        const val FILE_NAME = "store_logo.png"
        const val MAX_SIDE = 512
        /** Toleransi selisih warna (jumlah selisih R+G+B) agar noise kompresi JPEG ikut terhapus. */
        private const val BG_TOLERANCE = 70
    }
}
