package com.printerstruk.app.printer

/** Gambar abu-abu 8-bit (0 = hitam, 255 = putih), hasil render halaman PDF. */
class GrayImage(val width: Int, val height: Int, val data: ByteArray) {

    init {
        require(width > 0 && height > 0 && data.size == width * height) { "Ukuran gambar tidak valid" }
    }

    operator fun get(x: Int, y: Int): Int = data[y * width + x].toInt() and 0xFF
}

/**
 * Mengolah satu halaman (dari Chrome / aplikasi lain) menjadi gambar siap cetak:
 * membuang ruang kosong atas-bawah, membuang margin putih kiri-kanan (opsional),
 * lalu memperkecil ke lebar printer dan mengubahnya menjadi hitam-putih.
 */
object PageProcessor {

    /** Piksel yang lebih gelap dari ini dianggap berisi tulisan/gambar. */
    private const val INK = 200

    /** Batas gelap untuk mode teks: sedikit di atas 128 agar huruf tipis tidak hilang. */
    private const val TEXT_THRESHOLD = 150f

    /**
     * @param autoCrop buang margin putih kiri-kanan agar tulisan lebih besar (maksimal 2x).
     * @param minCropPx margin putih yang selalu dibuang walau [autoCrop] mati
     *                  (margin bawaan Chrome 1 cm di kiri dan kanan halaman).
     * @return null bila halaman kosong.
     */
    fun process(
        page: GrayImage, targetWidth: Int, autoCrop: Boolean, dither: Boolean, minCropPx: Int = 0
    ): MonoImage? {
        val w = page.width
        val h = page.height

        var top = -1
        var bottom = -1
        var left = w
        var right = -1
        for (y in 0 until h) {
            val row = y * w
            var rowHasInk = false
            for (x in 0 until w) {
                if ((page.data[row + x].toInt() and 0xFF) < INK) {
                    rowHasInk = true
                    if (x < left) left = x
                    if (x > right) right = x
                }
            }
            if (rowHasInk) {
                if (top < 0) top = y
                bottom = y
            }
        }
        if (top < 0) return null

        val pad = maxOf(2, w / 64)
        val y0 = maxOf(0, top - pad)
        val y1 = minOf(h, bottom + pad + 1)
        var x0 = 0
        var x1 = w
        val maxCrop = (if (autoCrop) maxOf(w / 4, minCropPx) else minCropPx).coerceIn(0, w / 2 - 1)
        if (maxCrop > 0) {
            // Hanya bagian putih yang dipotong, sama rata kiri-kanan agar posisi tengah tetap di tengah.
            val margin = minOf(left, w - 1 - right)
            val crop = (margin - pad).coerceIn(0, maxCrop)
            x0 = crop
            x1 = w - crop
        }
        return scaleToMono(page, x0, y0, x1 - x0, y1 - y0, targetWidth, dither)
    }

    /** Memperkecil area [sx, sy, sw, sh] ke lebar [targetWidth] dengan rata-rata kotak. */
    private fun scaleToMono(
        page: GrayImage, sx: Int, sy: Int, sw: Int, sh: Int, targetWidth: Int, dither: Boolean
    ): MonoImage {
        val scale = sw.toDouble() / targetWidth
        val outH = maxOf(1, (sh / scale).toInt())
        val gray = FloatArray(targetWidth * outH)
        for (oy in 0 until outH) {
            val ys = sy + (oy * scale).toInt()
            val ye = minOf(sy + sh, maxOf(ys + 1, sy + ((oy + 1) * scale).toInt()))
            for (ox in 0 until targetWidth) {
                val xs = sx + (ox * scale).toInt()
                val xe = minOf(sx + sw, maxOf(xs + 1, sx + ((ox + 1) * scale).toInt()))
                var sum = 0
                var count = 0
                for (y in ys until ye) {
                    val row = y * page.width
                    for (x in xs until xe) {
                        sum += page.data[row + x].toInt() and 0xFF
                        count++
                    }
                }
                gray[oy * targetWidth + ox] = if (count == 0) 255f else sum.toFloat() / count
            }
        }
        return MonoImage.fromGray(gray, targetWidth, outH, dither, if (dither) 128f else TEXT_THRESHOLD)
    }
}
