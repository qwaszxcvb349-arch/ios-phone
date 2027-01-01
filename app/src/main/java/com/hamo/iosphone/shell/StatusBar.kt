package com.hamo.iosphone.shell

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hamo.iosphone.ui.IosType
import com.hamo.iosphone.ui.Plex
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun rememberClockText(): String {
    var text by remember { mutableStateOf(currentTime()) }
    LaunchedEffect(Unit) {
        while (true) {
            text = currentTime()
            delay(15_000)
        }
    }
    return text
}

private fun currentTime(): String =
    SimpleDateFormat("H:mm", Locale.US).format(Date())

@Composable
fun rememberBatteryLevel(): Int {
    val context = LocalContext.current
    var level by remember { mutableStateOf(readBattery(context)) }
    DisposableEffect(context) {
        val receiver = object : BroadcastReceiver() {
            override fun onReceive(c: Context?, intent: Intent?) {
                level = intent?.getIntExtra(BatteryManager.EXTRA_LEVEL, level) ?: level
            }
        }
        context.registerReceiver(receiver, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        onDispose { runCatching { context.unregisterReceiver(receiver) } }
    }
    return level
}

private fun readBattery(context: Context): Int {
    val manager = context.getSystemService(Context.BATTERY_SERVICE) as? BatteryManager
    return manager?.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY) ?: 100
}

@Composable
fun IosStatusBar(
    modifier: Modifier = Modifier,
    tint: Color = Color.White,
    showBattery: Boolean = true,
    visible: Boolean = true,
) {
    val time = rememberClockText()
    val battery = rememberBatteryLevel()
    androidx.compose.runtime.CompositionLocalProvider(
        androidx.compose.ui.platform.LocalLayoutDirection provides androidx.compose.ui.unit.LayoutDirection.Ltr
    ) {
    Row(
        modifier
            .fillMaxWidth()
            .height(26.dp)
            .alpha(if (visible) 1f else 0f)
            .padding(horizontal = 24.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = time,
            color = tint,
            fontFamily = Plex,
            fontWeight = FontWeight.SemiBold,
            fontSize = 15.sp
        )
        Row(verticalAlignment = Alignment.CenterVertically) {
            Canvas(Modifier.size(17.dp, 12.dp)) {
                for (i in 0 until 4) {
                    val barHeight = size.height * (0.35f + i * 0.22f)
                    drawRoundRect(
                        color = tint,
                        topLeft = Offset(size.width * (0.02f + i * 0.25f), size.height - barHeight),
                        size = Size(size.width * 0.16f, barHeight),
                        cornerRadius = CornerRadius(1f, 1f)
                    )
                }
            }
            androidx.compose.foundation.layout.Spacer(Modifier.width(6.dp))
            Canvas(Modifier.size(15.dp, 12.dp)) {
                for (i in 0 until 3) {
                    val r = size.width * (0.22f + i * 0.22f)
                    drawArc(
                        color = tint,
                        startAngle = -140f,
                        sweepAngle = 100f,
                        useCenter = false,
                        topLeft = Offset(size.width / 2 - r, size.height * 0.95f - r),
                        size = Size(r * 2, r * 2),
                        style = androidx.compose.ui.graphics.drawscope.Stroke(width = 2f)
                    )
                }
                drawCircle(tint, radius = 1.6f, center = Offset(size.width / 2, size.height * 0.92f))
            }
            if (showBattery) {
                androidx.compose.foundation.layout.Spacer(Modifier.width(6.dp))
                Canvas(Modifier.size(24.dp, 12.dp)) {
                    val bodyWidth = size.width * 0.86f
                    drawRoundRect(
                        color = tint.copy(alpha = 0.55f),
                        topLeft = Offset(0f, 0f),
                        size = Size(bodyWidth, size.height),
                        cornerRadius = CornerRadius(3f, 3f),
                        style = androidx.compose.ui.graphics.drawscope.Stroke(width = 1.4f)
                    )
                    drawRoundRect(
                        color = tint,
                        topLeft = Offset(2f, 2f),
                        size = Size((bodyWidth - 4f) * (battery / 100f).coerceIn(0.05f, 1f), size.height - 4f),
                        cornerRadius = CornerRadius(1.6f, 1.6f)
                    )
                    drawRoundRect(
                        color = tint.copy(alpha = 0.55f),
                        topLeft = Offset(bodyWidth + 1.5f, size.height * 0.32f),
                        size = Size(size.width * 0.08f, size.height * 0.36f),
                        cornerRadius = CornerRadius(1f, 1f)
                    )
                }
            }
        }
    }
    }
}
