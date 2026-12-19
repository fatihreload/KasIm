package com.printerstruk.app

import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import androidx.activity.OnBackPressedCallback
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.graphics.ColorUtils
import com.google.android.material.button.MaterialButton
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.progressindicator.LinearProgressIndicator

/**
 * Panduan penggunaan KasIm. Tampil otomatis satu kali saat aplikasi pertama kali dibuka,
 * dan bisa dibuka lagi kapan saja dari Lainnya > Panduan Penggunaan.
 * Isi dibagi per menu agar mudah dipahami pemula.
 */
class GuideActivity : AppCompatActivity() {

    private enum class Kind { HEADING, STEP, BULLET, TIP, WARN }

    private class Block(val kind: Kind, val text: String)

    private class GuidePage(val emoji: String, val title: String, val intro: String) {
        val blocks = mutableListOf<Block>()
        fun h(text: String) { blocks += Block(Kind.HEADING, text) }
        fun step(text: String) { blocks += Block(Kind.STEP, text) }
        fun b(text: String) { blocks += Block(Kind.BULLET, text) }
        fun tip(text: String) { blocks += Block(Kind.TIP, text) }
        fun warn(text: String) { blocks += Block(Kind.WARN, text) }
    }

    private lateinit var pages: List<GuidePage>
    private var index = 0
    private var firstRun = false

    private lateinit var scroll: ScrollView
    private lateinit var content: LinearLayout
    private lateinit var progress: LinearProgressIndicator
    private lateinit var txtCounter: TextView
    private lateinit var btnPrev: MaterialButton
    private lateinit var btnNext: MaterialButton

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        firstRun = intent?.getBooleanExtra(EXTRA_FIRST_RUN, false) == true
        pages = buildPages()
        index = savedInstanceState?.getInt(STATE_INDEX, 0)?.coerceIn(0, pages.size - 1) ?: 0
        setContentView(buildLayout())
        showPage(index, animate = false)

        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                if (index > 0) showPage(index - 1) else finishGuide()
            }
        })
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putInt(STATE_INDEX, index)
    }

    private fun finishGuide() {
        Prefs(this).guideSeen = true
        finish()
    }

    // ---------- Kerangka layar ----------

    private fun dp(v: Int): Int = (v * resources.displayMetrics.density).toInt()
    private fun color(id: Int): Int = ContextCompat.getColor(this, id)

    private fun buildLayout(): View {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(color(R.color.app_bg))
        }

        // Bilah atas
        val top = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setBackgroundColor(color(R.color.brand_dark))
            setPadding(dp(16), dp(10), dp(8), dp(10))
        }
        val titleCol = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        titleCol.addView(TextView(this).apply {
            text = "Panduan KasIm"
            textSize = 19f
            setTypeface(typeface, Typeface.BOLD)
            setTextColor(0xFFFFFFFF.toInt())
        })
        titleCol.addView(TextView(this).apply {
            text = "Cara memakai setiap menu, langkah demi langkah"
            textSize = 12f
            setTextColor(0xCCFFFFFF.toInt())
        })
        top.addView(titleCol, LinearLayout.LayoutParams(0, -2, 1f))
        fun topAction(label: String, onClick: () -> Unit) = TextView(this).apply {
            text = label
            textSize = 13.5f
            setTypeface(typeface, Typeface.BOLD)
            setTextColor(0xFFFFFFFF.toInt())
            gravity = Gravity.CENTER
            setPadding(dp(12), dp(8), dp(12), dp(8))
            background = GradientDrawable().apply {
                setColor(0x33FFFFFF)
                cornerRadius = dp(18).toFloat()
            }
            isClickable = true
            isFocusable = true
            setOnClickListener { onClick() }
        }
        top.addView(topAction("Daftar isi") { showTableOfContents() },
            LinearLayout.LayoutParams(-2, -2).apply { marginEnd = dp(6) })
        top.addView(topAction(if (firstRun) "Lewati" else "Tutup") { finishGuide() },
            LinearLayout.LayoutParams(-2, -2).apply { marginEnd = dp(4) })
        root.addView(top, LinearLayout.LayoutParams(-1, -2))

        progress = LinearProgressIndicator(this).apply {
            max = pages.size
            trackThickness = dp(4)
        }
        root.addView(progress, LinearLayout.LayoutParams(-1, -2))

        // Isi halaman
        content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(16), dp(16), dp(16), dp(24))
        }
        scroll = ScrollView(this).apply {
            isFillViewport = false
            addView(content, LinearLayout.LayoutParams(-1, -2))
        }
        root.addView(scroll, LinearLayout.LayoutParams(-1, 0, 1f))

        // Bilah bawah
        val bottom = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setBackgroundColor(color(R.color.card))
            setPadding(dp(12), dp(10), dp(12), dp(10))
        }
        btnPrev = MaterialButton(this, null, com.google.android.material.R.attr.materialButtonOutlinedStyle).apply {
            text = "‹ Kembali"
            isAllCaps = false
            setOnClickListener { if (index > 0) showPage(index - 1) }
        }
        txtCounter = TextView(this).apply {
            textSize = 13f
            gravity = Gravity.CENTER
            setTextColor(color(R.color.text_secondary))
        }
        btnNext = MaterialButton(this).apply {
            isAllCaps = false
            setOnClickListener {
                if (index < pages.size - 1) showPage(index + 1) else finishGuide()
            }
        }
        bottom.addView(btnPrev, LinearLayout.LayoutParams(0, -2, 1f))
        bottom.addView(txtCounter, LinearLayout.LayoutParams(0, -2, 0.8f))
        bottom.addView(btnNext, LinearLayout.LayoutParams(0, -2, 1f))
        root.addView(bottom, LinearLayout.LayoutParams(-1, -2))
        return root
    }

    private fun showTableOfContents() {
        val titles = pages.mapIndexed { i, p -> "${i + 1}. ${p.emoji}  ${p.title}" }.toTypedArray()
        MaterialAlertDialogBuilder(this)
            .setTitle("Daftar isi panduan")
            .setItems(titles) { _, which -> showPage(which) }
            .setNegativeButton("Tutup", null)
            .show()
    }

    // ---------- Menampilkan satu halaman ----------

    private fun showPage(i: Int, animate: Boolean = true) {
        index = i.coerceIn(0, pages.size - 1)
        val page = pages[index]
        content.removeAllViews()

        // Kepala halaman
        val head = card(color(R.color.brand_container))
        head.addView(TextView(this).apply {
            text = page.emoji
            textSize = 38f
        })
        head.addView(TextView(this).apply {
            text = page.title
            textSize = 21f
            setTypeface(typeface, Typeface.BOLD)
            setTextColor(color(R.color.on_brand_container))
            setPadding(0, dp(4), 0, dp(6))
        })
        head.addView(TextView(this).apply {
            text = page.intro
            textSize = 14.5f
            setLineSpacing(0f, 1.15f)
            setTextColor(color(R.color.on_brand_container))
        })
        content.addView(head, LinearLayout.LayoutParams(-1, -2))

        // Isi
        var body: LinearLayout? = null
        var stepNo = 0
        fun newBody(): LinearLayout {
            val c = card(color(R.color.card))
            content.addView(c, LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(12) })
            return c
        }
        page.blocks.forEach { block ->
            when (block.kind) {
                Kind.HEADING -> {
                    body = newBody()
                    stepNo = 0
                    body!!.addView(TextView(this).apply {
                        text = block.text
                        textSize = 16f
                        setTypeface(typeface, Typeface.BOLD)
                        setTextColor(color(R.color.brand))
                        setPadding(0, 0, 0, dp(6))
                    })
                }
                Kind.STEP -> {
                    if (body == null) body = newBody()
                    stepNo++
                    body!!.addView(row(stepNo.toString(), block.text, numbered = true))
                }
                Kind.BULLET -> {
                    if (body == null) body = newBody()
                    body!!.addView(row("•", block.text, numbered = false))
                }
                Kind.TIP -> {
                    if (body == null) body = newBody()
                    body!!.addView(note("💡  ", block.text, color(R.color.brand), color(R.color.text_primary)))
                }
                Kind.WARN -> {
                    if (body == null) body = newBody()
                    body!!.addView(note("⚠️  ", block.text, color(R.color.status_error), color(R.color.text_primary)))
                }
            }
        }

        progress.setProgressCompat(index + 1, animate)
        txtCounter.text = "${index + 1} / ${pages.size}"
        btnPrev.isEnabled = index > 0
        btnPrev.alpha = if (index > 0) 1f else 0.4f
        btnNext.text = if (index == pages.size - 1) "Mulai pakai ✓" else "Lanjut ›"

        scroll.scrollTo(0, 0)
        if (animate) {
            content.alpha = 0f
            content.animate().alpha(1f).setDuration(180L).start()
        } else {
            content.alpha = 1f
        }
    }

    private fun card(bg: Int): LinearLayout = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        setPadding(dp(16), dp(14), dp(16), dp(14))
        background = GradientDrawable().apply {
            setColor(bg)
            cornerRadius = dp(18).toFloat()
        }
    }

    private fun row(marker: String, text: String, numbered: Boolean): View {
        val r = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setPadding(0, dp(5), 0, dp(5))
        }
        val m = TextView(this).apply {
            this.text = marker
            gravity = Gravity.CENTER
            textSize = if (numbered) 13f else 16f
            setTypeface(typeface, Typeface.BOLD)
            if (numbered) {
                setTextColor(0xFFFFFFFF.toInt())
                background = GradientDrawable().apply {
                    shape = GradientDrawable.OVAL
                    setColor(color(R.color.brand))
                }
            } else {
                setTextColor(color(R.color.brand))
            }
        }
        r.addView(m, LinearLayout.LayoutParams(dp(24), dp(24)).apply { topMargin = dp(1) })
        r.addView(TextView(this).apply {
            this.text = text
            textSize = 14.5f
            setLineSpacing(0f, 1.15f)
            setTextColor(color(R.color.text_primary))
        }, LinearLayout.LayoutParams(0, -2, 1f).apply { marginStart = dp(10) })
        return r
    }

    private fun note(prefix: String, text: String, accent: Int, textColor: Int): View =
        TextView(this).apply {
            this.text = prefix + text
            textSize = 13.5f
            setLineSpacing(0f, 1.15f)
            setTextColor(textColor)
            setPadding(dp(12), dp(10), dp(12), dp(10))
            background = GradientDrawable().apply {
                setColor(ColorUtils.setAlphaComponent(accent, 36))
                setStroke(dp(1), ColorUtils.setAlphaComponent(accent, 110))
                cornerRadius = dp(12).toFloat()
            }
            layoutParams = LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(8); bottomMargin = dp(2) }
        }

    // ---------- Isi panduan ----------

    private fun buildPages(): List<GuidePage> {
        val list = mutableListOf<GuidePage>()
        fun page(emoji: String, title: String, intro: String, build: GuidePage.() -> Unit) {
            list += GuidePage(emoji, title, intro).apply(build)
        }

        page("👋", "Selamat datang di KasIm",
            "KasIm (Kasir Impian) adalah aplikasi kasir lengkap: mencatat penjualan, mencetak struk ke printer thermal Bluetooth, memantau stok, mencatat hutang pelanggan, dan menghitung keuntungan toko Anda. Panduan ini menjelaskan setiap menu dengan bahasa sederhana. Anda bisa membukanya lagi kapan saja lewat Lainnya › Panduan Penggunaan.") {
            h("Cara memakai panduan ini")
            b("Tekan Lanjut untuk halaman berikutnya dan Kembali untuk mundur.")
            b("Tekan Daftar isi (kanan atas) untuk loncat langsung ke menu yang ingin dipelajari.")
            b("Tekan Lewati jika ingin langsung mulai memakai aplikasi.")
            h("Urutan yang disarankan untuk toko baru")
            step("Hubungkan printer Bluetooth (Beranda › kartu Printer Bluetooth).")
            step("Pilih jenis toko (Eceran atau Grosir) dan isi nama toko.")
            step("Buat PIN pemilik bila perlu (boleh dilewati), lalu tulis kode pemulihannya di kertas.")
            step("Isi daftar produk: nama, modal, harga jual, dan stok.")
            step("Isi modal kas harian jika aplikasi memintanya.")
            step("Buka Transaksi dan mulai melayani pembeli.")
            step("Setiap hari tutup toko, cek Laporan & Rekap dan hitung uang di laci.")
            step("Buat Backup secara berkala dan simpan di luar HP.")
            tip("Semua data (produk, pelanggan, riwayat) disimpan di HP ini. Jika aplikasi dihapus atau HP hilang, data ikut hilang. Karena itu Backup sangat penting, lihat halaman 'Arsip, Backup & Restore'.")
            h("Masa uji coba dan aktivasi")
            b("Tombol COBA GRATIS 3 HARI di layar awal memberi akses semua fitur selama 3 hari, hanya satu kali per HP. Perlu internet saat menekan tombol itu.")
            b("Untuk memakai selamanya, tekan BELI AKTIVASI APLIKASI (membuka WhatsApp penjual), kirim ID Perangkat Anda, lalu tempel kode aktivasi yang diberikan.")
            b("Kode aktivasi hanya berlaku untuk satu HP. Status aktivasi bisa dilihat di Lainnya › Kode Aktivasi.")
        }

        page("🧭", "Mengenal tampilan aplikasi",
            "Supaya tidak bingung, kenali dulu bagian-bagian layar utama KasIm.") {
            h("Beranda (halaman utama)")
            b("Bagian atas: salam, nama toko, dan logo toko. Ketuk logo untuk mengganti.")
            b("Kartu Printer Bluetooth: menunjukkan printer tersambung atau belum. Ketuk untuk mengatur printer.")
            b("Tombol Mode Siang / Malam / Kaca di kanan atas mengganti warna tampilan. Ketuk berulang untuk berpindah: Siang › Malam › Kaca.")
            b("Kartu biru Penjualan Hari Ini: total uang masuk hari ini dan jumlah transaksi. Ketuk untuk melihat grafik jam paling ramai (trafik toko) dan perbandingan dengan kemarin.")
            b("Ubin menu: Transaksi, Produk, Pelanggan, Hutang, Scan Struk Pembelian, Arsip, Backup & Restore, Laporan, Riwayat, Cetak Teks, jenis toko (Eceran/Grosir), dan QR / Barcode.")
            b("Transaksi Terakhir: 3 penjualan terbaru. Ketuk Lihat Semua untuk membuka Riwayat.")
            h("Menu bawah (selalu ada)")
            b("Beranda: kembali ke halaman utama.")
            b("Cek stok: mencocokkan stok aplikasi dengan stok asli di toko (dilindungi PIN pemilik).")
            b("Stok menipis: daftar barang yang hampir habis, sudah habis, atau segera kedaluwarsa.")
            b("Telegram: laporan transaksi otomatis ke Telegram pemilik.")
            b("Lainnya: semua menu tambahan dan pengaturan.")
            h("Berpindah halaman")
            b("Tombol ‹ di kiri atas (atau tombol kembali HP) membawa Anda ke halaman sebelumnya.")
            b("Label Printer di kanan atas halaman menunjukkan status printer dan bisa diketuk.")
            tip("Jika sebuah menu meminta PIN, berarti pemilik toko mengunci menu itu. Kasir biasa tidak perlu membukanya.")
        }

        page("🖨️", "Menyambungkan printer Bluetooth",
            "Struk dicetak lewat printer thermal Bluetooth ukuran 58 mm (atau 80 mm). Lakukan langkah ini satu kali saja, setelah itu aplikasi mengingat printer terakhir.") {
            h("Langkah pertama kali")
            step("Nyalakan printer thermal Anda dan pastikan kertasnya terpasang.")
            step("Di HP buka Pengaturan › Bluetooth, cari nama printer, lalu pasangkan (pair). PIN biasanya 0000 atau 1234.")
            step("Buka KasIm. Jika muncul permintaan izin Bluetooth, pilih Izinkan.")
            step("Di Beranda ketuk kartu Printer Bluetooth, pilih nama printer Anda di daftar.")
            step("Tekan Hubungkan. Jika berhasil, status berubah menjadi tersambung.")
            step("Tekan Tes Cetak. Struk percobaan harus keluar dari printer.")
            step("Pilih Ukuran kertas yang sesuai: 58 mm atau 80 mm.")
            h("Kalau printer tidak muncul / gagal tersambung")
            b("Pastikan printer sudah dipasangkan di pengaturan Bluetooth HP, lalu kembali ke KasIm dan tekan tombol muat ulang (↻).")
            b("Matikan lalu nyalakan printer. Pastikan printer tidak sedang tersambung ke HP atau aplikasi lain.")
            b("Tombol Pasangkan printer di halaman ini membuka pengaturan Bluetooth HP.")
            tip("Saat Anda menekan tombol cetak, aplikasi otomatis mencoba menyambung ke printer terakhir, jadi biasanya Anda tidak perlu menekan Hubungkan lagi.")
        }

        page("🏪", "Nama toko, logo & jenis toko",
            "Atur identitas toko supaya tampil rapi di Beranda dan di struk. Mengubah pengaturan ini meminta PIN pemilik.") {
            h("Nama toko")
            step("Buka Lainnya › Pengaturan › Nama Toko.")
            step("Ketik nama toko, lalu simpan. Nama ini tampil di Beranda dan tercetak di atas struk.")
            h("Logo toko")
            step("Buka Lainnya › Pengaturan › Logo Toko (atau ketuk kotak 'Tambah logo' di Beranda).")
            step("Pilih gambar dari galeri. Logo akan tampil di Beranda.")
            b("Untuk logo yang ikut tercetak di struk, siapkan juga lewat Cetak Gambar, lalu centang 'Cetak logo di atas struk' di halaman Transaksi.")
            h("Jenis toko: Eceran atau Grosir")
            b("Eceran: produk dijual per satuan saja.")
            b("Grosir: produk dijual per pcs, pack, dan dus, dengan harga masing-masing.")
            step("Di Beranda ketuk ubin jenis toko (tertulis Toko Grosir / Toko Eceran).")
            step("Pilih jenis yang sesuai lalu Simpan.")
            warn("Daftar produk Eceran dan Grosir dipisah. Memilih jenis toko di awal sangat dianjurkan. Jika keranjang transaksi masih berisi barang, jenis toko belum bisa diganti.")
            h("Info di struk")
            b("Di halaman Transaksi (langkah pembayaran) ada bagian Info toko di struk: nama toko, alamat/No. HP, dan nama kasir.")
            b("Ada juga Penutup & tambahan: pesan di bawah struk, cetak logo, dan cetak QR code (misalnya link Instagram atau WhatsApp toko).")
        }

        page("🔐", "PIN pemilik & keamanan",
            "PIN pemilik adalah kunci agar karyawan tidak bisa menghapus riwayat, mengubah transaksi, atau membuka menu penting. Buatlah sendiri sebelum HP dipakai karyawan. Secara bawaan tidak ada menu yang meminta PIN; Anda sendiri yang memilih menu yang dikunci.") {
            h("Membuat PIN")
            step("Buka Lainnya › Pengaturan › PIN Pemilik.")
            step("Ketik PIN 4 sampai 6 angka, lalu ketik ulang. PIN yang terlalu mudah (misalnya 1234 atau 1111) ditolak.")
            step("Muncul KODE PEMULIHAN (contoh K7QM-3XTP). Tulis di kertas dan simpan di tempat aman. Kode ini hanya tampil satu kali.")
            warn("Tanpa kode pemulihan, PIN yang lupa tidak bisa dibuka. Satu-satunya jalan adalah menghapus data aplikasi, dan semua produk serta riwayat ikut hilang.")
            h("Yang bisa dikunci dengan PIN (pilih sendiri)")
            b("Menghapus transaksi atau riwayat, dan mengubah transaksi yang sudah tersimpan.")
            b("Mengubah nama toko, jenis toko, dan pengaturan Telegram.")
            b("Cek stok, Arsip, Backup & Restore, Poin & diskon, dan Catatan aktivitas.")
            h("Lupa atau ingin ganti PIN")
            b("Lupa PIN: di kotak PIN tekan Lupa PIN?, masukkan kode pemulihan, lalu buat PIN baru.")
            b("Ganti PIN: Lainnya › PIN Pemilik, masukkan PIN lama lalu PIN baru.")
            b("Setelah 5 kali salah, PIN terkunci 5 menit. Salah lagi, waktu tunggu makin lama.")
            h("Fingerprint & kunci menu")
            step("Buka Lainnya › Pengaturan › Keamanan & Kunci Menu.")
            step("Nyalakan Gunakan fingerprint (sidik jari harus sudah terdaftar di pengaturan HP).")
            step("Nyalakan Kunci aplikasi saat dibuka kembali bila ingin aplikasi minta sidik jari setiap dibuka.")
            step("Tekan Pilih menu yang dikunci untuk menentukan menu mana yang butuh sidik jari atau PIN.")
            tip("PIN tetap menjadi cadangan jika sidik jari gagal terbaca.")
        }

        page("📦", "Produk: mengisi daftar barang",
            "Daftar produk adalah dasar semua fitur: harga otomatis, stok otomatis, dan keuntungan otomatis. Isi sekali saja, lalu tinggal dipakai. Buka lewat ubin Produk di Beranda.") {
            h("Menambah produk")
            step("Tekan Tambah produk.")
            step("Isi Nama produk.")
            step("Isi Modal (harga beli) dan Harga jual. Untung per barang langsung terlihat. Modal boleh dikosongkan, tetapi keuntungan barang itu tidak bisa dihitung.")
            step("Barcode tidak wajib. Ketuk ikon barcode di kolom Barcode untuk memindai kode di kemasan dengan kamera.")
            step("Tekan Simpan.")
            b("Cara cepat untuk barang berbarcode: tekan Scan barcode, arahkan kamera ke barcode, lalu isi nama, modal, dan harga jual.")
            h("Stok produk")
            step("Di form produk centang Hitung stok produk ini.")
            step("Isi stok saat ini sesuai hitungan di rak.")
            b("Setiap penjualan yang tersimpan mengurangi stok otomatis. Stok 5 atau kurang ditandai menipis, 0 ditandai HABIS.")
            b("Stok masuk: tekan lama sebuah produk di daftar, lalu ketik jumlah barang yang baru datang.")
            b("Salah hitung? Ketuk produk, ubah angka stok, lalu Simpan.")
            h("Fitur tambahan di form produk")
            b("Jual per Pack dan Jual per Dus (untuk toko Grosir): isi 1 pack/dus berisi berapa satuan, modal, dan harga jualnya. Stok tetap dihitung dalam satuan terkecil.")
            b("Harga grosir bertingkat: isi minimal jumlah dan harga grosir. Jika jumlah di keranjang mencapai batas itu, harga grosir dipakai otomatis.")
            b("Tanggal kedaluwarsa (opsional): produk yang kedaluwarsa tampil merah dan muncul di Peringatan Stok.")
            b("Foto produk (opsional): ambil dari kamera atau galeri supaya produk mudah dikenali saat transaksi.")
            h("Tombol lain di halaman Produk")
            b("Buat barcode: membuat barcode (EAN-13 kode internal toko) atau QR code untuk banyak produk sekaligus, lalu dicetak sebagai label. Berguna untuk barang tanpa barcode.")
            b("Duplikat: memeriksa produk dengan nama atau barcode yang sama.")
            b("Tampilkan semua produk: secara bawaan daftar disembunyikan dan baru tampil saat Anda mencari. Nyalakan untuk melihat semuanya.")
            h("Kategori produk")
            b("Di form produk, isi Kategori (opsional) dengan mengetuk kolomnya: pilih kategori yang ada atau tekan Tambah kategori, mis. Minuman, Sembako, Snack.")
            b("Di halaman Produk, tekan tombol Kategori (ikon 4 kotak warna-warni) atau ketuk salah satu chip kategori: semua produk di kategori itu langsung tampil, walau daftar produk sedang disembunyikan. Ketuk chip yang sama lagi, atau chip Semua, untuk kembali ke seluruh produk.")
            b("Banyak kategori? Ketik di kolom Cari kategori pada daftar kategori untuk menemukannya cepat.")
            b("Ikon pensil mengubah nama kategori (semua produknya ikut berubah). Ikon tempat sampah menghapus kategori: produknya TIDAK terhapus, hanya menjadi Tanpa kategori.")
            b("Kolom cari: ketik nama atau barcode.")
            b("Ketuk sebuah produk untuk mengubah harga atau menghapusnya. Mengubah harga tidak mengubah riwayat penjualan lama.")
            tip("Isi modal dengan benar. Keuntungan di Laporan dihitung dari harga jual dikurangi modal.")
        }

        page("🧾", "Transaksi: melayani pembeli",
            "Inilah menu yang paling sering dipakai. Prosesnya dua langkah: pilih barang, lalu bayar. Buka lewat ubin Transaksi di Beranda.") {
            h("Langkah 1: memilih barang")
            step("Cari dan ketuk produk untuk menambah 1. Ketuk lagi untuk menambah jumlah. Tekan lama untuk mengetik jumlah langsung.")
            step("Atau scan barcode barang dengan kamera. Barang langsung masuk keranjang. Jika barcode belum terdaftar, aplikasi menawarkan untuk mendaftarkannya.")
            step("Ubah jumlah dengan tombol − dan +, atau ketuk angkanya untuk mengetik.")
            step("Barang yang tidak ada di daftar produk bisa dimasukkan lewat Tambah manual (nama, jumlah, harga).")
            step("Bar biru di bawah menampilkan jumlah barang dan total. Tekan Lanjut Bayar ›.")
            b("Saat scan, tombol volume atas menyalakan senter dan volume bawah mematikannya.")
            b("Produk bersatuan Pack/Dus akan menanyakan satuan yang dipilih (Satuan, Pack, atau Dus) beserta harganya.")
            b("Jika jumlah melebihi stok, aplikasi bertanya Tetap tambahkan atau Batal. Penjualan tetap boleh dilanjutkan.")
            b("Jika menambahkan barang kedaluwarsa, muncul peringatan Tetap jual atau Batal.")
            b("Asisten suara kasir bisa membacakan nama produk, harga, dan total setiap barang masuk (diatur di Lainnya › Manajemen Toko).")
            h("Langkah 2: pembayaran")
            step("Periksa Total belanja. Jika fitur aktif, tombol Diskon dan Pakai poin muncul di atas total.")
            step("Pilih Metode bayar: Tunai, Transfer, atau QRIS.")
            step("Isi Uang bayar (opsional). Kembalian dihitung otomatis. Tersedia tombol uang pas / pecahan cepat.")
            step("Jika pembeli adalah pelanggan, tekan Pilih di kartu Pelanggan. Tanpa dipilih berarti Pelanggan umum.")
            step("Tekan Simpan & Cetak Struk. Pratinjau struk muncul lebih dulu. Jika sudah benar tekan Cetak struk, jika belum tekan Kembali.")
            b("Pembeli tidak minta struk? Pilih Simpan PDF atau simpan tanpa cetak agar penjualan tetap tercatat dan stok tetap berkurang.")
            b("Pembeli belum membayar penuh? Tekan Cicilan untuk mencatat bayar sebagian atau hutang penuh (lihat halaman Hutang).")
            b("Salah barang? Tekan ‹ Ubah barang belanja untuk kembali ke langkah 1.")
            step("Setelah selesai tekan Transaksi baru untuk mengosongkan keranjang dan melayani pembeli berikutnya.")
            tip("Mencetak ulang struk yang sama tidak tercatat dua kali di Riwayat. Transaksi baru dicatat setelah struk benar-benar dicetak atau disimpan.")
            warn("Jika pembeli menambah barang setelah struk dicetak, jangan ubah transaksi lama. Tekan Transaksi baru lalu masukkan barang tambahannya saja. Mengubah transaksi tersimpan butuh PIN pemilik.")
        }

        page("🎁", "Diskon & poin pelanggan",
            "Beri potongan harga atau hadiah poin kepada pelanggan setia. Aturannya hanya bisa dibuat pemilik toko dengan PIN.") {
            h("Pemilik: mengatur aturan")
            step("Buka menu Poin & Diskon di Beranda, lalu masukkan PIN pemilik.")
            step("Poin: aktifkan, lalu atur belanja berapa rupiah menjadi 1 poin, nilai 1 poin dalam rupiah, poin minimal yang boleh dipakai, dan batas maksimal poin untuk membayar.")
            step("Diskon: buat pilihan diskon berupa persen atau rupiah, misalnya 'Member 5%' atau 'Promo Rp 2.000'.")
            b("Pemilik juga bisa menambah atau mengurangi poin pelanggan secara manual di halaman yang sama.")
            h("Kasir: memakai diskon dan poin di Transaksi")
            step("Di langkah pembayaran tekan Diskon, lalu pilih salah satu pilihan diskon.")
            step("Pilih pelanggan terlebih dahulu, lalu tekan Pakai poin untuk menukar poin sebagai potongan.")
            b("Poin hanya berlaku untuk pelanggan yang dipilih di Transaksi.")
            b("Diskon yang diketik sendiri (manual) butuh PIN pemilik dan bisa dimatikan pemilik.")
            b("Struk mencetak subtotal, diskon, poin dipakai, poin didapat, dan saldo poin.")
            tip("Keuntungan di laporan sudah dikurangi diskon dan poin yang ditukar, jadi angkanya jujur.")
        }

        page("👥", "Pelanggan",
            "Simpan data pelanggan tetap agar belanja, poin, dan hutangnya tercatat atas nama mereka. Buka lewat ubin Pelanggan di Beranda.") {
            h("Menambah pelanggan")
            step("Tekan Tambah pelanggan.")
            step("Isi nama (wajib). Nomor HP, alamat, dan catatan boleh dikosongkan. Isi nomor HP bila ingin mengirim pengingat hutang lewat WhatsApp.")
            step("Tekan Simpan.")
            h("Saat pelanggan berbelanja")
            step("Ketuk nama pelanggan di daftar.")
            step("Menu Transaksi langsung terbuka dengan nama pelanggan sudah terisi. Tinggal pilih barang.")
            step("Cetak atau simpan seperti biasa. Nama pelanggan tercetak di struk, tersimpan di Riwayat, dan ikut ke laporan Telegram.")
            h("Hal lain yang perlu diketahui")
            b("Di daftar terlihat nomor HP, jumlah belanja, dan total belanja tiap pelanggan.")
            h("Pelanggan aktif & non aktif (jarang belanja)")
            b("Setiap pelanggan diberi tanda Aktif (hijau) atau Non aktif (merah). Pelanggan yang belum pernah belanja bertanda Baru.")
            b("Pelanggan menjadi Non aktif bila tidak belanja selama batas yang Anda tentukan, misalnya 1 minggu. Atur lewat tombol Atur batas (butuh PIN pemilik): isi angkanya, pilih Hari, Minggu, atau Bulan, lalu Simpan.")
            b("Begitu pelanggan Non aktif belanja lagi atas namanya, statusnya otomatis kembali Aktif. Tidak perlu diubah manual.")
            b("Gunakan tombol Semua, Aktif, dan Non aktif di atas daftar untuk menyaring. Daftar Non aktif diurutkan dari yang paling lama tidak belanja, cocok untuk dihubungi kembali. Angka di tombol menunjukkan jumlah pelanggannya.")
            b("Ketuk ikon struk untuk membuka Detail pelanggan: data diri, ringkasan (jumlah belanja, total, belanja terakhir, sisa hutang), produk apa saja yang pernah dibeli, dan riwayat semua transaksi lengkap dengan isi belanjanya.")
            b("Di Detail pelanggan, tekan Cetak struk pada transaksi mana pun untuk mencetak ulang struknya, atau ketuk transaksinya untuk melihat pratinjau struk. Tekan Tampilkan lebih banyak untuk transaksi yang lebih lama. Untuk mencari belanja pada hari tertentu, tekan Pilih tanggal lalu pilih tanggalnya: riwayat langsung menampilkan belanja di tanggal itu beserta total hari itu. Tekan Semua tanggal untuk kembali.")
            b("Produk yang dibeli tercatat otomatis selama nama pelanggan dipilih saat transaksi. Transaksi atas Pelanggan umum tidak masuk ke data pelanggan.")
            b("Ketuk ikon pensil untuk mengubah atau menghapus pelanggan. Menghapus pelanggan tidak menghapus riwayat belanjanya.")
            b("Tombol Transaksi baru mengosongkan pelanggan, supaya pembeli berikutnya tidak tercatat atas nama orang sebelumnya.")
        }

        page("📒", "Hutang & piutang pelanggan",
            "Catat pelanggan yang berhutang atau mencicil, kapan jatuh tempo, dan berapa sisa tagihannya. Buka lewat ubin Hutang di Beranda.") {
            h("Mencatat hutang")
            step("Cara 1: di halaman Hutang tekan Catat hutang baru, lalu isi pelanggan, nominal, jatuh tempo, dan keterangan.")
            step("Cara 2: saat Transaksi, tekan Cicilan untuk mencatat pembelian yang dibayar sebagian (ada uang muka) atau dihutang penuh.")
            b("Anda juga bisa melampirkan foto bukti dan foto wajah pelanggan sebagai catatan.")
            h("Menerima pembayaran")
            step("Ketuk catatan hutang untuk membuka detail: total awal, pembayaran satu per satu, sisa tagihan, dan tanggal jatuh tempo.")
            step("Pilih bayar sebagian (angsuran) atau langsung lunas, lalu isi nominalnya.")
            b("Anda bisa mencetak bukti hutang atau bukti pembayaran ke printer.")
            h("Pengingat")
            b("Pengingat jatuh tempo (H-1 dan hari H) muncul sebagai notifikasi di HP. Izinkan notifikasi saat diminta.")
            b("Jika Telegram aktif, pengingat juga dikirim ke Telegram pemilik.")
            b("Di detail hutang ada tombol WhatsApp untuk membuka draf pesan penagihan. Anda tinggal menekan Kirim.")
            b("Gunakan filter 'Tampilkan' dan kolom cari untuk melihat hanya yang belum lunas atau mencari nama pelanggan.")
            tip("Ringkasan Piutang di bagian atas menunjukkan total uang toko yang masih ada di pelanggan.")
        }

        page("🕘", "Riwayat penjualan",
            "Semua transaksi yang tersimpan bisa dilihat, dicetak ulang, atau (oleh pemilik) dihapus. Buka lewat ubin Riwayat di Beranda atau Lihat Semua.") {
            h("Melihat riwayat")
            step("Pilih periode: Hari ini, Kemarin, 7 hari, Bulan ini, Bulan lalu, Semua, atau Pilih tanggal.")
            step("Lihat kotak ringkasan: keuntungan, penjualan (omzet), modal, jumlah transaksi, dan barang terjual. Geser kotak ke samping untuk ringkasan per metode bayar.")
            step("Ketuk salah satu transaksi untuk melihat detail struknya.")
            h("Yang bisa dilakukan di detail transaksi")
            b("Cetak ulang struk: struk dicetak lagi tanpa mencatat penjualan dua kali.")
            b("Ubah modal: muncul jika ada barang yang diketik manual. Isi modal supaya keuntungannya terhitung. Butuh PIN pemilik.")
            b("Hapus transaksi: butuh PIN pemilik. Ada pilihan 'Kembalikan stok barang ke produk' yang otomatis tercentang saat hanya satu transaksi dihapus.")
            b("Cetak rekap: mencetak ringkasan periode terpilih ke printer.")
            b("Hapus riwayat periode ini: menghapus semua transaksi periode itu (konfirmasi dan PIN pemilik).")
            tip("Barang tanpa modal tidak ikut dihitung dalam keuntungan. Jumlahnya diberi catatan di rekap. Lengkapi modal di menu Produk bila keuntungan terlihat terlalu kecil.")
        }

        page("📊", "Laporan & rekap",
            "Lihat kondisi usaha Anda dalam satu layar. Buka lewat ubin Laporan di Beranda.") {
            h("Isi laporan")
            b("Omzet (total penjualan), modal, keuntungan, jumlah transaksi, dan barang terjual per periode.")
            b("Produk terlaris: barang yang paling banyak laku.")
            b("Pilih periode yang sama seperti di Riwayat: hari ini sampai pilihan tanggal sendiri.")
            h("Cara menghitung keuntungan")
            b("Keuntungan = (harga jual − modal) × jumlah, lalu dikurangi diskon dan poin yang ditukar.")
            h("Mengirim dan mencetak")
            step("Tekan Cetak rekap untuk mencetak ringkasan ke printer.")
            step("Tekan Kirim rekap (di menu Telegram) untuk mengirim rekap periode terpilih ke Telegram pemilik.")
            h("Trafik toko di Beranda")
            b("Ketuk kartu biru Penjualan Hari Ini untuk melihat grafik jumlah transaksi tiap jam, jam paling ramai, rata-rata transaksi per jam, dan perbandingan dengan kemarin pada jam yang sama.")
            b("Trafik dihitung dari jumlah transaksi yang membayar, bukan dari orang yang lewat.")
        }

        page("✅", "Cek stok & barang hilang",
            "Cocokkan stok di aplikasi dengan barang asli di rak. Selisihnya menunjukkan barang hilang atau salah catat. Buka lewat Lainnya › Manajemen Toko › Cek stok (butuh PIN pemilik).") {
            h("Cara mengecek stok")
            step("Buka Lainnya › Manajemen Toko › Cek stok, masukkan PIN pemilik bila diminta.")
            step("Di kolom 'Di toko', isi jumlah barang yang benar-benar ada untuk tiap produk.")
            step("Tanda centang hijau ✓ berarti sama dengan stok aplikasi. Tanda silang merah ✗ berarti berbeda, lengkap dengan selisihnya.")
            step("Gunakan kolom cari bila produknya banyak. Ringkasan di atas menghitung yang cocok, beda, dan belum dicek.")
            b("Isian cek stok hari ini tersimpan sementara, jadi aman jika Anda keluar dulu. Isian dihapus setelah disimpan atau berganti hari.")
            h("Jika stok toko lebih sedikit (barang hilang)")
            step("Produk ditandai HILANG berikut nilai rupiahnya (jumlah hilang × harga jual).")
            step("Tekan Simpan hilang. Stok aplikasi dikurangi dan tercatat di Riwayat stok.")
            b("Halaman Barang Hilang menampilkan kartu merah (masih hilang) dan hijau (sudah ketemu).")
            b("Barang ketemu? Tekan Barang ketemu agar stok bertambah lagi.")
            h("Jika stok toko lebih banyak")
            b("Tekan Samakan stok agar stok aplikasi mengikuti jumlah di toko. Tercatat sebagai Koreksi stok.")
            h("Menyimpan hasil cek stok (riwayat)")
            step("Setelah selesai menghitung, tekan Simpan hasil cek stok. Semua produk yang sudah diisi tersimpan lengkap dengan tanggal dan jamnya.")
            step("Tombol ini hanya menyimpan catatan. Stok aplikasi tidak berubah, jadi aman dipakai walau semua barang sudah ✓ sesuai. Setelah tersimpan, semua isian otomatis dikosongkan untuk cek berikutnya.")
            step("Untuk melihat lagi, tekan Riwayat cek stok lalu ketuk satu catatan. Produk yang berbeda ditampilkan paling atas.")
            step("Untuk menghapus, buka catatannya lalu tekan Hapus, atau tekan Hapus semua di daftar riwayat. Butuh PIN pemilik.")
            tip("Cek stok secara rutin, misalnya seminggu sekali, supaya kebocoran barang cepat ketahuan.")
        }

        page("⚠️", "Peringatan stok menipis & kedaluwarsa",
            "Jangan sampai kehabisan barang laris atau menjual barang kedaluwarsa. Buka lewat Lainnya › Manajemen Toko › Peringatan stok.") {
            h("Yang ditampilkan")
            b("Merah: stok sudah HABIS atau produk SUDAH KEDALUWARSA.")
            b("Kuning: stok menipis (5 atau kurang) atau SEGERA KEDALUWARSA (dalam 30 hari ke depan).")
            h("Tombol di halaman ini")
            b("Scan stok masuk: pindai barcode barang yang baru datang lalu isi jumlahnya agar stok bertambah.")
            b("Buka daftar produk: langsung ke halaman Produk.")
            b("Jumlah produk menipis juga ditampilkan di atas daftar Produk.")
            tip("Tanggal kedaluwarsa diisi di form Produk. Produk yang stoknya sudah habis tidak diperingatkan kedaluwarsanya.")
        }

        page("📲", "Laporan Telegram",
            "Pemilik toko bisa menerima laporan setiap transaksi di Telegram, walaupun sedang tidak di toko. Buka lewat menu bawah Telegram.") {
            h("Menghubungkan (sekali saja)")
            step("Buat PIN pemilik terlebih dahulu.")
            step("Di Telegram buka @BotFather, kirim /newbot, lalu ikuti petunjuknya (isi nama bot dan username yang berakhiran 'bot').")
            step("Salin token yang diberikan BotFather.")
            step("Buka bot Anda di Telegram lalu tekan Start. Untuk laporan ke grup, masukkan bot ke grup lalu kirim /start di grup.")
            step("Di KasIm: menu Telegram › Pengaturan, masukkan PIN pemilik.")
            step("Tempel token, tekan Hubungkan. Jika muncul tulisan Terhubung, tekan Kirim pesan tes.")
            step("Nyalakan Aktifkan laporan Telegram lalu tekan Simpan.")
            h("Mode Online dan Offline")
            b("Online: laporan langsung terkirim tiap transaksi. Jika internet putus, laporan antre dan terkirim otomatis saat internet kembali.")
            b("Offline: laporan disimpan dulu di HP (hemat kuota) dan dikirim sekaligus saat kembali ke Online atau saat menekan Kirim sekarang.")
            b("Kasir boleh mengganti mode tanpa PIN, tetapi pergantian mode selalu diberitahukan ke Telegram pemilik.")
            h("Yang dikirim ke Telegram")
            b("Setiap transaksi: barang, total, bayar, kembalian, keuntungan, dan ringkasan hari ini.")
            b("Transaksi yang diubah atau dihapus, perubahan PIN, dan pemakaian kode pemulihan.")
            b("Rekap periode lewat tombol Kirim rekap, serta pengingat jatuh tempo hutang.")
            tip("Untuk menyembunyikan modal dan keuntungan dari laporan, hilangkan centang 'Tampilkan modal & keuntungan' di Pengaturan Telegram.")
        }

        page("🖨️", "Cetak teks, gambar, QR & dokumen",
            "Selain struk penjualan, printer Anda bisa mencetak banyak hal lain. Menu-menunya ada di Beranda dan Lainnya.") {
            h("Cetak Teks (ubin Cetak Teks)")
            b("Ketik tulisan bebas, atur rata kiri/tengah/kanan, ukuran normal/tinggi/besar, dan huruf tebal, lalu cetak. Cocok untuk pengumuman atau label.")
            h("Cetak Gambar (Lainnya › Dokumen & Cetak)")
            b("Pilih gambar dari galeri, atur lebar dan kecerahan, aktifkan mode foto bila gambarnya foto, lalu cetak.")
            b("Gambar bisa disimpan sebagai logo yang otomatis tercetak di atas struk.")
            b("Jika pesan 'terkirim' muncul tetapi printer tidak mencetak apa-apa, nyalakan 'Mode kompatibel' di Pengaturan gambar lalu cetak lagi.")
            h("QR / Barcode (ubin QR / Barcode)")
            b("Membuat QR code (link, teks, WhatsApp), Barcode Code 128, dan EAN-13 lalu mencetaknya.")
            b("QR toko juga bisa dicetak otomatis di bawah struk lewat pengaturan di halaman Transaksi.")
            h("Upload Dokumen (Lainnya › Dokumen & Cetak)")
            b("Buka file PDF dan cetak, atau muat teks dari file TXT.")
            h("Cetak dari Chrome dan aplikasi lain (Lainnya › Cetak dari Chrome)")
            step("Pilih printer di KasIm dan pastikan layanan KasIm aktif di pengaturan cetak (tekan Buka pengaturan cetak).")
            step("Tekan Coba cetak lewat menu Cetak untuk mengetes.")
            step("Di Chrome: titik tiga ⋮ › Bagikan › Cetak, pilih printer 'KasIm' dan ukuran kertas Struk 58 mm.")
            b("Jika hasil terlalu kecil, nyalakan Perbesar otomatis. Jika tulisan terpotong, pilih ukuran kertas lain yang lebih lebar.")
        }

        page("📷", "Scan struk pembelian dari sales",
            "Saat sales mengantar barang, foto struk belanjanya dan biarkan aplikasi membaca daftar barang. Stok dan modal terisi tanpa mengetik satu per satu. Buka lewat ubin Scan Struk Pembelian di Beranda.") {
            h("Langkah-langkah")
            step("Pilih sumber: ambil foto struk dengan kamera, atau pilih foto dari galeri. Jika foto tidak terbaca, gunakan input manual.")
            step("Aplikasi membaca teks struk dan menampilkan form pemeriksaan.")
            step("Periksa dan koreksi setiap baris: nama produk, jumlah, total harga beli, supplier/sales, dan tanggal pembelian.")
            step("Untuk produk yang belum ada di daftar, isi juga harga jual per unit pada kolom terakhir. Untuk produk yang sudah terdaftar kolom ini tidak aktif (tertulis Harga jual tetap) karena harga jualnya tidak berubah.")
            step("Tekan Simpan.")
            h("Yang terjadi setelah disimpan")
            b("Produk yang cocok bertambah stoknya dan modal per unit diperbarui.")
            b("Harga jual tidak pernah berubah otomatis. Bila harga beli naik, produk diberi tanda ⚠ Harga beli naik di daftar Produk (muncul juga tulisan untung tipis atau RUGI bila harga jual sudah terlalu dekat dengan modal).")
            b("Semua produk bertanda juga terkumpul di Peringatan Stok, bagian Cek harga jual. Ketuk satu produk untuk mengubah harga jualnya.")
            b("Tanda hilang setelah produk disimpan di Ubah produk, atau tekan Sudah dicek bila harga jualnya tidak perlu diubah.")
            b("Produk baru dibuat otomatis dengan stok aktif.")
            b("Pembelian tercatat sebagai pengeluaran kategori Pembelian stok, dan pergerakan stok masuk ke Riwayat stok.")
            b("Struk yang sama tidak bisa diimpor dua kali.")
            warn("Pembacaan teks paling baik untuk struk cetak. Tulisan tangan bisa salah baca, jadi selalu periksa semua baris sebelum menyimpan.")
        }

        page("🛠️", "Manajemen Toko (menu Lainnya)",
            "Kumpulan alat untuk pemilik toko. Buka Lainnya, lalu ketuk judul 🏪 Manajemen Toko untuk membuka daftarnya.") {
            h("Pengeluaran toko")
            b("Catat biaya seperti listrik, gaji, dan belanja, lalu lihat total pengeluaran. Pengeluaran mengurangi perkiraan uang di laci.")
            h("Hutang supplier")
            b("Catat hutang Anda ke sales atau distributor: nomor faktur, nominal, jatuh tempo, dan catatan.")
            b("Catat cicilan pembayaran. Sisa hutang dan status TERLAMBAT terlihat jelas.")
            h("Pesanan nanti (bon titipan pelanggan)")
            step("Foto atau ketik daftar belanjaan titipan pelanggan.")
            step("Scan barang satu per satu dan centang yang cocok.")
            step("Catat uang muka (DP) dengan Catat pembayaran DP. Setiap DP tersimpan lengkap dengan waktunya.")
            step("Tekan untuk memasukkan pesanan ke Transaksi. Sisa tagihan dihitung otomatis.")
            h("Modal kas harian")
            b("Isi uang recehan awal yang disiapkan untuk kembalian saat buka toko. Pengingat muncul sekali tiap aplikasi dibuka bila modal hari itu belum diisi (Isi modal / Nanti / Lewati hari ini).")
            b("Perkiraan uang di laci = modal awal + penjualan tunai + pembayaran hutang diterima − pengeluaran.")
            b("Tekan Hitung uang di laci untuk membandingkan dengan uang asli. Hasilnya lebih, kurang, atau pas dan tersimpan sebagai riwayat.")
            b("Riwayat modal kas menampilkan semua hari sebelumnya. Ketuk satu hari untuk melihat pecahan, catatan, dan hasil hitung laci. Dari rincian itu tekan Hapus untuk membuang catatan hari tersebut.")
            b("Tombol Hapus semua riwayat membuang semua hari sebelumnya sekaligus. Modal hari ini dan data penjualan tidak ikut terhapus. Menghapus butuh PIN pemilik dan tercatat di Catatan aktivitas.")
            h("Lainnya di daftar ini")
            b("Asisten suara kasir: aktif atau matikan suara pembacaan produk dan total. Ada tombol Tes suara.")
            b("Retur barang: catat barang reject yang diambil sales untuk diganti. Status BELUM DITUKAR (merah) menjadi SUDAH DITUKAR (hijau) saat barang pengganti datang.")
            b("Riwayat stok: lihat stok masuk, penjualan, koreksi, dan barang hilang.")
            b("Catatan aktivitas: siapa dan kapan menghapus transaksi, mengubah modal atau poin, serta memakai PIN (butuh PIN pemilik).")
            b("Manajemen kasir: mengisi nama kasir yang tercetak di struk dan mengelola PIN.")
            b("Scan barcode stok masuk: pindai produk lalu tambah jumlah stoknya.")
        }

        page("💾", "Arsip, backup & restore",
            "Dua fitur ini menjaga data Anda. Keduanya hanya bisa dibuka pemilik dengan PIN dan ada di ubin Beranda.") {
            h("Backup & Restore (ubin Backup & Restore)")
            step("Tekan Download backup, pilih lokasi, lalu simpan file ZIP-nya.")
            step("Pindahkan atau kirim file itu ke tempat lain: Google Drive, WhatsApp ke diri sendiri, atau flashdisk.")
            step("Untuk memulihkan di HP baru, pasang KasIm lalu tekan Upload / Restore dan pilih file backup tadi.")
            b("Backup otomatis juga dibuat di penyimpanan privat aplikasi, tetapi tidak melindungi jika HP hilang atau rusak.")
            warn("Restore mengganti seluruh data yang ada dengan isi file backup. Buat backup kondisi sekarang dulu sebelum restore.")
            h("Arsip (ubin Arsip)")
            step("Pilih tanggal awal dan akhir, kategori, dan kata kunci bila perlu.")
            step("Lihat pratinjau, lalu tekan untuk menyimpan PDF arsip.")
            step("Setelah PDF berhasil tersimpan, baru muncul pilihan menghapus riwayat kategori itu agar HP tetap ringan.")
            b("Penghapusan arsip tidak mengubah stok produk saat ini, data produk, maupun data pelanggan.")
            b("Jika PDF dibatalkan atau gagal, tidak ada data yang dihapus.")
            tip("Biasakan backup mingguan. Ganti nama file dengan tanggal agar mudah dicari.")
        }

        page("🆘", "Masalah umum & penyelesaiannya",
            "Jika ada yang tidak berjalan, cari gejalanya di bawah ini.") {
            h("Printer")
            b("Printer tidak muncul: pasangkan dulu di Bluetooth HP, lalu tekan muat ulang (↻) di KasIm.")
            b("Gagal tersambung: matikan lalu nyalakan printer, dan pastikan tidak tersambung ke HP atau aplikasi lain.")
            b("Hasil cetak terpotong ke samping: pastikan ukuran kertas (58 mm atau 80 mm) sudah benar.")
            h("Kamera & scan")
            b("Kamera tidak terbuka: izinkan di Pengaturan HP › Aplikasi › KasIm › Izin › Kamera.")
            b("Barcode sulit terbaca: jauhkan HP sekitar 10 sampai 20 cm, pastikan terang (tekan volume atas untuk senter), dan barcode tidak terlipat.")
            h("Angka & data")
            b("Keuntungan terlihat kecil: isi modal produk di menu Produk. Barang tanpa modal tidak dihitung.")
            b("Data hilang: data tersimpan di HP. Menghapus aplikasi atau datanya menghapus semuanya. Pulihkan dari file backup.")
            b("Memasang versi baru di atas versi lama tidak menghapus data.")
            h("PIN & Telegram")
            b("Lupa PIN: tekan Lupa PIN? lalu masukkan kode pemulihan.")
            b("Telegram tidak masuk: pastikan internet aktif dan mode Online, lihat pesan di kartu Laporan Telegram. Jika tertulis bot diblokir atau chat tidak ditemukan, buka bot di Telegram, tekan Start, lalu Hubungkan lagi.")
        }

        page("🎉", "Siap berjualan!",
            "Anda sudah mengenal semua menu KasIm. Berikut ringkasan singkat agar mudah diingat.") {
            h("Rutinitas harian yang disarankan")
            step("Pagi: nyalakan printer, buka KasIm, isi modal kas harian.")
            step("Siang: layani pembeli lewat Transaksi, catat hutang bila ada.")
            step("Malam: lihat Laporan, hitung uang di laci, cek Stok menipis.")
            step("Mingguan: Cek stok dan Backup.")
            h("Pintasan cepat")
            b("Berjualan: Beranda › Transaksi.")
            b("Tambah barang: Beranda › Produk.")
            b("Lihat untung: Beranda › Laporan.")
            b("Pengaturan dan menu lain: menu bawah › Lainnya.")
            b("Membuka panduan ini lagi: Lainnya › Panduan Penggunaan.")
            tip("Tekan 'Mulai pakai' di bawah untuk masuk ke aplikasi. Selamat berjualan, semoga laris!")
        }

        return list
    }

    companion object {
        const val EXTRA_FIRST_RUN = "guide_first_run"
        private const val STATE_INDEX = "guide_index"
    }
}
