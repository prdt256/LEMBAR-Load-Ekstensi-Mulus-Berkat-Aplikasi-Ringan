package com.lembar.app.ui.reader

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.NavigateBefore
import androidx.compose.material.icons.automirrored.filled.NavigateNext
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.lembar.app.ui.model.ChapterItem
import com.lembar.app.ui.model.ComicItem
import com.lembar.app.ui.model.dummyComics
import com.lembar.app.ui.model.generateDummyChapters

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ComicReaderScreen(
    comicId: String,
    chapterId: String,
    onBack: () -> Unit
) {
    val comic = dummyComics.find { it.id == comicId } ?: dummyComics.first()
    val chapters = remember(comicId) { generateDummyChapters(comic.totalChapters, comicId) }
    val chapter = chapters.find { it.id == chapterId } ?: chapters.first()
    val context = LocalContext.current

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

    var isBarsVisible by remember { mutableStateOf(true) }
    val listState = rememberLazyListState()

    // Dummy pages: use picsum with different seeds for each "page"
    val pageUrls = remember(chapterId) {
        (1..chapter.pageCount).map { page ->
            "https://picsum.photos/800/1200?random=${comicId.hashCode() + chapter.chapterNumber.toInt() + page}"
        }
    }

    Box(modifier = Modifier.fillMaxSize().background(Color.Black)) {
        // Reader content
        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize().clickable { isBarsVisible = !isBarsVisible }
        ) {
            items(pageUrls.size) { index ->
                AsyncImage(
                    model = pageUrls[index],
                    contentDescription = "Halaman ${index + 1}",
                    contentScale = ContentScale.FillWidth,
                    modifier = Modifier.fillMaxWidth()
                )
            }
            item {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(32.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("Akhir Chapter", color = Color.Gray, fontSize = 14.sp)
                    Spacer(Modifier.height(16.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        OutlinedButton(onClick = { /* TODO: prev chapter */ }) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Chapter Sebelumnya", fontSize = 13.sp)
                        }
                        Button(
                            onClick = { /* TODO: next chapter */ },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4CAF50))
                        ) {
                            Text("Chapter Berikutnya", fontSize = 13.sp)
                            Spacer(Modifier.width(4.dp))
                            Icon(Icons.AutoMirrored.Filled.ArrowForward, null, modifier = Modifier.size(16.dp))
                        }
                    }
                }
            }
        }

        // Top Bar
        AnimatedVisibility(
            visible = isBarsVisible,
            enter = fadeIn() + slideInVertically(),
            exit = fadeOut() + slideOutVertically(),
            modifier = Modifier.align(Alignment.TopCenter)
        ) {
            TopAppBar(
                title = {
                    Column {
                        Text(comic.title, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
                        Text(chapter.title, fontSize = 11.sp, color = Color.Gray, maxLines = 1)
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali")
                    }
                },
                actions = {
                    IconButton(onClick = {
                        val intent = android.content.Intent(
                            android.content.Intent.ACTION_VIEW,
                            android.net.Uri.parse(sourceUrl)
                        )
                        context.startActivity(intent)
                    }) {
                        Icon(Icons.Default.OpenInBrowser, contentDescription = "Buka di Browser")
                    }
                    IconButton(onClick = { /* TODO: bookmark */ }) {
                        Icon(Icons.Default.BookmarkBorder, null)
                    }
                    IconButton(onClick = { /* TODO: settings */ }) {
                        Icon(Icons.Default.Settings, null)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.Black.copy(alpha = 0.85f)
                )
            )
        }

        // Bottom Bar
        AnimatedVisibility(
            visible = isBarsVisible,
            enter = fadeIn() + slideInVertically(initialOffsetY = { it }),
            exit = fadeOut() + slideOutVertically(targetOffsetY = { it }),
            modifier = Modifier.align(Alignment.BottomCenter)
        ) {
            BottomAppBar(
                containerColor = Color.Black.copy(alpha = 0.85f)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    IconButton(onClick = { /* TODO: prev chapter */ }) {
                        Icon(Icons.AutoMirrored.Filled.NavigateBefore, null)
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(chapter.title, fontSize = 12.sp, color = Color.LightGray, maxLines = 1)
                        Text("${chapter.pageCount} halaman", fontSize = 10.sp, color = Color.Gray)
                    }
                    IconButton(onClick = { /* TODO: next chapter */ }) {
                        Icon(Icons.AutoMirrored.Filled.NavigateNext, null)
                    }
                }
            }
        }
    }
}
