package com.hamo.iosphone.service

import android.app.PendingIntent
import android.graphics.drawable.Drawable
import androidx.compose.runtime.mutableStateListOf

data class NotifItem(
    val key: String,
    val pkg: String,
    val appLabel: String,
    val title: String,
    val text: String,
    val time: Long,
    val ongoing: Boolean,
    val icon: Drawable?,
    val contentIntent: PendingIntent?,
)

object NotifStore {
    val items = mutableStateListOf<NotifItem>()

    fun put(item: NotifItem) {
        val index = items.indexOfFirst { it.key == item.key }
        if (index >= 0) items[index] = item else items.add(0, item)
    }

    fun remove(key: String) {
        items.removeAll { it.key == key }
    }

    fun clearAll() {
        items.removeAll { !it.ongoing }
    }

    fun snapshot(): List<NotifItem> = items.toList()
}
