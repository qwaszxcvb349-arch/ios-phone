package com.hamo.iosphone.shell

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.hamo.iosphone.data.AppEntry
import com.hamo.iosphone.data.AppRepository
import com.hamo.iosphone.ui.BlurBackdrop
import androidx.compose.ui.graphics.ImageBitmap
import com.hamo.iosphone.data.Prefs
import com.hamo.iosphone.data.Recents
import com.hamo.iosphone.ui.AppGlyphView
import com.hamo.iosphone.ui.CcGlyph
import com.hamo.iosphone.ui.CcGlyphView
import com.hamo.iosphone.ui.IconShape
import com.hamo.iosphone.ui.IosType
import com.hamo.iosphone.ui.tr

object BrowserRequest {
    var pendingQuery: String? = null
}

@Composable
fun AppSwitcher(
    repo: AppRepository,
    backdrop: ImageBitmap?,
    onClose: () -> Unit,
    onOpenIos: (IosAppId) -> Unit,
    onOpenExternal: (AppEntry) -> Unit,
) {
    val context = LocalContext.current
    var entries by remember { mutableStateOf(Recents.list(context)) }

    Box(
        Modifier
            .fillMaxSize()
            .testTag("overlay_switcher")
            .clickable(indication = null, interactionSource = androidx.compose.foundation.interaction.MutableInteractionSource()) { onClose() }
    ) {
        BlurBackdrop(backdrop, tint = Color(0x99000000))
        Column(
            Modifier
                .fillMaxSize()
                .padding(top = 90.dp, bottom = 40.dp)
                .clickable(indication = null, interactionSource = androidx.compose.foundation.interaction.MutableInteractionSource()) {}
        ) {
            if (entries.isEmpty()) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(tr("مفيش تطبيقات مفتوحة", "No recent apps"), style = IosType.headline, color = Color.White.copy(alpha = 0.7f))
                }
            } else {
                LazyRow(
                    Modifier.weight(1f),
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 24.dp),
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    items(entries) { key ->
                        SwitcherCard(
                            key = key,
                            repo = repo,
                            onOpen = {
                                onClose()
                                if (key.startsWith("ios:")) {
                                    runCatching { IosAppId.valueOf(key.removePrefix("ios:")) }.getOrNull()?.let(onOpenIos)
                                } else {
                                    val label = repo.labelFor(key)
                                    onOpenExternal(AppEntry(key, label, repo.iconFor(key), false))
                                }
                            },
                            onRemove = {
                                Recents.remove(context, key)
                                entries = Recents.list(context)
                            }
                        )
                    }
                }
                Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    Text(
                        tr("مسح الكل", "Clear all"),
                        style = IosType.footnote,
                        color = Color.White.copy(alpha = 0.8f),
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(Color(0x33FFFFFF))
                            .clickable {
                                Recents.clear(context)
                                entries = emptyList()
                            }
                            .padding(horizontal = 18.dp, vertical = 8.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun SwitcherCard(
    key: String,
    repo: AppRepository,
    onOpen: () -> Unit,
    onRemove: () -> Unit,
) {
    val iosApp = remember(key) {
        if (key.startsWith("ios:")) runCatching { IosAppId.valueOf(key.removePrefix("ios:")) }.getOrNull() else null
    }
    var dragTotal by remember { mutableStateOf(0f) }
    val colors = iosApp?.colors ?: listOf(Color(0xFF3A3A3C), Color(0xFF1C1C1E))
    Box(
        Modifier
            .width(252.dp)
            .height(470.dp)
            .pointerInput(key) {
                detectVerticalDragGestures(
                    onDragEnd = {
                        if (dragTotal < -80f) onRemove()
                        dragTotal = 0f
                    },
                    onVerticalDrag = { _, amount -> dragTotal += amount }
                )
            }
            .clickable { onOpen() }
    ) {
        Box(
            Modifier
                .fillMaxSize()
                .clip(RoundedCornerShape(26.dp))
                .background(Brush.linearGradient(colors)),
            contentAlignment = Alignment.Center
        ) {
            val snapshot = SwitcherSnapshots.get(key)
            if (snapshot != null) {
                Image(
                    bitmap = snapshot,
                    contentDescription = null,
                    contentScale = androidx.compose.ui.layout.ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            } else if (iosApp != null) {
                AppGlyphView(iosApp.glyph, 46.dp, Color.White.copy(alpha = 0.9f))
            } else {
                val icon = repo.iconFor(key)
                if (icon != null) {
                    Image(bitmap = icon, contentDescription = null, modifier = Modifier.size(52.dp))
                }
            }
        }
    }
}

@Composable
fun SearchOverlay(
    repo: AppRepository,
    deviceApps: List<AppEntry>,
    onDismiss: () -> Unit,
    onOpenIos: (IosAppId) -> Unit,
    onOpenExternal: (AppEntry) -> Unit,
    onWebSearch: (String) -> Unit,
) {
    var query by remember { mutableStateOf("") }
    val normalized = repo.normalize(query)
    val iosMatches = remember(normalized) {
        if (normalized.isBlank()) emptyList()
        else IosAppId.entries.filter {
            repo.normalize(if (Prefs.arabic) it.ar else it.en).contains(normalized)
        }
    }
    val deviceMatches = remember(normalized, deviceApps) {
        if (normalized.isBlank()) emptyList()
        else deviceApps.filter { repo.normalize(it.label).contains(normalized) || it.pkg.contains(normalized) }
    }

    Box(Modifier.fillMaxSize().background(Color(0xF2000000))) {
        Column(Modifier.fillMaxSize().padding(top = 60.dp, start = 16.dp, end = 16.dp)) {
            Row(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0x33FFFFFF))
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                CcGlyphView(CcGlyph.SEARCH, 16.dp, Color.White.copy(alpha = 0.7f))
                Spacer(Modifier.width(8.dp))
                androidx.compose.foundation.text.BasicTextField(
                    value = query,
                    onValueChange = { query = it },
                    singleLine = true,
                    textStyle = IosType.body.copy(color = Color.White),
                    cursorBrush = androidx.compose.ui.graphics.SolidColor(Color.White),
                    keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(imeAction = ImeAction.Search),
                    modifier = Modifier.weight(1f)
                )
                Box(
                    Modifier
                        .size(22.dp)
                        .clip(CircleShape)
                        .background(Color(0x33FFFFFF))
                        .clickable { onDismiss() },
                    contentAlignment = Alignment.Center
                ) {
                    CcGlyphView(CcGlyph.CLOSE, 10.dp, Color.White)
                }
            }
            Spacer(Modifier.height(12.dp))
            LazyColumn(Modifier.fillMaxSize()) {
                items(iosMatches) { app ->
                    SearchRow(
                        label = if (Prefs.arabic) app.ar else app.en,
                        subtitle = tr("تطبيق داخلي", "Built-in app"),
                        onClick = { onOpenIos(app) },
                        leading = { AppGlyphView(app.glyph, 24.dp, Color.White) }
                    )
                }
                items(deviceMatches) { entry ->
                    SearchRow(
                        label = entry.label,
                        subtitle = entry.pkg,
                        onClick = { onOpenExternal(entry) },
                        leading = {
                            val icon = entry.icon
                            if (icon != null) Image(bitmap = icon, contentDescription = null, modifier = Modifier.size(24.dp))
                        }
                    )
                }
                if (query.isNotBlank() && Prefs.searchWeb) {
                    item {
                        SearchRow(
                            label = tr("بحث في الويب عن \"", "Search the web for \"") + query + "\"",
                            subtitle = tr("يفتح المتصفح", "Opens the browser"),
                            onClick = { onWebSearch(query) },
                            leading = { CcGlyphView(CcGlyph.SEARCH, 20.dp, Color.White) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SearchRow(
    label: String,
    subtitle: String,
    onClick: () -> Unit,
    leading: @Composable () -> Unit,
) {
    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable { onClick() }
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(Modifier.size(30.dp), contentAlignment = Alignment.Center) { leading() }
        Spacer(Modifier.width(10.dp))
        Column {
            Text(label, style = IosType.body, color = Color.White, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(subtitle, style = IosType.caption, color = Color.White.copy(alpha = 0.55f), maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

@Composable
fun AppMenuDialog(
    entry: AppEntry,
    onDismiss: () -> Unit,
    onOpen: () -> Unit,
    onInfo: () -> Unit,
    onUninstall: () -> Unit,
) {
    Dialog(onDismissRequest = onDismiss) {
        Column(
            Modifier
                .clip(RoundedCornerShape(18.dp))
                .background(Color(0xFF1C1C1E))
                .padding(vertical = 8.dp)
        ) {
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (entry.icon != null) {
                    Image(bitmap = entry.icon, contentDescription = null, modifier = Modifier.size(34.dp).clip(IconShape))
                }
                Spacer(Modifier.width(10.dp))
                Text(entry.label, style = IosType.headline, color = Color.White, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            MenuRow(tr("فتح", "Open"), onOpen)
            MenuRow(tr("معلومات التطبيق", "App info"), onInfo)
            if (!entry.isSystem) MenuRow(tr("إزالة التثبيت", "Uninstall"), onUninstall, Color(0xFFFF453A))
            MenuRow(tr("إلغاء", "Cancel"), onDismiss)
        }
    }
}

@Composable
private fun MenuRow(label: String, onClick: () -> Unit, color: Color = Color.White) {
    Box(
        Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(horizontal = 18.dp, vertical = 13.dp)
    ) {
        Text(label, style = IosType.body, color = color)
    }
}
