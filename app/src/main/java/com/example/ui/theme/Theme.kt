package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val ColorContainerBlue = Color(0xFFE6F0FF)
private val ColorContainerCyan = Color(0xFFE0F7FC)
private val ColorContainerPurple = Color(0xFFEEE9FF)
private val ColorContainerElevated = Color(0xFFEAF0F9)

private val FixoraLightColorScheme = lightColorScheme(
    primary = ElectricBlue,
    onPrimary = PureWhiteInk,
    primaryContainer = ColorContainerBlue,
    onPrimaryContainer = ElectricBlue,
    secondary = NeonCyan,
    onSecondary = PureWhiteInk,
    secondaryContainer = ColorContainerCyan,
    onSecondaryContainer = Color(0xFF006D8A),
    tertiary = PurpleAccent,
    onTertiary = PureWhiteInk,
    tertiaryContainer = ColorContainerPurple,
    onTertiaryContainer = PurpleAccent,
    background = MidnightBlack,
    onBackground = PremiumWhite,
    surface = DeepNavy,
    onSurface = PremiumWhite,
    surfaceVariant = ObsidianSurface,
    onSurfaceVariant = MistText,
    surfaceContainerLowest = PureWhiteInk,
    surfaceContainerLow = Color(0xFFF7FAFF),
    surfaceContainer = DeepNavy,
    surfaceContainerHigh = ColorContainerElevated,
    surfaceContainerHighest = Color(0xFFE0E8F5),
    outline = GlassBorder,
    outlineVariant = HairlineDivider,
    error = CoralAlert,
    onError = PureWhiteInk
)

val FixoraShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(26.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

@Composable
fun FixoraTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = FixoraLightColorScheme,
        typography = FixoraTypography,
        shapes = FixoraShapes,
        content = content
    )
}
