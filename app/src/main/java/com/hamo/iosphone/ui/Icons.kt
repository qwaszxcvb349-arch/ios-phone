package com.hamo.iosphone.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

enum class AppGlyph { PHONE, MESSAGES, SAFARI, CAMERA, PHOTOS, CALCULATOR, NOTES, CLOCK, SETTINGS }

enum class CcGlyph { WIFI, BLUETOOTH, AIRPLANE, CELLULAR, FLASHLIGHT, MOON, ROTATE, SUN, VOLUME, CHEVRON_LEFT, SEARCH, PLUS, TRASH, SHARE, CLOSE, BACK, PLAY, PAUSE, STOP, LOCK, BRIGHTNESS, TIMER, MUSIC }

@Composable
fun AppGlyphView(glyph: AppGlyph, size: Dp, tint: Color = Color.White) {
    when (glyph) {
        AppGlyph.PHONE -> Box(Modifier.size(size), contentAlignment = Alignment.Center) {
            Icon(Icons.Filled.Call, contentDescription = null, tint = tint, modifier = Modifier.size(size * 0.62f))
        }
        AppGlyph.SETTINGS -> Canvas(Modifier.size(size)) {
            val w = this.size.width
            val h = this.size.height
            drawGear(
                center = Offset(w * 0.54f, h * 0.42f),
                radius = w * 0.24f,
                teeth = 8,
                color = Color(0xFF5A5A60),
                hole = w * 0.10f
            )
            drawGear(
                center = Offset(w * 0.30f, h * 0.72f),
                radius = w * 0.17f,
                teeth = 7,
                color = Color(0xFF6E6E73),
                hole = w * 0.07f
            )
        }
        else -> Canvas(Modifier.size(size)) { drawAppGlyph(glyph, tint) }
    }
}

private fun DrawScope.drawGear(center: Offset, radius: Float, teeth: Int, color: Color, hole: Float) {
    val toothW = radius * 0.40f
    val toothH = radius * 0.42f
    for (i in 0 until teeth) {
        rotate(degrees = i * (360f / teeth), pivot = center) {
            drawRoundRect(
                color = color,
                topLeft = Offset(center.x - toothW / 2f, center.y - radius - toothH * 0.30f),
                size = Size(toothW, toothH),
                cornerRadius = CornerRadius(toothW * 0.32f, toothW * 0.32f)
            )
        }
    }
    drawCircle(color, radius = radius, center = center)
    drawCircle(Color(0xFFDCDCE1), radius = hole, center = center)
}

private fun DrawScope.drawAppGlyph(glyph: AppGlyph, tint: Color) {
    val w = size.width
    val h = size.height
    val stroke = w * 0.06f
    when (glyph) {
        AppGlyph.MESSAGES -> {
            val bubble = Path().apply {
                addRoundRect(
                    androidx.compose.ui.geometry.RoundRect(
                        left = w * 0.10f, top = h * 0.14f, right = w * 0.90f, bottom = h * 0.68f,
                        cornerRadius = CornerRadius(h * 0.22f, h * 0.22f)
                    )
                )
                moveTo(w * 0.30f, h * 0.64f)
                lineTo(w * 0.24f, h * 0.90f)
                lineTo(w * 0.50f, h * 0.64f)
                close()
            }
            drawPath(
                bubble,
                Brush.verticalGradient(
                    listOf(Color(0xFFFFFFFF), Color(0xFFE9FFF0)),
                    startY = h * 0.1f, endY = h * 0.9f
                )
            )
        }
        AppGlyph.SAFARI -> {
            drawCircle(
                Brush.radialGradient(
                    listOf(Color(0xFF3FA9FF), Color(0xFF0A64F0)),
                    center = Offset(w * 0.4f, h * 0.35f),
                    radius = w * 0.6f
                ),
                radius = w * 0.42f,
                center = Offset(w / 2, h / 2)
            )
            drawCircle(Color.White, radius = w * 0.40f, center = Offset(w / 2, h / 2), style = Stroke(width = w * 0.05f))
            for (i in 0 until 8) {
                rotate(degrees = i * 45f, pivot = Offset(w / 2, h / 2)) {
                    drawLine(
                        Color.White.copy(alpha = 0.85f),
                        Offset(w / 2, h * 0.13f),
                        Offset(w / 2, h * 0.19f),
                        strokeWidth = w * 0.022f,
                        cap = StrokeCap.Round
                    )
                }
            }
            val needleRed = Path().apply {
                moveTo(w * 0.5f, h * 0.22f)
                lineTo(w * 0.615f, h * 0.5f)
                lineTo(w * 0.5f, h * 0.5f)
                close()
            }
            drawPath(needleRed, Color(0xFFFF3B30))
            val needleWhite = Path().apply {
                moveTo(w * 0.5f, h * 0.78f)
                lineTo(w * 0.385f, h * 0.5f)
                lineTo(w * 0.5f, h * 0.5f)
                close()
            }
            drawPath(needleWhite, Color(0xFFF2F2F7))
        }
        AppGlyph.CAMERA -> {
            drawRoundRect(
                Brush.verticalGradient(
                    listOf(Color(0xFFF2F2F7), Color(0xFFB9B9BF)),
                    startY = h * 0.28f, endY = h * 0.78f
                ),
                topLeft = Offset(w * 0.05f, h * 0.28f),
                size = Size(w * 0.90f, h * 0.50f),
                cornerRadius = CornerRadius(w * 0.13f, w * 0.13f)
            )
            drawRoundRect(
                Brush.verticalGradient(listOf(Color(0xFF8E8E93), Color(0xFF5A5A60))),
                topLeft = Offset(w * 0.30f, h * 0.18f),
                size = Size(w * 0.40f, h * 0.13f),
                cornerRadius = CornerRadius(w * 0.05f, w * 0.05f)
            )
            drawCircle(Color(0xFF1C1C1E), radius = w * 0.195f, center = Offset(w * 0.5f, h * 0.53f))
            drawCircle(Color(0xFF3A3A3C), radius = w * 0.155f, center = Offset(w * 0.5f, h * 0.53f))
            drawCircle(
                Brush.radialGradient(
                    listOf(Color(0xFF2C2C2E), Color(0xFF0A0A0A)),
                    center = Offset(w * 0.46f, h * 0.49f),
                    radius = w * 0.14f
                ),
                radius = w * 0.115f,
                center = Offset(w * 0.5f, h * 0.53f)
            )
            drawCircle(Color(0xFF4A7DFF).copy(alpha = 0.55f), radius = w * 0.045f, center = Offset(w * 0.56f, h * 0.47f))
            drawCircle(Color(0xFFFFD60A), radius = w * 0.028f, center = Offset(w * 0.79f, h * 0.37f))
        }
        AppGlyph.PHOTOS -> {
            val petalColors = listOf(
                Color(0xFFFFD60A), Color(0xFFFF9F0A), Color(0xFFFF453A), Color(0xFFBF5AF2),
                Color(0xFF5E5CE6), Color(0xFF0A84FF), Color(0xFF30D158), Color(0xFF64D2FF)
            )
            for (i in 0 until 8) {
                rotate(degrees = i * 45f, pivot = Offset(w / 2, h / 2)) {
                    drawOval(
                        color = petalColors[i].copy(alpha = 0.95f),
                        topLeft = Offset(w * 0.43f, h * 0.08f),
                        size = Size(w * 0.14f, h * 0.32f)
                    )
                }
            }
            drawCircle(Color.White.copy(alpha = 0.92f), radius = w * 0.055f, center = Offset(w / 2, h / 2))
        }
        AppGlyph.CALCULATOR -> {
            drawRoundRect(
                Brush.verticalGradient(listOf(Color(0xFF4A4A4F), Color(0xFF1F1F22))),
                topLeft = Offset(w * 0.09f, h * 0.09f),
                size = Size(w * 0.82f, h * 0.82f),
                cornerRadius = CornerRadius(w * 0.14f, w * 0.14f)
            )
            drawRoundRect(
                Color(0xFF111113),
                topLeft = Offset(w * 0.17f, h * 0.17f),
                size = Size(w * 0.66f, h * 0.17f),
                cornerRadius = CornerRadius(w * 0.04f, w * 0.04f)
            )
            drawRoundRect(
                Color(0xFF8E8E93),
                topLeft = Offset(w * 0.58f, h * 0.235f),
                size = Size(w * 0.20f, h * 0.035f),
                cornerRadius = CornerRadius(w * 0.02f, w * 0.02f)
            )
            for (row in 0 until 3) {
                for (col in 0 until 3) {
                    drawCircle(
                        Brush.verticalGradient(listOf(Color(0xFF6E6E73), Color(0xFF3A3A3C))),
                        radius = w * 0.072f,
                        center = Offset(w * (0.27f + col * 0.23f), h * (0.50f + row * 0.145f))
                    )
                }
                drawCircle(
                    Brush.verticalGradient(listOf(Color(0xFFFFB340), Color(0xFFFF9500))),
                    radius = w * 0.072f,
                    center = Offset(w * 0.73f, h * (0.50f + row * 0.145f))
                )
            }
        }
        AppGlyph.NOTES -> {
            drawRoundRect(
                Brush.verticalGradient(listOf(Color(0xFFFFFFFF), Color(0xFFEFEFF4))),
                topLeft = Offset(w * 0.13f, h * 0.12f),
                size = Size(w * 0.74f, h * 0.76f),
                cornerRadius = CornerRadius(w * 0.09f, w * 0.09f)
            )
            drawRoundRect(
                Brush.verticalGradient(listOf(Color(0xFFFFD84D), Color(0xFFFFC107))),
                topLeft = Offset(w * 0.13f, h * 0.12f),
                size = Size(w * 0.74f, h * 0.13f),
                cornerRadius = CornerRadius(w * 0.09f, w * 0.09f)
            )
            drawRect(Color(0xFFFFC107), topLeft = Offset(w * 0.13f, h * 0.20f), size = Size(w * 0.74f, h * 0.05f))
            for (i in 0 until 4) {
                drawLine(
                    Color(0xFFB0B0B8),
                    start = Offset(w * 0.23f, h * (0.40f + i * 0.11f)),
                    end = Offset(w * (if (i == 3) 0.55f else 0.77f), h * (0.40f + i * 0.11f)),
                    strokeWidth = stroke * 0.55f,
                    cap = StrokeCap.Round
                )
            }
        }
        AppGlyph.CLOCK -> {
            drawCircle(
                Brush.verticalGradient(listOf(Color(0xFF3A3A3C), Color(0xFF0A0A0A))),
                radius = w * 0.44f,
                center = Offset(w / 2, h / 2)
            )
            drawCircle(Color(0xFFF7F7FA), radius = w * 0.37f, center = Offset(w / 2, h / 2))
            for (i in 0 until 12) {
                val angle = Math.toRadians((i * 30).toDouble())
                val long = i % 3 == 0
                val outer = Offset(
                    (w / 2 + Math.sin(angle) * w * 0.31f).toFloat(),
                    (h / 2 - Math.cos(angle) * h * 0.31f).toFloat()
                )
                val inner = Offset(
                    (w / 2 + Math.sin(angle) * w * (if (long) 0.24f else 0.27f)).toFloat(),
                    (h / 2 - Math.cos(angle) * h * (if (long) 0.24f else 0.27f)).toFloat()
                )
                drawLine(
                    Color(0xFF1C1C1E).copy(alpha = if (long) 0.9f else 0.45f),
                    inner, outer,
                    strokeWidth = if (long) stroke * 0.7f else stroke * 0.4f,
                    cap = StrokeCap.Round
                )
            }
            drawLine(Color(0xFF1C1C1E), Offset(w / 2, h / 2), Offset(w / 2, h * 0.30f), strokeWidth = stroke * 1.1f, cap = StrokeCap.Round)
            drawLine(Color(0xFF1C1C1E), Offset(w / 2, h / 2), Offset(w * 0.68f, h * 0.57f), strokeWidth = stroke * 1.3f, cap = StrokeCap.Round)
            drawLine(Color(0xFFFF9F0A), Offset(w / 2, h / 2), Offset(w * 0.38f, h * 0.71f), strokeWidth = stroke * 0.55f, cap = StrokeCap.Round)
            drawCircle(Color(0xFF1C1C1E), radius = w * 0.035f, center = Offset(w / 2, h / 2))
        }
        else -> Unit
    }
}

@Composable
fun CcGlyphView(glyph: CcGlyph, size: Dp, tint: Color) {
    Canvas(Modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val stroke = w * 0.10f
        when (glyph) {
            CcGlyph.WIFI -> {
                for (i in 0 until 3) {
                    val r = w * (0.20f + i * 0.16f)
                    drawArc(
                        color = tint,
                        startAngle = -140f,
                        sweepAngle = 100f,
                        useCenter = false,
                        topLeft = Offset(w / 2 - r, h * 0.74f - r),
                        size = Size(r * 2, r * 2),
                        style = Stroke(width = stroke, cap = StrokeCap.Round)
                    )
                }
                drawCircle(tint, radius = w * 0.07f, center = Offset(w / 2, h * 0.76f))
            }
            CcGlyph.BLUETOOTH -> {
                val p = Path().apply {
                    moveTo(w * 0.5f, h * 0.08f)
                    lineTo(w * 0.72f, h * 0.30f)
                    lineTo(w * 0.28f, h * 0.70f)
                    moveTo(w * 0.5f, h * 0.08f)
                    lineTo(w * 0.28f, h * 0.30f)
                    lineTo(w * 0.72f, h * 0.70f)
                    lineTo(w * 0.5f, h * 0.92f)
                }
                drawPath(p, tint, style = Stroke(width = stroke, cap = StrokeCap.Round))
            }
            CcGlyph.AIRPLANE -> {
                val p = Path().apply {
                    moveTo(w * 0.50f, h * 0.10f)
                    lineTo(w * 0.60f, h * 0.42f)
                    lineTo(w * 0.92f, h * 0.58f)
                    lineTo(w * 0.92f, h * 0.66f)
                    lineTo(w * 0.60f, h * 0.58f)
                    lineTo(w * 0.58f, h * 0.80f)
                    lineTo(w * 0.70f, h * 0.90f)
                    lineTo(w * 0.50f, h * 0.84f)
                    lineTo(w * 0.30f, h * 0.90f)
                    lineTo(w * 0.42f, h * 0.80f)
                    lineTo(w * 0.40f, h * 0.58f)
                    lineTo(w * 0.08f, h * 0.66f)
                    lineTo(w * 0.08f, h * 0.58f)
                    lineTo(w * 0.40f, h * 0.42f)
                    close()
                }
                drawPath(p, tint)
            }
            CcGlyph.CELLULAR -> {
                for (i in 0 until 4) {
                    val bh = h * (0.25f + i * 0.18f)
                    drawRoundRect(
                        color = if (i < 3) tint else tint.copy(alpha = 0.35f),
                        topLeft = Offset(w * (0.10f + i * 0.21f), h * 0.85f - bh),
                        size = Size(w * 0.13f, bh),
                        cornerRadius = CornerRadius(w * 0.03f, w * 0.03f)
                    )
                }
            }
            CcGlyph.FLASHLIGHT -> {
                drawRoundRect(
                    tint,
                    topLeft = Offset(w * 0.38f, h * 0.34f),
                    size = Size(w * 0.24f, h * 0.54f),
                    cornerRadius = CornerRadius(w * 0.06f, w * 0.06f)
                )
                val p = Path().apply {
                    moveTo(w * 0.34f, h * 0.34f)
                    lineTo(w * 0.66f, h * 0.34f)
                    lineTo(w * 0.60f, h * 0.14f)
                    lineTo(w * 0.40f, h * 0.14f)
                    close()
                }
                drawPath(p, tint)
            }
            CcGlyph.MOON -> {
                val outer = Path().apply {
                    addOval(
                        androidx.compose.ui.geometry.Rect(
                            center = Offset(w * 0.46f, h * 0.5f),
                            radius = w * 0.34f
                        )
                    )
                }
                val bite = Path().apply {
                    addOval(
                        androidx.compose.ui.geometry.Rect(
                            center = Offset(w * 0.62f, h * 0.40f),
                            radius = w * 0.30f
                        )
                    )
                }
                val crescent = Path().apply {
                    op(outer, bite, androidx.compose.ui.graphics.PathOperation.Difference)
                }
                drawPath(crescent, tint)
            }
            CcGlyph.ROTATE -> {
                val strokeW = w * 0.085f
                drawArc(
                    color = tint,
                    startAngle = 305f,
                    sweepAngle = 290f,
                    useCenter = false,
                    topLeft = Offset(w * 0.12f, h * 0.12f),
                    size = Size(w * 0.76f, h * 0.76f),
                    style = Stroke(width = strokeW, cap = StrokeCap.Round)
                )
                // arrow head at the open end of the arc
                val rad = Math.toRadians(305.0)
                val cx = w * 0.5f
                val cy = h * 0.5f
                val r = w * 0.38f
                val ax = cx + (r * Math.cos(rad)).toFloat()
                val ay = cy + (r * Math.sin(rad)).toFloat()
                val head = Path().apply {
                    moveTo(ax - w * 0.02f, ay - h * 0.13f)
                    lineTo(ax + w * 0.15f, ay + h * 0.01f)
                    lineTo(ax - w * 0.09f, ay + h * 0.09f)
                    close()
                }
                drawPath(head, tint)
                // padlock in the middle
                drawRoundRect(
                    color = tint,
                    topLeft = Offset(w * 0.38f, h * 0.45f),
                    size = Size(w * 0.24f, h * 0.19f),
                    cornerRadius = CornerRadius(w * 0.045f, w * 0.045f)
                )
                drawArc(
                    color = tint,
                    startAngle = 180f,
                    sweepAngle = 180f,
                    useCenter = false,
                    topLeft = Offset(w * 0.41f, h * 0.32f),
                    size = Size(w * 0.18f, h * 0.18f),
                    style = Stroke(width = w * 0.05f, cap = StrokeCap.Round)
                )
            }
            CcGlyph.SUN -> {
                drawCircle(tint, radius = w * 0.20f, center = Offset(w / 2, h / 2))
                for (i in 0 until 8) {
                    rotate(degrees = i * 45f, pivot = Offset(w / 2, h / 2)) {
                        drawLine(
                            tint,
                            Offset(w / 2, h * 0.10f),
                            Offset(w / 2, h * 0.22f),
                            strokeWidth = stroke,
                            cap = StrokeCap.Round
                        )
                    }
                }
            }
            CcGlyph.VOLUME -> {
                val p = Path().apply {
                    moveTo(w * 0.14f, h * 0.38f)
                    lineTo(w * 0.32f, h * 0.38f)
                    lineTo(w * 0.50f, h * 0.20f)
                    lineTo(w * 0.50f, h * 0.80f)
                    lineTo(w * 0.32f, h * 0.62f)
                    lineTo(w * 0.14f, h * 0.62f)
                    close()
                }
                drawPath(p, tint)
                drawArc(
                    color = tint,
                    startAngle = -50f,
                    sweepAngle = 100f,
                    useCenter = false,
                    topLeft = Offset(w * 0.42f, h * 0.26f),
                    size = Size(w * 0.34f, h * 0.48f),
                    style = Stroke(width = stroke * 0.8f, cap = StrokeCap.Round)
                )
            }
            CcGlyph.CHEVRON_LEFT -> {
                val p = Path().apply {
                    moveTo(w * 0.62f, h * 0.18f)
                    lineTo(w * 0.34f, h * 0.5f)
                    lineTo(w * 0.62f, h * 0.82f)
                }
                drawPath(p, tint, style = Stroke(width = stroke * 1.2f, cap = StrokeCap.Round))
            }
            CcGlyph.SEARCH -> {
                drawCircle(tint, radius = w * 0.26f, center = Offset(w * 0.44f, h * 0.44f), style = Stroke(width = stroke, cap = StrokeCap.Round))
                drawLine(tint, Offset(w * 0.64f, h * 0.64f), Offset(w * 0.86f, h * 0.86f), strokeWidth = stroke, cap = StrokeCap.Round)
            }
            CcGlyph.PLUS -> {
                drawLine(tint, Offset(w * 0.5f, h * 0.2f), Offset(w * 0.5f, h * 0.8f), strokeWidth = stroke, cap = StrokeCap.Round)
                drawLine(tint, Offset(w * 0.2f, h * 0.5f), Offset(w * 0.8f, h * 0.5f), strokeWidth = stroke, cap = StrokeCap.Round)
            }
            CcGlyph.TRASH -> {
                drawRoundRect(tint, topLeft = Offset(w * 0.26f, h * 0.28f), size = Size(w * 0.48f, h * 0.56f), cornerRadius = CornerRadius(w * 0.08f, w * 0.08f))
                drawLine(tint, Offset(w * 0.18f, h * 0.24f), Offset(w * 0.82f, h * 0.24f), strokeWidth = stroke, cap = StrokeCap.Round)
                drawLine(tint, Offset(w * 0.40f, h * 0.14f), Offset(w * 0.60f, h * 0.14f), strokeWidth = stroke, cap = StrokeCap.Round)
            }
            CcGlyph.SHARE -> {
                drawLine(tint, Offset(w * 0.5f, h * 0.10f), Offset(w * 0.5f, h * 0.60f), strokeWidth = stroke, cap = StrokeCap.Round)
                val p = Path().apply {
                    moveTo(w * 0.34f, h * 0.26f)
                    lineTo(w * 0.5f, h * 0.10f)
                    lineTo(w * 0.66f, h * 0.26f)
                }
                drawPath(p, tint, style = Stroke(width = stroke, cap = StrokeCap.Round))
                drawRoundRect(tint, topLeft = Offset(w * 0.22f, h * 0.44f), size = Size(w * 0.56f, h * 0.44f), cornerRadius = CornerRadius(w * 0.08f, w * 0.08f), style = Stroke(width = stroke * 0.8f))
            }
            CcGlyph.CLOSE -> {
                drawLine(tint, Offset(w * 0.22f, h * 0.22f), Offset(w * 0.78f, h * 0.78f), strokeWidth = stroke, cap = StrokeCap.Round)
                drawLine(tint, Offset(w * 0.78f, h * 0.22f), Offset(w * 0.22f, h * 0.78f), strokeWidth = stroke, cap = StrokeCap.Round)
            }
            CcGlyph.BACK -> {
                val p = Path().apply {
                    moveTo(w * 0.62f, h * 0.18f)
                    lineTo(w * 0.32f, h * 0.5f)
                    lineTo(w * 0.62f, h * 0.82f)
                }
                drawPath(p, tint, style = Stroke(width = stroke * 1.1f, cap = StrokeCap.Round))
            }
            CcGlyph.PLAY -> {
                val p = Path().apply {
                    moveTo(w * 0.34f, h * 0.20f)
                    lineTo(w * 0.78f, h * 0.5f)
                    lineTo(w * 0.34f, h * 0.80f)
                    close()
                }
                drawPath(p, tint)
            }
            CcGlyph.PAUSE -> {
                drawRoundRect(tint, topLeft = Offset(w * 0.28f, h * 0.20f), size = Size(w * 0.14f, h * 0.60f), cornerRadius = CornerRadius(w * 0.04f, w * 0.04f))
                drawRoundRect(tint, topLeft = Offset(w * 0.58f, h * 0.20f), size = Size(w * 0.14f, h * 0.60f), cornerRadius = CornerRadius(w * 0.04f, w * 0.04f))
            }
            CcGlyph.STOP -> {
                drawRoundRect(tint, topLeft = Offset(w * 0.26f, h * 0.26f), size = Size(w * 0.48f, h * 0.48f), cornerRadius = CornerRadius(w * 0.08f, w * 0.08f))
            }
            CcGlyph.LOCK -> {
                drawRoundRect(tint, topLeft = Offset(w * 0.24f, h * 0.44f), size = Size(w * 0.52f, h * 0.40f), cornerRadius = CornerRadius(w * 0.08f, w * 0.08f))
                drawArc(tint, startAngle = 180f, sweepAngle = 180f, useCenter = false, topLeft = Offset(w * 0.32f, h * 0.16f), size = Size(w * 0.36f, h * 0.44f), style = Stroke(width = stroke, cap = StrokeCap.Round))
            }
            CcGlyph.BRIGHTNESS -> {
                drawCircle(tint, radius = w * 0.22f, center = Offset(w / 2, h / 2))
            }
            CcGlyph.TIMER -> {
                drawCircle(tint, radius = w * 0.34f, center = Offset(w / 2, h * 0.56f), style = Stroke(width = stroke, cap = StrokeCap.Round))
                drawLine(tint, Offset(w * 0.5f, h * 0.56f), Offset(w * 0.5f, h * 0.34f), strokeWidth = stroke, cap = StrokeCap.Round)
                drawLine(tint, Offset(w * 0.42f, h * 0.12f), Offset(w * 0.58f, h * 0.12f), strokeWidth = stroke, cap = StrokeCap.Round)
            }
            CcGlyph.MUSIC -> {
                drawCircle(tint, radius = w * 0.10f, center = Offset(w * 0.34f, h * 0.76f))
                drawCircle(tint, radius = w * 0.10f, center = Offset(w * 0.70f, h * 0.68f))
                drawLine(tint, Offset(w * 0.42f, h * 0.74f), Offset(w * 0.42f, h * 0.24f), strokeWidth = stroke * 0.8f)
                drawLine(tint, Offset(w * 0.78f, h * 0.66f), Offset(w * 0.78f, h * 0.16f), strokeWidth = stroke * 0.8f)
                drawLine(tint, Offset(w * 0.42f, h * 0.24f), Offset(w * 0.78f, h * 0.16f), strokeWidth = stroke * 0.8f)
            }
        }
    }
}
