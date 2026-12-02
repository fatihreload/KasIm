package com.printerstruk.app.product

import android.content.Context
import java.io.File

/** Menyimpan daftar produk di memori HP (file products.tsv di folder aplikasi). */
class ProductStore(context: Context) {

    private val file = File(context.filesDir, "products.tsv")

    @Synchronized
    fun all(): List<Product> = try {
        if (file.exists()) ProductCodec.decode(file.readText()) else emptyList()
    } catch (e: Exception) {
        emptyList()
    }

    @Synchronized
    fun save(product: Product): Product {
        val (list, saved) = ProductList.upsert(all(), product)
        write(list)
        return saved
    }

    @Synchronized
    fun delete(id: Long) {
        write(ProductList.remove(all(), id))
    }

    /**
     * Mengubah stok beberapa produk sekaligus ([deltas]: id produk → perubahan, negatif = berkurang).
     * Hanya produk yang stoknya dihitung yang berubah. Mengembalikan produk yang berubah (dengan stok terbaru).
     */
    @Synchronized
    fun adjustStock(deltas: Map<Long, Int>): List<Product> {
        if (deltas.isEmpty()) return emptyList()
        val before = all()
        val after = StockOps.apply(before, deltas)
        val changed = after.filterIndexed { index, p -> p != before[index] }
        if (changed.isNotEmpty()) write(after)
        return changed
    }

    /** Ditulis ke file sementara dulu lalu diganti, agar data tidak rusak bila HP mati saat menyimpan. */
    private fun write(products: List<Product>) {
        val tmp = File(file.parentFile, "products.tmp")
        tmp.writeText(ProductCodec.encode(products))
        if (!tmp.renameTo(file)) {
            file.writeText(ProductCodec.encode(products))
            tmp.delete()
        }
    }
}
