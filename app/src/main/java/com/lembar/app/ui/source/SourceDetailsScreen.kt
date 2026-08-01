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
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

import com.lembar.app.ui.components.ComicCardJ2K
import com.lembar.app.ui.model.ComicItem
import com.lembar.app.ui.model.ExtensionItem
import com.lembar.app.ui.model.dummyComics
import com.lembar.app.ui.model.dummyExtensions

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SourceDetailsScreen(
    extensionId: String,
    onBack: () -> Unit,
    onComicClick: (ComicItem) -> Unit = {}
) {
    val extension = dummyExtensions.find { it.id == extensionId } ?: dummyExtensions.first()
    var searchQuery by remember { mutableStateOf("") }
    var isSearchActive by remember { mutableStateOf(false) }

    // Use dummy comics, filtered for this "source"
    val sourceComics = remember(extensionId) {
        dummyComics.shuffled().take(9)
    }

    Scaffold(
        topBar = {
            if (isSearchActive) {
                TopAppBar(
                    title = {
                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            placeholder = { Text("Cari di ${extension.name}...") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = Color(0xFF4CAF50),
                                unfocusedBorderColor = androidx.compose.ui.graphics.Color.Transparent,
                                cursorColor = Color(0xFF4CAF50)
                            )
                        )
                    },
                    navigationIcon = {
                        IconButton(onClick = { isSearchActive = false; searchQuery = "" }) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Tutup Pencarian")
                        }
                    }
                )
            } else {
                TopAppBar(
                    title = { Text(extension.name) },
                    navigationIcon = {
                        IconButton(onClick = onBack) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali")
                        }
                    },
                    actions = {
                        IconButton(onClick = { isSearchActive = true }) {
                            Icon(Icons.Default.Search, contentDescription = "Cari")
                        }
                        IconButton(onClick = { /* TODO: Filter */ }) {
                            Icon(Icons.Default.Tune, contentDescription = "Filter")
                        }
                    }
                )
            }
        }
    ) { paddingValues ->
        val displayed = if (searchQuery.isBlank()) {
            sourceComics
        } else {
            sourceComics.filter { it.title.contains(searchQuery, ignoreCase = true) }
        }

        LazyVerticalGrid(
            columns = GridCells.Fixed(3),
            contentPadding = PaddingValues(8.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier.fillMaxSize().padding(paddingValues)
        ) {
            items(displayed) { comic ->
                ComicCardJ2K(
                    comic = comic,
                    unreadCount = 0,
                    isReading = false,
                    onClick = { onComicClick(comic) }
                )
            }
        }
    }
}
