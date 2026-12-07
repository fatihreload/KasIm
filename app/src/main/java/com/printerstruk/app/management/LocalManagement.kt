package com.printerstruk.app.management

import android.content.Context
import android.net.Uri
import java.io.File
import java.util.zip.ZipEntry
import java.util.zip.ZipInputStream
import java.util.zip.ZipOutputStream
import java.util.concurrent.atomic.AtomicBoolean

/** Pengeluaran toko tersimpan lokal. */
data class Expense(val id: Long, val time: Long, val category: String, val note: String, val amount: Long)

class ExpenseStore(context: Context) {
    private val file = File(context.filesDir, "expenses.tsv")
    @Synchronized fun all(): List<Expense> = runCatching {
        if (!file.exists()) emptyList() else file.readLines().mapNotNull { line ->
            val p = line.split('\t'); if (p.size < 5) return@mapNotNull null
            Expense(p[0].toLongOrNull() ?: return@mapNotNull null, p[1].toLongOrNull() ?: return@mapNotNull null,
                p[2], p[3], p[4].toLongOrNull() ?: return@mapNotNull null)
        }
    }.getOrDefault(emptyList())
    @Synchronized fun add(category: String, note: String, amount: Long, time: Long = System.currentTimeMillis()): Expense {
        require(amount > 0)
        val e = Expense(System.currentTimeMillis(), time, clean(category), clean(note), amount)
        val all = all() + e
        write(all); return e
    }
    @Synchronized fun deleteBetween(start: Long, end: Long, query: String = ""): Int { val q=query.lowercase(); val old=all(); val keep=old.filterNot { it.time in start..end && (q.isBlank() || "${it.category} ${it.note}".lowercase().contains(q)) }; val removed=old.size-keep.size; write(keep); return removed }
    private fun write(list: List<Expense>) {
        val tmp = File(file.parentFile, "expenses.tmp")
        tmp.writeText(list.joinToString("\n") { "${it.id}\t${it.time}\t${clean(it.category)}\t${clean(it.note)}\t${it.amount}" })
        if (!tmp.renameTo(file)) { file.writeText(tmp.readText()); tmp.delete() }
    }
    private fun clean(s: String) = s.replace('\t',' ').replace('\n',' ').replace('\r',' ').trim()
}

data class StockMovement(val id: Long, val time: Long, val productId: Long, val productName: String, val type: String, val quantity: Int, val before: Int, val after: Int, val note: String)

class StockMovementStore(context: Context) {
    private val file = File(context.filesDir, "stock_history.tsv")
    @Synchronized fun all(): List<StockMovement> = runCatching {
        if (!file.exists()) emptyList() else file.readLines().mapNotNull { line ->
            val p=line.split('\t'); if(p.size<9) return@mapNotNull null
            StockMovement(p[0].toLongOrNull()?:return@mapNotNull null,p[1].toLongOrNull()?:return@mapNotNull null,
                p[2].toLongOrNull()?:return@mapNotNull null,p[3],p[4],p[5].toIntOrNull()?:0,
                p[6].toIntOrNull()?:0,p[7].toIntOrNull()?:0,p[8])
        }.sortedByDescending { it.time }
    }.getOrDefault(emptyList())
    @Synchronized fun add(productId: Long, name: String, type: String, quantity: Int, before: Int, after: Int, note: String = "") {
        val rows = all().toMutableList()
        rows += StockMovement(System.currentTimeMillis(), System.currentTimeMillis(), productId, clean(name), type, quantity, before, after, clean(note))
        val tmp=File(file.parentFile,"stock_history.tmp")
        tmp.writeText(rows.sortedBy { it.time }.joinToString("\n") { listOf(it.id,it.time,it.productId,clean(it.productName),clean(it.type),it.quantity,it.before,it.after,clean(it.note)).joinToString("\t") })
        if(!tmp.renameTo(file)){file.writeText(tmp.readText());tmp.delete()}
    }
    @Synchronized fun deleteBetween(start: Long, end: Long, query: String = ""): Int { val q=query.lowercase(); val old = all(); val keep = old.filterNot { it.time in start..end && (q.isBlank() || "${it.productName} ${it.type} ${it.note}".lowercase().contains(q)) }; val removed = old.size - keep.size; val tmp=File(file.parentFile,"stock_history.tmp"); tmp.writeText(keep.sortedBy { it.time }.joinToString("\n") { listOf(it.id,it.time,it.productId,clean(it.productName),clean(it.type),it.quantity,it.before,it.after,clean(it.note)).joinToString("\t") }); if(!tmp.renameTo(file)){file.writeText(tmp.readText());tmp.delete()}; return removed }
    private fun clean(s:String)=s.replace('\t',' ').replace('\n',' ').replace('\r',' ').trim()
}

/** Backup ZIP lokal. Restore divalidasi dan diekstrak ke staging sebelum file aktif diganti. */
object LocalBackup {
    private val autoBackupRunning = AtomicBoolean(false)
    private const val MAX_ENTRIES = 5000
    private const val MAX_UNCOMPRESSED = 100L * 1024L * 1024L

    fun export(context: Context, uri: Uri) {
        context.contentResolver.openOutputStream(uri)?.use { raw ->
            ZipOutputStream(raw).use { zip ->
                val files = context.filesDir.walkTopDown().filter { it.isFile && it.name != "auto_backup.kaspin" }.toList()
                files.forEach { file ->
                    val name = "files/" + file.relativeTo(context.filesDir).invariantSeparatorsPath
                    zip.putNextEntry(ZipEntry(name)); file.inputStream().use { it.copyTo(zip) }; zip.closeEntry()
                }
                val prefs = File(context.applicationInfo.dataDir, "shared_prefs")
                prefs.listFiles()?.filter { it.isFile }?.forEach { file ->
                    zip.putNextEntry(ZipEntry("prefs/${file.name}")); file.inputStream().use { it.copyTo(zip) }; zip.closeEntry()
                }
                zip.putNextEntry(ZipEntry("backup.info")); zip.write("KasPin By Fatih backup v1".toByteArray()); zip.closeEntry()
            }
        } ?: error("Tidak dapat membuat file backup")
    }

    /**
     * Menjalankan backup otomatis di thread latar agar perpindahan layar/tema
     * tidak tertahan oleh proses kompresi file di main thread.
     * Backup yang sedang berjalan tidak digandakan.
     */
    fun autoBackupAsync(context: Context) {
        if (!autoBackupRunning.compareAndSet(false, true)) return
        Thread({
            try {
                autoBackup(context.applicationContext)
            } finally {
                autoBackupRunning.set(false)
            }
        }, "kaspin-auto-backup").start()
    }

    fun autoBackup(context: Context) {
        runCatching {
            val target = File(context.filesDir, "auto_backup.kaspin")
            val temp = File(context.filesDir, "auto_backup.tmp")
            ZipOutputStream(temp.outputStream()).use { zip ->
                context.filesDir.walkTopDown().filter { it.isFile && it != target && it != temp }.forEach { file ->
                    zip.putNextEntry(ZipEntry("files/" + file.relativeTo(context.filesDir).invariantSeparatorsPath))
                    file.inputStream().use { it.copyTo(zip) }; zip.closeEntry()
                }
                val prefs = File(context.applicationInfo.dataDir, "shared_prefs")
                prefs.listFiles()?.filter { it.isFile }?.forEach { file ->
                    zip.putNextEntry(ZipEntry("prefs/${file.name}")); file.inputStream().use { it.copyTo(zip) }; zip.closeEntry()
                }
                zip.putNextEntry(ZipEntry("backup.info")); zip.write("KasPin By Fatih backup v1".toByteArray()); zip.closeEntry()
            }
            if (!temp.renameTo(target)) { temp.copyTo(target, overwrite = true); temp.delete() }
        }
    }

    fun restore(context: Context, uri: Uri) {
        val staging = File(context.cacheDir, "restore_staging").apply { deleteRecursively(); mkdirs() }
        var count = 0; var total = 0L; var hasInfo = false
        context.contentResolver.openInputStream(uri)?.use { input -> ZipInputStream(input).use { zip ->
            while (true) {
                val entry = zip.nextEntry ?: break
                count++; require(count <= MAX_ENTRIES) { "Backup berisi terlalu banyak file" }
                val name = entry.name.replace('\\','/')
                require(!name.startsWith("/") && !name.split('/').any { it == ".." }) { "Struktur backup tidak aman" }
                if (name == "backup.info") { hasInfo = true; zip.closeEntry(); continue }
                require(name.startsWith("files/") || name.startsWith("prefs/")) { "Format backup tidak dikenal" }
                val dest = File(staging, name).canonicalFile
                require(dest.path.startsWith(staging.canonicalPath + File.separator)) { "Isi backup tidak valid" }
                dest.parentFile?.mkdirs()
                dest.outputStream().use { out ->
                    val buffer=ByteArray(8192); while(true){ val n=zip.read(buffer); if(n<0) break; total+=n; require(total<=MAX_UNCOMPRESSED){"Ukuran backup terlalu besar"}; out.write(buffer,0,n) }
                }
                zip.closeEntry()
            }
        } } ?: error("File backup tidak bisa dibuka")
        require(hasInfo) { "File ini bukan backup KasPin By Fatih" }
        val stagedProducts = File(staging, "files/products.tsv")
        val stagedGrosir = File(staging, "files/products_grosir.tsv")
        require(stagedProducts.exists() || stagedGrosir.exists()) { "Data produk tidak ditemukan dalam backup" }
        // Buat snapshot rollback terlebih dahulu. Jika penyalinan gagal, file lama dipulihkan.
        val liveFiles = context.filesDir
        val rollback = File(context.cacheDir, "restore_rollback").apply { deleteRecursively(); mkdirs() }
        val livePrefs = File(context.applicationInfo.dataDir, "shared_prefs")
        val rollbackFiles = File(rollback, "files").apply { mkdirs() }
        liveFiles.walkTopDown().filter { it.isFile && it.name != "auto_backup.kaspin" }.forEach { src ->
            val dst = File(rollbackFiles, src.relativeTo(liveFiles).path); dst.parentFile?.mkdirs(); src.copyTo(dst, overwrite = true)
        }
        val rollbackPrefs = File(rollback, "prefs").apply { mkdirs() }
        livePrefs.listFiles()?.filter { it.isFile }?.forEach { src -> src.copyTo(File(rollbackPrefs, src.name), overwrite = true) }
        try {
            val stagedFiles = File(staging, "files")
            // Backup lama (sebelum produk Eceran/Grosir dipisah) hanya punya products.tsv: buang katalog grosir lama
            // di HP ini agar data dipisah ulang dari backup, bukan tercampur.
            if (!stagedGrosir.exists()) File(liveFiles, "products_grosir.tsv").delete()
            if (!stagedProducts.exists()) File(liveFiles, "products.tsv").delete()
            stagedFiles.walkTopDown().filter { it.isFile }.forEach { src ->
                val relative = src.relativeTo(stagedFiles)
                val dst = File(liveFiles, relative.path); dst.parentFile?.mkdirs()
                src.copyTo(dst, overwrite = true)
            }
            val stagedPrefs = File(staging, "prefs")
            if (stagedPrefs.exists()) stagedPrefs.listFiles()?.forEach { src ->
                val dst = File(livePrefs, src.name); dst.parentFile?.mkdirs(); src.copyTo(dst, overwrite = true)
            }
        } catch (failure: Exception) {
            rollbackFiles.walkTopDown().filter { it.isFile }.forEach { src ->
                val dst = File(liveFiles, src.relativeTo(rollbackFiles).path); dst.parentFile?.mkdirs(); src.copyTo(dst, overwrite = true)
            }
            rollbackPrefs.listFiles()?.filter { it.isFile }?.forEach { src -> src.copyTo(File(livePrefs, src.name), overwrite = true) }
            throw failure
        } finally {
            rollback.deleteRecursively(); staging.deleteRecursively()
        }
    }
}


/** Penanda struk pembelian yang sudah diimpor untuk mencegah stok/pengeluaran tercatat ganda. */
class PurchaseImportStore(context: Context) {
    private val file = File(context.filesDir, "purchase_imports.txt")
    @Synchronized fun contains(fingerprint: String): Boolean = runCatching {
        file.exists() && file.readLines().any { it.trim() == fingerprint }
    }.getOrDefault(false)
    @Synchronized fun mark(fingerprint: String) {
        require(fingerprint.matches(Regex("[a-fA-F0-9]{64}")))
        val values = if (file.exists()) file.readLines().filter { it.isNotBlank() }.toMutableSet() else linkedSetOf()
        values += fingerprint
        val tmp = File(file.parentFile, "purchase_imports.tmp")
        tmp.writeText(values.joinToString("\n"))
        if (!tmp.renameTo(file)) { file.writeText(tmp.readText()); tmp.delete() }
    }
}
