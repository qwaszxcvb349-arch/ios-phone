package com.hamo.iosphone.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hamo.iosphone.data.Prefs
import kotlin.math.roundToInt

fun trv(ar: Boolean, a: String, e: String): String = if (ar) a else e

@Composable
fun tr(a: String, e: String): String = trv(Prefs.arabic, a, e)

@Composable
fun IosTopBar(
    title: String,
    onBack: (() -> Unit)?,
    trailing: @Composable RowScope.() -> Unit = {},
) {
    val c = LocalIos.current
    Box(
        Modifier
            .fillMaxWidth()
            .height(52.dp)
            .background(c.bg.copy(alpha = 0.94f))
            .padding(horizontal = 8.dp)
    ) {
        if (onBack != null) {
            Row(
                Modifier
                    .align(Alignment.CenterStart)
                    .clip(RoundedCornerShape(10.dp))
                    .clickable { onBack() }
                    .padding(horizontal = 6.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                CcGlyphView(CcGlyph.CHEVRON_LEFT, 20.dp, c.blue)
            }
        }
        Text(
            text = title,
            style = IosType.headline,
            color = c.text,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.align(Alignment.Center)
        )
        Row(Modifier.align(Alignment.CenterEnd), verticalAlignment = Alignment.CenterVertically) { trailing() }
    }
}

@Composable
fun SectionHeader(text: String, modifier: Modifier = Modifier) {
    val c = LocalIos.current
    Text(
        text = text,
        style = IosType.footnote,
        color = c.secondary,
        modifier = modifier.padding(start = 20.dp, end = 20.dp, top = 18.dp, bottom = 6.dp)
    )
}

@Composable
fun IosCard(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    val c = LocalIos.current
    Column(
        modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .clip(CardShape)
            .background(c.card),
        content = content
    )
}

@Composable
fun IosRow(
    title: String,
    subtitle: String? = null,
    leading: (@Composable () -> Unit)? = null,
    trailing: (@Composable () -> Unit)? = null,
    showDivider: Boolean = true,
    onClick: (() -> Unit)? = null,
) {
    val c = LocalIos.current
    Column {
        Row(
            Modifier
                .fillMaxWidth()
                .then(if (onClick != null) Modifier.clickable { onClick() } else Modifier)
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (leading != null) {
                leading()
                Spacer(Modifier.width(12.dp))
            }
            Column(Modifier.weight(1f)) {
                Text(title, style = IosType.body, color = c.text)
                if (subtitle != null) {
                    Text(subtitle, style = IosType.footnote, color = c.secondary)
                }
            }
            if (trailing != null) {
                Spacer(Modifier.width(8.dp))
                trailing()
            }
        }
        if (showDivider) {
            Box(
                Modifier
                    .fillMaxWidth()
                    .padding(start = if (leading != null) 56.dp else 16.dp)
                    .height(0.6.dp)
                    .background(c.separator)
            )
        }
    }
}

@Composable
fun IosSwitch(checked: Boolean, onChange: (Boolean) -> Unit) {
    val c = LocalIos.current
    Box(
        Modifier
            .width(51.dp)
            .height(31.dp)
            .clip(CircleShape)
            .background(if (checked) c.green else c.cardAlt)
            .clickable { onChange(!checked) }
            .padding(2.dp),
        contentAlignment = if (checked) Alignment.CenterEnd else Alignment.CenterStart
    ) {
        Box(Modifier.size(27.dp).clip(CircleShape).background(Color.White))
    }
}

@Composable
fun IosButton(text: String, color: Color, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Box(
        modifier
            .clip(RoundedCornerShape(12.dp))
            .background(color)
            .clickable { onClick() }
            .padding(horizontal = 20.dp, vertical = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(text, style = IosType.headline, color = Color.White, textAlign = TextAlign.Center)
    }
}

@Composable
fun IosPill(text: String, color: Color = LocalIos.current.cardAlt, textColor: Color = LocalIos.current.text, onClick: (() -> Unit)? = null) {
    Box(
        Modifier
            .clip(CircleShape)
            .background(color)
            .then(if (onClick != null) Modifier.clickable { onClick() } else Modifier)
            .padding(horizontal = 14.dp, vertical = 7.dp)
    ) {
        Text(text, style = IosType.footnote, color = textColor)
    }
}

@Composable
fun PermissionCard(title: String, message: String, actionLabel: String, onAction: () -> Unit) {
    val c = LocalIos.current
    Column(
        Modifier
            .fillMaxWidth()
            .padding(16.dp)
            .clip(CardShape)
            .background(c.card)
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        CcGlyphView(CcGlyph.LOCK, 34.dp, c.orange)
        Spacer(Modifier.height(10.dp))
        Text(title, style = IosType.headline, color = c.text, textAlign = TextAlign.Center)
        Spacer(Modifier.height(6.dp))
        Text(message, style = IosType.footnote, color = c.secondary, textAlign = TextAlign.Center)
        Spacer(Modifier.height(14.dp))
        IosButton(actionLabel, c.blue) { onAction() }
    }
}

@Composable
fun EmptyState(title: String, message: String, glyph: CcGlyph = CcGlyph.SEARCH) {
    val c = LocalIos.current
    Column(
        Modifier.fillMaxWidth().padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        CcGlyphView(glyph, 40.dp, c.tertiary)
        Spacer(Modifier.height(12.dp))
        Text(title, style = IosType.headline, color = c.secondary, textAlign = TextAlign.Center)
        Spacer(Modifier.height(6.dp))
        Text(message, style = IosType.footnote, color = c.tertiary, textAlign = TextAlign.Center)
    }
}

@Composable
fun IosSlider(
    value: Float,
    onChange: (Float) -> Unit,
    modifier: Modifier = Modifier,
    vertical: Boolean = false,
    activeColor: Color = Color.White,
    trackColor: Color = Color(0x33FFFFFF),
) {
    var sizePx by remember { mutableStateOf(1f) }
    Box(
        modifier
            .clip(RoundedCornerShape(20.dp))
            .background(trackColor)
            .onSizeChanged { sizePx = (if (vertical) it.height else it.width).toFloat().coerceAtLeast(1f) }
            .pointerInput(vertical) {
                detectTapGestures { o ->
                    val v = if (vertical) 1f - (o.y / sizePx) else o.x / sizePx
                    onChange(v.coerceIn(0f, 1f))
                }
            }
            .pointerInput(vertical) {
                detectDragGestures { ch, _ ->
                    val v = if (vertical) 1f - (ch.position.y / sizePx) else ch.position.x / sizePx
                    onChange(v.coerceIn(0f, 1f))
                }
            }
    ) {
        androidx.compose.foundation.Canvas(Modifier.fillMaxSize()) {
            val v = value.coerceIn(0f, 1f)
            if (vertical) {
                val hh = size.height * v
                drawRect(activeColor, topLeft = Offset(0f, size.height - hh), size = androidx.compose.ui.geometry.Size(size.width, hh))
            } else {
                drawRect(activeColor, size = androidx.compose.ui.geometry.Size(size.width * v, size.height))
            }
        }
    }
}

fun percentText(value: Float): String = "${(value * 100).roundToInt()}%"

@Composable
fun GradientTile(modifier: Modifier = Modifier, colors: List<Color>, content: @Composable () -> Unit) {
    Box(
        modifier.clip(TileShape).background(Brush.linearGradient(colors)),
        contentAlignment = Alignment.Center
    ) { content() }
}

@Composable
fun SpacerH(dp: Dp) = Spacer(Modifier.height(dp))
