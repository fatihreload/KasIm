package com.printerstruk.app.product

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.media.ExifInterface
import android.net.Uri
import android.util.LruCache
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.InputStream

/**
 * Gambar produk: satu file kecil per produk (product_images/<id>.jpg di folder aplikasi,
 * sehingga ikut Backup & Restore). Gambar selalu dikecilkan dan dikompres sebelum disimpan:
 * sisi terpanjang [MAX_SIDE] px, JPEG, sekitar 20-45 KB per gambar.
 */
class ProductImageStore(context: Context) {

    private val appContext = context.applicationContext
    private val dir = File(appContext.filesDir, "product_images").apply { mkdirs() }

    // Cache kecil di memori (maks 3 MB) agar daftar produk tidak membaca file berulang kali.
    private val cache = object : LruCache<String, Bitmap>(3 * 1024 * 1024) {
        override fun sizeOf(key: String, value: Bitmap): Int = value.byteCount
    }

    fun fileOf(id: Long): File = File(dir, "$id.jpg")

    fun has(id: Long): Boolean = id > 0L && fileOf(id).exists()

    /** Mengecilkan gambar dari galeri menjadi file sementara berukuran kecil. */
    fun compressToTemp(uri: Uri): File {
        val bitmap = decode(
            open = { appContext.contentResolver.openInputStream(uri) },
            orientation = { readOrientation { appContext.contentResolver.openInputStream(uri) } }
        ) ?: throw IllegalArgumentException("Gambar tidak dapat dibaca")
        return writeTemp(bitmap)
    }

    /** Mengecilkan foto kamera (file) menjadi file sementara berukuran kecil. */
    fun compressToTemp(file: File): File {
        val bitmap = decode(
            open = { file.inputStream() },
            orientation = { readOrientation { file.inputStream() } }
        ) ?: throw IllegalArgumentException("Foto tidak dapat dibaca")
        return writeTemp(bitmap)
    }

    /** Memuat gambar galeri (sudah diputar sesuai EXIF) dalam ukuran cukup besar untuk dipotong. */
    fun loadForCrop(uri: Uri): Bitmap = decode(
        open = { appContext.contentResolver.openInputStream(uri) },
        orientation = { readOrientation { appContext.contentResolver.openInputStream(uri) } },
        maxSide = CROP_SOURCE_SIDE
    ) ?: throw IllegalArgumentException("Gambar tidak dapat dibaca")

    /** Memuat foto kamera (file) dalam ukuran cukup besar untuk dipotong. */
    fun loadForCrop(file: File): Bitmap = decode(
        open = { file.inputStream() },
        orientation = { readOrientation { file.inputStream() } },
        maxSide = CROP_SOURCE_SIDE
    ) ?: throw IllegalArgumentException("Foto tidak dapat dibaca")

    /** Menyimpan hasil potongan sebagai file sementara terkompres (bitmap di-recycle). */
    fun saveCropped(bitmap: Bitmap): File = writeTemp(bitmap)

    /** Menjadikan file sementara sebagai gambar produk [id] (menggantikan yang lama). */
    fun commit(id: Long, temp: File) {
        require(id > 0L) { "Produk belum tersimpan" }
        val target = fileOf(id)
        val staging = File(dir, "$id.tmp")
        temp.copyTo(staging, overwrite = true)
        if (!staging.renameTo(target)) {
            staging.copyTo(target, overwrite = true)
            staging.delete()
        }
        temp.delete()
        trimCache()
    }

    fun delete(id: Long) {
        fileOf(id).delete()
        trimCache()
    }

    /** Gambar kecil untuk daftar (maks sekitar [maxPx] px); null bila produk tidak punya gambar. */
    fun thumbnail(id: Long, maxPx: Int): Bitmap? {
        val file = fileOf(id)
        if (!file.exists()) return null
        val key = "${id}_${file.lastModified()}_$maxPx"
        cache.get(key)?.let { return it }
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeFile(file.absolutePath, bounds)
        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null
        var sample = 1
        while (bounds.outWidth / (sample * 2) >= maxPx && bounds.outHeight / (sample * 2) >= maxPx) sample *= 2
        val bitmap = BitmapFactory.decodeFile(file.absolutePath, BitmapFactory.Options().apply { inSampleSize = sample })
            ?: return null
        cache.put(key, bitmap)
        return bitmap
    }

    /** Menghitung total ukuran semua gambar produk (untuk ditampilkan ke pengguna). */
    fun totalBytes(): Long = dir.listFiles()?.filter { it.isFile && it.extension == "jpg" }?.sumOf { it.length() } ?: 0L

    /** Menghapus gambar milik produk yang sudah tidak ada. */
    fun deleteOrphans(validIds: Set<Long>) {
        dir.listFiles()?.forEach { f ->
            val id = f.nameWithoutExtension.toLongOrNull()
            if (f.extension == "jpg" && (id == null || id !in validIds)) f.delete()
        }
        trimCache()
    }

    private fun trimCache() = cache.evictAll()

    private fun readOrientation(open: () -> InputStream?): Int = try {
        open()?.use { ExifInterface(it).getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL) }
            ?: ExifInterface.ORIENTATION_NORMAL
    } catch (e: Exception) {
        ExifInterface.ORIENTATION_NORMAL
    }

    private fun decode(open: () -> InputStream?, orientation: () -> Int, maxSide: Int = MAX_SIDE): Bitmap? {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        open()?.use { BitmapFactory.decodeStream(it, null, bounds) }
        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null
        var sample = 1
        while (bounds.outWidth / (sample * 2) >= maxSide && bounds.outHeight / (sample * 2) >= maxSide) sample *= 2
        val raw = open()?.use { BitmapFactory.decodeStream(it, null, BitmapFactory.Options().apply { inSampleSize = sample }) }
            ?: return null
        val matrix = Matrix()
        when (orientation()) {
            ExifInterface.ORIENTATION_ROTATE_90 -> matrix.postRotate(90f)
            ExifInterface.ORIENTATION_ROTATE_180 -> matrix.postRotate(180f)
            ExifInterface.ORIENTATION_ROTATE_270 -> matrix.postRotate(270f)
        }
        val scale = minOf(1f, maxSide.toFloat() / maxOf(raw.width, raw.height))
        matrix.postScale(scale, scale)
        val result = Bitmap.createBitmap(raw, 0, 0, raw.width, raw.height, matrix, true)
        if (result !== raw) raw.recycle()
        return result
    }

    private fun writeTemp(bitmap: Bitmap): File {
        var quality = 80
        var bytes: ByteArray
        while (true) {
            val out = ByteArrayOutputStream()
            bitmap.compress(Bitmap.CompressFormat.JPEG, quality, out)
            bytes = out.toByteArray()
            if (bytes.size <= TARGET_BYTES || quality <= 45) break
            quality -= 8
        }
        bitmap.recycle()
        val temp = File(appContext.cacheDir, "product_photo_${System.currentTimeMillis()}.jpg")
        temp.writeBytes(bytes)
        return temp
    }

    companion object {
        const val MAX_SIDE = 480
        private const val CROP_SOURCE_SIDE = 1280
        private const val TARGET_BYTES = 45 * 1024
    }
}
