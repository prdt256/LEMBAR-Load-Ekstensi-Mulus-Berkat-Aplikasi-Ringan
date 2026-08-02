package com.lembar.app.data

import android.content.Context
import android.content.SharedPreferences
import com.lembar.app.ui.model.ComicItem
import org.json.JSONArray
import org.json.JSONObject

/**
 * Manajer pustaka (favorit) komik.
 * Menyimpan daftar komik yang ditambahkan user ke "Pustaka" menggunakan SharedPreferences.
 * Ringan, tidak perlu dependency Room.
 */
object LibraryManager {

    private const val PREFS_NAME = "lembar_library"
    private const val KEY_LIBRARY = "library_items"

    private var prefs: SharedPreferences? = null

    // Reactive state — akan trigger recomposition otomatis di Composable
    var libraryItems = androidx.compose.runtime.mutableStateListOf<ComicItem>()
        private set

    fun init(context: Context) {
        prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        loadFromPrefs()
    }

    fun addToLibrary(comic: ComicItem) {
        if (libraryItems.any { it.id == comic.id && it.sourceName == comic.sourceName }) return
        libraryItems.add(0, comic.copy(isFavorite = true))
        persistToPrefs()
    }

    fun removeFromLibrary(comicId: String, sourceName: String = "") {
        libraryItems.removeAll {
            it.id == comicId && (sourceName.isBlank() || it.sourceName == sourceName)
        }
        persistToPrefs()
    }

    fun isInLibrary(comicId: String, sourceName: String = ""): Boolean {
        return libraryItems.any {
            it.id == comicId && (sourceName.isBlank() || it.sourceName == sourceName)
        }
    }

    fun clearLibrary() {
        libraryItems.clear()
        persistToPrefs()
    }

    // ─────────────────────────────────────────────────────────────────────────
    // Persistence
    // ─────────────────────────────────────────────────────────────────────────

    private fun persistToPrefs() {
        val arr = JSONArray()
        libraryItems.forEach { comic ->
            val obj = JSONObject()
            obj.put("id", comic.id)
            obj.put("title", comic.title)
            obj.put("coverUrl", comic.coverUrl)
            obj.put("currentChapter", comic.currentChapter)
            obj.put("sourceName", comic.sourceName)
            obj.put("author", comic.author)
            obj.put("status", comic.status)
            obj.put("description", comic.description)
            obj.put("totalChapters", comic.totalChapters)

            val genresArr = JSONArray()
            comic.genres.forEach { genresArr.put(it) }
            obj.put("genres", genresArr)

            val infoObj = JSONObject()
            comic.info.forEach { (key, value) ->
                infoObj.put(key, value)
            }
            obj.put("info", infoObj)

            arr.put(obj)
        }
        prefs?.edit()?.putString(KEY_LIBRARY, arr.toString())?.apply()
    }

    private fun loadFromPrefs() {
        val raw = prefs?.getString(KEY_LIBRARY, "[]") ?: "[]"
        libraryItems.clear()
        try {
            val arr = JSONArray(raw)
            for (i in 0 until arr.length()) {
                val obj = arr.getJSONObject(i)

                val genresArr = obj.optJSONArray("genres")
                val genres = mutableListOf<String>()
                if (genresArr != null) {
                    for (j in 0 until genresArr.length()) {
                        genres.add(genresArr.getString(j))
                    }
                }

                val infoObj = obj.optJSONObject("info")
                val infoMap = mutableMapOf<String, String>()
                if (infoObj != null) {
                    val keys = infoObj.keys()
                    while (keys.hasNext()) {
                        val key = keys.next()
                        infoMap[key] = infoObj.optString(key)
                    }
                }

                libraryItems.add(
                    ComicItem(
                        id = obj.optString("id"),
                        title = obj.optString("title", "Unknown"),
                        coverUrl = obj.optString("coverUrl", ""),
                        currentChapter = obj.optString("currentChapter", ""),
                        sourceName = obj.optString("sourceName", ""),
                        author = obj.optString("author", "Unknown"),
                        status = obj.optString("status", "Unknown"),
                        description = obj.optString("description", ""),
                        totalChapters = obj.optInt("totalChapters", 0),
                        genres = genres,
                        isFavorite = true,
                        info = infoMap
                    )
                )
            }
        } catch (e: Exception) {
            android.util.Log.e("LibraryManager", "Error loading library", e)
        }
    }
}
