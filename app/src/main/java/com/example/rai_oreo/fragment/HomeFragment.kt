/**
 * Penerapan praktikum: Modul 7 (Fragment), Modul 10 (ListView saran pencarian), Modul 2 (event onClick).
 */
package com.example.rai_oreo.fragment

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import androidx.core.os.bundleOf
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.rai_oreo.MainActivity
import com.example.rai_oreo.R
import com.example.rai_oreo.adapter.ProdukAdapter
import com.example.rai_oreo.data.SimperRepository
import com.example.rai_oreo.data.ServiceImageLoader
import com.example.rai_oreo.data.Role
import com.example.rai_oreo.data.remote.PesananDto
import com.example.rai_oreo.data.remote.RemoteMapper
import com.example.rai_oreo.data.remote.RemoteRepository
import kotlinx.coroutines.launch
import com.example.rai_oreo.data.toRupiah
import com.example.rai_oreo.databinding.FragmentHomeBinding
import com.example.rai_oreo.util.Badge

class HomeFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, saved: Bundle?): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val user = SimperRepository.currentUser
        binding.tvNama.text = "${user?.nama?.substringBefore(" ") ?: "Pelanggan"}!"

        binding.ivNotif.setOnClickListener {
            findNavController().navigate(R.id.notifikasiFragment)
        }
        binding.ivScan.setOnClickListener {
            findNavController().navigate(R.id.action_tab_home_to_scanQrFragment)
        }
        binding.btnHero.setOnClickListener { (activity as? MainActivity)?.bukaTab(R.id.tab_katalog) }
        binding.btnPromo.setOnClickListener { (activity as? MainActivity)?.bukaTab(R.id.tab_katalog) }
        binding.tvLihatKatalog.setOnClickListener { (activity as? MainActivity)?.bukaTab(R.id.tab_katalog) }
        binding.tvLihatSemua.setOnClickListener { (activity as? MainActivity)?.bukaTab(R.id.tab_pesanan) }

        siapkanPencarian()
        siapkanPopuler()
    }

    override fun onResume() {
        super.onResume()
        tampilkanPesananAktif()
        muatPesananDariServer()
        val belumDibaca = SimperRepository.unreadNotifications
        binding.tvBadge.visibility = if (belumDibaca > 0) View.VISIBLE else View.GONE
        binding.tvBadge.text = belumDibaca.toString()
    }

    private fun siapkanPencarian() {
        val adapter = ArrayAdapter<String>(requireContext(), android.R.layout.simple_list_item_1, mutableListOf())
        binding.lvSaran.adapter = adapter

        binding.etCari.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, a: Int, b: Int, c: Int) = Unit
            override fun onTextChanged(s: CharSequence?, a: Int, b: Int, c: Int) = Unit
            override fun afterTextChanged(s: Editable?) {
                val kata = s?.toString().orEmpty().trim()
                val hasil = if (kata.isEmpty()) emptyList()
                else SimperRepository.services.filter { it.aktif && it.nama.contains(kata, true) }

                adapter.clear()
                adapter.addAll(hasil.map { "${it.nama} · mulai ${it.hargaMulai.toRupiah()}" })
                adapter.notifyDataSetChanged()
                binding.lvSaran.visibility = if (hasil.isEmpty()) View.GONE else View.VISIBLE

                binding.lvSaran.setOnItemClickListener { _, _, position, _ ->
                    val service = hasil.getOrNull(position) ?: return@setOnItemClickListener
                    binding.etCari.setText("")
                    binding.lvSaran.visibility = View.GONE
                    bukaDetail(service.id)
                }
            }
        })
    }

    private fun siapkanPopuler() {
        val populer = SimperRepository.services.filter { it.populer && it.aktif }
        binding.rvPopuler.layoutManager = LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false)
        binding.rvPopuler.adapter = ProdukAdapter(populer, horizontal = true) { bukaDetail(it.id) }
    }

    private fun muatPesananDariServer() {
        if (!RemoteRepository.siap()) return
        val user = SimperRepository.currentUser ?: return
        viewLifecycleOwner.lifecycleScope.launch {
            val hasil: Result<List<PesananDto>> = if (user.role == Role.PELANGGAN) {
                val userId = RemoteRepository.cariPengguna(user.email).getOrNull()?.id
                if (userId.isNullOrBlank()) {
                    Result.failure(IllegalStateException("ID akun tidak ditemukan di Supabase"))
                } else {
                    RemoteRepository.daftarPesananPengguna(userId)
                }
            } else {
                RemoteRepository.daftarPesanan()
            }
            hasil.onSuccess { daftar ->
                val mapped = RemoteMapper.keDaftarOrder(
                    daftar = daftar,
                    daftarLayanan = SimperRepository.services,
                    namaPelanggan = user.nama,
                )
                SimperRepository.gantiPesanan(mapped)
                if (_binding != null) tampilkanPesananAktif()
            }
        }
    }

    private fun tampilkanPesananAktif() {
        val aktif = SimperRepository.activeOrders.firstOrNull()

        if (aktif == null) {
            binding.cardAktif.visibility = View.GONE
            binding.cardKosong.visibility = View.VISIBLE
            return
        }

        binding.cardAktif.visibility = View.VISIBLE
        binding.cardKosong.visibility = View.GONE

        ServiceImageLoader.load(binding.ivAktifGambar, aktif.gambarUrl, aktif.gambar)
        binding.tvAktifNomor.text = aktif.nomor
        binding.tvAktifLayanan.text = "${aktif.serviceNama} ${aktif.ukuran}"
        Badge.status(binding.tvAktifStatus, aktif.status)
        Badge.progres(
            steps = listOf(binding.step1, binding.step2, binding.step3, binding.step4),
            lines = listOf(binding.line1, binding.line2, binding.line3),
            langkah = aktif.status.step.coerceAtLeast(0),
        )

        binding.cardAktif.setOnClickListener {
            findNavController().navigate(
                R.id.action_tab_home_to_detailPesananFragment,
                bundleOf("nomor" to aktif.nomor)
            )
        }
    }

    private fun bukaDetail(id: Int) {
        findNavController().navigate(
            R.id.action_tab_home_to_detailLayananFragment,
            bundleOf("serviceId" to id)
        )
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
