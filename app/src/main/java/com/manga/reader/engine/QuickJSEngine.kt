package com.lembar.app.engine

import app.cash.quickjs.QuickJs
import java.io.Closeable

/**
 * QuickJSEngine bertindak sebagai jembatan eksekusi JavaScript di Android.
 * Engine ini mengisolasi proses scraping agar super ringan dan tidak bocor memori.
 */
class QuickJSEngine : Closeable {

    private var quickJs: QuickJs? = null

    /**
     * Inisialisasi instance QuickJS.
     */
    fun init() {
        if (quickJs == null) {
            quickJs = QuickJs.create()
        }
    }

    /**
     * Mengeksekusi string kode JavaScript dan mengembalikan hasilnya.
     */
    fun evaluate(script: String): String {
        val instance = quickJs ?: throw IllegalStateException("QuickJS belum diinisialisasi! Panggil init() dulu.")
        return try {
            val result = instance.evaluate(script)
            result?.toString() ?: ""
        } catch (e: Exception) {
            "{\"error\": \"Gagal mengeksekusi JS: ${e.localizedMessage}\"}"
        }
    }

    /**
     * Menutup engine & membersihkan alokasi memori di RAM.
     * Sangat krusial dipanggil saat halaman ditutup biar aplikasi anti-lag!
     */
    override fun close() {
        quickJs?.close()
        quickJs = null
    }
}