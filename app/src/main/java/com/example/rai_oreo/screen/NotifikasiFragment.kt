/**
 * Migrasi dari NotifikasiActivity. Layout tetap activity_notifikasi.xml.
 */
package com.example.rai_oreo.screen

import android.os.Bundle
import android.view.LayoutInflater
import android.view.MenuItem
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.example.rai_oreo.R
import com.example.rai_oreo.adapter.NotifikasiAdapter
import com.example.rai_oreo.data.SimperRepository
import com.example.rai_oreo.databinding.ActivityNotifikasiBinding

class NotifikasiFragment : Fragment() {

    private var _binding: ActivityNotifikasiBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, saved: Bundle?): View {
        _binding = ActivityNotifikasiBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.toolbar.setNavigationOnClickListener { findNavController().navigateUp() }
        binding.toolbar.setOnMenuItemClickListener { item: MenuItem ->
            if (item.itemId == R.id.menu_baca) {
                SimperRepository.markNotificationsRead()
                muat()
                true
            } else {
                false
            }
        }
        muat()
    }

    private fun muat() {
        val daftar = SimperRepository.notifications
        binding.lvNotif.adapter = NotifikasiAdapter(daftar)
        binding.emptyNotif.visibility = if (daftar.isEmpty()) View.VISIBLE else View.GONE
        binding.lvNotif.visibility = if (daftar.isEmpty()) View.GONE else View.VISIBLE
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
