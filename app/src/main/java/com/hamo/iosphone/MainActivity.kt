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
import androidx.core.view.ViewCompat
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
        ViewCompat.setOnApplyWindowInsetsListener(content) { _, insets ->
            val compat = WindowInsetsCompat.toWindowInsetsCompat(insets, content)
            val visible = compat.isVisible(WindowInsetsCompat.Type.statusBars())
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
