package com.hamo.iosphone.shell

import androidx.compose.ui.graphics.Color
import com.hamo.iosphone.ui.AppGlyph

enum class IosAppId(
    val ar: String,
    val en: String,
    val glyph: AppGlyph,
    val colors: List<Color>,
) {
    PHONE("تليفون", "Phone", AppGlyph.PHONE, listOf(Color(0xFF7BF08F), Color(0xFF0FA83A))),
    MESSAGES("رسايل", "Messages", AppGlyph.MESSAGES, listOf(Color(0xFF6EE877), Color(0xFF12B32B))),
    SAFARI("سفاري", "Safari", AppGlyph.SAFARI, listOf(Color(0xFF7FD4FF), Color(0xFF0A64F0))),
    CAMERA("كاميرا", "Camera", AppGlyph.CAMERA, listOf(Color(0xFF4A4A4E), Color(0xFF1C1C1E))),
    PHOTOS("صور", "Photos", AppGlyph.PHOTOS, listOf(Color(0xFFFFFFFF), Color(0xFFF2F2F5))),
    CALCULATOR("حاسبة", "Calculator", AppGlyph.CALCULATOR, listOf(Color(0xFF2C2C2E), Color(0xFF000000))),
    NOTES("ملاحظات", "Notes", AppGlyph.NOTES, listOf(Color(0xFFFFE27A), Color(0xFFFFC41A))),
    CLOCK("ساعة", "Clock", AppGlyph.CLOCK, listOf(Color(0xFF3A3A3C), Color(0xFF0A0A0A))),
    SETTINGS("إعدادات", "Settings", AppGlyph.SETTINGS, listOf(Color(0xFFAEAEB4), Color(0xFF5E5E64)));
}

enum class Overlay { NONE, CONTROL, NOTIF, SWITCHER }

val WallpaperPresets: List<List<Color>> = listOf(
    listOf(Color(0xFF17103C), Color(0xFF3B2E8C), Color(0xFF7A5AD8), Color(0xFFE79AB8)),
    listOf(Color(0xFF0F2027), Color(0xFF203A43), Color(0xFF2C5364), Color(0xFF4CA1AF)),
    listOf(Color(0xFF3A1C71), Color(0xFFD76D77), Color(0xFFFFAF7B), Color(0xFFFFE0B2)),
    listOf(Color(0xFF141E30), Color(0xFF243B55), Color(0xFF3E5151), Color(0xFF6D7B8A)),
)
