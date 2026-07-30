package com.lembar.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import com.lembar.app.ui.browse.BrowseScreen
import com.lembar.app.ui.detail.ComicDetailScreen
import com.lembar.app.ui.library.LibraryScreen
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
    data class ComicDetail(val comicId: String) : NavRoute()
    data class ComicReader(val comicId: String, val chapterId: String) : NavRoute()
    data class SourceDetails(val extensionId: String) : NavRoute()
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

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
    var currentRoute by remember { mutableStateOf<NavRoute>(NavRoute.Library) }

    // If on a "full screen" sub-route (not a main tab), hide the bottom bar
    val isFullScreen = currentRoute !is NavRoute.Library
            && currentRoute !is NavRoute.Updates
            && currentRoute !is NavRoute.Browse

    if (isFullScreen) {
        // Sub-screens without bottom nav
        when (val route = currentRoute) {
            is NavRoute.Settings -> SettingsScreen(onBack = { currentRoute = NavRoute.Library })
            is NavRoute.ExtensionRepo -> ExtensionRepoScreen(onBack = { currentRoute = NavRoute.Browse })
            is NavRoute.LanguageFilter -> LanguageFilterScreen(onBack = { currentRoute = NavRoute.Browse })
            is NavRoute.ComicDetail -> ComicDetailScreen(
                comicId = route.comicId,
                onBack = { currentRoute = NavRoute.Library },
                onChapterClick = { _, chapter ->
                    currentRoute = NavRoute.ComicReader(route.comicId, chapter.id)
                }
            )
            is NavRoute.ComicReader -> ComicReaderScreen(
                comicId = route.comicId,
                chapterId = route.chapterId,
                onBack = { currentRoute = NavRoute.ComicDetail(route.comicId) }
            )
            is NavRoute.SourceDetails -> SourceDetailsScreen(
                extensionId = route.extensionId,
                onBack = { currentRoute = NavRoute.Browse },
                onComicClick = { comic -> currentRoute = NavRoute.ComicDetail(comic.id) }
            )
            else -> {}
        }
    } else {
        // Main screens WITH bottom navigation bar
        val selectedTabIndex = when (currentRoute) {
            NavRoute.Library -> 0
            NavRoute.Updates -> 1
            NavRoute.Browse -> 2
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
                                currentRoute = when (index) {
                                    0 -> NavRoute.Library
                                    1 -> NavRoute.Updates
                                    2 -> NavRoute.Browse
                                    else -> NavRoute.Library
                                }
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
                        onComicClick = { comic -> currentRoute = NavRoute.ComicDetail(comic.id) },
                        onSettingsClick = { currentRoute = NavRoute.Settings }
                    )
                    NavRoute.Updates -> UpdatesScreen(
                        onComicClick = { comicId -> currentRoute = NavRoute.ComicDetail(comicId) }
                    )
                    NavRoute.Browse -> BrowseScreen(
                        onExtensionClick = { ext -> currentRoute = NavRoute.SourceDetails(ext.id) },
                        onExtensionRepoClick = { currentRoute = NavRoute.ExtensionRepo },
                        onLanguageFilterClick = { currentRoute = NavRoute.LanguageFilter }
                    )
                    else -> {}
                }
            }
        }
    }
}
