package com.lembar.app.ui.updates

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import com.lembar.app.ui.model.HistoryItem
import com.lembar.app.ui.model.dummyHistory

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UpdatesScreen(
    onComicClick: (String) -> Unit = {}
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("Riwayat", "Pembaruan")
    var showClearDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Terbaru") },
                actions = {
                    IconButton(onClick = { showClearDialog = true }) {
                        Icon(Icons.Default.Delete, contentDescription = "Hapus Riwayat")
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(modifier = Modifier.fillMaxSize().padding(paddingValues)) {
            // Tab Row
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
                0 -> HistoryTab(history = dummyHistory, onComicClick = onComicClick)
                1 -> UpdatesTab()
            }
        }
    }

    if (showClearDialog) {
        AlertDialog(
            onDismissRequest = { showClearDialog = false },
            title = { Text("Hapus Riwayat?") },
            text = { Text("Semua riwayat baca akan dihapus. Tindakan ini tidak dapat dibatalkan.") },
            confirmButton = {
                TextButton(onClick = { showClearDialog = false }) {
                    Text("Hapus", color = Color(0xFFE57373))
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearDialog = false }) {
                    Text("Batal")
                }
            },
            containerColor = Color(0xFF1C1C1C)
        )
    }
}

@Composable
private fun HistoryTab(
    history: List<HistoryItem>,
    onComicClick: (String) -> Unit
) {
    if (history.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(Icons.Default.WatchLater, null, tint = Color.Gray, modifier = Modifier.size(64.dp))
                Spacer(Modifier.height(8.dp))
                Text("Belum ada riwayat baca", color = Color.Gray)
            }
        }
    } else {
        // Group by date (simplified with "readAt" field)
        val grouped = history.groupBy { it.readAt.substringAfter("lalu").trim().let { it.ifBlank { it } }; it.readAt }
        LazyColumn(
            contentPadding = PaddingValues(vertical = 8.dp)
        ) {
            history.groupBy { it.readAt.split(" ").last() }.forEach { (_, items) ->
                item {
                    val dateLabel = items.first().readAt
                    Text(
                        text = dateLabel,
                        fontSize = 12.sp,
                        color = Color.Gray,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                    )
                }
                items(items) { historyItem ->
                    HistoryRow(
                        item = historyItem,
                        onClick = { onComicClick(historyItem.comic.id) }
                    )
                }
            }
        }
    }
}

@Composable
private fun HistoryRow(item: HistoryItem, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Cover
        AsyncImage(
            model = item.comic.coverUrl,
            contentDescription = item.comic.title,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(width = 48.dp, height = 68.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(Color.DarkGray)
        )
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                item.comic.title,
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(4.dp))
            Text(
                item.lastReadChapter.title,
                fontSize = 12.sp,
                color = Color.Gray,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Spacer(Modifier.width(8.dp))
        // Action icons
        IconButton(onClick = { /* TODO: Download */ }, modifier = Modifier.size(36.dp)) {
            Icon(Icons.Default.FileDownload, null, tint = Color.Gray, modifier = Modifier.size(20.dp))
        }
        IconButton(onClick = { /* TODO: Mark read */ }, modifier = Modifier.size(36.dp)) {
            Icon(Icons.Default.Visibility, null, tint = Color.Gray, modifier = Modifier.size(20.dp))
        }
    }
}

@Composable
private fun UpdatesTab() {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(Icons.Default.Refresh, null, tint = Color.Gray, modifier = Modifier.size(64.dp))
            Spacer(Modifier.height(8.dp))
            Text("Tidak ada pembaruan terbaru", color = Color.Gray, fontSize = 14.sp)
            Spacer(Modifier.height(4.dp))
            Text(
                "Tambahkan ekstensi untuk mulai\nmemantau pembaruan komik", color = Color.Gray.copy(alpha = 0.6f), fontSize = 12.sp,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center)
        }
    }
}
