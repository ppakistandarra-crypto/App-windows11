package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp

@Immutable
data class FluentColors(
    val isDark: Boolean,
    val mica: Color,
    val acrylic: Color,
    val card: Color,
    val taskbar: Color,
    val windowSurface: Color,
    val titleBar: Color,
    val border: Color,
    val subtleHover: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val accent: Color,
    val danger: Color,
    val success: Color,
    val warning: Color
)

private val LightFluentColors = FluentColors(
    isDark = false,
    mica = WinLightMica,
    acrylic = Color(0xDDF8FAFD),
    card = WinLightCard,
    taskbar = WinLightTaskbar,
    windowSurface = Color(0xFFF7F9FC),
    titleBar = Color(0xFFEAF0F6),
    border = WinLightBorder,
    subtleHover = Color(0x14000000),
    textPrimary = WinLightText,
    textSecondary = WinLightSubtext,
    accent = WinBlueLight,
    danger = WinDanger,
    success = WinSuccess,
    warning = WinWarning
)

private val DarkFluentColors = FluentColors(
    isDark = true,
    mica = WinDarkMica,
    acrylic = Color(0xDD22262E),
    card = WinDarkCard,
    taskbar = WinDarkTaskbar,
    windowSurface = Color(0xFF202226),
    titleBar = Color(0xFF1A1C20),
    border = WinDarkBorder,
    subtleHover = Color(0x1CFFFFFF),
    textPrimary = WinDarkText,
    textSecondary = WinDarkSubtext,
    accent = WinBlueDark,
    danger = WinDangerDark,
    success = WinSuccessDark,
    warning = WinWarningDark
)

val LocalFluentColors = staticCompositionLocalOf { LightFluentColors }

private val LightScheme = lightColorScheme(
    primary = WinBlueLight,
    onPrimary = Color.White,
    primaryContainer = WinBlueLightContainer,
    onPrimaryContainer = Color(0xFF001D36),
    secondary = Color(0xFF4A607A),
    onSecondary = Color.White,
    background = WinLightSurface,
    onBackground = WinLightText,
    surface = WinLightSurface,
    onSurface = WinLightText,
    surfaceVariant = Color(0xFFE7ECF2),
    onSurfaceVariant = WinLightSubtext,
    outline = WinLightBorder,
    error = WinDanger
)

private val DarkScheme = darkColorScheme(
    primary = WinBlueDark,
    onPrimary = Color(0xFF00243C),
    primaryContainer = WinBlueDarkContainer,
    onPrimaryContainer = Color(0xFFCDE9FF),
    secondary = Color(0xFF9EB3C8),
    onSecondary = Color(0xFF132232),
    background = WinDarkSurface,
    onBackground = WinDarkText,
    surface = WinDarkSurface,
    onSurface = WinDarkText,
    surfaceVariant = Color(0xFF2C313A),
    onSurfaceVariant = WinDarkSubtext,
    outline = WinDarkBorder,
    error = WinDangerDark
)

private val WinShapes = Shapes(
    small = RoundedCornerShape(6.dp),
    medium = RoundedCornerShape(10.dp),
    large = RoundedCornerShape(12.dp),
    extraLarge = RoundedCornerShape(16.dp)
)

@Composable
fun NawafizTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkScheme else LightScheme
    val fluentColors = if (darkTheme) DarkFluentColors else LightFluentColors

    CompositionLocalProvider(
        LocalLayoutDirection provides LayoutDirection.Rtl,
        LocalFluentColors provides fluentColors
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = WinTypography,
            shapes = WinShapes,
            content = content
        )
    }
}
