package com.lembar.app.network

import okhttp3.Headers
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import java.util.concurrent.TimeUnit

/**
 * HttpClient khusus aplikasi LEMBAR.
 * Menggunakan OkHttp dengan timeout yang disesuaikan & User-Agent peramban asli
 * agar tidak gampang diblokir oleh CDN web komik.
 */
object HttpClient {

    // User-Agent Chrome Android terbaru agar dianggap seperti HP sungguhan
    private const val DEFAULT_USER_AGENT = 
        "Mozilla/5.0 (Linux; Android 14; Mobile) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/124.0.0.0 Mobile Safari/537.36"

    val client: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(15, TimeUnit.SECONDS)
            .writeTimeout(15, TimeUnit.SECONDS)
            .followRedirects(true)
            .build()
    }

    /**
     * Fungsi helper untuk melakukan HTTP GET Request secara synchronous.
     * Dapat menerima custom header (seperti Referer) dari ekstensi JS.
     */
    fun get(url: String, customHeaders: Map<String, String> = emptyMap()): String {
        val headerBuilder = Headers.Builder()
            .add("User-Agent", DEFAULT_USER_AGENT)

        // Tambahkan header tambahan dari ekstensi jika ada (misal: Referer)
        customHeaders.forEach { (key, value) ->
            headerBuilder.set(key, value)
        }

        val request = Request.Builder()
            .url(url)
            .headers(headerBuilder.build())
            .get()
            .build()

        client.newCall(request).execute().use { response: Response ->
            if (!response.isSuccessful) {
                throw Exception("HTTP Error ${response.code}: ${response.message}")
            }
            return response.body?.string() ?: ""
        }
    }
}