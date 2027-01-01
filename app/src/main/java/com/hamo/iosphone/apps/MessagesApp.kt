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
import androidx.core.content.ContextCompat
import com.hamo.iosphone.ui.CcGlyph
import com.hamo.iosphone.ui.CcGlyphView
import com.hamo.iosphone.ui.IosTopBar
import com.hamo.iosphone.ui.IosType
import com.hamo.iosphone.ui.LocalIos
import com.hamo.iosphone.ui.PermissionCard
import com.hamo.iosphone.ui.tr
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
            title = openThread?.address ?: tr("الرسايل", "Messages"),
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
            if (threads.isEmpty()) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(tr("مفيش رسايل", "No messages"), style = IosType.headline, color = colors.secondary)
                }
            } else {
                LazyColumn(Modifier.fillMaxSize()) {
                    items(threads, key = { it.id }) { thread ->
                        Row(
                            Modifier
                                .fillMaxWidth()
                                .clickable { openThread = thread }
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                Modifier
                                    .height(44.dp)
                                    .width(44.dp)
                                    .clip(RoundedCornerShape(22.dp))
                                    .background(colors.cardAlt),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    thread.address.takeLast(2),
                                    style = IosType.footnote,
                                    color = colors.secondary
                                )
                            }
                            Spacer(Modifier.width(12.dp))
                            Column {
                                Text(thread.address, style = IosType.headline, color = colors.text)
                                Text(thread.snippet, style = IosType.footnote, color = colors.secondary, maxLines = 1)
                            }
                        }
                        Box(Modifier.fillMaxWidth().padding(start = 72.dp).height(0.6.dp).background(colors.separator))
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
                                .background(if (message.incoming) colors.cardAlt else colors.green)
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
                        cursorBrush = SolidColor(colors.green),
                        modifier = Modifier.fillMaxWidth().testTag("smsDraft")
                    )
                }
                Spacer(Modifier.width(8.dp))
                Box(
                    Modifier
                        .height(38.dp)
                        .width(38.dp)
                        .clip(RoundedCornerShape(19.dp))
                        .background(colors.green)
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
                    CcGlyphView(CcGlyph.PLAY, 14.dp, Color.White)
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
