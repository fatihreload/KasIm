package com.printerstruk.app

import android.content.Context
import com.printerstruk.app.printer.Paper
import com.printerstruk.app.store.StoreType

/** Menyimpan pengaturan agar tidak perlu diisi ulang setiap membuka aplikasi. */
class Prefs(context: Context) {

    private val sp = context.getSharedPreferences("printer_struk", Context.MODE_PRIVATE)

    var lastPrinter: String?
        get() = sp.getString("last_printer", null)
        set(value) = sp.edit().putString("last_printer", value).apply()

    var paper: Paper
        get() = if (sp.getBoolean("paper_80", false)) Paper.MM80 else Paper.MM58
        set(value) = sp.edit().putBoolean("paper_80", value == Paper.MM80).apply()

    /** Asisten suara kasir untuk pembacaan produk dan total transaksi. */
    var voiceAssistantEnabled: Boolean
        get() = sp.getBoolean("voice_assistant_enabled", true)
        set(value) = sp.edit().putBoolean("voice_assistant_enabled", value).apply()

    var themeMode: String
        get() = sp.getString("theme_mode", "system") ?: "system"
        set(value) = sp.edit().putString("theme_mode", value).apply()

    /** ID menu yang ditampilkan pada Beranda. Default mempertahankan 12 menu lama. */
    var homeMenuIds: Set<String>
        get() {
            val saved = sp.getStringSet("home_menu_ids", null)?.toSet()
            // Susunan bawaan lama (belum pernah diubah pemilik) otomatis diganti susunan bawaan baru.
            return if (saved == null || saved == OLD_DEFAULT_HOME_MENU_IDS || saved == PREVIOUS_DEFAULT_HOME_MENU_IDS) DEFAULT_HOME_MENU_IDS else saved
        }
        set(value) = sp.edit().putStringSet("home_menu_ids", value.toSet()).apply()

    /** Halaman Produk: true = daftar semua produk ditampilkan, false = disembunyikan (tampil hanya saat dicari). */
    var showProductList: Boolean
        get() = sp.getBoolean("show_product_list", false)
        set(value) = sp.edit().putBoolean("show_product_list", value).apply()

    /** Halaman Produk: true = daftar tampil ringkas, hanya nama produk dan stok. */
    var productNameStockOnly: Boolean
        get() = sp.getBoolean("product_name_stock_only", false)
        set(value) = sp.edit().putBoolean("product_name_stock_only", value).apply()

    /** Halaman Produk: false = kartu grid 2 kolom (bawaan), true = daftar 1 kolom. */
    var productListMode: Boolean
        get() = sp.getBoolean("product_list_mode", false)
        set(value) = sp.edit().putBoolean("product_list_mode", value).apply()

    /** Tawaran membuat PIN pemilik (boleh dilewati) sudah pernah ditampilkan. */
    var pinOfferShown: Boolean
        get() = sp.getBoolean("pin_offer_shown", false)
        set(value) = sp.edit().putBoolean("pin_offer_shown", value).apply()

    /** Cek stok: tampilkan rincian Dus / Pack / Pcs. Disimpan terpisah untuk toko grosir dan eceran. */
    var stockCheckBreakdown: Boolean
        get() = sp.getBoolean("stock_check_breakdown_" + StoreType.current, true)
        set(value) = sp.edit().putBoolean("stock_check_breakdown_" + StoreType.current, value).apply()

    /** Pengingat mengisi modal kas harian: dimatikan pemilik / dilewati untuk tanggal tertentu (yyyy-MM-dd). */
    var cashPromptOff: Boolean
        get() = sp.getBoolean("cash_prompt_off", false)
        set(value) = sp.edit().putBoolean("cash_prompt_off", value).apply()

    var cashPromptSkipDate: String
        get() = sp.getString("cash_prompt_skip_date", "") ?: ""
        set(value) = sp.edit().putString("cash_prompt_skip_date", value).apply()

    /** Pelanggan dianggap non aktif (jarang belanja) bila tidak belanja selama sekian hari. Default 7 hari. Terpisah per jenis toko. */
    var customerInactiveDays: Int
        get() = sp.getInt("customer_inactive_days_" + StoreType.current, 7).coerceIn(1, 3650)
        set(value) = sp.edit().putInt("customer_inactive_days_" + StoreType.current, value.coerceIn(1, 3650)).apply()

    /** Jenis toko: "eceran" atau "grosir" (default grosir). */
    var storeType: String
        get() = sp.getString("store_type", "grosir") ?: "grosir"
        set(value) = sp.edit().putString("store_type", value).apply()

    var storeName: String
        get() = sp.getString("store_name", "") ?: ""
        set(value) = sp.edit().putString("store_name", value).apply()

    var storeInfo: String
        get() = sp.getString("store_info", "") ?: ""
        set(value) = sp.edit().putString("store_info", value).apply()

    var cashier: String
        get() = sp.getString("cashier", "") ?: ""
        set(value) = sp.edit().putString("cashier", value).apply()

    var footer: String
        get() = sp.getString("footer", DEFAULT_FOOTER) ?: DEFAULT_FOOTER
        set(value) = sp.edit().putString("footer", value).apply()

    var printLogo: Boolean
        get() = sp.getBoolean("print_logo", true)
        set(value) = sp.edit().putBoolean("print_logo", value).apply()

    var printQr: Boolean
        get() = sp.getBoolean("print_qr", false)
        set(value) = sp.edit().putBoolean("print_qr", value).apply()

    var receiptQr: String
        get() = sp.getString("receipt_qr", "") ?: ""
        set(value) = sp.edit().putString("receipt_qr", value).apply()

    /** Cetak dari Chrome: buang margin putih kiri-kanan agar tulisan lebih besar. */
    var chromeAutoCrop: Boolean
        get() = sp.getBoolean("chrome_auto_crop", true)
        set(value) = sp.edit().putBoolean("chrome_auto_crop", value).apply()

    /** Cetak dari Chrome: mode foto (dithering). Matikan untuk teks yang lebih tajam. */
    var chromeDither: Boolean
        get() = sp.getBoolean("chrome_dither", false)
        set(value) = sp.edit().putBoolean("chrome_dither", value).apply()

    /** Cetak Gambar: pakai perintah ESC * (kompatibel) untuk printer yang tidak mencetak dengan perintah standar. */
    var imageCompat: Boolean
        get() = sp.getBoolean("image_compat", false)
        set(value) = sp.edit().putBoolean("image_compat", value).apply()

    /** Panduan penggunaan sudah dilihat/ditutup (tampil otomatis hanya sekali). */
    var guideSeen: Boolean
        get() = sp.getBoolean("guide_seen", true)
        set(value) = sp.edit().putBoolean("guide_seen", value).apply()

    /**
     * True hanya untuk pemasangan baru yang belum pernah melihat panduan.
     * Pengguna lama yang memperbarui aplikasi (sudah punya pengaturan tersimpan) tidak dipaksa melihatnya;
     * mereka tetap bisa membukanya di Lainnya > Panduan Penggunaan.
     */
    fun shouldShowGuide(): Boolean {
        if (!sp.contains("guide_seen")) {
            sp.edit().putBoolean("guide_seen", sp.all.isNotEmpty()).apply()
        }
        return !guideSeen
    }

    companion object {
        /** Transaksi & Produk pindah ke menu bawah, jadi Beranda memuat Kas, Jadwal Toko, Pesanan Nanti, dan Poin & Diskon. Cek Stok & Peringatan Stok kini ada di Lainnya > Manajemen Toko. */
        val DEFAULT_HOME_MENU_IDS = setOf(
            "cash", "schedule", "customers", "debts", "purchase_scan", "archive",
            "backup", "pending", "loyalty", "text", "store_type", "code"
        )
        /** Susunan bawaan sebelumnya (dengan Cek Stok & Peringatan Stok di Beranda); otomatis diganti bila belum pernah diubah. */
        val PREVIOUS_DEFAULT_HOME_MENU_IDS = setOf(
            "cash", "schedule", "customers", "debts", "purchase_scan", "archive",
            "backup", "pending", "loyalty", "text", "store_type", "code",
            "stock_check", "low_stock"
        )
        val OLD_DEFAULT_HOME_MENU_IDS = setOf(
            "receipt", "products", "customers", "debts", "purchase_scan", "archive",
            "backup", "report", "history", "text", "store_type", "code"
        )
        const val DEFAULT_FOOTER = "Terima kasih atas kunjungan Anda"
    }
}
