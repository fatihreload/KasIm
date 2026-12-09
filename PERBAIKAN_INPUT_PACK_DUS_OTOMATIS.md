# Perbaikan input stok otomatis Pack / Dus

- Bila mode Grosir dan Jual per Renceng dimatikan, Pack menjadi satuan dasar stok bila Pack aktif.
- Kolom jumlah Pack berubah menjadi jumlah stok awal Pack dan otomatis mengaktifkan hitung stok. Tidak perlu mengisi kolom stok terpisah.
- Bila Pack dan Dus aktif, kolom Dus berisi jumlah Pack per Dus; penjualan Pack mengurangi 1 stok Pack dan penjualan Dus mengurangi sejumlah Pack dalam Dus.
- Bila hanya Dus aktif tanpa Pack dan Renceng, kolom jumlah Dus menjadi jumlah stok awal Dus; penjualan Dus mengurangi 1 stok Dus.
- Bila Renceng, Pack, dan Dus semuanya aktif, cara lama dipertahankan: stok dihitung dalam satuan dasar/Renceng dan dikonversi otomatis.
- Mode Eceran tidak diubah.
- Format penyimpanan produk tetap kompatibel dengan format v10 yang sebelumnya dibuat.

Contoh: Renceng mati, Pack dan Dus aktif, jumlah stok Pack 150, isi 1 Dus 150 Pack, modal Pack Rp10.000, harga Pack Rp12.000. Stok awal otomatis 150 Pack. Penjualan 2 Pack menyisakan 148 Pack; penjualan 1 Dus mengurangi 150 Pack.

Build belum dapat diverifikasi di lingkungan ini karena Gradle 8.9 perlu diunduh dan koneksi jaringan tidak tersedia. Jalankan GitHub Actions untuk pemeriksaan kompilasi.
