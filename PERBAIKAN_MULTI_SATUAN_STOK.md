# Perbaikan Multi-Satuan Produk dan Stok Gabungan

## Perubahan
- Setiap produk grosir dapat menentukan nama satuan dasar sendiri, misalnya `Pcs` atau `Renceng`.
- Isi Pack disimpan sebagai jumlah satuan dasar terkecil.
- Bila opsi Pack dan Dus sama-sama aktif, kolom isi Dus berarti jumlah Pack per Dus.
- Jumlah satuan dasar dalam 1 Dus dihitung otomatis: `isi Pack x jumlah Pack per Dus`.
- Penjualan Pack mengurangi stok sebanyak isi Pack; penjualan Dus mengurangi stok sebanyak isi Dus dalam satuan dasar.
- Stok tetap satu angka gabungan, dan tampilan stok diurai menjadi Dus + Pack + sisa satuan dasar.
- Bila Pack tidak aktif, isi Dus tetap dihitung langsung dalam satuan dasar.
- Format produk naik ke v10 dengan kolom baru `jumlah_pack_per_dus` dan `nama_satuan_dasar`. Format lama tetap dibaca; nilai Dus lama yang habis dibagi isi Pack dapat dimigrasikan otomatis. Data lama yang tidak cocok dipertahankan sebagai format langsung dalam satuan dasar.

## Contoh
- Nama satuan dasar: Pcs
- Isi 1 Pack: 45 Pcs
- Isi 1 Dus: 80 Pack
- Konversi 1 Dus: 45 x 80 = 3.600 Pcs
- Stok awal 10 Dus = 36.000 Pcs
- Penjualan 2 Pack mengurangi 90 Pcs
- Sisa stok ditampilkan: 9 Dus 78 Pack

## Cara mengisi produk contoh
1. Isi nama satuan dasar dengan `Pcs`.
2. Matikan `Jual per Renceng` bila produk tidak dijual satuan dasar.
3. Aktifkan `Jual per Pack`, isi `45`, lalu isi modal/harga Pack.
4. Aktifkan `Jual per Dus`, isi `80` (jumlah Pack per Dus), lalu isi modal/harga Dus.
5. Stok tetap disimpan sebagai jumlah Pcs. Untuk contoh stok 10 Dus, masukkan 36.000 Pcs pada kolom stok awal.

## Berkas yang diubah
- `app/src/main/java/com/printerstruk/app/product/Product.kt`
- `app/src/main/java/com/printerstruk/app/product/Stock.kt`
- `app/src/main/java/com/printerstruk/app/product/Restock.kt`
- `app/src/main/java/com/printerstruk/app/MainActivity.kt`
- `app/src/main/res/layout/dialog_product.xml`

## Catatan build
Build lokal belum dapat dijalankan di lingkungan pembuatan karena Gradle Wrapper perlu mengunduh Gradle 8.9, sedangkan akses jaringan tidak tersedia. Jalankan GitHub Actions atau `bash gradlew :app:assembleDebug` dari komputer yang memiliki koneksi internet untuk verifikasi kompilasi.
