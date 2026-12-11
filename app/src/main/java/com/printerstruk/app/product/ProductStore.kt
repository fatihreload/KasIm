package com.printerstruk.app.product

import android.content.Context
import com.printerstruk.app.store.StoreType
import java.io.File

/**
 * Menyimpan daftar produk di memori HP. Toko grosir memakai products.tsv (data lama),
 * toko eceran memakai products_eceran.tsv, jadi daftar produk kedua jenis toko terpisah.
 */
class ProductStore(context: Context) {

    private val dir = context.filesDir

    /** File produk sesuai jenis toko yang sedang aktif. */
    private val file: File
        get() = File(dir, if (StoreType.isGrosir) FILE_GROSIR else FILE_ECERAN)

    @Synchronized
    fun all(): List<Product> = try {
        if (file.exists()) ProductCodec.decode(file.readText()) else emptyList()
    } catch (e: Exception) {
        emptyList()
    }

    @Synchronized
    fun save(product: Product): Product {
        val current = all()
        // Id produk eceran dimulai dari angka besar agar tidak bentrok dengan id produk grosir
        // (foto produk dan riwayat memakai id produk).
        val toSave = if (product.id <= 0L && !StoreType.isGrosir) {
            product.copy(id = maxOf(current.maxOfOrNull { it.id } ?: 0L, ECERAN_ID_BASE) + 1)
        } else product
        val (list, saved) = ProductList.upsert(current, toSave)
        write(list)
        return saved
    }

    @Synchronized
    fun delete(id: Long) {
        write(ProductList.remove(all(), id))
    }

    /** Menghapus beberapa produk sekaligus tanpa menyentuh riwayat transaksi. */
    @Synchronized
    fun deleteMany(ids: Set<Long>): Int {
        if (ids.isEmpty()) return 0
        val before = all()
        val after = before.filterNot { it.id in ids }
        val removed = before.size - after.size
        if (removed > 0) write(after)
        return removed
    }

    /** Mengganti nama kategori pada semua produk yang memakainya. Mengembalikan jumlah produk yang berubah. */
    @Synchronized
    fun renameCategory(oldName: String, newName: String): Int {
        val before = all()
        val after = before.map { if (it.category.equals(oldName, true)) it.copy(category = newName) else it }
        val changed = after.count { it.category.isNotBlank() && before.any { b -> b.id == it.id && b.category != it.category } }
        if (changed > 0) write(after)
        return changed
    }

    /** Menghapus kategori dari produk (produknya sendiri tidak dihapus, hanya menjadi "Tanpa kategori"). */
    @Synchronized
    fun clearCategory(name: String): Int {
        val before = all()
        val after = before.map { if (it.category.equals(name, true)) it.copy(category = "") else it }
        val changed = before.count { it.category.equals(name, true) }
        if (changed > 0) write(after)
        return changed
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

    companion object {
        const val FILE_GROSIR = "products.tsv"
        const val FILE_ECERAN = "products_eceran.tsv"
        private const val ECERAN_ID_BASE = 1_000_000L
    }
}
