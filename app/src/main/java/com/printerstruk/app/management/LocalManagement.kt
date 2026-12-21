package com.printerstruk.app.management

import com.printerstruk.app.store.StoreType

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
    private val dir: File = context.filesDir
    private val file: File get() = StoreType.dataFile(dir, "expenses.tsv")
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
    private val dir: File = context.filesDir
    private val file: File get() = StoreType.dataFile(dir, "stock_history.tsv")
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

/** Backup ZIP lokal dengan manifest, pemeriksaan integritas, dan restore penuh yang dapat di-rollback. */
object LocalBackup {
    private val autoBackupRunning = AtomicBoolean(false)
    private const val MAX_ENTRIES = 10000
    private const val MAX_UNCOMPRESSED = 512L * 1024L * 1024L
    private const val INFO_ENTRY = "backup.info"
    private const val FORMAT_NAME = "KasImBackup"
    private const val FORMAT_VERSION = 2
    // Lisensi/trial terikat perangkat; jangan dipindahkan melalui backup ke HP lain.
    private const val DEVICE_LICENSE_PREFS = "kasir_pintar_license.xml"
    private const val AUTO_BACKUP_FILE = "auto_backup.kaspin"

    private data class BackupItem(val zipPath: String, val file: File, val size: Long, val sha256: String)

    private fun isDeviceLicensePref(name: String): Boolean =
        name == DEVICE_LICENSE_PREFS || name.startsWith("$DEVICE_LICENSE_PREFS.")

    private val MEDIA_EXTENSIONS = setOf("jpg", "jpeg", "png", "webp", "gif", "heic", "bmp")

    private fun collectItems(context: Context, includeMedia: Boolean = true): List<BackupItem> {
        val result = mutableListOf<BackupItem>()
        context.filesDir.walkTopDown().filter {
            it.isFile && it.name != AUTO_BACKUP_FILE && it.name != "auto_backup.tmp" &&
                (includeMedia || it.extension.lowercase() !in MEDIA_EXTENSIONS)
        }.forEach { file ->
            result += BackupItem("files/" + file.relativeTo(context.filesDir).invariantSeparatorsPath, file, file.length(), sha256(file))
        }
        val prefs = File(context.applicationInfo.dataDir, "shared_prefs")
        prefs.listFiles()?.filter { it.isFile && !isDeviceLicensePref(it.name) }?.forEach { file ->
            result += BackupItem("prefs/${file.name}", file, file.length(), sha256(file))
        }
        // Disiapkan juga untuk database lokal bila modul berikutnya menggunakannya.
        val databases = File(context.applicationInfo.dataDir, "databases")
        databases.listFiles()?.filter { it.isFile }?.forEach { file ->
            result += BackupItem("db/${file.name}", file, file.length(), sha256(file))
        }
        return result
    }

    private fun sha256(file: File): String {
        val digest = java.security.MessageDigest.getInstance("SHA-256")
        file.inputStream().use { input ->
            val buffer = ByteArray(16 * 1024)
            while (true) { val n = input.read(buffer); if (n < 0) break; digest.update(buffer, 0, n) }
        }
        return digest.digest().joinToString("") { "%02x".format(it) }
    }

    private fun manifest(context: Context, items: List<BackupItem>): ByteArray {
        val rows = org.json.JSONArray()
        items.forEach { item ->
            rows.put(org.json.JSONObject().put("path", item.zipPath).put("size", item.size).put("sha256", item.sha256))
        }
        return org.json.JSONObject()
            .put("format", FORMAT_NAME)
            .put("version", FORMAT_VERSION)
            .put("createdAt", System.currentTimeMillis())
            .put("package", context.packageName)
            .put("fileCount", items.size)
            .put("files", rows)
            .toString().toByteArray(Charsets.UTF_8)
    }

    private fun writeZip(context: Context, output: java.io.OutputStream, includeMedia: Boolean = true) {
        val items = collectItems(context, includeMedia)
        ZipOutputStream(output.buffered()).use { zip ->
            items.forEach { item ->
                zip.putNextEntry(ZipEntry(item.zipPath))
                item.file.inputStream().buffered().use { it.copyTo(zip) }
                zip.closeEntry()
            }
            zip.putNextEntry(ZipEntry(INFO_ENTRY))
            zip.write(manifest(context, items))
            zip.closeEntry()
        }
    }

    fun export(context: Context, uri: Uri) {
        val output = context.contentResolver.openOutputStream(uri) ?: error("Tidak dapat membuat file backup")
        output.use { writeZip(context, it) }
    }

    /** Membuat backup ZIP ke sebuah file (dipakai untuk dikirim ke Telegram). [includeMedia] = false: tanpa foto/gambar. */
    fun exportToFile(context: Context, target: File, includeMedia: Boolean = true) {
        target.parentFile?.mkdirs()
        target.outputStream().use { writeZip(context, it, includeMedia) }
    }

    /** Backup otomatis dijalankan di thread latar agar UI tidak tertahan. */
    fun autoBackupAsync(context: Context) {
        if (!autoBackupRunning.compareAndSet(false, true)) return
        Thread({
            try { autoBackup(context.applicationContext) }
            finally { autoBackupRunning.set(false) }
        }, "kasim-auto-backup").start()
    }

    fun autoBackup(context: Context) {
        runCatching {
            val target = File(context.filesDir, AUTO_BACKUP_FILE)
            val temp = File(context.filesDir, "auto_backup.tmp")
            temp.outputStream().use { writeZip(context, it) }
            if (!temp.renameTo(target)) { temp.copyTo(target, overwrite = true); temp.delete() }
        }
    }

    private fun copyTree(source: File, destination: File) {
        if (!source.exists()) return
        source.walkTopDown().filter { it.isFile }.forEach { src ->
            val dst = File(destination, src.relativeTo(source).path)
            dst.parentFile?.mkdirs()
            src.copyTo(dst, overwrite = true)
        }
    }

    private fun clearChildren(directory: File, preserve: Set<String> = emptySet()) {
        directory.listFiles()?.forEach { child ->
            if (child.name !in preserve) child.deleteRecursively()
        }
    }

    private fun validateEntryName(raw: String): String {
        val name = raw.replace('\\', '/')
        require(name.isNotBlank() && !name.startsWith('/') && !name.contains(':') &&
            name.split('/').none { it.isBlank() || it == "." || it == ".." }) { "Struktur backup tidak aman" }
        require(name == INFO_ENTRY || name.startsWith("files/") || name.startsWith("prefs/") || name.startsWith("db/")) { "Format backup tidak dikenal" }
        return name
    }

    fun restore(context: Context, uri: Uri) {
        val staging = File(context.cacheDir, "restore_staging").apply { deleteRecursively(); mkdirs() }
        val stagedFiles = File(staging, "files")
        val stagedPrefs = File(staging, "prefs")
        val stagedDb = File(staging, "db")
        var count = 0
        var total = 0L
        var infoText: String? = null
        val seen = HashSet<String>()
        try {
            val input = context.contentResolver.openInputStream(uri) ?: error("File backup tidak bisa dibuka")
            input.use { raw -> ZipInputStream(raw.buffered()).use { zip ->
                while (true) {
                    val entry = zip.nextEntry ?: break
                    if (entry.isDirectory) { zip.closeEntry(); continue }
                    count++
                    require(count <= MAX_ENTRIES) { "Backup berisi terlalu banyak file" }
                    val name = validateEntryName(entry.name)
                    require(seen.add(name)) { "Backup berisi nama file ganda: $name" }
                    if (name == INFO_ENTRY) {
                        val bytes = zip.readBytes()
                        require(bytes.size <= 2 * 1024 * 1024) { "Informasi backup tidak valid" }
                        infoText = String(bytes, Charsets.UTF_8)
                    } else {
                        val root = when {
                            name.startsWith("files/") -> stagedFiles
                            name.startsWith("prefs/") -> stagedPrefs
                            else -> stagedDb
                        }
                        val relative = name.substringAfter('/')
                        require(relative.isNotBlank()) { "Nama file backup tidak valid" }
                        val destination = File(root, relative).canonicalFile
                        require(destination.path.startsWith(root.canonicalPath + File.separator)) { "Isi backup tidak valid" }
                        destination.parentFile?.mkdirs()
                        destination.outputStream().buffered().use { out ->
                            val buffer = ByteArray(16 * 1024)
                            while (true) {
                                val n = zip.read(buffer)
                                if (n < 0) break
                                total += n
                                require(total <= MAX_UNCOMPRESSED) { "Ukuran backup melebihi batas 512 MB" }
                                out.write(buffer, 0, n)
                            }
                        }
                    }
                    zip.closeEntry()
                }
            } }

            val info = infoText ?: error("Informasi backup tidak ditemukan")
            val manifestV2 = runCatching { org.json.JSONObject(info) }.getOrNull()
            val manifestItems = if (manifestV2 != null) {
                require(manifestV2.optString("format") == FORMAT_NAME) { "File bukan backup KasIm yang valid" }
                require(manifestV2.optInt("version", -1) == FORMAT_VERSION) { "Versi backup tidak didukung" }
                require(manifestV2.optString("package").removeSuffix(".lite") == context.packageName.removeSuffix(".lite")) { "Backup berasal dari aplikasi yang berbeda" }
                val rows = manifestV2.optJSONArray("files") ?: error("Daftar isi backup tidak ditemukan")
                require(manifestV2.optInt("fileCount", -1) == rows.length()) { "Jumlah file pada manifest tidak cocok" }
                require(rows.length() == seen.size - 1) { "Jumlah file backup tidak cocok" }
                val manifestPaths = HashSet<String>()
                (0 until rows.length()).map { rows.getJSONObject(it) }.also { entries ->
                    entries.forEach { row -> require(manifestPaths.add(row.getString("path"))) { "Manifest berisi file ganda" } }
                    require(manifestPaths == seen - INFO_ENTRY) { "Daftar isi backup tidak lengkap" }
                }
            } else {
                require(info.trim() == "KasPin By Fatih backup v1") { "File bukan backup KasIm yang valid" }
                emptyList()
            }

            if (manifestV2 != null) {
                manifestItems.forEach { row ->
                    val path = row.getString("path")
                    require(path in seen && path != INFO_ENTRY) { "File dalam manifest tidak ditemukan: $path" }
                    val root = when {
                        path.startsWith("files/") -> stagedFiles
                        path.startsWith("prefs/") -> stagedPrefs
                        else -> stagedDb
                    }
                    val file = File(root, path.substringAfter('/'))
                    require(file.isFile && file.length() == row.getLong("size")) { "Ukuran file backup tidak cocok: $path" }
                    require(sha256(file).equals(row.getString("sha256"), ignoreCase = true)) { "Pemeriksaan integritas gagal: $path" }
                }
            }
            require(File(stagedFiles, "products.tsv").exists() || File(stagedFiles, "products_eceran.tsv").exists()) {
                "Data produk tidak ditemukan dalam backup"
            }

            // Jangan pernah memulihkan lisensi/trial perangkat dari arsip lama versi 1.
            stagedPrefs.listFiles()?.filter { isDeviceLicensePref(it.name) }?.forEach { it.delete() }

            // Snapshot penuh sebelum perubahan. Lisensi perangkat tetap dipertahankan di lokasi aktif.
            val rollback = File(context.cacheDir, "restore_rollback").apply { deleteRecursively(); mkdirs() }
            val liveFiles = context.filesDir
            val livePrefs = File(context.applicationInfo.dataDir, "shared_prefs")
            val rollbackFiles = File(rollback, "files").apply { mkdirs() }
            val rollbackPrefs = File(rollback, "prefs").apply { mkdirs() }
            copyTree(liveFiles, rollbackFiles)
            copyTree(livePrefs, rollbackPrefs)
            val rollbackDb = File(rollback, "db").apply { mkdirs() }
            copyTree(File(context.applicationInfo.dataDir, "databases"), rollbackDb)
            try {
                clearChildren(liveFiles, setOf(AUTO_BACKUP_FILE))
                copyTree(stagedFiles, liveFiles)
                livePrefs.mkdirs()
                clearChildren(livePrefs, setOf(DEVICE_LICENSE_PREFS, "$DEVICE_LICENSE_PREFS.bak"))
                copyTree(stagedPrefs, livePrefs)
                val liveDb = File(context.applicationInfo.dataDir, "databases")
                liveDb.mkdirs()
                clearChildren(liveDb)
                copyTree(stagedDb, liveDb)
            } catch (failure: Exception) {
                clearChildren(liveFiles)
                copyTree(rollbackFiles, liveFiles)
                livePrefs.mkdirs()
                clearChildren(livePrefs)
                copyTree(rollbackPrefs, livePrefs)
                val liveDb = File(context.applicationInfo.dataDir, "databases")
                val rollbackDb = File(rollback, "db")
                liveDb.mkdirs()
                clearChildren(liveDb)
                copyTree(rollbackDb, liveDb)
                throw failure
            } finally {
                rollback.deleteRecursively()
            }
        } finally {
            staging.deleteRecursively()
        }
    }
}

/** Penanda struk pembelian yang sudah diimpor untuk mencegah stok/pengeluaran tercatat ganda. */
class PurchaseImportStore(context: Context) {
    private val dir: File = context.filesDir
    private val file: File get() = StoreType.dataFile(dir, "purchase_imports.txt")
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
