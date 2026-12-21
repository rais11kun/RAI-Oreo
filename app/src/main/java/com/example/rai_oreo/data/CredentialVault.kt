package com.example.rai_oreo.data

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import java.nio.charset.StandardCharsets
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

/**
 * Penyimpanan kredensial lokal terenkripsi menggunakan Android Keystore.
 * Kredensial hanya dibaca oleh alur login biometrik setelah BiometricPrompt berhasil.
 * Email disimpan terpisah sebagai petunjuk login; password tidak pernah disimpan plaintext.
 */
object CredentialVault {
    private const val PREFS = "simper_biometric_vault"
    private const val KEY_ALIAS = "simper_login_credentials_v1"
    private const val KEY_EMAIL_HINT = "email_hint"
    private const val KEY_IV = "credential_iv"
    private const val KEY_DATA = "credential_data"
    private const val TRANSFORMATION = "AES/GCM/NoPadding"
    private const val ANDROID_KEYSTORE = "AndroidKeyStore"

    data class Credentials(val email: String, val password: String)

    fun emailHint(context: Context): String =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getString(KEY_EMAIL_HINT, "").orEmpty()

    fun tersedia(context: Context): Boolean {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        return !prefs.getString(KEY_IV, null).isNullOrBlank() &&
            !prefs.getString(KEY_DATA, null).isNullOrBlank()
    }

    @Synchronized
    fun simpan(context: Context, email: String, password: String) {
        require(email.isNotBlank() && password.isNotBlank()) { "Email dan password tidak boleh kosong" }
        val cipher = Cipher.getInstance(TRANSFORMATION)
        cipher.init(Cipher.ENCRYPT_MODE, getOrCreateKey())
        val payload = "$email\n$password".toByteArray(StandardCharsets.UTF_8)
        val encrypted = cipher.doFinal(payload)
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
            .putString(KEY_EMAIL_HINT, email)
            .putString(KEY_IV, Base64.encodeToString(cipher.iv, Base64.NO_WRAP))
            .putString(KEY_DATA, Base64.encodeToString(encrypted, Base64.NO_WRAP))
            .apply()
    }

    @Synchronized
    fun baca(context: Context): Credentials? {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val ivText = prefs.getString(KEY_IV, null) ?: return null
        val dataText = prefs.getString(KEY_DATA, null) ?: return null
        return try {
            val cipher = Cipher.getInstance(TRANSFORMATION)
            val iv = Base64.decode(ivText, Base64.NO_WRAP)
            val encrypted = Base64.decode(dataText, Base64.NO_WRAP)
            cipher.init(Cipher.DECRYPT_MODE, getOrCreateKey(), GCMParameterSpec(128, iv))
            val plain = String(cipher.doFinal(encrypted), StandardCharsets.UTF_8)
            val separator = plain.indexOf('\n')
            if (separator <= 0 || separator >= plain.lastIndex) {
                hapus(context)
                null
            } else {
                Credentials(plain.substring(0, separator), plain.substring(separator + 1))
            }
        } catch (error: Exception) {
            // Perubahan biometrik/perangkat dapat menginvalidasi key. Minta login ulang.
            hapus(context)
            throw IllegalStateException("Kredensial biometrik tidak dapat dibuka. Silakan login dengan password lagi.", error)
        }
    }

    @Synchronized
    fun hapus(context: Context) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().clear().apply()
        runCatching {
            val keyStore = KeyStore.getInstance(ANDROID_KEYSTORE).apply { load(null) }
            keyStore.deleteEntry(KEY_ALIAS)
        }
    }

    private fun getOrCreateKey(): SecretKey {
        val keyStore = KeyStore.getInstance(ANDROID_KEYSTORE).apply { load(null) }
        (keyStore.getKey(KEY_ALIAS, null) as? SecretKey)?.let { return it }

        val generator = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, ANDROID_KEYSTORE)
        generator.init(
            KeyGenParameterSpec.Builder(
                KEY_ALIAS,
                KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT,
            )
                .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                .setKeySize(256)
                .setRandomizedEncryptionRequired(true)
                .build()
        )
        return generator.generateKey()
    }
}
