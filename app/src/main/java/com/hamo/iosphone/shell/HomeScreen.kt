package com.hamo.iosphone.shell

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.hamo.iosphone.data.AppEntry
import com.hamo.iosphone.data.Prefs
import com.hamo.iosphone.ui.AppGlyph
import com.hamo.iosphone.ui.AppGlyphView
import com.hamo.iosphone.ui.CcGlyph
import com.hamo.iosphone.ui.CcGlyphView
import com.hamo.iosphone.ui.IconShape
import com.hamo.iosphone.ui.IosType
import com.hamo.iosphone.ui.tr
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Composable
fun IosIconView(
    label: String,
    colors: List<Color>,
    tag: String? = null,
    size: Dp = 58.dp,
    glyph: AppGlyph? = null,
    image: ImageBitmap? = null,
    onClick: () -> Unit,
    onLongPress: (() -> Unit)? = null,
) {
    var pressed by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.88f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium),
        label = "iconScale"
    )
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            Modifier
                .size(size)
                .scale(scale)
                .clip(IconShape)
                .background(Brush.linearGradient(colors))
                .then(if (tag != null) Modifier.testTag(tag) else Modifier)
                .pointerInput(label, onClick) {
                    detectTapGestures(
                        onPress = {
                            pressed = true
                            tryAwaitRelease()
                            pressed = false
                        },
                        onTap = { onClick() },
                        onLongPress = { onLongPress?.invoke() }
                    )
                },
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
                AppGlyphView(glyph, size * 0.58f, Color.White)
            }
        }
        Spacer(Modifier.height(5.dp))
        Text(
            text = label,
            style = IosType.iconLabel,
            color = Color.White,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center,
            modifier = Modifier.width(size + 12.dp)
        )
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
            Image(
                bitmap = bitmap!!,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = modifier.fillMaxSize()
            )
            return
        }
    }
    val preset = WallpaperPresets.getOrElse(Prefs.wallpaper) { WallpaperPresets[0] }
    Box(
        modifier
            .fillMaxSize()
            .background(Brush.linearGradient(preset, start = Offset.Zero, end = Offset(1100f, 2200f)))
    )
}

sealed class IconItem {
    data class Ios(val app: IosAppId) : IconItem()
    data class External(val app: AppEntry) : IconItem()
}

@Composable
fun HomeScreen(
    deviceApps: List<AppEntry>,
    onOpenIosApp: (IosAppId) -> Unit,
    onOpenExternal: (AppEntry) -> Unit,
    onLongPressExternal: (AppEntry) -> Unit,
    onSearch: () -> Unit,
) {
    val iosApps = IosAppId.entries.toList()
    val deviceChunks = remember(deviceApps) { deviceApps.chunked(20) }
    val pageCount = 1 + deviceChunks.size
    val pagerState = rememberPagerState(pageCount = { pageCount })

    Column(Modifier.fillMaxSize()) {
        HorizontalPager(
            state = pagerState,
            modifier = Modifier.weight(1f),
            beyondViewportPageCount = 1
        ) { page ->
            if (page == 0) {
                PageGrid(
                    items = iosApps.map { IconItem.Ios(it) },
                    onOpenIosApp = onOpenIosApp,
                    onOpenExternal = onOpenExternal,
                    onLongPressExternal = onLongPressExternal
                )
            } else {
                val chunk = deviceChunks.getOrElse(page - 1) { emptyList() }
                PageGrid(
                    items = chunk.map { IconItem.External(it) },
                    onOpenIosApp = onOpenIosApp,
                    onOpenExternal = onOpenExternal,
                    onLongPressExternal = onLongPressExternal
                )
            }
        }
        PageDots(count = pageCount, current = pagerState.currentPage)
        Spacer(Modifier.height(10.dp))
        SearchPill(onClick = onSearch)
        Spacer(Modifier.height(10.dp))
        Dock(onOpenIosApp = onOpenIosApp)
        Spacer(Modifier.height(16.dp))
    }
}

@Composable
private fun PageGrid(
    items: List<IconItem>,
    onOpenIosApp: (IosAppId) -> Unit,
    onOpenExternal: (AppEntry) -> Unit,
    onLongPressExternal: (AppEntry) -> Unit,
) {
    Column(
        Modifier
            .fillMaxSize()
            .padding(horizontal = 10.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        items.chunked(4).forEach { rowItems ->
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                rowItems.forEach { item ->
                    when (item) {
                        is IconItem.Ios -> IosIconView(
                            label = if (Prefs.arabic) item.app.ar else item.app.en,
                            tag = "icon_" + item.app.name,
                            colors = item.app.colors,
                            glyph = item.app.glyph,
                            onClick = { onOpenIosApp(item.app) },
                            onLongPress = { onOpenIosApp(item.app) }
                        )
                        is IconItem.External -> IosIconView(
                            label = item.app.label,
                            colors = listOf(Color(0xFF2C2C2E), Color(0xFF1C1C1E)),
                            image = item.app.icon,
                            onClick = { onOpenExternal(item.app) },
                            onLongPress = { onLongPressExternal(item.app) }
                        )
                    }
                }
                repeat(4 - rowItems.size) {
                    Spacer(Modifier.width(58.dp))
                }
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
    val dockApps = listOf(IosAppId.PHONE, IosAppId.MESSAGES, IosAppId.SAFARI, IosAppId.CAMERA)
    Box(
        Modifier.fillMaxWidth().padding(horizontal = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            Modifier
                .clip(RoundedCornerShape(30.dp))
                .background(Color(0x3DFFFFFF))
                .padding(horizontal = 14.dp, vertical = 10.dp),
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
