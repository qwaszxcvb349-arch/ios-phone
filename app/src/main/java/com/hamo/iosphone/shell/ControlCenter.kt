package com.hamo.iosphone.shell

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.hamo.iosphone.data.Prefs
import com.hamo.iosphone.ui.BlurBackdrop
import com.hamo.iosphone.ui.CcGlyph
import com.hamo.iosphone.ui.CcGlyphView
import com.hamo.iosphone.ui.IosType
import com.hamo.iosphone.ui.tr
import com.hamo.iosphone.util.Intents
import com.hamo.iosphone.util.SystemToggles

/**
 * Control Center in the iOS 26 shape: a blurred still of the screen behind,
 * a panel that is only as tall as its content, two square blocks on top
 * (media left, connectivity right), the two sliders, and four round-square
 * toggles. Everything below the panel keeps showing the home screen.
 */
@Composable
fun ControlCenter(backdrop: ImageBitmap?, onClose: () -> Unit) {
    val context = LocalContext.current
    var brightness by remember { mutableStateOf(SystemToggles.brightness(context)) }
    var volume by remember { mutableStateOf(SystemToggles.volume(context)) }
    var torch by remember { mutableStateOf(false) }
    var locked by remember { mutableStateOf(SystemToggles.rotationLocked(context)) }
    var dnd by remember { mutableStateOf(SystemToggles.dndEnabled(context)) }

    androidx.compose.foundation.layout.BoxWithConstraints(
        Modifier
            .fillMaxSize()
            .testTag("overlay_control")
            .pointerInput(Unit) {
                var total = 0f
                detectVerticalDragGestures(
                    onDragEnd = {
                        if (total > 60f) onClose()
                        total = 0f
                    },
                    onVerticalDrag = { _, amount -> total += amount }
                )
            }
    ) {
        val fullWidth = maxWidth
        val fullHeight = maxHeight
        // Tapping the exposed home screen below the panel closes it.
        Box(
            Modifier
                .fillMaxSize()
                .clickable(indication = null, interactionSource = androidx.compose.foundation.interaction.MutableInteractionSource()) { onClose() }
        )
        // Outside the panel the home screen stays sharp, only darkened.
        if (backdrop != null) {
            androidx.compose.foundation.Image(
                bitmap = backdrop,
                contentDescription = null,
                contentScale = androidx.compose.ui.layout.ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            Box(Modifier.fillMaxSize().background(Color(0xFF101014)))
        }
        Box(Modifier.fillMaxSize().background(Color(0x5E000000)))

        val panelShape = RoundedCornerShape(bottomStart = 42.dp, bottomEnd = 42.dp)
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
            Box(
                Modifier
                    .fillMaxWidth()
                    .shadow(22.dp, panelShape)
                    .clip(panelShape)
                    .background(Color(0x1FFFFFFF))
                    .border(1.dp, Color(0x26FFFFFF), panelShape)
            ) {
                // The blurred layer is the full screen still, cropped to the panel,
                // so what shows through the panel lines up with the sharp screen below.
                Box(Modifier.matchParentSize().clipToBounds()) {
                    Box(Modifier.requiredSize(fullWidth, fullHeight).align(Alignment.TopStart)) {
                        BlurBackdrop(backdrop, tint = Color(0x3D000000))
                    }
                }
                Column(
                    Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp)
                        .padding(top = 54.dp, bottom = 18.dp)
                        .clickable(indication = null, interactionSource = androidx.compose.foundation.interaction.MutableInteractionSource()) {}
                ) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    MediaTile(Modifier.weight(1f).aspectRatio(1f)) { Intents.volumePanel(context) }
                    ConnectivityTile(
                        wifiOn = SystemToggles.wifiEnabled(context),
                        modifier = Modifier.weight(1f).aspectRatio(1f)
                    )
                }
                Spacer(Modifier.height(12.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    SliderPill(
                        value = brightness,
                        glyph = CcGlyph.SUN,
                        onChange = {
                            brightness = it
                            SystemToggles.setBrightness(context, it)
                        }
                    )
                    SliderPill(
                        value = volume,
                        glyph = CcGlyph.VOLUME,
                        onChange = {
                            volume = it
                            SystemToggles.setVolume(context, it)
                        }
                    )
                    Spacer(Modifier.weight(1f))
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            SquareToggle(
                                active = Prefs.dark,
                                glyph = CcGlyph.MOON,
                                label = tr("داكن", "Dark")
                            ) { Prefs.applyDark(!Prefs.dark) }
                            SquareToggle(
                                active = locked,
                                glyph = CcGlyph.ROTATE,
                                label = tr("الدوران", "Rotation")
                            ) {
                                val next = !locked
                                if (SystemToggles.setRotationLocked(context, next)) locked = next
                                else Intents.writeSettings(context)
                            }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            SquareToggle(
                                active = dnd,
                                glyph = CcGlyph.MOON,
                                label = tr("إزعاج", "Focus")
                            ) {
                                if (SystemToggles.hasDndAccess(context)) {
                                    val next = !dnd
                                    if (SystemToggles.setDnd(context, next)) dnd = next
                                } else {
                                    Intents.system(context, android.provider.Settings.ACTION_NOTIFICATION_POLICY_ACCESS_SETTINGS)
                                }
                            }
                            SquareToggle(
                                active = torch,
                                glyph = CcGlyph.FLASHLIGHT,
                                label = tr("كشاف", "Torch")
                            ) {
                                val next = !torch
                                if (SystemToggles.torchOn(context, next)) torch = next
                                else Intents.openAppInfo(context, context.packageName)
                            }
                        }
                    }
                }
                }
            }
        }
    }
}

private val TileShape = RoundedCornerShape(30.dp)

@Composable
private fun ConnectivityTile(wifiOn: Boolean, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    Box(
        modifier
            .clip(TileShape)
            .background(Color(0x38FFFFFF)),
        contentAlignment = Alignment.Center
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                RoundButton(active = true, glyph = CcGlyph.WIFI, tint = Color(0xFF0A84FF)) { Intents.wifiPanel(context) }
                RoundButton(active = false, glyph = CcGlyph.AIRPLANE) {
                    Intents.system(context, android.provider.Settings.ACTION_AIRPLANE_MODE_SETTINGS)
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                RoundButton(active = false, glyph = CcGlyph.BLUETOOTH) { Intents.bluetoothPanel(context) }
                RoundButton(active = false, glyph = CcGlyph.CELLULAR) { Intents.internetPanel(context) }
            }
        }
    }
}

@Composable
private fun RoundButton(active: Boolean, glyph: CcGlyph, tint: Color = Color.White, onClick: () -> Unit) {
    Box(
        Modifier
            .size(46.dp)
            .clip(CircleShape)
            .background(if (active) tint else Color(0x33FFFFFF))
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        CcGlyphView(glyph, 22.dp, if (active) Color.White else Color.White)
    }
}

@Composable
private fun MediaTile(modifier: Modifier = Modifier, onClick: () -> Unit) {
    Box(
        modifier
            .clip(TileShape)
            .background(Color(0x38FFFFFF))
            .clickable { onClick() }
    ) {
        Column(
            Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Box(
                Modifier
                    .size(52.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(
                        Brush.linearGradient(listOf(Color(0xFF6D5BD0), Color(0xFF2C2C6E)))
                    ),
                contentAlignment = Alignment.Center
            ) {
                CcGlyphView(CcGlyph.MUSIC, 24.dp, Color.White)
            }
            Column {
                Text(tr("الموسيقى", "Music"), style = IosType.footnote, color = Color.White)
                Text(
                    tr("مفيش حاجة شغالة", "Nothing playing"),
                    style = IosType.caption,
                    color = Color.White.copy(alpha = 0.65f)
                )
            }
        }
    }
}

@Composable
private fun SliderPill(value: Float, glyph: CcGlyph, onChange: (Float) -> Unit) {
    var sizePx by remember { mutableStateOf(1f) }
    val fraction = value.coerceIn(0f, 1f)
    Box(
        Modifier
            .width(64.dp)
            .height(184.dp)
            .clip(RoundedCornerShape(28.dp))
            .background(Color(0x38FFFFFF))
            .pointerInput(Unit) {
                detectDragGestures { change, _ ->
                    val v = 1f - (change.position.y / sizePx)
                    onChange(v.coerceIn(0f, 1f))
                }
            }
            .pointerInput(Unit) {
                detectTapGestures { offset ->
                    onChange((1f - offset.y / sizePx).coerceIn(0f, 1f))
                }
            },
        contentAlignment = Alignment.BottomCenter
    ) {
        androidx.compose.foundation.layout.BoxWithConstraints(Modifier.fillMaxSize()) {
            sizePx = constraints.maxHeight.toFloat().coerceAtLeast(1f)
            Box(
                Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .height(maxHeight * fraction)
                    .background(Color(0xF2FFFFFF))
            )
        }
        Box(Modifier.padding(bottom = 16.dp), contentAlignment = Alignment.Center) {
            CcGlyphView(glyph, 24.dp, if (fraction > 0.14f) Color(0xFF3A3A3C) else Color.White)
        }
    }
}

@Composable
private fun SquareToggle(active: Boolean, glyph: CcGlyph, label: String, onClick: () -> Unit) {
    Column(
        Modifier
            .size(78.dp)
            .clip(RoundedCornerShape(22.dp))
            .background(if (active) Color(0xF2FFFFFF) else Color(0x38FFFFFF))
            .clickable { onClick() },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        CcGlyphView(glyph, 24.dp, if (active) Color(0xFF1C1C1E) else Color.White)
        Spacer(Modifier.height(4.dp))
        Text(
            label,
            style = IosType.caption,
            color = if (active) Color(0xFF1C1C1E) else Color.White.copy(alpha = 0.9f),
            textAlign = TextAlign.Center,
            maxLines = 1
        )
    }
}
