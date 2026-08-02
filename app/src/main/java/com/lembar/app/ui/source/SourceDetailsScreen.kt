package com.lembar.app.ui.source

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

import com.lembar.app.engine.ExtensionRunner
import com.lembar.app.ui.components.ComicCardJ2K
import com.lembar.app.ui.model.ComicItem
import com.lembar.app.ui.model.ExtensionManager
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SourceDetailsScreen(
    extensionId: String,
    onBack: () -> Unit,
    onComicClick: (ComicItem) -> Unit = {},
    onBrowseWebsite: (url: String, title: String) -> Unit = { _, _ -> }
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val extension = remember(extensionId) {
        ExtensionManager.extensions.find { it.id == extensionId }
    }

    var searchQuery by remember { mutableStateOf("") }
    var isSearchActive by remember { mutableStateOf(false) }

    var comics by remember { mutableStateOf<List<ComicItem>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    var errorMsg by remember { mutableStateOf<String?>(null) }
    var currentPage by remember { mutableIntStateOf(1) }
    var hasNextPage by remember { mutableStateOf(false) }
    var isLoadingMore by remember { mutableStateOf(false) }

    // Load komik populer saat pertama kali layar dibuka
    LaunchedEffect(extensionId) {
        isLoading = true
        errorMsg = null
        try {
            val res = ExtensionRunner.getPopular(context, extensionId, page = 1)
            comics = res.comics
            hasNextPage = res.hasNextPage
            currentPage = 1
            if (comics.isEmpty()) {
                errorMsg = "Tidak ada komik ditemukan. Pastikan ekstensi sudah terpasang."
            }
        } catch (e: Exception) {
            errorMsg = "Gagal memuat: ${e.localizedMessage}"
        }
        isLoading = false
    }

    // Filter saat pencarian aktif
    val displayed = remember(searchQuery, comics) {
        if (searchQuery.isBlank()) comics
        else comics.filter { it.matchesSearch(searchQuery) }
    }

    Scaffold(
        containerColor = Color.Black,
        topBar = {
            if (isSearchActive) {
                TopAppBar(
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Black),
                    title = {
                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            placeholder = { Text("Cari di ${extension?.name ?: extensionId}...") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = Color(0xFF4CAF50),
                                unfocusedBorderColor = Color.Transparent,
                                cursorColor = Color(0xFF4CAF50)
                            )
                        )
                    },
                    navigationIcon = {
                        IconButton(onClick = {
                            isSearchActive = false
                            searchQuery = ""
                        }) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Tutup Pencarian")
                        }
                    },
                    actions = {
                        if (searchQuery.isNotBlank()) {
                            IconButton(onClick = {
                                // Jalankan search live via engine
                                scope.launch {
                                    isLoading = true
                                    val result = ExtensionRunner.search(context, extensionId, searchQuery)
                                    comics = result.comics
                                    hasNextPage = result.hasNextPage
                                    currentPage = 1
                                    isLoading = false
                                }
                            }) {
                                Icon(Icons.Default.Search, contentDescription = "Cari", tint = Color(0xFF4CAF50))
                            }
                        }
                    }
                )
            } else {
                TopAppBar(
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Black),
                    title = { Text(extension?.name ?: extensionId) },
                    navigationIcon = {
                        IconButton(onClick = onBack) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali")
                        }
                    },
                    actions = {
                        IconButton(onClick = { isSearchActive = true }) {
                            Icon(Icons.Default.Search, contentDescription = "Cari")
                        }
                        // Browse website button
                        IconButton(onClick = {
                            val browseUrl = extension?.baseUrl?.takeIf { it.isNotBlank() }
                                ?: "https://${extensionId.replace("_", ".").replace("-", ".")}"
                            onBrowseWebsite(browseUrl, extension?.name ?: extensionId)
                        }) {
                            Icon(Icons.Default.Language, contentDescription = "Buka Website", tint = Color(0xFF4CAF50))
                        }
                        IconButton(onClick = {
                            // Refresh
                            scope.launch {
                                isLoading = true
                                errorMsg = null
                                searchQuery = ""
                                try {
                                    val res = ExtensionRunner.getPopular(context, extensionId, page = 1)
                                    comics = res.comics
                                    hasNextPage = res.hasNextPage
                                    currentPage = 1
                                } catch (e: Exception) {
                                    errorMsg = "Gagal memuat: ${e.localizedMessage}"
                                }
                                isLoading = false
                            }
                        }) {
                            Icon(Icons.Default.Refresh, contentDescription = "Muat Ulang")
                        }
                    }
                )
            }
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
                        Text("Memuat komik...", color = Color.Gray, fontSize = 13.sp)
                    }
                }
                errorMsg != null -> {
                    Column(
                        modifier = Modifier.align(Alignment.Center).padding(32.dp),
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
                            errorMsg!!,
                            color = Color.Gray,
                            fontSize = 13.sp,
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center
                        )
                        Spacer(Modifier.height(16.dp))
                        Button(
                            onClick = {
                                scope.launch {
                                    isLoading = true
                                    errorMsg = null
                                    try {
                                        val res = ExtensionRunner.getPopular(context, extensionId, page = 1)
                                        comics = res.comics
                                        hasNextPage = res.hasNextPage
                                        currentPage = 1
                                    } catch (e: Exception) {
                                        errorMsg = "Gagal memuat: ${e.localizedMessage}"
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
                displayed.isEmpty() && searchQuery.isNotBlank() -> {
                    Column(
                        modifier = Modifier.align(Alignment.Center),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(Icons.Default.SearchOff, null, tint = Color.Gray, modifier = Modifier.size(48.dp))
                        Spacer(Modifier.height(8.dp))
                        Text("Tidak ada hasil untuk \"$searchQuery\"", color = Color.Gray, fontSize = 13.sp)
                    }
                }
                else -> {
                    Column {
                        if (searchQuery.isNotBlank()) {
                            Text(
                                "${displayed.size} hasil untuk \"$searchQuery\"",
                                fontSize = 11.sp,
                                color = Color.Gray,
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                            )
                        } else {
                            Text(
                                "POPULER",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.Gray,
                                letterSpacing = 1.sp,
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                            )
                        }

                        LazyVerticalGrid(
                            columns = GridCells.Fixed(3),
                            contentPadding = PaddingValues(8.dp),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.fillMaxSize()
                        ) {
                            items(displayed) { comic ->
                                ComicCardJ2K(
                                    comic = comic,
                                    unreadCount = 0,
                                    isReading = false,
                                    onClick = { onComicClick(comic) }
                                )
                            }
                            
                            if (hasNextPage && displayed.isNotEmpty()) {
                                item(span = { androidx.compose.foundation.lazy.grid.GridItemSpan(maxLineSpan) }) {
                                    Box(
                                        modifier = Modifier.fillMaxWidth().padding(16.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        if (isLoadingMore) {
                                            CircularProgressIndicator(color = Color(0xFF4CAF50), modifier = Modifier.size(24.dp))
                                        } else {
                                            OutlinedButton(
                                                onClick = {
                                                    scope.launch {
                                                        isLoadingMore = true
                                                        try {
                                                            val nextPage = currentPage + 1
                                                            val res = if (searchQuery.isNotBlank()) {
                                                                ExtensionRunner.search(context, extensionId, searchQuery, page = nextPage)
                                                            } else {
                                                                ExtensionRunner.getPopular(context, extensionId, page = nextPage)
                                                            }
                                                            val newComics = res.comics.filter { newC -> !comics.any { it.id == newC.id } }
                                                            comics = comics + newComics
                                                            hasNextPage = res.hasNextPage
                                                            currentPage = nextPage
                                                        } catch (e: Exception) {
                                                            // Ignore error
                                                        }
                                                        isLoadingMore = false
                                                    }
                                                },
                                                border = ButtonDefaults.outlinedButtonBorder.copy(
                                                    brush = androidx.compose.ui.graphics.SolidColor(Color(0xFF4CAF50))
                                                )
                                            ) {
                                                Text("Muat Lebih Banyak", color = Color(0xFF4CAF50))
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
