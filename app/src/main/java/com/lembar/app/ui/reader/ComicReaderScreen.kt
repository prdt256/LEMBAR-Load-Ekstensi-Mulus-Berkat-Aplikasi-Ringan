package com.lembar.app.ui.reader

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.lembar.app.engine.ExtensionRunner
import com.lembar.app.data.HistoryManager
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ComicReaderScreen(
    comicId: String,
    chapterId: String,
    extensionId: String = "",
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val listState = rememberLazyListState()

    var pageUrls by remember { mutableStateOf<List<String>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    var errorMsg by remember { mutableStateOf<String?>(null) }
    var isBarsVisible by remember { mutableStateOf(true) }

    // Hide system bars for immersive reading experience
    val window = (context as? android.app.Activity)?.window
    if (window != null) {
        val insetsController = androidx.core.view.WindowCompat.getInsetsController(window, window.decorView)
        DisposableEffect(isBarsVisible) {
            if (isBarsVisible) {
                insetsController.show(androidx.core.view.WindowInsetsCompat.Type.systemBars())
            } else {
                insetsController.hide(androidx.core.view.WindowInsetsCompat.Type.systemBars())
            }
            onDispose {
                insetsController.show(androidx.core.view.WindowInsetsCompat.Type.systemBars())
            }
        }
    }

    // Load gambar halaman chapter secara dinamis dari ekstensi JS
    LaunchedEffect(chapterId, extensionId) {
        isLoading = true
        errorMsg = null
        if (extensionId.isNotBlank()) {
            val pages = ExtensionRunner.getPageList(context, extensionId, chapterId)
            if (pages.isNotEmpty()) {
                pageUrls = pages
                // Rekam riwayat baca secara otomatis
                HistoryManager.recordRead(
                    comicId = comicId,
                    comicTitle = comicId,     // best-effort; bisa diperbarui nanti
                    coverUrl = "",
                    sourceName = extensionId,
                    extensionId = extensionId,
                    chapterId = chapterId,
                    chapterTitle = chapterId
                )
            } else {
                errorMsg = "Gagal memuat gambar halaman chapter dari ekstensi."
            }
        } else {
            errorMsg = "Extension ID tidak ditemukan."
        }
        isLoading = false
    }

    Box(modifier = Modifier.fillMaxSize().background(Color.Black)) {
        when {
            isLoading -> {
                Column(
                    modifier = Modifier.align(Alignment.Center),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    CircularProgressIndicator(color = Color(0xFF4CAF50))
                    Spacer(Modifier.height(12.dp))
                    Text("Memuat halaman chapter...", color = Color.Gray, fontSize = 13.sp)
                }
            }
            errorMsg != null || pageUrls.isEmpty() -> {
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
                        errorMsg ?: "Halaman chapter tidak ditemukan.",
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
                                val pages = ExtensionRunner.getPageList(context, extensionId, chapterId)
                                if (pages.isNotEmpty()) {
                                    pageUrls = pages
                                } else {
                                    errorMsg = "Gagal memuat gambar halaman chapter."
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
                LazyColumn(
                    state = listState,
                    modifier = Modifier
                        .fillMaxSize()
                        .clickable { isBarsVisible = !isBarsVisible }
                ) {
                    itemsIndexed(pageUrls) { index, url ->
                        AsyncImage(
                            model = url,
                            contentDescription = "Halaman ${index + 1}",
                            contentScale = ContentScale.FillWidth,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(32.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("Akhir Chapter", color = Color.Gray, fontSize = 13.sp)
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
                    Text(
                        "Baca Chapter",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color.White
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.Black.copy(alpha = 0.85f)
                )
            )
        }

        // Bottom Bar (Slider & Info Halaman)
        AnimatedVisibility(
            visible = isBarsVisible && pageUrls.isNotEmpty(),
            enter = fadeIn() + slideInVertically(initialOffsetY = { it }),
            exit = fadeOut() + slideOutVertically(targetOffsetY = { it }),
            modifier = Modifier.align(Alignment.BottomCenter)
        ) {
            Surface(
                color = Color.Black.copy(alpha = 0.85f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    val currentIndex = listState.firstVisibleItemIndex
                    val totalPages = pageUrls.size
                    
                    Text(
                        text = "Halaman ${currentIndex + 1} / $totalPages",
                        fontSize = 12.sp,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                    
                    Slider(
                        value = currentIndex.toFloat(),
                        onValueChange = {
                            scope.launch {
                                listState.scrollToItem(it.toInt())
                            }
                        },
                        valueRange = 0f..maxOf(0f, (totalPages - 1).toFloat()),
                        steps = maxOf(0, totalPages - 2),
                        colors = SliderDefaults.colors(
                            thumbColor = Color(0xFF4CAF50),
                            activeTrackColor = Color(0xFF4CAF50),
                            inactiveTrackColor = Color.DarkGray
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}
