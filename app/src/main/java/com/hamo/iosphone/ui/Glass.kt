package com.hamo.iosphone.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Liquid Glass surface, implemented without per-frame backdrop blur:
 * layered translucent gradients + a light rim + a top specular highlight.
 * One static blur of the wallpaper (see WallpaperBlur) supplies the depth.
 */
@Composable
fun GlassPanel(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 24.dp,
    tint: Color = Color.White,
    strength: Float = 1f,
    shadow: Dp = 0.dp,
    content: @Composable BoxScope.() -> Unit,
) {
    val shape = RoundedCornerShape(cornerRadius)
    Box(
        modifier
            .then(if (shadow > 0.dp) Modifier.shadow(shadow, shape, ambientColor = Color.Black, spotColor = Color.Black) else Modifier)
            .clip(shape)
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        tint.copy(alpha = 0.26f * strength),
                        tint.copy(alpha = 0.10f * strength),
                        tint.copy(alpha = 0.18f * strength)
                    ),
                    start = Offset.Zero,
                    end = Offset(600f, 1400f)
                )
            )
            .border(
                width = 0.8.dp,
                brush = Brush.linearGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.55f),
                        Color.White.copy(alpha = 0.10f),
                        Color.White.copy(alpha = 0.35f)
                    )
                ),
                shape = shape
            ),
        content = content
    )
}

@Composable
fun GlassHighlight(modifier: Modifier = Modifier) {
    Box(
        modifier
            .fillMaxWidth()
            .height(1.dp)
            .background(
                Brush.horizontalGradient(
                    listOf(
                        Color.White.copy(alpha = 0f),
                        Color.White.copy(alpha = 0.6f),
                        Color.White.copy(alpha = 0f)
                    )
                )
            )
    )
}

@Composable
fun GlassTile(modifier: Modifier = Modifier, active: Boolean = false, content: @Composable BoxScope.() -> Unit) {
    if (active) {
        Box(
            modifier
                .clip(RoundedCornerShape(20.dp))
                .background(Color.White.copy(alpha = 0.92f)),
            content = content
        )
    } else {
        GlassPanel(modifier, cornerRadius = 20.dp, strength = 1.1f) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { content() }
        }
    }
}
