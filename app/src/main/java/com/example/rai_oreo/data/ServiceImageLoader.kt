package com.example.rai_oreo.data

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.LruCache
import android.widget.ImageView
import okhttp3.OkHttpClient
import okhttp3.Request
import java.util.concurrent.TimeUnit

/** Loader sederhana untuk gambar publik Supabase Storage, tanpa dependency gambar tambahan. */
object ServiceImageLoader {
    private val http = OkHttpClient.Builder()
        .connectTimeout(12, TimeUnit.SECONDS)
        .readTimeout(20, TimeUnit.SECONDS)
        .build()

    private val cache = object : LruCache<String, Bitmap>(
        (Runtime.getRuntime().maxMemory() / 1024L / 8L).coerceAtMost(Int.MAX_VALUE.toLong()).toInt()
    ) {
        override fun sizeOf(key: String, value: Bitmap): Int = (value.byteCount / 1024).coerceAtLeast(1)
    }

    fun load(imageView: ImageView, imageUrl: String?, fallbackRes: Int) {
        imageView.setImageResource(fallbackRes)
        val url = imageUrl?.trim()?.takeIf { it.startsWith("https://") } ?: run {
            imageView.tag = null
            return
        }
        imageView.tag = url

        cache.get(url)?.let { cached ->
            imageView.setImageBitmap(cached)
            return
        }

        val request = Request.Builder().url(url).get().build()
        http.newCall(request).enqueue(object : okhttp3.Callback {
            override fun onFailure(call: okhttp3.Call, e: java.io.IOException) = Unit

            override fun onResponse(call: okhttp3.Call, response: okhttp3.Response) {
                val bitmap = response.use { res ->
                    if (!res.isSuccessful) null
                    else res.body?.byteStream()?.use { stream -> BitmapFactory.decodeStream(stream) }
                } ?: return
                cache.put(url, bitmap)
                imageView.post {
                    if (imageView.tag == url) imageView.setImageBitmap(bitmap)
                }
            }
        })
    }
}
