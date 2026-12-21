/**
 * Penerapan praktikum: Modul 12 - repository pemanggil REST API (Retrofit).
 * Berisi fitur Register ke tabel users dan CRUD untuk layanan & pesanan.
 *
 * Dipanggil dari layar yang sudah ada (Register, Kelola Layanan, Form Layanan,
 * Form Pemesanan, daftar/detail pesanan) tanpa mengubah layout maupun alur.
 */
package com.example.rai_oreo.data.remote

object RemoteRepository {

    /** Cek apakah URL & anon key Supabase sudah diisi. */
    fun siap(): Boolean = SupabaseClient.terkonfigurasi

    // ------------------------------------------------------------- users
    suspend fun register(
        nama: String,
        email: String,
        password: String,
        telepon: String? = null,
        role: String = "pelanggan",
    ): Result<PenggunaDto> = runCatching {
        SupabaseClient.api()
            .tambahPengguna(RegisterRequest(nama, email, password, telepon, role))
            .first()
    }

    suspend fun masuk(email: String, password: String): Result<PenggunaDto> = runCatching {
        require(email.isNotBlank() && password.isNotBlank()) { "Email dan password wajib diisi" }
        SupabaseClient.api()
            .cariPengguna("eq.$email", "eq.$password")
            .firstOrNull()
            ?: error("Email atau password salah")
    }

    suspend fun cariPengguna(email: String): Result<PenggunaDto?> = runCatching {
        SupabaseClient.api().penggunaByEmail("eq.$email").firstOrNull()
    }

    /** Simpan perubahan profil ke Supabase, lalu kembalikan baris yang diperbarui. */
    suspend fun ubahProfil(
        emailLama: String,
        nama: String,
        emailBaru: String,
        telepon: String,
    ): Result<PenggunaDto> = runCatching {
        require(emailLama.isNotBlank()) { "Email akun tidak ditemukan" }
        require(nama.isNotBlank()) { "Nama wajib diisi" }
        require(emailBaru.isNotBlank()) { "Email wajib diisi" }
        SupabaseClient.api().ubahPengguna(
            emailFilter = "eq.$emailLama",
            body = UpdateProfileRequest(nama, emailBaru, telepon),
        ).firstOrNull() ?: error("Profil tidak diperbarui. Periksa akun atau email yang digunakan.")
    }

    /** Verifikasi password lama di database sebelum menyimpan password baru. */
    suspend fun ubahPassword(
        email: String,
        passwordLama: String,
        passwordBaru: String,
    ): Result<PenggunaDto> = runCatching {
        require(email.isNotBlank()) { "Email akun tidak ditemukan" }
        require(passwordLama.isNotBlank()) { "Password lama wajib diisi" }
        require(passwordBaru.length >= 6) { "Password baru minimal 6 karakter" }
        SupabaseClient.api().ubahPassword(
            emailFilter = "eq.$email",
            passwordFilter = "eq.$passwordLama",
            body = UpdatePasswordRequest(passwordBaru),
        ).firstOrNull() ?: error("Password lama tidak sesuai atau akun tidak ditemukan")
    }

    // ----------------------------------------------------------- layanan
    suspend fun daftarLayanan(): Result<List<LayananDto>> = runCatching {
        SupabaseClient.api().daftarLayanan()
    }

    suspend fun tambahLayanan(layanan: LayananDto): Result<LayananDto> = runCatching {
        SupabaseClient.api().tambahLayanan(layanan).first()
    }

    suspend fun ubahLayanan(id: Long, layanan: LayananDto): Result<LayananDto> = runCatching {
        SupabaseClient.api().ubahLayanan("eq.$id", layanan).first()
    }

    suspend fun hapusLayanan(id: Long): Result<Unit> = runCatching {
        val respons = SupabaseClient.api().hapusLayanan("eq.$id")
        if (!respons.isSuccessful) error("Gagal menghapus layanan (${respons.code()})")
    }

    // ----------------------------------------------------------- pesanan
    suspend fun daftarPesanan(): Result<List<PesananDto>> = runCatching {
        SupabaseClient.api().daftarPesanan()
    }

    suspend fun daftarPesananPengguna(userId: String): Result<List<PesananDto>> = runCatching {
        require(userId.isNotBlank()) { "ID pengguna tidak valid" }
        SupabaseClient.api().daftarPesananPengguna("eq.$userId")
    }

    suspend fun tambahPesanan(pesanan: PesananDto): Result<PesananDto> = runCatching {
        require(!pesanan.userId.isNullOrBlank()) { "ID pengguna tidak boleh kosong" }
        require(pesanan.layananId != null && pesanan.layananId > 0L) { "ID layanan tidak valid" }
        require(pesanan.jumlah > 0) { "Jumlah pesanan harus lebih dari nol" }
        val hasil = SupabaseClient.api().tambahPesanan(pesanan).firstOrNull()
            ?: error("Supabase tidak mengembalikan data pesanan setelah INSERT")
        hasil
    }

    suspend fun ubahPesanan(id: Long, pesanan: PesananDto): Result<PesananDto> = runCatching {
        SupabaseClient.api().ubahPesanan("eq.$id", pesanan).first()
    }

    /** Hanya mengirim kolom status, kolom lain tidak ikut tertimpa. */
    suspend fun ubahStatusPesanan(id: Long, status: String): Result<PesananDto> = runCatching {
        SupabaseClient.api().patchPesanan("eq.$id", mapOf("status" to status)).first()
    }

    /** Menyalakan/mematikan sebuah layanan tanpa mengubah kolom lain. */
    suspend fun ubahLayananAktif(id: Long, aktif: Boolean): Result<LayananDto> = runCatching {
        SupabaseClient.api().patchLayanan("eq.$id", mapOf("aktif" to aktif)).first()
    }

    suspend fun hapusPesanan(id: Long): Result<Unit> = runCatching {
        val respons = SupabaseClient.api().hapusPesanan("eq.$id")
        if (!respons.isSuccessful) error("Gagal menghapus pesanan (${respons.code()})")
    }
}
