package com.bascevir.app.core.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

object BasCevirColors {
    val Background = Color(0xFF0D0F14)
    val Surface = Color(0xFF171B24)
    val SurfaceElevated = Color(0xFF202634)
    val Border = Color(0xFF2C3445)

    // Sabit konusmaci renkleri (WCAG yuksek kontrast)
    val LeftSpeakerAccent = Color(0xFFF59E0B)       // Sicak Kehribar
    val LeftSpeakerContainer = Color(0xFF2A2111)
    val RightSpeakerAccent = Color(0xFF38BDF8)      // Canli Turkuaz / Mavi
    val RightSpeakerContainer = Color(0xFF102532)

    val TextPrimary = Color(0xFFF8FAFC)
    val TextSecondary = Color(0xFF94A3B8)
    val OnlineGreen = Color(0xFF22C55E)
    val OfflineOrange = Color(0xFFF97316)
    val ErrorRed = Color(0xFFEF4444)
}

private val BasCevirDarkColorScheme = darkColorScheme(
    primary = BasCevirColors.LeftSpeakerAccent,
    onPrimary = Color(0xFF111318),
    secondary = BasCevirColors.RightSpeakerAccent,
    onSecondary = Color(0xFF0B1520),
    background = BasCevirColors.Background,
    onBackground = BasCevirColors.TextPrimary,
    surface = BasCevirColors.Surface,
    onSurface = BasCevirColors.TextPrimary,
    surfaceVariant = BasCevirColors.SurfaceElevated,
    onSurfaceVariant = BasCevirColors.TextSecondary,
    outline = BasCevirColors.Border,
    error = BasCevirColors.ErrorRed,
    onError = Color.White
)

@Composable
fun BasCevirTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = BasCevirDarkColorScheme,
        typography = Typography(),
        content = content
    )
}
