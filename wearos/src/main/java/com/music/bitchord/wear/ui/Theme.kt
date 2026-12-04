package com.music.bitchord.wear.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import androidx.wear.compose.material3.ColorScheme
import androidx.wear.compose.material3.MaterialTheme
import androidx.wear.compose.material3.Typography

/** Material 3 Expressive Wear sans-serif typeface. */
val SFPro = FontFamily.SansSerif

val AccentRed = Color(0xFFE53967)
val Secondary = Color(0xFFCAC4D0)
val Cell = Color(0xFF211F26)

object WearType {
    val title = TextStyle(fontFamily = SFPro, fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
    val subtitle = TextStyle(fontFamily = SFPro, fontWeight = FontWeight.Normal, fontSize = 13.sp)
    val header = TextStyle(fontFamily = SFPro, fontWeight = FontWeight.Bold, fontSize = 17.sp)
    val row = TextStyle(fontFamily = SFPro, fontWeight = FontWeight.Medium, fontSize = 14.sp)
    val rowSub = TextStyle(fontFamily = SFPro, fontWeight = FontWeight.Normal, fontSize = 12.sp)
    val button = TextStyle(fontFamily = SFPro, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
    val caption = TextStyle(fontFamily = SFPro, fontWeight = FontWeight.Medium, fontSize = 11.sp, letterSpacing = 0.2.sp)
}

@Composable
fun BitChordWearTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = ColorScheme(
            primary = Color(0xFFD0BCFF),
            onPrimary = Color(0xFF381E72),
            background = Color(0xFF141218),
            onBackground = Color(0xFFE6E0E9),
            onSurface = Color(0xFFE6E0E9),
            onSurfaceVariant = Secondary,
            surfaceContainer = Cell,
        ),
        typography = Typography(defaultFontFamily = SFPro),
        content = content,
    )
}
