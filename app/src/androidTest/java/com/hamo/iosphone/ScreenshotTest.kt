package com.hamo.iosphone

import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.uiautomator.UiDevice
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File

@RunWith(AndroidJUnit4::class)
class ScreenshotTest {

    @get:Rule
    val rule = createAndroidComposeRule<MainActivity>()

    private val device: UiDevice
        get() = UiDevice.getInstance(InstrumentationRegistry.getInstrumentation())

    private fun shot(name: String) {
        Thread.sleep(900)
        // Write to /sdcard via the shell user: Gradle uninstalls the app after the test,
        // which would delete anything under the app's external files dir.
        runCatching { device.executeShellCommand("mkdir -p /sdcard/shots") }
        runCatching { device.executeShellCommand("screencap -p /sdcard/shots/$name") }
    }

    private fun swipeUp() {
        val w = device.displayWidth
        val h = device.displayHeight
        device.swipe(w / 2, (h * 0.92f).toInt(), w / 2, (h * 0.55f).toInt(), 20)
        Thread.sleep(700)
    }

    @Test
    fun walkthrough() {
        val w = device.displayWidth
        val h = device.displayHeight

        shot("01-home")

        device.swipe((w * 0.85).toInt(), (h * 0.5).toInt(), (w * 0.12).toInt(), (h * 0.5).toInt(), 20)
        shot("02-home-page2")
        device.swipe((w * 0.12).toInt(), (h * 0.5).toInt(), (w * 0.85).toInt(), (h * 0.5).toInt(), 20)
        Thread.sleep(600)

        device.swipe((w * 0.75).toInt(), 10, (w * 0.75).toInt(), (h * 0.5).toInt(), 20)
        shot("03-control-center")
        device.swipe((w * 0.75).toInt(), (h * 0.5).toInt(), (w * 0.75).toInt(), 10, 20)
        Thread.sleep(600)

        device.swipe((w * 0.25).toInt(), 10, (w * 0.25).toInt(), (h * 0.5).toInt(), 20)
        shot("04-notification-center")
        device.swipe((w * 0.25).toInt(), (h * 0.5).toInt(), (w * 0.25).toInt(), 10, 20)
        Thread.sleep(600)

        swipeUp()
        shot("05-app-switcher")
        device.pressBack()
        Thread.sleep(600)

        runCatching { rule.onNodeWithTag("icon_CALCULATOR").performClick() }
        Thread.sleep(800)
        runCatching {
            rule.onNodeWithTag("calcKey7").performClick()
            rule.onNodeWithTag("calcKey×").performClick()
            rule.onNodeWithTag("calcKey8").performClick()
            rule.onNodeWithTag("calcKey=").performClick()
        }
        shot("06-calculator")
        runCatching { rule.onNodeWithTag("homeIndicator").performClick() }
        Thread.sleep(800)

        runCatching { rule.onNodeWithTag("icon_NOTES").performClick() }
        Thread.sleep(800)
        runCatching { rule.onNodeWithTag("notesAdd").performClick() }
        Thread.sleep(600)
        runCatching { rule.onNodeWithTag("noteTitle").performTextInput("ملاحظة اختبار") }
        runCatching { rule.onNodeWithTag("noteBody").performTextInput("دي ملاحظة اتكتبت من الاختبار الآلي.") }
        shot("07-notes-editor")
        runCatching { rule.onNodeWithTag("noteSave").performClick() }
        Thread.sleep(600)
        shot("08-notes-list")
        runCatching { rule.onNodeWithTag("homeIndicator").performClick() }
        Thread.sleep(800)

        runCatching { rule.onNodeWithTag("icon_CLOCK").performClick() }
        shot("09-clock")
        runCatching { rule.onNodeWithTag("homeIndicator").performClick() }
        Thread.sleep(600)

        runCatching { rule.onNodeWithTag("icon_PHOTOS").performClick() }
        shot("10-photos")
        runCatching { rule.onNodeWithTag("homeIndicator").performClick() }
        Thread.sleep(600)

        runCatching { rule.onNodeWithTag("icon_SETTINGS").performClick() }
        shot("11-settings")
        runCatching { rule.onNodeWithTag("homeIndicator").performClick() }
        Thread.sleep(600)

        runCatching { rule.onNodeWithTag("icon_PHONE").performClick() }
        shot("12-phone")
    }
}
