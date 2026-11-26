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
    val error: Color
)

private val DarkExtendedColors = ZedExtendedColors(
    isDark = true,
    background = ZedBgPrimary,
    surface = ZedBgSecondary,
    card = ZedSurfaceCard,
    elevated = ZedSurfaceElevated,
    border = ZedGlassBorder,
    accentPrimary = ZedBrandVoltLime,
    onAccentPrimary = ZedOnPrimaryDark,
    accentSecondary = ZedBrandLegibleGreen,
    textPrimary = ZedTextPrimary,
    textSecondary = ZedTextSecondary,
    textMuted = ZedTextMuted,
    success = ZedSuccess,
    warning = ZedWarning,
    error = ZedError
)

private val LightExtendedColors = ZedExtendedColors(
    isDark = false,
    background = ZedLightBg,
    surface = ZedLightSurface,
    card = ZedLightCard,
    elevated = ZedLightElevated,
    border = ZedLightBorder,
    accentPrimary = ZedLightPrimary,
    onAccentPrimary = Color.White,
    accentSecondary = ZedLightSecondary,
    textPrimary = ZedLightTextPrimary,
    textSecondary = ZedLightTextSecondary,
    textMuted = ZedLightTextMuted,
    success = Color(0xFF15803D),
    warning = Color(0xFFD97706),
    error = Color(0xFFDC2626)
)

val LocalZedColors = staticCompositionLocalOf { DarkExtendedColors }

object ZedTheme {
    val colors: ZedExtendedColors
        @Composable
        get() = LocalZedColors.current
}

private val ZedDarkColorScheme = darkColorScheme(
    primary = ZedBrandVoltLime,
    onPrimary = ZedOnPrimaryDark,
    primaryContainer = Color(0xFF192B1B),
    onPrimaryContainer = ZedBrandVoltLime,
    secondary = ZedBrandLegibleGreen,
    onSecondary = ZedOnPrimaryDark,
    secondaryContainer = ZedBrandKellyGreen,
    onSecondaryContainer = ZedTextPrimary,
    tertiary = ZedBrandMidGradient,
    onTertiary = ZedOnPrimaryDark,
    background = ZedBgPrimary,
    onBackground = ZedTextPrimary,
    surface = ZedBgSecondary,
    onSurface = ZedTextPrimary,
    surfaceVariant = ZedSurfaceCard,
    onSurfaceVariant = ZedTextSecondary,
    outline = ZedGlassBorder,
    error = ZedError,
    onError = Color.White
)

private val ZedLightColorScheme = lightColorScheme(
    primary = ZedLightPrimary,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFD9F5DB),
    onPrimaryContainer = Color(0xFF004D04),
    secondary = ZedLightSecondary,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFECFCCB),
    onSecondaryContainer = Color(0xFF285400),
    tertiary = ZedBrandKellyGreen,
    onTertiary = Color.White,
    background = ZedLightBg,
    onBackground = ZedLightTextPrimary,
    surface = ZedLightSurface,
    onSurface = ZedLightTextPrimary,
    surfaceVariant = ZedLightCard,
    onSurfaceVariant = ZedLightTextSecondary,
    outline = ZedLightBorder,
    error = Color(0xFFDC2626),
    onError = Color.White
)

val ZedShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun ZEDCraftTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) ZedDarkColorScheme else ZedLightColorScheme
    val extendedColors = if (darkTheme) DarkExtendedColors else LightExtendedColors
    val view = LocalView.current

    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window ?: return@SideEffect
            @Suppress("DEPRECATION")
            window.statusBarColor = colorScheme.surface.toArgb()
            @Suppress("DEPRECATION")
            window.navigationBarColor = colorScheme.surface.toArgb()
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
