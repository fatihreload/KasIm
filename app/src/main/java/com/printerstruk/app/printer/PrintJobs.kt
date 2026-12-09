package com.printerstruk.app.printer

import com.printerstruk.app.receipt.PrintLine
import com.printerstruk.app.receipt.ReceiptFormatter

/** Satu label produk: [title] nama produk, [caption] angka kode di bawah gambar, [image] barcode/QR. */
class CodeLabel(val title: String, val caption: String, val image: MonoImage)

/** Menyusun data byte siap kirim untuk setiap jenis cetakan. */
object PrintJobs {

    private const val END_FEED = 4  // jarak kosong di akhir agar mudah disobek

    fun receipt(lines: List<PrintLine>, logo: MonoImage?, qr: MonoImage?, paper: Paper): ByteArray {
        val b = EscPosBuilder().init()
        if (logo != null) {
            // Logo struk dibatasi sekitar 42% lebar kertas dan tetap rata tengah.
            val logoWidth = (paper.dots * 0.42f).toInt()
            b.image(logo.scaledToMaxWidth(logoWidth).padded(paper.dots, Align.CENTER)).line()
        }
        writeLines(b, lines)
        if (qr != null) {
            b.line().image(fit(qr, paper))
        }
        return b.feed(END_FEED).build()
    }

    fun text(text: String, align: Align, size: TextSize, bold: Boolean, paper: Paper): ByteArray {
        val cols = if (size.isWide) paper.columns / 2 else paper.columns
        val lines = ReceiptFormatter.wrap(text, cols).map { PrintLine(it, align, bold, size) }
        val b = EscPosBuilder().init()
        writeLines(b, lines)
        return b.feed(END_FEED).build()
    }

    fun image(img: MonoImage, paper: Paper, compat: Boolean = false): ByteArray {
        val fitted = fit(img, paper)
        val b = EscPosBuilder().init()
        if (compat) b.imageEscStar(fitted) else b.image(fitted)
        return b.feed(END_FEED).build()
    }

    fun code(img: MonoImage, caption: String?, paper: Paper): ByteArray {
        val b = EscPosBuilder().init().image(fit(img, paper))
        if (!caption.isNullOrBlank()) {
            b.align(Align.CENTER)
            ReceiptFormatter.wrap(caption.trim(), paper.columns).forEach { b.line(it) }
            b.align(Align.LEFT)
        }
        return b.feed(END_FEED).build()
    }

    /**
     * Mencetak label barcode/QR banyak produk sekaligus dalam satu pekerjaan cetak:
     * nama produk, gambar kode, lalu angka kodenya; antar label diberi garis putus-putus untuk disobek.
     */
    fun productLabels(labels: List<CodeLabel>, paper: Paper): ByteArray {
        require(labels.isNotEmpty()) { "Tidak ada label untuk dicetak." }
        val b = EscPosBuilder().init()
        labels.forEachIndexed { index, label ->
            b.align(Align.CENTER).bold(true)
            ReceiptFormatter.wrap(label.title.trim(), paper.columns).forEach { b.line(it) }
            b.bold(false)
            b.image(fit(label.image, paper))
            b.align(Align.CENTER).line(label.caption)
            b.align(Align.LEFT)
            if (index < labels.size - 1) {
                b.feed(1)
                b.line("- ".repeat(paper.columns / 2).trimEnd())
                b.feed(1)
            }
        }
        return b.feed(END_FEED).build()
    }

    /** Mencetak beberapa salinan kode dalam satu pekerjaan, dengan pilihan 1 atau 2 kolom. */
    fun codeCopies(img: MonoImage, caption: String?, paper: Paper, copies: Int, columns: Int = 1): ByteArray {
        require(copies in 1..200) { "Jumlah salinan harus antara 1 dan 200." }
        require(columns == 1 || columns == 2) { "Tata letak hanya mendukung 1 atau 2 kolom." }
        val b = EscPosBuilder().init()
        if (columns == 1) {
            val fitted = fit(img, paper)
            repeat(copies) { index ->
                b.image(fitted)
                if (!caption.isNullOrBlank()) {
                    b.align(Align.CENTER)
                    ReceiptFormatter.wrap(caption.trim(), paper.columns).forEach { b.line(it) }
                    b.align(Align.LEFT)
                }
                if (index < copies - 1) b.feed(2)
            }
        } else {
            val cellWidth = ((paper.dots - GRID_GAP) / 2 / 8 * 8).coerceAtLeast(64)
            val cellColumns = paper.columns / 2
            // Setiap kolom memakai kanvas dengan lebar tetap. Gambar dipusatkan
            // di dalam kanvas agar posisi kiri dan kanan benar-benar simetris.
            val cellImage = img.scaledToMaxWidth(cellWidth).padded(cellWidth, Align.CENTER)
            var index = 0
            while (index < copies) {
                val right = if (index + 1 < copies) cellImage else null
                b.image(sideBySide(cellImage, right, paper.dots, GRID_GAP))
                if (!caption.isNullOrBlank()) {
                    val label = caption.trim().replace(Regex("\\s+"), " ").take(cellColumns)
                    val leftLabel = centerLabel(label, cellColumns)
                    val rightLabel = if (right != null) centerLabel(label, cellColumns) else " ".repeat(cellColumns)
                    b.align(Align.LEFT).line(leftLabel + rightLabel)
                }
                index += 2
                if (index < copies) b.feed(2)
            }
        }
        return b.feed(END_FEED).build()
    }

    /** Pratinjau susunan kode tanpa teks caption, agar pengguna dapat melihat grid cetaknya. */
    fun codeCopiesPreview(img: MonoImage, paper: Paper, copies: Int, columns: Int): MonoImage {
        if (columns == 1) return fit(img, paper)
        val cellWidth = ((paper.dots - GRID_GAP) / 2 / 8 * 8).coerceAtLeast(64)
        val cellImage = img.scaledToMaxWidth(cellWidth).padded(cellWidth, Align.CENTER)
        val rows = (copies.coerceAtLeast(1) + 1) / 2
        val rowHeight = cellImage.height
        val totalHeight = rows * rowHeight + (rows - 1) * GRID_GAP
        val out = BooleanArray(paper.dots * totalHeight)
        for (row in 0 until rows) {
            val yOffset = row * (rowHeight + GRID_GAP)
            val leftX = 0
            val rightX = cellWidth + GRID_GAP
            for (y in 0 until cellImage.height) {
                for (x in 0 until cellImage.width) {
                    if (cellImage.isBlack(x, y)) {
                        out[(yOffset + y) * paper.dots + leftX + x] = true
                        if (row * 2 + 1 < copies) out[(yOffset + y) * paper.dots + rightX + x] = true
                    }
                }
            }
        }
        return MonoImage(paper.dots, totalHeight, out)
    }

    private fun sideBySide(left: MonoImage, right: MonoImage?, totalWidth: Int, gap: Int): MonoImage {
        val cellWidth = (totalWidth - gap) / 2
        // Kedua gambar wajib berada pada kanvas kolom yang sama lebarnya.
        val leftCell = left.scaledToMaxWidth(cellWidth).padded(cellWidth, Align.CENTER)
        val rightCell = right?.scaledToMaxWidth(cellWidth)?.padded(cellWidth, Align.CENTER)
        val height = maxOf(leftCell.height, rightCell?.height ?: 0)
        val out = BooleanArray(totalWidth * height)
        fun copy(src: MonoImage, xOffset: Int) {
            val yOffset = (height - src.height) / 2
            for (y in 0 until src.height) {
                for (x in 0 until src.width) {
                    if (src.isBlack(x, y)) out[(yOffset + y) * totalWidth + xOffset + x] = true
                }
            }
        }
        copy(leftCell, 0)
        if (rightCell != null) copy(rightCell, cellWidth + gap)
        return MonoImage(totalWidth, height, out)
    }

    /** Meratakan teks label di tengah area kolom dengan lebar karakter tetap. */
    private fun centerLabel(value: String, width: Int): String {
        val text = value.take(width)
        val left = (width - text.length) / 2
        return " ".repeat(left) + text + " ".repeat(width - left - text.length)
    }

    private const val GRID_GAP = 16

    fun testPage(paper: Paper, printerName: String): ByteArray {
        val ruler = (1..paper.columns).joinToString("") { (it % 10).toString() }
        val b = EscPosBuilder().init()
        b.align(Align.CENTER).bold(true).size(TextSize.LARGE).line("TES PRINTER")
        b.size(TextSize.NORMAL).bold(false).line("Kasir Pintar")
        b.line("-".repeat(paper.columns))
        b.align(Align.LEFT)
        b.line("Printer : $printerName")
        b.line("Kertas  : ${paper.label} (${paper.columns} huruf)")
        b.line(ruler)
        b.line("Huruf normal")
        b.bold(true).line("Huruf tebal").bold(false)
        b.size(TextSize.TALL).line("Huruf tinggi")
        b.size(TextSize.LARGE).line("Besar").size(TextSize.NORMAL)
        b.align(Align.CENTER).line("Rata tengah")
        b.align(Align.RIGHT).line("Rata kanan")
        b.align(Align.LEFT)
        b.line("-".repeat(paper.columns))
        b.align(Align.CENTER).line("Printer siap digunakan!").align(Align.LEFT)
        return b.feed(END_FEED).build()
    }

    private fun writeLines(b: EscPosBuilder, lines: List<PrintLine>) {
        for (l in lines) {
            b.align(l.align).bold(l.bold).size(l.size).line(l.text)
        }
        b.bold(false).size(TextSize.NORMAL).align(Align.LEFT)
    }

    /** Menyesuaikan gambar dengan lebar kertas dan menaruhnya di tengah. */
    private fun fit(img: MonoImage, paper: Paper): MonoImage =
        img.scaledToMaxWidth(paper.dots).padded(paper.dots, Align.CENTER)
}
