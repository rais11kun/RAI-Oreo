# Integrasi Hotfix Pra-Presentasi SIMPER-NRA

Tanggal paket: 22 Desember 2026
Basis target: branch `mitigasi-tahap9`, commit `9700921` (`fix: replace blurry service gallery covers`).
Sumber: arsip hotfix terbaru yang diunggah pada percakapan.

## Ruang lingkup

Paket ini membawa perubahan kode dari hotfix ke proyek utama secara selektif: autentikasi email/password pada tabel `public.users`, login biometrik dan CredentialVault, sinkronisasi katalog dan retensi scroll, pemesanan/riwayat/detail pesanan melalui Supabase, edit profil, ubah password, upload gambar layanan ke Supabase Storage, pemuatan gambar dari URL, perbaikan layout hero, serta delapan cover final.

File konfigurasi lokal `local.properties`, `.git`, `.gradle`, `.kotlin`, `.idea`, direktori build, log crash, dan folder patch bersarang tidak disalin. `local.properties` proyek utama harus tetap dipertahankan.

## Konfigurasi Supabase

Database yang sudah diuji memiliki `public.layanan.gambar_url`, bucket `layanan-images`, dan policy `SIMPER allow service image upload`. File `supabase/SETUP-GAMBAR-LAYANAN-STORAGE.sql` disertakan sebagai dokumentasi setup yang idempotent; tidak perlu dijalankan ulang jika ketiga komponen sudah ada. File `supabase/schema.sql` diperbarui agar skema fresh install juga mendefinisikan `gambar_url`. Jangan jalankan seluruh `schema.sql` pada database live yang berisi data.

## Batas keamanan yang diketahui

Aplikasi masih menggunakan autentikasi custom berbasis `public.users`, bukan Supabase Auth. Password pada skema demo masih berupa teks biasa, dan upload menggunakan role `anon`; ini sesuai konfigurasi demonstrasi yang diuji, bukan konfigurasi produksi. Rencanakan migrasi ke Supabase Auth, RLS berbasis `auth.uid()`, dan pembatasan upload per role sebelum deployment operasional.

## Hasil uji hotfix yang dilaporkan

Login email/password, login biometrik pada Redmi 10C, katalog 12 layanan, cover final, posisi scroll katalog, filter kategori yang tersedia, pemesanan dan relasi `user_id`/`layanan_id`, riwayat/detail pesanan, upload gambar layanan, serta edit profil dan ubah password telah diuji pengguna pada salinan hotfix. Timeout pada percobaan pesanan pertama pernah terjadi; status transaksi perlu dicek sebelum mengirim ulang untuk menghindari duplikasi.

QR scanner, login seluruh role operasional, dan validasi end-to-end pada proyek utama setelah integrasi tetap perlu diuji. Build paket ini harus dilakukan kembali pada `D:\Mobile` setelah integrasi.
