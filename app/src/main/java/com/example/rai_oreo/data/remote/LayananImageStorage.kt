package com.example.rai_oreo.data.remote

import android.content.Context
import android.net.Uri
import com.example.rai_oreo.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.ByteArrayOutputStream
import java.net.URLEncoder
import java.util.UUID
import java.util.concurrent.TimeUnit

/** Upload gambar layanan ke Supabase Storage bucket publik `layanan-images`. */
object LayananImageStorage {
    const val BUCKET = "layanan-images"
    const val MAX_IMAGE_BYTES = 5 * 1024 * 1024

    private val http = OkHttpClient.Builder()
        .connectTimeout(20, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .build()

    suspend fun upload(context: Context, uri: Uri): Result<String> = withContext(Dispatchers.IO) {
        runCatching {
            val baseUrl = BuildConfig.SUPABASE_URL.trim().trimEnd('/')
            val apiKey = BuildConfig.SUPABASE_ANON_KEY.trim()
            require(baseUrl.startsWith("https://") && apiKey.isNotBlank()) {
                "Konfigurasi Supabase belum tersedia"
            }

            val mime = context.contentResolver.getType(uri)?.lowercase()
                ?: "image/jpeg"
            require(mime in setOf("image/jpeg", "image/png", "image/webp")) {
                "Format gambar harus JPG, PNG, atau WebP"
            }

            val bytes = context.contentResolver.openInputStream(uri)?.use { input ->
                val output = ByteArrayOutputStream()
                val buffer = ByteArray(8 * 1024)
                var total = 0
                while (true) {
                    val count = input.read(buffer)
                    if (count < 0) break
                    total += count
                    require(total <= MAX_IMAGE_BYTES) { "Ukuran gambar maksimal 5 MB" }
                    output.write(buffer, 0, count)
                }
                output.toByteArray()
            } ?: error("File gambar tidak dapat dibaca")
            require(bytes.isNotEmpty()) { "File gambar kosong" }

            val extension = when (mime) {
                "image/png" -> "png"
                "image/webp" -> "webp"
                else -> "jpg"
            }
            val objectPath = "services/${UUID.randomUUID()}.$extension"
            val encodedPath = objectPath.split('/').joinToString("/") {
                URLEncoder.encode(it, Charsets.UTF_8.name()).replace("+", "%20")
            }

            val request = Request.Builder()
                .url("$baseUrl/storage/v1/object/$BUCKET/$encodedPath")
                .header("apikey", apiKey)
                .header("Authorization", "Bearer $apiKey")
                .header("Content-Type", mime)
                .header("x-upsert", "false")
                .post(bytes.toRequestBody(mime.toMediaTypeOrNull()))
                .build()

            http.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    val detail = response.body?.string().orEmpty().take(400)
                    error("Upload gambar gagal (${response.code}): ${detail.ifBlank { response.message }}")
                }
            }

            "$baseUrl/storage/v1/object/public/$BUCKET/$encodedPath"
        }
    }
}
