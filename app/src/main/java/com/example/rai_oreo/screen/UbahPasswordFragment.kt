package com.example.rai_oreo.screen

import android.os.Bundle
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
import com.example.rai_oreo.databinding.ActivityUbahPasswordBinding
import kotlinx.coroutines.launch

class UbahPasswordFragment : Fragment() {

    private var _binding: ActivityUbahPasswordBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = ActivityUbahPasswordBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.toolbar.setNavigationOnClickListener { findNavController().navigateUp() }

        binding.btnSimpan.setOnClickListener {
            val user = SimperRepository.currentUser
            if (user == null) {
                Toast.makeText(requireContext(), "Sesi pengguna tidak ditemukan. Silakan login kembali.", Toast.LENGTH_LONG).show()
                return@setOnClickListener
            }

            val lama = binding.etLama.text?.toString().orEmpty()
            val baru = binding.etBaru.text?.toString().orEmpty()
            val ulangi = binding.etUlangi.text?.toString().orEmpty()

            binding.tilLama.error = null
            binding.tilBaru.error = null
            binding.tilUlangi.error = null

            when {
                lama.isBlank() -> binding.tilLama.error = "Password lama wajib diisi"
                baru.length < 6 -> binding.tilBaru.error = "Password minimal 6 karakter"
                baru == lama -> binding.tilBaru.error = "Password baru harus berbeda dari password lama"
                baru != ulangi -> binding.tilUlangi.error = "Password tidak sama"
                else -> simpanPassword(user.email, lama, baru)
            }
        }
    }

    private fun simpanPassword(email: String, lama: String, baru: String) {
        val context = requireContext()
        binding.btnSimpan.isEnabled = false
        binding.btnSimpan.text = "Menyimpan..."

        viewLifecycleOwner.lifecycleScope.launch {
            RemoteRepository.ubahPassword(email, lama, baru)
                .onSuccess {
                    // Kredensial biometrik harus mengikuti password baru agar login berikutnya tidak gagal.
                    if (CredentialVault.tersedia(context)) {
                        val vaultUpdated = runCatching {
                            CredentialVault.simpan(context, email, baru)
                        }.isSuccess
                        if (!vaultUpdated) {
                            CredentialVault.hapus(context)
                            Prefs.run { context.sidikJari = false }
                        }
                    }

                    Toast.makeText(context, "Password berhasil diperbarui di Supabase.", Toast.LENGTH_LONG).show()
                    findNavController().navigateUp()
                }
                .onFailure { error ->
                    binding.btnSimpan.isEnabled = true
                    binding.btnSimpan.text = "Simpan Password"
                    Toast.makeText(context, "Gagal mengubah password: ${error.message ?: "Periksa password lama dan koneksi."}", Toast.LENGTH_LONG).show()
                }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
