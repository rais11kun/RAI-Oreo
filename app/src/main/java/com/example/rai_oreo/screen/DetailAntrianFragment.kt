/**
 * Penerapan praktikum: Modul 2 (Spinner), Modul 3 (argumen nomor pesanan).
 */
package com.example.rai_oreo.screen

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.rai_oreo.R
import com.example.rai_oreo.adapter.TimelineAdapter
import com.example.rai_oreo.data.OrderStatus
import com.example.rai_oreo.data.SimperRepository
import com.example.rai_oreo.data.remote.RemoteMapper
import com.example.rai_oreo.data.remote.RemoteRepository
import com.example.rai_oreo.databinding.ActivityDetailAntrianBinding
import com.example.rai_oreo.util.Badge
import kotlinx.coroutines.launch

class DetailAntrianFragment : Fragment() {

    private var _binding: ActivityDetailAntrianBinding? = null
    private val binding get() = _binding!!

    private var nomor = ""
    private var statusPilihan = OrderStatus.BARU

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = ActivityDetailAntrianBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        nomor = requireArguments().getString("nomor").orEmpty()
        binding.toolbar.setNavigationOnClickListener { findNavController().navigateUp() }

        binding.spStatus.adapter = ArrayAdapter(
            requireContext(),
            android.R.layout.simple_spinner_dropdown_item,
            resources.getStringArray(R.array.status_pesanan),
        )

        binding.spStatus.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                statusPilihan = OrderStatus.entries.getOrElse(position) { OrderStatus.BARU }
            }

            override fun onNothingSelected(parent: AdapterView<*>?) = Unit
        }

        binding.btnUpdate.setOnClickListener {
            SimperRepository.updateStatus(nomor, statusPilihan)
            // Modul 12: update status pesanan juga dikirim ke Supabase.
            val idRemote = RemoteMapper.idPesananRemote(nomor)
            if (RemoteRepository.siap() && idRemote != null) {
                viewLifecycleOwner.lifecycleScope.launch {
                    RemoteRepository.ubahStatusPesanan(idRemote, statusPilihan.name)
                }
            }
            Toast.makeText(requireContext(), "Status diubah menjadi ${statusPilihan.label}", Toast.LENGTH_SHORT).show()
            tampilkan()
        }
    }

    override fun onResume() {
        super.onResume()
        tampilkan()
    }

    private fun tampilkan() {
        val order = SimperRepository.orderByNumber(nomor) ?: return

        binding.tvNomor.text = order.nomor
        binding.tvPelanggan.text = order.pelanggan
        binding.tvTanggal.text = order.tanggal
        Badge.status(binding.tvStatus, order.status)

        binding.tvDetail.text = buildString {
            appendLine("Layanan: ${order.serviceNama}")
            appendLine("Ukuran: ${order.ukuran}")
            appendLine("Jumlah: ${order.jumlah} pcs")
            appendLine("Bahan: ${order.bahan}")
            append("Finishing: ${order.finishing}")
        }
        binding.tvCatatan.text = "Catatan: ${order.catatan.ifBlank { "-" }}"

        binding.rvTimeline.layoutManager = LinearLayoutManager(requireContext())
        binding.rvTimeline.adapter = TimelineAdapter(order.timeline)

        binding.spStatus.setSelection(order.status.ordinal.coerceIn(0, OrderStatus.entries.size - 1))
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
