/*
 * Penerapan praktikum:
 * Modul 2  : AutoCompleteTextView
 * Modul 3  : Intent data layanan
 * Modul 12 : Create & Update layanan ke Supabase + upload gambar layanan
 */
package com.example.rai_oreo.screen

import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.example.rai_oreo.R
import com.example.rai_oreo.data.ServiceImageLoader
import com.example.rai_oreo.data.SimperRepository
import com.example.rai_oreo.data.remote.LayananImageStorage
import com.example.rai_oreo.data.remote.RemoteMapper
import com.example.rai_oreo.data.remote.RemoteRepository
import com.example.rai_oreo.databinding.ActivityFormLayananBinding
import com.example.rai_oreo.fragment.KatalogFragment
import kotlinx.coroutines.launch

class FormLayananFragment : Fragment() {

    private var _binding: ActivityFormLayananBinding? = null
    private val binding get() = _binding!!
    private var selectedImageUri: Uri? = null

    private val imagePicker = registerForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null && _binding != null) {
            selectedImageUri = uri
            binding.ivGambarLayanan.setImageURI(uri)
            binding.tvNamaGambar.text = "Gambar baru dipilih"
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = ActivityFormLayananBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.toolbar.setNavigationOnClickListener { findNavController().navigateUp() }

        val kategoriAdapter = ArrayAdapter(
            requireContext(),
            android.R.layout.simple_dropdown_item_1line,
            resources.getStringArray(R.array.kategori_layanan)
        )
        binding.etKategori.apply {
            setAdapter(kategoriAdapter)
            threshold = 0
            setOnClickListener { showDropDown() }
            setOnFocusChangeListener { _, hasFocus -> if (hasFocus) post { showDropDown() } }
        }

        val serviceId = arguments?.getInt("serviceId", 0) ?: 0
        val existing = if (serviceId != 0) SimperRepository.serviceById(serviceId) else null

        if (existing != null) {
            binding.toolbar.title = "Ubah Layanan"
            binding.etNama.setText(existing.nama)
            binding.etKategori.setText(existing.kategori, false)
            binding.etHarga.setText(existing.hargaMulai.toString())
            binding.etSatuan.setText(existing.satuan)
            binding.etDeskripsi.setText(existing.deskripsi)
            ServiceImageLoader.load(binding.ivGambarLayanan, existing.gambarUrl, existing.gambar)
            binding.tvNamaGambar.text = if (existing.gambarUrl.isNullOrBlank()) {
                "Menggunakan gambar bawaan aplikasi"
            } else {
                "Gambar layanan tersimpan"
            }
        }

        binding.btnPilihGambar.setOnClickListener { imagePicker.launch("image/*") }

        binding.btnSimpan.setOnClickListener {
            val nama = binding.etNama.text?.toString().orEmpty().trim()
            val kategori = binding.etKategori.text?.toString().orEmpty().trim().ifBlank { "Lainnya" }
            val harga = binding.etHarga.text?.toString().orEmpty().toIntOrNull() ?: 0
            val satuan = binding.etSatuan.text?.toString().orEmpty().trim().ifBlank { "pcs" }
            val deskripsi = binding.etDeskripsi.text?.toString().orEmpty().trim()

            binding.tilNama.error = null
            binding.tilHarga.error = null
            if (nama.isEmpty()) {
                binding.tilNama.error = "Nama layanan wajib diisi"
                return@setOnClickListener
            }
            if (harga <= 0) {
                binding.tilHarga.error = "Harga harus lebih dari 0"
                return@setOnClickListener
            }

            if (!RemoteRepository.siap()) {
                if (selectedImageUri != null) {
                    Toast.makeText(requireContext(), "Upload gambar memerlukan konfigurasi Supabase", Toast.LENGTH_LONG).show()
                    return@setOnClickListener
                }
                simpanLokal(existing, nama, kategori, harga, satuan, deskripsi)
                return@setOnClickListener
            }

            binding.btnSimpan.isEnabled = false
            binding.btnPilihGambar.isEnabled = false
            binding.btnSimpan.text = if (selectedImageUri != null) "Mengunggah gambar..." else "Menyimpan..."

            viewLifecycleOwner.lifecycleScope.launch {
                try {
                    val gambarUrl = if (selectedImageUri != null) {
                        LayananImageStorage.upload(requireContext(), selectedImageUri!!).getOrThrow()
                    } else {
                        existing?.gambarUrl
                    }

                    val idRemote = existing?.let { RemoteMapper.idLayananRemote(it.id) }
                    val hasil = if (idRemote == null) {
                        RemoteRepository.tambahLayanan(
                            RemoteMapper.dtoBaru(nama, kategori, harga, satuan, deskripsi, gambarUrl)
                        )
                    } else {
                        RemoteRepository.ubahLayanan(
                            idRemote,
                            RemoteMapper.dtoUbah(existing.id, nama, kategori, harga, satuan, deskripsi, gambarUrl, existing.aktif)
                        )
                    }

                    hasil.onSuccess {
                        KatalogFragment.tandaiPerluRefresh()
                        Toast.makeText(
                            requireContext(),
                            if (idRemote == null) "Layanan dan gambar berhasil ditambahkan" else "Layanan berhasil diperbarui",
                            Toast.LENGTH_SHORT
                        ).show()
                        findNavController().navigateUp()
                    }.onFailure { error ->
                        aktifkanTombolSimpan()
                        Toast.makeText(
                            requireContext(),
                            "Gagal menyimpan layanan: ${error.message ?: "Kesalahan tidak diketahui"}",
                            Toast.LENGTH_LONG
                        ).show()
                    }
                } catch (error: Exception) {
                    aktifkanTombolSimpan()
                    Toast.makeText(
                        requireContext(),
                        "Gagal mengunggah gambar: ${error.message ?: "Kesalahan tidak diketahui"}",
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
        }
    }

    private fun aktifkanTombolSimpan() {
        _binding?.let {
            it.btnSimpan.isEnabled = true
            it.btnPilihGambar.isEnabled = true
            it.btnSimpan.text = "Simpan Layanan"
        }
    }

    private fun simpanLokal(
        existing: com.example.rai_oreo.data.Service?,
        nama: String,
        kategori: String,
        harga: Int,
        satuan: String,
        deskripsi: String
    ) {
        if (existing == null) {
            SimperRepository.addService(nama, kategori, harga, satuan, deskripsi)
            Toast.makeText(requireContext(), "Layanan ditambahkan", Toast.LENGTH_SHORT).show()
        } else {
            SimperRepository.updateService(
                existing.copy(nama = nama, kategori = kategori, hargaMulai = harga, satuan = satuan, deskripsi = deskripsi)
            )
            Toast.makeText(requireContext(), "Layanan diperbarui", Toast.LENGTH_SHORT).show()
        }
        KatalogFragment.tandaiPerluRefresh()
        findNavController().navigateUp()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
