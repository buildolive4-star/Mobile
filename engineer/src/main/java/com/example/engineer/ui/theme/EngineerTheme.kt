package com.example.engineer.ui.theme

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.engineer.R

val EmeraldPrimary = Color(0xFF059669)
val EmeraldDark = Color(0xFF047857)
val TealAccent = Color(0xFF0D9488)
val ElectricBlue = Color(0xFF2563EB)
val PurpleAccent = Color(0xFF7C3AED)
val VibrantOrange = Color(0xFFEA580C)
val CoralAlert = Color(0xFFE11D48)
val InkDark = Color(0xFF0F172A)
val MistText = Color(0xFF475569)
val SlateMuted = Color(0xFF64748B)
val PureWhite = Color(0xFFFFFFFF)
val CanvasBg = Color(0xFFF4F6FB)
val BorderSoft = Color(0xFFE2E8F0)

private val OutfitFont = FontFamily(Font(R.font.outfit))
private val InterFont = FontFamily(Font(R.font.inter))

private val EngineerTypography = Typography(
    headlineSmall = TextStyle(fontFamily = OutfitFont, fontWeight = FontWeight.Bold, fontSize = 22.sp, color = InkDark),
    titleLarge = TextStyle(fontFamily = OutfitFont, fontWeight = FontWeight.Bold, fontSize = 19.sp, color = InkDark),
    titleMedium = TextStyle(fontFamily = OutfitFont, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = InkDark),
    titleSmall = TextStyle(fontFamily = OutfitFont, fontWeight = FontWeight.SemiBold, fontSize = 14.sp, color = InkDark),
    bodyMedium = TextStyle(fontFamily = InterFont, fontWeight = FontWeight.Normal, fontSize = 13.sp, color = InkDark),
    bodySmall = TextStyle(fontFamily = InterFont, fontWeight = FontWeight.Normal, fontSize = 12.sp, color = MistText),
    labelLarge = TextStyle(fontFamily = InterFont, fontWeight = FontWeight.SemiBold, fontSize = 13.sp, color = InkDark),
    labelMedium = TextStyle(fontFamily = InterFont, fontWeight = FontWeight.Medium, fontSize = 12.sp, color = InkDark),
    labelSmall = TextStyle(fontFamily = InterFont, fontWeight = FontWeight.Medium, fontSize = 11.sp, color = MistText)
)

private val EngineerColorScheme = lightColorScheme(
    primary = EmeraldPrimary,
    secondary = ElectricBlue,
    tertiary = TealAccent,
    background = CanvasBg,
    surface = PureWhite,
    onPrimary = PureWhite,
    onSecondary = PureWhite,
    onBackground = InkDark,
    onSurface = InkDark
)

@Composable
fun AruEngineerTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = EngineerColorScheme,
        typography = EngineerTypography,
        content = content
    )
}

@Composable
fun EngineerCard(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(20.dp),
    borderAccent: Color? = null,
    onClick: (() -> Unit)? = null,
    content: @Composable BoxScope.() -> Unit
) {
    val border = BorderStroke(1.dp, borderAccent?.copy(alpha = 0.24f) ?: BorderSoft)
    if (onClick != null) {
        Surface(
            modifier = modifier,
            shape = shape,
            color = PureWhite,
            shadowElevation = 2.dp,
            border = border,
            onClick = onClick
        ) { Box(content = content) }
    } else {
        Surface(
            modifier = modifier,
            shape = shape,
            color = PureWhite,
            shadowElevation = 2.dp,
            border = border
        ) { Box(content = content) }
    }
}
