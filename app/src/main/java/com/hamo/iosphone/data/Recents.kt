package com.hamo.iosphone.data

import android.content.Context
import org.json.JSONArray

object Recents {
    private const val KEY = "recent_apps"
    private var cache: List<String> = emptyList()
    private var loaded = false

    private fun load(ctx: Context): List<String> {
        if (!loaded) {
            val raw = Prefs.raw().getString(KEY, null)
            cache = if (raw.isNullOrBlank()) emptyList() else runCatching {
                val arr = JSONArray(raw)
                (0 until arr.length()).map { arr.getString(it) }
            }.getOrDefault(emptyList())
            loaded = true
        }
        return cache
    }

    fun list(ctx: Context): List<String> = load(ctx)

    fun push(ctx: Context, pkg: String) {
        val current = load(ctx).toMutableList()
        current.remove(pkg)
        current.add(0, pkg)
        while (current.size > 12) current.removeAt(current.size - 1)
        cache = current
        Prefs.raw().edit().putString(KEY, JSONArray(current).toString()).apply()
    }

    fun remove(ctx: Context, pkg: String) {
        val current = load(ctx).toMutableList()
        current.remove(pkg)
        cache = current
        Prefs.raw().edit().putString(KEY, JSONArray(current).toString()).apply()
    }

    fun clear(ctx: Context) {
        cache = emptyList()
        Prefs.raw().edit().putString(KEY, "[]").apply()
    }
}
