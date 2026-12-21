package com.example.rai_oreo.screen

import android.os.Bundle
import android.util.Patterns
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.example.rai_oreo.data.CredentialVault
import com.example.rai_oreo.data.Prefs
import com.example.rai_oreo.data.SimperRepository
import com.example.rai_oreo.data.remote.RemoteRepository
import com.example.rai_oreo.databinding.ActivityEditProfilBinding
import kotlinx.coroutines.launch

class EditProfilFragment : Fragment() {

    private var _binding: ActivityEditProfilBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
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
            Toast.makeText(requireContext(), "Penggantian foto profil belum tersedia.", Toast.LENGTH_SHORT).show()
        }

        binding.btnSimpan.setOnClickListener {
            val currentUser = SimperRepository.currentUser
            if (currentUser == null) {
                Toast.makeText(requireContext(), "Sesi pengguna tidak ditemukan. Silakan login kembali.", Toast.LENGTH_LONG).show()
                return@setOnClickListener
            }

            val nama = binding.etNama.text?.toString().orEmpty().trim()
            val emailBaru = binding.etEmail.text?.toString().orEmpty().trim()
            val telepon = binding.etTelepon.text?.toString().orEmpty().trim()

            binding.tilNama.error = null
            binding.tilEmail.error = null
            if (nama.isBlank()) {
                binding.tilNama.error = "Nama wajib diisi"
                return@setOnClickListener
            }
            if (!Patterns.EMAIL_ADDRESS.matcher(emailBaru).matches()) {
                binding.tilEmail.error = "Format email tidak valid"
                return@setOnClickListener
            }

            val context = requireContext()
            binding.btnSimpan.isEnabled = false
            binding.btnSimpan.text = "Menyimpan..."

            viewLifecycleOwner.lifecycleScope.launch {
                RemoteRepository.ubahProfil(
                    emailLama = currentUser.email,
                    nama = nama,
                    emailBaru = emailBaru,
                    telepon = telepon,
                ).onSuccess { dto ->
                    SimperRepository.updateProfile(dto.nama, dto.email, dto.telepon.orEmpty())
                    Prefs.simpanSesi(context, dto.email, dto.nama, Prefs.ingat(context))

                    // Jika login biometrik aktif, perbarui email di vault tanpa mengubah password.
                    if (CredentialVault.tersedia(context)) {
                        runCatching {
                            val credentials = CredentialVault.baca(context)
                            if (credentials != null) CredentialVault.simpan(context, dto.email, credentials.password)
                        }
                    }

                    Toast.makeText(context, "Profil berhasil diperbarui dan disimpan ke Supabase.", Toast.LENGTH_LONG).show()
                    findNavController().navigateUp()
                }.onFailure { error ->
                    binding.btnSimpan.isEnabled = true
                    binding.btnSimpan.text = "Simpan Perubahan"
                    Toast.makeText(context, "Gagal memperbarui profil: ${error.message ?: "Periksa koneksi dan data."}", Toast.LENGTH_LONG).show()
                }
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
