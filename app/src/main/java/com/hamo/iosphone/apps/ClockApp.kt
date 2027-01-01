package com.hamo.iosphone.apps

import android.app.TimePickerDialog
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hamo.iosphone.ui.CcGlyph
import com.hamo.iosphone.ui.CcGlyphView
import com.hamo.iosphone.ui.IosSwitch
import com.hamo.iosphone.ui.IosTopBar
import com.hamo.iosphone.ui.IosType
import com.hamo.iosphone.ui.LocalIos
import com.hamo.iosphone.ui.Plex
import com.hamo.iosphone.ui.tr
import com.hamo.iosphone.util.Alarms
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone

@Composable
fun ClockApp(onClose: () -> Unit) {
    val context = LocalContext.current
    val colors = LocalIos.current
    var tab by remember { mutableStateOf(0) }
    var now by remember { mutableStateOf(Date()) }
    var alarms by remember { mutableStateOf(Alarms.load(context)) }
    var zones by remember {
        mutableStateOf(
            listOf("Africa/Cairo", "Europe/London", "Asia/Riyadh", "America/New_York")
        )
    }

    LaunchedEffect(Unit) {
        while (true) {
            now = Date()
            delay(1000)
        }
    }

    Column(Modifier.fillMaxSize().background(colors.bg)) {
        IosTopBar(title = tr("الساعة", "Clock"), onBack = onClose)
        Row(Modifier.fillMaxWidth().padding(horizontal = 14.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf(tr("عالمية", "World"), tr("منبه", "Alarm"), tr("إيقاف", "Stopwatch")).forEachIndexed { index, label ->
                Box(
                    Modifier
                        .weight(1f)
                        .clip(CircleShape)
                        .background(if (tab == index) colors.cardAlt else Color.Transparent)
                        .clickable { tab = index }
                        .padding(vertical = 8.dp),
                    contentAlignment = Alignment.Center
                ) { Text(label, style = IosType.footnote, color = if (tab == index) colors.text else colors.secondary) }
            }
        }
        when (tab) {
            0 -> LazyColumn(Modifier.fillMaxSize()) {
                items(zones) { zone ->
                    val time = remember(zone, now) {
                        SimpleDateFormat("H:mm", Locale.US).apply { timeZone = TimeZone.getTimeZone(zone) }.format(now)
                    }
                    Row(
                        Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text(zone.substringAfterLast('/').replace('_', ' '), style = IosType.headline, color = colors.text)
                            Text(zone, style = IosType.caption, color = colors.tertiary)
                        }
                        Text(time, color = colors.text, fontFamily = Plex, fontWeight = FontWeight.SemiBold, fontSize = 30.sp)
                    }
                    Box(Modifier.fillMaxWidth().padding(start = 18.dp).height(0.6.dp).background(colors.separator))
                }
            }
            1 -> Column(Modifier.fillMaxSize()) {
                val alarmLabel = tr("منبه", "Alarm")
                Row(Modifier.fillMaxWidth().padding(16.dp), horizontalArrangement = Arrangement.End) {
                    Box(
                        Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(colors.cardAlt)
                            .clickable {
                                val cal = Calendar.getInstance()
                                TimePickerDialog(
                                    context,
                                    { _, hour, minute ->
                                        val next = alarms + Alarms.Alarm(
                                            id = (System.currentTimeMillis() % 100000).toInt(),
                                            hour = hour,
                                            minute = minute,
                                            enabled = true,
                                            label = alarmLabel
                                        )
                                        Alarms.save(context, next)
                                        alarms = Alarms.load(context)
                                    },
                                    cal.get(Calendar.HOUR_OF_DAY),
                                    cal.get(Calendar.MINUTE),
                                    false
                                ).show()
                            }
                            .testTag("addAlarm"),
                        contentAlignment = Alignment.Center
                    ) { CcGlyphView(CcGlyph.PLUS, 16.dp, colors.orange) }
                }
                if (alarms.isEmpty()) {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text(tr("مفيش منبهات", "No alarms"), style = IosType.headline, color = colors.secondary)
                    }
                } else {
                    LazyColumn(Modifier.fillMaxSize()) {
                        items(alarms, key = { it.id }) { alarm ->
                            Row(
                                Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    String.format(Locale.US, "%02d:%02d", alarm.hour, alarm.minute),
                                    color = colors.text,
                                    fontFamily = Plex,
                                    fontSize = 34.sp,
                                    modifier = Modifier.weight(1f)
                                )
                                IosSwitch(checked = alarm.enabled) { value ->
                                    val next = alarms.map { if (it.id == alarm.id) it.copy(enabled = value) else it }
                                    Alarms.save(context, next)
                                    alarms = Alarms.load(context)
                                }
                            }
                            Box(Modifier.fillMaxWidth().padding(start = 18.dp).height(0.6.dp).background(colors.separator))
                        }
                    }
                }
            }
            else -> StopwatchTab()
        }
    }
}

@Composable
private fun StopwatchTab() {
    val colors = LocalIos.current
    var running by remember { mutableStateOf(false) }
    var elapsed by remember { mutableStateOf(0L) }
    var lastStart by remember { mutableStateOf(0L) }
    LaunchedEffect(running) {
        if (running) {
            lastStart = System.currentTimeMillis() - elapsed
            while (running) {
                elapsed = System.currentTimeMillis() - lastStart
                delay(50)
            }
        }
    }
    val minutes = elapsed / 60000
    val seconds = (elapsed / 1000) % 60
    val centis = (elapsed / 10) % 100
    Column(Modifier.fillMaxSize().padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Spacer(Modifier.height(30.dp))
        Text(
            String.format(Locale.US, "%02d:%02d.%02d", minutes, seconds, centis),
            color = colors.text,
            fontFamily = Plex,
            fontSize = 54.sp
        )
        Spacer(Modifier.height(24.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(20.dp)) {
            Box(
                Modifier
                    .size(74.dp)
                    .clip(CircleShape)
                    .background(if (running) colors.red else colors.green)
                    .clickable { running = !running },
                contentAlignment = Alignment.Center
            ) { Text(if (running) tr("إيقاف", "Stop") else tr("بدء", "Start"), style = IosType.footnote, color = Color.White) }
            Box(
                Modifier
                    .size(74.dp)
                    .clip(CircleShape)
                    .background(colors.cardAlt)
                    .clickable { running = false; elapsed = 0L },
                contentAlignment = Alignment.Center
            ) { Text(tr("تصفير", "Reset"), style = IosType.footnote, color = colors.text) }
        }
    }
}
