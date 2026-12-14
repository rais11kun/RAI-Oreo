/**
 * Penerapan praktikum: Modul 10 (RecyclerView + Spinner), Modul 5 (Option Menu bagikan).
 */
package com.example.rai_oreo.screen

import android.os.Bundle
import android.view.LayoutInflater
import android.view.MenuItem
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.rai_oreo.R
import com.example.rai_oreo.adapter.LaporanAdapter
import com.example.rai_oreo.data.OrderStatus
import com.example.rai_oreo.data.SimperRepository
import com.example.rai_oreo.data.toRupiah
import com.example.rai_oreo.databinding.ActivityLaporanBinding

class LaporanFragment : Fragment() {

    private var _binding: ActivityLaporanBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = ActivityLaporanBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.toolbar.setNavigationOnClickListener { findNavController().navigateUp() }
        binding.toolbar.setOnMenuItemClickListener { item: MenuItem ->
            if (item.itemId == R.id.menu_share) {
                bagikan()
                true
            } else {
                false
            }
        }

        binding.rvLaporan.layoutManager = LinearLayoutManager(requireContext())
        binding.spPeriode.onItemSelectedListener = object : android.widget.AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: android.widget.AdapterView<*>?, view: android.view.View?, position: Int, id: Long) {
                muat()
            }

            override fun onNothingSelected(parent: android.widget.AdapterView<*>?) = Unit
        }

        muat()
    }

    private fun muat() {
        val orders = SimperRepository.orders
        val selesai = orders.filter { it.status == OrderStatus.SELESAI }

        binding.tvTotalPendapatan.text = SimperRepository.revenueOf(orders).toRupiah()
        binding.tvJumlahTransaksi.text = selesai.size.toString()
        binding.rvLaporan.adapter = LaporanAdapter(orders.sortedByDescending { it.tanggal })
    }

    private fun bagikan() {
        val kirim = android.content.Intent(android.content.Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(
                android.content.Intent.EXTRA_TEXT,
                "Laporan SIMPER-NRA: pendapatan ${binding.tvTotalPendapatan.text} dari ${binding.tvJumlahTransaksi.text} transaksi selesai.",
            )
        }
        startActivity(android.content.Intent.createChooser(kirim, "Bagikan laporan"))
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
