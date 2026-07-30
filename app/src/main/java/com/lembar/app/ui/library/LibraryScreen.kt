package com.lembar.app.ui.library

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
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
import com.lembar.app.ui.components.ComicCardJ2K
import com.lembar.app.ui.model.ComicItem
import com.lembar.app.ui.model.dummyComics

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LibraryScreen(
    onComicClick: (ComicItem) -> Unit = {},
    onSettingsClick: () -> Unit = {}
) {
    var showFilterSheet by remember { mutableStateOf(false) }
    var showDropdown by remember { mutableStateOf(false) }
    var isIncognito by remember { mutableStateOf(false) }

    // Filter state
    var selectedSort by remember { mutableStateOf("Judul") }
    var selectedDisplay by remember { mutableStateOf("Grid") }
    val sortOptions = listOf("Judul", "Terakhir Dibaca", "Terakhir Diperbarui", "Total Chapter")

    Scaffold(
        topBar = {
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
                    IconButton(onClick = { /* TODO: search in library */ }) {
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
                        }
                    }
                }
            )
        }
    ) { paddingValues ->
        LazyVerticalGrid(
            columns = GridCells.Fixed(3),
            contentPadding = PaddingValues(8.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            items(dummyComics) { comic ->
                ComicCardJ2K(
                    comic = comic,
                    unreadCount = comic.unreadCount,
                    isReading = comic.isFavorite,
                    onClick = { onComicClick(comic) }
                )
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
