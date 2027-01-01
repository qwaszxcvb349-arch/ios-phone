package com.hamo.iosphone.data

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

object Folders {

    data class Folder(val id: String, val name: String, val items: List<String>)

    private const val KEY = "folders_json"

    fun load(context: Context): List<Folder> {
        Prefs.init(context)
        val raw = Prefs.raw().getString(KEY, null) ?: return emptyList()
        return runCatching {
            val array = JSONArray(raw)
            (0 until array.length()).mapNotNull { i ->
                val obj = array.getJSONObject(i)
                val items = mutableListOf<String>()
                val arr = obj.optJSONArray("items") ?: JSONArray()
                for (j in 0 until arr.length()) items.add(arr.getString(j))
                Folder(obj.optString("id"), obj.optString("name"), items)
            }
        }.getOrDefault(emptyList())
    }

    fun save(context: Context, folders: List<Folder>) {
        Prefs.init(context)
        val array = JSONArray()
        folders.forEach { folder ->
            array.put(
                JSONObject()
                    .put("id", folder.id)
                    .put("name", folder.name)
                    .put("items", JSONArray(folder.items))
            )
        }
        Prefs.raw().edit().putString(KEY, array.toString()).apply()
    }

    fun folderOf(folders: List<Folder>, key: String): Folder? =
        folders.firstOrNull { it.items.contains(key) }

    fun addToFolder(context: Context, folders: List<Folder>, folderId: String, key: String): List<Folder> {
        val updated = folders.map { folder ->
            when {
                folder.id == folderId && !folder.items.contains(key) -> folder.copy(items = folder.items + key)
                folder.items.contains(key) && folder.id != folderId -> folder.copy(items = folder.items - key)
                else -> folder
            }
        }
        save(context, updated)
        return updated
    }

    fun removeFromFolder(context: Context, folders: List<Folder>, key: String): List<Folder> {
        val updated = folders.map { folder ->
            if (folder.items.contains(key)) folder.copy(items = folder.items - key) else folder
        }
        save(context, updated)
        return updated
    }

    fun create(context: Context, folders: List<Folder>, name: String, items: List<String>): List<Folder> {
        val id = "f" + System.currentTimeMillis()
        val cleaned = folders.map { folder -> folder.copy(items = folder.items - items.toSet()) }
        val updated = cleaned + Folder(id, name, items)
        save(context, updated)
        return updated
    }

    fun rename(context: Context, folders: List<Folder>, id: String, name: String): List<Folder> {
        val updated = folders.map { if (it.id == id) it.copy(name = name) else it }
        save(context, updated)
        return updated
    }

    fun delete(context: Context, folders: List<Folder>, id: String): List<Folder> {
        val updated = folders.filterNot { it.id == id }
        save(context, updated)
        return updated
    }
}
