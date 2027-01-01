package com.hamo.iosphone

import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.uiautomator.UiDevice
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ScreenshotTest {

    @get:Rule
    val rule = createAndroidComposeRule<MainActivity>()

    private val device: UiDevice
        get() = UiDevice.getInstance(InstrumentationRegistry.getInstrumentation())

    private fun shot(name: String) {
        // A soft keyboard left over from a previous screen would cover half the shot.
        runCatching {
            val activity = rule.activity
            val imm = activity.getSystemService(android.view.inputmethod.InputMethodManager::class.java)
            activity.runOnUiThread {
                activity.currentFocus?.let { imm.hideSoftInputFromWindow(it.windowToken, 0) }
                activity.window.decorView.clearFocus()
            }
        }
        // The test frame clock only produces frames when the harness pumps it, so the
        // state set by the previous nav has to be rendered before we grab the screen.
        rule.waitForIdle()
        rule.mainClock.advanceTimeBy(1200)
        rule.waitForIdle()
        Thread.sleep(500)
        // Gradle uninstalls the app after the test, which would delete anything under the
        // app's external files dir, so screenshots go to /sdcard/shots.
        runCatching { device.executeShellCommand("mkdir -p /sdcard/shots") }
        runCatching { device.executeShellCommand("screencap -p /sdcard/shots/$name") }
    }

    /** Deterministic screen selection; the activity is singleTask, so this lands as onNewIntent. */
    private fun nav(screen: String) {
        device.executeShellCommand("input keyevent 111")
        // The test runs inside the app process, so ask the shell directly instead of
        // going through the system (which can land the intent in another task).
        rule.runOnIdle {
            com.hamo.iosphone.util.DebugNav.handle(android.content.Intent().putExtra("screen", screen))
        }
        rule.waitForIdle()
        rule.mainClock.advanceTimeBy(1200)
        rule.waitForIdle()
        Thread.sleep(if (screen.startsWith("app:")) 900 else 350)
    }

    private fun tap(tag: String) {
        runCatching { rule.onNodeWithTag(tag).performClick() }
        Thread.sleep(450)
    }

    @Test
    fun screenshots() {
        nav("home")
        shot("01-home")

        nav("folders")
        shot("02-folders")

        nav("tools")
        shot("03-tools")

        nav("control")
        shot("04-control-center")

        nav("notif")
        shot("05-notification-center")


        nav("app:CALCULATOR")
        tap("calcKey7")
        tap("calcKey×")
        tap("calcKey8")
        tap("calcKey=")
        shot("07-calculator")

        nav("app:NOTES")
        Thread.sleep(600)
        tap("notesAdd")
        runCatching { rule.onNodeWithTag("noteTitle").performTextInput("ملاحظة اختبار") }
        runCatching { rule.onNodeWithTag("noteBody").performTextInput("دي ملاحظة اتكتبت من الاختبار الآلي.") }
        shot("08-notes-editor")
        tap("noteSave")
        shot("09-notes-list")

        nav("app:CLOCK")
        shot("10-clock")

        nav("app:PHOTOS")
        shot("11-photos")

        nav("app:SETTINGS")
        shot("12-settings")

        nav("app:PHONE")
        shot("13-phone")

        nav("app:MESSAGES")
        shot("14-messages")
        tap("threadRow0")
        shot("16-conversation")

        nav("app:SAFARI")
        shot("15-safari")

        // Fill the switcher with real recents before showing it.
        nav("app:CLOCK")
        nav("app:SETTINGS")
        nav("switcher")
        shot("06-app-switcher")
    }

    /**
     * The gestures themselves: pull down from just under the top edge for the
     * overlays and push up from the band above the home indicator for the
     * switcher. These start outside the areas Android's own edge gestures own.
     */
    @Test
    fun gestures() {
        val w = device.displayWidth
        val h = device.displayHeight

        nav("home")
        device.swipe((w * 0.8f).toInt(), (h * 0.09f).toInt(), (w * 0.8f).toInt(), (h * 0.5f).toInt(), 24)
        rule.waitUntil(4000) { rule.onAllNodesWithTag("overlay_control", useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty() }
        nav("home")

        device.swipe((w * 0.2f).toInt(), (h * 0.09f).toInt(), (w * 0.2f).toInt(), (h * 0.5f).toInt(), 24)
        rule.waitUntil(4000) { rule.onAllNodesWithTag("overlay_notif", useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty() }
        nav("home")

        device.swipe((w * 0.5f).toInt(), (h * 0.93f).toInt(), (w * 0.5f).toInt(), (h * 0.45f).toInt(), 24)
        rule.waitUntil(4000) { rule.onAllNodesWithTag("overlay_switcher", useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty() }
    }
}
