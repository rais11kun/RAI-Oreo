package com.example.rai_oreo.util

import android.content.Context
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity

/** Pembungkus BiometricPrompt; proses login server tetap dilakukan setelah autentikasi perangkat. */
object Biometric {
    private val authenticators = BiometricManager.Authenticators.BIOMETRIC_WEAK

    fun tersedia(context: Context): Boolean =
        BiometricManager.from(context).canAuthenticate(authenticators) ==
            BiometricManager.BIOMETRIC_SUCCESS

    fun minta(
        activity: FragmentActivity,
        onSukses: () -> Unit,
        onGagal: (String) -> Unit,
    ) {
        val executor = ContextCompat.getMainExecutor(activity)
        val callback = object : BiometricPrompt.AuthenticationCallback() {
            override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                onSukses()
            }

            override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
                onGagal(errString.toString())
            }

            override fun onAuthenticationFailed() {
                onGagal("Biometrik tidak dikenali. Coba kembali.")
            }
        }
        val prompt = BiometricPrompt(activity, executor, callback)
        val info = BiometricPrompt.PromptInfo.Builder()
            .setTitle("Masuk ke SIMPER-NRA")
            .setSubtitle("Verifikasi menggunakan biometrik perangkat")
            .setNegativeButtonText("Gunakan password")
            .setAllowedAuthenticators(authenticators)
            .build()
        prompt.authenticate(info)
    }
}
