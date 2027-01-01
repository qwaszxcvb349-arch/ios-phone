package com.hamo.iosphone.apps

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.hamo.iosphone.shell.IosAppId
import com.hamo.iosphone.ui.LocalIos

@Composable
fun AppHost(
    app: IosAppId,
    onClose: () -> Unit,
    onOpenIosApp: (IosAppId) -> Unit,
) {
    val colors = LocalIos.current
    Box(Modifier.fillMaxSize().background(colors.bg)) {
        AnimatedContent(
            targetState = app,
            transitionSpec = {
                (fadeIn(tween(160)) + scaleIn(tween(180), initialScale = 0.96f))
                    .togetherWith(fadeOut(tween(120)) + scaleOut(tween(120), targetScale = 0.98f))
            },
            label = "app"
        ) { target ->
            when (target) {
                IosAppId.PHONE -> PhoneApp(onClose = onClose)
                IosAppId.MESSAGES -> MessagesApp(onClose = onClose)
                IosAppId.SAFARI -> BrowserApp(onClose = onClose)
                IosAppId.CAMERA -> CameraApp(onClose = onClose)
                IosAppId.PHOTOS -> PhotosApp(onClose = onClose)
                IosAppId.CALCULATOR -> CalculatorApp(onClose = onClose)
                IosAppId.NOTES -> NotesApp(onClose = onClose)
                IosAppId.CLOCK -> ClockApp(onClose = onClose)
                IosAppId.SETTINGS -> SettingsApp(onClose = onClose, onOpenIosApp = onOpenIosApp)
            }
        }
        HomeIndicator(
            Modifier.align(Alignment.BottomCenter).padding(bottom = 6.dp),
            onClose = onClose
        )
    }
}

@Composable
fun HomeIndicator(modifier: Modifier = Modifier, onClose: () -> Unit) {
    Box(
        modifier
            .width(130.dp)
            .height(18.dp)
            .testTag("homeIndicator")
            .clickable { onClose() },
        contentAlignment = Alignment.Center
    ) {
        Box(
            Modifier
                .width(120.dp)
                .height(5.dp)
                .clip(RoundedCornerShape(3.dp))
                .background(Color(0x99FFFFFF))
        )
    }
}
