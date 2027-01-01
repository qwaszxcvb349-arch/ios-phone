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
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.changedToUp
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.activity.compose.BackHandler
import com.hamo.iosphone.apps.AppHost
import com.hamo.iosphone.data.AppEntry
import com.hamo.iosphone.data.AppRepository
import com.hamo.iosphone.data.Prefs
import com.hamo.iosphone.data.Recents
import com.hamo.iosphone.util.DebugNav
import com.hamo.iosphone.util.Intents
import com.hamo.iosphone.ui.captureBackdrop
import com.hamo.iosphone.util.Passcode
import kotlinx.coroutines.launch

@Composable
fun Shell(repo: AppRepository, systemBarsVisible: Boolean = false) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var currentApp by remember { mutableStateOf<IosAppId?>(null) }
    var overlay by remember { mutableStateOf(Overlay.NONE) }
    var searchOpen by remember { mutableStateOf(false) }
    var deviceApps by remember { mutableStateOf<List<AppEntry>>(emptyList()) }
    var menuApp by remember { mutableStateOf<AppEntry?>(null) }
    var locked by remember { mutableStateOf(Passcode.isEnabled(context)) }
    var backgroundedAt by remember { mutableStateOf(0L) }
    var pageRequest by remember { mutableStateOf<Pair<Int, Int>?>(null) }
    var backdrop by remember { mutableStateOf<androidx.compose.ui.graphics.ImageBitmap?>(null) }
    val rootView = LocalView.current.rootView
    var suppressStatusBar by remember { mutableStateOf(false) }
    var firstInsetsReport by remember { mutableStateOf(true) }

    // Android's own status bar can pop up for a moment on a top-edge swipe; hide our
    // copy while it is there, then bring it back on a timer so it can never stick.
    LaunchedEffect(systemBarsVisible) {
        if (firstInsetsReport) {
            firstInsetsReport = false
            return@LaunchedEffect
        }
        if (systemBarsVisible) {
            suppressStatusBar = true
            kotlinx.coroutines.delay(2500)
            suppressStatusBar = false
        } else {
            suppressStatusBar = false
        }
    }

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

    /** Grab a still of the screen before the overlay covers it, for the glass backdrop. */
    fun openOverlay(target: Overlay) {
        val still = captureBackdrop(rootView)
        backdrop = still
        if (target == Overlay.SWITCHER) {
            val key = currentApp?.let { "ios:" + it.name } ?: "home"
            SwitcherSnapshots.put(key, captureBackdrop(rootView, scale = 0.45f))
        }
        overlay = target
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

    // Test harness hook: deterministic screen selection.
    val nav by DebugNav.request.collectAsState()
    LaunchedEffect(nav) {
        val req = nav ?: return@LaunchedEffect
        val screen = req.screen
        when {
            screen == "home" -> {
                overlay = Overlay.NONE; searchOpen = false; currentApp = null
                pageRequest = req.seq to 0
            }
            screen == "folders" -> {
                overlay = Overlay.NONE; searchOpen = false; currentApp = null
                pageRequest = req.seq to 1
            }
            screen == "tools" -> {
                overlay = Overlay.NONE; searchOpen = false; currentApp = null
                pageRequest = req.seq to 2
            }
            screen == "control" -> openOverlay(Overlay.CONTROL)
            screen == "notif" -> openOverlay(Overlay.NOTIF)
            screen == "switcher" -> openOverlay(Overlay.SWITCHER)
            screen == "search" -> searchOpen = true
            screen.startsWith("app:") -> {
                overlay = Overlay.NONE
                searchOpen = false
                val id = runCatching { IosAppId.valueOf(screen.removePrefix("app:")) }.getOrNull()
                if (id != null) openIos(id)
            }
        }
    }

    // The wallpaper presets and every built-in app are dark, so the iOS status bar is white.
    val statusTint = Color.White

    BackHandler(enabled = overlay != Overlay.NONE || currentApp != null || searchOpen) {
        when {
            searchOpen -> searchOpen = false
            overlay != Overlay.NONE -> overlay = Overlay.NONE
            currentApp != null -> currentApp = null
        }
    }

    // iOS gestures: pull down near the top for control / notification center,
    // push up from the bottom band for the app switcher. The observer never
    // consumes events, so taps, pager drags and scrolling keep working.
    val gesturesEnabled = overlay == Overlay.NONE && currentApp == null && !searchOpen && !locked

    Box(
        Modifier
            .fillMaxSize()
            .pointerInput(gesturesEnabled) {
                if (!gesturesEnabled) return@pointerInput
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    val height = size.height.toFloat()
                    val width = size.width.toFloat()
                    val topBand = down.position.y < height * 0.13f
                    val bottomBand = down.position.y > height * 0.87f
                    if (!topBand && !bottomBand) return@awaitEachGesture
                    var dy = 0f
                    var dx = 0f
                    var lifted = false
                    while (true) {
                        val event = awaitPointerEvent()
                        val change = event.changes.firstOrNull { it.id == down.id } ?: break
                        dy += change.position.y - change.previousPosition.y
                        dx += change.position.x - change.previousPosition.x
                        if (change.changedToUp()) {
                            lifted = true
                            break
                        }
                        if (!change.pressed) break
                    }
                    if (!lifted) return@awaitEachGesture
                    val vertical = kotlin.math.abs(dx) < kotlin.math.abs(dy) * 0.8f
                    if (topBand && vertical && dy > 60.dp.toPx()) {
                        // Physical right half is the control center, as on iOS.
                        openOverlay(if (down.position.x > width / 2f) Overlay.CONTROL else Overlay.NOTIF)
                    } else if (bottomBand && vertical && dy < -60.dp.toPx()) {
                        openOverlay(Overlay.SWITCHER)
                    }
                }
            }
    ) {
        Wallpaper()
        val appColors = com.hamo.iosphone.ui.LocalIos.current
        Column(Modifier.fillMaxSize()) {
            // Inside an app the status bar sits on that app's own background, not on the wallpaper.
            Column(
                Modifier
                    .fillMaxWidth()
                    .background(if (currentApp != null) appColors.bg else Color.Transparent)
            ) {
                Spacer(Modifier.height(6.dp))
                IosStatusBar(
                tint = statusTint,
                visible = !suppressStatusBar && overlay != Overlay.CONTROL && overlay != Overlay.NOTIF
            )
            }
            Box(Modifier.weight(1f)) {
                if (currentApp == null) {
                    HomeScreen(
                        deviceApps = deviceApps,
                        pageRequest = pageRequest,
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

        AnimatedVisibility(
            visible = overlay == Overlay.CONTROL,
            enter = fadeIn(tween(180)) + slideInVertically(tween(260)) { -it / 3 },
            exit = fadeOut(tween(150)) + slideOutVertically(tween(200)) { -it / 3 }
        ) {
            ControlCenter(backdrop = backdrop, onClose = { overlay = Overlay.NONE })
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
                backdrop = backdrop,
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
