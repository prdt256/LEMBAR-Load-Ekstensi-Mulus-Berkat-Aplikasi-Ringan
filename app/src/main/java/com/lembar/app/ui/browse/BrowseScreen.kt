package com.lembar.app.ui.browse

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ManageSearch
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.SubcomposeAsyncImage
import com.lembar.app.engine.ExtensionRunner
import com.lembar.app.ui.model.ComicItem
import com.lembar.app.ui.model.ExtensionItem
import com.lembar.app.ui.model.ExtensionManager
import com.lembar.app.ui.model.ExtensionStatus
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BrowseScreen(
    onExtensionClick: (ExtensionItem) -> Unit = {},
    onComicClick: (ComicItem) -> Unit = {},
    onExtensionRepoClick: () -> Unit = {},
    onLanguageFilterClick: () -> Unit = {}
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("Web", "Pencarian Global")

    // ── Bottom Sheet State ────────────────────────────────────────────────────
    val sheetState = rememberBottomSheetScaffoldState(
        bottomSheetState = rememberStandardBottomSheetState(
            initialValue = SheetValue.PartiallyExpanded,
            skipHiddenState = true
        )
    )
    val scope = rememberCoroutineScope()

    BottomSheetScaffold(
        scaffoldState = sheetState,
        sheetPeekHeight = 80.dp,
        sheetContainerColor = Color(0xFF1A1A1A),
        sheetShape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp),
        sheetContent = {
            ExtensionManagementSheet()
        },
        topBar = {
            TopAppBar(
                title = { Text("Jelajahi") },
                actions = {
                    IconButton(onClick = onLanguageFilterClick) {
                        Icon(Icons.Default.Language, contentDescription = "Filter Bahasa")
                    }
                    IconButton(onClick = onExtensionRepoClick) {
                        Icon(Icons.Default.Extension, contentDescription = "Pengaturan Repo")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.Black
                )
            )
        },
        containerColor = Color.Black
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            // ── Tab Row ────────────────────────────────────────────────────────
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
                        text = {
                            Text(
                                title,
                                fontSize = 13.sp,
                                color = if (selectedTab == index) Color(0xFF4CAF50) else Color.Gray
                            )
                        }
                    )
                }
            }

            when (selectedTab) {
                0 -> WebTab(onExtensionClick = onExtensionClick)
                1 -> GlobalSearchTab(onComicClick = onComicClick)
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// Tab 1: Web — Daftar sumber/website yang terpasang
// ─────────────────────────────────────────────────────────────────────────────

@Composable
private fun WebTab(onExtensionClick: (ExtensionItem) -> Unit) {
    val extensions = ExtensionManager.extensions
    val installed = extensions.filter { it.status == ExtensionStatus.INSTALLED }

    if (installed.isEmpty()) {
        // Empty state — panduan swipe up
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(
                    Icons.Default.TravelExplore,
                    contentDescription = null,
                    tint = Color(0xFF4CAF50).copy(alpha = 0.5f),
                    modifier = Modifier.size(72.dp)
                )
                Spacer(Modifier.height(16.dp))
                Text(
                    "Belum ada sumber terpasang",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.White
                )
                Spacer(Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.KeyboardArrowUp, null, tint = Color(0xFF4CAF50), modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(
                        "Geser panel bawah ke atas untuk memasang ekstensi",
                        fontSize = 12.sp,
                        color = Color.Gray
                    )
                }
            }
        }
    } else {
        LazyColumn(
            contentPadding = PaddingValues(vertical = 8.dp)
        ) {
            item {
                Text(
                    "SUMBER TERPASANG (${installed.size})",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.Gray,
                    letterSpacing = 1.sp,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
                )
            }
            items(installed) { ext ->
                WebSourceRow(ext = ext, onClick = { onExtensionClick(ext) })
            }
        }
    }
}

@Composable
private fun WebSourceRow(ext: ExtensionItem, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Icon website — dengan fallback jika URL kosong atau gagal
        Surface(
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier.size(48.dp),
            color = Color(0xFF1C1C1C)
        ) {
            if (ext.iconUrl.isNotBlank()) {
                SubcomposeAsyncImage(
                    model = ext.iconUrl,
                    contentDescription = ext.name,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                    error = {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Text(
                                ext.name.take(1).uppercase(),
                                color = Color(0xFF4CAF50),
                                fontWeight = FontWeight.Bold,
                                fontSize = 20.sp
                            )
                        }
                    },
                    loading = {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                color = Color(0xFF4CAF50),
                                strokeWidth = 2.dp
                            )
                        }
                    }
                )
            } else {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(
                        ext.name.take(1).uppercase(),
                        color = Color(0xFF4CAF50),
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp
                    )
                }
            }
        }
        Spacer(Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    ext.name,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 15.sp,
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (ext.isNsfw) {
                    Spacer(Modifier.width(6.dp))
                    Surface(
                        color = Color(0xFFE53935).copy(alpha = 0.2f),
                        shape = RoundedCornerShape(3.dp)
                    ) {
                        Text("18+", fontSize = 9.sp, color = Color(0xFFEF9A9A), modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp))
                    }
                }
            }
            Spacer(Modifier.height(2.dp))
            Text(
                "${ext.language} · ${ext.version}",
                fontSize = 12.sp,
                color = Color.Gray
            )
        }
        Icon(
            Icons.Default.ChevronRight,
            contentDescription = null,
            tint = Color.Gray,
            modifier = Modifier.size(20.dp)
        )
    }
    HorizontalDivider(
        color = Color.White.copy(alpha = 0.05f),
        modifier = Modifier.padding(start = 78.dp)
    )
}

// ─────────────────────────────────────────────────────────────────────────────
// Tab 2: Pencarian Global — Cari komik dari semua sumber
// ─────────────────────────────────────────────────────────────────────────────

@Composable
private fun GlobalSearchTab(onComicClick: (ComicItem) -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val installedExts = ExtensionManager.extensions.filter { it.status == ExtensionStatus.INSTALLED }

    var searchQuery by remember { mutableStateOf("") }
    var results by remember { mutableStateOf<List<ComicItem>>(emptyList()) }
    var isSearching by remember { mutableStateOf(false) }
    var searched by remember { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxSize()) {
        // Search bar
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            placeholder = { Text("Cari judul komik di semua sumber...") },
            leadingIcon = { Icon(Icons.Default.Search, null, tint = Color(0xFF4CAF50)) },
            trailingIcon = {
                if (searchQuery.isNotEmpty()) {
                    IconButton(onClick = {
                        searchQuery = ""
                        results = emptyList()
                        searched = false
                    }) {
                        Icon(Icons.Default.Clear, null, tint = Color.Gray)
                    }
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = Color(0xFF4CAF50),
                unfocusedBorderColor = Color(0xFF333333),
                cursorColor = Color(0xFF4CAF50),
                focusedContainerColor = Color(0xFF111111),
                unfocusedContainerColor = Color(0xFF111111)
            ),
            keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(
                imeAction = androidx.compose.ui.text.input.ImeAction.Search
            ),
            keyboardActions = androidx.compose.foundation.text.KeyboardActions(
                onSearch = {
                    if (searchQuery.isNotBlank() && installedExts.isNotEmpty()) {
                        scope.launch {
                            isSearching = true
                            searched = true
                            val allResults = mutableListOf<ComicItem>()
                            installedExts.forEach { ext ->
                                val res = ExtensionRunner.search(context, ext.id, searchQuery)
                                allResults.addAll(res.comics)
                            }
                            results = allResults
                            isSearching = false
                        }
                    }
                }
            )
        )

        when {
            installedExts.isEmpty() -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            Icons.Default.Extension,
                            contentDescription = null,
                            tint = Color(0xFF4CAF50).copy(alpha = 0.4f),
                            modifier = Modifier.size(64.dp)
                        )
                        Spacer(Modifier.height(12.dp))
                        Text("Belum ada sumber terpasang", color = Color.Gray, fontSize = 14.sp)
                        Text("Pasang ekstensi terlebih dahulu", color = Color.Gray.copy(alpha = 0.6f), fontSize = 12.sp)
                    }
                }
            }
            isSearching -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        CircularProgressIndicator(color = Color(0xFF4CAF50))
                        Spacer(Modifier.height(12.dp))
                        Text("Mencari di ${installedExts.size} sumber...", color = Color.Gray, fontSize = 13.sp)
                    }
                }
            }
            !searched -> {
                // Prompt state
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            Icons.AutoMirrored.Filled.ManageSearch,
                            contentDescription = null,
                            tint = Color(0xFF4CAF50).copy(alpha = 0.4f),
                            modifier = Modifier.size(72.dp)
                        )
                        Spacer(Modifier.height(12.dp))
                        Text("Cari komik dari ${installedExts.size} sumber", color = Color.Gray, fontSize = 14.sp)
                        Text("Ketik judul lalu tekan Enter", color = Color.Gray.copy(alpha = 0.6f), fontSize = 12.sp)
                    }
                }
            }
            results.isEmpty() -> {
                // No results
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            Icons.Default.SearchOff,
                            contentDescription = null,
                            tint = Color.Gray,
                            modifier = Modifier.size(56.dp)
                        )
                        Spacer(Modifier.height(8.dp))
                        Text("Tidak ditemukan hasil untuk \"$searchQuery\"", color = Color.Gray, fontSize = 13.sp)
                    }
                }
            }
            else -> {
                // Results header
                Text(
                    "${results.size} hasil untuk \"$searchQuery\"",
                    fontSize = 11.sp,
                    color = Color.Gray,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
                )
                LazyColumn {
                    items(results) { comic ->
                        GlobalSearchResultRow(comic = comic, onClick = { onComicClick(comic) })
                    }
                }
            }
        }
    }
}

@Composable
private fun GlobalSearchResultRow(comic: ComicItem, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Cover
        Surface(
            shape = RoundedCornerShape(8.dp),
            modifier = Modifier.size(width = 52.dp, height = 72.dp),
            color = Color(0xFF1C1C1C)
        ) {
            SubcomposeAsyncImage(
                model = comic.coverUrl,
                contentDescription = comic.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        }
        Spacer(Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                comic.title,
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.sp,
                color = Color.White,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(4.dp))
            // Source badge
            Surface(
                color = Color(0xFF4CAF50).copy(alpha = 0.15f),
                shape = RoundedCornerShape(4.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Icon(
                        Icons.Default.Language,
                        contentDescription = null,
                        tint = Color(0xFF4CAF50),
                        modifier = Modifier.size(11.dp)
                    )
                    Spacer(Modifier.width(3.dp))
                    Text(
                        comic.sourceName,
                        fontSize = 10.sp,
                        color = Color(0xFF81C784),
                        fontWeight = FontWeight.Medium
                    )
                }
            }
            Spacer(Modifier.height(4.dp))
            Text(
                "${comic.author} · ${comic.status}",
                fontSize = 11.sp,
                color = Color.Gray,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (comic.genres.isNotEmpty()) {
                Spacer(Modifier.height(4.dp))
                Text(
                    comic.genres.take(3).joinToString(" · "),
                    fontSize = 10.sp,
                    color = Color.Gray.copy(alpha = 0.7f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
    HorizontalDivider(color = Color.White.copy(alpha = 0.05f))
}

// ─────────────────────────────────────────────────────────────────────────────
// Bottom Sheet: Kelola Ekstensi (Swipe Up)
// ─────────────────────────────────────────────────────────────────────────────

@Composable
private fun ExtensionManagementSheet() {
    val extensions = ExtensionManager.extensions
    val installed = extensions.filter { it.status == ExtensionStatus.INSTALLED }
    val updateAvailable = extensions.filter { it.status == ExtensionStatus.UPDATE_AVAILABLE }
    val available = extensions.filter { it.status == ExtensionStatus.AVAILABLE }

    var customLink by remember { mutableStateOf("") }
    var isAddingLink by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .fillMaxHeight()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Default.Extension, null, tint = Color(0xFF4CAF50), modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(8.dp))
            Text(
                "Kelola Ekstensi",
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                color = Color.White
            )
        }

        HorizontalDivider(color = Color.White.copy(alpha = 0.08f))

        LazyColumn(
            contentPadding = PaddingValues(bottom = 32.dp)
        ) {
            // ── Custom Link Input ─────────────────────────────────────────────
            item {
                Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
                    Text(
                        "PASANG VIA LINK",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.Gray,
                        letterSpacing = 1.sp
                    )
                    Spacer(Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = customLink,
                            onValueChange = { customLink = it },
                            placeholder = { Text("https://mangapill.com", fontSize = 12.sp) },
                            leadingIcon = { Icon(Icons.Default.Link, null, modifier = Modifier.size(18.dp)) },
                            modifier = Modifier.weight(1f),
                            singleLine = true,
                            shape = RoundedCornerShape(10.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = Color(0xFF4CAF50),
                                unfocusedBorderColor = Color(0xFF333333),
                                cursorColor = Color(0xFF4CAF50),
                                focusedContainerColor = Color(0xFF111111),
                                unfocusedContainerColor = Color(0xFF111111)
                            )
                        )
                        Button(
                            onClick = {
                                if (customLink.isNotBlank()) {
                                    ExtensionManager.addFromLink(customLink)
                                    customLink = ""
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4CAF50)),
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp)
                        ) {
                            Text("Pasang", fontSize = 13.sp)
                        }
                    }
                }
                HorizontalDivider(color = Color.White.copy(alpha = 0.06f))
            }

            // ── Update Available ─────────────────────────────────────────────
            if (updateAvailable.isNotEmpty()) {
                item {
                    SheetSectionHeader(
                        title = "Ada Pembaruan",
                        count = updateAvailable.size,
                        actionText = "Perbarui Semua",
                        onAction = { updateAvailable.forEach { ExtensionManager.update(it.id) } }
                    )
                }
                items(updateAvailable, key = { it.id }) { ext ->
                    SheetExtensionRow(
                        ext = ext,
                        actionLabel = "Update",
                        actionColor = Color(0xFF4CAF50),
                        onAction = { ExtensionManager.update(ext.id) }
                    )
                }
            }

            // ── Installed ────────────────────────────────────────────────────
            if (installed.isNotEmpty()) {
                item { SheetSectionHeader(title = "Terpasang", count = installed.size) }
                items(installed, key = { it.id }) { ext ->
                    SheetExtensionRow(
                        ext = ext,
                        actionLabel = "Hapus",
                        actionColor = Color(0xFFE57373),
                        onAction = { ExtensionManager.uninstall(ext.id) }
                    )
                }
            }

            // ── Available ────────────────────────────────────────────────────
            if (available.isNotEmpty()) {
                item { SheetSectionHeader(title = "Tersedia", count = available.size) }
                items(available, key = { it.id }) { ext ->
                    SheetExtensionRow(
                        ext = ext,
                        actionLabel = "Pasang",
                        actionColor = Color(0xFF4CAF50),
                        onAction = { ExtensionManager.install(ext.id) }
                    )
                }
            }
        }
    }
}

@Composable
private fun SheetSectionHeader(
    title: String,
    count: Int,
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
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = Color.Gray,
            letterSpacing = 0.5.sp,
            modifier = Modifier.weight(1f)
        )
        if (actionText != null && onAction != null) {
            TextButton(onClick = onAction, contentPadding = PaddingValues(0.dp)) {
                Text(actionText, fontSize = 12.sp, color = Color(0xFF4CAF50))
            }
        }
    }
}

@Composable
private fun SheetExtensionRow(
    ext: ExtensionItem,
    actionLabel: String,
    actionColor: Color,
    onAction: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Surface(
            shape = RoundedCornerShape(8.dp),
            modifier = Modifier.size(40.dp),
            color = Color(0xFF111111)
        ) {
            if (ext.iconUrl.isNotBlank()) {
                SubcomposeAsyncImage(
                    model = ext.iconUrl,
                    contentDescription = ext.name,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                    error = {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Text(
                                ext.name.take(1).uppercase(),
                                color = Color(0xFF4CAF50),
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp
                            )
                        }
                    }
                )
            } else {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(
                        ext.name.take(1).uppercase(),
                        color = Color(0xFF4CAF50),
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )
                }
            }
        }
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                ext.name,
                fontWeight = FontWeight.Medium,
                fontSize = 13.sp,
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                "${ext.language} · ${ext.version}",
                fontSize = 11.sp,
                color = Color.Gray
            )
        }
        OutlinedButton(
            onClick = onAction,
            border = ButtonDefaults.outlinedButtonBorder.copy(
                brush = androidx.compose.ui.graphics.SolidColor(actionColor)
            ),
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 4.dp),
            shape = RoundedCornerShape(8.dp)
        ) {
            Text(actionLabel, fontSize = 12.sp, color = actionColor)
        }
    }
}
