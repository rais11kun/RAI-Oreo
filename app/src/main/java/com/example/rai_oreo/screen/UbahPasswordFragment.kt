/**
 * Migrasi dari UbahPasswordActivity. Layout tetap activity_ubah_password.xml.
 */
package com.example.rai_oreo.screen

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.example.rai_oreo.databinding.ActivityUbahPasswordBinding

class UbahPasswordFragment : Fragment() {

    private var _binding: ActivityUbahPasswordBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, saved: Bundle?): View {
        _binding = ActivityUbahPasswordBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.toolbar.setNavigationOnClickListener { findNavController().navigateUp() }

        binding.btnSimpan.setOnClickListener {
            val lama = binding.etLama.text?.toString().orEmpty()
            val baru = binding.etBaru.text?.toString().orEmpty()
            val ulangi = binding.etUlangi.text?.toString().orEmpty()

            binding.tilLama.error = null
            binding.tilBaru.error = null
            binding.tilUlangi.error = null

            when {
                lama.length < 4 -> binding.tilLama.error = "Password lama salah"
                baru.length < 6 -> binding.tilBaru.error = "Password minimal 6 karakter"
                baru != ulangi -> binding.tilUlangi.error = "Password tidak sama"
                else -> {
                    Toast.makeText(requireContext(), "Password berhasil diubah", Toast.LENGTH_SHORT).show()
                    findNavController().navigateUp()
                }
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
