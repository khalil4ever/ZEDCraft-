package com.example.ui.theme

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

/**
 * ZEDCraft Production Studio Color System:
 * - Signature Brand Primary: Electric Volt Lime (#D9FF00)
 * - Signature Brand Secondary: Deep Kelly Forest Green (#007E08)
 * - Refined Obsidian Carbon dark surfaces for crisp, data-first creator studio readability
 * - Clean Studio Daylight light surfaces for full Light Mode parity
 */

// Core Brand Hex Tokens
val ZedBrandVoltLime = Color(0xFFD9FF00)       // Primary (#D9FF00)
val ZedBrandKellyGreen = Color(0xFF007E08)     // Secondary (#007E08)
val ZedBrandMidGradient = Color(0xFF7ED903)    // Midpoint of #007E08 -> #D9FF00 gradient
val ZedBrandLegibleGreen = Color(0xFF34D358)   // High-contrast vivid emerald for dark surfaces

// Dark Mode Surfaces (Obsidian Creator Studio — crisp, high-contrast, modern)
val ZedBgPrimary = Color(0xFF070B0E)           // Deep obsidian canvas
val ZedBgSecondary = Color(0xFF0D1318)         // Header / nav surface
val ZedSurfaceCard = Color(0xFF121A21)         // Elevated studio card
val ZedSurfaceElevated = Color(0xFF19242E)     // Interactive chip / nested surface
val ZedGlassBorder = Color(0xFF243340)         // Subtle 1dp hairline border

// Brand Semantic Tokens
val ZedCyan = ZedBrandVoltLime                 // Primary accent (#D9FF00)
val ZedCyanSoft = Color(0xFFC2EB00)            // Primary soft
val ZedViolet = ZedBrandLegibleGreen           // Secondary vivid emerald
val ZedVioletDeep = ZedBrandKellyGreen         // Secondary deep (#007E08)
val ZedPinkAccent = Color(0xFFA8F205)          // Accent highlight

// Status Tokens (crisp creator analytics semantic colors)
val ZedSuccess = Color(0xFF22C55E)             // High score / healthy / positive
val ZedWarning = Color(0xFFF59E0B)             // Medium score / caution
val ZedError = Color(0xFFEF4444)               // Low score / error / alert
val ZedBrandGlow = Color(0xFFD9FF00)           // Signature glow

// Dark Typography Contrast Tokens
val ZedTextPrimary = Color(0xFFF4F7FA)         // Crisp studio white
val ZedTextSecondary = Color(0xFF9BA8B8)       // Balanced cool slate
val ZedTextMuted = Color(0xFF6B7B8C)           // Muted metadata / timestamps
val ZedOnPrimaryDark = Color(0xFF061407)       // Deep ink on #D9FF00 buttons

// Reusable Brand Gradient Brushes
val ZedBrandLinearGradient: Brush = Brush.linearGradient(
    colors = listOf(ZedBrandVoltLime, ZedBrandMidGradient, ZedBrandKellyGreen)
)

val ZedBrandReverseLinearGradient: Brush = Brush.linearGradient(
    colors = listOf(ZedBrandKellyGreen, ZedBrandMidGradient, ZedBrandVoltLime)
)

val ZedGlassCardGradient: Brush = Brush.verticalGradient(
    colors = listOf(
        Color(0xFF162029),
        Color(0xFF10171E)
    )
)

// Backward-compatible semantic aliases used across ZEDCraft screens
val ZedDarkBackground = ZedBgPrimary
val ZedGlassSurface = ZedSurfaceCard
val ZedDarkSurfaceElevated = ZedSurfaceElevated
val ZedCardBorder = ZedGlassBorder
val ZedCyanPrimary = ZedBrandVoltLime
val ZedPurpleAccent = ZedBrandLegibleGreen
val ZedEmeraldSuccess = ZedSuccess
val ZedAmberWarning = ZedWarning
val ZedCoralError = ZedError

// Light Mode Palette (Crisp Studio Daylight)
val ZedLightBg = Color(0xFFF4F7F5)
val ZedLightSurface = Color(0xFFFFFFFF)
val ZedLightCard = Color(0xFFFFFFFF)
val ZedLightElevated = Color(0xFFEBF2EC)
val ZedLightBorder = Color(0xFFD5E2D7)
val ZedLightTextPrimary = Color(0xFF0B1A0D)
val ZedLightTextSecondary = Color(0xFF425946)
val ZedLightTextMuted = Color(0xFF6B806E)
val ZedLightPrimary = Color(0xFF007E08)
val ZedLightSecondary = Color(0xFF16A34A)
