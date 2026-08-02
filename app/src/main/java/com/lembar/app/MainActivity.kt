package com.lembar.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import com.lembar.app.ui.browse.BrowseScreen
import com.lembar.app.ui.browse.WebViewScreen
import com.lembar.app.ui.detail.ComicDetailScreen
import com.lembar.app.ui.library.LibraryScreen
import com.lembar.app.ui.model.ComicItem
import com.lembar.app.ui.reader.ComicReaderScreen
import com.lembar.app.ui.settings.ExtensionRepoScreen
import com.lembar.app.ui.settings.LanguageFilterScreen
import com.lembar.app.ui.settings.SettingsScreen
import com.lembar.app.ui.source.SourceDetailsScreen
import com.lembar.app.ui.updates.UpdatesScreen

sealed class NavRoute {
    object Library : NavRoute()
    object Updates : NavRoute()
    object Browse : NavRoute()
    object Settings : NavRoute()
    object ExtensionRepo : NavRoute()
    object LanguageFilter : NavRoute()
    data class ComicDetail(val comicId: String, val extensionId: String = "") : NavRoute()
    data class ComicReader(val comicId: String, val chapterId: String, val extensionId: String = "") : NavRoute()
    data class SourceDetails(val extensionId: String) : NavRoute()
    data class WebViewBrowser(val url: String, val title: String) : NavRoute()
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        com.lembar.app.ui.model.ExtensionManager.init(applicationContext)
        com.lembar.app.data.LibraryManager.init(applicationContext)
        com.lembar.app.data.HistoryManager.init(applicationContext)

        setContent {
            val darkColorScheme = darkColorScheme(
                primary = Color(0xFF4CAF50),
                secondary = Color(0xFF4CAF50),
                background = Color.Black,
                surface = Color(0xFF121212),
                surfaceVariant = Color(0xFF1C1C1C),
                onBackground = Color.White,
                onSurface = Color.White,
                onSurfaceVariant = Color(0xFFBBBBBB),
                outline = Color(0xFF333333)
            )

            MaterialTheme(colorScheme = darkColorScheme) {
                AppHost()
            }
        }
    }
}

@Composable
fun AppHost() {
    // ── Back Stack ──────────────────────────────────────────────────────────
    // Menggunakan mutableStateListOf agar Compose dapat melacak perubahan list
    // dan melakukan recomposition saat navigasi push/pop terjadi.
    val navStack = remember { mutableStateListOf<NavRoute>(NavRoute.Library) }
    val currentRoute = navStack.lastOrNull() ?: NavRoute.Library

    // Helper: navigasi ke rute baru
    fun navigateTo(route: NavRoute) {
        when (route) {
            // Untuk tab utama: clear stack dan set root baru
            NavRoute.Library, NavRoute.Updates, NavRoute.Browse -> {
                navStack.clear()
                navStack.add(route)
            }
            // Untuk sub-screen: push ke atas stack
            else -> navStack.add(route)
        }
    }

    // Helper: navigasi mundur
    fun navigateBack() {
        if (navStack.size > 1) navStack.removeLast()
    }

    // Intercept tombol back sistem — hanya aktif jika masih ada riwayat di atas root
    BackHandler(enabled = navStack.size > 1) {
        navigateBack()
    }

    // ── Routing ─────────────────────────────────────────────────────────────
    val isMainTab = currentRoute is NavRoute.Library
            || currentRoute is NavRoute.Updates
            || currentRoute is NavRoute.Browse

    if (!isMainTab) {
        // Sub-screens tanpa bottom nav
        when (val route = currentRoute) {
            is NavRoute.Settings -> SettingsScreen(onBack = { navigateBack() })
            is NavRoute.ExtensionRepo -> ExtensionRepoScreen(onBack = { navigateBack() })
            is NavRoute.LanguageFilter -> LanguageFilterScreen(onBack = { navigateBack() })
            is NavRoute.ComicDetail -> ComicDetailScreen(
                comicId = route.comicId,
                extensionId = route.extensionId,
                onBack = { navigateBack() },
                onChapterClick = { chapter ->
                    navigateTo(NavRoute.ComicReader(route.comicId, chapter.id, route.extensionId))
                },
                onOpenWebView = { url, title ->
                    navigateTo(NavRoute.WebViewBrowser(url, title))
                }
            )
            is NavRoute.ComicReader -> ComicReaderScreen(
                comicId = route.comicId,
                chapterId = route.chapterId,
                extensionId = route.extensionId,
                onBack = { navigateBack() }
            )
            is NavRoute.SourceDetails -> SourceDetailsScreen(
                extensionId = route.extensionId,
                onBack = { navigateBack() },
                onComicClick = { comic: ComicItem -> navigateTo(NavRoute.ComicDetail(comic.id, comic.sourceName.ifBlank { route.extensionId })) },
                onBrowseWebsite = { url, title -> navigateTo(NavRoute.WebViewBrowser(url, title)) }
            )
            is NavRoute.WebViewBrowser -> WebViewScreen(
                url = route.url,
                title = route.title,
                onBack = { navigateBack() }
            )
            else -> {}
        }
    } else {
        // Main screens DENGAN bottom navigation bar
        val selectedTabIndex = when (currentRoute) {
            NavRoute.Library -> 0
            NavRoute.Updates -> 1
            NavRoute.Browse  -> 2
            else -> 0
        }
        Scaffold(
            bottomBar = {
                NavigationBar(containerColor = Color.Black) {
                    listOf(
                        Triple(Icons.Default.CollectionsBookmark, Icons.Default.CollectionsBookmark, "Pustaka"),
                        Triple(Icons.Default.Update, Icons.Default.Update, "Terbaru"),
                        Triple(Icons.Default.Explore, Icons.Default.Explore, "Jelajahi")
                    ).forEachIndexed { index, (selectedIcon, unselectedIcon, label) ->
                        NavigationBarItem(
                            selected = selectedTabIndex == index,
                            onClick = {
                                navigateTo(when (index) {
                                    0 -> NavRoute.Library
                                    1 -> NavRoute.Updates
                                    2 -> NavRoute.Browse
                                    else -> NavRoute.Library
                                })
                            },
                            label = { Text(label) },
                            icon = {
                                Icon(
                                    if (selectedTabIndex == index) selectedIcon else unselectedIcon,
                                    contentDescription = label
                                )
                            },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = Color(0xFF4CAF50),
                                selectedTextColor = Color(0xFF4CAF50),
                                unselectedIconColor = Color.Gray,
                                unselectedTextColor = Color.Gray,
                                indicatorColor = Color(0xFF4CAF50).copy(alpha = 0.12f)
                            )
                        )
                    }
                }
            }
        ) { paddingValues ->
            Surface(modifier = Modifier.padding(paddingValues), color = Color.Black) {
                when (currentRoute) {
                    NavRoute.Library -> LibraryScreen(
                        onComicClick = { comic -> navigateTo(NavRoute.ComicDetail(comic.id, comic.sourceName)) },
                        onSettingsClick = { navigateTo(NavRoute.Settings) }
                    )
                    NavRoute.Updates -> UpdatesScreen(
                        onComicClick = { comicId, extId -> navigateTo(NavRoute.ComicDetail(comicId, extId)) },
                        onChapterClick = { comicId, chapterId, extId -> navigateTo(NavRoute.ComicReader(comicId, chapterId, extId)) }
                    )
                    NavRoute.Browse -> BrowseScreen(
                        onExtensionClick = { ext -> navigateTo(NavRoute.SourceDetails(ext.id)) },
                        onComicClick = { comic -> navigateTo(NavRoute.ComicDetail(comic.id, comic.sourceName)) },
                        onExtensionRepoClick = { navigateTo(NavRoute.ExtensionRepo) },
                        onLanguageFilterClick = { navigateTo(NavRoute.LanguageFilter) }
                    )
                    else -> {}
                }
            }
        }
    }
}

