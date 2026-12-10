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
                // Stok dihitung dalam satuan dasar terkecil: 1 pack/dus mengurangi sebanyak isi konversinya.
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
        else -> {
            val amount = formatQuantity(p, p.stock)
            "Stok $amount" + if (p.stock <= LOW_STOCK) " • menipis" else ""
        }
    }

    /**
     * Stok gabungan untuk kartu produk: satu satuan per baris ("7 Dus" / "3 Pack" / "5 pcs")
     * agar rapi di kolom sempit dan kata tidak terpotong di tengah.
     */
    fun formatQuantityLines(p: Product, quantity: Int): String {
        val text = formatQuantity(p, quantity)
        if (text.contains('(')) return text
        val parts = Regex("\\d+ \\D+?(?= \\d|$)").findAll(text).map { it.value.trim() }.toList()
        return if (parts.size > 1) parts.joinToString("\n") else text
    }

    /** Tampilkan stok gabungan sebagai Dus + Pack + satuan dasar bila hierarki tersedia. */
    fun formatQuantity(p: Product, quantity: Int): String {
        var remaining = quantity.coerceAtLeast(0)
        // Produk grosir tanpa Renceng menyimpan stok langsung dalam Pack atau Dus.
        if (!p.sellsBase) {
            if (p.hasPack && p.hasDus && p.dusPackQty > 0) {
                val dus = remaining / p.dusPackQty
                val packs = remaining % p.dusPackQty
                return when {
                    dus > 0 && packs > 0 -> "$dus Dus $packs Pack"
                    dus > 0 -> "$dus Dus"
                    else -> "$packs Pack"
                }
            }
            return when {
                p.hasPack -> "$remaining Pack"
                p.hasDus -> "$remaining Dus"
                else -> "$remaining ${p.baseUnitWord}"
            }
        }
        if (p.hasDus && p.dusPackQty > 0 && p.packQty > 0) {
            val dus = remaining / p.dusQty
            remaining %= p.dusQty
            val packs = remaining / p.packQty
            remaining %= p.packQty
            return buildList {
                if (dus > 0) add("$dus Dus")
                if (packs > 0) add("$packs Pack")
                if (remaining > 0) add("$remaining ${p.baseUnitWord}")
            }.joinToString(" ").ifEmpty { "0" }
        }
        if (p.hasDus && p.dusQty > 0) {
            val dus = remaining / p.dusQty
            remaining %= p.dusQty
            if (dus > 0) return if (remaining > 0) "$dus Dus $remaining ${p.baseUnitWord}" else "$dus Dus"
        }
        if (p.hasPack && p.packQty > 0) {
            val packs = remaining / p.packQty
            remaining %= p.packQty
            if (packs > 0) return if (remaining > 0) "$packs Pack $remaining ${p.baseUnitWord}" else "$packs Pack"
        }
        return "$remaining ${p.baseUnitWord}"
    }
}
