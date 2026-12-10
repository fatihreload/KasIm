package com.printerstruk.app.management

import android.content.Context
import com.printerstruk.app.store.StoreType
import java.io.File

/** Satu baris hasil hitung: stok di aplikasi vs jumlah yang dihitung di toko (satuan stok dasar). */
data class StockCheckEntry(
    val productId: Long,
    val productName: String,
    val appStock: Int,
    val counted: Int
) {
    val difference: Int get() = counted - appStock
}

/** Satu kali Cek stok toko yang disimpan sebagai riwayat. [id] juga dipakai sebagai waktu simpan. */
data class StockCheckRecord(
    val id: Long,
    val time: Long,
    val entries: List<StockCheckEntry>
) {
    val sameCount: Int get() = entries.count { it.difference == 0 }
    val lessCount: Int get() = entries.count { it.difference < 0 }
    val moreCount: Int get() = entries.count { it.difference > 0 }
}

/**
 * Riwayat hasil Cek stok toko (stock_checks.tsv di folder aplikasi, jadi ikut Backup & Restore).
 * Satu baris = satu produk: recordId, waktu, productId, nama, stok aplikasi, jumlah dihitung.
 * Menyimpan riwayat TIDAK mengubah stok aplikasi; menghapusnya juga tidak.
 */
class StockCheckStore(context: Context) {

    private val dir: File = context.filesDir
    private val file: File get() = StoreType.dataFile(dir, "stock_checks.tsv")

    private data class Row(val recordId: Long, val time: Long, val entry: StockCheckEntry)

    @Synchronized
    private fun rows(): List<Row> = runCatching {
        if (!file.exists()) emptyList() else file.readLines().mapNotNull { line ->
            val p = line.split('\t')
            if (p.size < 6) return@mapNotNull null
            Row(
                recordId = p[0].toLongOrNull() ?: return@mapNotNull null,
                time = p[1].toLongOrNull() ?: return@mapNotNull null,
                entry = StockCheckEntry(
                    productId = p[2].toLongOrNull() ?: 0L,
                    productName = p[3],
                    appStock = p[4].toIntOrNull() ?: return@mapNotNull null,
                    counted = p[5].toIntOrNull() ?: return@mapNotNull null
                )
            )
        }
    }.getOrDefault(emptyList())

    /** Semua riwayat, terbaru di atas. */
    @Synchronized
    fun all(): List<StockCheckRecord> =
        rows().groupBy { it.recordId }.map { (id, list) ->
            StockCheckRecord(id, list.first().time, list.map { it.entry })
        }.sortedByDescending { it.time }

    @Synchronized
    fun add(entries: List<StockCheckEntry>, time: Long = System.currentTimeMillis()): StockCheckRecord? {
        if (entries.isEmpty()) return null
        var id = time
        val used = rows().map { it.recordId }.toSet()
        while (id in used) id++
        write(rows() + entries.map { Row(id, time, it) })
        return StockCheckRecord(id, time, entries)
    }

    @Synchronized
    fun delete(id: Long) = deleteMany(setOf(id))

    @Synchronized
    fun deleteMany(ids: Set<Long>) {
        if (ids.isEmpty()) return
        write(rows().filterNot { it.recordId in ids })
    }

    private fun write(list: List<Row>) {
        val text = list.joinToString("\n") {
            listOf(it.recordId, it.time, it.entry.productId, clean(it.entry.productName), it.entry.appStock, it.entry.counted)
                .joinToString("\t")
        }
        val tmp = File(file.parentFile, "stock_checks.tmp")
        tmp.writeText(text)
        if (!tmp.renameTo(file)) { file.writeText(text); tmp.delete() }
    }

    private fun clean(s: String) = s.replace('\t', ' ').replace('\n', ' ').replace('\r', ' ').trim()
}
