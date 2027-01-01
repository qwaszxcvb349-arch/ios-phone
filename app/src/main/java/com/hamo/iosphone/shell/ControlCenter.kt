package com.hamo.iosphone.shell

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.hamo.iosphone.data.Prefs
import com.hamo.iosphone.ui.CcGlyph
import com.hamo.iosphone.ui.CcGlyphView
import com.hamo.iosphone.ui.IosSlider
import com.hamo.iosphone.ui.IosType
import com.hamo.iosphone.ui.TileShape
import com.hamo.iosphone.ui.percentText
import com.hamo.iosphone.ui.tr
import com.hamo.iosphone.util.Intents
import com.hamo.iosphone.util.SystemToggles

@Composable
fun ControlCenter(onClose: () -> Unit) {
    val context = LocalContext.current
    var brightness by remember { mutableStateOf(SystemToggles.brightness(context)) }
    var volume by remember { mutableStateOf(SystemToggles.volume(context)) }
    var torch by remember { mutableStateOf(false) }
    var locked by remember { mutableStateOf(SystemToggles.rotationLocked(context)) }
    var dnd by remember { mutableStateOf(SystemToggles.dndEnabled(context)) }

    Box(
        Modifier
            .fillMaxSize()
            .testTag("overlay_control")
            .background(Color(0xFA000000))
            .clickable(indication = null, interactionSource = androidx.compose.foundation.interaction.MutableInteractionSource()) { onClose() }
    ) {
        Column(
            Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp)
                .padding(top = 52.dp)
                .clickable(indication = null, interactionSource = androidx.compose.foundation.interaction.MutableInteractionSource()) {}
        ) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Column(
                    Modifier
                        .weight(1f)
                        .clip(TileShape)
                        .background(Color(0x2AFFFFFF))
                        .padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        CcTile(active = false, glyph = CcGlyph.AIRPLANE) { Intents.system(context, android.provider.Settings.ACTION_AIRPLANE_MODE_SETTINGS) }
                        CcTile(active = SystemToggles.wifiEnabled(context), glyph = CcGlyph.WIFI) { Intents.wifiPanel(context) }
                    }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        CcTile(active = false, glyph = CcGlyph.CELLULAR) { Intents.internetPanel(context) }
                        CcTile(active = false, glyph = CcGlyph.BLUETOOTH) { Intents.bluetoothPanel(context) }
                    }
                }
                Column(
                    Modifier
                        .clip(TileShape)
                        .background(Color(0x2AFFFFFF))
                        .padding(8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    IosSlider(
                        value = brightness,
                        onChange = {
                            brightness = it
                            SystemToggles.setBrightness(context, it)
                        },
                        modifier = Modifier.width(58.dp).height(150.dp),
                        vertical = true
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(percentText(brightness), style = IosType.caption, color = Color.White)
                }
                Column(
                    Modifier
                        .clip(TileShape)
                        .background(Color(0x2AFFFFFF))
                        .padding(8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    IosSlider(
                        value = volume,
                        onChange = {
                            volume = it
                            SystemToggles.setVolume(context, it)
                        },
                        modifier = Modifier.width(58.dp).height(150.dp),
                        vertical = true
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(percentText(volume), style = IosType.caption, color = Color.White)
                }
            }
            Spacer(Modifier.height(12.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                CcTile(
                    active = torch,
                    glyph = CcGlyph.FLASHLIGHT,
                    label = tr("كشاف", "Torch"),
                    modifier = Modifier.weight(1f).height(74.dp)
                ) {
                    val next = !torch
                    if (SystemToggles.torchOn(context, next)) torch = next
                    else Intents.openAppInfo(context, context.packageName)
                }
                CcTile(
                    active = dnd,
                    glyph = CcGlyph.MOON,
                    label = tr("عدم الإزعاج", "Focus"),
                    modifier = Modifier.weight(1f).height(74.dp)
                ) {
                    if (SystemToggles.hasDndAccess(context)) {
                        val next = !dnd
                        if (SystemToggles.setDnd(context, next)) dnd = next
                    } else {
                        Intents.system(context, android.provider.Settings.ACTION_NOTIFICATION_POLICY_ACCESS_SETTINGS)
                    }
                }
                CcTile(
                    active = locked,
                    glyph = CcGlyph.ROTATE,
                    label = tr("قفل الدوران", "Rotation"),
                    modifier = Modifier.weight(1f).height(74.dp)
                ) {
                    val next = !locked
                    if (SystemToggles.setRotationLocked(context, next)) locked = next
                    else Intents.writeSettings(context)
                }
                CcTile(
                    active = Prefs.dark,
                    glyph = CcGlyph.SUN,
                    label = tr("داكن", "Dark"),
                    modifier = Modifier.weight(1f).height(74.dp)
                ) {
                    Prefs.applyDark(!Prefs.dark)
                }
            }
        }
    }
}

@Composable
private fun CcTile(
    active: Boolean,
    glyph: CcGlyph,
    label: String? = null,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    Column(
        modifier
            .clip(CircleShape)
            .background(if (active) Color.White else Color(0x33FFFFFF))
            .clickable { onClick() },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            Modifier.size(34.dp),
            contentAlignment = Alignment.Center
        ) {
            CcGlyphView(glyph, 22.dp, if (active) Color.Black else Color.White)
        }
        if (label != null) {
            Text(
                label,
                style = IosType.caption,
                color = if (active) Color.Black else Color.White,
                textAlign = TextAlign.Center
            )
        }
    }
}
