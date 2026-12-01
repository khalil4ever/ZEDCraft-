package com.example.ui.theme

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

/**
 * ZEDCraft 2.0 "Obsidian Volt" Design Tokens (2026)
 *
 * - Signature Brand Primary: Electric Volt Lime (#D9FF00)
 * - Signature Brand Secondary: Deep Kelly Forest Green (#007E08)
 * - Tinted (never pure black / pure gray) neutrals so surfaces feel warm and intentional.
 * - Hairline borders + layered surfaces instead of heavy shadows (shadcn/ui-style discipline).
 *
 * Every semantic token below is theme-aware: it resolves from [ZedPaletteState], a snapshot
 * state flipped by [ZEDCraftTheme]. Because reads go through Compose snapshot state, any
 * composable or draw lambda reading a token automatically re-renders when the user toggles
 * Light / Dark mode — so every legacy screen gets full Light Mode parity for free.
 */
object ZedPaletteState {
    var isDark by mutableStateOf(true)
}

@Suppress("NOTHING_TO_INLINE")
private inline fun themed(dark: Color, light: Color): Color =
    if (ZedPaletteState.isDark) dark else light

// ---------------------------------------------------------------------------
// Fixed brand hex tokens (identical in both themes)
// ---------------------------------------------------------------------------
val ZedBrandVoltLime = Color(0xFFD9FF00)       // Primary (#D9FF00)
val ZedBrandKellyGreen = Color(0xFF007E08)     // Secondary (#007E08)
val ZedBrandMidGradient = Color(0xFF7ED903)    // Midpoint of #007E08 -> #D9FF00 gradient
val ZedBrandLegibleGreen = Color(0xFF3DDC6E)   // High-contrast vivid emerald for dark surfaces
val ZedBrandGlow = Color(0xFFD9FF00)           // Signature glow
val ZedOnPrimaryDark = Color(0xFF061407)       // Deep ink on #D9FF00 buttons

// ---------------------------------------------------------------------------
// Raw palettes (used to build the Material + extended schemes)
// ---------------------------------------------------------------------------
object ZedDarkPalette {
    val bg = Color(0xFF06080A)          // Obsidian canvas (green-tinted, not pure black)
    val surface = Color(0xFF0B0F12)     // Header / dock surface
    val card = Color(0xFF10151A)        // Primary card
    val elevated = Color(0xFF161D23)    // Nested chip / input surface
    val border = Color(0xFF1F2930)      // Hairline
    val borderStrong = Color(0xFF2C3943)
    val textPrimary = Color(0xFFF1F5F2)
    val textSecondary = Color(0xFFA0ADA6)
    val textMuted = Color(0xFF6B7871)
    val accent = ZedBrandVoltLime
    val onAccent = ZedOnPrimaryDark
    val accentSecondary = ZedBrandLegibleGreen
    val onAccentSecondary = Color(0xFF04140A)
    val success = Color(0xFF22C55E)
    val warning = Color(0xFFF5A524)
    val error = Color(0xFFF2555A)
    val info = Color(0xFF5AB8FF)
}

object ZedLightPalette {
    val bg = Color(0xFFF5F6F2)          // Warm studio daylight
    val surface = Color(0xFFFFFFFF)
    val card = Color(0xFFFFFFFF)
    val elevated = Color(0xFFEEF1EA)
    val border = Color(0xFFDFE4DB)
    val borderStrong = Color(0xFFC9D1C4)
    val textPrimary = Color(0xFF0B140D)
    val textSecondary = Color(0xFF475649)
    val textMuted = Color(0xFF768478)
    val accent = Color(0xFF007E08)
    val onAccent = Color(0xFFFFFFFF)
    val accentSecondary = Color(0xFF15803D)
    val onAccentSecondary = Color(0xFFFFFFFF)
    val success = Color(0xFF15803D)
    val warning = Color(0xFFB45309)
    val error = Color(0xFFDC2626)
    val info = Color(0xFF1D6FD6)
}

// ---------------------------------------------------------------------------
// Theme-aware semantic surface tokens
// ---------------------------------------------------------------------------
val ZedBgPrimary: Color get() = themed(ZedDarkPalette.bg, ZedLightPalette.bg)
val ZedBgSecondary: Color get() = themed(ZedDarkPalette.surface, ZedLightPalette.surface)
val ZedSurfaceCard: Color get() = themed(ZedDarkPalette.card, ZedLightPalette.card)
val ZedSurfaceElevated: Color get() = themed(ZedDarkPalette.elevated, ZedLightPalette.elevated)
val ZedGlassBorder: Color get() = themed(ZedDarkPalette.border, ZedLightPalette.border)
val ZedGlassBorderStrong: Color get() = themed(ZedDarkPalette.borderStrong, ZedLightPalette.borderStrong)

// Brand semantic tokens (accent resolves to a legible green on light surfaces)
val ZedCyan: Color get() = themed(ZedDarkPalette.accent, ZedLightPalette.accent)
val ZedCyanSoft: Color get() = themed(Color(0xFFC2EB00), Color(0xFF16A34A))
val ZedViolet: Color get() = themed(ZedDarkPalette.accentSecondary, ZedLightPalette.accentSecondary)
val ZedVioletDeep = ZedBrandKellyGreen
val ZedPinkAccent: Color get() = themed(Color(0xFFA8F205), Color(0xFF4D7C0F))
val ZedOnAccent: Color get() = themed(ZedDarkPalette.onAccent, ZedLightPalette.onAccent)
val ZedOnAccentSecondary: Color get() = themed(ZedDarkPalette.onAccentSecondary, ZedLightPalette.onAccentSecondary)

// Status tokens
val ZedSuccess: Color get() = themed(ZedDarkPalette.success, ZedLightPalette.success)
val ZedWarning: Color get() = themed(ZedDarkPalette.warning, ZedLightPalette.warning)
val ZedError: Color get() = themed(ZedDarkPalette.error, ZedLightPalette.error)
val ZedInfo: Color get() = themed(ZedDarkPalette.info, ZedLightPalette.info)

// Typography contrast tokens
val ZedTextPrimary: Color get() = themed(ZedDarkPalette.textPrimary, ZedLightPalette.textPrimary)
val ZedTextSecondary: Color get() = themed(ZedDarkPalette.textSecondary, ZedLightPalette.textSecondary)
val ZedTextMuted: Color get() = themed(ZedDarkPalette.textMuted, ZedLightPalette.textMuted)

// ---------------------------------------------------------------------------
// Reusable brand gradient brushes
// ---------------------------------------------------------------------------
val ZedBrandLinearGradient: Brush
    get() = Brush.linearGradient(colors = listOf(ZedBrandVoltLime, ZedBrandMidGradient, ZedBrandKellyGreen))

val ZedBrandReverseLinearGradient: Brush
    get() = Brush.linearGradient(colors = listOf(ZedBrandKellyGreen, ZedBrandMidGradient, ZedBrandVoltLime))

val ZedGlassCardGradient: Brush
    get() = Brush.verticalGradient(
        colors = if (ZedPaletteState.isDark) {
            listOf(Color(0xFF131A20), Color(0xFF0E1317))
        } else {
            listOf(Color(0xFFFFFFFF), Color(0xFFF8FAF6))
        }
    )

// ---------------------------------------------------------------------------
// Backward-compatible semantic aliases used across ZEDCraft screens
// ---------------------------------------------------------------------------
val ZedDarkBackground: Color get() = ZedBgPrimary
val ZedGlassSurface: Color get() = ZedSurfaceCard
val ZedDarkSurfaceElevated: Color get() = ZedSurfaceElevated
val ZedCardBorder: Color get() = ZedGlassBorder
val ZedCyanPrimary: Color get() = ZedCyan
val ZedPurpleAccent: Color get() = ZedViolet
val ZedEmeraldSuccess: Color get() = ZedSuccess
val ZedAmberWarning: Color get() = ZedWarning
val ZedCoralError: Color get() = ZedError

// Light Mode Palette constants (kept for source compatibility)
val ZedLightBg = ZedLightPalette.bg
val ZedLightSurface = ZedLightPalette.surface
val ZedLightCard = ZedLightPalette.card
val ZedLightElevated = ZedLightPalette.elevated
val ZedLightBorder = ZedLightPalette.border
val ZedLightTextPrimary = ZedLightPalette.textPrimary
val ZedLightTextSecondary = ZedLightPalette.textSecondary
val ZedLightTextMuted = ZedLightPalette.textMuted
val ZedLightPrimary = ZedLightPalette.accent
val ZedLightSecondary = ZedLightPalette.accentSecondary
