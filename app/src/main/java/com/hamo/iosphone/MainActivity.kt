package com.hamo.iosphone

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import com.hamo.iosphone.data.AppRepository
import com.hamo.iosphone.data.Prefs
import com.hamo.iosphone.shell.Shell
import com.hamo.iosphone.ui.IosTheme
import com.hamo.iosphone.util.DebugNav

class MainActivity : ComponentActivity() {

    private val repository by lazy { AppRepository(applicationContext) }

    /** True while Android's own status bar is on screen (transient swipe reveal). */
    private val systemBarsVisible = mutableStateOf(false)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Prefs.init(applicationContext)
        enableEdgeToEdge()
        hideSystemBars()
        DebugNav.handle(intent)
        setContent {
            IosTheme(dark = Prefs.dark) {
                val direction = if (Prefs.arabic) LayoutDirection.Rtl else LayoutDirection.Ltr
                CompositionLocalProvider(LocalLayoutDirection provides direction) {
                    Shell(repo = repository, systemBarsVisible = systemBarsVisible.value)
                }
            }
        }
        watchSystemBars()
        registerDebugNav()
    }

    companion object {
        const val DEBUG_NAV_ACTION = "com.hamo.iosphone.DEBUG_NAV"
    }

    /**
     * Debug builds listen for a nav broadcast so the instrumented screenshot walk
     * can select a screen inside the running instance (a second `am start` can land
     * in another task and leave this instance paused).
     */
    private fun registerDebugNav() {
        if ((applicationInfo.flags and android.content.pm.ApplicationInfo.FLAG_DEBUGGABLE) == 0) return
        val receiver = object : android.content.BroadcastReceiver() {
            override fun onReceive(context: android.content.Context?, intent: Intent?) {
                DebugNav.handle(intent)
            }
        }
        androidx.core.content.ContextCompat.registerReceiver(
            this,
            receiver,
            android.content.IntentFilter(DEBUG_NAV_ACTION),
            androidx.core.content.ContextCompat.RECEIVER_EXPORTED,
        )
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        DebugNav.handle(intent)
    }

    override fun onPause() {
        super.onPause()
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) hideSystemBars()
    }

    override fun onResume() {
        super.onResume()
        hideSystemBars()
    }

    /**
     * Android can briefly reveal its own status bar (a top-edge swipe asks for it).
     * We listen on the content view so Compose keeps its own insets listener on the
     * decor view, and the shell hides its iOS status bar while the real one shows.
     */
    private fun watchSystemBars() {
        val content = findViewById<android.view.View>(android.R.id.content) ?: return
        content.setOnApplyWindowInsetsListener { _, insets ->
            @Suppress("DEPRECATION")
            val visible = insets.systemWindowInsetTop > 0
            if (systemBarsVisible.value != visible) systemBarsVisible.value = visible
            insets
        }
    }

    private fun hideSystemBars() {
        WindowCompat.setDecorFitsSystemWindows(window, false)
        val controller = WindowInsetsControllerCompat(window, window.decorView)
        controller.hide(WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout())
        controller.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
    }
}
