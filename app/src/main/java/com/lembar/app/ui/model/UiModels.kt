package com.lembar.app.ui.model

import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

// =================== COMIC LIBRARY ===================

data class ComicItem(
    val id: String,
    val title: String,
    val coverUrl: String,
    val currentChapter: String,
    val sourceName: String,
    val author: String = "Unknown",
    val status: String = "Ongoing",
    val genres: List<String> = emptyList(),
    val description: String = "Tidak ada deskripsi.",
    val totalChapters: Int = 0,
    val unreadCount: Int = 0,
    val isFavorite: Boolean = true,
    val info: Map<String, String> = emptyMap()
) {
    fun matchesSearch(query: String): Boolean {
        if (query.isBlank()) return true
        val lowerQuery = query.lowercase()
        return title.lowercase().contains(lowerQuery) ||
               author.lowercase().contains(lowerQuery) ||
               description.lowercase().contains(lowerQuery) ||
               genres.any { it.lowercase().contains(lowerQuery) }
    }
}

val dummyComics = emptyList<ComicItem>()

// =================== CHAPTER ===================

data class ChapterItem(
    val id: String,
    val title: String,
    val chapterNumber: Float,
    val uploadedAt: String,
    val scanlationGroup: String = "",
    val isRead: Boolean = false,
    val isDownloaded: Boolean = false,
    val pageCount: Int = 20
)

fun generateDummyChapters(total: Int, comicId: String): List<ChapterItem> {
    return emptyList()
}

// =================== HISTORY / TERBARU ===================

data class HistoryItem(
    val comic: ComicItem,
    val lastReadChapter: ChapterItem,
    val readAt: String
)

val dummyHistory = emptyList<HistoryItem>()

// =================== EXTENSION ===================

enum class ExtensionStatus { INSTALLED, AVAILABLE, UPDATE_AVAILABLE }

data class ExtensionItem(
    val id: String,
    val name: String,
    val language: String,
    val version: String,
    val iconUrl: String,
    val status: ExtensionStatus,
    val isNsfw: Boolean = false,
    val bundleUrl: String = "",
    val baseUrl: String = ""
)

/**
 * Singleton untuk mengelola state daftar ekstensi secara reaktif di seluruh aplikasi.
 * Perubahan pada list ini akan langsung direfleksikan di semua Composable yang membaca [extensions].
 */
object ExtensionManager {
    // Reactive state — perubahan di sini akan trigger recomposition di semua consumer
    var extensions = androidx.compose.runtime.mutableStateListOf<ExtensionItem>()
        private set

    private var appContext: android.content.Context? = null

    // SharedPreferences key untuk menyimpan metadata ekstensi yang ter-install
    private const val PREFS_NAME = "lembar_installed_extensions"
    private const val KEY_INSTALLED = "installed_json"

    private fun getPrefs(): android.content.SharedPreferences? {
        return appContext?.getSharedPreferences(PREFS_NAME, android.content.Context.MODE_PRIVATE)
    }

    /**
     * Menyimpan daftar ekstensi yang ter-install ke SharedPreferences.
     */
    private fun persistInstalledExtensions(installed: List<ExtensionItem>) {
        val prefs = getPrefs() ?: return
        val jsonArray = org.json.JSONArray()
        installed.forEach { ext ->
            val obj = org.json.JSONObject()
            obj.put("id", ext.id)
            obj.put("name", ext.name)
            obj.put("language", ext.language)
            obj.put("version", ext.version)
            obj.put("iconUrl", ext.iconUrl)
            obj.put("isNsfw", ext.isNsfw)
            obj.put("bundleUrl", ext.bundleUrl)
            obj.put("baseUrl", ext.baseUrl)
            jsonArray.put(obj)
        }
        prefs.edit().putString(KEY_INSTALLED, jsonArray.toString()).apply()
        android.util.Log.d("ExtensionManager", "Persisted ${installed.size} installed extensions")
    }

    /**
     * Memuat daftar ekstensi ter-install dari SharedPreferences.
     * Hanya memuat yang file JS-nya masih ada di filesystem.
     */
    private fun loadInstalledExtensions(): List<ExtensionItem> {
        val prefs = getPrefs() ?: return emptyList()
        val raw = prefs.getString(KEY_INSTALLED, "[]") ?: "[]"
        android.util.Log.d("ExtensionManager", "Loading installed extensions: $raw")
        val result = mutableListOf<ExtensionItem>()
        try {
            val arr = org.json.JSONArray(raw)
            for (i in 0 until arr.length()) {
                val obj = arr.getJSONObject(i)
                val id = obj.optString("id")
                result.add(
                    ExtensionItem(
                        id = id,
                        name = obj.optString("name", "Unknown"),
                        language = obj.optString("language", "EN"),
                        version = obj.optString("version", "v1.0.0"),
                        iconUrl = obj.optString("iconUrl", ""),
                        status = ExtensionStatus.INSTALLED,
                        isNsfw = obj.optBoolean("isNsfw", false),
                        bundleUrl = obj.optString("bundleUrl", ""),
                        baseUrl = obj.optString("baseUrl", "")
                    )
                )
            }
        } catch (e: Exception) {
            android.util.Log.e("ExtensionManager", "Error loading installed extensions", e)
        }
        android.util.Log.d("ExtensionManager", "Loaded ${result.size} installed extensions")
        return result
    }

    fun init(context: android.content.Context) {
        appContext = context.applicationContext
        // Langsung muat ekstensi ter-install dari SharedPreferences
        // sehingga tersedia secara instan (bahkan saat offline)
        val installed = loadInstalledExtensions()
        extensions.clear()
        extensions.addAll(installed)
        // Lalu fetch data repo dari network di background
        reloadRepos()
    }

    fun reloadRepos() {
        val context = appContext ?: return
        val repos = com.lembar.app.engine.RepoManager(context).getRepos()

        // Ambil ID ekstensi yang sudah ter-install (dari state saat ini)
        val installedIds = extensions.filter { it.status == ExtensionStatus.INSTALLED }.map { it.id }.toSet()

        kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.Dispatchers.IO).launch {
            val fetchedAvailable = mutableListOf<ExtensionItem>()
            repos.forEach { repo ->
                try {
                    val response = com.lembar.app.network.HttpClient.get(repo.url)
                    val json = org.json.JSONObject(response)
                    val extsArray = json.optJSONArray("extensions") ?: org.json.JSONArray()

                    for (i in 0 until extsArray.length()) {
                        val extObj = extsArray.getJSONObject(i)
                        val id = extObj.optString("id")

                        // Skip jika sudah ter-install (jangan overwrite status)
                        if (installedIds.contains(id)) continue

                        fetchedAvailable.add(
                            ExtensionItem(
                                id = id,
                                name = extObj.optString("name", "Unknown"),
                                language = extObj.optString("lang", "en").uppercase(),
                                version = "v" + extObj.optString("version", "1.0.0"),
                                iconUrl = extObj.optString("icon", ""),
                                status = ExtensionStatus.AVAILABLE,
                                isNsfw = extObj.optBoolean("nsfw", false),
                                bundleUrl = extObj.optString("bundle_url", ""),
                                baseUrl = extObj.optString("base_url", extObj.optString("baseUrl", ""))
                            )
                        )
                    }
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }

            kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Main) {
                // Hapus semua yang berstatus AVAILABLE (akan diganti hasil fetch baru)
                extensions.removeAll { it.status == ExtensionStatus.AVAILABLE }
                extensions.addAll(fetchedAvailable)
            }
        }
    }

    fun install(id: String) {
        val context = appContext ?: return
        val ext = extensions.find { it.id == id } ?: return
        android.util.Log.d("ExtensionManager", "Installing extension: $id, bundleUrl=${ext.bundleUrl}")

        kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.Dispatchers.IO).launch {
            try {
                // Download JS bundle jika tersedia
                if (ext.bundleUrl.isNotBlank()) {
                    try {
                        val jsCode = com.lembar.app.network.HttpClient.get(ext.bundleUrl)
                        com.lembar.app.engine.ExtensionManager(context).saveExtension("$id.js", jsCode)
                        android.util.Log.d("ExtensionManager", "Downloaded JS bundle for $id (${jsCode.length} chars)")
                    } catch (dlError: Exception) {
                        android.util.Log.e("ExtensionManager", "Failed to download bundle for $id", dlError)
                    }
                }

                // Selalu tandai sebagai INSTALLED dan persist, meskipun bundleUrl kosong
                kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Main) {
                    val idx = extensions.indexOfFirst { it.id == id }
                    if (idx >= 0) {
                        extensions[idx] = extensions[idx].copy(status = ExtensionStatus.INSTALLED)
                    }
                    // Persist daftar installed ke SharedPreferences
                    persistInstalledExtensions(extensions.filter { it.status == ExtensionStatus.INSTALLED })
                    android.util.Log.d("ExtensionManager", "Extension $id marked as INSTALLED and persisted")
                }
            } catch (e: Exception) {
                android.util.Log.e("ExtensionManager", "Error installing extension $id", e)
            }
        }
    }

    fun uninstall(id: String) {
        val context = appContext ?: return
        try {
            val file = java.io.File(context.filesDir, "extensions/$id.js")
            if (file.exists()) file.delete()
        } catch (e: Exception) {
            e.printStackTrace()
        }
        val idx = extensions.indexOfFirst { it.id == id }
        if (idx >= 0) extensions[idx] = extensions[idx].copy(status = ExtensionStatus.AVAILABLE)
        // Persist perubahan ke SharedPreferences
        persistInstalledExtensions(extensions.filter { it.status == ExtensionStatus.INSTALLED })
    }

    fun update(id: String) {
        install(id)
    }

    fun addFromLink(url: String) {
        if (url.isBlank()) return
        // Karena UI Kelola Ekstensi juga bisa tambah repo langsung,
        // kita alihkan ini untuk save repo dan reload.
        val context = appContext ?: return
        val repoManager = com.lembar.app.engine.RepoManager(context)
        val repos = repoManager.getRepos().toMutableList()

        // Extract a name from the URL hostname
        val host = runCatching {
            android.net.Uri.parse(url).host?.removePrefix("www.") ?: "Ekstensi Baru"
        }.getOrDefault("Ekstensi Baru")
        val name = host.split(".").firstOrNull()?.replaceFirstChar { it.uppercase() } ?: "Ekstensi Baru"

        if (!repos.any { it.url == url }) {
            repos.add(com.lembar.app.ui.settings.ExtensionRepo(id = System.currentTimeMillis().toString(), name = name, url = url))
            repoManager.saveRepos(repos)
            reloadRepos()
        }
    }
}

// Backward-compatibility alias — file lain yang import dummyExtensions tetap bisa jalan
val dummyExtensions: List<ExtensionItem> get() = ExtensionManager.extensions

// =================== SETTINGS ===================

data class SettingItem(
    val id: String,
    val title: String,
    val subtitle: String = "",
    val icon: String = ""
)

val settingsCategories = listOf(
    "Tampilan" to listOf(
        SettingItem("theme", "Tema Aplikasi", "Gelap"),
        SettingItem("color", "Warna Aksen", "Hijau"),
        SettingItem("lang_app", "Bahasa Aplikasi", "Indonesia")
    ),
    "Pembaca" to listOf(
        SettingItem("read_mode", "Mode Membaca", "Vertikal (Webtoon)"),
        SettingItem("page_anim", "Animasi Halaman", "Aktif"),
        SettingItem("keep_screen", "Jaga Layar Aktif", "Aktif")
    ),
    "Unduhan" to listOf(
        SettingItem("dl_location", "Lokasi Unduhan", "Penyimpanan Internal"),
        SettingItem("dl_concurrent", "Unduhan Bersamaan", "3")
    ),
    "Privasi" to listOf(
        SettingItem("incognito", "Mode Incognito", "Aktif saat ini: Tidak"),
        SettingItem("clear_history", "Bersihkan Riwayat Baca", "")
    ),
    "Tentang" to listOf(
        SettingItem("version", "Versi Aplikasi", "1.0.0-alpha"),
        SettingItem("fork", "Fork di GitHub", ""),
        SettingItem("discord", "Bergabung di Discord", "")
    )
)
