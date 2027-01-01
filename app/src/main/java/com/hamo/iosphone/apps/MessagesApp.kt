package com.hamo.iosphone.apps

import android.Manifest
import android.content.pm.PackageManager
import android.provider.Telephony
import android.telephony.SmsManager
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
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
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.graphics.graphicsLayer
import androidx.core.content.ContextCompat
import com.hamo.iosphone.ui.AppGlyph
import com.hamo.iosphone.ui.AppGlyphView
import com.hamo.iosphone.ui.CcGlyph
import com.hamo.iosphone.ui.CcGlyphView
import com.hamo.iosphone.ui.IosTopBar
import com.hamo.iosphone.ui.IosType
import com.hamo.iosphone.ui.LocalIos
import com.hamo.iosphone.ui.PermissionCard
import com.hamo.iosphone.ui.tr
import com.hamo.iosphone.util.Intents
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

data class SmsThread(val id: Long, val address: String, val snippet: String, val date: Long)
data class SmsMessage(val body: String, val incoming: Boolean, val date: Long)

@Composable
fun MessagesApp(onClose: () -> Unit) {
    val context = LocalContext.current
    val colors = LocalIos.current
    var hasPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.READ_SMS) == PackageManager.PERMISSION_GRANTED
        )
    }
    var threads by remember { mutableStateOf<List<SmsThread>>(emptyList()) }
    var openThread by remember { mutableStateOf<SmsThread?>(null) }
    var messages by remember { mutableStateOf<List<SmsMessage>>(emptyList()) }
    var draft by remember { mutableStateOf("") }

    val permissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { result ->
        hasPermission = result[Manifest.permission.READ_SMS] == true
    }

    LaunchedEffect(hasPermission) {
        if (hasPermission) {
            threads = withContext(Dispatchers.IO) { loadThreads(context) }
        }
    }

    LaunchedEffect(openThread) {
        val thread = openThread ?: return@LaunchedEffect
        messages = withContext(Dispatchers.IO) { loadMessages(context, thread.id) }
    }

    Column(Modifier.fillMaxSize().background(colors.bg)) {
        IosTopBar(
            title = openThread?.let { t ->
                remember(t.address) {
                    val n = displayName(context, t.address)
                    if (n.any { it in '\u0600'..'\u06FF' }) n else "\u2066" + n + "\u2069"
                }
            } ?: "",
            onBack = { if (openThread != null) openThread = null else onClose() }
        )
        if (!hasPermission) {
            PermissionCard(
                title = tr("محتاج صلاحية الرسايل", "Messages permission needed"),
                message = tr("عشان نقرأ ونبعت رسايلك", "To read and send your messages"),
                actionLabel = tr("منح الصلاحية", "Allow"),
                onAction = {
                    permissionLauncher.launch(
                        arrayOf(Manifest.permission.READ_SMS, Manifest.permission.SEND_SMS)
                    )
                }
            )
            return@Column
        }
        if (openThread == null) {
            // iOS Messages: large title, search field, then the conversation rows.
            Row(
                Modifier.fillMaxWidth().padding(start = 18.dp, end = 18.dp, top = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    tr("الرسائل", "Messages"),
                    style = IosType.largeTitle,
                    color = colors.text,
                    modifier = Modifier.weight(1f)
                )
                Box(
                    Modifier
                        .size(34.dp)
                        .clip(RoundedCornerShape(17.dp))
                        .background(colors.cardAlt)
                        .clickable { Intents.sms(context, "") }
                        .testTag("messagesCompose"),
                    contentAlignment = Alignment.Center
                ) {
                    CcGlyphView(CcGlyph.PLUS, 18.dp, colors.blue)
                }
            }
            Row(
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 8.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(colors.cardAlt)
                    .padding(horizontal = 10.dp, vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                CcGlyphView(CcGlyph.SEARCH, 15.dp, colors.secondary)
                Spacer(Modifier.width(6.dp))
                Text(tr("بحث", "Search"), style = IosType.body, color = colors.secondary)
            }
            if (threads.isEmpty()) {
                Column(
                    Modifier.fillMaxSize().padding(32.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    AppGlyphView(AppGlyph.MESSAGES, 44.dp, colors.tertiary)
                    Spacer(Modifier.height(14.dp))
                    Text(tr("مفيش رسائل", "No messages"), style = IosType.headline, color = colors.text)
                    Spacer(Modifier.height(6.dp))
                    Text(
                        tr("أول ما توصلك رسالة هتلاقيها هنا.", "Your messages will appear here."),
                        style = IosType.footnote,
                        color = colors.secondary
                    )
                }
            } else {
                LazyColumn(Modifier.fillMaxSize()) {
                    items(threads, key = { it.id }) { thread ->
                        val name = remember(thread.address) { displayName(context, thread.address) }
                        Row(
                            Modifier
                                .fillMaxWidth()
                                .clickable { openThread = thread }
                                .padding(start = 16.dp, end = 16.dp, top = 10.dp, bottom = 10.dp)
                                .testTag(if (thread.id == threads.first().id) "threadRow0" else "threadRow" + thread.id),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                Modifier
                                    .size(46.dp)
                                    .clip(RoundedCornerShape(23.dp))
                                    .background(colors.cardAlt),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    if (name.any { it.isLetter() }) name.take(1) else name.filter { it.isDigit() }.takeLast(2),
                                    style = IosType.title,
                                    color = colors.secondary
                                )
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(Modifier.weight(1f)) {
                                Text(
                                    name,
                                    style = IosType.headline.copy(textDirection = directionOf(name)),
                                    color = colors.text,
                                    maxLines = 1
                                )
                                Spacer(Modifier.height(2.dp))
                                Text(
                                    thread.snippet,
                                    style = IosType.footnote,
                                    color = colors.secondary,
                                    maxLines = 1
                                )
                            }
                            Spacer(Modifier.width(8.dp))
                            Text(
                                shortTime(thread.date),
                                style = IosType.caption,
                                color = colors.tertiary
                            )
                            Spacer(Modifier.width(6.dp))
                            Box(Modifier.graphicsLayer { scaleX = -1f }) {
                                CcGlyphView(CcGlyph.CHEVRON_LEFT, 12.dp, colors.tertiary)
                            }
                        }
                        Box(
                            Modifier
                                .fillMaxWidth()
                                .padding(start = 74.dp, end = 16.dp)
                                .height(0.6.dp)
                                .background(colors.separator)
                        )
                    }
                }
            }
        } else {
            val listState = rememberLazyListState()
            LazyColumn(
                Modifier.weight(1f).fillMaxWidth(),
                state = listState,
                contentPadding = androidx.compose.foundation.layout.PaddingValues(12.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                items(messages) { message ->
                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = if (message.incoming) Arrangement.Start else Arrangement.End
                    ) {
                        Box(
                            Modifier
                                .widthIn(max = 270.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(if (message.incoming) colors.cardAlt else colors.blue)
                                .padding(horizontal = 12.dp, vertical = 8.dp)
                        ) {
                            Text(
                                message.body,
                                style = IosType.callout,
                                color = if (message.incoming) colors.text else Color.White
                            )
                        }
                    }
                }
            }
            Row(
                Modifier.fillMaxWidth().padding(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(18.dp))
                        .background(colors.cardAlt)
                        .padding(horizontal = 14.dp, vertical = 10.dp)
                ) {
                    BasicTextField(
                        value = draft,
                        onValueChange = { draft = it },
                        textStyle = IosType.body.copy(color = colors.text),
                        cursorBrush = SolidColor(colors.blue),
                        modifier = Modifier.fillMaxWidth().testTag("smsDraft")
                    )
                    if (draft.isEmpty()) {
                        Text(
                            tr("رسالة نصية", "Text Message"),
                            style = IosType.body,
                            color = colors.tertiary
                        )
                    }
                }
                Spacer(Modifier.width(8.dp))
                Box(
                    Modifier
                        .height(38.dp)
                        .width(38.dp)
                        .clip(RoundedCornerShape(19.dp))
                        .background(colors.blue)
                        .clickable {
                            val thread = openThread ?: return@clickable
                            if (draft.isBlank()) return@clickable
                            val text = draft
                            val sent = runCatching {
                                @Suppress("DEPRECATION")
                                SmsManager.getDefault().sendTextMessage(thread.address, null, text, null, null)
                                true
                            }.getOrDefault(false)
                            if (sent) {
                                messages = messages + SmsMessage(text, false, System.currentTimeMillis())
                                draft = ""
                            }
                        }
                        .testTag("smsSend"),
                    contentAlignment = Alignment.Center
                ) {
                    Box(Modifier.graphicsLayer { rotationZ = -90f }) {
                        CcGlyphView(CcGlyph.CHEVRON_LEFT, 15.dp, Color.White)
                    }
                }
            }
        }
    }
}

private fun loadThreads(context: android.content.Context): List<SmsThread> {
    val out = mutableListOf<SmsThread>()
    runCatching {
        context.contentResolver.query(
            Telephony.Sms.CONTENT_URI,
            arrayOf(Telephony.Sms.THREAD_ID, Telephony.Sms.ADDRESS, Telephony.Sms.BODY, Telephony.Sms.DATE),
            null, null,
            Telephony.Sms.DATE + " DESC"
        )?.use { cursor ->
            val seen = HashSet<Long>()
            while (cursor.moveToNext()) {
                val id = cursor.getLong(0)
                if (!seen.add(id)) continue
                out.add(
                    SmsThread(
                        id = id,
                        address = cursor.getString(1) ?: "",
                        snippet = cursor.getString(2) ?: "",
                        date = cursor.getLong(3)
                    )
                )
                if (out.size >= 60) break
            }
        }
    }
    return out
}

private fun loadMessages(context: android.content.Context, threadId: Long): List<SmsMessage> {
    val out = mutableListOf<SmsMessage>()
    runCatching {
        context.contentResolver.query(
            Telephony.Sms.CONTENT_URI,
            arrayOf(Telephony.Sms.BODY, Telephony.Sms.TYPE, Telephony.Sms.DATE),
            Telephony.Sms.THREAD_ID + " = ?",
            arrayOf(threadId.toString()),
            Telephony.Sms.DATE + " ASC"
        )?.use { cursor ->
            while (cursor.moveToNext()) {
                out.add(
                    SmsMessage(
                        body = cursor.getString(0) ?: "",
                        incoming = cursor.getInt(1) == Telephony.Sms.MESSAGE_TYPE_INBOX,
                        date = cursor.getLong(2)
                    )
                )
            }
        }
    }
    return out
}

private fun directionOf(text: String) =
    if (text.any { it in '\u0600'..'\u06FF' }) androidx.compose.ui.text.style.TextDirection.Content
    else androidx.compose.ui.text.style.TextDirection.Ltr

/** Contact name for a number, or the number formatted the way iOS shows it. */
private fun displayName(context: android.content.Context, address: String): String {
    val name = runCatching {
        context.contentResolver.query(
            android.provider.ContactsContract.PhoneLookup.CONTENT_FILTER_URI.buildUpon()
                .appendPath(android.net.Uri.encode(address)).build(),
            arrayOf(android.provider.ContactsContract.PhoneLookup.DISPLAY_NAME),
            null, null, null
        )?.use { cursor -> if (cursor.moveToFirst()) cursor.getString(0) else null }
    }.getOrNull()
    if (!name.isNullOrBlank()) return name
    return formatNumber(address)
}

private fun formatNumber(raw: String): String {
    val digits = raw.filter { it.isDigit() }
    if (digits.isEmpty()) return raw
    return when {
        digits.length > 10 -> "+" + digits.dropLast(10) + " " +
            digits.takeLast(10).chunked(5).joinToString(" ")
        digits.length == 10 -> digits.chunked(3).joinToString(" ")
        else -> digits
    }
}

private fun shortTime(epochMillis: Long): String {
    val now = java.util.Calendar.getInstance()
    val then = java.util.Calendar.getInstance().apply { timeInMillis = epochMillis }
    val sameDay = now.get(java.util.Calendar.YEAR) == then.get(java.util.Calendar.YEAR) &&
        now.get(java.util.Calendar.DAY_OF_YEAR) == then.get(java.util.Calendar.DAY_OF_YEAR)
    val pattern = if (sameDay) "H:mm" else "d/M/yy"
    return java.text.SimpleDateFormat(pattern, java.util.Locale.US).format(java.util.Date(epochMillis))
}
