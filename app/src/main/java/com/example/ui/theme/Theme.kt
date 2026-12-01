package com.example.ui.theme

import android.app.Activity
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat

@Immutable
data class ZedExtendedColors(
    val isDark: Boolean,
    val background: Color,
    val surface: Color,
    val card: Color,
    val elevated: Color,
    val border: Color,
    val accentPrimary: Color,
    val onAccentPrimary: Color,
    val accentSecondary: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val textMuted: Color,
    val success: Color,
    val warning: Color,
    val error: Color,
    val borderStrong: Color = border,
    val onAccentSecondary: Color = onAccentPrimary,
    val info: Color = accentSecondary,
    /** Specular top-edge highlight used on frosted glass surfaces. */
    val sheen: Color = Color.Transparent,
    /** Floating capsule dock glass container color. */
    val dock: Color = surface
)

private val DarkExtendedColors = ZedExtendedColors(
    isDark = true,
    background = ZedDarkPalette.bg,
    surface = ZedDarkPalette.surface,
    card = ZedDarkPalette.card,
    elevated = ZedDarkPalette.elevated,
    border = ZedDarkPalette.border,
    accentPrimary = ZedDarkPalette.accent,
    onAccentPrimary = ZedDarkPalette.onAccent,
    accentSecondary = ZedDarkPalette.accentSecondary,
    textPrimary = ZedDarkPalette.textPrimary,
    textSecondary = ZedDarkPalette.textSecondary,
    textMuted = ZedDarkPalette.textMuted,
    success = ZedDarkPalette.success,
    warning = ZedDarkPalette.warning,
    error = ZedDarkPalette.error,
    borderStrong = ZedDarkPalette.borderStrong,
    onAccentSecondary = ZedDarkPalette.onAccentSecondary,
    info = ZedDarkPalette.info,
    sheen = Color.White.copy(alpha = 0.09f),
    dock = Color(0xEB0E0B13)
)

private val LightExtendedColors = ZedExtendedColors(
    isDark = false,
    background = ZedLightPalette.bg,
    surface = ZedLightPalette.surface,
    card = ZedLightPalette.card,
    elevated = ZedLightPalette.elevated,
    border = ZedLightPalette.border,
    accentPrimary = ZedLightPalette.accent,
    onAccentPrimary = ZedLightPalette.onAccent,
    accentSecondary = ZedLightPalette.accentSecondary,
    textPrimary = ZedLightPalette.textPrimary,
    textSecondary = ZedLightPalette.textSecondary,
    textMuted = ZedLightPalette.textMuted,
    success = ZedLightPalette.success,
    warning = ZedLightPalette.warning,
    error = ZedLightPalette.error,
    borderStrong = ZedLightPalette.borderStrong,
    onAccentSecondary = ZedLightPalette.onAccentSecondary,
    info = ZedLightPalette.info,
    sheen = Color.White.copy(alpha = 0.85f),
    dock = Color(0xF5FFFFFF)
)

val LocalZedColors = staticCompositionLocalOf { DarkExtendedColors }

object ZedTheme {
    val colors: ZedExtendedColors
        @Composable
        get() = LocalZedColors.current
}

private val ZedDarkColorScheme = darkColorScheme(
    primary = ZedDarkPalette.accent,
    onPrimary = ZedDarkPalette.onAccent,
    primaryContainer = Color(0xFF330C17),
    onPrimaryContainer = Color(0xFFFFB3C1),
    secondary = ZedDarkPalette.accentSecondary,
    onSecondary = ZedDarkPalette.onAccentSecondary,
    secondaryContainer = Color(0xFF0C2A1A),
    onSecondaryContainer = ZedDarkPalette.textPrimary,
    tertiary = ZedAuroraViolet,
    onTertiary = Color(0xFF14071F),
    background = ZedDarkPalette.bg,
    onBackground = ZedDarkPalette.textPrimary,
    surface = ZedDarkPalette.surface,
    onSurface = ZedDarkPalette.textPrimary,
    surfaceVariant = ZedDarkPalette.card,
    onSurfaceVariant = ZedDarkPalette.textSecondary,
    surfaceContainer = ZedDarkPalette.card,
    surfaceContainerHigh = ZedDarkPalette.elevated,
    surfaceContainerHighest = ZedDarkPalette.elevated,
    surfaceContainerLow = ZedDarkPalette.surface,
    outline = ZedDarkPalette.borderStrong,
    outlineVariant = ZedDarkPalette.border,
    error = ZedDarkPalette.error,
    onError = Color.White
)

private val ZedLightColorScheme = lightColorScheme(
    primary = ZedLightPalette.accent,
    onPrimary = ZedLightPalette.onAccent,
    primaryContainer = Color(0xFFFFDCE3),
    onPrimaryContainer = Color(0xFF6B041B),
    secondary = ZedLightPalette.accentSecondary,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFDCFCE7),
    onSecondaryContainer = Color(0xFF0B4A23),
    tertiary = Color(0xFF7C3AED),
    onTertiary = Color.White,
    background = ZedLightPalette.bg,
    onBackground = ZedLightPalette.textPrimary,
    surface = ZedLightPalette.surface,
    onSurface = ZedLightPalette.textPrimary,
    surfaceVariant = ZedLightPalette.elevated,
    onSurfaceVariant = ZedLightPalette.textSecondary,
    surfaceContainer = ZedLightPalette.card,
    surfaceContainerHigh = ZedLightPalette.elevated,
    surfaceContainerHighest = ZedLightPalette.elevated,
    surfaceContainerLow = ZedLightPalette.surface,
    outline = ZedLightPalette.borderStrong,
    outlineVariant = ZedLightPalette.border,
    error = ZedLightPalette.error,
    onError = Color.White
)

val ZedShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun ZEDCraftTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit
) {
    if (ZedPaletteState.isDark != darkTheme) {
        ZedPaletteState.isDark = darkTheme
    }
    val colorScheme = if (darkTheme) ZedDarkColorScheme else ZedLightColorScheme
    val extendedColors = if (darkTheme) DarkExtendedColors else LightExtendedColors
    val view = LocalView.current

    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window ?: return@SideEffect
            @Suppress("DEPRECATION")
            window.statusBarColor = Color.Transparent.toArgb()
            @Suppress("DEPRECATION")
            window.navigationBarColor = Color.Transparent.toArgb()
            val insetsController = WindowCompat.getInsetsController(window, view)
            insetsController.isAppearanceLightStatusBars = !darkTheme
            insetsController.isAppearanceLightNavigationBars = !darkTheme
        }
    }

    CompositionLocalProvider(LocalZedColors provides extendedColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            shapes = ZedShapes,
            content = content
        )
    }
}
