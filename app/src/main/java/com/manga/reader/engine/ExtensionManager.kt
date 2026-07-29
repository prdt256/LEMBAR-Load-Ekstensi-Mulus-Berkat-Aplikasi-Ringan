package com.lembar.app.engine

import android.content.Context
import java.io.File

/**
 * Metadata dasar untuk Ekstensi Komik
 */
data class ExtensionInfo(
    val id: String,         // Contoh: "komikindo", "ezmanga"
    val name: String,       // Contoh: "KomikIndo", "EZManga"
    val lang: String,       // Contoh: "id", "en"
    val fileName: String    // Contoh: "komikindo.js"
)

/**
 * ExtensionManager bertugas mengelola siklus hidup file JavaScript (.js)
 * di dalam penyimpanan lokal HP (internal storage).
 */
class ExtensionManager(private val context: Context) {

    // Folder khusus penyimpanan file .js di internal app (/data/data/com.lembar.app/files/extensions)
    private val extensionDir: File
        get() {
            val dir = File(context.filesDir, "extensions")
            if (!dir.exists()) {
                dir.mkdirs()
            }
            return dir
        }

    /**
     * Menyimpan kode JavaScript ekstensi ke file lokal HP.
     */
    fun saveExtension(fileName: String, jsCode: String) {
        val file = File(extensionDir, fileName)
        file.writeText(jsCode)
    }

    /**
     * Membaca isi kode JavaScript dari file ekstensi lokal.
     */
    fun getExtensionCode(fileName: String): String? {
        val file = File(extensionDir, fileName)
        return if (file.exists()) file.readText() else null
    }

    /**
     * Mendapatkan daftar semua file ekstensi .js yang sudah terpasang di HP.
     */
    fun getInstalledExtensions(): List<File> {
        return extensionDir.listFiles { _, name -> name.endsWith(".js") }?.toList() ?: emptyList()
    }

    /**
     * Menghapus file ekstensi.
     */
    fun deleteExtension(fileName: String): Boolean {
        val file = File(extensionDir, fileName)
        return if (file.exists()) file.delete() else false
    }
}