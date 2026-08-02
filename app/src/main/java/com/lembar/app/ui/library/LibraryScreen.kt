package com.lembar.app.ui.library

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lembar.app.data.LibraryManager
import com.lembar.app.ui.components.ComicCardJ2K
import com.lembar.app.ui.model.ComicItem

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LibraryScreen(
    onComicClick: (ComicItem) -> Unit = {},
    onSettingsClick: () -> Unit = {}
) {
    var showFilterSheet by remember { mutableStateOf(false) }
    var showDropdown by remember { mutableStateOf(false) }
    var isIncognito by remember { mutableStateOf(false) }

    var selectedSort by remember { mutableStateOf("Judul") }
    var selectedDisplay by remember { mutableStateOf("Grid") }
    val sortOptions = listOf("Judul", "Terakhir Dibaca", "Terakhir Diperbarui", "Total Chapter")
    
    var searchQuery by remember { mutableStateOf("") }
    var isSearchActive by remember { mutableStateOf(false) }

    // Ambil data dari LibraryManager (reactive — otomatis update saat ada perubahan)
    val allComics = LibraryManager.libraryItems
    val comics = remember(searchQuery, allComics) {
        if (searchQuery.isBlank()) allComics
        else allComics.filter { it.matchesSearch(searchQuery) }
    }

    Scaffold(
        topBar = {
            if (isSearchActive) {
                TopAppBar(
                    title = {
                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            placeholder = { Text("Cari di pustaka...") },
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
                            Icon(Icons.Default.ArrowBack, contentDescription = "Tutup Pencarian")
                        }
                    },
                    actions = {
                        if (searchQuery.isNotBlank()) {
                            IconButton(onClick = { searchQuery = "" }) {
                                Icon(Icons.Default.Clear, contentDescription = "Hapus")
                            }
                        }
                    }
                )
            } else {
                TopAppBar(
                    title = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("Pustaka")
                            if (isIncognito) {
                                Spacer(Modifier.width(8.dp))
                                Surface(
                                    color = Color(0xFF9C27B0).copy(alpha = 0.3f),
                                    shape = RoundedCornerShape(4.dp)
                                ) {
                                    Text(
                                        "INCOGNITO",
                                        fontSize = 10.sp,
                                        color = Color(0xFFCE93D8),
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            }
                        }
                    },
                    actions = {
                        IconButton(onClick = { isSearchActive = true }) {
                            Icon(Icons.Default.Search, contentDescription = "Cari")
                        }
                        IconButton(onClick = { showFilterSheet = true }) {
                            Icon(Icons.AutoMirrored.Filled.List, contentDescription = "Filter")
                        }
                        Box {
                        IconButton(onClick = { showDropdown = true }) {
                            Icon(Icons.Default.MoreVert, contentDescription = "Lainnya")
                        }
                        DropdownMenu(
                            expanded = showDropdown,
                            onDismissRequest = { showDropdown = false }
                        ) {
                            DropdownMenuItem(
                                text = {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Default.NoEncryption, null, tint = Color(0xFF9C27B0), modifier = Modifier.size(18.dp))
                                        Spacer(Modifier.width(12.dp))
                                        Text(if (isIncognito) "Matikan Incognito" else "Mode Incognito")
                                    }
                                },
                                onClick = { isIncognito = !isIncognito; showDropdown = false }
                            )
                            DropdownMenuItem(
                                text = {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Default.Settings, null, modifier = Modifier.size(18.dp))
                                        Spacer(Modifier.width(12.dp))
                                        Text("Pengaturan")
                                    }
                                },
                                onClick = { showDropdown = false; onSettingsClick() }
                            )
                        } // ends DropdownMenu
                    } // ends Box
                } // ends actions
            ) // ends TopAppBar
        } // ends else
    } // ends topBar
    ) { paddingValues ->
        if (allComics.isEmpty()) {
            // Empty state
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        Icons.Default.CollectionsBookmark,
                        contentDescription = null,
                        tint = Color(0xFF4CAF50).copy(alpha = 0.4f),
                        modifier = Modifier.size(72.dp)
                    )
                    Spacer(Modifier.height(16.dp))
                    Text(
                        "Pustaka Kosong",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color.White
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "Jelajahi sumber komik dan tambahkan ke pustaka",
                        fontSize = 12.sp,
                        color = Color.Gray
                    )
                }
            }
        } else if (comics.isEmpty() && searchQuery.isNotBlank()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        Icons.Default.SearchOff,
                        contentDescription = null,
                        tint = Color.Gray,
                        modifier = Modifier.size(72.dp)
                    )
                    Spacer(Modifier.height(16.dp))
                    Text(
                        "Tidak ada hasil untuk \"$searchQuery\"",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color.White
                    )
                }
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Fixed(3),
                contentPadding = PaddingValues(8.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
            ) {
                items(comics, key = { "${it.id}_${it.sourceName}" }) { comic ->
                    ComicCardJ2K(
                        comic = comic,
                        unreadCount = comic.unreadCount,
                        isReading = true,
                        onClick = { onComicClick(comic) }
                    )
                }
            }
        }
    }

    // Filter Bottom Sheet
    if (showFilterSheet) {
        ModalBottomSheet(
            onDismissRequest = { showFilterSheet = false },
            containerColor = Color(0xFF1C1C1C)
        ) {
            Column(modifier = Modifier.padding(horizontal = 16.dp).padding(bottom = 32.dp)) {
                Text(
                    "Filter & Tampilan",
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    modifier = Modifier.padding(bottom = 16.dp)
                )

                Text("Urutkan berdasarkan", fontSize = 12.sp, color = Color.Gray)
                Spacer(Modifier.height(8.dp))
                sortOptions.forEach { option ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { selectedSort = option }
                            .padding(vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(option, fontSize = 14.sp)
                        if (selectedSort == option) {
                            Icon(Icons.Default.Check, null, tint = Color(0xFF4CAF50), modifier = Modifier.size(18.dp))
                        }
                    }
                }

                HorizontalDivider(color = Color.White.copy(alpha = 0.1f), modifier = Modifier.padding(vertical = 12.dp))

                Text("Tampilan", fontSize = 12.sp, color = Color.Gray)
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("Grid" to Icons.Default.ViewModule, "Daftar" to Icons.AutoMirrored.Filled.List).forEach { (label, icon) ->
                        FilterChip(
                            selected = selectedDisplay == label,
                            onClick = { selectedDisplay = label },
                            label = { Text(label) },
                            leadingIcon = { Icon(icon, null, modifier = Modifier.size(16.dp)) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = Color(0xFF4CAF50).copy(alpha = 0.2f),
                                selectedLabelColor = Color(0xFF4CAF50)
                            )
                        )
                    }
                }
            }
        }
    }
}
