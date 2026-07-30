package com.lembar.app.engine

import app.cash.quickjs.QuickJs
import java.io.Closeable

class QuickJSEngine : Closeable {
    private var quickJs: QuickJs? = null

    fun init() {
        if (quickJs == null) {
            quickJs = QuickJs.create()
        }
    }

    fun evaluate(script: String): String {
        val instance = quickJs ?: throw IllegalStateException("QuickJS belum diinisialisasi!")
        return try {
            val result = instance.evaluate(script)
            result?.toString() ?: ""
        } catch (e: Exception) {
            "{\"error\": \"Gagal mengeksekusi JS: ${e.localizedMessage}\"}"
        }
    }

    override fun close() {
        quickJs?.close()
        quickJs = null
    }
}
