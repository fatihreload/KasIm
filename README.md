# KasPin By Fatih — Aplikasi Kasir Android dengan Printer Thermal Bluetooth

Aplikasi kasir untuk toko: catat penjualan, hitung keuntungan, dan cetak struk ke printer thermal Bluetooth 58 mm (juga mendukung 80 mm).

## Fitur

- **Struk kasir**: nama toko, alamat, kasir, daftar barang, total, uang bayar, dan kembalian. Ada pratinjau sebelum mencetak. Info toko tersimpan otomatis.
- **Daftar produk**: simpan semua produk toko (nama, modal, harga jual, barcode). Saat ada pembeli, cukup pilih produk atau scan barcode-nya, lalu atur jumlah dengan tombol − / +. Total terhitung otomatis.
- **Stok produk**: centang **Hitung stok produk ini** di produk yang mau dipantau. Stok berkurang otomatis setiap penjualan tersimpan, ada peringatan saat stok menipis/habis, dan stok masuk bisa ditambah dengan menekan lama produk.
- **Pelanggan**: simpan nama (dan nomor HP, alamat, catatan) pelanggan. Ketuk nama pelanggan, langsung terbuka menu **Transaksi** atas nama pelanggan itu. Nama tercetak di struk dan tersimpan di Riwayat.
- **Scan barcode pakai kamera HP**: tidak perlu alat scan tambahan.
- **Riwayat & rekap keuntungan**: setiap penjualan tersimpan otomatis. Lihat omzet, modal, keuntungan, dan produk terlaris per hari, minggu, bulan, atau tanggal pilihan. Bisa dicetak, dan hanya bisa dihapus dengan **PIN pemilik**.
- **Laporan ke Telegram**: setiap transaksi dikirim ke Telegram pemilik toko. Ada **mode Online** (langsung terkirim) dan **mode Offline** (disimpan dulu di HP). Mengaktifkan/menonaktifkan dan pengaturannya hanya bisa dengan PIN pemilik.
- **Teks bebas**: rata kiri/tengah/kanan, ukuran normal/tinggi/besar, dan huruf tebal.
- **Gambar & logo**: pilih gambar dari galeri, atur lebar dan kecerahan, mode foto (dithering). Gambar bisa dijadikan **logo** yang otomatis tercetak di atas struk.
- **QR code & barcode**: QR code (link, teks, WhatsApp), Barcode Code 128, dan EAN-13. QR juga bisa dicetak di bagian bawah struk.
- **Cetak dari Chrome & aplikasi lain**: printer muncul di menu **Cetak** Android (Chrome, Galeri, PDF, dll.), sama seperti RawBT.
- Otomatis tersambung ke printer saat menekan tombol cetak, dan mengingat printer terakhir.
- **Tampilan modern**: Beranda dengan ringkasan penjualan hari ini, status printer, menu bergambar, dan transaksi terakhir. Menu bawah: **Beranda, Transaksi, Produk, Telegram, Lainnya**.

## Build otomatis di GitHub (tanpa Android Studio)

1. Unggah **isi** folder `KasirPintar` ke repository GitHub. File `gradlew` dan folder `.github` harus berada di **halaman utama** repository, bukan di dalam subfolder.
   - Pastikan file `app/debug.keystore` dan `gradle/wrapper/gradle-wrapper.jar` ikut terunggah.
   - Folder `.github` tersembunyi di beberapa pengelola file. Jika tidak ikut terunggah, buat file baru di GitHub bernama `.github/workflows/main.yml` lalu tempel isinya.
2. Buka tab **Actions** di repository. Build berjalan otomatis setiap ada perubahan, atau tekan **Build APK > Run workflow**.
3. Tunggu sampai tanda centang hijau (sekitar 5–10 menit), buka hasil build tersebut, lalu unduh file di bagian **Artifacts**.
4. Ekstrak file ZIP yang terunduh, lalu pasang `app-debug.apk` di HP.

> Versi ini memakai kunci tanda tangan tetap (`app/debug.keystore`), jadi APK berikutnya bisa dipasang menimpa versi lama.
> **Satu kali saja:** jika HP menolak memasang ("Aplikasi tidak terpasang"), hapus dulu aplikasi yang lama, lalu pasang lagi.

## Build dengan Android Studio (opsional)

1. Pasang **Android Studio**: https://developer.android.com/studio
2. **File > Open**, pilih folder `KasirPintar`, lalu tunggu *Gradle sync* selesai.
3. **Build > Build App Bundle(s) / APK(s) > Build APK(s)**. Hasilnya ada di `app/build/outputs/apk/debug/app-debug.apk`.

## Cara pakai

1. Nyalakan printer. Di HP, buka **Pengaturan > Bluetooth** lalu pasangkan (pair) printer. PIN biasanya `0000` atau `1234`.
2. Buka aplikasi dan izinkan akses Bluetooth.
3. Di **Beranda**, ketuk kartu **Printer Bluetooth**, pilih printer, lalu tekan **Hubungkan** dan **Tes Cetak**.
4. Pilih menu di Beranda (**Buat Struk, Produk, Riwayat, Cetak Teks, Cetak Gambar, QR / Barcode, Cetak dari Chrome, Laporan**), isi, lalu cetak.

**Tampilan aplikasi:**
- **Beranda**: salam dan nama toko, status printer (ketuk untuk mengatur printer), penjualan hari ini (ketuk untuk melihat rekap), menu, dan 3 transaksi terakhir (**Lihat Semua** membuka Riwayat).
- **Menu bawah**: **Beranda**, **Transaksi** (membuat struk), **Produk**, dan **Telegram** (akses langsung laporan Telegram dan rekap), serta **Lainnya** (semua menu, nama toko, printer, PIN pemilik, versi aplikasi).
- Di halaman lain, tombol ← di kiri atas (atau tombol kembali HP) kembali ke halaman sebelumnya. Label **Printer** di kanan atas menunjukkan status printer dan bisa diketuk.

## Produk & scan barcode

**Mengisi daftar produk (sekali saja):**
1. Buka menu **Produk**, lalu tekan **+ Tambah produk**.
2. Isi nama, **modal** (harga beli per pcs), dan **harga jual**. Untung per pcs langsung terlihat. Modal boleh dikosongkan, tapi keuntungannya tidak bisa dihitung. Barcode tidak wajib; tekan ikon barcode di kolom Barcode untuk scan dengan kamera.
3. Cara cepat untuk barang yang punya barcode: tekan **Scan**, arahkan kamera ke barcode, lalu isi nama, modal, dan harga jualnya.
4. Ketuk produk di daftar untuk mengubah harga atau menghapusnya. Mengubah harga tidak mengubah riwayat penjualan yang sudah tercatat.

**Saat ada pembeli (menu Transaksi / Buat Struk):**
- **Pilih produk**: ketuk produk untuk menambah 1, ketuk lagi untuk menambah jumlah. Tekan lama untuk mengetik jumlah langsung. Ada kolom pencarian.
- **Scan barcode**: arahkan kamera ke barcode barang dan barang langsung masuk ke daftar. Tekan **Scan lagi** pada pesan di bawah layar untuk barang berikutnya. Jika barcode belum terdaftar, aplikasi menawarkan untuk mendaftarkannya.
- Di daftar barang, ubah jumlah dengan tombol **−** dan **+**, atau ketuk angkanya untuk mengetik jumlah.
- Saat scan, **tombol volume atas** menyalakan senter (untuk tempat gelap) dan **volume bawah** mematikannya.

Catatan:
- Data produk tersimpan di memori HP. Data akan hilang jika aplikasi dihapus (uninstall) atau datanya dihapus. Memasang APK versi baru di atas versi lama **tidak** menghapus data.
- Saat pertama kali scan, aplikasi meminta izin **Kamera**.
- Barcode yang didukung: EAN-13, EAN-8, UPC, Code 128, Code 39, QR code, dan lainnya.

## Stok produk

**Menyalakan stok untuk sebuah produk:**
1. Buka **Produk**, ketuk produknya (atau **+ Tambah produk**).
2. Centang **Hitung stok produk ini**, lalu isi **stok saat ini** sesuai hitungan di rak.
3. Produk tanpa centang tetap seperti biasa: stoknya tidak dihitung dan tidak ada peringatan.

**Cara kerja:**
- Setiap penjualan yang **tersimpan** (struk dicetak atau **Simpan tanpa cetak**) mengurangi stok produk yang dibeli. Barang yang diketik manual tidak memengaruhi stok.
- Jika transaksi yang sudah tersimpan diubah dengan PIN pemilik, stok ikut menyesuaikan selisihnya (tidak berkurang dua kali).
- Daftar produk menampilkan sisa stok. Stok **5 atau kurang** ditandai **menipis**, dan **0** ditandai **HABIS**. Jumlah produk menipis juga tampil di atas daftar.
- Di **Pilih produk** (menu Transaksi), stok tampil di samping nama produk. Jika jumlah belanja melewati stok, aplikasi bertanya dulu: **Tetap tambahkan** atau **Batal**. Penjualan tetap boleh dilanjutkan karena stok di rak kadang berbeda dari catatan.
- Setelah menyimpan penjualan, jika ada produk yang stoknya menipis, aplikasi memberi tahu di bagian bawah layar.
- **Stok masuk:** tekan **lama** produk di daftar Produk, ketik jumlah barang yang baru datang.
- **Salah hitung?** Ketuk produk, ubah angka **stok saat ini**, lalu Simpan.
- **Menghapus transaksi dari Riwayat** (dengan PIN pemilik): ada pilihan **Kembalikan stok barang ke produk**. Otomatis tercentang bila hanya satu transaksi yang dihapus (misalnya salah input), dan tidak tercentang bila banyak transaksi dihapus sekaligus (misalnya membersihkan riwayat lama).

> Transaksi yang sudah tersimpan **sebelum** pembaruan ini tidak mengurangi stok (aplikasi belum mencatat produknya). Mulai dari penjualan berikutnya, stok dihitung otomatis.

## Pelanggan

**Menambah pelanggan:** **Beranda** > **Pelanggan** (atau **Lainnya** > **Pelanggan**) > **Tambah pelanggan**. Hanya nama yang wajib; nomor HP, alamat, dan catatan boleh dikosongkan.

**Saat pelanggan berbelanja:**
1. Buka **Pelanggan** lalu **ketuk nama** pelanggan, misalnya *Ibu A*.
2. Langsung terbuka menu **Transaksi** dengan nama pelanggan sudah terisi. Tinggal pilih produk atau scan barcode.
3. Cetak atau simpan seperti biasa. Nama pelanggan tercetak di struk (baris **Pelanggan**), tersimpan di Riwayat, dan ikut dikirim di laporan Telegram.

Cara lain: di menu **Transaksi**, kartu **Pelanggan** paling atas punya tombol **Pilih** / **Ganti** (dengan pencarian) dan **Hapus** (kembali ke pelanggan umum). Pelanggan umum = tanpa nama, seperti sebelumnya.

Catatan:
- Di daftar Pelanggan terlihat nomor HP, jumlah belanja, dan total belanja tiap pelanggan (dihitung dari Riwayat).
- Jika di menu Transaksi masih ada daftar belanja yang belum disimpan lalu Anda mengetuk pelanggan lain, aplikasi bertanya: **Pakai daftar ini** atau **Mulai baru**.
- Ketuk ikon **pensil** di baris pelanggan untuk mengubah data atau menghapusnya. Menghapus pelanggan tidak menghapus riwayat belanjanya.
- Tombol **Transaksi baru** juga mengosongkan pelanggan, supaya pembeli berikutnya tidak tercatat atas nama orang sebelumnya.
- Data pelanggan tersimpan di HP ini (seperti produk dan riwayat), dan hilang bila aplikasi dihapus.

## Riwayat & keuntungan

**Tersimpan otomatis:** setiap kali struk berhasil dicetak di menu Transaksi, penjualan langsung tercatat di **Riwayat**.
- Jika pembeli tidak minta struk, tekan **Simpan tanpa cetak**.
- Mencetak ulang struk yang sama tidak tercatat dua kali. Jika daftar barang diubah lalu dicetak lagi, catatan yang lama diperbarui.
- Setelah selesai, tekan **Transaksi baru** untuk mengosongkan daftar dan melayani pembeli berikutnya.

**Riwayat & Laporan:** menu **Riwayat** berisi daftar transaksi, sedangkan menu **Laporan** berisi rekap omzet, modal, keuntungan, produk terlaris, laporan Telegram, dan PIN pemilik.
- Pilih periode: **Hari ini, Kemarin, 7 hari, Bulan ini, Bulan lalu, Semua**, atau **Pilih tanggal**.
- Kotak rekap menampilkan **keuntungan**, penjualan (omzet), modal, jumlah transaksi, dan barang terjual.
- **Produk terlaris** dan **daftar transaksi** per hari.
- Ketuk transaksi untuk melihat detail struknya, **Cetak ulang**, atau **Hapus**.
- **Cetak rekap** mencetak ringkasan periode itu ke printer.
- **Hapus riwayat** menghapus semua transaksi pada periode yang dipilih (ada konfirmasi dan PIN pemilik).

Cara menghitung: keuntungan = (harga jual − modal) × jumlah. Barang tanpa modal (barang manual atau produk yang modalnya belum diisi) tidak ikut dihitung dalam keuntungan, dan jumlahnya diberi catatan di rekap.

### PIN pemilik (pengaman riwayat)

Supaya riwayat tidak bisa dihapus kasir atau karyawan, **menghapus riwayat** dan **mengubah transaksi yang sudah tersimpan** hanya bisa dengan PIN pemilik.

1. Buka **Lainnya** > **PIN Pemilik** (atau menu **Laporan** > **Buat PIN**). Lakukan ini sendiri **sebelum** HP dipakai karyawan.
2. Ketik PIN 4–6 angka dua kali. PIN yang terlalu mudah ditebak (1234, 1111, dan sejenisnya) ditolak.
3. Muncul **kode pemulihan** (contoh: `K7QM-3XTP`). Tulis di kertas dan simpan di tempat aman. Kode ini hanya ditampilkan sekali.

Yang dilindungi PIN:
- Menghapus satu transaksi atau semua riwayat dalam satu periode.
- Mengubah daftar barang dari transaksi yang sudah tercatat (misalnya struk sudah dicetak, lalu barangnya dikurangi dan dicetak lagi). Jika pembeli menambah barang, kasir cukup menekan **Transaksi baru** lalu memasukkan barang tambahannya saja.

Keamanan:
- PIN tidak disimpan apa adanya, hanya hasil acaknya (hash), jadi tidak bisa dibaca dari pengaturan aplikasi.
- Setelah **5 kali salah**, PIN dikunci 5 menit. Jika salah lagi, waktu tunggunya terus berlipat (maksimal 24 jam).
- **Lupa PIN?** Di kotak PIN, tekan **Lupa PIN?**, masukkan kode pemulihan, lalu buat PIN baru.
- **Ganti PIN:** **Lainnya** > **PIN Pemilik**, masukkan PIN lama, lalu PIN baru.

> Catatan: PIN melindungi riwayat di dalam aplikasi. Siapa pun yang bisa membuka Pengaturan HP tetap bisa menghapus seluruh data aplikasi (atau meng-uninstall-nya). Jika perlu, pasang kunci layar atau kunci aplikasi bawaan HP.

> Riwayat tersimpan di HP ini. Data hilang jika aplikasi dihapus (uninstall) atau datanya dihapus dari Pengaturan. Memasang APK versi baru di atas versi lama **tidak** menghapus data.

## Laporan Telegram

Pemilik toko bisa menerima laporan setiap transaksi di Telegram, walaupun sedang tidak di toko.

### Cara menghubungkan (sekali saja)

1. Buat PIN pemilik dulu (lihat bagian *PIN pemilik* di atas).
2. Di Telegram, buka **@BotFather**, kirim `/newbot`, lalu ikuti petunjuknya (isi nama bot, lalu username yang berakhiran `bot`).
3. BotFather memberikan **token** (contoh: `123456789:AAH...`). Salin token tersebut.
4. Buka bot Anda di Telegram (link `t.me/namabot` dari BotFather), lalu tekan **Start**.
   - Ingin laporan masuk ke **grup**? Masukkan bot ke grup, lalu kirim `/start` di grup itu.
5. Di aplikasi: menu **Laporan** > kartu **Laporan Telegram** > **Pengaturan** > masukkan PIN pemilik.
6. Tempel token, tekan **Hubungkan**. Jika muncul "✓ Terhubung ke: …", tekan **Kirim pesan tes**.
7. Nyalakan **Aktifkan laporan Telegram**, lalu tekan **Simpan**.

### Mode Online dan Offline

| Mode | Cara kerja |
|---|---|
| **Online** | Laporan langsung dikirim setiap transaksi. Jika internet putus, laporan disimpan di HP dan dikirim otomatis saat internet tersambung lagi. |
| **Offline** | Laporan transaksi disimpan dulu di HP (tidak memakai kuota). Semua laporan dikirim sekaligus saat kembali ke mode Online atau saat menekan **Kirim sekarang**. |

- Mode bisa diganti kasir tanpa PIN, tetapi setiap pergantian mode **diberitahukan ke Telegram**, jadi pemilik tahu.
- Pemberitahuan penting tetap langsung dikirim walaupun mode Offline (jika ada internet): riwayat dihapus, transaksi diubah, PIN diganti, dan kode pemulihan dipakai.
- Tidak ada laporan yang hilang: semua laporan masuk antrean di HP dulu, lalu dikirim. Jumlah yang belum terkirim tampil di kartu Laporan Telegram.

### Yang dikirim ke Telegram

- 🧾 Setiap transaksi: barang, total, bayar, kembalian, keuntungan, dan ringkasan penjualan hari ini.
- ✏️ Transaksi yang diubah (dengan PIN): isi terbaru beserta total sebelumnya.
- 🗑️ Riwayat yang dihapus: daftar transaksi yang dihapus beserta totalnya.
- 📊 **Kirim rekap**: rekap periode yang sedang dipilih di menu Laporan (omzet, keuntungan, produk terlaris).
- 🔔 Pemberitahuan: laporan diaktifkan/dinonaktifkan, mode diganti, PIN diganti.

Keuntungan dan modal bisa disembunyikan dari laporan: hilangkan centang **Tampilkan modal & keuntungan** di Pengaturan Telegram.

### Mengaktifkan / menonaktifkan

Hanya pemilik toko (dengan PIN) yang bisa membuka Pengaturan Telegram, mengganti token atau chat tujuan, dan menyalakan/mematikan laporan. Saat laporan dimatikan, pesan terakhir "Laporan Telegram dinonaktifkan" tetap dikirim agar pemilik tahu.

> Catatan: laporan dikirim selama aplikasi terbuka atau masih berjalan di latar belakang. Jika aplikasi ditutup sebelum laporan terkirim, laporan tetap tersimpan dan dikirim saat aplikasi dibuka lagi. Token bot hanya tersimpan di HP ini.

## Cetak dari Chrome

1. Buka aplikasi KasPin By Fatih, **pilih printer** di bagian atas (pilihan ini dipakai juga untuk Chrome).
2. Buka menu **Cetak dari Chrome** > **Buka pengaturan cetak**, pastikan **KasPin By Fatih** dalam keadaan aktif.
3. Tekan **Coba cetak lewat menu Cetak** untuk mengetes.
4. Di Chrome: **⋮ > Bagikan > Cetak**, pilih printer Anda (keterangannya "KasPin By Fatih · Bluetooth"), ukuran kertas **Struk 58 mm**, lalu tekan tombol cetak.

Pilihan ukuran kertas di Chrome:

| Ukuran | Kegunaan |
|---|---|
| Struk 58 mm | Ukuran asli. Area isi halaman = 48 mm, sama dengan lebar cetak printer. |
| Struk 58 mm (pendek) | Sama, tapi halaman lebih pendek (untuk HP bermemori kecil). |
| Struk 58 mm (tulisan kecil) | Halaman lebih lebar. Pakai jika isi halaman masih turun ke baris bawah atau terpotong. |

Catatan:
- Chrome selalu menambah margin 1 cm di kiri dan kanan. Lebar halaman sudah memperhitungkan margin itu, dan margin tersebut dibuang otomatis saat mencetak.
- Ruang kosong di atas dan bawah halaman dibuang otomatis agar kertas hemat.
- **Perbesar otomatis** membuang margin putih kiri-kanan agar tulisan lebih besar (maksimal 2x).
- Matikan **Mode foto** agar tulisan lebih tajam. Nyalakan jika halaman berisi foto.
- Di Pengaturan > Pencetakan, pilihan **KasPin By Fatih > Tambahkan printer** membuka aplikasi ini untuk memilih printer.

## Jika ada masalah

| Masalah | Solusi |
|---|---|
| Printer tidak muncul di daftar | Pasangkan dulu di pengaturan Bluetooth HP, lalu tekan tombol muat ulang (↻). |
| Printer tidak muncul di menu Cetak Chrome | Buka aplikasi, pilih printer, pastikan layanan KasPin By Fatih aktif di pengaturan cetak. |
| Gagal terhubung | Matikan lalu nyalakan printer. Pastikan printer tidak sedang tersambung ke HP lain atau aplikasi lain (misalnya RawBT). |
| Hasil dari Chrome terlalu kecil | Nyalakan **Perbesar otomatis** di menu Cetak dari Chrome. |
| Hasil cetak terpotong ke samping | Pastikan pilihan kertas sesuai (58 mm atau 80 mm). |
| Kamera tidak terbuka saat scan | Izinkan kamera di Pengaturan HP > Aplikasi > KasPin By Fatih > Izin > Kamera. |
| Barcode sulit terbaca | Jauhkan HP sekitar 10–20 cm, pastikan cukup terang (tekan volume atas untuk senter), dan barcode tidak terlipat. |
| Keuntungan terlihat lebih kecil | Isi modal produk di menu Produk. Barang tanpa modal tidak dihitung keuntungannya. |
| Lupa PIN pemilik | Tekan **Lupa PIN?** di kotak PIN, lalu masukkan kode pemulihan. Tanpa kode pemulihan, PIN tidak bisa dibuka; satu-satunya cara adalah menghapus data aplikasi (semua produk dan riwayat ikut terhapus). |
| Laporan Telegram tidak masuk | Pastikan HP terhubung internet dan mode **Online**. Lihat pesan ⚠ di kartu Laporan Telegram. Jika tertulis "Bot diblokir" atau "Chat tidak ditemukan", buka bot di Telegram, tekan Start, lalu Pengaturan > **Hubungkan** lagi. |
| "Belum ada pesan untuk bot" saat Hubungkan | Buka bot di Telegram dan tekan **Start** (atau kirim `/start` di grup), tunggu sebentar, lalu tekan **Hubungkan** lagi. |
| Build GitHub gagal | Buka log merah di tab Actions dan kirim isinya untuk diperbaiki. |

## Struktur kode

```
app/src/main/java/com/printerstruk/app/
├── MainActivity.kt              # Tampilan & alur aplikasi
├── Prefs.kt                     # Penyimpanan pengaturan
├── telegram/
│   ├── TelegramFormat.kt        # Isi pesan laporan (transaksi, rekap, pemberitahuan)
│   ├── TelegramApi.kt           # Pemanggilan Bot API Telegram
│   ├── TelegramReporter.kt      # Antrean, mode Online/Offline, kirim ulang otomatis
│   └── ReportQueue.kt           # Antrean laporan yang belum terkirim (file di HP)
├── security/
│   ├── OwnerPin.kt              # PIN pemilik: hash, batas percobaan, kode pemulihan
│   └── PrefsKeyValueStore.kt    # Menyimpan data PIN (hanya hash)
├── sales/
│   ├── Sales.kt                 # Data penjualan, rekap, periode, format cetak rekap
│   └── SaleStore.kt             # Menyimpan riwayat penjualan di HP
├── product/
│   ├── Product.kt               # Data produk, pencarian, cek barcode ganda
│   └── ProductStore.kt          # Menyimpan daftar produk di HP
├── print/
│   ├── ThermalPrintService.kt   # Layanan cetak Android (menu Cetak Chrome)
│   └── PdfRasterizer.kt         # Render halaman PDF menjadi gambar
├── printer/
│   ├── PrinterConnection.kt     # Koneksi Bluetooth SPP
│   ├── BluetoothUtils.kt        # Daftar printer, izin Bluetooth
│   ├── EscPos.kt                # Perintah ESC/POS (bahasa printer thermal)
│   ├── MonoImage.kt             # Konversi gambar hitam-putih + dithering
│   ├── PageProcessor.kt         # Buang ruang kosong & perbesar halaman
│   ├── ImageUtils.kt            # Membaca gambar & menyimpan logo
│   ├── CodeGenerator.kt         # QR code & barcode (ZXing)
│   └── PrintJobs.kt             # Susunan data untuk tiap jenis cetakan
└── receipt/
    ├── Receipt.kt               # Format struk (kolom, rupiah, word-wrap)
    └── Cart.kt                  # Daftar belanja (tambah, ubah jumlah)
```

Spesifikasi: Kotlin, minimal Android 7.0 (API 24), target API 34, Android Gradle Plugin 8.7.3, Gradle 8.9.


## Aktivasi lisensi KasPin By Fatih

Aplikasi menggunakan lisensi offline Lifetime yang terikat pada satu perangkat.
Saat pertama dibuka, pelanggan melihat ID Perangkat dan menyalinnya untuk dikirim
kepada pemilik aplikasi. Pemilik membuat kode dengan `tools/generate_license.py`,
lalu pelanggan menempelkan kode pada layar aktivasi.

Generator memerlukan Python dan paket `cryptography`:
`python -m pip install cryptography`

Simpan file `KasirPintar-license-private.pem` di folder `tools` hanya pada komputer
pemilik, lalu jalankan:
`python generate_license.py --device-id "ID-HP-PELANGGAN" --customer "Nama Toko"`

**PENTING:** file PEM adalah kunci privat rahasia. Jangan masukkan file tersebut
ke APK, ZIP yang dibagikan kepada pelanggan, atau repository GitHub. Gunakan file
PEM lama yang sama agar kode aktivasi yang sudah diterbitkan tetap cocok dengan
kunci publik di aplikasi.

## Fitur Manajemen Toko (v2.0)
- Peringatan stok menipis memakai ambang default 5 unit dan daftar stok habis.
- Pencatatan pengeluaran toko tersimpan lokal (`expenses.tsv`).
- Riwayat stok masuk, penjualan, dan penghapusan transaksi tersimpan lokal (`stock_history.tsv`).
- Manajemen kasir akun tunggal menggunakan PIN pemilik yang sudah tersedia.
- Scan barcode untuk menemukan produk dan menambah stok masuk.
- Backup ZIP manual (ekspor/impor melalui pemilih file Android) serta backup otomatis privat di folder internal aplikasi.

Catatan: backup otomatis internal tidak melindungi data jika perangkat hilang/rusak. Ekspor backup manual ke penyimpanan lain secara berkala.

## Arsip & hapus riwayat (khusus pemilik)
Menu Manajemen Toko menyediakan Arsip & hapus riwayat. Akses dilindungi PIN pemilik. Pemilik dapat memilih rentang tanggal dan kata kunci, melihat pratinjau, lalu menyimpan PDF sebelum mengonfirmasi penghapusan. Arsip mencakup riwayat penjualan, pengeluaran/pembelian supplier, dan pergerakan stok. Penghapusan riwayat tidak mengubah jumlah stok produk saat ini serta tidak menghapus data produk/pelanggan.


## Perbaikan teks kartu produk dan Telegram (9 Desember 2026)
- Kartu produk: label stok, jumlah stok, nama produk, barcode, dan tanggal kedaluwarsa dapat membungkus teks ke beberapa baris agar tidak terpotong pada tampilan dua kolom.
- Form produk: label tanggal kedaluwarsa dipersingkat dan keterangan opsional dipindah ke teks bantuan agar tidak terpotong.
- Telegram: semua pesan baru, pesan tes, notifikasi mode aktif/nonaktif, dan antrean lama dibungkus otomatis sekitar 34 karakter per baris; isi blok `<pre>` tetap dipertahankan.
- Validasi XML layout berhasil. Build Gradle belum dapat dijalankan karena distribusi Gradle 8.9 tidak dapat diunduh pada lingkungan ini.
