package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val ContainerBlue = Color(0xFFE8F0FE)
private val ContainerCyan = Color(0xFFE0F7FC)
private val ContainerPurple = Color(0xFFF1ECFF)
private val ContainerElevated = Color(0xFFEDEAF8)

private val FixoraLightColorScheme = lightColorScheme(
    primary = ElectricBlue,
    onPrimary = PureWhiteInk,
    primaryContainer = ContainerBlue,
    onPrimaryContainer = ElectricBlue,
    secondary = PurpleAccent,
    onSecondary = PureWhiteInk,
    secondaryContainer = ContainerPurple,
    onSecondaryContainer = PurpleAccent,
    tertiary = VibrantOrange,
    onTertiary = PureWhiteInk,
    tertiaryContainer = Color(0xFFFFEFE6),
    onTertiaryContainer = VibrantOrange,
    background = MidnightBlack,
    onBackground = PremiumWhite,
    surface = DeepNavy,
    onSurface = PremiumWhite,
    surfaceVariant = ObsidianSurface,
    onSurfaceVariant = MistText,
    surfaceContainerLowest = PureWhiteInk,
    surfaceContainerLow = Color(0xFFFAF9FE),
    surfaceContainer = DeepNavy,
    surfaceContainerHigh = ContainerElevated,
    surfaceContainerHighest = ContainerCyan,
    outline = GlassBorder,
    outlineVariant = HairlineDivider,
    error = CoralAlert,
    onError = PureWhiteInk
)

val FixoraShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(30.dp)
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
