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

val dummyComics = listOf(
    ComicItem(
        id = "1", title = "Kingdom", coverUrl = "https://picsum.photos/300/400?random=1",
        currentChapter = "Ch. 780", sourceName = "KomikIndo", author = "Yasuhisa Hara",
        status = "Ongoing", genres = listOf("Action", "Historical", "Military", "Seinen"),
        description = "Petualangan Shin, seorang budak muda yang bermimpi menjadi jenderal terbesar di seluruh daratan China, dan Li Xin, seorang raja yang bercita-cita menyatukan seluruh China.",
        totalChapters = 780, unreadCount = 5
    ),
    ComicItem(
        id = "2", title = "Tomb Raider King", coverUrl = "https://picsum.photos/300/400?random=2",
        currentChapter = "Ch. 382", sourceName = "EZManga", author = "San.G",
        status = "Completed", genres = listOf("Action", "Adventure", "Fantasy"),
        description = "Makam para Dewa muncul di seluruh dunia. Seo Joo-Heon berhasil menjarah semuanya untuk dirinya sendiri.",
        totalChapters = 382, unreadCount = 0
    ),
    ComicItem(
        id = "3", title = "Survival Story of a Sword King", coverUrl = "https://picsum.photos/300/400?random=3",
        currentChapter = "Ch. 210", sourceName = "KomikIndo", author = "WorldTree",
        status = "Ongoing", genres = listOf("Action", "Fantasy", "Manhwa"),
        description = "Seorang pemuda biasa mendapatkan level yang sangat rendah namun memiliki pedang yang luar biasa kuat.",
        totalChapters = 210, unreadCount = 12
    ),
    ComicItem(
        id = "4", title = "The Knight King Who Returned with a God", coverUrl = "https://picsum.photos/300/400?random=4",
        currentChapter = "Ch. 65", sourceName = "EZManga", author = "DanzaeBoots",
        status = "Ongoing", genres = listOf("Action", "Fantasy", "Regression"),
        description = "Raja Ksatria kembali ke masa lalu bersama Dewa untuk menyelamatkan dunia.",
        totalChapters = 65, unreadCount = 3
    ),
    ComicItem(
        id = "5", title = "The Indomitable Martial King", coverUrl = "https://picsum.photos/300/400?random=5",
        currentChapter = "Ch. 40", sourceName = "KomikIndo", author = "Lim Dal-Young",
        status = "Ongoing", genres = listOf("Action", "Martial Arts", "Fantasy"),
        description = "Raja perang yang tak tertaklukkan kembali ke masa lalu untuk membalaskan dendam.",
        totalChapters = 40, unreadCount = 8
    ),
    ComicItem(
        id = "6", title = "Absolute Dominion", coverUrl = "https://picsum.photos/300/400?random=6",
        currentChapter = "Ch. 12", sourceName = "EZManga", author = "Unknown",
        status = "Ongoing", genres = listOf("Action", "Fantasy"),
        description = "Dominasi mutlak atas segala sesuatu.",
        totalChapters = 12, unreadCount = 12
    ),
    ComicItem(
        id = "7", title = "Solo Leveling", coverUrl = "https://picsum.photos/300/400?random=7",
        currentChapter = "Ch. 179", sourceName = "KomikIndo", author = "Chugong",
        status = "Completed", genres = listOf("Action", "Adventure", "Fantasy", "Manhwa"),
        description = "Sung Jin-Woo, hunter E-rank paling lemah, menemukan dungeon misterius yang mengubah hidupnya selamanya.",
        totalChapters = 179, unreadCount = 0
    ),
    ComicItem(
        id = "8", title = "Omniscient Reader", coverUrl = "https://picsum.photos/300/400?random=8",
        currentChapter = "Ch. 135", sourceName = "EZManga", author = "Sing-Shong",
        status = "Ongoing", genres = listOf("Action", "Fantasy", "Regression"),
        description = "Kim Dokja satu-satunya orang yang membaca novel web 'Three Ways to Survive the Apocalypse' hingga selesai — dan sekarang novel itu menjadi kenyataan.",
        totalChapters = 135, unreadCount = 7
    ),
    ComicItem(
        id = "9", title = "Return of the Disaster-Class Hero", coverUrl = "https://picsum.photos/300/400?random=9",
        currentChapter = "Ch. 55", sourceName = "KomikIndo", author = "San.G",
        status = "Ongoing", genres = listOf("Action", "Fantasy"),
        description = "Pahlawan paling kuat yang dikhianati dan dikubur di dungeon kembali 20 tahun kemudian.",
        totalChapters = 55, unreadCount = 2
    ),
    ComicItem(
        id = "10", title = "Player from Today Onwards", coverUrl = "https://picsum.photos/300/400?random=10",
        currentChapter = "Ch. 28", sourceName = "EZManga", author = "Unknown",
        status = "Ongoing", genres = listOf("Action", "Game", "Fantasy"),
        description = "Pemain biasa yang tiba-tiba mendapatkan kemampuan luar biasa dan memulai perjalanan baru.",
        totalChapters = 28, unreadCount = 28
    ),
    ComicItem(
        id = "11", title = "I Am the Sorcerer King", coverUrl = "https://picsum.photos/300/400?random=11",
        currentChapter = "Ch. 120", sourceName = "KomikIndo", author = "Decaspell",
        status = "Completed", genres = listOf("Action", "Fantasy", "Manhwa"),
        description = "Penyihir Raja terkuat lahir kembali untuk menghadapi ancaman monster.",
        totalChapters = 120, unreadCount = 0
    ),
    ComicItem(
        id = "12", title = "Nano Machine", coverUrl = "https://picsum.photos/300/400?random=12",
        currentChapter = "Ch. 197", sourceName = "EZManga", author = "Guem Gang Yeol",
        status = "Ongoing", genres = listOf("Action", "Martial Arts", "Sci-Fi", "Manhwa"),
        description = "Seorang anak yatim piatu dari dunia murim mendapatkan nano machine dari keturunannya di masa depan.",
        totalChapters = 197, unreadCount = 10
    )
)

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
    return (total downTo 1).map { num ->
        ChapterItem(
            id = "${comicId}_ch_$num",
            title = if (num % 5 == 0) "Chapter $num: Pertempuran Besar" else "Chapter $num",
            chapterNumber = num.toFloat(),
            uploadedAt = when {
                num > total - 3 -> "Hari ini"
                num > total - 10 -> "${total - num + 1} hari lalu"
                num > total - 30 -> "${(total - num) / 7 + 1} minggu lalu"
                else -> "${(total - num) / 30 + 1} bulan lalu"
            },
            scanlationGroup = if (num % 2 == 0) "KomikIndo" else "EZManga",
            isRead = num <= total - 5,
            isDownloaded = num > total - 20 && num <= total
        )
    }
}

// =================== HISTORY / TERBARU ===================

data class HistoryItem(
    val comic: ComicItem,
    val lastReadChapter: ChapterItem,
    val readAt: String
)

val dummyHistory = listOf(
    HistoryItem(
        comic = dummyComics[0],
        lastReadChapter = ChapterItem("h1", "Chapter 780", 780f, "", isRead = true),
        readAt = "12 menit lalu"
    ),
    HistoryItem(
        comic = dummyComics[2],
        lastReadChapter = ChapterItem("h2", "Chapter 210", 210f, "", isRead = true),
        readAt = "2 jam lalu"
    ),
    HistoryItem(
        comic = dummyComics[6],
        lastReadChapter = ChapterItem("h3", "Chapter 175", 175f, "", isRead = true),
        readAt = "Kemarin"
    ),
    HistoryItem(
        comic = dummyComics[7],
        lastReadChapter = ChapterItem("h4", "Chapter 130", 130f, "", isRead = true),
        readAt = "Kemarin"
    ),
    HistoryItem(
        comic = dummyComics[11],
        lastReadChapter = ChapterItem("h5", "Chapter 190", 190f, "", isRead = true),
        readAt = "3 hari lalu"
    ),
    HistoryItem(
        comic = dummyComics[4],
        lastReadChapter = ChapterItem("h6", "Chapter 38", 38f, "", isRead = true),
        readAt = "1 minggu lalu"
    )
)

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

val dummyExtensions = listOf(
    ExtensionItem("1", "Kiryuu", "ID", "v1.4.9", "https://picsum.photos/50/50?random=21", ExtensionStatus.INSTALLED),
    ExtensionItem("2", "Komiku", "ID", "v1.2.3", "https://picsum.photos/50/50?random=22", ExtensionStatus.INSTALLED),
    ExtensionItem("3", "Asura Scans", "EN", "v1.1.0", "https://picsum.photos/50/50?random=23", ExtensionStatus.INSTALLED),
    ExtensionItem("4", "Flame Scans", "EN", "v1.0.5", "https://picsum.photos/50/50?random=24", ExtensionStatus.INSTALLED, isNsfw = false),
    ExtensionItem("5", "MangaPlus", "EN", "v2.0.1", "https://picsum.photos/50/50?random=25", ExtensionStatus.UPDATE_AVAILABLE),
    ExtensionItem("6", "MangaKakalot", "EN", "v3.5.2", "https://picsum.photos/50/50?random=26", ExtensionStatus.AVAILABLE),
    ExtensionItem("7", "LumosKomik", "ID", "v1.0.0", "https://picsum.photos/50/50?random=27", ExtensionStatus.AVAILABLE),
    ExtensionItem("8", "MG Komik", "ID", "v1.1.1", "https://picsum.photos/50/50?random=28", ExtensionStatus.AVAILABLE),
    ExtensionItem("9", "Webtoon", "EN", "v2.3.0", "https://picsum.photos/50/50?random=29", ExtensionStatus.AVAILABLE),
    ExtensionItem("10", "MangaDex", "EN", "v5.0.0", "https://picsum.photos/50/50?random=30", ExtensionStatus.AVAILABLE)
)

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
