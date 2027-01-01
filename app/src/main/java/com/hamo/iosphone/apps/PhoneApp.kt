package com.hamo.iosphone.apps

import android.Manifest
import android.content.pm.PackageManager
import android.provider.CallLog
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.hamo.iosphone.ui.IosTopBar
import com.hamo.iosphone.ui.IosType
import com.hamo.iosphone.ui.LocalIos
import com.hamo.iosphone.ui.PermissionCard
import com.hamo.iosphone.ui.tr
import com.hamo.iosphone.util.Intents
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Composable
fun PhoneApp(onClose: () -> Unit) {
    val context = LocalContext.current
    val colors = LocalIos.current
    var number by remember { mutableStateOf("") }
    var tab by remember { mutableStateOf(0) }
    var recents by remember { mutableStateOf<List<Triple<String, String, Long>>>(emptyList()) }
    var hasCallLog by remember {
        mutableStateOf(ContextCompat.checkSelfPermission(context, Manifest.permission.READ_CALL_LOG) == PackageManager.PERMISSION_GRANTED)
    }
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        hasCallLog = granted
    }

    LaunchedEffect(hasCallLog) {
        if (hasCallLog) {
            recents = withContext(Dispatchers.IO) {
                val out = mutableListOf<Triple<String, String, Long>>()
                runCatching {
                    context.contentResolver.query(
                        CallLog.Calls.CONTENT_URI,
                        arrayOf(CallLog.Calls.NUMBER, CallLog.Calls.TYPE, CallLog.Calls.DATE),
                        null, null, CallLog.Calls.DATE + " DESC"
                    )?.use { cursor ->
                        while (cursor.moveToNext() && out.size < 50) {
                            out.add(
                                Triple(
                                    cursor.getString(0) ?: "",
                                    if ((cursor.getInt(1)) == CallLog.Calls.MISSED_TYPE) trvMissed() else "",
                                    cursor.getLong(2)
                                )
                            )
                        }
                    }
                }
                out
            }
        }
    }

    Column(Modifier.fillMaxSize().background(colors.bg)) {
        IosTopBar(title = tr("تليفون", "Phone"), onBack = onClose)
        Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf(tr("لوحة المفاتيح", "Keypad"), tr("الأخيرة", "Recents")).forEachIndexed { index, label ->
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
        if (tab == 0) {
            Column(Modifier.fillMaxSize().padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Spacer(Modifier.height(10.dp))
                Text(number.ifBlank { tr("أدخل رقمًا", "Enter a number") }, style = IosType.largeTitle, color = colors.text, modifier = Modifier.testTag("phoneNumber"))
                Spacer(Modifier.height(18.dp))
                val keys = listOf(
                    "1" to " ", "2" to "ABC", "3" to "DEF",
                    "4" to "GHI", "5" to "JKL", "6" to "MNO",
                    "7" to "PQRS", "8" to "TUV", "9" to "WXYZ",
                    "*" to " ", "0" to "+", "#" to " "
                )
                keys.chunked(3).forEach { row ->
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                        row.forEach { (key, letters) ->
                            Box(
                                Modifier
                                    .size(70.dp)
                                    .clip(CircleShape)
                                    .background(colors.cardAlt)
                                    .clickable { number += key }
                                    .testTag("dialKey$key"),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(key, style = IosType.title, color = colors.text)
                                    if (letters.isNotBlank()) {
                                        Text(
                                            letters,
                                            style = IosType.caption.copy(fontSize = 9.sp, letterSpacing = 1.sp),
                                            color = colors.text
                                        )
                                    }
                                }
                            }
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                }
                Spacer(Modifier.height(6.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
                    Box(
                        Modifier.size(70.dp).clip(CircleShape).background(colors.green).clickable {
                            if (number.isNotBlank()) Intents.dial(context, number)
                        }.testTag("dialCall"),
                        contentAlignment = Alignment.Center
                    ) { Text(tr("اتصال", "Call"), style = IosType.footnote, color = Color.White) }
                }
            }
        } else {
            if (!hasCallLog) {
                PermissionCard(
                    title = tr("محتاج صلاحية سجل المكالمات", "Call log permission needed"),
                    message = tr("عشان نعرض آخر المكالمات", "To show your recent calls"),
                    actionLabel = tr("منح الصلاحية", "Allow"),
                    onAction = { launcher.launch(Manifest.permission.READ_CALL_LOG) }
                )
            } else if (recents.isEmpty()) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(tr("مفيش مكالمات", "No calls"), style = IosType.headline, color = colors.secondary)
                }
            } else {
                LazyColumn(Modifier.fillMaxSize()) {
                    items(recents) { item ->
                        Row(
                            Modifier.fillMaxWidth().clickable { Intents.dial(context, item.first) }.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(Modifier.weight(1f)) {
                                Text(item.first, style = IosType.body, color = colors.text)
                                if (item.second.isNotBlank()) Text(item.second, style = IosType.caption, color = colors.red)
                            }
                            Text(tr("اتصال", "Call"), style = IosType.footnote, color = colors.blue)
                        }
                    }
                }
            }
        }
    }
}

private fun trvMissed(): String = "فائتة"
