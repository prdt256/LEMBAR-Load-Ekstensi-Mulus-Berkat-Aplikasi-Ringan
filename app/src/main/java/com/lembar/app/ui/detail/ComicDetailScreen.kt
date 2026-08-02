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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.lembar.app.data.LibraryManager
import com.lembar.app.engine.ComicDetailData
import com.lembar.app.engine.ExtensionRunner
import com.lembar.app.ui.model.ChapterItem
import com.lembar.app.ui.model.ComicItem
import com.lembar.app.ui.model.ExtensionManager
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ComicDetailScreen(
    comicId: String,
    extensionId: String = "",
    onBack: () -> Unit,
    onChapterClick: (ChapterItem) -> Unit = {},
    onOpenWebView: (url: String, title: String) -> Unit = { _, _ -> }
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var detailData by remember { mutableStateOf<ComicDetailData?>(null) }
    var isLoading by remember { mutableStateOf(true) }
    var errorMsg by remember { mutableStateOf<String?>(null) }
    var isDescriptionExpanded by remember { mutableStateOf(false) }

    // Ambil baseUrl dari ExtensionManager
    val baseUrl = remember(extensionId) {
        ExtensionManager.extensions
            .find { it.id == extensionId }
            ?.baseUrl
            ?.takeIf { it.isNotBlank() }
            ?: ""
    }

    // Load detail komik secara dinamis dari ekstensi JS
    LaunchedEffect(comicId, extensionId) {
        isLoading = true
        errorMsg = null
        if (extensionId.isNotBlank()) {
            val res = ExtensionRunner.getDetail(context, extensionId, comicId)
            if (res != null) {
                detailData = res
            } else {
                errorMsg = "Gagal mengambil detail komik dari ekstensi."
            }
        } else {
            errorMsg = "ID Ekstensi tidak valid."
        }
        isLoading = false
    }

    val comic = detailData?.comic
    val chapters = detailData?.chapters ?: emptyList()

    // Check apakah komik ini sudah ada di pustaka
    val isFavorite = comic != null && LibraryManager.isInLibrary(comic.id, comic.sourceName)

    Scaffold(
        containerColor = Color.Black,
        topBar = {
            TopAppBar(
                title = { Text(comic?.title ?: "", maxLines = 1, overflow = TextOverflow.Ellipsis) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali")
                    }
                },
                actions = {
                    // Mode WebView — buka halaman asli
                    if (baseUrl.isNotBlank() && comicId.isNotBlank()) {
                        IconButton(onClick = {
                            val fullUrl = "${baseUrl.trimEnd('/')}/${comicId.trimStart('/')}"
                            onOpenWebView(fullUrl, comic?.title ?: "Web")
                        }) {
                            Icon(Icons.Default.OpenInBrowser, contentDescription = "Buka di Web")
                        }
                    }
                    IconButton(onClick = {
                        val shareIntent = android.content.Intent().apply {
                            action = android.content.Intent.ACTION_SEND
                            putExtra(android.content.Intent.EXTRA_TEXT, "${comic?.title ?: comicId}")
                            type = "text/plain"
                        }
                        context.startActivity(android.content.Intent.createChooser(shareIntent, "Bagikan Komik"))
                    }) {
                        Icon(Icons.Default.Share, contentDescription = "Bagikan")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.Black,
                    titleContentColor = Color.White,
                    navigationIconContentColor = Color.White,
                    actionIconContentColor = Color.White
                )
            )
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            when {
                isLoading -> {
                    Column(
                        modifier = Modifier.align(Alignment.Center),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        CircularProgressIndicator(color = Color(0xFF4CAF50))
                        Spacer(Modifier.height(12.dp))
                        Text("Memuat detail komik...", color = Color.Gray, fontSize = 13.sp)
                    }
                }
                errorMsg != null || comic == null -> {
                    Column(
                        modifier = Modifier
                            .align(Alignment.Center)
                            .padding(32.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            Icons.Default.ErrorOutline,
                            contentDescription = null,
                            tint = Color(0xFFE57373),
                            modifier = Modifier.size(56.dp)
                        )
                        Spacer(Modifier.height(12.dp))
                        Text(
                            errorMsg ?: "Detail komik tidak ditemukan.",
                            color = Color.Gray,
                            fontSize = 13.sp,
                            textAlign = TextAlign.Center
                        )
                        Spacer(Modifier.height(16.dp))
                        Button(
                            onClick = {
                                scope.launch {
                                    isLoading = true
                                    errorMsg = null
                                    val res = ExtensionRunner.getDetail(context, extensionId, comicId)
                                    if (res != null) {
                                        detailData = res
                                    } else {
                                        errorMsg = "Gagal mengambil detail komik."
                                    }
                                    isLoading = false
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4CAF50))
                        ) {
                            Text("Coba Lagi")
                        }
                    }
                }
                else -> {
                    LazyColumn(modifier = Modifier.fillMaxSize()) {
                        // Hero section
                        item {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(260.dp)
                            ) {
                                AsyncImage(
                                    model = comic.coverUrl,
                                    contentDescription = null,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(Color.Black.copy(alpha = 0.75f))
                                )

                                Row(
                                    modifier = Modifier
                                        .align(Alignment.BottomStart)
                                        .padding(16.dp),
                                    verticalAlignment = Alignment.Bottom
                                ) {
                                    AsyncImage(
                                        model = comic.coverUrl,
                                        contentDescription = comic.title,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier
                                            .size(width = 100.dp, height = 140.dp)
                                            .clip(RoundedCornerShape(8.dp))
                                    )
                                    Spacer(Modifier.width(14.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            comic.title,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 17.sp,
                                            color = Color.White,
                                            maxLines = 3,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Spacer(Modifier.height(4.dp))
                                        Text(
                                            comic.author.ifBlank { "Penulis Tidak Diketahui" },
                                            fontSize = 12.sp,
                                            color = Color.White.copy(alpha = 0.8f)
                                        )
                                        Spacer(Modifier.height(6.dp))
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Surface(
                                                color = when (comic.status.lowercase()) {
                                                    "ongoing", "berjalan" -> Color(0xFF4CAF50).copy(alpha = 0.2f)
                                                    else -> Color(0xFF2196F3).copy(alpha = 0.2f)
                                                },
                                                shape = RoundedCornerShape(4.dp)
                                            ) {
                                                Text(
                                                    comic.status.replaceFirstChar { it.uppercase() },
                                                    fontSize = 10.sp,
                                                    color = when (comic.status.lowercase()) {
                                                        "ongoing", "berjalan" -> Color(0xFF4CAF50)
                                                        else -> Color(0xFF64B5F6)
                                                    },
                                                    fontWeight = FontWeight.Bold,
                                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                                )
                                            }
                                            Spacer(Modifier.width(8.dp))
                                            Text(extensionId, fontSize = 11.sp, color = Color.Gray)
                                        }
                                    }
                                }
                            }
                        }

                        // Action Buttons
                        item {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 12.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Button(
                                    onClick = {
                                        if (isFavorite) {
                                            LibraryManager.removeFromLibrary(comic.id, comic.sourceName)
                                        } else {
                                            LibraryManager.addToLibrary(
                                                comic.copy(sourceName = extensionId)
                                            )
                                        }
                                    },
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
                                    Text(if (isFavorite) "Di Pustaka" else "Tambah Pustaka", fontSize = 13.sp)
                                }
                                // Mode WebView Button
                                if (baseUrl.isNotBlank()) {
                                    OutlinedButton(
                                        onClick = {
                                            val fullUrl = "${baseUrl.trimEnd('/')}/${comicId.trimStart('/')}"
                                            onOpenWebView(fullUrl, comic.title)
                                        },
                                        modifier = Modifier.weight(1f),
                                        border = ButtonDefaults.outlinedButtonBorder.copy(
                                            brush = androidx.compose.ui.graphics.SolidColor(Color(0xFF4CAF50))
                                        )
                                    ) {
                                        Icon(Icons.Default.Language, null, modifier = Modifier.size(16.dp), tint = Color(0xFF4CAF50))
                                        Spacer(Modifier.width(6.dp))
                                        Text("Mode Web", fontSize = 13.sp, color = Color(0xFF4CAF50))
                                    }
                                }
                            }
                        }

                        // Description
                        item {
                            Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)) {
                                Text(
                                    comic.description,
                                    fontSize = 13.sp,
                                    color = Color.LightGray,
                                    maxLines = if (isDescriptionExpanded) Int.MAX_VALUE else 3,
                                    overflow = TextOverflow.Ellipsis,
                                    lineHeight = 18.sp
                                )
                                TextButton(
                                    onClick = { isDescriptionExpanded = !isDescriptionExpanded },
                                    contentPadding = PaddingValues(0.dp)
                                ) {
                                    Text(
                                        if (isDescriptionExpanded) "Lebih sedikit" else "Selengkapnya",
                                        color = Color(0xFF4CAF50), fontSize = 12.sp
                                    )
                                }
                            }
                        }

                        // Info Metadata
                        if (comic.info.isNotEmpty()) {
                            item {
                                Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
                                    comic.info.forEach { (key, value) ->
                                        Row(modifier = Modifier.padding(bottom = 4.dp)) {
                                            Text(
                                                "$key: ",
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 12.sp,
                                                color = Color.Gray,
                                                modifier = Modifier.width(100.dp)
                                            )
                                            Text(
                                                value,
                                                fontSize = 12.sp,
                                                color = Color.LightGray
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        // Genres
                        if (comic.genres.isNotEmpty()) {
                            item {
                                Row(
                                    modifier = Modifier
                                        .padding(horizontal = 16.dp)
                                        .padding(bottom = 12.dp),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    comic.genres.take(5).forEach { genre ->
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
                        }

                        // Chapter Header
                        item {
                            HorizontalDivider(color = Color.White.copy(alpha = 0.08f))
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    "${chapters.size} Chapter Tersedia",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp,
                                    color = Color.White,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }

                        // Chapters list
                        items(chapters) { chapter ->
                            ChapterRow(
                                chapter = chapter,
                                onClick = { onChapterClick(chapter) }
                            )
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
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                chapter.title,
                fontSize = 14.sp,
                color = Color.White,
                fontWeight = FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (chapter.uploadedAt.isNotBlank()) {
                Spacer(Modifier.height(2.dp))
                Text(chapter.uploadedAt, fontSize = 11.sp, color = Color.Gray)
            }
        }
        Icon(
            Icons.Default.ChevronRight,
            contentDescription = null,
            tint = Color.Gray,
            modifier = Modifier.size(18.dp)
        )
    }
    HorizontalDivider(
        color = Color.White.copy(alpha = 0.05f),
        modifier = Modifier.padding(horizontal = 16.dp)
    )
}
