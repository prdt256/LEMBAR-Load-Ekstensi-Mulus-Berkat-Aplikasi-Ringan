package com.lembar.app.data

import android.content.Context
import android.content.SharedPreferences
import org.json.JSONArray
import org.json.JSONObject

/**
 * Data class untuk satu entry riwayat baca.
 */
data class HistoryEntry(
    val comicId: String,
    val comicTitle: String,
    val coverUrl: String,
    val sourceName: String,
    val extensionId: String,
    val lastChapterId: String,
    val lastChapterTitle: String,
    val lastReadTimestamp: Long,     // epoch millis
    val lastPageIndex: Int = 0
)

/**
 * Manajer riwayat baca komik.
 * Menyimpan riwayat chapter terakhir yang dibaca user, diurutkan dari terbaru.
 */
object HistoryManager {

    private const val PREFS_NAME = "lembar_history"
    private const val KEY_HISTORY = "history_items"
    private const val MAX_HISTORY_SIZE = 200

    private var prefs: SharedPreferences? = null

    // Reactive state
    var historyItems = androidx.compose.runtime.mutableStateListOf<HistoryEntry>()
        private set

    fun init(context: Context) {
        prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        loadFromPrefs()
    }

    /**
     * Catat riwayat baca. Jika komik + chapter yang sama sudah ada, hanya update timestamp.
     */
    fun recordRead(
        comicId: String,
        comicTitle: String,
        coverUrl: String,
        sourceName: String,
        extensionId: String,
        chapterId: String,
        chapterTitle: String,
        pageIndex: Int = 0
    ) {
        // Hapus entry lama untuk komik yang sama (update posisi)
        historyItems.removeAll { it.comicId == comicId && it.sourceName == sourceName }

        // Tambahkan di posisi paling atas (terbaru)
        historyItems.add(
            0,
            HistoryEntry(
                comicId = comicId,
                comicTitle = comicTitle,
                coverUrl = coverUrl,
                sourceName = sourceName,
                extensionId = extensionId,
                lastChapterId = chapterId,
                lastChapterTitle = chapterTitle,
                lastReadTimestamp = System.currentTimeMillis(),
                lastPageIndex = pageIndex
            )
        )

        // Trim jika melebihi batas
        while (historyItems.size > MAX_HISTORY_SIZE) {
            historyItems.removeLast()
        }

        persistToPrefs()
    }

    fun clearHistory() {
        historyItems.clear()
        persistToPrefs()
    }

    fun removeEntry(comicId: String, sourceName: String) {
        historyItems.removeAll { it.comicId == comicId && it.sourceName == sourceName }
        persistToPrefs()
    }

    // ─────────────────────────────────────────────────────────────────────────
    // Persistence
    // ─────────────────────────────────────────────────────────────────────────

    private fun persistToPrefs() {
        val arr = JSONArray()
        historyItems.forEach { entry ->
            val obj = JSONObject()
            obj.put("comicId", entry.comicId)
            obj.put("comicTitle", entry.comicTitle)
            obj.put("coverUrl", entry.coverUrl)
            obj.put("sourceName", entry.sourceName)
            obj.put("extensionId", entry.extensionId)
            obj.put("lastChapterId", entry.lastChapterId)
            obj.put("lastChapterTitle", entry.lastChapterTitle)
            obj.put("lastReadTimestamp", entry.lastReadTimestamp)
            obj.put("lastPageIndex", entry.lastPageIndex)
            arr.put(obj)
        }
        prefs?.edit()?.putString(KEY_HISTORY, arr.toString())?.apply()
    }

    private fun loadFromPrefs() {
        val raw = prefs?.getString(KEY_HISTORY, "[]") ?: "[]"
        historyItems.clear()
        try {
            val arr = JSONArray(raw)
            for (i in 0 until arr.length()) {
                val obj = arr.getJSONObject(i)
                historyItems.add(
                    HistoryEntry(
                        comicId = obj.optString("comicId"),
                        comicTitle = obj.optString("comicTitle", "Unknown"),
                        coverUrl = obj.optString("coverUrl", ""),
                        sourceName = obj.optString("sourceName", ""),
                        extensionId = obj.optString("extensionId", ""),
                        lastChapterId = obj.optString("lastChapterId", ""),
                        lastChapterTitle = obj.optString("lastChapterTitle", ""),
                        lastReadTimestamp = obj.optLong("lastReadTimestamp", 0L),
                        lastPageIndex = obj.optInt("lastPageIndex", 0)
                    )
                )
            }
        } catch (e: Exception) {
            android.util.Log.e("HistoryManager", "Error loading history", e)
        }
    }
}
