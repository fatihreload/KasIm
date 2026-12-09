package com.printerstruk.app.receipt

/** Operasi daftar belanja (keranjang) di tab Struk. */
object CartOps {

    const val MAX_QTY = 99_999

    /**
     * Menambah barang. Jika barang yang sama (nama & harga) sudah ada, jumlahnya ditambah.
     * [cost] = modal per pcs (0 = tidak diketahui). [productId] = id produk (0 = barang manual).
     * Mengembalikan jumlah baru.
     */
    fun add(
        items: MutableList<ReceiptItem>,
        name: String,
        price: Long,
        qty: Int = 1,
        cost: Long = 0L,
        productId: Long = 0L,
        unitQty: Int = 1,
        normalPrice: Long = 0L
    ): Int {
        val index = items.indexOfFirst { it.name == name && it.price == price && it.productId == productId && it.unitQty == unitQty }
        return if (index >= 0) {
            val old = items[index]
            val newQty = (old.qty + qty).coerceAtMost(MAX_QTY)
            items[index] = old.copy(
                qty = newQty,
                cost = if (old.cost > 0L) old.cost else cost,
                productId = if (old.productId > 0L) old.productId else productId.coerceAtLeast(0L),
                normalPrice = if (normalPrice > 0L) normalPrice else old.normalPrice
            )
            newQty
        } else {
            val newQty = qty.coerceIn(1, MAX_QTY)
            items.add(ReceiptItem(name, newQty, price, cost.coerceAtLeast(0L), productId.coerceAtLeast(0L), unitQty.coerceAtLeast(1),
                normalPrice = if (normalPrice > price) normalPrice else 0L))
            newQty
        }
    }

    fun qtyOf(items: List<ReceiptItem>, name: String, price: Long, productId: Long = 0L, unitQty: Int = 1): Int =
        items.firstOrNull { it.name == name && it.price == price && it.productId == productId && it.unitQty == unitQty }?.qty ?: 0

    /** Mengubah jumlah sebanyak [delta]. Barang dihapus bila jumlahnya menjadi 0. */
    fun changeQty(items: MutableList<ReceiptItem>, index: Int, delta: Int) {
        val item = items.getOrNull(index) ?: return
        setQty(items, index, item.qty + delta)
    }

    /** Mengatur jumlah. Barang dihapus bila jumlahnya 0 atau kurang. */
    fun setQty(items: MutableList<ReceiptItem>, index: Int, qty: Int) {
        if (index !in items.indices) return
        if (qty <= 0) {
            items.removeAt(index)
        } else {
            items[index] = items[index].copy(qty = qty.coerceAtMost(MAX_QTY))
        }
    }

    fun totalQty(items: List<ReceiptItem>): Int = items.sumOf { it.qty }
}
