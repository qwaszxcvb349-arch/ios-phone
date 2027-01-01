package com.hamo.iosphone.ui

import android.graphics.Bitmap
import android.graphics.Canvas
import android.os.Build
import android.view.View
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.asComposeRenderEffect
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale

/**
 * One-shot screen capture used as a backdrop for the overlays.
 *
 * A still, downscaled capture blurred once is far cheaper on this device than a
 * live blur of the content behind a panel: no per-frame GPU work, and the bitmap
 * is released as soon as the overlay closes.
 */
fun captureBackdrop(view: View, scale: Float = 0.3f): ImageBitmap? = runCatching {
    val width = (view.width * scale).toInt().coerceAtLeast(1)
    val height = (view.height * scale).toInt().coerceAtLeast(1)
    val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bitmap)
    canvas.scale(scale, scale)
    view.draw(canvas)
    bitmap.asImageBitmap()
}.getOrNull()

@Composable
fun BlurBackdrop(bitmap: ImageBitmap?, tint: Color = Color(0x66000000)) {
    Box(Modifier.fillMaxSize()) {
        if (bitmap != null) {
            val blur = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) 58f else 0f
            Image(
                bitmap = bitmap,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        if (blur > 0f) {
                            renderEffect = android.graphics.RenderEffect.createBlurEffect(
                                blur, blur, android.graphics.Shader.TileMode.CLAMP
                            ).asComposeRenderEffect()
                        }
                    }
            )
        }
        Box(Modifier.fillMaxSize().background(tint))
    }
}
