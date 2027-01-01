package com.hamo.iosphone.data

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

object Prefs {
    private const val FILE = "ios_phone_prefs"
    private lateinit var sp: android.content.SharedPreferences

    var arabic by mutableStateOf(true)
        private set
    var dark by mutableStateOf(true)
        private set
    var motion by mutableStateOf(true)
        private set
    var wallpaper by mutableStateOf(0)
        private set
    var wallpaperUri by mutableStateOf<String?>(null)
        private set
    var searchWeb by mutableStateOf(true)
        private set

    fun init(context: Context) {
        if (::sp.isInitialized) return
        sp = context.applicationContext.getSharedPreferences(FILE, Context.MODE_PRIVATE)
        arabic = sp.getBoolean("arabic", true)
        dark = sp.getBoolean("dark", true)
        motion = sp.getBoolean("motion", true)
        wallpaper = sp.getInt("wallpaper", 0)
        wallpaperUri = sp.getString("wallpaper_uri", null)
        searchWeb = sp.getBoolean("search_web", true)
    }

    fun applyArabic(value: Boolean) { arabic = value; sp.edit().putBoolean("arabic", value).apply() }
    fun applyDark(value: Boolean) { dark = value; sp.edit().putBoolean("dark", value).apply() }
    fun applyMotion(value: Boolean) { motion = value; sp.edit().putBoolean("motion", value).apply() }
    fun applyWallpaper(index: Int) { wallpaper = index; wallpaperUri = null; sp.edit().putInt("wallpaper", index).remove("wallpaper_uri").apply() }
    fun applyWallpaperUri(uri: String?) { wallpaperUri = uri; sp.edit().putString("wallpaper_uri", uri).apply() }
    fun applySearchWeb(value: Boolean) { searchWeb = value; sp.edit().putBoolean("search_web", value).apply() }

    fun raw(): android.content.SharedPreferences = sp
}
