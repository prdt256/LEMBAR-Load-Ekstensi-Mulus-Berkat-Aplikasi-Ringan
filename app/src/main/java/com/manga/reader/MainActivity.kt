package com.lembar.app

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import com.lembar.app.engine.ExtensionManager
import com.lembar.app.engine.QuickJSEngine

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val extensionManager = ExtensionManager(this)

        // 1. Contoh file komikindo.js (Bahasa Indonesia)
        val komikIndoCode = """
            const extension = {
                id: 'komikindo',
                name: 'KomikIndo',
                lang: 'id',
                baseUrl: 'https://komikindo.tv'
            };
            function getExtensionName() { return extension.name + ' (' + extension.lang.toUpperCase() + ')'; }
        """.trimIndent()

        // 2. Contoh file ezmanga.js (Bahasa Inggris)
        val ezMangaCode = """
            const extension = {
                id: 'ezmanga',
                name: 'EZManga',
                lang: 'en',
                baseUrl: 'https://ezmanga.org'
            };
            function getExtensionName() { return extension.name + ' (' + extension.lang.toUpperCase() + ')'; }
        """.trimIndent()

        // Simpan ke memori internal HP
        extensionManager.saveExtension("komikindo.js", komikIndoCode)
        extensionManager.saveExtension("ezmanga.js", ezMangaCode)

        // Tes Load & Eksekusi lewat QuickJS Engine
        val jsEngine = QuickJSEngine()
        jsEngine.init()

        val loadedCode = extensionManager.getExtensionCode("komikindo.js") ?: ""
        jsEngine.evaluate(loadedCode)
        val extName = jsEngine.evaluate("getExtensionName()")

        Log.d("LEMBAR_TEST", "Ekstensi Terpasang: $extName")

        jsEngine.close()
    }
}