package com.printerstruk.app.telegram

import com.printerstruk.app.product.Product
import com.printerstruk.app.product.StockOps
import com.printerstruk.app.receipt.ReceiptFormatter
import com.printerstruk.app.receipt.ReceiptItem
import com.printerstruk.app.sales.DaySummary
import com.printerstruk.app.sales.PayMethod
import com.printerstruk.app.sales.ProductSales
import com.printerstruk.app.sales.Traffic
import com.printerstruk.app.sales.Recap
import com.printerstruk.app.sales.Sale
import kotlin.math.abs

enum class TelegramMode { ONLINE, OFFLINE }

/** Isi pesan laporan Telegram (format HTML Telegram). */
object TelegramFormat {

    /** Batas aman panjang satu pesan (batas Telegram 4096 huruf). */
    const val MAX_MESSAGE = 3800
    private const val COLS = 30
    private const val MAX_ITEM_LINES = 60
    private const val MAX_NAME = 40
    private const val MAX_RAISE_LINES = 8

    private val TOKEN_REGEX = Regex("^[0-9]{5,15}:[A-Za-z0-9_-]{30,64}$")

    fun isValidToken(token: String): Boolean = TOKEN_REGEX.matches(token.trim())

    fun esc(s: String): String = s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")

    /** Membungkus paragraf Telegram agar nyaman dibaca di layar HP.
     * Tag HTML tidak dihitung sebagai karakter; isi blok <pre> dipertahankan apa adanya.
     */
    fun wrapLongLines(html: String, maxColumns: Int = 34): String {
        val output = StringBuilder(html.length + 64)
        var inPre = false
        html.split('\n').forEachIndexed { lineIndex, line ->
            if (lineIndex > 0) output.append('\n')
            if (inPre) {
                output.append(line)
                if (line.contains("</pre>")) inPre = false
                return@forEachIndexed
            }
            val tokens = Regex("<[^>]+>|\\s+|[^\\s<]+")
            var column = 0
            tokens.findAll(line).forEach { match ->
                val token = match.value
                when {
                    token.equals("<pre>", ignoreCase = true) -> {
                        output.append(token); inPre = true
                    }
                    token.equals("</pre>", ignoreCase = true) -> {
                        output.append(token); inPre = false
                    }
                    inPre -> output.append(token)
                    token.startsWith("<") -> output.append(token)
                    token.isBlank() -> {
                        if (column > 0) {
                            output.append(token)
                            column += token.length
                        }
                    }
                    else -> {
                        if (column > 0 && column + token.length > maxColumns) {
                            output.append('\n')
                            column = 0
                        }
                        output.append(token)
                        column += token.length
                    }
                }
            }
        }
        return output.toString()
    }

    /** Menghapus tag HTML (dipakai bila Telegram menolak format HTML). */
    fun toPlain(html: String): String = html.replace(Regex("<[^>]+>"), "")
        .replace("&lt;", "<").replace("&gt;", ">").replace("&amp;", "&")

    private fun rp(v: Long): String = (if (v < 0) "-Rp " else "Rp ") + ReceiptFormatter.rupiah(abs(v))

    private fun cut(s: String, max: Int): String = if (s.length <= max) s else s.take(max - 1) + "…"

    fun itemLines(items: List<ReceiptItem>, cols: Int = COLS): List<String> = items.flatMap { item ->
        val left = "${item.qty}x ${cut(item.name, MAX_NAME)}"
        val right = ReceiptFormatter.rupiah(item.subtotal)
        val space = cols - left.length - right.length
        val main = if (space >= 1) listOf(left + " ".repeat(space) + right)
        else listOf(left, " ".repeat((cols - right.length).coerceAtLeast(0)) + right)
        if (item.hasProductDiscount) {
            main + "   🏷 Diskon ${item.productDiscountLabel} (normal ${ReceiptFormatter.rupiah(item.normalPrice)})"
        } else main
    }

    private fun header(icon: String, title: String, store: String): StringBuilder = StringBuilder().apply {
        append(icon).append(" <b>").append(esc(title)).append("</b>")
        if (store.isNotBlank()) append(" — ").append(esc(cut(store.trim(), 60)))
    }

    /** Laporan satu transaksi. [previous] diisi bila transaksi yang sudah tersimpan diubah. */
    fun sale(
        store: String,
        sale: Sale,
        dateTime: String,
        today: Recap?,
        showProfit: Boolean,
        previous: Sale? = null
    ): String {
        val sb = if (previous == null) header("🧾", "Transaksi", store)
        else header("✏️", "Transaksi diubah (dengan PIN pemilik)", store)
        sb.append("\nNo. ").append(esc(sale.receiptNo)).append(" · ").append(esc(dateTime))
        if (sale.cashier.isNotBlank()) sb.append("\nKasir: ").append(esc(cut(sale.cashier.trim(), 40)))
        if (sale.customerName.isNotBlank()) sb.append("\nPelanggan: ").append(esc(cut(sale.customerName.trim(), 40)))

        val lines = itemLines(sale.items)
        val shown = if (lines.size > MAX_ITEM_LINES) {
            lines.take(MAX_ITEM_LINES) + "… dan ${lines.size - MAX_ITEM_LINES} baris lagi"
        } else lines
        sb.append("\n<pre>").append(esc(shown.joinToString("\n"))).append("</pre>")

        val productDiscount = sale.items.sumOf { it.productDiscountTotal }
        if (productDiscount > 0L) {
            sb.append("\n🏷 Diskon produk: -").append(rp(productDiscount))
        }
        if (sale.discount > 0L) {
            sb.append("\nDiskon").append(if (sale.discountLabel.isNotBlank()) " (" + esc(cut(sale.discountLabel, 40)) + ")" else "")
                .append(": -").append(rp(sale.discount))
        }
        if (sale.pointsUsed > 0) sb.append("\nPoin dipakai: ").append(sale.pointsUsed).append(" (-").append(rp(sale.pointsValue)).append(")")
        sb.append("\n<b>Total: ").append(rp(sale.total)).append("</b> (").append(sale.qty).append(" barang)")
        if (!PayMethod.isCash(sale.method)) sb.append("\nBayar lewat: ").append(PayMethod.label(sale.method))
        val credit = sale.share?.takeIf { !it.installment }
        if (credit != null) {
            // Transaksi cicilan: yang dibayar hanya DP, sisanya hutang. Jangan ditulis Lunas.
            sb.append("\nBayar (DP): ").append(rp(credit.cashIn))
            if (credit.remainingAfter > 0L) {
                sb.append("\nStatus: Belum lunas")
                sb.append("\nSisa hutang: ").append(rp(credit.remainingAfter))
            } else sb.append("\nStatus: Lunas")
        } else sale.paid?.let { paid ->
            if (sale.prepaid > 0L) {
                // Pembayaran akhir dan DP awal adalah dua bagian dari total yang sama.
                sb.append("\nBayar: ").append(rp(paid))
                    .append("\nDP awal: ").append(rp(sale.prepaid))
                val totalPaid = paid + sale.prepaid
                when {
                    totalPaid > sale.total -> sb.append("\nKembalian: ").append(rp(totalPaid - sale.total))
                    totalPaid < sale.total -> sb.append("\nKurang bayar: ").append(rp(sale.total - totalPaid))
                }
            } else {
                sb.append("\nBayar: ").append(rp(paid))
                when {
                    paid > sale.total -> sb.append("\nKembalian: ").append(rp(paid - sale.total))
                    paid < sale.total -> sb.append("\nKurang bayar: ").append(rp(sale.total - paid))
                    else -> sb.append("\nStatus: Lunas")
                }
            }
        }
        if (showProfit) {
            sb.append("\nUntung: ").append(rp(sale.profit))
            if (sale.cost > 0) sb.append("\nModal: ").append(rp(sale.cost))
            if (sale.hasUnknownCost) sb.append("\n<i>* sebagian barang belum ada modalnya</i>")
        }
        if (previous != null) {
            sb.append("\nSebelumnya: ").append(rp(previous.total)).append(" (").append(previous.qty).append(" barang)")
                .append("\nSekarang: ").append(rp(sale.total))
        }
        if (today != null) {
            sb.append("\n\n📊 <b>Hari ini</b>: ").append(today.transactions).append(" transaksi")
            sb.append("\nOmzet: ").append(rp(today.revenue))
            if (showProfit) sb.append("\nUntung: ").append(rp(today.profit))
        }
        return sb.toString()
    }


    /** Pemberitahuan stok setelah transaksi penjualan berhasil disimpan.
     * Jumlah terjual mengikuti satuan yang dipilih di kasir (Dus/Pack/Pcs),
     * sedangkan sisa stok dikonversi kembali ke hierarki satuan milik produk.
     */
    fun stockSold(store: String, sold: List<ReceiptItem>, products: List<Product>, dateTime: String): String {
        val soldByProduct = sold.filter { it.productId > 0L }.groupBy { it.productId }
        val updated = products.filter { it.trackStock && !soldByProduct[it.id].isNullOrEmpty() }
        if (updated.isEmpty()) return ""

        val sb = header("📦", "Stok produk diperbarui", store)
        sb.append("\nWaktu: ").append(esc(dateTime))
        sb.append("\n\n<b>Rincian stok</b>")

        updated.forEachIndexed { index, product ->
            val productSales = soldByProduct[product.id].orEmpty()
            val soldUnits = productSales.groupBy { it.unitQty.coerceAtLeast(1) }
                .map { (unitQty, entries) ->
                    val label = product.unitLabelOf(unitQty)
                    label to entries.sumOf { it.qty.toLong() }
                }
                .sortedWith(compareBy<Pair<String, Long>> {
                    when (it.first.lowercase()) {
                        "dus" -> 0
                        "pack" -> 1
                        product.baseUnitWord.lowercase(), "pcs", "renceng" -> 2
                        else -> 3
                    }
                }.thenBy { it.first })

            sb.append("\n\n<b>").append(index + 1).append(". ")
                .append(esc(cut(product.name, MAX_NAME))).append("</b>")
            sb.append("\nTerjual:")
            soldUnits.forEach { (unit, amount) ->
                sb.append("\n• ").append(amount).append(" ").append(esc(unit))
            }
            sb.append("\nSisa stok:")
            val remainingLines = StockOps.formatQuantityLines(product, product.stock).lines()
            remainingLines.forEach { line ->
                sb.append("\n• ").append(esc(line.trim()))
            }
            if (product.stock <= StockOps.LOW_STOCK) {
                sb.append("\n⚠️ ").append(if (product.stock <= 0) "Stok habis" else "Stok menipis")
            }
        }
        return if (sb.length > MAX_MESSAGE) sb.substring(0, MAX_MESSAGE - 1) + "…" else sb.toString()
    }

    /** Pemberitahuan riwayat dihapus. */
    fun deleted(store: String, what: String, sales: List<Sale>, dateTime: String, showProfit: Boolean): String {
        val sb = header("🗑", "Riwayat penjualan dihapus (dengan PIN pemilik)", store)
        sb.append("\n").append(esc(cut(what, 120)))
        sb.append("\n").append(sales.size).append(" transaksi · ").append(rp(sales.sumOf { it.total }))
        if (showProfit) sb.append(" · untung ").append(rp(sales.sumOf { it.profit }))
        val sample = sales.sortedBy { it.time }.take(10)
        if (sample.isNotEmpty()) {
            val rows = sample.map { "No. ${it.receiptNo}  ${ReceiptFormatter.rupiah(it.total)}" }.toMutableList()
            if (sales.size > sample.size) rows.add("… dan ${sales.size - sample.size} transaksi lagi")
            sb.append("\n<pre>").append(esc(rows.joinToString("\n"))).append("</pre>")
        }
        sb.append("\nWaktu: ").append(esc(dateTime))
        return sb.toString()
    }

    /**
     * Satu baris pembelian stok. [inputQty] + [unit] = jumlah dan satuan yang dipilih saat input (mis. 10 Dus),
     * [baseQty] + [baseWord] = jumlah dalam satuan stok produk.
     */
    data class PurchaseItem(
        val name: String,
        val inputQty: Int,
        val unit: String,
        val baseQty: Int,
        val baseWord: String,
        val total: Long
    ) {
        fun qtyText(): String {
            val chosen = unit.lowercase()
            return if (baseQty != inputQty && (chosen == "pack" || chosen == "dus"))
                "$inputQty $chosen (= $baseQty $baseWord)"
            else "$baseQty $baseWord"
        }
    }

    /** Laporan pembelian stok dengan rincian terstruktur agar mudah dibaca di Telegram. */
    /** Satu satuan jual yang modalnya naik: modal lama → baru dan harga jual saat ini. */
    data class UnitRaise(val unit: String, val oldCost: Long, val newCost: Long, val sellPrice: Long)

    /** Produk yang harga belinya naik pada pembelian ini. */
    data class CostRaise(val name: String, val units: List<UnitRaise>)

    fun purchaseStock(
        store: String,
        supplier: String,
        purchaseDate: String,
        items: List<PurchaseItem>,
        total: Long,
        dateTime: String,
        costRaises: List<CostRaise> = emptyList()
    ): String {
        val sb = header("📥", "Pembelian stok", store)
        sb.append("\nSupplier: ").append(esc(cut(supplier, 80)))
        sb.append("\nTanggal beli: ").append(esc(purchaseDate))
        sb.append("\n\n<b>Rincian barang</b>")
        val rows = items.take(MAX_ITEM_LINES).mapIndexed { index, item ->
            "${index + 1}. ${cut(item.name, MAX_NAME)}\n   ${item.qtyText()} × ${rp(item.total / item.inputQty.coerceAtLeast(1))} = ${rp(item.total)}"
        }
        if (rows.isNotEmpty()) sb.append("\n").append(rows.joinToString("\n"))
        if (items.size > MAX_ITEM_LINES) sb.append("\n… dan ").append(items.size - MAX_ITEM_LINES).append(" item lainnya")
        sb.append("\n\n<b>Total pembelian: ").append(rp(total)).append("</b>")
        if (costRaises.isNotEmpty()) {
            sb.append("\n\n⚠️ <b>Harga beli naik (").append(costRaises.size).append(" produk)</b>")
            costRaises.take(MAX_RAISE_LINES).forEach { r ->
                sb.append("\n• ").append(esc(cut(r.name, MAX_NAME)))
                r.units.take(3).forEach { u ->
                    val profit = u.sellPrice - u.newCost
                    val result = when {
                        profit < 0L -> "RUGI ${rp(-profit)}"
                        profit == 0L -> "tanpa untung"
                        else -> "untung ${rp(profit)} (${"%.1f".format(java.util.Locale.US, profit * 100.0 / u.newCost.coerceAtLeast(1L)).replace('.', ',')}%)"
                    }
                    sb.append("\n   ").append(esc(u.unit)).append(": modal ").append(rp(u.oldCost)).append(" → ").append(rp(u.newCost))
                    sb.append("\n   Harga jual ").append(rp(u.sellPrice)).append(" · ").append(result)
                }
            }
            if (costRaises.size > MAX_RAISE_LINES) sb.append("\n… dan ").append(costRaises.size - MAX_RAISE_LINES).append(" produk lainnya")
            sb.append("\nHarga jual tidak berubah otomatis, mohon dicek.")
        }
        sb.append("\nJenis produk: ").append(items.size)
        sb.append("\nWaktu catat: ").append(esc(dateTime))
        return if (sb.length > MAX_MESSAGE) sb.substring(0, MAX_MESSAGE - 1).substringBeforeLast('\n') + "\n…" else sb.toString()
    }

    /** Pesan pemberitahuan singkat (mode, PIN, aktif/nonaktif, tes). */
    fun notice(icon: String, title: String, store: String, body: String, dateTime: String): String {
        val sb = header(icon, title, store)
        if (body.isNotBlank()) sb.append("\n").append(esc(body))
        sb.append("\nWaktu: ").append(esc(dateTime))
        return sb.toString()
    }

    /** Ringkasan tutup toko, dikirim otomatis setelah "Hitung uang di laci". */
    fun closing(
        store: String,
        dateTime: String,
        recap: Recap,
        expenses: Long,
        opening: Long,
        expected: Long,
        actual: Long,
        traffic: Traffic,
        top: List<ProductSales>,
        methods: List<Pair<String, Long>>,
        showProfit: Boolean
    ): String {
        val sb = header("🔒", "Tutup toko", store)
        sb.append("\n").append(esc(dateTime))
        sb.append("\n\n<b>Penjualan</b>")
        sb.append("\nOmzet: <b>").append(rp(recap.revenue)).append("</b> (").append(recap.transactions).append(" transaksi, ")
            .append(recap.qty).append(" barang)")
        if (showProfit) {
            sb.append("\nKeuntungan: <b>").append(rp(recap.profit)).append("</b>")
            if (recap.unknownCostQty > 0) sb.append("\n<i>* ").append(recap.unknownCostQty).append(" barang belum ada modalnya</i>")
        }
        sb.append("\nPengeluaran: ").append(rp(expenses))
        if (methods.size > 1) {
            sb.append("\n\n<b>Masuk lewat</b>")
            methods.forEach { (m, v) -> sb.append("\n").append(esc(PayMethod.label(m))).append(": ").append(rp(v)) }
        }
        sb.append("\n\n<b>Kas laci</b>")
        sb.append("\nModal awal: ").append(rp(opening))
        sb.append("\nPerkiraan: ").append(rp(expected))
        sb.append("\nDihitung: ").append(rp(actual))
        val diff = actual - expected
        sb.append("\nSelisih: <b>").append(
            when {
                diff == 0L -> "Pas ✅"
                diff > 0L -> "Lebih " + rp(diff)
                else -> "Kurang " + rp(-diff) + " ⚠️"
            }
        ).append("</b>")
        if (traffic.total > 0) {
            sb.append("\n\n<b>Trafik</b>\n").append(traffic.total).append(" transaksi")
            traffic.peakHour?.let { h ->
                sb.append(" · paling ramai jam ").append(h.toString().padStart(2, '0')).append(".00 (")
                    .append(traffic.perHour[h]).append(" transaksi)")
            }
        }
        if (top.isNotEmpty()) {
            sb.append("\n\n<b>Terlaris hari ini</b>")
            top.take(3).forEachIndexed { i, p ->
                sb.append("\n").append(i + 1).append(". ").append(esc(cut(p.name, MAX_NAME))).append(" — ").append(p.qty).append(" pcs")
            }
        }
        return sb.toString()
    }

    fun recap(
        store: String,
        periodLabel: String,
        recap: Recap,
        top: List<ProductSales>,
        days: List<DaySummary>,
        dayLabel: (Long) -> String,
        showProfit: Boolean
    ): String {
        val sb = header("📊", "Rekap penjualan", store)
        sb.append("\n").append(esc(periodLabel))
        sb.append("\nTransaksi: ").append(recap.transactions)
        sb.append("\nBarang terjual: ").append(recap.qty).append(" pcs")
        sb.append("\nPenjualan (omzet): <b>").append(rp(recap.revenue)).append("</b>")
        if (showProfit) {
            sb.append("\nModal: ").append(rp(recap.cost))
            sb.append("\nKeuntungan: <b>").append(rp(recap.profit)).append("</b>")
            if (recap.unknownCostQty > 0) {
                sb.append("\n<i>* ").append(recap.unknownCostQty).append(" barang (")
                    .append(rp(recap.unknownCostRevenue)).append(") belum ada modalnya, tidak dihitung</i>")
            }
        }
        if (top.isNotEmpty()) {
            sb.append("\n\n<b>Produk terlaris</b>")
            top.take(10).forEachIndexed { i, p ->
                sb.append("\n").append(i + 1).append(". ").append(esc(cut(p.name, MAX_NAME)))
                    .append(" — ").append(p.qty).append(" pcs · ").append(rp(p.revenue))
            }
        }
        if (days.size > 1) {
            sb.append("\n\n<b>Per hari</b>")
            val rows = days.take(31).map { d ->
                val left = "${dayLabel(d.dayStart)} ${d.transactions}x"
                val right = ReceiptFormatter.rupiah(d.revenue)
                left + " ".repeat((COLS - left.length - right.length).coerceAtLeast(1)) + right
            }
            sb.append("\n<pre>").append(esc(rows.joinToString("\n"))).append("</pre>")
            if (days.size > 31) sb.append("\n<i>(hanya 31 hari terakhir yang ditampilkan)</i>")
        }
        return sb.toString()
    }
}

/** Menggabungkan beberapa laporan yang menunggu menjadi satu pesan, agar tidak terlalu banyak pesan. */
object ReportBatcher {

    const val SEPARATOR = "\n\n— — —\n\n"

    fun take(pending: List<QueuedReport>, maxLength: Int = TelegramFormat.MAX_MESSAGE): List<QueuedReport> {
        if (pending.isEmpty()) return emptyList()
        val batch = mutableListOf(pending.first())
        var length = pending.first().text.length
        for (report in pending.drop(1)) {
            val next = length + SEPARATOR.length + report.text.length
            if (next > maxLength) break
            batch.add(report)
            length = next
        }
        return batch
    }

    fun join(batch: List<QueuedReport>): String = batch.joinToString(SEPARATOR) { it.text }
}
