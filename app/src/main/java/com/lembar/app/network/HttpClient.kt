package com.lembar.app.network

import okhttp3.Headers
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import java.util.concurrent.TimeUnit

object HttpClient {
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

    fun get(url: String, customHeaders: Map<String, String> = emptyMap()): String {
        val headerBuilder = Headers.Builder().add("User-Agent", DEFAULT_USER_AGENT)
        customHeaders.forEach { (key, value) -> headerBuilder.set(key, value) }

        val request = Request.Builder().url(url).headers(headerBuilder.build()).get().build()
        client.newCall(request).execute().use { response: Response ->
            if (!response.isSuccessful) throw Exception("HTTP Error ${response.code}")
            return response.body?.string() ?: ""
        }
    }
}
