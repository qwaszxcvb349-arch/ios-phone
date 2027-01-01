package com.hamo.iosphone.ui

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hamo.iosphone.R

data class IosColors(
    val bg: Color,
    val groupedBg: Color,
    val card: Color,
    val cardAlt: Color,
    val text: Color,
    val secondary: Color,
    val tertiary: Color,
    val separator: Color,
    val blue: Color,
    val green: Color,
    val red: Color,
    val orange: Color,
    val yellow: Color,
    val purple: Color,
    val isDark: Boolean,
)

val IosDark = IosColors(
    bg = Color(0xFF000000),
    groupedBg = Color(0xFF0B0B0D),
    card = Color(0xFF1C1C1E),
    cardAlt = Color(0xFF2C2C2E),
    text = Color(0xFFFFFFFF),
    secondary = Color(0xFF9A9AA0),
    tertiary = Color(0xFF6C6C70),
    separator = Color(0x33FFFFFF),
    blue = Color(0xFF0A84FF),
    green = Color(0xFF30D158),
    red = Color(0xFFFF453A),
    orange = Color(0xFFFF9F0A),
    yellow = Color(0xFFFFD60A),
    purple = Color(0xFFBF5AF2),
    isDark = true,
)

val IosLight = IosColors(
    bg = Color(0xFFF2F2F7),
    groupedBg = Color(0xFFF2F2F7),
    card = Color(0xFFFFFFFF),
    cardAlt = Color(0xFFE9E9EC),
    text = Color(0xFF000000),
    secondary = Color(0xFF6C6C70),
    tertiary = Color(0xFF8E8E93),
    separator = Color(0x1F000000),
    blue = Color(0xFF007AFF),
    green = Color(0xFF34C759),
    red = Color(0xFFFF3B30),
    orange = Color(0xFFFF9500),
    yellow = Color(0xFFFFCC00),
    purple = Color(0xFFAF52DE),
    isDark = false,
)

val LocalIos = staticCompositionLocalOf { IosDark }

val Plex = FontFamily(
    Font(R.font.plexarabic_regular, FontWeight.Normal),
    Font(R.font.plexarabic_medium, FontWeight.Medium),
    Font(R.font.plexarabic_semibold, FontWeight.SemiBold),
)

object IosType {
    val largeTitle = TextStyle(fontFamily = Plex, fontWeight = FontWeight.SemiBold, fontSize = 32.sp)
    val title = TextStyle(fontFamily = Plex, fontWeight = FontWeight.SemiBold, fontSize = 22.sp)
    val headline = TextStyle(fontFamily = Plex, fontWeight = FontWeight.Medium, fontSize = 17.sp)
    val body = TextStyle(fontFamily = Plex, fontWeight = FontWeight.Normal, fontSize = 16.sp)
    val callout = TextStyle(fontFamily = Plex, fontWeight = FontWeight.Normal, fontSize = 15.sp)
    val footnote = TextStyle(fontFamily = Plex, fontWeight = FontWeight.Normal, fontSize = 13.sp)
    val caption = TextStyle(fontFamily = Plex, fontWeight = FontWeight.Normal, fontSize = 11.sp)
    val iconLabel = TextStyle(fontFamily = Plex, fontWeight = FontWeight.Normal, fontSize = 11.sp)
}

val IconShape = RoundedCornerShape(percent = 26)
val CardShape = RoundedCornerShape(16.dp)
val TileShape = RoundedCornerShape(22.dp)

@Composable
fun IosTheme(dark: Boolean, content: @Composable () -> Unit) {
    val colors = if (dark) IosDark else IosLight
    CompositionLocalProvider(LocalIos provides colors) {
        content()
    }
}
