package com.example.rai_oreo

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.rai_oreo.data.CredentialVault
import com.example.rai_oreo.data.Prefs
import com.example.rai_oreo.data.SimperRepository
import com.example.rai_oreo.data.remote.RemoteMapper
import com.example.rai_oreo.data.remote.RemoteRepository
import com.example.rai_oreo.databinding.ActivityRegisterBinding
import kotlinx.coroutines.launch

class RegisterActivity : AppCompatActivity() {
    private lateinit var binding: ActivityRegisterBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityRegisterBinding.inflate(layoutInflater)
        setContentView(binding.root)
        binding.toolbar.setNavigationOnClickListener { finish() }
        binding.btnDaftar.setOnClickListener { daftar() }
        binding.tvMasuk.setOnClickListener { finish() }
    }

    private fun daftar() {
        val nama = binding.etNama.text?.toString().orEmpty().trim()
        val email = binding.etEmail.text?.toString().orEmpty().trim()
        val telepon = binding.etTelepon.text?.toString().orEmpty().trim()
        val password = binding.etPassword.text?.toString().orEmpty()

        binding.tilNama.error = null
        binding.tilEmail.error = null
        binding.tilTelepon.error = null
        binding.tilPassword.error = null

        if (nama.isEmpty()) { binding.tilNama.error = "Nama wajib diisi"; return }
        if (!email.contains("@")) { binding.tilEmail.error = "Format email tidak valid"; return }
        if (telepon.isEmpty()) { binding.tilTelepon.error = "Nomor telepon wajib diisi"; return }
        if (password.length < 6) { binding.tilPassword.error = "Password minimal 6 karakter"; return }
        if (!RemoteRepository.siap()) {
            Toast.makeText(this, "Supabase belum dikonfigurasi. Pendaftaran tidak dapat dilakukan.", Toast.LENGTH_LONG).show()
            return
        }

        binding.btnDaftar.isEnabled = false
        lifecycleScope.launch {
            RemoteRepository.register(nama, email, password, telepon)
                .onSuccess { dto ->
                    val user = RemoteMapper.keUser(dto)
                    SimperRepository.applyAuthenticatedUser(user)
                    Prefs.simpanSesi(this@RegisterActivity, user.email, user.nama, true)
                    if (Prefs.run { this@RegisterActivity.sidikJari }) {
                        runCatching { CredentialVault.simpan(this@RegisterActivity, email, password) }
                    }
                    startActivity(Intent(this@RegisterActivity, MainActivity::class.java))
                    finishAffinity()
                }
                .onFailure { error ->
                    binding.btnDaftar.isEnabled = true
                    val pesan = error.message.orEmpty()
                    if (pesan.contains("duplicate", true) || pesan.contains("23505")) {
                        binding.tilEmail.error = "Email sudah terdaftar"
                    }
                    Toast.makeText(this@RegisterActivity, "Gagal mendaftar: ${pesan.ifBlank { "Periksa koneksi dan data akun." }}", Toast.LENGTH_LONG).show()
                }
        }
    }
}
