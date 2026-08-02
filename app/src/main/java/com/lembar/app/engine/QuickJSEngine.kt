package com.lembar.app.engine

/**
 * QuickJSEngine sudah TIDAK DIGUNAKAN LAGI sejak migrasi ke WebViewEngine.
 *
 * WebViewEngine memberikan:
 * ─ Full DOM support (document.querySelector, etc.)
 * ─ Cloudflare bypass via Chromium native
 * ─ loadDataWithBaseURL untuk domain identity yang benar
 *
 * File ini dijaga agar tidak terjadi compile error jika ada import lama.
 * Hapus file ini jika sudah tidak ada referensi sama sekali.
 *
 * @see WebViewEngine
 * @see ExtensionRunner
 */
@Deprecated("Gunakan WebViewEngine sebagai pengganti.", level = DeprecationLevel.ERROR)
class QuickJSEngine
