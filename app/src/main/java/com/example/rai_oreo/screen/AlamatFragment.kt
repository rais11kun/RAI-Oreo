/**
 * Penerapan praktikum: Modul 3 (Dialog & PopUp), Modul 10 (RecyclerView adapter).
 */
package com.example.rai_oreo.screen

import android.os.Bundle
import android.text.InputType
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.example.rai_oreo.adapter.AlamatAdapter
import com.example.rai_oreo.data.Address
import com.example.rai_oreo.data.SimperRepository
import com.example.rai_oreo.databinding.ActivityAlamatBinding

class AlamatFragment : Fragment() {

    private var _binding: ActivityAlamatBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = ActivityAlamatBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.toolbar.setNavigationOnClickListener { findNavController().navigateUp() }
        binding.rvAlamat.layoutManager = LinearLayoutManager(requireContext())
        binding.btnTambah.setOnClickListener { dialogTambah() }
    }

    override fun onResume() {
        super.onResume()
        muat()
    }

    private fun muat() {
        val daftar = SimperRepository.addresses
        binding.rvAlamat.adapter = AlamatAdapter(
            daftar = daftar,
            onUtama = { alamat: Address ->
                SimperRepository.setPrimaryAddress(alamat.id)
                muat()
            },
            onHapus = { alamat: Address ->
                SimperRepository.removeAddress(alamat.id)
                muat()
            },
        )
        binding.emptyAlamat.visibility = if (daftar.isEmpty()) View.VISIBLE else View.GONE
        binding.rvAlamat.visibility = if (daftar.isEmpty()) View.GONE else View.VISIBLE
    }

    private fun dialogTambah() {
        val isian = LinearLayout(requireContext()).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(48, 24, 48, 0)
        }

        fun tambahField(hint: String, tipe: Int = InputType.TYPE_CLASS_TEXT): EditText {
            val field = EditText(requireContext()).apply {
                this.hint = hint
                inputType = tipe
                setSingleLine(true)
            }
            isian.addView(field)
            return field
        }

        val label = tambahField("Label (Rumah / Kantor)")
        val nama = tambahField("Nama penerima")
        val telepon = tambahField("Nomor telepon", InputType.TYPE_CLASS_PHONE)
        val detail = tambahField("Alamat lengkap")

        MaterialAlertDialogBuilder(requireContext())
            .setTitle("Tambah alamat")
            .setView(isian)
            .setNegativeButton("Batal", null)
            .setPositiveButton("Simpan") { _, _ ->
                val isiDetail = detail.text?.toString().orEmpty().trim()
                if (isiDetail.isEmpty()) {
                    Toast.makeText(requireContext(), "Alamat lengkap wajib diisi", Toast.LENGTH_SHORT).show()
                    return@setPositiveButton
                }
                SimperRepository.addAddress(
                    label = label.text?.toString().orEmpty().ifBlank { "Alamat" },
                    nama = nama.text?.toString().orEmpty().ifBlank { "Pelanggan" },
                    telepon = telepon.text?.toString().orEmpty(),
                    detail = isiDetail,
                )
                muat()
            }
            .show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
