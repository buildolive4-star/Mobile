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

// Urban Company Partner monochrome + crisp royal violet palette
val UcBlack = Color(0xFF111111)
val UcCharcoal = Color(0xFF1F242D)
val UcViolet = Color(0xFF6E42E5)
val UcGreen = Color(0xFF00894D)
val EmeraldPrimary = UcGreen
val EmeraldDark = Color(0xFF006D3D)
val TealAccent = UcViolet
val ElectricBlue = UcBlack
val PurpleAccent = UcViolet
val VibrantOrange = Color(0xFFD97706)
val CoralAlert = Color(0xFFDC2626)
val InkDark = Color(0xFF111111)
val MistText = Color(0xFF52525B)
val SlateMuted = Color(0xFF71717A)
val PureWhite = Color(0xFFFFFFFF)
val CanvasBg = Color(0xFFF5F5F5)
val SoftChipBg = Color(0xFFF1F1F3)
val BorderSoft = Color(0xFFE8E8EA)

private val OutfitFont = FontFamily(Font(R.font.outfit))
private val InterFont = FontFamily(Font(R.font.inter))

private val EngineerTypography = Typography(
    headlineSmall = TextStyle(fontFamily = OutfitFont, fontWeight = FontWeight.Bold, fontSize = 23.sp, letterSpacing = (-0.4).sp, color = InkDark),
    titleLarge = TextStyle(fontFamily = OutfitFont, fontWeight = FontWeight.Bold, fontSize = 19.sp, letterSpacing = (-0.3).sp, color = InkDark),
    titleMedium = TextStyle(fontFamily = OutfitFont, fontWeight = FontWeight.Bold, fontSize = 16.sp, letterSpacing = (-0.2).sp, color = InkDark),
    titleSmall = TextStyle(fontFamily = OutfitFont, fontWeight = FontWeight.SemiBold, fontSize = 14.sp, color = InkDark),
    bodyMedium = TextStyle(fontFamily = InterFont, fontWeight = FontWeight.Normal, fontSize = 13.sp, color = InkDark),
    bodySmall = TextStyle(fontFamily = InterFont, fontWeight = FontWeight.Normal, fontSize = 12.sp, color = MistText),
    labelLarge = TextStyle(fontFamily = InterFont, fontWeight = FontWeight.SemiBold, fontSize = 13.sp, color = InkDark),
    labelMedium = TextStyle(fontFamily = InterFont, fontWeight = FontWeight.Medium, fontSize = 12.sp, color = InkDark),
    labelSmall = TextStyle(fontFamily = InterFont, fontWeight = FontWeight.Medium, fontSize = 11.sp, color = MistText)
)

private val EngineerColorScheme = lightColorScheme(
    primary = UcBlack,
    secondary = UcViolet,
    tertiary = UcGreen,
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
    shape: Shape = RoundedCornerShape(14.dp),
    borderAccent: Color? = null,
    onClick: (() -> Unit)? = null,
    content: @Composable BoxScope.() -> Unit
) {
    val border = BorderStroke(1.dp, borderAccent?.copy(alpha = 0.35f) ?: BorderSoft)
    if (onClick != null) {
        Surface(
            modifier = modifier,
            shape = shape,
            color = PureWhite,
            shadowElevation = 0.dp,
            border = border,
            onClick = onClick
        ) { Box(content = content) }
    } else {
        Surface(
            modifier = modifier,
            shape = shape,
            color = PureWhite,
            shadowElevation = 0.dp,
            border = border
        ) { Box(content = content) }
    }
}
