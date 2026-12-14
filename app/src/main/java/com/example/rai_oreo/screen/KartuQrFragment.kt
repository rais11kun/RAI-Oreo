/**
 * Migrasi dari KartuQrActivity. Layout tetap activity_kartu_qr.xml.
 */
package com.example.rai_oreo.screen

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.MenuItem
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.example.rai_oreo.R
import com.example.rai_oreo.data.SimperRepository
import com.example.rai_oreo.databinding.ActivityKartuQrBinding
import com.example.rai_oreo.util.Qr

class KartuQrFragment : Fragment() {

    private var _binding: ActivityKartuQrBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, saved: Bundle?): View {
        _binding = ActivityKartuQrBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val user = SimperRepository.currentUser
        val nama = user?.nama ?: "Pelanggan"
        val id = "NRA-%04d".format(user?.id ?: 1)
        val isiQr = "SIMPER-NRA|$id|${user?.email.orEmpty()}"

        binding.toolbar.setNavigationOnClickListener { findNavController().navigateUp() }
        binding.toolbar.setOnMenuItemClickListener { item: MenuItem ->
            when (item.itemId) {
                R.id.menu_share -> {
                    bagikan(nama, id)
                    true
                }
                R.id.menu_help -> {
                    if (findNavController().currentDestination?.id != R.id.bantuanFragment) {
                        findNavController().navigate(R.id.bantuanFragment)
                    }
                    true
                }
                else -> false
            }
        }

        binding.tvNama.text = nama
        binding.tvId.text = id
        binding.tvRole.text = user?.role?.label ?: "Pelanggan"
        binding.ivQr.setImageBitmap(Qr.bitmap(isiQr))
        binding.btnBagikan.setOnClickListener { bagikan(nama, id) }
    }

    private fun bagikan(nama: String, id: String) {
        val kirim = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, "Kartu pelanggan SIMPER-NRA\n$nama · $id")
        }
        startActivity(Intent.createChooser(kirim, "Bagikan kartu"))
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
