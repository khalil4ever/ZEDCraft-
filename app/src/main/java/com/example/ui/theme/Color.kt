package com.example.ui.theme

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

/**
 * ZEDCraft 2.1 "NEXORA × CYBER-GLASS" Design Tokens (2026)
 *
 * Inspired directly by the 4 studio reference boards + ZEDCraft's red/emerald YouTube logo:
 * - Obsidian Void surfaces (#060508) with translucent frosted glass cards (#D9100D14)
 *   so the non-intrusive Cyber Theme Backdrop breathes subtly behind the UI.
 * - Electric Crimson Primary (#F41F4E) for high-energy creator CTAs & Nexora hero charts.
 * - Cyber Emerald Secondary (#22E584) for positive growth deltas & live connected badges.
 * - Iridescent Aurora rim gradients & 6 organic mesh-gradient squircle palettes.
 * - Snapshot-backed dynamic tokens so every screen supports both Dark & Light modes seamlessly.
 */
object ZedPaletteState {
    var isDark by mutableStateOf(true)
}

@Suppress("NOTHING_TO_INLINE")
private inline fun themed(dark: Color, light: Color): Color =
    if (ZedPaletteState.isDark) dark else light

// ---------------------------------------------------------------------------
// Fixed brand hex tokens
// ---------------------------------------------------------------------------
val ZedBrandCrimson = Color(0xFFF41F4E)        // Nexora Electric Crimson primary
val ZedBrandCrimsonDeep = Color(0xFFB30D35)    // Deep crimson hero shadow
val ZedBrandCrimsonGlow = Color(0xFFFF3864)    // Luminous crimson highlight
val ZedBrandVoltLime = Color(0xFFD9FF00)       // Kept for compatibility & mesh squircles
val ZedBrandKellyGreen = Color(0xFF007E08)     // Kept for compatibility
val ZedBrandMidGradient = Color(0xFFFF4D6D)
val ZedBrandLegibleGreen = Color(0xFF22E584)   // High-contrast growth emerald
val ZedBrandGlow = ZedBrandCrimsonGlow
val ZedOnPrimaryDark = Color(0xFFFFFFFF)       // Crisp white on Electric Crimson

// Iridescent Aurora Palette (Image 2 luminous glass pill rims)
val ZedAuroraCyan = Color(0xFF67E8F9)
val ZedAuroraViolet = Color(0xFFC084FC)
val ZedAuroraRose = Color(0xFFFB7185)
val ZedAuroraGold = Color(0xFFFDE047)
val ZedAuroraCobalt = Color(0xFF60A5FA)

// ---------------------------------------------------------------------------
// Raw palettes (Dark Nexora Obsidian & Crisp Daylight)
// ---------------------------------------------------------------------------
object ZedDarkPalette {
    val bg = Color(0xFF060508)           // Deep crimson-tinted obsidian void
    val surface = Color(0xE60B090F)      // Translucent header / rail glass
    val card = Color(0xD6110E16)         // Frosted obsidian glass card (backdrop breathes behind)
    val elevated = Color(0xE61A1522)     // Nested pill / input glass
    val border = Color(0xFF2A2133)       // Hairline glass stroke
    val borderStrong = Color(0xFF3E2D4A)
    val textPrimary = Color(0xFFF7F5F9)
    val textSecondary = Color(0xFFB1A8BC)
    val textMuted = Color(0xFF7B7187)
    val accent = ZedBrandCrimson
    val onAccent = Color(0xFFFFFFFF)
    val accentSecondary = ZedBrandLegibleGreen
    val onAccentSecondary = Color(0xFF04140B)
    val success = Color(0xFF22C55E)
    val warning = Color(0xFFF59E0B)
    val error = Color(0xFFFF4D6D)
    val info = Color(0xFF60A5FA)
}

object ZedLightPalette {
    val bg = Color(0xFFF7F4F6)           // Warm alabaster daylight
    val surface = Color(0xF2FFFFFF)
    val card = Color(0xEBFFFFFF)
    val elevated = Color(0xFFF1EBF0)
    val border = Color(0xFFE3D8E0)
    val borderStrong = Color(0xFFCEBCC9)
    val textPrimary = Color(0xFF120C14)
    val textSecondary = Color(0xFF544659)
    val textMuted = Color(0xFF837389)
    val accent = Color(0xFFD9113D)
    val onAccent = Color(0xFFFFFFFF)
    val accentSecondary = Color(0xFF15803D)
    val onAccentSecondary = Color(0xFFFFFFFF)
    val success = Color(0xFF15803D)
    val warning = Color(0xFFB45309)
    val error = Color(0xFFDC2626)
    val info = Color(0xFF2563EB)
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

// Brand semantic tokens
val ZedCyan: Color get() = themed(ZedDarkPalette.accent, ZedLightPalette.accent)
val ZedCyanSoft: Color get() = themed(Color(0xFFFF5C7C), Color(0xFFE11D48))
val ZedViolet: Color get() = themed(ZedDarkPalette.accentSecondary, ZedLightPalette.accentSecondary)
val ZedVioletDeep = ZedBrandCrimsonDeep
val ZedPinkAccent: Color get() = themed(Color(0xFFFF3864), Color(0xFFBE123C))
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
// Reusable Nexora & Aurora gradient brushes
// ---------------------------------------------------------------------------
val ZedBrandLinearGradient: Brush
    get() = Brush.linearGradient(colors = listOf(ZedBrandCrimsonGlow, ZedBrandCrimson, ZedBrandCrimsonDeep))

val ZedBrandReverseLinearGradient: Brush
    get() = Brush.linearGradient(colors = listOf(ZedBrandCrimsonDeep, ZedBrandCrimson, ZedBrandCrimsonGlow))

val ZedAuroraRimGradient: Brush
    get() = Brush.linearGradient(
        colors = listOf(
            ZedAuroraCyan.copy(alpha = 0.85f),
            ZedAuroraViolet.copy(alpha = 0.80f),
            ZedAuroraRose.copy(alpha = 0.90f),
            ZedAuroraGold.copy(alpha = 0.70f)
        )
    )

val ZedGlassCardGradient: Brush
    get() = Brush.verticalGradient(
        colors = if (ZedPaletteState.isDark) {
            listOf(Color(0xDF16111D), Color(0xD40D0A12))
        } else {
            listOf(Color(0xF5FFFFFF), Color(0xEBFAF6F8))
        }
    )

// ---------------------------------------------------------------------------
// Backward-compatible semantic aliases used across all ZEDCraft screens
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

// Light Mode constants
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
