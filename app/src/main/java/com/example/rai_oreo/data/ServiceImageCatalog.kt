package com.example.rai_oreo.data

import com.example.rai_oreo.R

/**
 * Satu sumber pemetaan visual untuk gambar utama dan galeri setiap layanan.
 *
 * Setiap layanan yang didukung memiliki 3 gambar detail (close-up) selain cover,
 * sehingga ViewPager2 menyediakan 4 halaman dan dapat digeser minimal 3 kali.
 * Gambar detail berasal dari foto layanan yang sama; bukan portofolio terpisah.
 */
data class ServiceImageSet(
    val cover: Int,
    val examples: List<Int> = emptyList(),
)

object ServiceImageCatalog {

    fun forService(nama: String, kategori: String): ServiceImageSet {
        val key = normalize("$nama $kategori")

        return when {
            // Roll Banner harus diperiksa sebelum Banner karena nama mengandung kata yang sama.
            key.contains("roll banner") || key.contains("roll up") || key.contains("rollup") ->
                ServiceImageSet(
                    R.drawable.produk_rollbanner,
                    listOf(
                        R.drawable.galeri_rollbanner_1,
                        R.drawable.galeri_rollbanner_2,
                        R.drawable.galeri_rollbanner_3,
                    ),
                )

            key.contains("spanduk") ->
                ServiceImageSet(
                    R.drawable.produk_spanduk,
                    listOf(
                        R.drawable.galeri_spanduk_1,
                        R.drawable.galeri_spanduk_2,
                        R.drawable.galeri_spanduk_3,
                    ),
                )

            key.contains("banner") ->
                ServiceImageSet(
                    R.drawable.produk_banner,
                    listOf(
                        R.drawable.galeri_banner_1,
                        R.drawable.galeri_banner_2,
                        R.drawable.galeri_banner_3,
                    ),
                )

            key.contains("stiker") || key.contains("sticker") ->
                ServiceImageSet(
                    R.drawable.produk_stiker,
                    listOf(
                        R.drawable.galeri_stiker_1,
                        R.drawable.galeri_stiker_2,
                        R.drawable.galeri_stiker_3,
                    ),
                )

            key.contains("undangan") || key.contains("invitation") ->
                ServiceImageSet(
                    R.drawable.produk_undangan,
                    listOf(
                        R.drawable.galeri_undangan_1,
                        R.drawable.galeri_undangan_2,
                        R.drawable.galeri_undangan_3,
                    ),
                )

            key.contains("id card") || key.contains("idcard") ||
                key.contains("kartu identitas") || key.contains("kartu id") ->
                ServiceImageSet(
                    R.drawable.produk_idcard,
                    listOf(
                        R.drawable.galeri_idcard_1,
                        R.drawable.galeri_idcard_2,
                        R.drawable.galeri_idcard_3,
                    ),
                )

            key.contains("nota") || key.contains("invoice") || key.contains("ncr") ->
                ServiceImageSet(
                    R.drawable.produk_nota,
                    listOf(
                        R.drawable.galeri_nota_1,
                        R.drawable.galeri_nota_2,
                        R.drawable.galeri_nota_3,
                    ),
                )

            key.contains("kemasan") || key.contains("packaging") || key.contains("box produk") ->
                ServiceImageSet(
                    R.drawable.produk_kemasan,
                    listOf(
                        R.drawable.galeri_kemasan_1,
                        R.drawable.galeri_kemasan_2,
                        R.drawable.galeri_kemasan_3,
                    ),
                )

            key.contains("merchandise") || key.contains("merch") ->
                ServiceImageSet(
                    R.drawable.produk_merchandise,
                    listOf(
                        R.drawable.galeri_merchandise_1,
                        R.drawable.galeri_merchandise_2,
                        R.drawable.galeri_merchandise_3,
                    ),
                )

            key.contains("neon box") || key.contains("neonbox") || key.contains("lightbox") ->
                ServiceImageSet(
                    R.drawable.produk_neonbox,
                    listOf(
                        R.drawable.galeri_neonbox_1,
                        R.drawable.galeri_neonbox_2,
                        R.drawable.galeri_neonbox_3,
                    ),
                )

            key.contains("stempel") || key.contains("stamp") ->
                ServiceImageSet(
                    R.drawable.produk_stempel,
                    listOf(
                        R.drawable.galeri_stempel_1,
                        R.drawable.galeri_stempel_2,
                        R.drawable.galeri_stempel_3,
                    ),
                )

            key.contains("gantungan kunci") || key.contains("keychain") || key.contains("moc key") ->
                ServiceImageSet(
                    R.drawable.produk_gantungan,
                    listOf(
                        R.drawable.galeri_gantungan_1,
                        R.drawable.galeri_gantungan_2,
                        R.drawable.galeri_gantungan_3,
                    ),
                )

            // Fallback aman: jangan pinjam galeri kategori lain.
            else -> ServiceImageSet(R.drawable.produk_lainnya)
        }
    }

    private fun normalize(value: String): String = value
        .lowercase()
        .replace('_', ' ')
        .replace('-', ' ')
        .replace(Regex("\\s+"), " ")
        .trim()
}
