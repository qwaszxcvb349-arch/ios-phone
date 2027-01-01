package com.hamo.iosphone.shell

import android.app.NotificationManager
import android.content.Context
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.graphics.drawable.toBitmap
import com.hamo.iosphone.service.NotifItem
import com.hamo.iosphone.service.NotifListener
import com.hamo.iosphone.service.NotifStore
import com.hamo.iosphone.ui.CcGlyph
import com.hamo.iosphone.ui.CcGlyphView
import com.hamo.iosphone.ui.IosType
import com.hamo.iosphone.ui.Plex
import com.hamo.iosphone.ui.tr
import com.hamo.iosphone.util.Intents
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/** Phone numbers and Latin-only notifications must not be reordered by the RTL paragraph. */
private fun textDirectionOf(text: String) =
    if (text.any { it in '\u0600'..'\u06FF' }) androidx.compose.ui.text.style.TextDirection.Content
    else androidx.compose.ui.text.style.TextDirection.Ltr

fun hasNotificationAccess(context: Context): Boolean {
    val flat = android.provider.Settings.Secure.getString(
        context.contentResolver, "enabled_notification_listeners"
    ) ?: return false
    return flat.split(":").any { it.contains(context.packageName) }
}

@Composable
fun NotificationCenter(onClose: () -> Unit) {
    val context = LocalContext.current
    val notifItems = NotifStore.items.toList()
    val dateFormat = SimpleDateFormat("EEEE، d MMMM", Locale("ar")).format(Date())
    val timeFormat = SimpleDateFormat("H:mm", Locale.US).format(Date())

    Box(
        Modifier
            .fillMaxSize()
            .testTag("overlay_notif")
            .background(Color(0xFA000000))
            .clickable(indication = null, interactionSource = androidx.compose.foundation.interaction.MutableInteractionSource()) { onClose() }
    ) {
        Column(
            Modifier
                .fillMaxSize()
                .padding(top = 54.dp)
                .clickable(indication = null, interactionSource = androidx.compose.foundation.interaction.MutableInteractionSource()) {}
        ) {
            Column(Modifier.padding(horizontal = 22.dp)) {
                Text(timeFormat, color = Color.White, fontFamily = Plex, fontWeight = FontWeight.SemiBold, fontSize = 44.sp)
                Text(dateFormat, color = Color.White.copy(alpha = 0.8f), style = IosType.body)
            }
            Spacer(Modifier.height(18.dp))
            if (!hasNotificationAccess(context)) {
                Column(
                    Modifier
                        .padding(horizontal = 16.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .background(Color(0x33FFFFFF))
                        .padding(18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    CcGlyphView(CcGlyph.LOCK, 26.dp, Color.White)
                    Spacer(Modifier.height(8.dp))
                    Text(
                        tr("محتاج إذن الإشعارات", "Notification access needed"),
                        style = IosType.headline,
                        color = Color.White
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        tr("فعّل وصول الإشعارات لهذا التطبيق من إعدادات النظام عشان تشوف إشعاراتك هنا.", "Allow notification access for this app in system settings to see your notifications here."),
                        style = IosType.footnote,
                        color = Color.White.copy(alpha = 0.75f)
                    )
                    Spacer(Modifier.height(12.dp))
                    Box(
                        Modifier
                            .clip(CircleShape)
                            .background(Color.White)
                            .clickable { Intents.notificationListenerSettings(context) }
                            .padding(horizontal = 18.dp, vertical = 9.dp)
                    ) {
                        Text(tr("فتح الإعدادات", "Open settings"), style = IosType.footnote, color = Color.Black)
                    }
                }
            } else if (notifItems.isEmpty()) {
                Column(
                    Modifier.fillMaxWidth().padding(top = 40.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(tr("مفيش إشعارات", "No notifications"), style = IosType.headline, color = Color.White.copy(alpha = 0.7f))
                }
            } else {
                Row(
                    Modifier.fillMaxWidth().padding(horizontal = 22.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(tr("الإشعارات", "Notifications"), style = IosType.footnote, color = Color.White.copy(alpha = 0.6f))
                    Text(
                        tr("مسح الكل", "Clear all"),
                        style = IosType.footnote,
                        color = Color.White.copy(alpha = 0.85f),
                        modifier = Modifier.clickable {
                            notifItems.filter { !it.ongoing }.forEach { NotifListener.instance?.cancelNotification(it.key) }
                            NotifStore.clearAll()
                        }
                    )
                }
                LazyColumn(
                    Modifier.fillMaxSize().padding(top = 8.dp),
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 14.dp, vertical = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(notifItems, key = { it.key }) { item ->
                        NotifCard(item) { NotifListener.instance?.cancelNotification(item.key); NotifStore.remove(item.key) }
                    }
                }
            }
        }
    }
}

@Composable
private fun NotifCard(item: NotifItem, onDismiss: () -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(Color(0x40FFFFFF))
            .clickable { runCatching { item.contentIntent?.send() } }
            .padding(12.dp),
        verticalAlignment = Alignment.Top
    ) {
        val bitmap = androidx.compose.runtime.remember(item.pkg) {
            runCatching { item.icon?.toBitmap(72, 72)?.asImageBitmap() }.getOrNull()
        }
        if (bitmap != null) {
            Image(
                bitmap = bitmap,
                contentDescription = null,
                modifier = Modifier.size(34.dp).clip(RoundedCornerShape(9.dp))
            )
        } else {
            Box(Modifier.size(34.dp).clip(RoundedCornerShape(9.dp)).background(Color(0x33FFFFFF)))
        }
        Spacer(Modifier.width(10.dp))
        Column(Modifier.weight(1f)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(item.appLabel, style = IosType.caption, color = Color.White.copy(alpha = 0.7f))
                Text(
                    SimpleDateFormat("H:mm", Locale.US).format(Date(item.time)),
                    style = IosType.caption,
                    color = Color.White.copy(alpha = 0.55f)
                )
            }
            Text(
                item.title,
                style = IosType.headline,
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textDirection = textDirectionOf(item.title)
            )
            if (item.text.isNotBlank()) {
                Text(
                    item.text,
                    style = IosType.footnote,
                    color = Color.White.copy(alpha = 0.8f),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    textDirection = textDirectionOf(item.text)
                )
            }
        }
        if (!item.ongoing) {
            Box(
                Modifier
                    .size(24.dp)
                    .clip(CircleShape)
                    .background(Color(0x33FFFFFF))
                    .clickable { onDismiss() },
                contentAlignment = Alignment.Center
            ) {
                CcGlyphView(CcGlyph.CLOSE, 12.dp, Color.White)
            }
        }
    }
}
