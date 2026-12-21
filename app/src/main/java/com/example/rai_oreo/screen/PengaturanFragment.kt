/**
 * Migrasi dari PengaturanActivity. Layout tetap activity_pengaturan.xml.
 */
package com.example.rai_oreo.screen

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.CompoundButton
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.example.rai_oreo.data.Prefs
import com.example.rai_oreo.data.CredentialVault
import com.example.rai_oreo.databinding.ActivityPengaturanBinding
import com.example.rai_oreo.util.Biometric

class PengaturanFragment : Fragment() {

    private var _binding: ActivityPengaturanBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, saved: Bundle?): View {
        _binding = ActivityPengaturanBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.toolbar.setNavigationOnClickListener { findNavController().navigateUp() }

        val sidikTersedia = Biometric.tersedia(requireContext())
        binding.tvStatusSidik.text = if (sidikTersedia) {
            "Biometrik tersedia di perangkat ini"
        } else {
            "Perangkat tidak mendukung autentikasi biometrik"
        }

        binding.swNotif.isChecked = Prefs.run { requireContext().notifPesanan }
        binding.swPromo.isChecked = Prefs.run { requireContext().notifPromo }
        binding.swSidik.isChecked = Prefs.run { requireContext().sidikJari } && sidikTersedia
        binding.swSidik.isEnabled = sidikTersedia

        binding.swNotif.setOnCheckedChangeListener { _: CompoundButton, checked: Boolean ->
            Prefs.run { requireContext().notifPesanan = checked }
        }
        binding.swPromo.setOnCheckedChangeListener { _: CompoundButton, checked: Boolean ->
            Prefs.run { requireContext().notifPromo = checked }
        }
        binding.swSidik.setOnCheckedChangeListener { _: CompoundButton, checked: Boolean ->
            Prefs.run { requireContext().sidikJari = checked }
            if (!checked) CredentialVault.hapus(requireContext())
        }

        binding.tvVersi.text = "SIMPER-NRA Mobile v1.0.0 · ${Prefs.tambahPeluncuran(requireContext())} peluncuran"
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
