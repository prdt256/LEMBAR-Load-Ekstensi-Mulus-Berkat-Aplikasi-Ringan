package com.lembar.app.engine

import android.content.Context
import android.content.SharedPreferences
import com.lembar.app.ui.settings.ExtensionRepo
import org.json.JSONArray
import org.json.JSONObject

class RepoManager(context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences("lembar_repos", Context.MODE_PRIVATE)

    fun getRepos(): List<ExtensionRepo> {
        val reposString = prefs.getString("repos", "[]") ?: "[]"
        val list = mutableListOf<ExtensionRepo>()
        try {
            val jsonArray = JSONArray(reposString)
            for (i in 0 until jsonArray.length()) {
                val obj = jsonArray.getJSONObject(i)
                list.add(
                    ExtensionRepo(
                        id = obj.getString("id"),
                        name = obj.getString("name"),
                        url = obj.getString("url")
                    )
                )
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return list
    }

    fun saveRepos(repos: List<ExtensionRepo>) {
        val jsonArray = JSONArray()
        for (repo in repos) {
            val obj = JSONObject()
            obj.put("id", repo.id)
            obj.put("name", repo.name)
            obj.put("url", repo.url)
            jsonArray.put(obj)
        }
        prefs.edit().putString("repos", jsonArray.toString()).apply()
    }
}
