package com.hamo.iosphone.service

import android.app.Notification
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import com.hamo.iosphone.data.Prefs

class NotifListener : NotificationListenerService() {

    companion object {
        var instance: NotifListener? = null
    }

    override fun onCreate() {
        super.onCreate()
        instance = this
    }

    override fun onDestroy() {
        if (instance === this) instance = null
        super.onDestroy()
    }

    override fun onListenerConnected() {
        super.onListenerConnected()
        refresh()
    }

    override fun onNotificationPosted(sbn: StatusBarNotification?) {
        val notification = sbn?.notification ?: return
        if (sbn.packageName == packageName) return
        val extras = notification.extras ?: return
        val title = extras.getCharSequence(Notification.EXTRA_TITLE)?.toString().orEmpty()
        val text = (extras.getCharSequence(Notification.EXTRA_TEXT)
            ?: extras.getCharSequence(Notification.EXTRA_BIG_TEXT)
            ?: extras.getCharSequence(Notification.EXTRA_SUMMARY_TEXT))?.toString().orEmpty()
        val label = runCatching {
            val pm = packageManager
            pm.getApplicationLabel(pm.getApplicationInfo(sbn.packageName, 0)).toString()
        }.getOrDefault(sbn.packageName)
        val icon = runCatching { packageManager.getApplicationIcon(sbn.packageName) }.getOrNull()
        val ongoing = (notification.flags and Notification.FLAG_ONGOING_EVENT) != 0
        NotifStore.put(
            NotifItem(
                key = sbn.key,
                pkg = sbn.packageName,
                appLabel = label,
                title = title.ifBlank { label },
                text = text,
                time = sbn.postTime,
                ongoing = ongoing,
                icon = icon,
                contentIntent = notification.contentIntent
            )
        )
    }

    override fun onNotificationRemoved(sbn: StatusBarNotification?) {
        sbn?.key?.let { NotifStore.remove(it) }
    }

    private fun refresh() {
        runCatching {
            activeNotifications?.forEach { onNotificationPosted(it) }
        }
    }
}
