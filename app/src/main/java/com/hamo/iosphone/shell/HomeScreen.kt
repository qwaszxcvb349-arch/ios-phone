package com.hamo.iosphone.shell

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hamo.iosphone.data.AppEntry
import com.hamo.iosphone.data.Folders
import com.hamo.iosphone.data.Prefs
import com.hamo.iosphone.ui.AppGlyph
import com.hamo.iosphone.ui.AppGlyphView
import com.hamo.iosphone.ui.CcGlyph
import com.hamo.iosphone.ui.CcGlyphView
import com.hamo.iosphone.ui.GlassPanel
import com.hamo.iosphone.ui.IconShape
import com.hamo.iosphone.ui.IosType
import com.hamo.iosphone.ui.Plex
import com.hamo.iosphone.ui.tr
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext


/** Device apps we already ship an iOS-style copy of, so they are not listed twice. */
private val IOS_COPY_PACKAGES = setOf(
    "com.android.dialer",
    "com.google.android.dialer",
    "com.android.contacts",
    "com.google.android.contacts",
    "com.google.android.apps.messaging",
    "com.android.mms",
    "com.android.messaging",
    "com.google.android.apps.photos",
    "com.google.android.GoogleCamera",
    "com.android.camera",
    "com.oplus.camera",
    "com.coloros.calculator",
    "com.google.android.calculator",
    "com.android.calculator2",
    "com.google.android.deskclock",
    "com.coloros.alarmclock",
    "com.android.deskclock",
    "com.android.settings",
    "com.android.chrome",
    "com.google.android.keep",
    "com.oplus.notepad",
    "com.coloros.note",
)

fun hasIosCopy(pkg: String): Boolean = pkg in IOS_COPY_PACKAGES

val DOCK_APPS = listOf(IosAppId.PHONE, IosAppId.MESSAGES, IosAppId.SAFARI, IosAppId.CAMERA)

const val IOS_PREFIX = "ios:"
const val PKG_PREFIX = "pkg:"

fun iosKey(app: IosAppId) = IOS_PREFIX + app.name
fun pkgKey(pkg: String) = PKG_PREFIX + pkg

@Composable
fun IosIconView(
    label: String,
    colors: List<Color>,
    tag: String? = null,
    size: Dp = 58.dp,
    glyph: AppGlyph? = null,
    image: ImageBitmap? = null,
    dragging: Boolean = false,
    onClick: () -> Unit,
    onLongPress: (() -> Unit)? = null,
    onDragStart: (() -> Unit)? = null,
    onDrag: ((Offset) -> Unit)? = null,
    onDragEnd: (() -> Unit)? = null,
    onBounds: ((Rect) -> Unit)? = null,
) {
    var pressed by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue = if (dragging) 1.12f else if (pressed) 0.88f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium),
        label = "iconScale"
    )
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            Modifier
                .size(size)
                .scale(scale)
                .onGloballyPositioned { if (onBounds != null) onBounds(it.boundsInRoot()) }
                .clip(IconShape)
                .background(Brush.linearGradient(colors))
                .then(if (tag != null) Modifier.testTag(tag) else Modifier)
                .then(
                    if (onDragStart != null && onDrag != null && onDragEnd != null) {
                        Modifier.pointerInput(label) {
                            var moved = 0f
                            detectDragGesturesAfterLongPress(
                                onDragStart = {
                                    moved = 0f
                                    onDragStart()
                                },
                                onDrag = { change, amount ->
                                    change.consume()
                                    moved += kotlin.math.abs(amount.x) + kotlin.math.abs(amount.y)
                                    onDrag(amount)
                                },
                                onDragEnd = {
                                    if (moved < 12f) onLongPress?.invoke() else onDragEnd()
                                },
                                onDragCancel = { onDragEnd() }
                            )
                        }
                    } else {
                        Modifier.pointerInput(label, onClick) {
                            detectTapGestures(
                                onPress = {
                                    pressed = true
                                    tryAwaitRelease()
                                    pressed = false
                                },
                                onTap = { onClick() },
                                onLongPress = { onLongPress?.invoke() }
                            )
                        }
                    }
                ),
            contentAlignment = Alignment.Center
        ) {
            if (image != null) {
                Image(
                    bitmap = image,
                    contentDescription = label,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.fillMaxSize().padding(5.dp)
                )
            } else if (glyph != null) {
                AppGlyphView(glyph, size * 0.66f, Color.White)
            }
            Box(
                Modifier
                    .align(Alignment.TopCenter)
                    .fillMaxWidth()
                    .height(size * 0.46f)
                    .background(
                        Brush.verticalGradient(
                            listOf(Color.White.copy(alpha = 0.20f), Color.White.copy(alpha = 0f))
                        )
                    )
            )
        }
        Spacer(Modifier.height(5.dp))
        Text(
            text = label,
            style = IosType.iconLabel.copy(
                shadow = androidx.compose.ui.graphics.Shadow(
                    color = Color(0xB3000000),
                    offset = Offset(0f, 1f),
                    blurRadius = 4f
                )
            ),
            color = Color.White,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth().padding(horizontal = 2.dp)
        )
    }
}

@Composable
fun FolderIcon(
    folder: Folders.Folder,
    entries: List<AppEntry>,
    onClick: () -> Unit,
    onLongPress: () -> Unit,
    onBounds: ((Rect) -> Unit)? = null,
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            Modifier
                .size(58.dp)
                .onGloballyPositioned { if (onBounds != null) onBounds(it.boundsInRoot()) }
                .clip(RoundedCornerShape(15.dp))
                .background(Color(0x40FFFFFF))
                .border(0.8.dp, Color(0x55FFFFFF), RoundedCornerShape(15.dp))
                .pointerInput(folder.id) {
                    detectTapGestures(onTap = { onClick() }, onLongPress = { onLongPress() })
                },
            contentAlignment = Alignment.Center
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                folder.items.take(9).chunked(3).forEach { row ->
                    Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                        row.forEach { key ->
                            MiniIcon(key, entries)
                        }
                    }
                }
            }
        }
        Spacer(Modifier.height(5.dp))
        Text(
            folder.name,
            style = IosType.iconLabel.copy(
                shadow = androidx.compose.ui.graphics.Shadow(
                    color = Color(0xB3000000),
                    offset = Offset(0f, 1f),
                    blurRadius = 4f
                )
            ),
            color = Color.White,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center,
            modifier = Modifier.width(70.dp)
        )
    }
}

@Composable
private fun MiniIcon(key: String, entries: List<AppEntry>) {
    val iosApp = if (key.startsWith(IOS_PREFIX)) {
        runCatching { IosAppId.valueOf(key.removePrefix(IOS_PREFIX)) }.getOrNull()
    } else null
    val entry = if (key.startsWith(PKG_PREFIX)) {
        entries.firstOrNull { it.pkg == key.removePrefix(PKG_PREFIX) }
    } else null
    Box(
        Modifier
            .size(14.dp)
            .clip(RoundedCornerShape(4.dp))
            .background(
                if (iosApp != null) Brush.linearGradient(iosApp.colors)
                else Brush.linearGradient(listOf(Color(0xFF3A3A3C), Color(0xFF2C2C2E)))
            ),
        contentAlignment = Alignment.Center
    ) {
        if (entry?.icon != null) {
            Image(bitmap = entry.icon, contentDescription = null, modifier = Modifier.fillMaxSize())
        } else if (iosApp != null) {
            AppGlyphView(iosApp.glyph, 9.dp, Color.White)
        }
    }
}

@Composable
fun HomeScreen(
    deviceApps: List<AppEntry>,
    pageRequest: Pair<Int, Int>? = null,
    onOpenIosApp: (IosAppId) -> Unit,
    onOpenExternal: (AppEntry) -> Unit,
    onLongPressExternal: (AppEntry) -> Unit,
    onSearch: () -> Unit,
) {
    val context = LocalContext.current
    var folders by remember { mutableStateOf(Folders.load(context)) }
    var openFolderId by remember { mutableStateOf<String?>(null) }
    var renamingFolder by remember { mutableStateOf<Folders.Folder?>(null) }
    var draggingKey by remember { mutableStateOf<String?>(null) }
    var dragGlobal by remember { mutableStateOf(Offset.Zero) }
    val bounds = remember { mutableStateMapOf<String, Rect>() }

    val inFolders = folders.flatMap { it.items }.toSet()
    val looseApps = deviceApps.filter { !inFolders.contains(pkgKey(it.pkg)) && !hasIosCopy(it.pkg) }
    val toolChunks = remember(looseApps) { looseApps.chunked(20) }

    val pages = 2 + toolChunks.size
    val pagerState = rememberPagerState(pageCount = { pages })

    LaunchedEffect(pageRequest, pages) {
        val target = pageRequest?.second ?: return@LaunchedEffect
        if (target in 0 until pages) pagerState.scrollToPage(target)
    }

    fun keyLabel(key: String): String {
        if (key.startsWith(IOS_PREFIX)) {
            val app = runCatching { IosAppId.valueOf(key.removePrefix(IOS_PREFIX)) }.getOrNull()
            return if (app == null) key else if (Prefs.arabic) app.ar else app.en
        }
        return deviceApps.firstOrNull { it.pkg == key.removePrefix(PKG_PREFIX) }?.label ?: key.removePrefix(PKG_PREFIX)
    }

    fun openKey(key: String) {
        if (key.startsWith(IOS_PREFIX)) {
            runCatching { IosAppId.valueOf(key.removePrefix(IOS_PREFIX)) }.getOrNull()?.let(onOpenIosApp)
        } else {
            val pkg = key.removePrefix(PKG_PREFIX)
            val entry = deviceApps.firstOrNull { it.pkg == pkg } ?: AppEntry(pkg, pkg, null, false)
            onOpenExternal(entry)
        }
    }

    fun trv(arabic: Boolean, ar: String, en: String) = if (arabic) ar else en

    fun handleDrop() {
        val source = draggingKey ?: return
        val targetEntry = bounds.entries.firstOrNull { it.key != source && it.value.contains(dragGlobal) }
        draggingKey = null
        if (targetEntry == null) return
        val target = targetEntry.key
        val targetFolder = folders.firstOrNull { "folder:" + it.id == target }
        folders = if (targetFolder != null) {
            Folders.addToFolder(context, folders, targetFolder.id, source)
        } else {
            val existing = Folders.folderOf(folders, target)
            if (existing != null) {
                Folders.addToFolder(context, folders, existing.id, source)
            } else {
                val name = trv(Prefs.arabic, "مجلد", "Folder")
                Folders.create(context, folders, name, listOf(source, target))
            }
        }
    }

    Box(Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize()) {
            HorizontalPager(
                state = pagerState,
                modifier = Modifier.weight(1f),
                beyondViewportPageCount = 1
            ) { page ->
                when {
                    page == 0 -> PageGrid(
                        title = null,
                        items = IosAppId.entries.filter { it !in DOCK_APPS }.map { IconItem.Ios(it) },
                        onOpenIos = onOpenIosApp,
                        onOpenExternal = onOpenExternal,
                        onLongPress = { },
                        onBounds = { key, rect -> bounds[key] = rect },
                        onDragStart = { key, pos -> draggingKey = key; dragGlobal = pos },
                        onDragMove = { amount -> dragGlobal += amount },
                        onDragEnd = { handleDrop() }
                    )
                    page == 1 -> PageGrid(
                        title = tr("المجلدات", "Folders"),
                        items = emptyList(),
                        folders = folders,
                        deviceApps = deviceApps,
                        onOpenFolder = { openFolderId = it.id },
                        onLongPressFolder = { renamingFolder = it },
                        onOpenIos = onOpenIosApp,
                        onOpenExternal = onOpenExternal,
                        onLongPress = { },
                        onBounds = { key, rect -> bounds[key] = rect },
                        onDragStart = { key, pos -> draggingKey = key; dragGlobal = pos },
                        onDragMove = { amount -> dragGlobal += amount },
                        onDragEnd = { handleDrop() }
                    )
                    else -> {
                        val chunk = toolChunks.getOrElse(page - 2) { emptyList() }
                        PageGrid(
                            title = tr("الأدوات", "Apps"),
                            items = chunk.map { IconItem.External(it) },
                            onOpenIos = onOpenIosApp,
                            onOpenExternal = onOpenExternal,
                            onLongPress = { onLongPressExternal(it) },
                            onBounds = { key, rect -> bounds[key] = rect },
                            onDragStart = { key, pos -> draggingKey = key; dragGlobal = pos },
                            onDragMove = { amount -> dragGlobal += amount },
                            onDragEnd = { handleDrop() }
                        )
                    }
                }
            }
            PageDots(count = pages, current = pagerState.currentPage)
            Spacer(Modifier.height(8.dp))
            SearchPill(onClick = onSearch)
            Spacer(Modifier.height(10.dp))
            Dock(onOpenIosApp = onOpenIosApp)
            Spacer(Modifier.height(14.dp))
        }

        val dragKey = draggingKey
        if (dragKey != null) {
            val density = androidx.compose.ui.platform.LocalDensity.current
            val half = with(density) { 29.dp.toPx() }
            Box(
                Modifier
                    .size(58.dp)
                    .offsetPx(dragGlobal.x - half, dragGlobal.y - half)
                    .clip(IconShape)
                    .background(Color(0x66000000)),
                contentAlignment = Alignment.Center
            ) {
                Text(keyLabel(dragKey), style = IosType.caption, color = Color.White)
            }
        }

        val folder = folders.firstOrNull { it.id == openFolderId }
        if (folder != null) {
            FolderOverlay(
                folder = folder,
                deviceApps = deviceApps,
                onClose = { openFolderId = null },
                onOpenKey = { openFolderId = null; openKey(it) },
                onRemoveKey = { key ->
                    folders = Folders.removeFromFolder(context, folders, key)
                },
                onRename = { renamingFolder = folder }
            )
        }

        renamingFolder?.let { target ->
            RenameFolderDialog(
                initial = target.name,
                onDismiss = { renamingFolder = null },
                onSave = { name ->
                    folders = Folders.rename(context, folders, target.id, name)
                    renamingFolder = null
                },
                onDelete = {
                    folders = Folders.delete(context, folders, target.id)
                    renamingFolder = null
                }
            )
        }
    }
}

sealed class IconItem {
    data class Ios(val app: IosAppId) : IconItem()
    data class External(val app: AppEntry) : IconItem()
}

@Composable
private fun PageGrid(
    title: String?,
    items: List<IconItem>,
    folders: List<Folders.Folder> = emptyList(),
    deviceApps: List<AppEntry> = emptyList(),
    onOpenFolder: (Folders.Folder) -> Unit = {},
    onLongPressFolder: (Folders.Folder) -> Unit = {},
    onOpenIos: (IosAppId) -> Unit,
    onOpenExternal: (AppEntry) -> Unit,
    onLongPress: (AppEntry) -> Unit,
    onBounds: (String, Rect) -> Unit,
    onDragStart: (String, Offset) -> Unit,
    onDragMove: (Offset) -> Unit,
    onDragEnd: () -> Unit,
) {
    Column(
        Modifier
            .fillMaxSize()
            .padding(horizontal = 10.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Spacer(Modifier.height(6.dp))
        if (title != null) {
            Text(
                title,
                style = IosType.footnote,
                color = Color.White.copy(alpha = 0.75f),
                modifier = Modifier.padding(start = 6.dp, top = 2.dp)
            )
        }
        if (title != null && folders.isEmpty() && items.isEmpty() && title == tr("المجلدات", "Folders")) {
            Box(Modifier.fillMaxWidth().padding(top = 40.dp), contentAlignment = Alignment.Center) {
                GlassPanel(Modifier.padding(horizontal = 18.dp), cornerRadius = 24.dp, strength = 1.1f) {
                    Column(
                        Modifier.padding(horizontal = 22.dp, vertical = 26.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            Modifier
                                .size(54.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(Color(0x33FFFFFF)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("+", style = IosType.title, color = Color.White)
                        }
                        Spacer(Modifier.height(14.dp))
                        Text(
                            tr("لسه مفيش مجلدات", "No folders yet"),
                            style = IosType.headline,
                            color = Color.White
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            tr("ارجع للشاشة الأولى واضغط مطولًا على أيقونة واسحبها فوق أيقونة تانية.", "Go back to the first page, then press and hold an icon and drag it onto another one."),
                            style = IosType.footnote,
                            color = Color.White.copy(alpha = 0.75f),
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }
        items.chunked(4).forEach { rowItems ->
            Row(Modifier.fillMaxWidth()) {
                for (column in 0 until 4) {
                    val item = rowItems.getOrNull(column)
                    Box(Modifier.weight(1f), contentAlignment = Alignment.TopCenter) {
                        if (item != null) {
                            when (item) {
                                is IconItem.Ios -> {
                                    val key = iosKey(item.app)
                                    var rect by remember { mutableStateOf(Rect.Zero) }
                                    IosIconView(
                                        label = if (Prefs.arabic) item.app.ar else item.app.en,
                                        colors = item.app.colors,
                                        tag = "icon_" + item.app.name,
                                        glyph = item.app.glyph,
                                        onClick = { onOpenIos(item.app) },
                                        onLongPress = { },
                                        onDragStart = { onDragStart(key, rect.center) },
                                        onDrag = { amount -> onDragMove(amount) },
                                        onDragEnd = onDragEnd,
                                        onBounds = { r -> rect = r; onBounds(key, r) }
                                    )
                                }
                                is IconItem.External -> {
                                    val key = pkgKey(item.app.pkg)
                                    var rect by remember { mutableStateOf(Rect.Zero) }
                                    IosIconView(
                                        label = item.app.label,
                                        colors = listOf(Color(0xFF2C2C2E), Color(0xFF1C1C1E)),
                                        image = item.app.icon,
                                        onClick = { onOpenExternal(item.app) },
                                        onLongPress = { onLongPress(item.app) },
                                        onDragStart = { onDragStart(key, rect.center) },
                                        onDrag = { amount -> onDragMove(amount) },
                                        onDragEnd = onDragEnd,
                                        onBounds = { r -> rect = r; onBounds(key, r) }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
        if (folders.isNotEmpty()) {
            Spacer(Modifier.height(4.dp))
            folders.chunked(4).forEach { rowFolders ->
                Row(Modifier.fillMaxWidth()) {
                    for (column in 0 until 4) {
                        val folder = rowFolders.getOrNull(column)
                        Box(Modifier.weight(1f), contentAlignment = Alignment.TopCenter) {
                            if (folder != null) {
                                FolderIcon(
                                    folder = folder,
                                    entries = deviceApps,
                                    onClick = { onOpenFolder(folder) },
                                    onLongPress = { onLongPressFolder(folder) },
                                    onBounds = { rect -> onBounds("folder:" + folder.id, rect) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FolderOverlay(
    folder: Folders.Folder,
    deviceApps: List<AppEntry>,
    onClose: () -> Unit,
    onOpenKey: (String) -> Unit,
    onRemoveKey: (String) -> Unit,
    onRename: () -> Unit,
) {
    Box(
        Modifier
            .fillMaxSize()
            .background(Color(0xB3000000))
            .clickable(indication = null, interactionSource = androidx.compose.foundation.interaction.MutableInteractionSource()) { onClose() },
        contentAlignment = Alignment.Center
    ) {
        GlassPanel(
            Modifier
                .fillMaxWidth()
                .padding(18.dp)
                .clickable(indication = null, interactionSource = androidx.compose.foundation.interaction.MutableInteractionSource()) {},
            cornerRadius = 34.dp,
            strength = 1.4f
        ) {
            Column(Modifier.padding(18.dp)) {
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    BasicTextField(
                        value = folder.name,
                        onValueChange = {},
                        readOnly = true,
                        textStyle = IosType.headline.copy(color = Color.White, textAlign = TextAlign.Center),
                        modifier = Modifier.clickable { onRename() }
                    )
                }
                Spacer(Modifier.height(14.dp))
                folder.items.chunked(4).forEach { row ->
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                        row.forEach { key ->
                            val iosApp = if (key.startsWith(IOS_PREFIX)) {
                                runCatching { IosAppId.valueOf(key.removePrefix(IOS_PREFIX)) }.getOrNull()
                            } else null
                            val entry = deviceApps.firstOrNull { pkgKey(it.pkg) == key }
                            IosIconView(
                                label = iosApp?.let { if (Prefs.arabic) it.ar else it.en } ?: entry?.label ?: key,
                                colors = iosApp?.colors ?: listOf(Color(0xFF3A3A3C), Color(0xFF1C1C1E)),
                                glyph = iosApp?.glyph,
                                image = entry?.icon,
                                onClick = { onOpenKey(key) },
                                onLongPress = { onRemoveKey(key) }
                            )
                        }
                        repeat(4 - row.size) { Spacer(Modifier.width(58.dp)) }
                    }
                    Spacer(Modifier.height(12.dp))
                }
                Spacer(Modifier.height(4.dp))
                Text(
                    tr("اضغط مطولًا على أي أيقونة عشان تشيلها من المجلد", "Long-press an icon to remove it from the folder"),
                    style = IosType.caption,
                    color = Color.White.copy(alpha = 0.6f),
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@Composable
private fun RenameFolderDialog(
    initial: String,
    onDismiss: () -> Unit,
    onSave: (String) -> Unit,
    onDelete: () -> Unit,
) {
    var name by remember { mutableStateOf(initial) }
    androidx.compose.ui.window.Dialog(onDismissRequest = onDismiss) {
        Column(
            Modifier
                .clip(RoundedCornerShape(18.dp))
                .background(Color(0xFF1C1C1E))
                .padding(18.dp)
        ) {
            Text(tr("اسم المجلد", "Folder name"), style = IosType.headline, color = Color.White)
            Spacer(Modifier.height(10.dp))
            BasicTextField(
                value = name,
                onValueChange = { name = it },
                textStyle = IosType.body.copy(color = Color.White),
                cursorBrush = SolidColor(Color.White),
                modifier = Modifier.fillMaxWidth().testTag("folderName")
            )
            Spacer(Modifier.height(16.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(
                    tr("حذف المجلد", "Delete folder"),
                    style = IosType.body,
                    color = Color(0xFFFF453A),
                    modifier = Modifier.clickable { onDelete() }.padding(6.dp)
                )
                Text(
                    tr("حفظ", "Save"),
                    style = IosType.headline,
                    color = Color(0xFF0A84FF),
                    modifier = Modifier.clickable { onSave(name.ifBlank { "مجلد" }) }.padding(6.dp).testTag("folderSave")
                )
            }
        }
    }
}

@Composable
private fun PageDots(count: Int, current: Int) {
    Row(
        Modifier.fillMaxWidth().height(16.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (count <= 1) return@Row
        repeat(count) { index ->
            Box(
                Modifier
                    .padding(horizontal = 3.dp)
                    .size(7.dp)
                    .clip(CircleShape)
                    .background(if (index == current) Color.White else Color.White.copy(alpha = 0.35f))
            )
        }
    }
}

@Composable
private fun SearchPill(onClick: () -> Unit) {
    Box(
        Modifier.fillMaxWidth().padding(horizontal = 64.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            Modifier
                .clip(CircleShape)
                .background(Color(0x33FFFFFF))
                .clickable { onClick() }
                .padding(horizontal = 16.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            CcGlyphView(CcGlyph.SEARCH, 13.dp, Color.White.copy(alpha = 0.85f))
            Spacer(Modifier.width(5.dp))
            Text(tr("بحث", "Search"), style = IosType.footnote, color = Color.White.copy(alpha = 0.85f))
        }
    }
}

@Composable
private fun Dock(onOpenIosApp: (IosAppId) -> Unit) {
    val dockApps = DOCK_APPS
    Box(Modifier.fillMaxWidth().padding(horizontal = 12.dp), contentAlignment = Alignment.Center) {
        GlassPanel(cornerRadius = 34.dp, strength = 1.35f, shadow = 14.dp) {
            Row(
                Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                dockApps.forEach { app ->
                    Box(
                        Modifier
                            .size(56.dp)
                            .clip(IconShape)
                            .background(Brush.linearGradient(app.colors))
                            .clickable { onOpenIosApp(app) },
                        contentAlignment = Alignment.Center
                    ) {
                        AppGlyphView(app.glyph, 32.dp, Color.White)
                    }
                }
            }
        }
    }
}

@Composable
fun Wallpaper(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val uri = Prefs.wallpaperUri
    if (uri != null) {
        var bitmap by remember(uri) { mutableStateOf<ImageBitmap?>(null) }
        LaunchedEffect(uri) {
            bitmap = withContext(Dispatchers.IO) {
                runCatching {
                    context.contentResolver.openInputStream(android.net.Uri.parse(uri))?.use { stream ->
                        android.graphics.BitmapFactory.decodeStream(stream)?.asImageBitmap()
                    }
                }.getOrNull()
            }
        }
        if (bitmap != null) {
            Image(bitmap = bitmap!!, contentDescription = null, contentScale = ContentScale.Crop, modifier = modifier.fillMaxSize())
            return
        }
    }
    val preset = WallpaperPresets.getOrElse(Prefs.wallpaper) { WallpaperPresets[0] }
    Box(
        modifier
            .fillMaxSize()
            .background(Brush.linearGradient(preset, start = Offset.Zero, end = Offset(900f, 1900f)))
            .background(
                Brush.radialGradient(
                    colors = listOf(Color.White.copy(alpha = 0.22f), Color.Transparent),
                    center = Offset(240f, 260f),
                    radius = 900f
                )
            )
            .background(
                Brush.radialGradient(
                    colors = listOf(Color.Black.copy(alpha = 0.35f), Color.Transparent),
                    center = Offset(700f, 2000f),
                    radius = 1100f
                )
            )
    )
}

private fun Modifier.offsetPx(x: Float, y: Float): Modifier =
    this.offset { androidx.compose.ui.unit.IntOffset(x.toInt(), y.toInt()) }
