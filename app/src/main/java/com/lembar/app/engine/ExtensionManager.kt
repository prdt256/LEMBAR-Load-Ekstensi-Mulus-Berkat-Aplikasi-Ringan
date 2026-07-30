package com.lembar.app.engine

import android.content.Context
import java.io.File

class ExtensionManager(private val context: Context) {
    private val extensionDir: File
        get() {
            val dir = File(context.filesDir, "extensions")
            if (!dir.exists()) dir.mkdirs()
            return dir
        }

    fun saveExtension(fileName: String, jsCode: String) {
        File(extensionDir, fileName).writeText(jsCode)
    }

    fun getExtensionCode(fileName: String): String? {
        val file = File(extensionDir, fileName)
        return if (file.exists()) file.readText() else null
    }
}
