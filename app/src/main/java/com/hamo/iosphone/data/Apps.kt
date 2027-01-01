package com.hamo.iosphone.data

import android.content.Context
import android.content.Intent
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.Canvas
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.core.graphics.drawable.toBitmap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

data class AppEntry(
    val pkg: String,
    val label: String,
    val icon: ImageBitmap?,
    val isSystem: Boolean,
)

class AppRepository(private val context: Context) {

    private val pm: PackageManager = context.packageManager
    private val iconCache = HashMap<String, ImageBitmap?>()

    @Volatile
    private var cached: List<AppEntry> = emptyList()

    fun cachedApps(): List<AppEntry> = cached

    suspend fun load(force: Boolean = false): List<AppEntry> = withContext(Dispatchers.IO) {
        if (!force && cached.isNotEmpty()) return@withContext cached
        val launcher = context.packageManager
        val intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        val infos = runCatching { launcher.queryIntentActivities(intent, 0) }.getOrDefault(emptyList())
        val out = LinkedHashMap<String, AppEntry>()
        for (info in infos) {
            val pkg = info.activityInfo.packageName
            if (pkg == context.packageName) continue
            if (out.containsKey(pkg)) continue
            val label = runCatching { info.loadLabel(launcher).toString() }.getOrDefault(pkg)
            val icon = iconFor(pkg, launcher)
            val isSystem = runCatching {
                (launcher.getApplicationInfo(pkg, 0).flags and ApplicationInfo.FLAG_SYSTEM) != 0
            }.getOrDefault(false)
            out[pkg] = AppEntry(pkg, label, icon, isSystem)
        }
        val list = out.values.sortedWith(compareBy { normalize(it.label) })
        cached = list
        list
    }

    fun iconFor(pkg: String): ImageBitmap? {
        if (iconCache.containsKey(pkg)) return iconCache[pkg]
        val value = iconFor(pkg, pm)
        iconCache[pkg] = value
        return value
    }

    private fun iconFor(pkg: String, pm: PackageManager): ImageBitmap? {
        iconCache[pkg]?.let { return it }
        return runCatching {
            val drawable = pm.getApplicationIcon(pkg)
            val bitmap: Bitmap = drawable.toBitmap(width = 192, height = 192)
            val square = Bitmap.createBitmap(192, 192, Bitmap.Config.ARGB_8888)
            val canvas = Canvas(square)
            val scale = minOf(192f / bitmap.width, 192f / bitmap.height)
            val w = (bitmap.width * scale).toInt()
            val h = (bitmap.height * scale).toInt()
            canvas.drawBitmap(bitmap, ((192 - w) / 2).toFloat(), ((192 - h) / 2).toFloat(), null)
            square.asImageBitmap()
        }.getOrNull()
    }

    fun launchIntent(pkg: String): Intent? = pm.getLaunchIntentForPackage(pkg)

    fun labelFor(pkg: String): String = runCatching {
        pm.getApplicationLabel(pm.getApplicationInfo(pkg, 0)).toString()
    }.getOrDefault(pkg)

    fun normalize(text: String): String = text
        .lowercase()
        .replace("أ", "ا").replace("إ", "ا").replace("آ", "ا")
        .replace("ة", "ه").replace("ى", "ي")
        .replace("ً", "").replace("ٌ", "").replace("ٍ", "")
        .replace("َ", "").replace("ُ", "").replace("ِ", "").replace("ّ", "").replace("ْ", "")
        .trim()

    fun search(query: String): List<AppEntry> {
        val q = normalize(query)
        if (q.isBlank()) return cached
        return cached.filter { normalize(it.label).contains(q) || normalize(it.pkg).contains(q) }
    }
}
