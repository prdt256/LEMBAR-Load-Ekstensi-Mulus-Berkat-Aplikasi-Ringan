package com.lembar.app.ui.settings

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

import androidx.compose.ui.platform.LocalContext
import com.lembar.app.engine.RepoManager

data class ExtensionRepo(val id: String, val name: String, val url: String)

// Dummy repos removed since we are using RepoManager now

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExtensionRepoScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val repoManager = remember { RepoManager(context) }
    
    var repos by remember { mutableStateOf(repoManager.getRepos()) }
    var showAddSheet by remember { mutableStateOf(false) }
    var newRepoUrl by remember { mutableStateOf("") }

    // Helper to update state and save to SharedPreferences
    val updateRepos: (List<ExtensionRepo>) -> Unit = { newRepos ->
        repos = newRepos
        repoManager.saveRepos(newRepos)
        com.lembar.app.ui.model.ExtensionManager.reloadRepos()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Repositori Ekstensi") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali")
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showAddSheet = true },
                containerColor = Color(0xFF4CAF50)
            ) {
                Icon(Icons.Default.Add, contentDescription = "Tambah Repo")
            }
        }
    ) { paddingValues ->
        Column(modifier = Modifier.fillMaxSize().padding(paddingValues)) {
            // Info card
            Card(
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF1A237E).copy(alpha = 0.4f)),
                shape = RoundedCornerShape(8.dp)
            ) {
                Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.Top) {
                    Icon(Icons.Default.Info, null, tint = Color(0xFF64B5F6), modifier = Modifier.size(18.dp).padding(top = 1.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(
                        "Tambahkan URL repositori ekstensi untuk memasang ekstensi dari sumber yang berbeda.",
                        fontSize = 12.sp,
                        color = Color(0xFF90CAF9),
                        lineHeight = 18.sp
                    )
                }
            }

            if (repos.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Default.Widgets, null, tint = Color.Gray, modifier = Modifier.size(64.dp))
                        Spacer(Modifier.height(8.dp))
                        Text("Belum ada repositori", color = Color.Gray)
                        Text("Tekan '+' untuk menambahkan", color = Color.Gray.copy(alpha = 0.6f), fontSize = 12.sp)
                    }
                }
            } else {
                LazyColumn {
                    itemsIndexed(repos) { index, repo ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                color = Color(0xFF4CAF50).copy(alpha = 0.15f),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.size(40.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(Icons.Default.Link, null, tint = Color(0xFF4CAF50), modifier = Modifier.size(22.dp))
                                }
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(repo.name, fontWeight = FontWeight.Medium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text(repo.url, fontSize = 11.sp, color = Color.Gray, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                            IconButton(onClick = {
                                updateRepos(repos.toMutableList().also { it.removeAt(index) })
                            }) {
                                Icon(Icons.Default.Delete, null, tint = Color(0xFFE57373), modifier = Modifier.size(20.dp))
                            }
                        }
                        HorizontalDivider(color = Color.White.copy(alpha = 0.05f))
                    }
                }
            }
        }
    }

    // Add Repo Sheet
    if (showAddSheet) {
        ModalBottomSheet(
            onDismissRequest = { showAddSheet = false; newRepoUrl = "" },
            containerColor = Color(0xFF1C1C1C)
        ) {
            Column(
                modifier = Modifier.padding(16.dp).padding(bottom = 32.dp)
            ) {
                Text("Tambah Repositori", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                Spacer(Modifier.height(16.dp))
                OutlinedTextField(
                    value = newRepoUrl,
                    onValueChange = { newRepoUrl = it },
                    label = { Text("URL Repositori") },
                    placeholder = { Text("https://...index.min.json", fontSize = 12.sp) },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color(0xFF4CAF50),
                        cursorColor = Color(0xFF4CAF50)
                    )
                )
                Spacer(Modifier.height(16.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = { showAddSheet = false; newRepoUrl = "" },
                        modifier = Modifier.weight(1f)
                    ) { Text("Batal") }
                    Button(
                        onClick = {
                            if (newRepoUrl.isNotBlank()) {
                                val name = newRepoUrl.split("/").getOrNull(4)?.replace("-", " ") ?: "Repo Baru"
                                val newRepos = repos + ExtensionRepo(
                                    id = (repos.size + 1).toString(),
                                    name = name.replaceFirstChar { it.uppercase() },
                                    url = newRepoUrl
                                )
                                updateRepos(newRepos)
                                showAddSheet = false
                                newRepoUrl = ""
                            }
                        },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4CAF50))
                    ) { Text("Tambah") }
                }
            }
        }
    }
}
