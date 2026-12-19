# Koreksi Galeri Detail Layanan — Tahap 9

## Target perilaku

Seluruh 12 layanan yang didukung memiliki 4 halaman pada ViewPager2: satu gambar cover dan tiga gambar detail. Pengguna dapat menggeser minimal tiga kali pada setiap Detail Layanan.

## Pemetaan

- Banner: `produk_banner` + `galeri_banner_1..3`
- Spanduk: `produk_spanduk` + `galeri_spanduk_1..3`
- Stiker: `produk_stiker` + `galeri_stiker_1..3`
- Undangan: `produk_undangan` + `galeri_undangan_1..3`
- ID Card: `produk_idcard` + `galeri_idcard_1..3`
- Nota: `produk_nota` + `galeri_nota_1..3`
- Kemasan Custom: `produk_kemasan` + `galeri_kemasan_1..3`
- Merchandise: `produk_merchandise` + `galeri_merchandise_1..3`
- Roll Banner: `produk_rollbanner` + `galeri_rollbanner_1..3`
- Neon Box: `produk_neonbox` + `galeri_neonbox_1..3`
- Stempel: `produk_stempel` + `galeri_stempel_1..3`
- Gantungan Kunci: `produk_gantungan` + `galeri_gantungan_1..3`

## Catatan kualitas aset

Tiga gambar tambahan per layanan adalah tampilan detail/close-up yang dipotong dari foto utama layanan yang sama. Gambar tetap relevan dengan kategorinya dan tidak mengambil gambar dari layanan lain, tetapi bukan tiga foto portofolio atau tiga desain produk yang berbeda. Untuk galeri portofolio yang benar-benar beragam, diperlukan foto contoh tambahan yang terpisah untuk setiap layanan.

## Sinkronisasi data

`SimperRepository` (data lokal) dan `RemoteMapper` (data Supabase) sudah menggunakan `ServiceImageCatalog`, sehingga keduanya memperoleh cover dan tiga detail images dari satu pemetaan.
