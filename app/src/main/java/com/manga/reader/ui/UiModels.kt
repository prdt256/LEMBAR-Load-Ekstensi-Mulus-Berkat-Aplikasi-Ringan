package com.lembar.app.ui.model

// Model Data Komik untuk UI
data class ComicItem(
    val id: String,
    val title: String,
    val coverUrl: String,
    val currentChapter: String,
    val sourceName: String
)

// Model Data Chapter
data class ChapterItem(
    val id: String,
    val number: String,
    val title: String,
    val releaseDate: String
)

// Dummy Data Komik buat Ngetes Tampilan
val dummyComics = listOf(
    ComicItem(
        id = "1",
        title = "Solo Leveling: Ragnarok",
        coverUrl = "https://picsum.photos/300/400?random=1",
        currentChapter = "Ch. 34",
        sourceName = "KomikIndo"
    ),
    ComicItem(
        id = "2",
        title = "One Piece",
        coverUrl = "https://picsum.photos/300/400?random=2",
        currentChapter = "Ch. 1115",
        sourceName = "EZManga"
    ),
    ComicItem(
        id = "3",
        title = "Tower of God",
        coverUrl = "https://picsum.photos/300/400?random=3",
        currentChapter = "Ch. 620",
        sourceName = "KomikIndo"
    ),
    ComicItem(
        id = "4",
        title = "Jujutsu Kaisen",
        coverUrl = "https://picsum.photos/300/400?random=4",
        currentChapter = "Ch. 260",
        sourceName = "EZManga"
    )
)