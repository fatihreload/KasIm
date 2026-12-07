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
    val stock: Int = 0,
    /** Tanggal kedaluwarsa format yyyy-MM-dd. Kosong = produk tidak punya tanggal kedaluwarsa. */
    val expiry: String = "",
    /** Isi 1 pack dalam satuan (0 = tidak dijual per pack). Stok selalu dihitung dalam satuan. */
    val packQty: Int = 0,
    val packPrice: Long = 0L,
    val packCost: Long = 0L,
    /** Isi 1 dus dalam satuan (0 = tidak dijual per dus). */
    val dusQty: Int = 0,
    val dusPrice: Long = 0L,
    val dusCost: Long = 0L,
    /** Harga bertingkat per jumlah satuan (0 = tidak aktif). */
    val wholesaleMinQty: Int = 0,
    val wholesalePrice: Long = 0L,
    /** Persentase diskon khusus harga dus (0 = tidak ada diskon); harga satuan/pack tidak terpengaruh. */
    val discountPercent: Int = 0
) {
    /** Diskon hanya berlaku untuk harga dus; satuan dan pack selalu memakai harga normal. */
    fun priceForUnit(unitQty: Int, basePrice: Long): Long {
        if (!hasDus || unitQty != dusQty) return basePrice
        val percent = discountPercent.coerceIn(0, 100)
        return if (percent == 0) basePrice else (((basePrice / 100L) * (100 - percent)) + ((basePrice % 100L) * (100 - percent)) / 100L).coerceAtLeast(0L)
    }
    val hasPack: Boolean get() = packQty >= 2 && packPrice > 0L

    /**
     * Produk grosir yang satuan terkecilnya adalah PACK (tanpa pcs): disimpan dengan penanda packQty = 1.
     * Harga/modal dasar ([price]/[cost]) adalah harga/modal per pack, dan isi dus dihitung dalam pack.
     */
    val isPackBase: Boolean get() = packQty == 1 && packPrice > 0L
    val hasDus: Boolean get() = dusQty >= 2 && dusPrice > 0L
    val hasMultiUnit: Boolean get() = hasPack || hasDus

    /** Semua satuan yang tersimpan di produk, tanpa memperhatikan mode toko (dipakai untuk menghitung baris lama). */
    fun allSellUnits(): List<SellUnit> = buildList {
        add(SellUnit(if (isPackBase) SellUnit.PACK else SellUnit.SATUAN, 1, price, cost))
        if (hasPack && !isPackBase) add(SellUnit(SellUnit.PACK, packQty, packPrice, packCost))
        if (hasDus) add(SellUnit(SellUnit.DUS, dusQty, dusPrice, dusCost))
    }

    /** Produk dianggap produk grosir bila satuannya pack/dus (satuan dasar pack, atau punya isi pack/dus). */
    val isGrosirProduct: Boolean get() = isPackBase || hasPack || hasDus

    /** Produk eceran = produk yang dijual per satuan (pcs); produk grosir murni (satuan dasar pack) bukan eceran. */
    val isEceranProduct: Boolean get() = !isPackBase

    /** Apakah produk ini ditampilkan pada jenis toko yang sedang aktif. */
    fun shownInCurrentMode(): Boolean = if (StoreMode.grosir) isGrosirProduct else isEceranProduct

    /**
     * Pilihan satuan jual menurut jenis toko yang aktif:
     * - Eceran: hanya satuan (pcs). Pack/dus tidak ditampilkan.
     * - Grosir: hanya pack/dus. Satuan (pcs) tidak ditampilkan.
     * Bila hasil penyaringan kosong (produk milik mode lain), dipakai semua satuan agar tidak error.
     */
    fun sellUnits(): List<SellUnit> {
        val all = allSellUnits()
        val shown = if (StoreMode.grosir) all.filter { it.label != SellUnit.SATUAN } else all.filter { it.label == SellUnit.SATUAN }
        return shown.ifEmpty { all }
    }

    /** Satuan jual untuk [unitQty]; baris lama tetap bisa dihitung walau toko kini berganti mode. */
    fun unitFor(unitQty: Int): SellUnit {
        val units = allSellUnits()
        return units.firstOrNull { it.unitQty == unitQty }
            ?: units[0]
    }

    /**
     * Teks stok sesuai jenis toko, supaya eceran dan grosir tampil berbeda:
     * - Eceran: "16 pcs"
     * - Grosir: "17 Pack / 4 Dus + 1 Pack" (tambahan di belakang hanya bila dus tidak habis dibagi)
     * [stock] dalam satuan dasar produk (pcs; untuk produk grosir berbasis pack = pack).
     */
    fun stockText(stock: Int = this.stock): String {
        val s = stock.coerceAtLeast(0)
        if (!StoreMode.grosir && !isPackBase) return "$s pcs"
        val packSize = when {
            isPackBase -> 1
            hasPack -> packQty
            else -> 0
        }
        val parts = mutableListOf<String>()
        if (packSize > 0) parts += "${s / packSize} Pack"
        if (hasDus) parts += "${s / dusQty} Dus"
        if (parts.isEmpty()) return "$s pcs"
        var text = parts.joinToString(" / ")
        if (hasDus) {
            val rem = s % dusQty
            val remCount = if (packSize > 0) rem / packSize else rem
            if (remCount > 0) text += " + $remCount ${if (packSize > 0) "Pack" else "pcs"}"
        }
        return text
    }

    /** Nama satuan untuk baris belanja yang isinya [unitQty] satuan. */
    fun unitLabelOf(unitQty: Int): String = when {
        unitQty <= 1 -> if (isPackBase) SellUnit.PACK else SellUnit.SATUAN
        hasPack && unitQty == packQty -> SellUnit.PACK
        hasDus && unitQty == dusQty -> SellUnit.DUS
        else -> "isi $unitQty"
    }

    val hasExpiry: Boolean get() = expiry.isNotEmpty()
    val hasCost: Boolean get() = cost > 0L
    val profitPerUnit: Long get() = price - cost
}

/**
 * Format penyimpanan daftar produk: satu produk per baris, kolom dipisah TAB
 * (id, nama, harga jual, barcode, modal, stok, hitung_stok 1/0, kedaluwarsa yyyy-MM-dd, isi_pack, harga_pack, modal_pack, isi_dus, harga_dus, modal_dus, kolom_grosir_lama, kolom_grosir_lama, diskon_dus_persen). Kolom grosir lama diabaikan untuk kompatibilitas file lama.
 * File versi lama (tanpa kolom modal / stok) tetap terbaca; modal dianggap belum diisi dan stok tidak dihitung.
 */
object ProductCodec {

    private const val HEADER = "#printerstruk-produk v7"

    fun encode(products: List<Product>): String = buildString {
        append(HEADER).append('\n')
        for (p in products) {
            append(p.id).append('\t')
            append(clean(p.name)).append('\t')
            append(p.price).append('\t')
            append(clean(p.barcode)).append('\t')
            append(p.cost).append('\t')
            append(p.stock).append('\t')
            append(if (p.trackStock) "1" else "0").append('\t')
            append(if (ExpiryOps.parse(p.expiry) != null) p.expiry else "").append('\t')
            append(p.packQty).append('\t').append(p.packPrice).append('\t').append(p.packCost).append('\t')
            append(p.dusQty).append('\t').append(p.dusPrice).append('\t').append(p.dusCost).append('\t')
            // Kolom lama harga bertingkat dipertahankan kosong agar file lama tetap kompatibel.
            append("0\t0\t")
            append(p.discountPercent.coerceIn(0, 100)).append('\n')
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
            val expiry = parts.getOrElse(7) { "" }.trim().takeIf { ExpiryOps.parse(it) != null } ?: ""
            fun num(i: Int) = parts.getOrElse(i) { "" }.trim().toLongOrNull()?.coerceAtLeast(0L) ?: 0L
            var packQty = num(8).coerceAtMost(99_999L).toInt(); var packPrice = num(9); var packCost = num(10)
            var dusQty = num(11).coerceAtMost(99_999L).toInt(); var dusPrice = num(12); var dusCost = num(13)
            // packQty = 1 adalah penanda produk grosir yang satuan dasarnya pack (lihat Product.isPackBase).
            if (!(packQty == 1 && packPrice > 0L) && (packQty < 2 || packPrice <= 0L)) { packQty = 0; packPrice = 0L; packCost = 0L }
            if (dusQty < 2 || dusPrice <= 0L) { dusQty = 0; dusPrice = 0L; dusCost = 0L }
            Product(id, name, price, parts.getOrElse(3) { "" }.trim(), cost, track, stock, expiry,
                packQty, packPrice, packCost, dusQty, dusPrice, dusCost,
                0, 0L, num(16).coerceIn(0L, 100L).toInt())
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

/** Perhitungan tanggal kedaluwarsa produk. */
object ExpiryOps {

    /** Produk dianggap segera kedaluwarsa bila sisa harinya sebesar ini atau kurang. */
    const val WARN_DAYS = 30

    private const val DAY_MS = 24L * 60 * 60 * 1000

    /** Tanggal yyyy-MM-dd menjadi awal hari (milidetik) di zona waktu HP; null bila tidak valid. */
    fun parse(text: String): Long? {
        if (!Regex("\\d{4}-\\d{2}-\\d{2}").matches(text)) return null
        return try {
            val f = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.US)
            f.isLenient = false
            f.parse(text)?.time
        } catch (e: Exception) {
            null
        }
    }

    fun format(year: Int, month: Int, day: Int): String = "%04d-%02d-%02d".format(year, month, day)

    /** yyyy-MM-dd menjadi dd/MM/yyyy untuk ditampilkan. */
    fun display(text: String): String =
        if (parse(text) == null) "" else "${text.substring(8, 10)}/${text.substring(5, 7)}/${text.substring(0, 4)}"

    /** Sisa hari sampai kedaluwarsa (negatif = sudah lewat, 0 = hari ini); null bila tanpa tanggal. */
    fun daysLeft(p: Product, now: Long = System.currentTimeMillis()): Int? {
        val expiry = parse(p.expiry) ?: return null
        val cal = java.util.Calendar.getInstance().apply {
            timeInMillis = now
            set(java.util.Calendar.HOUR_OF_DAY, 0); set(java.util.Calendar.MINUTE, 0)
            set(java.util.Calendar.SECOND, 0); set(java.util.Calendar.MILLISECOND, 0)
        }
        return Math.round((expiry - cal.timeInMillis).toDouble() / DAY_MS).toInt()
    }

    /** Produk yang stoknya sudah habis tidak perlu diperingatkan kedaluwarsanya. */
    private fun hasStockLeft(p: Product) = !p.trackStock || p.stock > 0

    fun isExpired(p: Product, now: Long = System.currentTimeMillis()): Boolean =
        hasStockLeft(p) && (daysLeft(p, now) ?: 1) < 0

    fun isNear(p: Product, now: Long = System.currentTimeMillis()): Boolean {
        val d = daysLeft(p, now) ?: return false
        return hasStockLeft(p) && d in 0..WARN_DAYS
    }

    /** Teks kedaluwarsa untuk daftar produk (kosong bila tanpa tanggal). */
    fun label(p: Product, now: Long = System.currentTimeMillis()): String {
        val d = daysLeft(p, now) ?: return ""
        val date = display(p.expiry)
        return when {
            d < 0 -> "KEDALUWARSA $date (${-d} hari lalu)"
            d == 0 -> "Kedaluwarsa HARI INI ($date)"
            d <= WARN_DAYS -> "Segera kedaluwarsa: $date ($d hari lagi)"
            else -> "Kedaluwarsa: $date"
        }
    }
}

/**
 * Satu pilihan satuan jual sebuah produk. [unitQty] = jumlah satuan di dalamnya (Satuan 1, Pack/Dus = isi),
 * dipakai untuk mengurangi stok. [price]/[cost] = harga jual / modal per satuan jual ini.
 */
data class SellUnit(val label: String, val unitQty: Int, val price: Long, val cost: Long) {

    /** Nama baris belanja: nama produk, ditambah "(Pack)" / "(Dus)" untuk jual grosir. */
    fun cartName(p: Product): String = if (unitQty <= 1) p.name else "${p.name} ($label)"

    companion object {
        const val SATUAN = "Satuan"
        const val PACK = "Pack"
        const val DUS = "Dus"
    }
}

/** Jenis toko yang sedang dipakai (diatur di Manajemen Toko). Grosir = satuan eceran disembunyikan. */
object StoreMode {
    @Volatile var grosir: Boolean = false
}
