package com.hamo.iosphone.util

import android.content.Context
import com.hamo.iosphone.data.Prefs
import org.json.JSONArray
import org.json.JSONObject

object NotesRepo {

    data class Note(val id: String, val title: String, val body: String, val updatedAt: Long)

    private const val KEY = "notes_json"

    fun load(context: Context): List<Note> {
        Prefs.init(context)
        val raw = Prefs.raw().getString(KEY, null) ?: return emptyList()
        return runCatching {
            val array = JSONArray(raw)
            (0 until array.length()).map { i ->
                val obj = array.getJSONObject(i)
                Note(
                    id = obj.optString("id"),
                    title = obj.optString("title"),
                    body = obj.optString("body"),
                    updatedAt = obj.optLong("updatedAt")
                )
            }.sortedByDescending { it.updatedAt }
        }.getOrDefault(emptyList())
    }

    fun save(context: Context, notes: List<Note>) {
        Prefs.init(context)
        val array = JSONArray()
        notes.forEach { note ->
            array.put(
                JSONObject()
                    .put("id", note.id)
                    .put("title", note.title)
                    .put("body", note.body)
                    .put("updatedAt", note.updatedAt)
            )
        }
        Prefs.raw().edit().putString(KEY, array.toString()).apply()
    }
}
