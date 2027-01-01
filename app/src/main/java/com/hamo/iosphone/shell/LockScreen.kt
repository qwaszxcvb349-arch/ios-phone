package com.hamo.iosphone.shell

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.foundation.layout.offset
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hamo.iosphone.ui.CcGlyph
import com.hamo.iosphone.ui.CcGlyphView
import com.hamo.iosphone.ui.IosType
import com.hamo.iosphone.ui.Plex
import com.hamo.iosphone.ui.tr
import com.hamo.iosphone.util.Passcode
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt

@Composable
fun LockScreen(onUnlocked: () -> Unit) {
    val context = LocalContext.current
    val haptics = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    var code by remember { mutableStateOf("") }
    var error by remember { mutableStateOf(false) }
    val shake = remember { Animatable(0f) }
    val time = rememberClockText()
    val date = remember { SimpleDateFormat("EEEE، d MMMM", Locale("ar")).format(Date()) }

    fun submit(value: String) {
        if (Passcode.verify(context, value)) {
            onUnlocked()
        } else {
            error = true
            code = ""
            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
            scope.launch {
                repeat(3) {
                    shake.animateTo(-14f, tween(45))
                    shake.animateTo(14f, tween(45))
                }
                shake.animateTo(0f, tween(45))
            }
        }
    }

    fun press(digit: String) {
        if (code.length >= 6) return
        code += digit
        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        if (code.length == 6) {
            val value = code
            submit(value)
        }
    }

    Box(
        Modifier
            .fillMaxSize()
            .background(Color(0x66000000))
    ) {
        Column(
            Modifier
                .fillMaxSize()
                .padding(top = 60.dp, bottom = 40.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(time, color = Color.White, fontFamily = Plex, fontWeight = FontWeight.SemiBold, fontSize = 72.sp)
            Text(date, color = Color.White.copy(alpha = 0.85f), style = IosType.body)
            Spacer(Modifier.height(26.dp))
            CcGlyphView(CcGlyph.LOCK, 18.dp, Color.White.copy(alpha = 0.8f))
            Spacer(Modifier.height(10.dp))
            Text(tr("أدخل رمز المرور", "Enter passcode"), style = IosType.footnote, color = Color.White.copy(alpha = 0.85f))
            Spacer(Modifier.height(14.dp))
            Row(
                Modifier.offset { IntOffset(shake.value.roundToInt(), 0) },
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                repeat(6) { index ->
                    Box(
                        Modifier
                            .size(13.dp)
                            .clip(CircleShape)
                            .background(
                                if (index < code.length) Color.White else Color.White.copy(alpha = 0.25f)
                            )
                    )
                }
            }
            if (error) {
                Spacer(Modifier.height(8.dp))
                Text(tr("رمز غلط، جرّب تاني", "Wrong passcode, try again"), style = IosType.caption, color = Color(0xFFFF6B6B))
            }
            Spacer(Modifier.weight(1f))
            val keys = listOf(
                listOf("1", "2", "3"),
                listOf("4", "5", "6"),
                listOf("7", "8", "9"),
                listOf("", "0", "⌫")
            )
            keys.forEach { row ->
                Row(Modifier.fillMaxWidth().padding(horizontal = 46.dp), horizontalArrangement = Arrangement.SpaceEvenly) {
                    row.forEach { key ->
                        if (key.isEmpty()) {
                            Spacer(Modifier.size(72.dp))
                        } else {
                            Box(
                                Modifier
                                    .size(72.dp)
                                    .clip(CircleShape)
                                    .background(Color.White.copy(alpha = 0.16f))
                                    .clickable {
                                        if (key == "⌫") {
                                            code = code.dropLast(1)
                                            error = false
                                        } else {
                                            error = false
                                            press(key)
                                        }
                                    }
                                    .testTag("lockKey$key"),
                                contentAlignment = Alignment.Center
                            ) {
                                if (key == "⌫") {
                                    CcGlyphView(CcGlyph.CLOSE, 18.dp, Color.White)
                                } else {
                                    Text(key, color = Color.White, fontFamily = Plex, fontSize = 30.sp)
                                }
                            }
                        }
                    }
                }
                Spacer(Modifier.height(12.dp))
            }
        }
    }
}
