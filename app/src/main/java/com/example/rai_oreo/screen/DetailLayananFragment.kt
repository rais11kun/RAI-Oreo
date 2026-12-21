/**
 * Penerapan praktikum: Modul 11 (galeri ViewPager2 + indikator titik), Modul 3 (argumen),
 * Modul 5 (Option Menu), Modul 4 (MaterialCardView spesifikasi).
 */
package com.example.rai_oreo.screen

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.MenuItem
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import androidx.core.content.ContextCompat
import androidx.core.os.bundleOf
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import androidx.viewpager2.widget.ViewPager2
import com.example.rai_oreo.R
import com.example.rai_oreo.adapter.ContohAdapter
import com.example.rai_oreo.adapter.GaleriAdapter
import com.example.rai_oreo.data.OrderDraft
import com.example.rai_oreo.data.SimperRepository
import com.example.rai_oreo.data.toRupiah
import com.example.rai_oreo.databinding.ActivityDetailLayananBinding

class DetailLayananFragment : Fragment() {

    private var _binding: ActivityDetailLayananBinding? = null
    private val binding get() = _binding!!

    private var serviceId = 1
    private var jumlahGaleri = 0
    private val titik = mutableListOf<View>()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = ActivityDetailLayananBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        serviceId = requireArguments().getInt("serviceId", 1)
        val service = SimperRepository.serviceById(serviceId)
        if (service == null) {
            findNavController().navigateUp()
            return
        }

        binding.toolbar.setNavigationOnClickListener { findNavController().navigateUp() }
        binding.toolbar.setOnMenuItemClickListener { item: MenuItem ->
            when (item.itemId) {
                R.id.menu_share -> {
                    val kirim = Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(
                            Intent.EXTRA_TEXT,
                            "${service.nama} di SIMPER-NRA mulai ${service.hargaMulai.toRupiah()}"
                        )
                    }
                    startActivity(Intent.createChooser(kirim, "Bagikan layanan"))
                    true
                }
                R.id.menu_help -> {
                    findNavController().navigate(R.id.action_detailLayananFragment_to_bantuanFragment)
                    true
                }
                else -> false
            }
        }

        binding.tvNama.text = service.nama
        binding.tvKategori.text = service.kategori
        binding.tvPopuler.visibility = if (service.populer) View.VISIBLE else View.GONE
        binding.tvRating.text = service.rating.toString()
        binding.tvJumlahPesanan.text = "(${service.jumlahPesanan}+ pesanan)"
        binding.tvDeskripsi.text = service.deskripsi
        binding.tvHarga.text = service.hargaMulai.toRupiah()
        binding.tvSatuan.text = "/ ${service.satuan}"
        binding.tvEstimasi.text = service.estimasi
        binding.tvBahanUtama.text = service.bahan.joinToString(", ")
        binding.tvFinishingList.text = service.finishing.joinToString(" · ")
        binding.tvSpesifikasi.text = buildString {
            appendLine("Bahan: ${service.bahan.joinToString(", ")}")
            appendLine("Finishing: ${service.finishing.joinToString(", ")}")
            append("Pengerjaan: ${service.estimasi} setelah desain disetujui")
        }

        // Cover dan contoh adalah data terpisah. Hilangkan duplikasi bila sumber remote
        // masih mengirim gambar cover di daftar contoh.
        val contohUnik = service.contoh
            .filter { it != service.gambar }
            .distinct()
        val galeri = (listOf(service.gambar) + contohUnik).distinct()
        siapkanGaleri(galeri, service.gambarUrl)

        val adaContoh = contohUnik.isNotEmpty()
        binding.llContohHeader.visibility = if (adaContoh) View.VISIBLE else View.GONE
        binding.rvContoh.visibility = if (adaContoh) View.VISIBLE else View.GONE
        binding.tvLihatSemua.visibility = View.GONE
        binding.rvContoh.adapter = ContohAdapter(contohUnik)

        perbaruiFavorit()
        binding.ivFavorit.setOnClickListener {
            SimperRepository.toggleFavorite(service.id)
            perbaruiFavorit()
        }

        binding.btnPesan.setOnClickListener {
            OrderDraft.mulai(service)
            findNavController().navigate(
                R.id.action_detailLayananFragment_to_formPemesananFragment,
                bundleOf("serviceId" to service.id)
            )
        }
    }

    /** Galeri foto layanan memakai ViewPager2 + deretan titik indikator. */
    private fun siapkanGaleri(gambar: List<Int>, coverUrl: String?) {
        val gambarUnik = gambar.distinct()
        jumlahGaleri = gambarUnik.size
        binding.pagerGaleri.adapter = GaleriAdapter(gambarUnik, coverUrl)
        binding.indikatorGaleri.visibility =
            if (jumlahGaleri > 1) View.VISIBLE else View.GONE

        binding.indikatorGaleri.removeAllViews()
        titik.clear()
        val density = resources.displayMetrics.density
        val ukuranAktif = (9 * density).toInt()
        val ukuranPasif = (7 * density).toInt()
        val jarak = (3 * density).toInt()

        repeat(jumlahGaleri) {
            val dot = View(requireContext())
            val lp = LinearLayout.LayoutParams(ukuranPasif, ukuranPasif)
            lp.marginStart = jarak
            lp.marginEnd = jarak
            dot.layoutParams = lp
            dot.setBackgroundResource(R.drawable.bg_dot_inactive)
            binding.indikatorGaleri.addView(dot)
            titik.add(dot)
        }
        tandaiTitik(0, ukuranAktif, ukuranPasif)

        binding.pagerGaleri.registerOnPageChangeCallback(
            object : ViewPager2.OnPageChangeCallback() {
                override fun onPageSelected(position: Int) {
                    tandaiTitik(position, ukuranAktif, ukuranPasif)
                }
            }
        )
    }

    private fun tandaiTitik(aktif: Int, ukuranAktif: Int, ukuranPasif: Int) {
        titik.forEachIndexed { index, dot ->
            val lp = dot.layoutParams as LinearLayout.LayoutParams
            val ukuran = if (index == aktif) ukuranAktif else ukuranPasif
            lp.width = ukuran
            lp.height = ukuran
            dot.layoutParams = lp
            dot.setBackgroundResource(
                if (index == aktif) R.drawable.bg_dot_active else R.drawable.bg_dot_inactive
            )
        }
    }

    private fun perbaruiFavorit() {
        val favorit = SimperRepository.favorites.contains(serviceId)
        binding.iconFavorit.setImageResource(
            if (favorit) R.drawable.ic_heart else R.drawable.ic_heart_outline
        )
        binding.iconFavorit.imageTintList = ContextCompat.getColorStateList(
            requireContext(),
            if (favorit) R.color.red else R.color.muted,
        )
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
