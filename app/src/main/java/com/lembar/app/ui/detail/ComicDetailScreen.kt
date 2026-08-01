package com.lembar.app.ui.detail

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.lembar.app.ui.model.ChapterItem
import com.lembar.app.ui.model.ComicItem
import com.lembar.app.ui.model.dummyComics
import com.lembar.app.ui.model.generateDummyChapters

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ComicDetailScreen(
    comicId: String,
    onBack: () -> Unit,
    onChapterClick: (ComicItem, ChapterItem) -> Unit = { _, _ -> }
) {
    val comic = dummyComics.find { it.id == comicId } ?: dummyComics.first()
    val chapters = remember(comicId) { generateDummyChapters(comic.totalChapters, comicId) }
    var isFavorite by remember { mutableStateOf(comic.isFavorite) }
    var isDescriptionExpanded by remember { mutableStateOf(false) }
    val context = LocalContext.current

    // Peta URL sumber berdasarkan nama ekstensi
    val sourceUrl = remember(comic.sourceName) {
        when (comic.sourceName) {
            "Kiryuu"       -> "https://kiryuu.org"
            "Komiku"       -> "https://komiku.id"
            "Asura Scans"  -> "https://asuracomic.net"
            "Flame Scans"  -> "https://flamescans.org"
            "MangaPlus"    -> "https://mangaplus.shueisha.co.jp"
            "MangaKakalot" -> "https://mangakakalot.com"
            "LumosKomik"   -> "https://lumoskomik.xyz"
            "MG Komik"     -> "https://mgkomik.com"
            "Webtoon"      -> "https://www.webtoons.com"
            "MangaDex"     -> "https://mangadex.org"
            "EZManga"      -> "https://ezmanga.net"
            else -> "https://www.google.com/search?q=${android.net.Uri.encode(comic.title + " " + comic.sourceName)}"
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali")
                    }
                },
                actions = {
                    IconButton(onClick = { /* TODO: Share */ }) {
                        Icon(Icons.Default.Share, contentDescription = "Bagikan")
                    }
                    IconButton(onClick = {
                        val intent = android.content.Intent(
                            android.content.Intent.ACTION_VIEW,
                            android.net.Uri.parse(sourceUrl)
                        )
                        context.startActivity(intent)
                    }) {
                        Icon(Icons.Default.OpenInBrowser, contentDescription = "Buka di Browser")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.Transparent
                )
            )
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(paddingValues)
        ) {
            // Hero section
            item {
                Box(
                    modifier = Modifier.fillMaxWidth().height(280.dp)
                ) {
                    // Blurred background
                    AsyncImage(
                        model = comic.coverUrl,
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(modifier = Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.7f)))

                    Row(
                        modifier = Modifier.align(Alignment.BottomStart).padding(16.dp),
                        verticalAlignment = Alignment.Bottom
                    ) {
                        AsyncImage(
                            model = comic.coverUrl,
                            contentDescription = comic.title,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(width = 100.dp, height = 150.dp)
                                .clip(RoundedCornerShape(8.dp))
                        )
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                comic.title,
                                fontWeight = FontWeight.Bold,
                                fontSize = 18.sp,
                                color = Color.White,
                                maxLines = 3,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(Modifier.height(6.dp))
                            Text(comic.author, fontSize = 13.sp, color = Color.White.copy(alpha = 0.8f))
                            Spacer(Modifier.height(4.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Surface(
                                    color = when (comic.status) {
                                        "Ongoing" -> Color(0xFF4CAF50).copy(alpha = 0.2f)
                                        else -> Color(0xFF2196F3).copy(alpha = 0.2f)
                                    },
                                    shape = RoundedCornerShape(4.dp)
                                ) {
                                    Text(
                                        comic.status,
                                        fontSize = 10.sp,
                                        color = when (comic.status) {
                                            "Ongoing" -> Color(0xFF4CAF50)
                                            else -> Color(0xFF64B5F6)
                                        },
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                                Spacer(Modifier.width(8.dp))
                                Text(comic.sourceName, fontSize = 11.sp, color = Color.Gray)
                            }
                        }
                    }
                }
            }

            // Action Buttons
            item {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = { isFavorite = !isFavorite },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isFavorite) Color(0xFF4CAF50) else Color.DarkGray
                        )
                    ) {
                        Icon(
                            if (isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                            null, modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(if (isFavorite) "Favorit" else "Tambah ke Pustaka", fontSize = 13.sp)
                    }
                    Button(
                        onClick = { /* TODO: Tracking */ },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(containerColor = Color.DarkGray)
                    ) {
                        Icon(Icons.Default.Sync, null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Lacak", fontSize = 13.sp)
                    }
                }
            }

            // Description
            item {
                Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                    Text(
                        comic.description,
                        fontSize = 13.sp,
                        color = Color.LightGray,
                        maxLines = if (isDescriptionExpanded) Int.MAX_VALUE else 3,
                        overflow = TextOverflow.Ellipsis
                    )
                    TextButton(onClick = { isDescriptionExpanded = !isDescriptionExpanded }) {
                        Text(
                            if (isDescriptionExpanded) "Lebih sedikit" else "Selengkapnya",
                            color = Color(0xFF4CAF50), fontSize = 12.sp
                        )
                    }
                }
            }

            // Genres
            item {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp).padding(bottom = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    comic.genres.take(4).forEach { genre ->
                        Surface(
                            color = Color.White.copy(alpha = 0.1f),
                            shape = RoundedCornerShape(4.dp)
                        ) {
                            Text(
                                genre, fontSize = 11.sp, color = Color.LightGray,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
            }

            // Chapter header
            item {
                HorizontalDivider(color = Color.White.copy(alpha = 0.08f))
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "${chapters.size} Chapter",
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(onClick = { /* TODO: Filter chapters */ }) {
                        Icon(Icons.Default.FilterList, null, tint = Color.Gray)
                    }
                }
            }

            // Chapters list
            items(chapters.take(30)) { chapter ->
                ChapterRow(
                    chapter = chapter,
                    onClick = { onChapterClick(comic, chapter) }
                )
            }

            if (chapters.size > 30) {
                item {
                    Box(modifier = Modifier.fillMaxWidth().padding(16.dp), contentAlignment = Alignment.Center) {
                        TextButton(onClick = { /* TODO: Show all */ }) {
                            Text("Lihat semua ${chapters.size} chapter", color = Color(0xFF4CAF50))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ChapterRow(chapter: ChapterItem, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                chapter.title,
                fontSize = 13.sp,
                color = if (chapter.isRead) Color.Gray else Color.White,
                fontWeight = if (!chapter.isRead) FontWeight.SemiBold else FontWeight.Normal,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(2.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (chapter.scanlationGroup.isNotEmpty()) {
                    Text(chapter.scanlationGroup, fontSize = 11.sp, color = Color.Gray)
                    Text(" · ", fontSize = 11.sp, color = Color.Gray)
                }
                Text(chapter.uploadedAt, fontSize = 11.sp, color = Color.Gray)
            }
        }
    }
    HorizontalDivider(color = Color.White.copy(alpha = 0.05f), modifier = Modifier.padding(horizontal = 16.dp))
}
