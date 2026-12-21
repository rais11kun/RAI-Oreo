-- SIMPER-NRA: konfigurasi tambahan untuk gambar layanan.
-- Additive dan idempotent: tidak menghapus tabel, data, bucket, atau policy lama.
-- Kebijakan anon digunakan sementara karena autentikasi aplikasi masih memakai public.users custom.
-- Ini bukan kontrol akses produksi berdasarkan role Pemilik/Karyawan.

BEGIN;

ALTER TABLE public.layanan
    ADD COLUMN IF NOT EXISTS gambar_url text;

INSERT INTO storage.buckets (
    id, name, public, file_size_limit, allowed_mime_types
) VALUES (
    'layanan-images',
    'layanan-images',
    true,
    5242880,
    ARRAY['image/jpeg', 'image/png', 'image/webp']::text[]
)
ON CONFLICT (id) DO UPDATE SET
    name = EXCLUDED.name,
    public = EXCLUDED.public,
    file_size_limit = EXCLUDED.file_size_limit,
    allowed_mime_types = EXCLUDED.allowed_mime_types;

DO $policy$
BEGIN
    IF NOT EXISTS (
        SELECT 1 FROM pg_policies
        WHERE schemaname = 'storage'
          AND tablename = 'objects'
          AND policyname = 'SIMPER allow service image upload'
    ) THEN
        EXECUTE $create_policy$
            CREATE POLICY "SIMPER allow service image upload"
            ON storage.objects
            FOR INSERT
            TO anon
            WITH CHECK (
                bucket_id = 'layanan-images'
                AND name LIKE 'services/%'
            )
        $create_policy$;
    END IF;
END
$policy$;

NOTIFY pgrst, 'reload schema';
COMMIT;

-- Verifikasi read-only.
SELECT column_name, data_type
FROM information_schema.columns
WHERE table_schema = 'public'
  AND table_name = 'layanan'
  AND column_name = 'gambar_url';

SELECT id, name, public, file_size_limit, allowed_mime_types
FROM storage.buckets
WHERE id = 'layanan-images';

SELECT policyname, cmd, roles
FROM pg_policies
WHERE schemaname = 'storage'
  AND tablename = 'objects'
  AND policyname = 'SIMPER allow service image upload';
