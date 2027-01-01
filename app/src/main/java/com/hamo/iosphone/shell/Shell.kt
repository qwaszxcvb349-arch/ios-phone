package com.hamo.iosphone.shell

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.activity.compose.BackHandler
import com.hamo.iosphone.apps.AppHost
import com.hamo.iosphone.data.AppEntry
import com.hamo.iosphone.data.AppRepository
import com.hamo.iosphone.data.Prefs
import com.hamo.iosphone.data.Recents
import com.hamo.iosphone.util.Intents
import com.hamo.iosphone.util.Passcode
import kotlinx.coroutines.launch

@Composable
fun Shell(repo: AppRepository) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var currentApp by remember { mutableStateOf<IosAppId?>(null) }
    var overlay by remember { mutableStateOf(Overlay.NONE) }
    var searchOpen by remember { mutableStateOf(false) }
    var deviceApps by remember { mutableStateOf<List<AppEntry>>(emptyList()) }
    var menuApp by remember { mutableStateOf<AppEntry?>(null) }
    var locked by remember { mutableStateOf(Passcode.isEnabled(context)) }
    var backgroundedAt by remember { mutableStateOf(0L) }

    val lifecycleOwner = androidx.lifecycle.compose.LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = androidx.lifecycle.LifecycleEventObserver { _, event ->
            when (event) {
                androidx.lifecycle.Lifecycle.Event.ON_STOP -> backgroundedAt = System.currentTimeMillis()
                androidx.lifecycle.Lifecycle.Event.ON_START -> {
                    if (Passcode.isEnabled(context) && backgroundedAt > 0L &&
                        System.currentTimeMillis() - backgroundedAt > 60_000L
                    ) {
                        locked = true
                    }
                }
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    LaunchedEffect(Unit) { deviceApps = repo.load() }

    DisposableEffect(context) {
        val receiver = object : BroadcastReceiver() {
            override fun onReceive(c: Context?, intent: Intent?) {
                scope.launch { deviceApps = repo.load(force = true) }
            }
        }
        val filter = IntentFilter().apply {
            addAction(Intent.ACTION_PACKAGE_ADDED)
            addAction(Intent.ACTION_PACKAGE_REMOVED)
            addAction(Intent.ACTION_PACKAGE_CHANGED)
            addDataScheme("package")
        }
        context.registerReceiver(receiver, filter)
        onDispose { runCatching { context.unregisterReceiver(receiver) } }
    }

    fun openIos(app: IosAppId) {
        currentApp = app
        Recents.push(context, "ios:" + app.name)
    }

    fun openExternal(entry: AppEntry) {
        val intent = repo.launchIntent(entry.pkg)
        if (intent != null) {
            runCatching { context.startActivity(intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) }
            Recents.push(context, entry.pkg)
        }
    }

    val statusTint = if (Prefs.dark) Color.White else Color.Black

    BackHandler(enabled = overlay != Overlay.NONE || currentApp != null || searchOpen) {
        when {
            searchOpen -> searchOpen = false
            overlay != Overlay.NONE -> overlay = Overlay.NONE
            currentApp != null -> currentApp = null
        }
    }

    Box(Modifier.fillMaxSize()) {
        Wallpaper()
        Column(Modifier.fillMaxSize()) {
            Spacer(Modifier.height(6.dp))
            IosStatusBar(tint = statusTint)
            Box(Modifier.weight(1f)) {
                if (currentApp == null) {
                    HomeScreen(
                        deviceApps = deviceApps,
                        onOpenIosApp = { openIos(it) },
                        onOpenExternal = { openExternal(it) },
                        onLongPressExternal = { menuApp = it },
                        onSearch = { searchOpen = true }
                    )
                } else {
                    AppHost(
                        app = currentApp!!,
                        onClose = { currentApp = null },
                        onOpenIosApp = { openIos(it) }
                    )
                }
            }
        }

        // Top gesture zones: right half opens control center, left half notification center.
        Row2(
            overlayOpen = { overlay = it }
        )

        // Bottom gesture zone: swipe up opens the app switcher.
        Box(
            Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .height(22.dp)
                .pointerInput(Unit) {
                    var total = 0f
                    detectVerticalDragGestures(
                        onDragEnd = {
                            if (total < -30f) overlay = Overlay.SWITCHER
                            total = 0f
                        },
                        onVerticalDrag = { _, dragAmount -> total += dragAmount }
                    )
                }
        )

        AnimatedVisibility(
            visible = overlay == Overlay.CONTROL,
            enter = fadeIn(tween(180)) + slideInVertically(tween(260)) { -it / 3 },
            exit = fadeOut(tween(150)) + slideOutVertically(tween(200)) { -it / 3 }
        ) {
            ControlCenter(onClose = { overlay = Overlay.NONE })
        }

        AnimatedVisibility(
            visible = overlay == Overlay.NOTIF,
            enter = fadeIn(tween(180)) + slideInVertically(tween(260)) { -it / 3 },
            exit = fadeOut(tween(150)) + slideOutVertically(tween(200)) { -it / 3 }
        ) {
            NotificationCenter(onClose = { overlay = Overlay.NONE })
        }

        AnimatedVisibility(
            visible = overlay == Overlay.SWITCHER,
            enter = fadeIn(tween(160)) + scaleIn(tween(200), initialScale = 0.92f),
            exit = fadeOut(tween(140)) + scaleOut(tween(160), targetScale = 0.94f)
        ) {
            AppSwitcher(
                repo = repo,
                onClose = { overlay = Overlay.NONE },
                onOpenIos = { openIos(it) },
                onOpenExternal = { openExternal(it) }
            )
        }

        if (searchOpen) {
            SearchOverlay(
                repo = repo,
                deviceApps = deviceApps,
                onDismiss = { searchOpen = false },
                onOpenIos = {
                    searchOpen = false
                    openIos(it)
                },
                onOpenExternal = {
                    searchOpen = false
                    openExternal(it)
                },
                onWebSearch = { query ->
                    searchOpen = false
                    currentApp = IosAppId.SAFARI
                    BrowserRequest.pendingQuery = query
                }
            )
        }

        if (locked) {
            LockScreen(onUnlocked = { locked = false })
        }

        menuApp?.let { entry ->
            AppMenuDialog(
                entry = entry,
                onDismiss = { menuApp = null },
                onOpen = {
                    menuApp = null
                    openExternal(entry)
                },
                onInfo = {
                    menuApp = null
                    Intents.openAppInfo(context, entry.pkg)
                },
                onUninstall = {
                    menuApp = null
                    Intents.uninstall(context, entry.pkg)
                }
            )
        }
    }
}

@Composable
private fun Row2(overlayOpen: (Overlay) -> Unit) {
    androidx.compose.foundation.layout.Row(Modifier.fillMaxWidth().height(26.dp)) {
        Box(
            Modifier
                .weight(1f)
                .fillMaxSize()
                .pointerInput(Unit) {
                    var total = 0f
                    detectVerticalDragGestures(
                        onDragEnd = {
                            if (total > 24f) overlayOpen(Overlay.NOTIF)
                            total = 0f
                        },
                        onVerticalDrag = { _, dragAmount -> total += dragAmount }
                    )
                }
        )
        Box(
            Modifier
                .weight(1f)
                .fillMaxSize()
                .pointerInput(Unit) {
                    var total = 0f
                    detectVerticalDragGestures(
                        onDragEnd = {
                            if (total > 24f) overlayOpen(Overlay.CONTROL)
                            total = 0f
                        },
                        onVerticalDrag = { _, dragAmount -> total += dragAmount }
                    )
                }
        )
    }
}
