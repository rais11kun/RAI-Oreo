/**
 * Migrasi dari EditProfilActivity. Layout tetap activity_edit_profil.xml.
 */
package com.example.rai_oreo.screen

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.example.rai_oreo.data.SimperRepository
import com.example.rai_oreo.databinding.ActivityEditProfilBinding

class EditProfilFragment : Fragment() {

    private var _binding: ActivityEditProfilBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, saved: Bundle?): View {
        _binding = ActivityEditProfilBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.toolbar.setNavigationOnClickListener { findNavController().navigateUp() }

        val user = SimperRepository.currentUser
        binding.etNama.setText(user?.nama.orEmpty())
        binding.etEmail.setText(user?.email.orEmpty())
        binding.etTelepon.setText(user?.telepon.orEmpty())

        binding.tvGantiFoto.setOnClickListener {
            Toast.makeText(requireContext(), "Foto profil demo memakai avatar bawaan.", Toast.LENGTH_SHORT).show()
        }

        binding.btnSimpan.setOnClickListener {
            val nama = binding.etNama.text?.toString().orEmpty().trim()
            val email = binding.etEmail.text?.toString().orEmpty().trim()
            val telepon = binding.etTelepon.text?.toString().orEmpty().trim()

            binding.tilNama.error = null
            binding.tilEmail.error = null

            if (nama.isEmpty()) {
                binding.tilNama.error = "Nama wajib diisi"
                return@setOnClickListener
            }
            if (!email.contains("@")) {
                binding.tilEmail.error = "Format email tidak valid"
                return@setOnClickListener
            }

            SimperRepository.updateProfile(nama, email, telepon)
            Toast.makeText(requireContext(), "Profil diperbarui", Toast.LENGTH_SHORT).show()
            findNavController().navigateUp()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
