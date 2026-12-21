/**
 * Penerapan praktikum: Modul 12 - pemetaan data REST (DTO) ke model yang sudah dipakai UI.
 * Dengan mapper ini, layar tidak perlu diubah: data Supabase diubah menjadi Service/Order
 * lalu dimasukkan ke SimperRepository sebagai cache lokal.
 */
package com.example.rai_oreo.data.remote

import com.example.rai_oreo.R
import com.example.rai_oreo.data.Order
import com.example.rai_oreo.data.OrderEvent
import com.example.rai_oreo.data.OrderStatus
import com.example.rai_oreo.data.Service
import com.example.rai_oreo.data.ServiceImageCatalog
import com.example.rai_oreo.data.User
import com.example.rai_oreo.data.Role

object RemoteMapper {

    /** id lokal (Service.id) -> id asli di tabel layanan. */
    private val idLayanan = mutableMapOf<Int, Long>()

    /** nomor pesanan (#ORD...) -> id asli di tabel pesanan. */
    private val idPesanan = mutableMapOf<String, Long>()

    fun idLayananRemote(idLokal: Int): Long? = idLayanan[idLokal]

    fun idPesananRemote(nomor: String): Long? = idPesanan[nomor]

    /** Dicatat saat pesanan baru dibuat di Supabase agar langsung bisa diubah/dihapus. */
    fun catatPesanan(nomor: String?, id: Long?) {
        if (!nomor.isNullOrBlank() && id != null) idPesanan[nomor] = id
    }


    /** Mengubah profil Supabase menjadi model pengguna yang dipakai seluruh UI. */
    fun keUser(dto: PenggunaDto): User {
        val role = when (dto.role?.lowercase()) {
            "karyawan" -> Role.KARYAWAN
            "pemilik" -> Role.PEMILIK
            else -> Role.PELANGGAN
        }
        return User(
            id = dto.id?.hashCode() ?: dto.email.hashCode(),
            nama = dto.nama,
            email = dto.email,
            telepon = dto.telepon.orEmpty(),
            role = role,
        )
    }

    // Kategori kanonis disamakan dengan SimperRepository.mockServices() pada proyek utama.
    private fun kategoriUtama(nama: String, kategoriRemote: String): String {
        val kunci = nama.trim().lowercase().replace(Regex("[^a-z0-9]"), "")
        return when (kunci) {
            "banner", "rollbanner" -> "Banner"
            "spanduk" -> "Spanduk"
            "stiker" -> "Stiker"
            "idcard" -> "ID Card"
            "undangan", "nota", "kemasancustom", "merchandise",
            "neonbox", "stempel", "gantungankunci" -> "Lainnya"
            else -> kategoriRemote.trim().ifBlank { "Lainnya" }
        }
    }

    // --------------------------------------------------------------- layanan
    fun keService(dto: LayananDto): Service {
        val images = ServiceImageCatalog.forService(dto.nama, dto.kategori)
        return Service(
            id = (dto.id ?: 0L).toInt(),
            nama = dto.nama,
            // Pertahankan pengelompokan kategori yang dipakai mockServices() pada proyek utama.
            // Nilai kategori lama di database (mis. "Cetak") tidak boleh membuat chip kosong.
            kategori = kategoriUtama(dto.nama, dto.kategori),
            hargaMulai = dto.hargaMulai,
            satuan = dto.satuan,
            deskripsi = dto.deskripsi.orEmpty(),
            rating = 4.8,
            jumlahPesanan = 0,
            estimasi = dto.estimasi.orEmpty().ifBlank { "1 - 2 hari" },
            bahan = dto.bahan.orEmpty().ifEmpty { listOf("Flexi 440 gr") },
            finishing = dto.finishing.orEmpty().ifEmpty { listOf("Mata Ayam") },
            gambar = images.cover,
            contoh = images.examples,
            // Pertahankan sorotan layanan yang memang sudah ditandai pada UI awal.
            populer = dto.nama in setOf("Banner", "Spanduk", "Stiker", "Undangan"),
            aktif = dto.aktif,
            gambarUrl = dto.gambarUrl?.takeIf { it.isNotBlank() },
        )
    }

    fun keDaftarService(daftar: List<LayananDto>): List<Service> {
        idLayanan.clear()
        return daftar.map { dto ->
            val service = keService(dto)
            dto.id?.let { idLayanan[service.id] = it }
            service
        }
    }

    fun dtoBaru(
        nama: String,
        kategori: String,
        harga: Int,
        satuan: String,
        deskripsi: String,
        gambarUrl: String? = null,
    ): LayananDto = LayananDto(
        nama = nama,
        kategori = kategori,
        hargaMulai = harga,
        satuan = satuan,
        deskripsi = deskripsi,
        gambarUrl = gambarUrl,
    )

    fun dtoUbah(
        idLokal: Int,
        nama: String,
        kategori: String,
        harga: Int,
        satuan: String,
        deskripsi: String,
        gambarUrl: String? = null,
        aktif: Boolean = true,
    ): LayananDto = LayananDto(
        id = idLayananRemote(idLokal),
        nama = nama,
        kategori = kategori,
        hargaMulai = harga,
        satuan = satuan,
        deskripsi = deskripsi,
        gambarUrl = gambarUrl,
        aktif = aktif,
    )

    // --------------------------------------------------------------- pesanan
    fun keOrder(dto: PesananDto, daftarLayanan: List<Service>, namaPelanggan: String): Order {
        val layanan = daftarLayanan.firstOrNull { it.id == (dto.layananId ?: 0L).toInt() }
        val status = OrderStatus.entries.firstOrNull { it.name == dto.status } ?: OrderStatus.BARU
        val tanggal = tanggalIndo(dto.tanggal ?: dto.createdAt?.take(10))

        return Order(
            nomor = dto.nomor.orEmpty(),
            serviceId = (dto.layananId ?: 0L).toInt(),
            serviceNama = layanan?.nama ?: "Layanan",
            gambar = layanan?.gambar ?: R.drawable.produk_lainnya,
            ukuran = dto.ukuran.orEmpty().ifBlank { "-" },
            jumlah = dto.jumlah,
            bahan = dto.bahan.orEmpty().ifBlank { "-" },
            finishing = dto.finishing.orEmpty().ifBlank { "-" },
            catatan = dto.catatan.orEmpty(),
            total = dto.total,
            tanggal = tanggal,
            status = status,
            pelanggan = namaPelanggan,
            desainNama = dto.desainNama.orEmpty(),
            desainUkuran = dto.desainUkuran.orEmpty(),
            timeline = timeline(status, tanggal),
            gambarUrl = layanan?.gambarUrl,
        )
    }

    fun keDaftarOrder(
        daftar: List<PesananDto>,
        daftarLayanan: List<Service>,
        namaPelanggan: String,
    ): List<Order> {
        idPesanan.clear()
        return daftar.map { dto ->
            val order = keOrder(dto, daftarLayanan, namaPelanggan)
            dto.id?.let { idPesanan[order.nomor] = it }
            order
        }
    }

    // ------------------------------------------------------------------ util
    private fun timeline(status: OrderStatus, tanggal: String): List<OrderEvent> {
        val langkah = status.step
        return listOf(
            OrderEvent("Pesanan Masuk", tanggal, "Pesanan berhasil dibuat", langkah >= 0),
            OrderEvent("Sedang Design", if (langkah >= 1) tanggal else "-", "Menunggu tim desain", langkah >= 1),
            OrderEvent("Dalam Produksi", if (langkah >= 2) tanggal else "-", "Menunggu proses produksi", langkah >= 2),
            OrderEvent("Pesanan Selesai", if (langkah >= 3) tanggal else "-", "Pesanan siap diambil", langkah >= 3),
        )
    }

    /** "2026-09-12" -> "12 Sep 2026" (tanpa java.time agar aman di minSdk 24). */
    private fun tanggalIndo(iso: String?): String {
        if (iso.isNullOrBlank()) return "-"
        val bersih = iso.take(10)
        val bagian = bersih.split("-")
        if (bagian.size != 3) return bersih
        val bulan = listOf(
            "Jan", "Feb", "Mar", "Apr", "Mei", "Jun",
            "Jul", "Agu", "Sep", "Okt", "Nov", "Des",
        )
        val b = bagian[1].toIntOrNull() ?: return bersih
        val hari = bagian[2].trimStart('0').ifBlank { "0" }
        return "$hari ${bulan.getOrElse(b - 1) { bagian[1] }} ${bagian[0]}"
    }

}
