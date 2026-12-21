-- Query read-only untuk memverifikasi akun, katalog, dan pesanan SIMPER-NRA.
-- Jalankan di Supabase SQL Editor. Tidak ada INSERT/UPDATE/DELETE.

-- 1. Akun (tanpa menampilkan password)
select id, nama, email, telepon, role, created_at
from public.users
order by created_at desc
limit 20;

-- 2. Katalog layanan yang dapat dipilih dari aplikasi
select id, nama, kategori, harga_mulai, satuan, aktif
from public.layanan
order by id asc;

-- 3. Pesanan terbaru beserta relasi akun dan layanan
select
    p.id,
    p.nomor,
    p.user_id,
    u.email,
    p.layanan_id,
    l.nama as nama_layanan,
    p.ukuran,
    p.jumlah,
    p.total,
    p.status,
    p.created_at
from public.pesanan p
left join public.users u on u.id = p.user_id
left join public.layanan l on l.id = p.layanan_id
order by p.id desc
limit 20;

-- 4. Pesanan yang kehilangan relasi akun atau layanan (idealnya 0 untuk pesanan baru)
select id, nomor, user_id, layanan_id
from public.pesanan
where user_id is null or layanan_id is null
order by id desc;
