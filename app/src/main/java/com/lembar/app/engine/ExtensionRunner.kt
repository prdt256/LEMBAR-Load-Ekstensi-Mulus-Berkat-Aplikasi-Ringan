package com.lembar.app.engine

import android.content.Context
import com.lembar.app.ui.model.ChapterItem
import com.lembar.app.ui.model.ComicItem
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject

data class ComicDetailData(
    val comic: ComicItem,
    val chapters: List<ChapterItem>
)

data class PagedComicList(
    val comics: List<ComicItem>,
    val hasNextPage: Boolean
)

/**
 * Jembatan antara Kotlin & ekstensi JS yang sudah di-install.
 *
 * Engine yang dipakai: WebViewEngine (Hidden Chromium WebView di background).
 * Setiap pemanggilan membuat WebView baru agar tidak ada state/cookie yang bocor
 * antar sesi ekstensi yang berbeda.
 */
object ExtensionRunner {

    /**
     * Menjalankan fungsi getPopular(page) dari ekstensi yang dipilih.
     */
    suspend fun getPopular(context: Context, extensionId: String, page: Int = 1): PagedComicList =
        runExtensionFn(context, extensionId) { varName ->
            """
            var ext = $varName;
            var src = ext.source || ext;
            if (typeof src.getPopular === 'function') {
                var p = src.getPopular($page);
                if (p && typeof p.then === 'function') {
                    p.then(function(res) {
                        window.Android.sendResult(JSON.stringify(res));
                    }).catch(function(e) {
                        window.Android.sendError(String(e));
                    });
                } else {
                    window.Android.sendResult(JSON.stringify(p || { manga: [], hasNextPage: false }));
                }
            } else {
                window.Android.sendError('getPopular not found in extension: $extensionId');
            }
            """.trimIndent()
        }

    /**
     * Menjalankan fungsi search(query, page) dari ekstensi yang dipilih.
     */
    suspend fun search(context: Context, extensionId: String, query: String, page: Int = 1): PagedComicList =
        runExtensionFn(context, extensionId) { varName ->
            val safeQuery = JSONObject.quote(query)
            """
            var ext = $varName;
            var src = ext.source || ext;
            if (typeof src.search === 'function') {
                var p = src.search($safeQuery, $page);
                if (p && typeof p.then === 'function') {
                    p.then(function(res) {
                        window.Android.sendResult(JSON.stringify(res));
                    }).catch(function(e) {
                        window.Android.sendError(String(e));
                    });
                } else {
                    window.Android.sendResult(JSON.stringify(p || { manga: [], hasNextPage: false }));
                }
            } else {
                window.Android.sendError('search not found in extension: $extensionId');
            }
            """.trimIndent()
        }

    /**
     * Menjalankan fungsi getDetail(mangaId) dari ekstensi yang dipilih.
     * Mengembalikan [ComicDetailData] berisi info komik + daftar chapter.
     */
    suspend fun getDetail(context: Context, extensionId: String, comicId: String): ComicDetailData? =
        withContext(Dispatchers.IO) {
            try {
                val rawJson = executeRaw(context, extensionId) { varName ->
                    val safeId = JSONObject.quote(comicId)
                    """
                    var ext = $varName;
                    var src = ext.source || ext;
                    if (typeof src.getDetail === 'function') {
                        var p = src.getDetail($safeId);
                        if (p && typeof p.then === 'function') {
                            p.then(function(res) {
                                window.Android.sendResult(JSON.stringify(res));
                            }).catch(function(e) {
                                window.Android.sendError(String(e));
                            });
                        } else {
                            window.Android.sendResult(JSON.stringify(p || {}));
                        }
                    } else {
                        window.Android.sendError('getDetail not found in extension: $extensionId');
                    }
                    """.trimIndent()
                }

                if (rawJson.isBlank()) return@withContext null
                parseComicDetail(rawJson, comicId, extensionId)
            } catch (e: Exception) {
                android.util.Log.e("ExtensionRunner", "Error getDetail for $comicId", e)
                null
            }
        }

    /**
     * Menjalankan fungsi getPageList(chapterId) dari ekstensi yang dipilih.
     * Mengembalikan daftar URL gambar untuk chapter tersebut.
     */
    suspend fun getPageList(context: Context, extensionId: String, chapterId: String): List<String> =
        withContext(Dispatchers.IO) {
            try {
                val rawJson = executeRaw(context, extensionId) { varName ->
                    val safeId = JSONObject.quote(chapterId)
                    """
                    var ext = $varName;
                    var src = ext.source || ext;
                    if (typeof src.getPageList === 'function') {
                        var p = src.getPageList($safeId);
                        if (p && typeof p.then === 'function') {
                            p.then(function(res) {
                                window.Android.sendResult(JSON.stringify(res));
                            }).catch(function(e) {
                                window.Android.sendError(String(e));
                            });
                        } else {
                            window.Android.sendResult(JSON.stringify(p || []));
                        }
                    } else {
                        window.Android.sendError('getPageList not found in extension: $extensionId');
                    }
                    """.trimIndent()
                }

                if (rawJson.isBlank()) return@withContext emptyList()
                parsePageList(rawJson)
            } catch (e: Exception) {
                android.util.Log.e("ExtensionRunner", "Error getPageList for $chapterId", e)
                emptyList()
            }
        }

    // ─────────────────────────────────────────────────────────────────────────
    // Private Helpers
    // ─────────────────────────────────────────────────────────────────────────

    private suspend fun executeRaw(
        context: Context,
        extensionId: String,
        block: (jsVarName: String) -> String
    ): String {
        val extFileManager = ExtensionManager(context)
        val jsCode = extFileManager.getExtensionCode("$extensionId.js")
            ?: return "".also {
                android.util.Log.e("ExtensionRunner", "File ekstensi tidak ditemukan: $extensionId.js")
            }

        val baseUrl = com.lembar.app.ui.model.ExtensionManager.extensions
            .find { it.id == extensionId }
            ?.baseUrl
            ?.takeIf { it.isNotBlank() }
            ?: "https://www.google.com"

        val varName = "LembarExt_${extensionId.replace("-", "_")}"
        val callScript = block(varName)

        val engine = WebViewEngine(context)
        return engine.execute(
            baseUrl = baseUrl,
            jsCode = jsCode,
            callScript = callScript,
            timeoutMs = 20_000L
        )
    }

    private suspend fun runExtensionFn(
        context: Context,
        extensionId: String,
        block: (jsVarName: String) -> String
    ): PagedComicList {
        val rawJson = executeRaw(context, extensionId, block)
        return parseComicList(rawJson, extensionId)
    }

    private fun parseComicList(json: String, sourceName: String): PagedComicList {
        if (json.isBlank()) return PagedComicList(emptyList(), false)
        return try {
            val obj = JSONObject(json)
            val arr: JSONArray = obj.optJSONArray("manga") ?: return PagedComicList(emptyList(), false)
            val hasNextPage = obj.optBoolean("hasNextPage", false)
            val result = mutableListOf<ComicItem>()
            for (i in 0 until arr.length()) {
                val item = arr.getJSONObject(i)
                result.add(
                    ComicItem(
                        id = item.optString("id", ""),
                        title = item.optString("title", "Unknown"),
                        coverUrl = item.optString("coverUrl", ""),
                        currentChapter = item.optString("latestChapter", ""),
                        sourceName = sourceName,
                        author = item.optString("author", ""),
                        status = item.optString("status", "unknown"),
                        genres = emptyList()
                    )
                )
            }
            PagedComicList(result, hasNextPage)
        } catch (e: Exception) {
            android.util.Log.e("ExtensionRunner", "Gagal parse JSON: $json", e)
            PagedComicList(emptyList(), false)
        }
    }

    private fun parseComicDetail(json: String, comicId: String, sourceName: String): ComicDetailData {
        val obj = JSONObject(json)
        val title = obj.optString("title", "Unknown Title")
        val coverUrl = obj.optString("coverUrl", "")
        val description = obj.optString("description", "Tidak ada deskripsi.")
        val status = obj.optString("status", "Unknown")

        val genresArr = obj.optJSONArray("genres")
        val genres = mutableListOf<String>()
        if (genresArr != null) {
            for (i in 0 until genresArr.length()) {
                genres.add(genresArr.getString(i))
            }
        }

        val authorsArr = obj.optJSONArray("authors")
        val authorStr = if (authorsArr != null && authorsArr.length() > 0) {
            authorsArr.getString(0)
        } else {
            obj.optString("author", "Unknown Author")
        }

        val infoMap = mutableMapOf<String, String>()
        val infoObj = obj.optJSONObject("info")
        if (infoObj != null) {
            val keys = infoObj.keys()
            while (keys.hasNext()) {
                val key = keys.next()
                infoMap[key] = infoObj.optString(key)
            }
        }

        val chaptersArr = obj.optJSONArray("chapters") ?: JSONArray()
        val chapters = mutableListOf<ChapterItem>()
        for (i in 0 until chaptersArr.length()) {
            val chObj = chaptersArr.getJSONObject(i)
            val chId = chObj.optString("id", "")
            val chName = chObj.optString("name", "Chapter ${i + 1}")
            val uploadedAt = chObj.optString("uploadedAt", "")

            chapters.add(
                ChapterItem(
                    id = chId,
                    title = chName,
                    chapterNumber = (chaptersArr.length() - i).toFloat(),
                    uploadedAt = uploadedAt,
                    scanlationGroup = "",
                    isRead = false,
                    isDownloaded = false,
                    pageCount = 0
                )
            )
        }

        val comicItem = ComicItem(
            id = comicId,
            title = title,
            coverUrl = coverUrl,
            currentChapter = chapters.firstOrNull()?.title ?: "",
            sourceName = sourceName,
            author = authorStr,
            status = status,
            genres = genres,
            description = description,
            totalChapters = chapters.size,
            unreadCount = chapters.size,
            isFavorite = false,
            info = infoMap
        )

        return ComicDetailData(comicItem, chapters)
    }

    private fun parsePageList(json: String): List<String> {
        val pages = mutableListOf<String>()
        try {
            if (json.startsWith("[")) {
                val arr = JSONArray(json)
                for (i in 0 until arr.length()) {
                    pages.add(arr.getString(i))
                }
            } else {
                val obj = JSONObject(json)
                val arr = obj.optJSONArray("pages")
                if (arr != null) {
                    for (i in 0 until arr.length()) {
                        pages.add(arr.getString(i))
                    }
                }
            }
        } catch (e: Exception) {
            android.util.Log.e("ExtensionRunner", "Error parsing page list: $json", e)
        }
        return pages
    }
}
