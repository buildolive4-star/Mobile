package com.example.ui.theme

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

// FIXORA Laptop Repair — Vibrant Light Theme Palette
val MidnightBlack = Color(0xFFF7F6FC)   // Soft White-Lavender Primary Canvas
val DeepNavy = Color(0xFFEFECFA)        // Light Lavender Secondary Surface
val ObsidianSurface = Color(0xFFFFFFFF) // Pure Crisp White Card
val ElevatedGlass = Color(0xFFFFFFFF)   // Elevated Glass Sheet / Snackbar
val GlassSurfaceAlpha = Color(0xF0FFFFFF)
val GlassBorder = Color(0xFFE3DFF5)     // Crisp Lavender-Tinted Border
val GlassBorderBright = Color(0xFF93C5FD)

val ElectricBlue = Color(0xFF2563EB)    // Electric Blue
val ElectricBlueSoft = Color(0xFF60A5FA)
val NeonCyan = Color(0xFF00A8CC)        // Vivid Cyan (high contrast on light)
val CyanGlow = Color(0x2200B4D8)
val PurpleAccent = Color(0xFF7C3AED)    // Royal Purple
val PurpleGlow = Color(0x227C3AED)
val VibrantOrange = Color(0xFFFF6B2B)   // Vibrant Orange
val SoftPink = Color(0xFFEC4899)        // Soft Pink / Magenta

val PremiumWhite = Color(0xFF0F172A)    // Deep Obsidian Ink text
val MistText = Color(0xFF475569)        // Crisp Secondary Slate text
val SlateMuted = Color(0xFF7C8AA5)      // Subtle caption text
val HairlineDivider = Color(0xFFE9E6F7)

val EmeraldSuccess = Color(0xFF059669)
val AmberHighlight = Color(0xFFEA8A00)
val CoralAlert = Color(0xFFE11D48)
val PureWhiteInk = Color(0xFFFFFFFF)

// Signature Colorful Gradients
val FixoraPrimaryGradient = Brush.linearGradient(
    colors = listOf(ElectricBlue, PurpleAccent)
)

val FixoraHeroGlowGradient = Brush.linearGradient(
    colors = listOf(ElectricBlue, PurpleAccent, NeonCyan)
)

val FixoraWarmGradient = Brush.linearGradient(
    colors = listOf(VibrantOrange, SoftPink)
)

val FixoraCoolGradient = Brush.linearGradient(
    colors = listOf(ElectricBlue, NeonCyan)
)

val FixoraCardGlassGradient = Brush.verticalGradient(
    colors = listOf(
        Color(0xFFFFFFFF),
        Color(0xFFF9F8FE)
    )
)

val FixoraAmbientBackground = Brush.verticalGradient(
    colors = listOf(
        Color(0xFFFCFBFF),
        Color(0xFFF6F4FD),
        Color(0xFFEEEBFA)
    )
)
