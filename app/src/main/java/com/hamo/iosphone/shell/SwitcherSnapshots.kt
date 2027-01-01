package com.hamo.iosphone.shell

import androidx.compose.ui.graphics.ImageBitmap

/** One still per app, taken when the switcher opens, so cards look like the app they show. */
object SwitcherSnapshots {
    private val map = mutableMapOf<String, ImageBitmap>()

    fun put(key: String, bitmap: ImageBitmap?) {
        if (bitmap == null) return
        if (map.size > 6) map.clear()
        map[key] = bitmap
    }

    fun get(key: String): ImageBitmap? = map[key]
}
