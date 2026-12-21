/**
 * Penerapan praktikum: Modul 3 (argumen nomor), Modul 4 (MaterialCardView), Modul 5 (Option Menu).
 */
package com.example.rai_oreo.screen

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.MenuItem
import android.view.View
import android.view.ViewGroup
import androidx.core.os.bundleOf
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.example.rai_oreo.R
import com.example.rai_oreo.adapter.TimelineAdapter
import com.example.rai_oreo.data.OrderStatus
import com.example.rai_oreo.data.SimperRepository
import com.example.rai_oreo.data.ServiceImageLoader
import com.example.rai_oreo.data.remote.RemoteMapper
import com.example.rai_oreo.data.remote.RemoteRepository
import com.example.rai_oreo.data.toRupiah
import com.example.rai_oreo.databinding.ActivityDetailPesananBinding
import com.example.rai_oreo.util.Badge
import kotlinx.coroutines.launch

class DetailPesananFragment : Fragment() {

    private var _binding: ActivityDetailPesananBinding? = null
    private val binding get() = _binding!!

    private var nomor = ""

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = ActivityDetailPesananBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        nomor = requireArguments().getString("nomor").orEmpty()
        binding.toolbar.setNavigationOnClickListener { findNavController().navigateUp() }
        binding.toolbar.setOnMenuItemClickListener { item: MenuItem ->
            when (item.itemId) {
                R.id.menu_share -> {
                    val kirim = Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(Intent.EXTRA_TEXT, "Pesanan $nomor di SIMPER-NRA")
                    }
                    startActivity(Intent.createChooser(kirim, "Bagikan pesanan"))
                    true
                }
                R.id.menu_help -> {
                    findNavController().navigate(R.id.action_detailPesananFragment_to_bantuanFragment)
                    true
                }
                else -> false
            }
        }
    }

    override fun onResume() {
        super.onResume()
        tampilkan()
    }

    private fun tampilkan() {
        val order = SimperRepository.orderByNumber(nomor)
        if (order == null) {
            findNavController().navigateUp()
            return
        }

        binding.tvNomor.text = order.nomor
        binding.tvTanggal.text = "Dibuat ${order.tanggal}"
        Badge.status(binding.tvStatus, order.status)
        Badge.progres(
            steps = listOf(binding.step1, binding.step2, binding.step3, binding.step4),
            lines = listOf(binding.line1, binding.line2, binding.line3),
            langkah = order.status.step.coerceAtLeast(0),
        )

        ServiceImageLoader.load(binding.ivGambar, order.gambarUrl, order.gambar)

        binding.tvDetail.text = buildString {
            appendLine("Layanan: ${order.serviceNama}")
            appendLine("Ukuran: ${order.ukuran}")
            appendLine("Jumlah: ${order.jumlah} pcs")
            appendLine("Bahan: ${order.bahan}")
            append("Finishing: ${order.finishing}")
        }
        binding.tvCatatan.text = "Catatan: ${order.catatan.ifBlank { "-" }}"

        binding.tvDesainNama.text = order.desainNama.ifBlank { "belum ada file" }
        binding.tvDesainUkuran.text = order.desainUkuran.ifBlank { "-" }
        binding.cardDesain.visibility = View.VISIBLE

        binding.tvTotal.text = order.total.toRupiah()

        binding.rvTimeline.layoutManager = LinearLayoutManager(requireContext())
        binding.rvTimeline.adapter = TimelineAdapter(order.timeline)

        val aktif = order.status.isActive
        binding.btnBatal.visibility = if (aktif) View.VISIBLE else View.GONE
        binding.btnBatal.setOnClickListener {
            MaterialAlertDialogBuilder(requireContext())
                .setTitle("Batalkan pesanan?")
                .setMessage("Pesanan yang dibatalkan tidak dapat dikembalikan.")
                .setNegativeButton("Tidak", null)
                .setPositiveButton("Batalkan") { _, _ ->
                    SimperRepository.updateStatus(order.nomor, OrderStatus.DIBATALKAN)
                    // Modul 12: sinkronkan perubahan status ke tabel pesanan.
                    val idRemote = RemoteMapper.idPesananRemote(order.nomor)
                    if (RemoteRepository.siap() && idRemote != null) {
                        viewLifecycleOwner.lifecycleScope.launch {
                            RemoteRepository.ubahStatusPesanan(idRemote, OrderStatus.DIBATALKAN.name)
                        }
                    }
                    tampilkan()
                }
                .show()
        }
        binding.btnPesanLagi.setOnClickListener {
            findNavController().navigate(
                R.id.action_detailPesananFragment_to_formPemesananFragment,
                bundleOf("serviceId" to order.serviceId)
            )
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
