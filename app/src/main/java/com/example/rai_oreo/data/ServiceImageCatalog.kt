package com.example.rai_oreo.data

import com.example.rai_oreo.R

/**
 * Pemetaan satu sumber untuk gambar utama dan contoh galeri setiap layanan.
 * Nama layanan diprioritaskan agar kategori umum seperti "Lainnya" tidak
 * membuat layanan Undangan/Nota/Kemasan memakai gambar kategori yang keliru.
 */
data class ServiceImageSet(
    val cover: Int,
    val examples: List<Int> = emptyList(),
)

object ServiceImageCatalog {

    fun forService(nama: String, kategori: String): ServiceImageSet {
        val key = normalize("$nama $kategori")

        return when {
            // Spesifik lebih dahulu: Roll Banner juga mengandung kata "banner".
            key.contains("roll banner") || key.contains("roll up") || key.contains("rollup") ->
                ServiceImageSet(R.drawable.produk_rollbanner)

            key.contains("spanduk") ->
                ServiceImageSet(R.drawable.produk_spanduk)

            key.contains("banner") ->
                ServiceImageSet(
                    cover = R.drawable.produk_banner,
                    examples = listOf(R.drawable.galeri_banner_1),
                )

            key.contains("stiker") || key.contains("sticker") ->
                ServiceImageSet(R.drawable.produk_stiker)

            key.contains("undangan") || key.contains("invitation") ->
                ServiceImageSet(R.drawable.produk_undangan)

            key.contains("id card") || key.contains("idcard") ||
                key.contains("kartu identitas") || key.contains("kartu id") ->
                ServiceImageSet(R.drawable.produk_idcard)

            key.contains("nota") || key.contains("invoice") || key.contains("ncr") ->
                ServiceImageSet(R.drawable.produk_nota)

            key.contains("kemasan") || key.contains("packaging") || key.contains("box produk") ->
                ServiceImageSet(R.drawable.produk_kemasan)

            key.contains("merchandise") || key.contains("merch") ->
                ServiceImageSet(R.drawable.produk_merchandise)

            key.contains("neon box") || key.contains("neonbox") || key.contains("lightbox") ->
                ServiceImageSet(R.drawable.produk_neonbox)

            key.contains("stempel") || key.contains("stamp") ->
                ServiceImageSet(R.drawable.produk_stempel)

            key.contains("gantungan kunci") || key.contains("keychain") || key.contains("moc key") ->
                ServiceImageSet(R.drawable.produk_gantungan)

            // Fallback aman untuk layanan baru yang belum memiliki aset khusus.
            // Galeri tambahan tetap kosong agar tidak menampilkan produk kategori lain.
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
