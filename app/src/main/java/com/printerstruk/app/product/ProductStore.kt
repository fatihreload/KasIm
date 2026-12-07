package com.printerstruk.app.product

import android.content.Context
import java.io.File

/**
 * Menyimpan daftar produk di memori HP. Produk ECERAN dan GROSIR disimpan terpisah:
 * - products.tsv          -> katalog toko Eceran
 * - products_grosir.tsv   -> katalog toko Grosir
 * Katalog yang dibaca/ditulis mengikuti jenis toko aktif ([StoreMode.grosir]).
 * Kedua file berada di folder aplikasi sehingga otomatis ikut backup.
 */
class ProductStore(context: Context) {

    private val eceranFile = File(context.filesDir, "products.tsv")
    private val grosirFile = File(context.filesDir, "products_grosir.tsv")

    private val file: File get() = if (StoreMode.grosir) grosirFile else eceranFile
    private val otherFile: File get() = if (StoreMode.grosir) eceranFile else grosirFile

    /**
     * Pemisahan data lama: sebelumnya semua produk ada di products.tsv.
     * Produk yang satuan dasarnya pack masuk katalog Grosir, sisanya tetap di katalog Eceran.
     * Berjalan sekali (selama products_grosir.tsv belum ada).
     */
    private fun ensureSplit() {
        if (grosirFile.exists() || !eceranFile.exists()) return
        try {
            val legacy = ProductCodec.decode(eceranFile.readText())
            val (grosir, eceran) = legacy.partition { it.isPackBase }
            writeTo(grosirFile, grosir)
            writeTo(eceranFile, eceran)
        } catch (e: Exception) {
            // Jika gagal, biarkan data lama apa adanya; dicoba lagi pada pemanggilan berikutnya.
        }
    }

    private fun readFrom(f: File): List<Product> = try {
        if (f.exists()) ProductCodec.decode(f.readText()) else emptyList()
    } catch (e: Exception) {
        emptyList()
    }

    @Synchronized
    fun all(): List<Product> {
        ensureSplit()
        return readFrom(file)
    }

    @Synchronized
    fun save(product: Product): Product {
        ensureSplit()
        val (list, saved) = ProductList.upsert(readFrom(file), product)
        writeTo(file, list)
        return saved
    }

    @Synchronized
    fun delete(id: Long) {
        ensureSplit()
        writeTo(file, ProductList.remove(readFrom(file), id))
    }

    /**
     * Mengubah stok beberapa produk sekaligus ([deltas]: id produk → perubahan, negatif = berkurang).
     * Hanya produk yang stoknya dihitung yang berubah. Produk dicari di katalog aktif dulu, lalu katalog
     * lainnya (agar transaksi lama dari jenis toko lain tetap bisa dikembalikan stoknya).
     * Mengembalikan produk yang berubah (dengan stok terbaru).
     */
    @Synchronized
    fun adjustStock(deltas: Map<Long, Int>): List<Product> {
        if (deltas.isEmpty()) return emptyList()
        ensureSplit()
        val changedAll = mutableListOf<Product>()
        for (f in listOf(file, otherFile)) {
            val before = readFrom(f)
            val ids = before.map { it.id }.toSet()
            val mine = deltas.filterKeys { it in ids }
            if (mine.isEmpty()) continue
            val after = StockOps.apply(before, mine)
            val changed = after.filterIndexed { index, p -> p != before[index] }
            if (changed.isNotEmpty()) {
                writeTo(f, after)
                changedAll += changed
            }
        }
        return changedAll
    }

    /** Ditulis ke file sementara dulu lalu diganti, agar data tidak rusak bila HP mati saat menyimpan. */
    private fun writeTo(target: File, products: List<Product>) {
        val tmp = File(target.parentFile, target.name + ".tmp")
        tmp.writeText(ProductCodec.encode(products))
        if (!tmp.renameTo(target)) {
            target.writeText(ProductCodec.encode(products))
            tmp.delete()
        }
    }
}
