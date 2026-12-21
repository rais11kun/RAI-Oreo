package com.example.rai_oreo

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.rai_oreo.data.SimperRepository
import com.example.rai_oreo.data.Prefs
import com.example.rai_oreo.data.remote.RemoteMapper
import com.example.rai_oreo.data.remote.RemoteRepository
import com.example.rai_oreo.databinding.ActivitySplashBinding
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull

class SplashActivity : AppCompatActivity() {
    private lateinit var binding: ActivitySplashBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySplashBinding.inflate(layoutInflater)
        setContentView(binding.root)

        Prefs.tambahPeluncuran(this)
        lifecycleScope.launch {
            delay(900)
            // Muat katalog backend sebelum pengguna membuka katalog/pemesanan.
            // Timeout menjaga splash tidak tertahan lama ketika jaringan tidak tersedia.
            val daftar = withTimeoutOrNull(6_000) {
                if (RemoteRepository.siap()) RemoteRepository.daftarLayanan().getOrNull() else null
            }
            if (!daftar.isNullOrEmpty()) {
                val services = RemoteMapper.keDaftarService(daftar)
                if (services.isNotEmpty()) SimperRepository.gantiLayanan(services)
            }

            val tujuan = if (com.example.rai_oreo.data.Prefs.onboardingSelesai(this@SplashActivity)) {
                LoginActivity::class.java
            } else {
                OnboardingActivity::class.java
            }
            startActivity(Intent(this@SplashActivity, tujuan))
            finish()
        }
    }
}
