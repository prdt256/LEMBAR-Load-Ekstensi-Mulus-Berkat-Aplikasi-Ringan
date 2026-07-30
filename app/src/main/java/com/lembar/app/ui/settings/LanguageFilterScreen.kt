package com.lembar.app.ui.settings

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

data class LanguageOption(val code: String, val name: String, val flag: String)

val languageOptions = listOf(
    LanguageOption("id", "Indonesia", "🇮🇩"),
    LanguageOption("en", "English", "🇺🇸"),
    LanguageOption("ja", "Japanese", "🇯🇵"),
    LanguageOption("zh", "Chinese", "🇨🇳"),
    LanguageOption("ko", "Korean", "🇰🇷"),
    LanguageOption("es", "Spanish", "🇪🇸"),
    LanguageOption("fr", "French", "🇫🇷"),
    LanguageOption("de", "German", "🇩🇪"),
    LanguageOption("pt", "Portuguese", "🇧🇷"),
    LanguageOption("ru", "Russian", "🇷🇺"),
    LanguageOption("ar", "Arabic", "🇸🇦"),
    LanguageOption("th", "Thai", "🇹🇭"),
    LanguageOption("vi", "Vietnamese", "🇻🇳")
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LanguageFilterScreen(onBack: () -> Unit) {
    var enabledLanguages by remember { mutableStateOf(setOf("id", "en")) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Filter Bahasa") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Kembali")
                    }
                },
                actions = {
                    TextButton(onClick = {
                        enabledLanguages = languageOptions.map { it.code }.toSet()
                    }) {
                        Text("Pilih Semua", color = Color(0xFF4CAF50), fontSize = 13.sp)
                    }
                }
            )
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(paddingValues)
        ) {
            item {
                Text(
                    "Pilih bahasa ekstensi yang ingin ditampilkan",
                    fontSize = 12.sp,
                    color = Color.Gray,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                )
            }

            items(languageOptions.size) { index ->
                val lang = languageOptions[index]
                val isEnabled = lang.code in enabledLanguages
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            enabledLanguages = if (isEnabled)
                                enabledLanguages - lang.code
                            else
                                enabledLanguages + lang.code
                        }
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(lang.flag, fontSize = 24.sp)
                    Spacer(Modifier.width(16.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(lang.name, fontWeight = FontWeight.Medium, fontSize = 15.sp)
                        Text(lang.code.uppercase(), fontSize = 11.sp, color = Color.Gray)
                    }
                    Switch(
                        checked = isEnabled,
                        onCheckedChange = {
                            enabledLanguages = if (it)
                                enabledLanguages + lang.code
                            else
                                enabledLanguages - lang.code
                        },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.White,
                            checkedTrackColor = Color(0xFF4CAF50)
                        )
                    )
                }
                HorizontalDivider(color = Color.White.copy(alpha = 0.05f))
            }
        }
    }
}
