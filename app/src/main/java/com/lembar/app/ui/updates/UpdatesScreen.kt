package com.lembar.app.ui.updates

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
import com.lembar.app.ui.model.ChapterItem
import com.lembar.app.ui.model.ComicItem
import com.lembar.app.ui.model.HistoryItem
import com.lembar.app.ui.model.dummyComics
import com.lembar.app.ui.model.dummyHistory

// ── Dummy update feed (chapter terbaru dari semua sumber) ─────────────────────
data class UpdateFeedItem(
    val comic: ComicItem,
    val chapter: ChapterItem,
    val timeAgo: String
)

val dummyUpdateFeed = emptyList<UpdateFeedItem>()

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UpdatesScreen(
    onComicClick: (String) -> Unit = {},
    onChapterClick: (String, String) -> Unit = { _, _ -> }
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
                0 -> HistoryTab(history = dummyHistory, onComicClick = onComicClick, onChapterClick = onChapterClick)
                1 -> UpdatesTab(onComicClick = onComicClick, onChapterClick = onChapterClick)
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
    onComicClick: (String) -> Unit,
    onChapterClick: (String, String) -> Unit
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
        LazyColumn(contentPadding = PaddingValues(vertical = 8.dp)) {
            history.groupBy { it.readAt.split(" ").last() }.forEach { (_, items) ->
                item {
                    Text(
                        text = items.first().readAt,
                        fontSize = 11.sp,
                        color = Color.Gray,
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = 0.5.sp,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                    )
                }
                items(items) { historyItem ->
                    HistoryRow(
                        item = historyItem,
                        onCoverClick = { onComicClick(historyItem.comic.id) },
                        onChapterClick = { onChapterClick(historyItem.comic.id, historyItem.lastReadChapter.id) }
                    )
                }
            }
        }
    }
}

@Composable
private fun HistoryRow(
    item: HistoryItem,
    onCoverClick: () -> Unit,
    onChapterClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Cover — klik untuk detail komik
        AsyncImage(
            model = item.comic.coverUrl,
            contentDescription = item.comic.title,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(width = 48.dp, height = 68.dp)
                .clip(RoundedCornerShape(6.dp))
                .background(Color.DarkGray)
                .clickable(onClick = onCoverClick)
        )
        Spacer(Modifier.width(12.dp))
        // Teks — klik untuk langsung baca chapter
        Column(
            modifier = Modifier
                .weight(1f)
                .clickable(onClick = onChapterClick)
        ) {
            Text(
                item.comic.title,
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
                        item.lastReadChapter.title,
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
        }
    }
    HorizontalDivider(color = Color.White.copy(alpha = 0.05f), modifier = Modifier.padding(start = 76.dp))
}

// ── Tab Pembaruan (chapter terbaru dari semua sumber) ─────────────────────────

@Composable
private fun UpdatesTab(
    onComicClick: (String) -> Unit,
    onChapterClick: (String, String) -> Unit
) {
    LazyColumn(contentPadding = PaddingValues(vertical = 8.dp)) {
        item {
            Text(
                "TERBARU DARI SUMBER",
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Gray,
                letterSpacing = 1.sp,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
            )
        }
        items(dummyUpdateFeed) { update ->
            UpdateFeedRow(
                item = update,
                onCoverClick = { onComicClick(update.comic.id) },
                onChapterClick = { onChapterClick(update.comic.id, update.chapter.id) }
            )
        }
    }
}

@Composable
private fun UpdateFeedRow(
    item: UpdateFeedItem,
    onCoverClick: () -> Unit,
    onChapterClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Cover — klik ke detail
        AsyncImage(
            model = item.comic.coverUrl,
            contentDescription = item.comic.title,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(width = 48.dp, height = 68.dp)
                .clip(RoundedCornerShape(6.dp))
                .background(Color.DarkGray)
                .clickable(onClick = onCoverClick)
        )
        Spacer(Modifier.width(12.dp))
        // Info — klik ke reader
        Column(
            modifier = Modifier
                .weight(1f)
                .clickable(onClick = onChapterClick)
        ) {
            Text(
                item.comic.title,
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
                        item.chapter.title,
                        fontSize = 11.sp,
                        color = Color(0xFF81C784),
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
                Spacer(Modifier.width(6.dp))
                Icon(Icons.Default.PlayArrow, null, tint = Color(0xFF4CAF50), modifier = Modifier.size(14.dp))
            }
            Spacer(Modifier.height(3.dp))
            Text(
                "${item.comic.sourceName} · ${item.timeAgo}",
                fontSize = 10.sp,
                color = Color.Gray
            )
        }
    }
    HorizontalDivider(color = Color.White.copy(alpha = 0.05f), modifier = Modifier.padding(start = 76.dp))
}
