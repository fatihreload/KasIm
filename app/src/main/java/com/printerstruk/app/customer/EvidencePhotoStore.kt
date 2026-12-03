package com.printerstruk.app.customer

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import java.io.File
import java.io.FileOutputStream

/** Menyimpan bukti foto lokal dengan ukuran dan resolusi yang dibatasi. */
class EvidencePhotoStore(context: Context) {
    private val dir = File(context.filesDir, "evidence").apply { mkdirs() }

    fun save(uri: Uri, prefix: String): String {
        val source = contextResolver(uri) ?: throw IllegalArgumentException("Foto tidak dapat dibaca")
        return saveBitmap(source, prefix)
    }

    fun save(file: File, prefix: String): String {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeFile(file.absolutePath, bounds)
        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) throw IllegalArgumentException("Foto kamera tidak dapat dibaca")
        var sample = 1
        while (bounds.outWidth / sample > 1600 || bounds.outHeight / sample > 1600) sample *= 2
        val bitmap = BitmapFactory.decodeFile(file.absolutePath, BitmapFactory.Options().apply { inSampleSize = sample })
            ?: throw IllegalArgumentException("Foto kamera tidak dapat dibaca")
        return saveBitmap(bitmap, prefix)
    }

    private fun saveBitmap(source: Bitmap, prefix: String): String {
        val max = 800
        val scale = minOf(1f, max.toFloat() / maxOf(source.width, source.height))
        val width = (source.width * scale).toInt().coerceAtLeast(1)
        val height = (source.height * scale).toInt().coerceAtLeast(1)
        val bitmap = if (width != source.width || height != source.height) Bitmap.createScaledBitmap(source, width, height, true) else source
        val target = File(dir, "${prefix}_${System.currentTimeMillis()}.jpg")
        FileOutputStream(target).use { out ->
            var quality = 76
            do {
                out.fd.sync()
                val temp = java.io.ByteArrayOutputStream()
                bitmap.compress(Bitmap.CompressFormat.JPEG, quality, temp)
                val bytes = temp.toByteArray()
                out.channel.position(0)
                out.channel.truncate(0)
                out.write(bytes)
                if (bytes.size <= 200 * 1024 || quality <= 45) break
                quality -= 8
            } while (true)
        }
        if (bitmap !== source) bitmap.recycle()
        source.recycle()
        return target.absolutePath
    }

    private fun contextResolver(uri: Uri): Bitmap? {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, bounds) }
        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null
        var sample = 1
        while (bounds.outWidth / sample > 1600 || bounds.outHeight / sample > 1600) sample *= 2
        val options = BitmapFactory.Options().apply { inSampleSize = sample }
        return resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, options) }
    }

    private val resolver = context.contentResolver
}
