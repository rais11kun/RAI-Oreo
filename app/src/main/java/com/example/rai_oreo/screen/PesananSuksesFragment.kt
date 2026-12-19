/**
 * Penerapan praktikum: Modul 2 (ConstraintLayout: guideline + chain), Modul 3 (argumen nomor pesanan).
 */
package com.example.rai_oreo.screen

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.os.bundleOf
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.example.rai_oreo.R
import com.example.rai_oreo.data.SimperRepository
import com.example.rai_oreo.data.toRupiah
import com.example.rai_oreo.databinding.ActivityPesananSuksesBinding

class PesananSuksesFragment : Fragment() {

    private var _binding: ActivityPesananSuksesBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = ActivityPesananSuksesBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val nomor = requireArguments().getString("nomor").orEmpty()
        val order = SimperRepository.orderByNumber(nomor)

        binding.tvNomor.text = nomor
        binding.tvLayanan.text = order?.serviceNama ?: "-"
        binding.tvTotal.text = (order?.total ?: 0).toRupiah()
        binding.tvEstimasi.text = SimperRepository.serviceById(order?.serviceId ?: 0)?.estimasi ?: "1 - 2 hari"

        binding.btnLihat.setOnClickListener {
            findNavController().navigate(
                R.id.action_pesananSuksesFragment_to_detailPesananFragment,
                bundleOf("nomor" to nomor)
            )
        }

        binding.btnBeranda.setOnClickListener {
            findNavController().navigate(R.id.action_global_home)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
