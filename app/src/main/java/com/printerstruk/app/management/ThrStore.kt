package com.printerstruk.app.management

import android.content.Context
import com.printerstruk.app.store.StoreType
import java.io.File

/** Satu THR yang diberikan. [amount] 0 berarti berupa barang (dijelaskan di [note]). */
data class Thr(
    val id: Long,
    val time: Long,
    val type: String,
    val name: String,
    val phone: String,
    val amount: Long,
    val note: String
)

/** Disimpan di thr.tsv (terpisah per jenis toko), jadi ikut Backup & Restore. */
class ThrStore(context: Context) {
    private val dir: File = context.filesDir
    private val file: File get() = StoreType.dataFile(dir, "thr.tsv")

    // Sengaja tidak menelan error baca: penyimpanan berikutnya bisa menimpa data lama.
    @Synchronized
    fun all(): List<Thr> = if (!file.exists()) emptyList() else file.readLines().mapNotNull { line ->
        val p = line.split('\t')
        if (p.size < 7) null else Thr(
            p[0].toLongOrNull() ?: return@mapNotNull null, p[1].toLongOrNull() ?: 0L,
            p[2], p[3], p[4], p[5].toLongOrNull() ?: 0L, p[6]
        )
    }

    @Synchronized
    fun add(items: List<Thr>) = write(all() + items)

    @Synchronized
    fun delete(id: Long) = write(all().filterNot { it.id == id })

    private fun clean(s: String) = s.replace(Regex("[\\t\\r\\n]+"), " ").trim()

    private fun write(list: List<Thr>) {
        val text = list.joinToString("") {
            listOf(it.id, it.time, clean(it.type), clean(it.name), clean(it.phone), it.amount, clean(it.note))
                .joinToString("\t") + "\n"
        }
        val tmp = File(file.parentFile, "thr.tmp")
        tmp.writeText(text)
        if (!tmp.renameTo(file)) {
            file.writeText(text)
            tmp.delete()
        }
    }
}
