package com.bascevir.app.core.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import com.bascevir.app.feature.translator.domain.AppThemeMode

@Immutable
data class BasCevirPalette(
    val isDark: Boolean,
    val background: Color,
    val surface: Color,
    val surfaceElevated: Color,
    val border: Color,
    val leftSpeakerAccent: Color,
    val leftSpeakerContainer: Color,
    val leftCardBackground: Color,
    val rightSpeakerAccent: Color,
    val rightSpeakerContainer: Color,
    val rightCardBackground: Color,
    val onAccent: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val onlineGreen: Color,
    val offlineOrange: Color,
    val errorRed: Color
)

val DarkBasCevirPalette = BasCevirPalette(
    isDark = true,
    background = Color(0xFF0D0F14),
    surface = Color(0xFF171B24),
    surfaceElevated = Color(0xFF202634),
    border = Color(0xFF2C3445),
    leftSpeakerAccent = Color(0xFFF59E0B),
    leftSpeakerContainer = Color(0xFF2A2111),
    leftCardBackground = Color(0xFF1A1916),
    rightSpeakerAccent = Color(0xFF38BDF8),
    rightSpeakerContainer = Color(0xFF102532),
    rightCardBackground = Color(0xFF131B24),
    onAccent = Color(0xFF0D0F14),
    textPrimary = Color(0xFFF8FAFC),
    textSecondary = Color(0xFF94A3B8),
    onlineGreen = Color(0xFF22C55E),
    offlineOrange = Color(0xFFF97316),
    errorRed = Color(0xFFEF4444)
)

val LightBasCevirPalette = BasCevirPalette(
    isDark = false,
    background = Color(0xFFF3F5F9),
    surface = Color(0xFFFFFFFF),
    surfaceElevated = Color(0xFFE9EEF5),
    border = Color(0xFFD5DCE6),
    leftSpeakerAccent = Color(0xFFD97706),
    leftSpeakerContainer = Color(0xFFFEF3C7),
    leftCardBackground = Color(0xFFFFFBEB),
    rightSpeakerAccent = Color(0xFF0284C7),
    rightSpeakerContainer = Color(0xFFE0F2FE),
    rightCardBackground = Color(0xFFF0F9FF),
    onAccent = Color(0xFFFFFFFF),
    textPrimary = Color(0xFF0F172A),
    textSecondary = Color(0xFF475569),
    onlineGreen = Color(0xFF16A34A),
    offlineOrange = Color(0xFFEA580C),
    errorRed = Color(0xFFDC2626)
)

val LocalBasCevirPalette = staticCompositionLocalOf { DarkBasCevirPalette }

object BasCevirColors {
    val current: BasCevirPalette
        @Composable
        @ReadOnlyComposable
        get() = LocalBasCevirPalette.current

    val Background: Color @Composable @ReadOnlyComposable get() = current.background
    val Surface: Color @Composable @ReadOnlyComposable get() = current.surface
    val SurfaceElevated: Color @Composable @ReadOnlyComposable get() = current.surfaceElevated
    val Border: Color @Composable @ReadOnlyComposable get() = current.border
    val LeftSpeakerAccent: Color @Composable @ReadOnlyComposable get() = current.leftSpeakerAccent
    val LeftSpeakerContainer: Color @Composable @ReadOnlyComposable get() = current.leftSpeakerContainer
    val LeftCardBackground: Color @Composable @ReadOnlyComposable get() = current.leftCardBackground
    val RightSpeakerAccent: Color @Composable @ReadOnlyComposable get() = current.rightSpeakerAccent
    val RightSpeakerContainer: Color @Composable @ReadOnlyComposable get() = current.rightSpeakerContainer
    val RightCardBackground: Color @Composable @ReadOnlyComposable get() = current.rightCardBackground
    val OnAccent: Color @Composable @ReadOnlyComposable get() = current.onAccent
    val TextPrimary: Color @Composable @ReadOnlyComposable get() = current.textPrimary
    val TextSecondary: Color @Composable @ReadOnlyComposable get() = current.textSecondary
    val OnlineGreen: Color @Composable @ReadOnlyComposable get() = current.onlineGreen
    val OfflineOrange: Color @Composable @ReadOnlyComposable get() = current.offlineOrange
    val ErrorRed: Color @Composable @ReadOnlyComposable get() = current.errorRed
}

private val BasCevirDarkColorScheme = darkColorScheme(
    primary = DarkBasCevirPalette.leftSpeakerAccent,
    onPrimary = Color(0xFF111318),
    secondary = DarkBasCevirPalette.rightSpeakerAccent,
    onSecondary = Color(0xFF0B1520),
    background = DarkBasCevirPalette.background,
    onBackground = DarkBasCevirPalette.textPrimary,
    surface = DarkBasCevirPalette.surface,
    onSurface = DarkBasCevirPalette.textPrimary,
    surfaceVariant = DarkBasCevirPalette.surfaceElevated,
    onSurfaceVariant = DarkBasCevirPalette.textSecondary,
    outline = DarkBasCevirPalette.border,
    error = DarkBasCevirPalette.errorRed,
    onError = Color.White
)

private val BasCevirLightColorScheme = lightColorScheme(
    primary = LightBasCevirPalette.leftSpeakerAccent,
    onPrimary = Color.White,
    secondary = LightBasCevirPalette.rightSpeakerAccent,
    onSecondary = Color.White,
    background = LightBasCevirPalette.background,
    onBackground = LightBasCevirPalette.textPrimary,
    surface = LightBasCevirPalette.surface,
    onSurface = LightBasCevirPalette.textPrimary,
    surfaceVariant = LightBasCevirPalette.surfaceElevated,
    onSurfaceVariant = LightBasCevirPalette.textSecondary,
    outline = LightBasCevirPalette.border,
    error = LightBasCevirPalette.errorRed,
    onError = Color.White
)

@Composable
fun BasCevirTheme(
    themeMode: AppThemeMode = AppThemeMode.DARK,
    content: @Composable () -> Unit
) {
    val useDark = when (themeMode) {
        AppThemeMode.DARK -> true
        AppThemeMode.LIGHT -> false
        AppThemeMode.SYSTEM -> isSystemInDarkTheme()
    }

    val palette = if (useDark) DarkBasCevirPalette else LightBasCevirPalette
    val colorScheme = if (useDark) BasCevirDarkColorScheme else BasCevirLightColorScheme

    CompositionLocalProvider(LocalBasCevirPalette provides palette) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography(),
            content = content
        )
    }
}
