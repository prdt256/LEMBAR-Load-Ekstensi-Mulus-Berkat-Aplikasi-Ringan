package com.lembar.app.ui.navigation

sealed class Screen(val route: String) {
    object Library : Screen("library")
    object Updates : Screen("updates")
    object Browse : Screen("browse")
    object Settings : Screen("settings")
    object ExtensionRepo : Screen("extension_repo")
    object LanguageFilter : Screen("language_filter")
    object ComicDetail : Screen("comic_detail/{comicId}") {
        fun createRoute(comicId: String) = "comic_detail/$comicId"
    }
    object ComicReader : Screen("comic_reader/{comicId}/{chapterId}") {
        fun createRoute(comicId: String, chapterId: String) = "comic_reader/$comicId/$chapterId"
    }
    object SourceDetails : Screen("source_details/{extensionId}") {
        fun createRoute(extensionId: String) = "source_details/$extensionId"
    }
}
