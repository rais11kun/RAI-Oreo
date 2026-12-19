/**
 * Penerapan praktikum: Modul 3 (argumen nomor), Modul 2 (komponen), pemindaian QR kamera.
 */
package com.example.rai_oreo.screen

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.core.os.bundleOf
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.journeyapps.barcodescanner.BarcodeResult
import com.example.rai_oreo.R
import com.example.rai_oreo.data.SimperRepository
import com.example.rai_oreo.databinding.ActivityScanQrBinding

class ScanQrFragment : Fragment() {

    private var _binding: ActivityScanQrBinding? = null
    private val binding get() = _binding!!

    private var nomorDitemukan: String? = null
    private var izinSiap = false

    private val mintaKamera =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
            if (granted) {
                mulaiScan()
            } else {
                _binding?.tvHasil?.text = "Izin kamera diperlukan untuk memindai kode QR."
            }
        }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = ActivityScanQrBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.toolbar.setNavigationOnClickListener { findNavController().navigateUp() }
        binding.btnLanjut.setOnClickListener {
            val nomor = nomorDitemukan ?: return@setOnClickListener
            findNavController().navigate(
                R.id.action_scanQrFragment_to_detailPesananFragment,
                bundleOf("nomor" to nomor)
            )
        }

        val izin = ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.CAMERA)
        if (izin == PackageManager.PERMISSION_GRANTED) mulaiScan() else mintaKamera.launch(Manifest.permission.CAMERA)
    }

    private fun mulaiScan() {
        izinSiap = true
        val b = _binding ?: return
        b.barcodeView.resume()
        b.barcodeView.decodeSingle { hasil: BarcodeResult ->
            tangani(hasil.text)
        }
    }

    private fun tangani(isi: String) {
        val b = _binding ?: return
        val order = SimperRepository.orders.firstOrNull { isi.contains(it.nomor.replace("#", "")) }

        if (order == null) {
            b.tvHasil.text = "Kode tidak dikenali: $isi"
            b.btnLanjut.isEnabled = false
            return
        }

        nomorDitemukan = order.nomor
        b.tvHasil.text = "Pesanan ${order.nomor} · ${order.status.label}"
        b.btnLanjut.isEnabled = true
        b.btnLanjut.visibility = View.VISIBLE
    }

    override fun onResume() {
        super.onResume()
        if (izinSiap) _binding?.barcodeView?.resume()
    }

    override fun onPause() {
        super.onPause()
        _binding?.barcodeView?.pause()
    }

    override fun onDestroyView() {
        _binding?.barcodeView?.pause()
        super.onDestroyView()
        _binding = null
    }
}
