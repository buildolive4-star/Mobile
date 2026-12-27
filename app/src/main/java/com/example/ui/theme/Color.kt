package com.example.ui.theme

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

// ARU Laptop & Mobile Solution — Urban Company Clean Monochrome Theme
val MidnightBlack = Color(0xFFF5F5F5)   // Clean Neutral Off-White Canvas
val DeepNavy = Color(0xFFF1F1F3)        // Soft Neutral Muted Surface
val ObsidianSurface = Color(0xFFFFFFFF) // Flat Crisp White Card
val ElevatedGlass = Color(0xFFFFFFFF)   // Elevated Sheet / Snackbar
val GlassSurfaceAlpha = Color(0xFFFFFFFF)
val GlassBorder = Color(0xFFE8E8EA)     // Hairline Card Border
val GlassBorderBright = Color(0xFFD4D4D8)

val ElectricBlue = Color(0xFF111111)    // Matte Jet-Black Primary Ink & CTA
val ElectricBlueSoft = Color(0xFF3F3F46)
val NeonCyan = Color(0xFF00894D)        // Status Emerald Accent
val CyanGlow = Color(0x1800894D)
val PurpleAccent = Color(0xFF111111)    // Clean Monochrome Secondary
val PurpleGlow = Color(0x14111111)
val VibrantOrange = Color(0xFFD97706)   // Subtle Amber Warning/Rating
val SoftPink = Color(0xFF6E42E5)        // Royal Violet Subtle Accent

val PremiumWhite = Color(0xFF111111)    // Sharp Jet-Black Primary Text
val MistText = Color(0xFF52525B)        // Neutral Secondary Text
val SlateMuted = Color(0xFF71717A)      // Muted Caption Text
val HairlineDivider = Color(0xFFE8E8EA)

val EmeraldSuccess = Color(0xFF00894D)
val AmberHighlight = Color(0xFFD97706)
val CoralAlert = Color(0xFFDC2626)
val PureWhiteInk = Color(0xFFFFFFFF)

// Clean Matte Urban Company Gradients
val FixoraPrimaryGradient = Brush.linearGradient(
    colors = listOf(Color(0xFF111111), Color(0xFF1F242D))
)

val FixoraHeroGlowGradient = Brush.linearGradient(
    colors = listOf(Color(0xFF111111), Color(0xFF27272A))
)

val FixoraWarmGradient = Brush.linearGradient(
    colors = listOf(Color(0xFF18181B), Color(0xFF27272A))
)

val FixoraCoolGradient = Brush.linearGradient(
    colors = listOf(Color(0xFF111111), Color(0xFF1F242D))
)

val FixoraCardGlassGradient = Brush.verticalGradient(
    colors = listOf(
        Color(0xFFFFFFFF),
        Color(0xFFFFFFFF)
    )
)

val FixoraAmbientBackground = Brush.verticalGradient(
    colors = listOf(
        Color(0xFFF5F5F5),
        Color(0xFFF5F5F5)
    )
)
