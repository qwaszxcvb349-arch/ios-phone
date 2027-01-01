package com.hamo.iosphone.apps

import android.annotation.SuppressLint
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.hamo.iosphone.shell.BrowserRequest
import com.hamo.iosphone.ui.CcGlyph
import com.hamo.iosphone.ui.CcGlyphView
import com.hamo.iosphone.ui.IosTopBar
import com.hamo.iosphone.ui.IosType
import com.hamo.iosphone.ui.LocalIos
import com.hamo.iosphone.ui.tr

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun BrowserApp(onClose: () -> Unit) {
    val colors = LocalIos.current
    val context = androidx.compose.ui.platform.LocalContext.current
    var url by remember { mutableStateOf("https://www.google.com") }
    var field by remember { mutableStateOf(url) }
    var webView by remember { mutableStateOf<WebView?>(null) }

    Column(Modifier.fillMaxSize().background(colors.bg)) {
        IosTopBar(title = tr("سفاري", "Safari"), onBack = onClose)
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(10.dp))
                    .background(colors.cardAlt)
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                BasicTextField(
                    value = field,
                    onValueChange = { field = it },
                    singleLine = true,
                    textStyle = IosType.footnote.copy(color = colors.text),
                    cursorBrush = SolidColor(colors.blue),
                    modifier = Modifier.weight(1f).testTag("browserField")
                )
                Box(
                    Modifier.width(28.dp).clickable {
                        val target = if (field.startsWith("http")) field else "https://" + field
                        url = target
                        field = target
                        webView?.loadUrl(target)
                    },
                    contentAlignment = Alignment.Center
                ) {
                    Box(Modifier.graphicsLayer { rotationZ = -90f }) {
                        CcGlyphView(CcGlyph.CHEVRON_LEFT, 13.dp, colors.blue)
                    }
                }
            }
        }
        AndroidView(
            modifier = Modifier.weight(1f).fillMaxWidth(),
            factory = { ctx ->
                WebView(ctx).apply {
                    settings.javaScriptEnabled = true
                    settings.domStorageEnabled = true
                    settings.allowFileAccess = false
                    settings.allowContentAccess = false
                    webViewClient = WebViewClient()
                    loadUrl(url)
                    webView = this
                }
            },
            update = { view -> webView = view }
        )
        Row(
            Modifier.fillMaxWidth().background(colors.card).padding(vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = androidx.compose.foundation.layout.Arrangement.SpaceEvenly
        ) {
            val wv = webView
            val enabled = wv?.canGoBack() == true
            Box(
                Modifier.size(34.dp).clickable(enabled = enabled) { if (enabled) wv?.goBack() },
                contentAlignment = Alignment.Center
            ) { CcGlyphView(CcGlyph.CHEVRON_LEFT, 18.dp, if (enabled) colors.blue else colors.tertiary) }
            val forward = wv?.canGoForward() == true
            Box(
                Modifier.size(34.dp).clickable(enabled = forward) { if (forward) wv?.goForward() },
                contentAlignment = Alignment.Center
            ) {
                Box(Modifier.graphicsLayer { scaleX = -1f }) {
                    CcGlyphView(CcGlyph.CHEVRON_LEFT, 18.dp, if (forward) colors.blue else colors.tertiary)
                }
            }
            Box(
                Modifier.size(34.dp).clickable { wv?.reload() },
                contentAlignment = Alignment.Center
            ) { CcGlyphView(CcGlyph.ROTATE, 18.dp, colors.blue) }
            Box(
                Modifier.size(34.dp).clickable {
                    val current = wv?.url ?: url
                    com.hamo.iosphone.util.Intents.shareText(context = context, text = current)
                },
                contentAlignment = Alignment.Center
            ) { CcGlyphView(CcGlyph.SHARE, 18.dp, colors.blue) }
            Box(
                Modifier.size(34.dp).clickable { field = ""; url = "https://www.google.com"; webView?.loadUrl(url) },
                contentAlignment = Alignment.Center
            ) { CcGlyphView(CcGlyph.PLUS, 18.dp, colors.blue) }
        }
    }

    androidx.compose.runtime.LaunchedEffect(BrowserRequest.pendingQuery) {
        val query = BrowserRequest.pendingQuery
        if (query != null) {
            BrowserRequest.pendingQuery = null
            val target = "https://www.google.com/search?q=" + android.net.Uri.encode(query)
            url = target
            field = target
            webView?.loadUrl(target)
        }
    }
}
