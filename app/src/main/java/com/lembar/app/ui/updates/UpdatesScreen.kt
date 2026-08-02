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
import com.lembar.app.data.HistoryEntry
import com.lembar.app.data.HistoryManager
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UpdatesScreen(
    onComicClick: (comicId: String, extensionId: String) -> Unit = { _, _ -> },
    onChapterClick: (comicId: String, chapterId: String, extensionId: String) -> Unit = { _, _, _ -> }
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
                0 -> HistoryTab(onComicClick = onComicClick, onChapterClick = onChapterClick)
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
                TextButton(onClick = {
                    HistoryManager.clearHistory()
                    showClearDialog = false
                }) {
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
    onComicClick: (comicId: String, extensionId: String) -> Unit,
    onChapterClick: (comicId: String, chapterId: String, extensionId: String) -> Unit
) {
    val history = HistoryManager.historyItems

    if (history.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(Icons.Default.WatchLater, null, tint = Color.Gray, modifier = Modifier.size(64.dp))
                Spacer(Modifier.height(12.dp))
                Text("Belum ada riwayat baca", color = Color.Gray, fontSize = 14.sp)
                Spacer(Modifier.height(4.dp))
                Text("Baca komik dari sumber yang terpasang", color = Color.Gray.copy(alpha = 0.6f), fontSize = 12.sp)
            }
        }
    } else {
        LazyColumn(contentPadding = PaddingValues(vertical = 8.dp)) {
            // Group by date
            val dateFormatter = SimpleDateFormat("dd MMM yyyy", Locale("id"))
            val grouped = history.groupBy { dateFormatter.format(Date(it.lastReadTimestamp)) }

            grouped.forEach { (dateLabel, entries) ->
                item {
                    Text(
                        text = dateLabel,
                        fontSize = 11.sp,
                        color = Color.Gray,
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = 0.5.sp,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                    )
                }
                items(entries) { entry ->
                    HistoryRow(
                        entry = entry,
                        onCoverClick = { onComicClick(entry.comicId, entry.extensionId) },
                        onChapterClick = { onChapterClick(entry.comicId, entry.lastChapterId, entry.extensionId) }
                    )
                }
            }
        }
    }
}

@Composable
private fun HistoryRow(
    entry: HistoryEntry,
    onCoverClick: () -> Unit,
    onChapterClick: () -> Unit
) {
    val timeFormatter = SimpleDateFormat("HH:mm", Locale("id"))
    val timeStr = timeFormatter.format(Date(entry.lastReadTimestamp))

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        AsyncImage(
            model = entry.coverUrl,
            contentDescription = entry.comicTitle,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(width = 48.dp, height = 68.dp)
                .clip(RoundedCornerShape(6.dp))
                .background(Color.DarkGray)
                .clickable(onClick = onCoverClick)
        )
        Spacer(Modifier.width(12.dp))
        Column(
            modifier = Modifier
                .weight(1f)
                .clickable(onClick = onChapterClick)
        ) {
            Text(
                entry.comicTitle,
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.sp,
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(4.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    color = Color(0xFF4CAF50).copy(alpha = 0.15f),
                    shape = RoundedCornerShape(3.dp)
                ) {
                    Text(
                        entry.lastChapterTitle,
                        fontSize = 11.sp,
                        color = Color(0xFF81C784),
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(Modifier.width(6.dp))
                Icon(Icons.Default.PlayArrow, null, tint = Color(0xFF4CAF50), modifier = Modifier.size(14.dp))
            }
            Spacer(Modifier.height(3.dp))
            Text(
                "${entry.sourceName} · $timeStr",
                fontSize = 10.sp,
                color = Color.Gray
            )
        }
    }
    HorizontalDivider(color = Color.White.copy(alpha = 0.05f), modifier = Modifier.padding(start = 76.dp))
}

@Composable
private fun UpdatesTab() {
    // Placeholder — fitur notifikasi chapter baru belum diimplementasi.
    // Akan bisa diisi ketika ada background polling untuk mengecek update chapter.
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(Icons.Default.Notifications, null, tint = Color.Gray, modifier = Modifier.size(64.dp))
            Spacer(Modifier.height(12.dp))
            Text("Tidak ada pembaruan terbaru", color = Color.Gray, fontSize = 14.sp)
            Spacer(Modifier.height(4.dp))
            Text("Pembaruan chapter baru akan muncul di sini", color = Color.Gray.copy(alpha = 0.6f), fontSize = 12.sp)
        }
    }
}
