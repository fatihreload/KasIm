package com.printerstruk.app.product

/**
 * Satu produk toko.
 * [price] = harga jual, [cost] = modal / harga beli (0 = belum diisi). [barcode] boleh kosong.
 */
data class Product(
    val id: Long,
    val name: String,
    val price: Long,
    val barcode: String = "",
    val cost: Long = 0L,
    /** true = stok produk ini dihitung otomatis (berkurang saat terjual). */
    val trackStock: Boolean = false,
    /** Sisa stok. Hanya berarti bila [trackStock] true. */
    val stock: Int = 0
) {
    val hasCost: Boolean get() = cost > 0L
    val profitPerUnit: Long get() = price - cost
}

/**
 * Format penyimpanan daftar produk: satu produk per baris, kolom dipisah TAB
 * (id, nama, harga jual, barcode, modal, stok, hitung_stok 1/0). Mudah dibaca dan tahan terhadap koma/titik di nama produk.
 * File versi lama (tanpa kolom modal / stok) tetap terbaca; modal dianggap belum diisi dan stok tidak dihitung.
 */
object ProductCodec {

    private const val HEADER = "#printerstruk-produk v3"

    fun encode(products: List<Product>): String = buildString {
        append(HEADER).append('\n')
        for (p in products) {
            append(p.id).append('\t')
            append(clean(p.name)).append('\t')
            append(p.price).append('\t')
            append(clean(p.barcode)).append('\t')
            append(p.cost).append('\t')
            append(p.stock).append('\t')
            append(if (p.trackStock) "1" else "0").append('\n')
        }
    }

    fun decode(text: String): List<Product> = text.lineSequence()
        .map { it.trimEnd('\r') }
        .filter { it.isNotBlank() && !it.startsWith("#") }
        .mapNotNull { line ->
            val parts = line.split('\t')
            if (parts.size < 3) return@mapNotNull null
            val id = parts[0].trim().toLongOrNull() ?: return@mapNotNull null
            val name = parts[1].trim()
            val price = parts[2].trim().toLongOrNull() ?: return@mapNotNull null
            if (name.isEmpty()) return@mapNotNull null
            val cost = parts.getOrElse(4) { "" }.trim().toLongOrNull()?.coerceAtLeast(0L) ?: 0L
            val stock = parts.getOrElse(5) { "" }.trim().toIntOrNull() ?: 0
            val track = parts.getOrElse(6) { "" }.trim() == "1"
            Product(id, name, price, parts.getOrElse(3) { "" }.trim(), cost, track, stock)
        }
        .toList()

    private fun clean(s: String): String = s.replace('\t', ' ').replace('\n', ' ').replace('\r', ' ').trim()
}

/** Operasi daftar produk (tanpa menyentuh penyimpanan). */
object ProductList {

    /** Menambah produk baru (id 0 → diberi id baru) atau mengganti produk dengan id yang sama. */
    fun upsert(products: List<Product>, product: Product): Pair<List<Product>, Product> {
        val saved = if (product.id <= 0L) product.copy(id = (products.maxOfOrNull { it.id } ?: 0L) + 1) else product
        val list = products.toMutableList()
        val index = list.indexOfFirst { it.id == saved.id }
        if (index >= 0) list[index] = saved else list.add(saved)
        return list to saved
    }

    fun remove(products: List<Product>, id: Long): List<Product> = products.filterNot { it.id == id }

    /** Produk lain yang sudah memakai barcode ini (untuk mencegah barcode ganda). */
    fun barcodeOwner(products: List<Product>, barcode: String, exceptId: Long?): Product? {
        val code = barcode.trim()
        if (code.isEmpty()) return null
        return products.firstOrNull { it.id != exceptId && sameBarcode(it.barcode, code) }
    }

    /**
     * Membandingkan barcode. Barcode UPC-A (12 digit) dan EAN-13 dengan awalan 0
     * adalah barcode yang sama, jadi nol di depan diabaikan untuk barcode angka.
     */
    fun sameBarcode(a: String, b: String): Boolean {
        val x = a.trim()
        val y = b.trim()
        if (x.isEmpty() || y.isEmpty()) return false
        if (x == y) return true
        if (x.all { it.isDigit() } && y.all { it.isDigit() }) {
            return x.trimStart('0') == y.trimStart('0')
        }
        return false
    }
}

object ProductSearch {

    /** Mencari berdasarkan kata di nama (urutan bebas) atau angka barcode. Hasil urut abjad. */
    fun filter(products: List<Product>, query: String): List<Product> {
        val sorted = products.sortedBy { it.name.lowercase() }
        val q = query.trim().lowercase()
        if (q.isEmpty()) return sorted
        val words = q.split(Regex("\\s+"))
        return sorted.filter { p ->
            val name = p.name.lowercase()
            words.all { name.contains(it) } || (p.barcode.isNotEmpty() && p.barcode.contains(q))
        }
    }

    fun findByBarcode(products: List<Product>, code: String): Product? =
        products.firstOrNull { ProductList.sameBarcode(it.barcode, code) }
}
