package com.hamo.iosphone.util

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.Settings

object Intents {

    fun safeStart(context: Context, intent: Intent): Boolean {
        return runCatching {
            context.startActivity(intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
            true
        }.getOrDefault(false)
    }

    fun openAppInfo(context: Context, pkg: String) {
        safeStart(context, Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:$pkg")))
    }

    fun uninstall(context: Context, pkg: String) {
        safeStart(context, Intent(Intent.ACTION_DELETE, Uri.parse("package:$pkg")))
    }

    fun dial(context: Context, number: String) {
        safeStart(context, Intent(Intent.ACTION_DIAL, Uri.parse("tel:" + Uri.encode(number))))
    }

    fun sms(context: Context, number: String) {
        safeStart(context, Intent(Intent.ACTION_SENDTO, Uri.parse("smsto:" + Uri.encode(number))))
    }

    fun openUrl(context: Context, url: String) {
        safeStart(context, Intent(Intent.ACTION_VIEW, Uri.parse(url)))
    }

    fun appSettings(context: Context, pkg: String) {
        openAppInfo(context, pkg)
    }

    fun notificationListenerSettings(context: Context) {
        safeStart(context, Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS))
    }

    fun writeSettings(context: Context) {
        safeStart(context, Intent(Settings.ACTION_MANAGE_WRITE_SETTINGS, Uri.parse("package:" + context.packageName)))
    }

    fun homeSettings(context: Context) {
        safeStart(context, Intent(Settings.ACTION_HOME_SETTINGS))
    }

    fun system(context: Context, action: String) {
        safeStart(context, Intent(action))
    }

    fun wifiPanel(context: Context) {
        if (!safeStart(context, Intent("android.settings.panel.action.WIFI"))) {
            system(context, Settings.ACTION_WIFI_SETTINGS)
        }
    }

    fun internetPanel(context: Context) {
        if (!safeStart(context, Intent("android.settings.panel.action.INTERNET_CONNECTIVITY"))) {
            system(context, Settings.ACTION_WIRELESS_SETTINGS)
        }
    }

    fun bluetoothPanel(context: Context) {
        if (!safeStart(context, Intent("android.settings.panel.action.BLUETOOTH"))) {
            system(context, Settings.ACTION_BLUETOOTH_SETTINGS)
        }
    }

    fun volumePanel(context: Context) {
        if (!safeStart(context, Intent("android.settings.panel.action.VOLUME"))) {
            system(context, Settings.ACTION_SOUND_SETTINGS)
        }
    }

    fun share(context: Context, text: String, subject: String? = null) {
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, text)
            if (subject != null) putExtra(Intent.EXTRA_SUBJECT, subject)
        }
        safeStart(context, Intent.createChooser(intent, null))
    }

    fun shareText(context: Context, text: String) {
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, text)
        }
        safeStart(context, Intent.createChooser(intent, null))
    }

    fun shareUri(context: Context, uri: Uri, mime: String) {
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = mime
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        safeStart(context, Intent.createChooser(intent, null))
    }
}
