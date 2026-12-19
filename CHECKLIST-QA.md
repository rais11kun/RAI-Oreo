# CHECKLIST QA — SIMPER-NRA (Tahap 8)

Uji manual regresi setelah migrasi Activity ke Fragment. Tidak ada fitur baru.
Centang setiap baris bila hasil sesuai harapan.

## Persiapan

- Pasang APK debug di perangkat/emulator Android.
- Akun demo (password bebas, minimal 4 karakter):
  - Pelanggan: `rais@simpernra.id`
  - Karyawan: `karyawan@simpernra.id`
  - Pemilik: `pemilik@simpernra.id` (untuk uji 11 menu Profil)
- Pastikan izin kamera dapat diberikan/dicabut dari Pengaturan aplikasi.

## 12 Jalur Uji

### 1. Home → Detail → Wizard → Sukses → Detail
- [ ] Dari Home, ketuk kartu layanan populer atau "Lihat katalog"; Detail Layanan terbuka dengan data yang benar (nama, harga, galeri, titik indikator).
- [ ] Ketuk "Pesan"; Form Pemesanan terbuka di langkah 1 dengan ringkasan layanan yang sama.
- [ ] Isi ukuran/lebar & tinggi, lanjut ke langkah 2, pilih file desain (opsional), lanjut ke langkah 3.
- [ ] Centang setuju, ketuk "Konfirmasi Pesanan", setujui dialog; layar Sukses tampil dengan nomor pesanan dan total.
- [ ] Ketuk "Lihat pesanan"; Detail Pesanan terbuka dengan nomor, status, timeline, gambar produk, dan total yang sama.
- [ ] Kembali ke Beranda dari layar Sukses; pesanan baru muncul di Home/Pesanan.

### 2. Katalog → Detail
- [ ] Buka tab Katalog; daftar tampil dalam grid 2 kolom, kartu tidak terpotong, jarak tepi rapi.
- [ ] Ketuk satu kartu; Detail Layanan terbuka sesuai layanan yang dipilih.
- [ ] Coba pencarian/kosongkan hasil; pesan kosong tampil dan tidak ada crash.
- [ ] Tombol bagikan di Detail membuka chooser sistem dan tidak crash.

### 3. Scan QR → Detail
- [ ] Dari ikon scan di Home, layar Scan QR terbuka dan meminta izin kamera bila belum diberikan.
- [ ] Setelah izin diberikan, kamera menampilkan pratinjau dan memindai QR kartu pelanggan yang valid.
- [ ] Hasil menampilkan nomor pesanan dan status; tombol lanjut aktif.
- [ ] Ketuk lanjut; Detail Pesanan terbuka untuk nomor tersebut.
- [ ] Pindai QR tidak dikenal; pesan "Kode tidak dikenali" tampil, tombol lanjut nonaktif, tidak crash.

### 4. Profil → 11 menu
- [ ] Login sebagai `pemilik@simpernra.id`, buka tab Profil.
- [ ] Data nama, email, role, dan statistik pesanan tampil benar.
- [ ] Semua 11 menu tampil: Edit profil, Alamat saya, Ubah password, Kartu pelanggan, Notifikasi, Pengaturan, Bantuan & FAQ, Antrian pesanan, Kelola layanan, Dashboard pemilik, Laporan penjualan.
- [ ] Setiap menu terbuka ke layar yang benar dan kembali tanpa crash.
- [ ] Sebagai pelanggan biasa, menu Operasional dan Laporan tidak tampil (7 menu).

### 5. Tab bolak-balik
- [ ] Bolak-balik Home → Katalog → Pesanan → Profil beberapa kali lewat bottom navigation.
- [ ] Status tab (posisi/scroll/pencarian) tetap terjaga saat kembali ke tab.
- [ ] Tidak ada layar ganda, layar kosong, atau crash.

### 6. Back dari tiap layar
- [ ] Tombol back di toolbar dan tombol back sistem berfungsi di semua layar turunan: Detail Layanan, Form Pemesanan (mundur per langkah dulu), Sukses, Detail Pesanan, Scan QR, Bantuan, dan semua layar dari menu Profil.
- [ ] Pada Form Pemesanan: back di langkah 2 kembali ke langkah 1; back di langkah 1 kembali ke Detail Layanan.
- [ ] Back dari tab utama tidak menutup aplikasi tiba-tiba; berperilaku wajar.

### 7. Kamera pause/resume
- [ ] Di layar Scan QR, tekan tombol Home (aplikasi ke background), lalu buka lagi; kamera melanjutkan pratinjau tanpa error.
- [ ] Pindah ke aplikasi lain lalu kembali; kamera tetap berfungsi.
- [ ] Kunci lalu buka layar; tidak ada crash atau kamera macet.
- [ ] Keluar dari layar Scan QR (back); kamera berhenti dan tidak bocor saat dibuka ulang.

### 8. WebView Bantuan
- [ ] Dari Profil → Bantuan & FAQ, halaman bantuan lokal (`assets/bantuan.html`) tampil.
- [ ] Indikator loading muncul lalu hilang setelah halaman selesai dimuat.
- [ ] Konten dapat dibaca dan tautan di dalamnya tidak membuka browser eksternal tanpa perlu.
- [ ] Back menutup layar tanpa crash; buka ulang tetap normal.

### 9. Splash → Onboarding → Login → Main
- [ ] Hapus data aplikasi; Splash tampil ±1,5 detik lalu menuju Onboarding.
- [ ] Selesaikan Onboarding; layar Login terbuka, tidak kembali ke Onboarding saat aplikasi dibuka ulang.
- [ ] Login sebagai pelanggan; MainActivity terbuka di tab Home.
- [ ] Logout dari Profil; dialog konfirmasi tampil, lalu kembali ke Login dan sesi terhapus.

### 10. Pesanan → Detail → Batalkan / Pesan lagi
- [ ] Buka tab Pesanan; tab Semua/Aktif/Selesai menampilkan daftar sesuai filter.
- [ ] Ketuk satu pesanan; Detail Pesanan terbuka dengan data dan timeline yang benar.
- [ ] Untuk pesanan aktif: "Batalkan" menampilkan dialog; setelah dikonfirmasi status berubah dan tombol batal hilang.
- [ ] "Pesan lagi" membuka Form Pemesanan dengan layanan yang sama.

### 11. Notifikasi, Pengaturan, dan Kartu
- [ ] Notifikasi dari Home/Profil terbuka; item tampil dan bisa diketuk.
- [ ] Pengaturan: sakelar notifikasi dan biometrik dapat diubah; biometrik menampilkan dialog wajar bila sensor tidak tersedia.
- [ ] Kartu pelanggan: QR tampil dan tombol bagikan membuka chooser sistem.
- [ ] Edit profil dan Ubah password: validasi berjalan dan data tersimpan saat kembali.

### 12. Menu operasional & pemilik
- [ ] Login sebagai karyawan/pemilik: Antrian pesanan tampil dan Detail Antrian terbuka.
- [ ] Kelola layanan: daftar layanan tampil; tambah/ubah layanan lewat Form Layanan dan kembali ke daftar.
- [ ] Dashboard pemilik menampilkan ringkasan; tombol bagikan membuka chooser sistem.
- [ ] Laporan penjualan menampilkan daftar transaksi; tombol bagikan membuka chooser sistem.

## Catatan Pengujian

- Perangkat/emulator:
- Tanggal:
- Versi build:
- Temuan/crash:
