package com.example.ui.theme

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

// Core FIXORA Light Ceramic Palette
// (Semantic token names kept compatible across screens; values now deliver a crisp luxury light aesthetic!)
val MidnightBlack = Color(0xFFF4F7FC)   // Primary clean pearl canvas background
val DeepNavy = Color(0xFFEDF2FA)        // Secondary soft frost surface
val ObsidianSurface = Color(0xFFFFFFFF) // Pure ceramic card surface
val ElevatedGlass = Color(0xFFFFFFFF)   // Elevated crisp white sheet/snackbar
val GlassSurfaceAlpha = Color(0xE8FFFFFF)
val GlassBorder = Color(0xFFD5E1F2)     // Crisp ice-blue hairline border
val GlassBorderBright = Color(0xFF66B2FF)

val ElectricBlue = Color(0xFF1A6BFF)    // Rich flagship cobalt blue
val ElectricBlueSoft = Color(0xFF4D8FFF)
val NeonCyan = Color(0xFF009EC7)        // High-contrast crisp sky cyan (readable on light!)
val CyanGlow = Color(0x2200B4E6)
val PurpleAccent = Color(0xFF6C47FF)    // Royal studio violet
val PurpleGlow = Color(0x206C47FF)

val PremiumWhite = Color(0xFF0B1222)    // Primary deep obsidian ink text on light surfaces
val MistText = Color(0xFF4B5A76)        // Crisp secondary slate text
val SlateMuted = Color(0xFF7B8BA6)      // Subtle placeholder/caption text
val HairlineDivider = Color(0xFFE1E8F4)

val EmeraldSuccess = Color(0xFF09A66F)  // Readable emerald on white
val AmberHighlight = Color(0xFFD98200)  // Readable amber gold on white
val CoralAlert = Color(0xFFE53E63)

// Inverse utility when rendering white text directly over vibrant blue/cyan/violet fills
val PureWhiteInk = Color(0xFFFFFFFF)

// Signature Gradients
val FixoraPrimaryGradient = Brush.linearGradient(
    colors = listOf(ElectricBlue, Color(0xFF00B4E6))
)

val FixoraHeroGlowGradient = Brush.linearGradient(
    colors = listOf(PurpleAccent, ElectricBlue, Color(0xFF00B4E6))
)

val FixoraCardGlassGradient = Brush.verticalGradient(
    colors = listOf(
        Color(0xFFFFFFFF),
        Color(0xFFF6F9FF)
    )
)

val FixoraAmbientBackground = Brush.verticalGradient(
    colors = listOf(
        Color(0xFFFAFCFF),
        Color(0xFFF2F6FD),
        Color(0xFFEDF3FC)
    )
)
