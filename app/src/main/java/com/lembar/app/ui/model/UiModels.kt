package com.lembar.app.ui.model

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
    val isFavorite: Boolean = true
)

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
    val isNsfw: Boolean = false
)

/**
 * Singleton untuk mengelola state daftar ekstensi secara reaktif di seluruh aplikasi.
 * Perubahan pada list ini akan langsung direfleksikan di semua Composable yang membaca [extensions].
 */
object ExtensionManager {
    private val _initialExtensions = emptyList<ExtensionItem>()

    // Reactive state — perubahan di sini akan trigger recomposition di semua consumer
    var extensions = androidx.compose.runtime.mutableStateListOf<ExtensionItem>().also {
        it.addAll(_initialExtensions)
    }
        private set

    fun install(id: String) {
        val idx = extensions.indexOfFirst { it.id == id }
        if (idx >= 0) extensions[idx] = extensions[idx].copy(status = ExtensionStatus.INSTALLED)
    }

    fun uninstall(id: String) {
        val idx = extensions.indexOfFirst { it.id == id }
        if (idx >= 0) extensions[idx] = extensions[idx].copy(status = ExtensionStatus.AVAILABLE)
    }

    fun update(id: String) {
        val idx = extensions.indexOfFirst { it.id == id }
        if (idx >= 0) extensions[idx] = extensions[idx].copy(status = ExtensionStatus.INSTALLED)
    }

    fun addFromLink(url: String) {
        if (url.isBlank()) return
        // Extract a name from the URL hostname
        val host = runCatching {
            android.net.Uri.parse(url).host?.removePrefix("www.") ?: "Ekstensi Baru"
        }.getOrDefault("Ekstensi Baru")
        val name = host.split(".").firstOrNull()?.replaceFirstChar { it.uppercase() } ?: "Ekstensi Baru"
        val newId = (extensions.size + 100).toString()
        extensions.add(
            ExtensionItem(
                id = newId,
                name = name,
                language = "ID",
                version = "v1.0.0",
                iconUrl = "https://picsum.photos/50/50?random=${newId}",
                status = ExtensionStatus.INSTALLED
            )
        )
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
