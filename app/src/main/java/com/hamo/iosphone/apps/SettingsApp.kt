package com.hamo.iosphone.apps

import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.hamo.iosphone.BuildConfig
import com.hamo.iosphone.data.Prefs
import com.hamo.iosphone.shell.WallpaperPresets
import com.hamo.iosphone.shell.hasNotificationAccess
import com.hamo.iosphone.ui.IosCard
import com.hamo.iosphone.ui.IosRow
import com.hamo.iosphone.ui.IosSwitch
import com.hamo.iosphone.ui.IosTopBar
import com.hamo.iosphone.ui.IosType
import com.hamo.iosphone.ui.LocalIos
import com.hamo.iosphone.ui.SectionHeader
import com.hamo.iosphone.ui.tr
import com.hamo.iosphone.util.Intents
import com.hamo.iosphone.util.Passcode
import com.hamo.iosphone.util.SystemToggles

@Composable
fun SettingsApp(onClose: () -> Unit, onOpenIosApp: (com.hamo.iosphone.shell.IosAppId) -> Unit) {
    val context = LocalContext.current
    val colors = LocalIos.current
    var notificationAccess by remember { mutableStateOf(hasNotificationAccess(context)) }
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) Prefs.applyWallpaperUri(uri.toString())
    }

    Column(Modifier.fillMaxSize().background(colors.groupedBg)) {
        IosTopBar(title = tr("الإعدادات", "Settings"), onBack = onClose)
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(bottom = 24.dp)) {
            SectionHeader(tr("عام", "General"))
            IosCard {
                IosRow(tr("الوضع الداكن", "Dark mode"), trailing = {
                    IosSwitch(checked = Prefs.dark) { Prefs.applyDark(it) }
                })
                IosRow(tr("العربية", "Arabic"), subtitle = tr("لغة الواجهة", "Interface language"), trailing = {
                    IosSwitch(checked = Prefs.arabic) { Prefs.applyArabic(it) }
                })
                IosRow(tr("الحركات", "Animations"), trailing = {
                    IosSwitch(checked = Prefs.motion) { Prefs.applyMotion(it) }
                }, showDivider = false)
            }

            SectionHeader(tr("الخلفية", "Wallpaper"))
            IosCard {
                Row(Modifier.fillMaxWidth().padding(16.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    WallpaperPresets.forEachIndexed { index, preset ->
                        Box(
                            Modifier
                                .size(58.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(androidx.compose.ui.graphics.Brush.linearGradient(preset))
                                .clickable { Prefs.applyWallpaper(index) }
                                .then(
                                    if (Prefs.wallpaper == index && Prefs.wallpaperUri == null)
                                        Modifier.background(Color.Transparent) else Modifier
                                )
                        )
                    }
                    Box(
                        Modifier
                            .size(58.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(colors.cardAlt)
                            .clickable {
                                picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                            }
                            .testTag("pickWallpaper"),
                        contentAlignment = Alignment.Center
                    ) { Text(tr("صورة", "Photo"), style = IosType.caption, color = colors.secondary) }
                }
            }

            SectionHeader(tr("الشاشة الرئيسية", "Home screen"))
            IosCard {
                IosRow(
                    tr("تعيين كشاشة رئيسية", "Set as home app"),
                    subtitle = tr("يفتح إعدادات النظام", "Opens system settings"),
                    onClick = { Intents.homeSettings(context) }
                )
                IosRow(
                    tr("الرجوع لشاشة OPPO", "Back to OPPO launcher"),
                    subtitle = tr("اختيار الشاشة الافتراضية", "Choose the default home app"),
                    onClick = { Intents.homeSettings(context) },
                    showDivider = false
                )
            }

            SectionHeader(tr("رمز القفل", "Passcode lock"))
            IosCard {
                var passEnabled by remember { mutableStateOf(Passcode.isEnabled(context)) }
                var showDialog by remember { mutableStateOf(false) }
                IosRow(
                    tr("رمز مرور للتطبيق", "App passcode"),
                    subtitle = if (passEnabled) tr("مفعّل — ٦ أرقام", "On — 6 digits") else tr("متوقف", "Off"),
                    trailing = {
                        IosSwitch(checked = passEnabled) { value ->
                            if (value) {
                                showDialog = true
                            } else {
                                Passcode.clear(context)
                                passEnabled = false
                            }
                        }
                    },
                    showDivider = passEnabled,
                    onClick = if (passEnabled) null else ({ showDialog = true })
                )
                if (passEnabled) {
                    IosRow(
                        tr("تغيير الرمز", "Change passcode"),
                        onClick = { showDialog = true },
                        showDivider = false
                    )
                }
                if (showDialog) {
                    PasscodeDialog(
                        onDismiss = { showDialog = false },
                        onSave = { code ->
                            Passcode.set(context, code)
                            passEnabled = true
                            showDialog = false
                        }
                    )
                }
            }

            SectionHeader(tr("الصلاحيات", "Permissions"))
            IosCard {
                IosRow(
                    tr("وصول الإشعارات", "Notification access"),
                    subtitle = if (notificationAccess) tr("ممنوح", "Granted") else tr("غير ممنوح", "Not granted"),
                    onClick = {
                        Intents.notificationListenerSettings(context)
                    }
                )
                IosRow(
                    tr("تعديل إعدادات النظام", "Modify system settings"),
                    subtitle = if (SystemToggles.canWriteSettings(context)) tr("ممنوح", "Granted") else tr("غير ممنوح", "Not granted"),
                    onClick = { Intents.writeSettings(context) }
                )
                IosRow(
                    tr("صلاحيات التطبيق", "App permissions"),
                    subtitle = tr("الكاميرا، الصور، الرسايل، جهات الاتصال", "Camera, photos, messages, contacts"),
                    onClick = { Intents.openAppInfo(context, context.packageName) },
                    showDivider = false
                )
            }

            SectionHeader(tr("إعدادات النظام", "System"))
            IosCard {
                IosRow(tr("واي فاي", "Wi-Fi"), onClick = { Intents.wifiPanel(context) })
                IosRow(tr("بلوتوث", "Bluetooth"), onClick = { Intents.bluetoothPanel(context) })
                IosRow(tr("الشاشة", "Display"), onClick = { Intents.system(context, android.provider.Settings.ACTION_DISPLAY_SETTINGS) })
                IosRow(tr("الصوت", "Sound"), onClick = { Intents.volumePanel(context) })
                IosRow(tr("البطارية", "Battery"), onClick = { Intents.system(context, Intent.ACTION_POWER_USAGE_SUMMARY) })
                IosRow(tr("التطبيقات", "Apps"), onClick = { Intents.system(context, android.provider.Settings.ACTION_APPLICATION_SETTINGS) }, showDivider = false)
            }

            SectionHeader(tr("حول", "About"))
            IosCard {
                IosRow(tr("الإصدار", "Version"), subtitle = BuildConfig.VERSION_NAME, showDivider = true)
                IosRow(
                    tr("الكود المصدري", "Source code"),
                    subtitle = "github.com/qwaszxcvb349-arch/ios-phone",
                    onClick = { Intents.openUrl(context, "https://github.com/qwaszxcvb349-arch/ios-phone") }
                )
                IosRow(
                    tr("ترخيص الخط", "Font license"),
                    subtitle = "IBM Plex Sans Arabic — SIL OFL 1.1",
                    showDivider = false
                )
            }
        }
    }
}


@Composable
private fun PasscodeDialog(onDismiss: () -> Unit, onSave: (String) -> Unit) {
    val colors = LocalIos.current
    var code by remember { mutableStateOf("") }
    var confirm by remember { mutableStateOf("") }
    var error by remember { mutableStateOf(false) }
    androidx.compose.ui.window.Dialog(onDismissRequest = onDismiss) {
        Column(
            Modifier
                .clip(RoundedCornerShape(18.dp))
                .background(colors.card)
                .padding(18.dp)
        ) {
            Text(tr("رمز المرور الجديد (٦ أرقام)", "New passcode (6 digits)"), style = IosType.headline, color = colors.text)
            Spacer(Modifier.height(10.dp))
            androidx.compose.foundation.text.BasicTextField(
                value = code,
                onValueChange = { value -> code = value.filter { it.isDigit() }.take(6); error = false },
                textStyle = IosType.body.copy(color = colors.text),
                cursorBrush = androidx.compose.ui.graphics.SolidColor(colors.blue),
                keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(
                    keyboardType = androidx.compose.ui.text.input.KeyboardType.NumberPassword
                ),
                modifier = Modifier.fillMaxWidth().testTag("passcodeField")
            )
            Spacer(Modifier.height(10.dp))
            Text(tr("أكّد الرمز", "Confirm passcode"), style = IosType.footnote, color = colors.secondary)
            androidx.compose.foundation.text.BasicTextField(
                value = confirm,
                onValueChange = { value -> confirm = value.filter { it.isDigit() }.take(6); error = false },
                textStyle = IosType.body.copy(color = colors.text),
                cursorBrush = androidx.compose.ui.graphics.SolidColor(colors.blue),
                keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(
                    keyboardType = androidx.compose.ui.text.input.KeyboardType.NumberPassword
                ),
                modifier = Modifier.fillMaxWidth().testTag("passcodeConfirm")
            )
            if (error) {
                Spacer(Modifier.height(6.dp))
                Text(tr("الرمز لازم ٦ أرقام ومتطابق", "Passcode must be 6 digits and match"), style = IosType.caption, color = colors.red)
            }
            Spacer(Modifier.height(14.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                Text(tr("إلغاء", "Cancel"), style = IosType.body, color = colors.secondary, modifier = Modifier.clickable { onDismiss() }.padding(8.dp))
                Spacer(Modifier.size(8.dp))
                Text(
                    tr("حفظ", "Save"),
                    style = IosType.headline,
                    color = colors.blue,
                    modifier = Modifier.clickable {
                        if (code.length == 6 && code == confirm) onSave(code) else error = true
                    }.padding(8.dp).testTag("passcodeSave")
                )
            }
        }
    }
}
