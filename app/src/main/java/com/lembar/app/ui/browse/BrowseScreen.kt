package com.lembar.app.ui.browse

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.lembar.app.ui.model.ExtensionItem
import com.lembar.app.ui.model.ExtensionStatus
import com.lembar.app.ui.model.dummyExtensions

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BrowseScreen(
    onExtensionClick: (ExtensionItem) -> Unit = {},
    onExtensionRepoClick: () -> Unit = {},
    onLanguageFilterClick: () -> Unit = {}
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("Ekstensi", "Migrasi")
    var searchQuery by remember { mutableStateOf("") }
    var isSearchActive by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Jelajahi") },
                actions = {
                    IconButton(onClick = { isSearchActive = !isSearchActive }) {
                        Icon(Icons.Default.Search, contentDescription = "Cari Sumber")
                    }
                    IconButton(onClick = onLanguageFilterClick) {
                        Icon(Icons.Default.Language, contentDescription = "Filter Bahasa")
                    }
                    IconButton(onClick = onExtensionRepoClick) {
                        Icon(Icons.Default.Extension, contentDescription = "Pengaturan Repo")
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(modifier = Modifier.fillMaxSize().padding(paddingValues)) {

            // Search bar (visible when active)
            if (isSearchActive) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Cari ekstensi...") },
                    leadingIcon = { Icon(Icons.Default.Search, null) },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { searchQuery = "" }) {
                                Icon(Icons.Default.Clear, null)
                            }
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 4.dp),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color(0xFF4CAF50),
                        cursorColor = Color(0xFF4CAF50)
                    )
                )
            }

            TabRow(
                selectedTabIndex = selectedTab,
                containerColor = Color.Black,
                contentColor = Color(0xFF4CAF50),
                indicator = { tabPositions ->
                    TabRowDefaults.SecondaryIndicator(
                        color = Color(0xFF4CAF50),
                        modifier = Modifier.tabIndicatorOffset(tabPositions[selectedTab])
                    )
                }
            ) {
                tabs.forEachIndexed { index, title ->
                    Tab(
                        selected = selectedTab == index,
                        onClick = { selectedTab = index },
                        text = { Text(title, fontSize = 13.sp) }
                    )
                }
            }

            when (selectedTab) {
                0 -> ExtensionListTab(
                    extensions = dummyExtensions.filter {
                        searchQuery.isBlank() || it.name.contains(searchQuery, ignoreCase = true)
                    },
                    onExtensionClick = onExtensionClick
                )
                1 -> MigrationTab()
            }
        }
    }
}

@Composable
private fun ExtensionListTab(
    extensions: List<ExtensionItem>,
    onExtensionClick: (ExtensionItem) -> Unit
) {
    val installed = extensions.filter { it.status == ExtensionStatus.INSTALLED }
    val updateAvailable = extensions.filter { it.status == ExtensionStatus.UPDATE_AVAILABLE }
    val available = extensions.filter { it.status == ExtensionStatus.AVAILABLE }

    LazyColumn(contentPadding = PaddingValues(vertical = 4.dp)) {
        if (updateAvailable.isNotEmpty()) {
            item {
                ExtensionSectionHeader(
                    title = "Ada Pembaruan",
                    count = updateAvailable.size,
                    actionText = "Perbarui Semua",
                    onAction = { /* TODO */ }
                )
            }
            items(updateAvailable) { ext ->
                ExtensionRow(ext = ext, onClick = { onExtensionClick(ext) })
            }
        }

        if (installed.isNotEmpty()) {
            item { ExtensionSectionHeader(title = "Terpasang", count = installed.size) }
            items(installed) { ext ->
                ExtensionRow(ext = ext, onClick = { onExtensionClick(ext) })
            }
        }

        if (available.isNotEmpty()) {
            item { ExtensionSectionHeader(title = "Tersedia", count = available.size) }
            items(available) { ext ->
                ExtensionRow(ext = ext, onClick = { onExtensionClick(ext) })
            }
        }
    }
}

@Composable
private fun ExtensionSectionHeader(
    title: String,
    count: Int = 0,
    actionText: String? = null,
    onAction: (() -> Unit)? = null
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            "$title ($count)",
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            color = Color.Gray,
            modifier = Modifier.weight(1f)
        )
        if (actionText != null && onAction != null) {
            TextButton(onClick = onAction) {
                Text(actionText, fontSize = 12.sp, color = Color(0xFF4CAF50))
            }
        }
    }
}

@Composable
private fun ExtensionRow(ext: ExtensionItem, onClick: () -> Unit) {
    var isInstalled by remember { mutableStateOf(ext.status == ExtensionStatus.INSTALLED) }
    var isLoading by remember { mutableStateOf(false) }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Extension Icon
        Surface(
            shape = RoundedCornerShape(8.dp),
            modifier = Modifier.size(42.dp),
            color = Color.DarkGray
        ) {
            AsyncImage(
                model = ext.iconUrl,
                contentDescription = ext.name,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        }
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    ext.name,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (ext.isNsfw) {
                    Spacer(Modifier.width(4.dp))
                    Surface(
                        color = Color(0xFFE53935).copy(alpha = 0.2f),
                        shape = RoundedCornerShape(2.dp)
                    ) {
                        Text("18+", fontSize = 9.sp, color = Color(0xFFEF9A9A), modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp))
                    }
                }
            }
            Spacer(Modifier.height(2.dp))
            Text(
                "${ext.language} · ${ext.version}",
                fontSize = 11.sp,
                color = Color.Gray
            )
        }

        // Action button
        when {
            isLoading -> {
                CircularProgressIndicator(
                    modifier = Modifier.size(24.dp),
                    strokeWidth = 2.dp,
                    color = Color(0xFF4CAF50)
                )
            }
            ext.status == ExtensionStatus.UPDATE_AVAILABLE -> {
                OutlinedButton(
                    onClick = { isLoading = true },
                    border = ButtonDefaults.outlinedButtonBorder.copy(brush = androidx.compose.ui.graphics.SolidColor(Color(0xFF4CAF50))),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)
                ) {
                    Text("Update", fontSize = 12.sp, color = Color(0xFF4CAF50))
                }
            }
            isInstalled -> {
                OutlinedButton(
                    onClick = { /* TODO: open settings */ },
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)
                ) {
                    Text("Pengaturan", fontSize = 12.sp)
                }
            }
            else -> {
                Button(
                    onClick = { isLoading = true },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4CAF50)),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)
                ) {
                    Text("Pasang", fontSize = 12.sp)
                }
            }
        }
    }
}

@Composable
private fun MigrationTab() {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(Icons.Default.SwapHoriz, null, tint = Color.Gray, modifier = Modifier.size(64.dp))
            Spacer(Modifier.height(8.dp))
            Text("Migrasi Sumber", color = Color.Gray, fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
            Spacer(Modifier.height(4.dp))
            Text(
                "Pindahkan komik dari sumber lama\nke sumber yang baru.",
                color = Color.Gray.copy(alpha = 0.6f),
                fontSize = 12.sp,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center
            )
        }
    }
}
