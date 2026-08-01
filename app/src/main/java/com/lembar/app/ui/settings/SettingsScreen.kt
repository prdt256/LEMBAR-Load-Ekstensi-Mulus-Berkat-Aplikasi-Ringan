package com.lembar.app.ui.settings

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lembar.app.ui.model.settingsCategories

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(onBack: () -> Unit) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Pengaturan") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali")
                    }
                }
            )
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(paddingValues),
            contentPadding = PaddingValues(bottom = 24.dp)
        ) {
            settingsCategories.forEach { (category, items) ->
                item {
                    Text(
                        category,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color(0xFF4CAF50),
                        modifier = Modifier.padding(start = 56.dp, top = 20.dp, bottom = 4.dp, end = 16.dp)
                    )
                }
                items(items.size) { index ->
                    val item = items[index]
                    val icon: ImageVector = when (item.id) {
                        "theme" -> Icons.Default.NightlightRound
                        "color" -> Icons.Default.Brush
                        "lang_app" -> Icons.Default.Language
                        "read_mode" -> Icons.Default.Book
                        "page_anim" -> Icons.Default.AutoAwesome
                        "keep_screen" -> Icons.Default.PhonelinkLock
                        "dl_location" -> Icons.Default.FolderOpen
                        "dl_concurrent" -> Icons.Default.VerticalSplit
                        "incognito" -> Icons.Default.VisibilityOff
                        "clear_history" -> Icons.Default.Delete
                        "version" -> Icons.Default.Info
                        "fork" -> Icons.AutoMirrored.Filled.OpenInNew
                        "discord" -> Icons.Default.Forum
                        else -> Icons.Default.Settings
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { /* TODO: navigate to sub-setting */ }
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(icon, null, tint = Color.LightGray, modifier = Modifier.size(22.dp))
                        Spacer(Modifier.width(16.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(item.title, fontSize = 15.sp, fontWeight = FontWeight.Medium)
                            if (item.subtitle.isNotBlank()) {
                                Text(item.subtitle, fontSize = 12.sp, color = Color.Gray)
                            }
                        }
                        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, null, tint = Color.DarkGray, modifier = Modifier.size(20.dp))
                    }
                    HorizontalDivider(color = Color.White.copy(alpha = 0.05f), modifier = Modifier.padding(start = 54.dp))
                }
            }
        }
    }
}
