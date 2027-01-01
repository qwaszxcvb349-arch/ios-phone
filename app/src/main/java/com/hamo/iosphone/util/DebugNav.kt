package com.hamo.iosphone.util

import android.content.Intent
import kotlinx.coroutines.flow.MutableStateFlow

/**
 * Test-only navigation hook.
 *
 * The instrumented screenshot walk needs deterministic screen state: real edge
 * gestures are partly owned by the system (the top edge shows the system status
 * bar, the bottom edge is the gesture-nav home area), so driving screenshots
 * through them produces mid-animation frames. This lets the harness ask the
 * running activity to show a specific screen with
 * `adb shell am start -n com.hamo.iosphone/.MainActivity --es screen <name>`.
 */
data class NavRequest(val seq: Int, val screen: String)

object DebugNav {
    val request = MutableStateFlow<NavRequest?>(null)
    private var seq = 0

    fun handle(intent: Intent?) {
        val screen = intent?.getStringExtra("screen")?.trim().orEmpty()
        if (screen.isEmpty()) return
        seq += 1
        request.value = NavRequest(seq, screen)
    }
}
