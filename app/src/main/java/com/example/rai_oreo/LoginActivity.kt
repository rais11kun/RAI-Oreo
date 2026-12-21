package com.example.rai_oreo

import android.content.Intent
import android.content.res.ColorStateList
import android.os.Bundle
import android.text.InputType
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.example.rai_oreo.data.CredentialVault
import com.example.rai_oreo.data.Prefs
import com.example.rai_oreo.data.SimperRepository
import com.example.rai_oreo.data.remote.RemoteMapper
import com.example.rai_oreo.data.remote.RemoteRepository
import com.example.rai_oreo.databinding.ActivityLoginBinding
import com.example.rai_oreo.util.Biometric
import kotlinx.coroutines.launch

class LoginActivity : AppCompatActivity() {
    private lateinit var binding: ActivityLoginBinding
    private var sandiTerlihat = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val emailHint = Prefs.email(this).ifBlank { CredentialVault.emailHint(this) }
        binding.etEmail.setText(emailHint)
        binding.cbIngat.isChecked = Prefs.ingat(this)

        binding.btnMasuk.setOnClickListener { masuk() }
        binding.ivTogglePassword.setOnClickListener { alihkanSandi() }
        binding.btnSidikJari.setOnClickListener { sidikJari() }
        binding.btnGoogle.setOnClickListener {
            tampilkanCatatan("Masuk dengan Google belum dikonfigurasi. Gunakan email dan password akun SIMPER-NRA.")
        }
        binding.tvDaftar.setOnClickListener { startActivity(Intent(this, RegisterActivity::class.java)) }
        binding.tvLupa.setOnClickListener { startActivity(Intent(this, LupaPasswordActivity::class.java)) }

        siapkanSidikJari()
    }

    private fun alihkanSandi() {
        sandiTerlihat = !sandiTerlihat
        val posisi = binding.etPassword.selectionEnd
        binding.etPassword.inputType = if (sandiTerlihat) {
            InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD
        } else {
            InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD
        }
        binding.etPassword.setSelection(posisi.coerceAtLeast(0))
        binding.ivTogglePassword.setImageResource(
            if (sandiTerlihat) R.drawable.ic_eye_off else R.drawable.ic_eye
        )
        binding.ivTogglePassword.contentDescription =
            if (sandiTerlihat) "Sembunyikan password" else "Tampilkan password"
    }

    private fun siapkanSidikJari() {
        val perangkatSiap = Biometric.tersedia(this)
        val kredensialAda = CredentialVault.tersedia(this)
        val aktif = perangkatSiap && kredensialAda && Prefs.run { this@LoginActivity.sidikJari }
        binding.btnSidikJari.isEnabled = aktif
        binding.btnSidikJari.alpha = if (aktif) 1f else 0.55f
        binding.btnSidikJari.setBackgroundResource(
            if (aktif) R.drawable.bg_btn_fingerprint else R.drawable.bg_btn_fingerprint_off
        )
        binding.ivSidik.imageTintList = ColorStateList.valueOf(
            ContextCompat.getColor(this, if (aktif) R.color.blue else R.color.muted)
        )
        binding.tvSidik.setTextColor(
            ContextCompat.getColor(this, if (aktif) R.color.primary_dark else R.color.muted)
        )
        binding.tvBioNote.text = when {
            !perangkatSiap -> "Biometrik belum diaktifkan pada perangkat ini"
            !Prefs.run { this@LoginActivity.sidikJari } -> "Aktifkan login biometrik melalui Pengaturan"
            !kredensialAda -> "Login dengan email/password dan centang Ingat Saya untuk mengaktifkan biometrik"
            else -> "Gunakan biometrik perangkat untuk masuk kembali"
        }
    }

    private fun masuk() {
        val email = binding.etEmail.text?.toString().orEmpty().trim()
        val password = binding.etPassword.text?.toString().orEmpty()
        tampilkanCatatan(null)
        binding.tvEmailError.visibility = View.GONE
        binding.tvPasswordError.visibility = View.GONE
        binding.boxEmail.setBackgroundResource(R.drawable.bg_input)
        binding.boxPassword.setBackgroundResource(R.drawable.bg_input)

        if (email.isEmpty()) {
            binding.tvEmailError.text = "Email wajib diisi"
            binding.tvEmailError.visibility = View.VISIBLE
            binding.boxEmail.setBackgroundResource(R.drawable.bg_input_error)
            return
        }
        if (password.length < 4) {
            binding.tvPasswordError.text = "Password minimal 4 karakter"
            binding.tvPasswordError.visibility = View.VISIBLE
            binding.boxPassword.setBackgroundResource(R.drawable.bg_input_error)
            return
        }
        if (!RemoteRepository.siap()) {
            tampilkanCatatan("Koneksi Supabase belum dikonfigurasi. Periksa local.properties lalu build ulang aplikasi.")
            return
        }

        setLoading(true)
        lifecycleScope.launch {
            RemoteRepository.masuk(email, password)
                .onSuccess { dto ->
                    val user = RemoteMapper.keUser(dto)
                    SimperRepository.applyAuthenticatedUser(user)
                    Prefs.simpanSesi(this@LoginActivity, user.email, user.nama, binding.cbIngat.isChecked)
                    if (Prefs.run { this@LoginActivity.sidikJari } && binding.cbIngat.isChecked) {
                        runCatching { CredentialVault.simpan(this@LoginActivity, email, password) }
                            .onFailure { tampilkanCatatan("Login berhasil, tetapi penyimpanan biometrik gagal: ${it.message}") }
                    } else {
                        CredentialVault.hapus(this@LoginActivity)
                    }
                    bukaBeranda()
                }
                .onFailure { error ->
                    binding.tvPasswordError.text = pesanError(error)
                    binding.tvPasswordError.visibility = View.VISIBLE
                    binding.boxPassword.setBackgroundResource(R.drawable.bg_input_error)
                }
            setLoading(false)
        }
    }

    private fun sidikJari() {
        if (!Biometric.tersedia(this)) {
            MaterialAlertDialogBuilder(this)
                .setTitle("Biometrik belum tersedia")
                .setMessage("Aktifkan metode biometrik pada pengaturan perangkat, lalu coba lagi.")
                .setPositiveButton("Mengerti", null)
                .show()
            return
        }
        if (!CredentialVault.tersedia(this)) {
            Toast.makeText(this, "Login dengan email dan password terlebih dahulu.", Toast.LENGTH_LONG).show()
            return
        }
        Biometric.minta(
            activity = this,
            onSukses = {
                val credentials = runCatching { CredentialVault.baca(this) }.getOrElse {
                    Toast.makeText(this, it.message ?: "Kredensial biometrik tidak tersedia", Toast.LENGTH_LONG).show()
                    siapkanSidikJari()
                    return@minta
                }
                if (credentials == null) {
                    Toast.makeText(this, "Silakan login dengan password untuk mengaktifkan kembali biometrik.", Toast.LENGTH_LONG).show()
                    siapkanSidikJari()
                    return@minta
                }
                setLoading(true)
                lifecycleScope.launch {
                    RemoteRepository.masuk(credentials.email, credentials.password)
                        .onSuccess { dto ->
                            val user = RemoteMapper.keUser(dto)
                            SimperRepository.applyAuthenticatedUser(user)
                            Prefs.simpanSesi(this@LoginActivity, user.email, user.nama, true)
                            bukaBeranda()
                        }
                        .onFailure { error ->
                            CredentialVault.hapus(this@LoginActivity)
                            tampilkanCatatan("Sesi tidak dapat dipulihkan: ${pesanError(error)}. Silakan login dengan password.")
                            siapkanSidikJari()
                        }
                    setLoading(false)
                }
            },
            onGagal = { pesan ->
                if (pesan.isNotBlank()) Toast.makeText(this, pesan, Toast.LENGTH_SHORT).show()
            },
        )
    }

    private fun pesanError(error: Throwable): String {
        val raw = error.message.orEmpty()
        return when {
            raw.contains("401") || raw.contains("403") -> "Email atau password salah, atau akses database ditolak."
            raw.contains("Unable to resolve host", true) || raw.contains("timeout", true) -> "Tidak dapat terhubung ke Supabase. Periksa koneksi internet."
            raw.isBlank() -> "Login gagal. Periksa email, password, dan koneksi internet."
            else -> raw
        }
    }

    private fun setLoading(loading: Boolean) {
        binding.btnMasuk.isEnabled = !loading
        binding.btnSidikJari.isEnabled = !loading && Biometric.tersedia(this) && CredentialVault.tersedia(this)
        binding.tvMasuk.text = if (loading) "Memeriksa..." else "Masuk"
    }

    private fun tampilkanCatatan(teks: String?) {
        binding.tvNote.text = teks.orEmpty()
        binding.tvNote.visibility = if (teks == null) View.GONE else View.VISIBLE
    }

    private fun bukaBeranda() {
        startActivity(Intent(this, MainActivity::class.java))
        finishAffinity()
    }
}
