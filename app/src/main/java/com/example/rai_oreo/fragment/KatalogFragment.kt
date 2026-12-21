/**
 * Katalog menggunakan pola utama aplikasi: satu daftar Service bersama dan
 * adapter RecyclerView seperti implementasi proyek utama.
 * Data Supabase disinkronkan satu kali per proses, bukan setiap kali pengguna
 * kembali dari halaman detail. Ini mencegah refresh jaringan mereset posisi grid.
 */
package com.example.rai_oreo.fragment

import android.os.Bundle
import android.os.Parcelable
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.AdapterView
import android.widget.ArrayAdapter
import androidx.core.content.ContextCompat
import androidx.core.os.bundleOf
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.GridLayoutManager
import com.google.android.material.chip.Chip
import com.google.android.material.chip.ChipGroup
import com.example.rai_oreo.R
import com.example.rai_oreo.adapter.ProdukAdapter
import com.example.rai_oreo.data.Service
import com.example.rai_oreo.data.SimperRepository
import com.example.rai_oreo.data.remote.RemoteMapper
import com.example.rai_oreo.data.remote.RemoteRepository
import kotlinx.coroutines.launch
import com.example.rai_oreo.databinding.FragmentKatalogBinding

class KatalogFragment : Fragment() {

    private var _binding: FragmentKatalogBinding? = null
    private val binding get() = _binding!!

    private var kategori = "Semua"
    private var kataKunci = ""
    private var urutan = 0
    private var savedRecyclerState: Parcelable? = null

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentKatalogBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        savedInstanceState?.let { state ->
            kategori = state.getString(STATE_CATEGORY, kategori)
            kataKunci = state.getString(STATE_QUERY, kataKunci)
            urutan = state.getInt(STATE_SORT, urutan)
            if (savedRecyclerState == null) restoreRecyclerStateFromBundle(state)
        }

        binding.rvProduk.layoutManager = GridLayoutManager(requireContext(), 2)
        binding.etCariKatalog.setText(kataKunci)
        binding.etCariKatalog.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) = Unit
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) = Unit
            override fun afterTextChanged(s: Editable?) {
                val query = s?.toString().orEmpty()
                if (kataKunci != query) {
                    kataKunci = query
                    tampilkan()
                }
            }
        })

        binding.spUrut.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, v: View?, position: Int, id: Long) {
                if (urutan != position) {
                    urutan = position
                    tampilkan()
                }
            }
            override fun onNothingSelected(parent: AdapterView<*>?) = Unit
        }
        binding.spUrut.adapter = ArrayAdapter(
            requireContext(),
            android.R.layout.simple_spinner_dropdown_item,
            resources.getStringArray(R.array.urutan_katalog),
        )
        binding.spUrut.setSelection(urutan, false)

        siapkanChip()
        tampilkan()
        pulihkanPosisiGrid()
        muatLayananRemoteSekali()
    }

    override fun onResume() {
        super.onResume()
        if (_binding != null) muatLayananRemoteSekali()
    }

    private fun muatLayananRemoteSekali() {
        if (!RemoteRepository.siap() || remoteLayananSudahDimuat || remoteLayananSedangDimuat) return
        remoteLayananSedangDimuat = true

        viewLifecycleOwner.lifecycleScope.launch {
            try {
                RemoteRepository.daftarLayanan().onSuccess { daftar ->
                    val services = RemoteMapper.keDaftarService(daftar)
                    if (services.isNotEmpty() && isAdded && _binding != null) {
                        // Simpan posisi yang sedang dilihat sebelum data remote mengganti cache lokal.
                        val posisiSebelumRefresh = binding.rvProduk.layoutManager?.onSaveInstanceState()
                        SimperRepository.gantiLayanan(services)
                        remoteLayananSudahDimuat = true
                        siapkanChipUlang()
                        tampilkan()
                        posisiSebelumRefresh?.let { state ->
                            binding.rvProduk.post {
                                _binding?.rvProduk?.layoutManager?.onRestoreInstanceState(state)
                            }
                        }
                    }
                }
            } finally {
                remoteLayananSedangDimuat = false
            }
        }
    }

    private fun siapkanChipUlang() {
        binding.chipKategori.removeAllViews()
        siapkanChip()
    }

    private fun siapkanChip() {
        // Sama seperti proyek utama, kategori berasal dari Service yang ditampilkan.
        // Layanan nonaktif tidak boleh membuat chip tanpa hasil.
        val kategoriAktif = SimperRepository.services
            .asSequence()
            .filter { it.aktif }
            .map { it.kategori.trim() }
            .filter { it.isNotBlank() }
            .distinctBy { it.lowercase() }
            .sortedBy { it.lowercase() }
            .toList()
        val kategoriTersedia = listOf("Semua") + kategoriAktif

        if (kategori != "Semua" && kategoriTersedia.none { it.equals(kategori, ignoreCase = true) }) {
            kategori = "Semua"
        }

        val chips = mutableListOf<Chip>()
        kategoriTersedia.forEach { nama ->
            val chip = layoutInflater.inflate(R.layout.view_chip, binding.chipKategori, false) as Chip
            chip.id = View.generateViewId()
            chip.text = nama
            chip.isChecked = nama.equals(kategori, ignoreCase = true)
            chip.isChipIconVisible = false
            chip.chipBackgroundColor = ContextCompat.getColorStateList(requireContext(), R.color.chip_bg_selector)
            chip.setTextColor(ContextCompat.getColorStateList(requireContext(), R.color.chip_text))
            chip.setOnCheckedChangeListener { _, checked ->
                if (checked && kategori != nama) {
                    kategori = nama
                    tampilkan()
                }
            }
            chips += chip
            binding.chipKategori.addView(chip)
        }

        binding.chipKategori.setOnCheckedStateChangeListener { group: ChipGroup, _: MutableList<Int> ->
            if (group.checkedChipIds.isEmpty()) chips.firstOrNull()?.isChecked = true
        }
    }

    private fun tampilkan() {
        binding.tvSubJudul.text = "${SimperRepository.services.count { it.aktif }} layanan cetak New Reklame Advertising"
        val hasil = SimperRepository.services
            .filter { it.aktif }
            .filter { kategori == "Semua" || it.kategori.trim().equals(kategori.trim(), ignoreCase = true) }
            .filter { kataKunci.isBlank() || it.nama.contains(kataKunci, ignoreCase = true) }
            .let { daftar ->
                when (urutan) {
                    1 -> daftar.sortedBy { it.hargaMulai }
                    2 -> daftar.sortedByDescending { it.hargaMulai }
                    3 -> daftar.sortedBy { it.nama }
                    else -> daftar.sortedByDescending { it.jumlahPesanan }
                }
            }

        // Perilaku tampilan mengikuti proyek utama: adapter dibuat dari hasil filter.
        // Saat kembali dari detail, state RecyclerView dipulihkan setelah adapter terpasang.
        binding.rvProduk.adapter = ProdukAdapter(hasil) { bukaDetail(it) }
        binding.tvJumlah.text = "${hasil.size} layanan"
        binding.emptyKatalog.visibility = if (hasil.isEmpty()) View.VISIBLE else View.GONE
        binding.rvProduk.visibility = if (hasil.isEmpty()) View.GONE else View.VISIBLE
    }


    @Suppress("DEPRECATION")
    private fun restoreRecyclerStateFromBundle(state: Bundle) {
        savedRecyclerState = state.getParcelable(STATE_RECYCLER)
    }

    private fun pulihkanPosisiGrid() {
        val state = savedRecyclerState ?: return
        val recycler = binding.rvProduk
        recycler.post {
            if (_binding != null) {
                recycler.layoutManager?.onRestoreInstanceState(state)
                savedRecyclerState = null
            }
        }
    }

    private fun bukaDetail(service: Service) {
        findNavController().navigate(
            R.id.action_tab_katalog_to_detailLayananFragment,
            bundleOf("serviceId" to service.id)
        )
    }

    override fun onSaveInstanceState(outState: Bundle) {
        _binding?.rvProduk?.layoutManager?.onSaveInstanceState()?.let { savedRecyclerState = it }
        outState.putString(STATE_CATEGORY, kategori)
        outState.putString(STATE_QUERY, kataKunci)
        outState.putInt(STATE_SORT, urutan)
        outState.putParcelable(STATE_RECYCLER, savedRecyclerState)
        super.onSaveInstanceState(outState)
    }

    override fun onDestroyView() {
        _binding?.rvProduk?.layoutManager?.onSaveInstanceState()?.let { savedRecyclerState = it }
        super.onDestroyView()
        _binding = null
    }

    companion object {
        private const val STATE_CATEGORY = "katalog.category"
        private const val STATE_QUERY = "katalog.query"
        private const val STATE_SORT = "katalog.sort"
        private const val STATE_RECYCLER = "katalog.recycler.state"

        // Sinkronisasi satu kali, kecuali form pengelolaan menandai katalog berubah.
        @Volatile private var remoteLayananSudahDimuat = false
        @Volatile private var remoteLayananSedangDimuat = false

        fun tandaiPerluRefresh() {
            remoteLayananSudahDimuat = false
        }
    }
}
