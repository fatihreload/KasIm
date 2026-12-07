package com.printerstruk.app.product

import com.printerstruk.app.receipt.ReceiptItem

/** Perhitungan stok produk (tanpa menyentuh penyimpanan). */
object StockOps {

    /** Stok sebesar ini atau kurang dianggap menipis. */
    const val LOW_STOCK = 5

    /** Jumlah barang per id produk. Barang manual (id 0) tidak dihitung. */
    fun qtyByProduct(items: List<ReceiptItem>): Map<Long, Int> =
        items.filter { it.productId > 0L }
            .groupBy { it.productId }
            .mapValues { (_, list) ->
                // Stok dihitung dalam renceng: 1 pack/dus mengurangi sebanyak isinya.
                list.sumOf { it.qty.toLong() * it.unitQty.coerceAtLeast(1) }.coerceAtMost(Int.MAX_VALUE.toLong()).toInt()
            }

    /**
     * Perubahan stok bila isi transaksi berubah dari [old] menjadi [new]
     * (negatif = stok berkurang). Transaksi baru: old kosong. Transaksi dihapus: new kosong.
     */
    fun delta(old: List<ReceiptItem>, new: List<ReceiptItem>): Map<Long, Int> {
        val a = qtyByProduct(old)
        val b = qtyByProduct(new)
        val result = mutableMapOf<Long, Int>()
        for (id in a.keys + b.keys) {
            val d = (a[id] ?: 0) - (b[id] ?: 0)
            if (d != 0) result[id] = d
        }
        return result
    }

    /** Menerapkan perubahan stok. Hanya produk yang stoknya dihitung yang berubah. */
    fun apply(products: List<Product>, deltas: Map<Long, Int>): List<Product> =
        products.map { p ->
            val d = deltas[p.id]
            if (d != null && p.trackStock) p.copy(stock = p.stock + d) else p
        }

    fun isLow(p: Product): Boolean = p.trackStock && p.stock <= LOW_STOCK

    /** Teks stok untuk daftar produk (kosong bila stok tidak dihitung). */
    fun label(p: Product): String = when {
        !p.trackStock -> ""
        p.stock < 0 -> "Stok ${p.stock} (cek ulang stok)"
        p.stock == 0 -> "Stok HABIS"
        p.stock <= LOW_STOCK -> "Stok ${p.stock} • menipis"
        else -> "Stok ${p.stock}"
    }
}
