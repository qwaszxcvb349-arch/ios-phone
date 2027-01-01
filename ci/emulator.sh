#!/usr/bin/env bash
mkdir -p artifacts
adb wait-for-device
adb uninstall com.hamo.iosphone || true
adb uninstall com.hamo.iosphone.test || true
# Install once so the runtime permissions can actually be granted: pm grant fails on a
# package that is not installed yet, which left every app showing its permission card.
gradle :app:installDebug --no-daemon || true
for p in READ_CONTACTS READ_CALL_LOG READ_SMS SEND_SMS READ_MEDIA_IMAGES POST_NOTIFICATIONS CAMERA; do
  adb shell pm grant com.hamo.iosphone android.permission.$p || true
done
adb shell appops set com.hamo.iosphone android:write_settings allow || true
adb shell settings put secure immersive_mode_confirmations confirmed || true
# The emulator image's own apps (Google Messages) can ANR on a 2 GB AVD and the
# system dialog then sits on top of every screenshot and swallows input.
adb shell settings put global hide_error_dialogs 1 || true
adb shell settings put global anr_show_background 0 || true
# The stock launcher ANRs under emulator load and its dialog lands on top of every screenshot.
adb shell pm disable-user --user 0 com.google.android.apps.nexuslauncher >/dev/null 2>&1 || true
adb shell pm disable-user --user 0 com.android.launcher3 >/dev/null 2>&1 || true
adb shell am force-stop com.google.android.apps.nexuslauncher || true
adb shell am force-stop com.google.android.apps.messaging || true
adb shell am kill-all || true
adb shell settings put global window_animation_scale 1 || true
adb shell svc power stayon true || true
# Give the gallery real pictures so the Photos screen is not an empty state.
adb shell mkdir -p /sdcard/Pictures || true
for f in sunset beach mountains city food abstract; do
  adb push ci/samples/$f.jpg /sdcard/Pictures/$f.jpg >/dev/null 2>&1 || true
  adb shell am broadcast -a android.intent.action.MEDIA_SCANNER_SCAN_FILE -d file:///sdcard/Pictures/$f.jpg >/dev/null 2>&1 || true
done
adb shell cmd notification allow_listener com.hamo.iosphone/com.hamo.iosphone.service.NotifListener || true
adb emu sms send +201000000000 "رسالة اختبار من المحاكي" || true
set +e
gradle :app:connectedDebugAndroidTest --no-daemon --stacktrace
TEST_EXIT=$?
set -e
adb pull /sdcard/shots artifacts/screens || true
adb exec-out screencap -p > artifacts/final-screen.png || true
adb logcat -d > artifacts/logcat.txt || true
exit $TEST_EXIT
