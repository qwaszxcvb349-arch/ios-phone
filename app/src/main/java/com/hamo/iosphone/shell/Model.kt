package com.hamo.iosphone.shell

import androidx.compose.ui.graphics.Color
import com.hamo.iosphone.ui.AppGlyph

enum class IosAppId(
    val ar: String,
    val en: String,
    val glyph: AppGlyph,
    val colors: List<Color>,
) {
    PHONE("تليفون", "Phone", AppGlyph.PHONE, listOf(Color(0xFF6FE28A), Color(0xFF12A63C))),
    MESSAGES("رسايل", "Messages", AppGlyph.MESSAGES, listOf(Color(0xFF6EE877), Color(0xFF12B32B))),
    SAFARI("سفاري", "Safari", AppGlyph.SAFARI, listOf(Color(0xFF7FD4FF), Color(0xFF0A64F0))),
    CAMERA("كاميرا", "Camera", AppGlyph.CAMERA, listOf(Color(0xFFB8B8BE), Color(0xFF4A4A4E))),
    PHOTOS("صور", "Photos", AppGlyph.PHOTOS, listOf(Color(0xFFFFFFFF), Color(0xFFF2F2F5))),
    CALCULATOR("حاسبة", "Calculator", AppGlyph.CALCULATOR, listOf(Color(0xFF7A7A80), Color(0xFF2C2C2E))),
    NOTES("ملاحظات", "Notes", AppGlyph.NOTES, listOf(Color(0xFFFFE27A), Color(0xFFFFC41A))),
    CLOCK("ساعة", "Clock", AppGlyph.CLOCK, listOf(Color(0xFF3A3A3C), Color(0xFF0A0A0A))),
    SETTINGS("إعدادات", "Settings", AppGlyph.SETTINGS, listOf(Color(0xFFC2C2C8), Color(0xFF6C6C70)));
}

enum class Overlay { NONE, CONTROL, NOTIF, SWITCHER }

val WallpaperPresets: List<List<Color>> = listOf(
    listOf(Color(0xFF1B2A4A), Color(0xFF3C1F5C), Color(0xFF7A2E5C), Color(0xFFB4463F)),
    listOf(Color(0xFF0B1D3A), Color(0xFF14406B), Color(0xFF2C7A8C), Color(0xFF6FB1A0)),
    listOf(Color(0xFF201033), Color(0xFF4B1F63), Color(0xFF8A2B6B), Color(0xFFC2547A)),
    listOf(Color(0xFF101418), Color(0xFF1F2A33), Color(0xFF35424D), Color(0xFF5A6B77)),
)
