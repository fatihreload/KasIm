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
        val bitmap = decode(
            open = { appContext.contentResolver.openInputStream(uri) },
            orientation = { readOrientation { appContext.contentResolver.openInputStream(uri) } }
        ) ?: throw IllegalArgumentException("Gambar tidak dapat dibaca")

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
    }
}
