package com.lembar.app.engine

import android.annotation.SuppressLint
import android.content.Context
import android.os.Handler
import android.os.Looper
import android.webkit.JavascriptInterface
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebView
import android.webkit.WebViewClient
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withTimeout
import java.util.concurrent.atomic.AtomicBoolean
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

/**
 * Hidden WebView Engine — JS executor yang berjalan di background, tidak tampil ke layar.
 *
 * Kenapa WebView, bukan QuickJS?
 * ─ WebView adalah Chromium sungguhan: mendukung DOM, fetch, cookie, Cloudflare challenge.
 * ─ Script ekstensi bisa pakai document.querySelector() langsung, tanpa library tambahan.
 * ─ loadDataWithBaseURL() memastikan script berjalan "di bawah" domain target (bypass same-origin).
 *
 * Catatan penting: WebView HANYA boleh dibuat dan dioperasikan di Main Thread.
 */
class WebViewEngine(private val context: Context) {

    // ─── AndroidBridge: jembatan JS → Kotlin ──────────────────────────────────

    inner class AndroidBridge {
        private var onResult: ((String) -> Unit)? = null
        private var onError: ((String) -> Unit)? = null

        fun setCallbacks(onResult: (String) -> Unit, onError: (String) -> Unit) {
            this.onResult = onResult
            this.onError = onError
        }

        /**
         * Dipanggil dari JS: window.Android.sendResult(jsonString)
         * JS wajib mengirim string JSON valid berisi { manga: [...], hasNextPage: bool }
         */
        @JavascriptInterface
        fun sendResult(json: String) {
            onResult?.invoke(json)
        }

        /**
         * Dipanggil dari JS jika terjadi error: window.Android.sendError(msg)
         */
        @JavascriptInterface
        fun sendError(msg: String) {
            onError?.invoke(msg)
        }

        /**
         * Dipanggil dari JS untuk HTTP GET via OkHttp Android — melewati CORS & bot detection.
         * Ini kunci bypass — bukan fetch() browser, tapi HttpClient native.
         * Contoh penggunaan di JS: var html = window.Android.httpGet("https://komikindo.tv/manga/");
         */
        @JavascriptInterface
        fun httpGet(url: String): String {
            return try {
                com.lembar.app.network.HttpClient.get(url)
            } catch (e: Exception) {
                "{\"error\": \"httpGet failed: ${e.localizedMessage}\"}"
            }
        }
    }

    // ─── Eksekusi utama ───────────────────────────────────────────────────────

    /**
     * Menjalankan [jsCode] ekstensi di dalam hidden WebView dengan [baseUrl] sebagai domain.
     * Lalu memanggil [callScript] yang men-trigger hasil via Android.sendResult().
     *
     * @param baseUrl    URL asli website target, contoh "https://komikindo.tv"
     * @param jsCode     Isi file .js ekstensi yang sudah diunduh dari repo
     * @param callScript Potongan JS yang memanggil fungsi ekstensi dan mengirim hasil ke Android
     * @param timeoutMs  Batas waktu tunggu sebelum dianggap error (default 20 detik)
     * @return String JSON hasil dari JS
     */
    @SuppressLint("SetJavaScriptEnabled")
    suspend fun execute(
        baseUrl: String,
        jsCode: String,
        callScript: String,
        timeoutMs: Long = 20_000L
    ): String = withTimeout(timeoutMs) {
        suspendCancellableCoroutine { cont ->
            // Semua operasi WebView HARUS di Main Thread
            Handler(Looper.getMainLooper()).post {
                val resumed = AtomicBoolean(false)

                val bridge = AndroidBridge()
                bridge.setCallbacks(
                    onResult = { json ->
                        if (resumed.compareAndSet(false, true)) {
                            cont.resume(json)
                        }
                    },
                    onError = { msg ->
                        if (resumed.compareAndSet(false, true)) {
                            cont.resumeWithException(Exception("JS Engine Error: $msg"))
                        }
                    }
                )

                val webView = WebView(context).apply {
                    settings.javaScriptEnabled = true
                    settings.domStorageEnabled = true
                    // User-Agent identik Chrome Mobile agar tidak diblok website
                    settings.userAgentString =
                        "Mozilla/5.0 (Linux; Android 14; Mobile) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/124.0.0.0 Mobile Safari/537.36"

                    // Pasang jembatan JS <-> Kotlin dengan nama "Android"
                    // Script ekstensi memanggil: window.Android.sendResult(...) / window.Android.httpGet(...)
                    addJavascriptInterface(bridge, "Android")

                    webViewClient = object : WebViewClient() {
                        override fun shouldInterceptRequest(
                            view: WebView?,
                            request: WebResourceRequest?
                        ): WebResourceResponse? = null // biarkan semua request lewat

                        override fun onPageFinished(view: WebView?, url: String?) {
                            // Injeksi kode ekstensi + call script setelah halaman kosong siap
                            val fullScript = buildScript(jsCode, callScript)
                            view?.evaluateJavascript(fullScript) { _ ->
                                // Hasil dikirim via AndroidBridge.sendResult, bukan return value ini
                            }
                        }
                    }
                }

                // Muat halaman HTML kosong dengan baseUrl domain target.
                // Ini yang membuat WebView menganggap script berjalan di bawah domain tersebut,
                // sehingga cookie, same-origin policy, dan relative URL semua bekerja dengan benar.
                val emptyHtml = "<html><head></head><body></body></html>"
                webView.loadDataWithBaseURL(
                    baseUrl,       // ← domain asli website komik
                    emptyHtml,     // ← halaman kosong, script diinjeksi via evaluateJavascript
                    "text/html",
                    "UTF-8",
                    null
                )

                // Bersihkan WebView jika coroutine dibatalkan (hindari memory leak)
                cont.invokeOnCancellation {
                    Handler(Looper.getMainLooper()).post {
                        webView.stopLoading()
                        webView.destroy()
                    }
                }
            }
        }
    }

    // ─── Helper private ───────────────────────────────────────────────────────

    /**
     * Membungkus kode ekstensi + call script dalam try-catch agar error JS
     * selalu diteruskan ke Kotlin via Android.sendError().
     */
    private fun buildScript(jsCode: String, callScript: String): String {
        return """
            (function() {
                try {
                    $jsCode
                    
                    $callScript
                } catch (e) {
                    if (window.Android) {
                        window.Android.sendError(String(e));
                    }
                }
            })();
        """.trimIndent()
    }
}
