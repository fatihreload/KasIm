package com.printerstruk.app.product

import android.content.Context
import com.printerstruk.app.store.StoreType
import java.io.File

/** Penyimpanan kategori terpisah untuk toko grosir dan eceran. */
class ProductCategoryStore(context: Context) {
    private val dir = context.filesDir
    private val file: File
        get() = File(dir, if (StoreType.isGrosir) FILE_GROSIR else FILE_ECERAN)

    @Synchronized
    fun all(): List<String> = runCatching {
        if (!file.exists()) emptyList() else file.readLines()
            .map { it.trim().take(40) }
            .filter { it.isNotBlank() }
            .distinctBy { it.lowercase() }
            .sortedBy { it.lowercase() }
    }.getOrDefault(emptyList())

    @Synchronized
    fun add(name: String): Boolean {
        val value = normalize(name) ?: return false
        val current = all()
        if (current.any { it.equals(value, ignoreCase = true) }) return false
        write(current + value)
        return true
    }

    @Synchronized
    fun rename(oldName: String, newName: String): Boolean {
        val value = normalize(newName) ?: return false
        val current = all()
        if (current.none { it.equals(oldName, ignoreCase = true) }) return false
        if (current.any { !it.equals(oldName, true) && it.equals(value, true) }) return false
        write(current.map { if (it.equals(oldName, true)) value else it })
        return true
    }

    @Synchronized
    fun delete(name: String) { write(all().filterNot { it.equals(name, true) }) }

    private fun normalize(name: String): String? = name.trim().replace(Regex("\\s+"), " ").take(40).takeIf { it.isNotBlank() }

    private fun write(names: List<String>) {
        file.parentFile?.mkdirs()
        val tmp = File(file.parentFile, file.name + ".tmp")
        tmp.writeText(names.distinctBy { it.lowercase() }.sortedBy { it.lowercase() }.joinToString("\n"))
        if (!tmp.renameTo(file)) { file.writeText(tmp.readText()); tmp.delete() }
    }

    companion object {
        const val FILE_GROSIR = "product_categories.txt"
        const val FILE_ECERAN = "product_categories_eceran.txt"
    }
}
