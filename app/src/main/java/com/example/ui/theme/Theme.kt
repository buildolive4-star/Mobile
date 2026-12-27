package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val ContainerBlue = Color(0xFFF1F1F3)
private val ContainerCyan = Color(0xFFE8E8EA)
private val ContainerPurple = Color(0xFFF1F1F3)
private val ContainerElevated = Color(0xFFEFEFF2)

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
    tertiaryContainer = Color(0xFFFEF3C7),
    onTertiaryContainer = VibrantOrange,
    background = MidnightBlack,
    onBackground = PremiumWhite,
    surface = DeepNavy,
    onSurface = PremiumWhite,
    surfaceVariant = ObsidianSurface,
    onSurfaceVariant = MistText,
    surfaceContainerLowest = PureWhiteInk,
    surfaceContainerLow = Color(0xFFFAFAFB),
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
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(16.dp),
    extraLarge = RoundedCornerShape(20.dp)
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
