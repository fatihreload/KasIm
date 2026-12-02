package com.printerstruk.app.printer

import com.google.zxing.BarcodeFormat
import com.google.zxing.EncodeHintType
import com.google.zxing.MultiFormatWriter
import com.google.zxing.common.BitMatrix
import com.google.zxing.qrcode.QRCodeWriter
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel

enum class CodeType { QR, CODE128, EAN13 }

/** Membuat QR code dan barcode sebagai gambar hitam-putih. */
object CodeGenerator {

    /**
     * @param sizePercent ukuran relatif terhadap lebar kertas (30–100).
     * @throws IllegalArgumentException dengan pesan yang bisa langsung ditampilkan ke pengguna.
     */
    fun generate(type: CodeType, content: String, paper: Paper, sizePercent: Int): MonoImage {
        val text = content.trim()
        require(text.isNotEmpty()) { "Isi teks atau angka terlebih dahulu." }
        val target = (paper.dots * sizePercent.coerceIn(10, 100) / 100).coerceAtLeast(64)

        val image = when (type) {
            CodeType.QR -> qr(text, target)
            CodeType.CODE128 -> {
                require(text.all { it.code in 32..126 }) {
                    "Barcode hanya bisa berisi huruf, angka, dan simbol biasa (tanpa emoji/huruf khusus)."
                }
                barcode(text, BarcodeFormat.CODE_128, target, paper.dots / 4)
            }
            CodeType.EAN13 -> {
                require(text.all { it.isDigit() } && (text.length == 12 || text.length == 13)) {
                    "EAN-13 harus berupa 12 atau 13 digit angka."
                }
                barcode(text, BarcodeFormat.EAN_13, target, paper.dots / 4)
            }
        }
        require(image.width <= paper.dots) {
            "Isinya terlalu panjang untuk kertas ${paper.label}. Persingkat isinya atau gunakan QR code."
        }
        return image
    }

    fun qr(content: String, size: Int): MonoImage {
        val hints = mapOf(
            EncodeHintType.CHARACTER_SET to "UTF-8",
            EncodeHintType.MARGIN to 1,
            EncodeHintType.ERROR_CORRECTION to ErrorCorrectionLevel.M
        )
        val matrix = try {
            QRCodeWriter().encode(content, BarcodeFormat.QR_CODE, size, size, hints)
        } catch (e: Exception) {
            throw IllegalArgumentException("Isi QR code terlalu panjang.", e)
        }
        return fromMatrix(matrix)
    }

    private fun barcode(content: String, format: BarcodeFormat, width: Int, height: Int): MonoImage {
        val matrix = try {
            MultiFormatWriter().encode(content, format, width, height)
        } catch (e: Exception) {
            val msg = if (format == BarcodeFormat.EAN_13) {
                "Angka EAN-13 tidak valid (digit terakhir/cek digit salah). Coba isi 12 digit saja."
            } else {
                "Isi barcode tidak valid."
            }
            throw IllegalArgumentException(msg, e)
        }
        return fromMatrix(matrix)
    }

    private fun fromMatrix(m: BitMatrix): MonoImage {
        val w = m.width
        val h = m.height
        val px = BooleanArray(w * h) { m.get(it % w, it / w) }
        return MonoImage(w, h, px)
    }
}
