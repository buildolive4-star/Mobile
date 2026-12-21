package com.example.admin.theme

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
import com.example.admin.R

val ElectricBlue = Color(0xFF2563EB)
val PurpleAccent = Color(0xFF7C3AED)
val EmeraldSuccess = Color(0xFF059669)
val VibrantOrange = Color(0xFFFF6B2B)
val CoralAlert = Color(0xFFE11D48)
val InkDark = Color(0xFF0F172A)
val MistText = Color(0xFF475569)
val SlateMuted = Color(0xFF7C8AA5)
val PureWhite = Color(0xFFFFFFFF)
val CanvasBg = Color(0xFFF7F8FC)

private val OutfitFont = FontFamily(Font(R.font.outfit))
private val InterFont = FontFamily(Font(R.font.inter))

private val AdminTypography = Typography(
    headlineSmall = TextStyle(fontFamily = OutfitFont, fontWeight = FontWeight.Bold, fontSize = 22.sp, color = InkDark),
    titleMedium = TextStyle(fontFamily = OutfitFont, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = InkDark),
    titleSmall = TextStyle(fontFamily = OutfitFont, fontWeight = FontWeight.SemiBold, fontSize = 14.sp, color = InkDark),
    bodySmall = TextStyle(fontFamily = InterFont, fontWeight = FontWeight.Normal, fontSize = 12.sp, color = MistText),
    labelLarge = TextStyle(fontFamily = InterFont, fontWeight = FontWeight.SemiBold, fontSize = 13.sp, color = InkDark),
    labelMedium = TextStyle(fontFamily = InterFont, fontWeight = FontWeight.Medium, fontSize = 12.sp, color = InkDark),
    labelSmall = TextStyle(fontFamily = InterFont, fontWeight = FontWeight.Medium, fontSize = 11.sp, color = MistText)
)

private val AdminColorScheme = lightColorScheme(
    primary = ElectricBlue,
    secondary = PurpleAccent,
    background = CanvasBg,
    surface = PureWhite,
    onPrimary = PureWhite,
    onBackground = InkDark,
    onSurface = InkDark
)

@Composable
fun AruAdminTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = AdminColorScheme,
        typography = AdminTypography,
        content = content
    )
}

@Composable
fun AdminCard(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(20.dp),
    borderAccent: Color? = null,
    onClick: (() -> Unit)? = null,
    content: @Composable BoxScope.() -> Unit
) {
    val border = BorderStroke(1.dp, borderAccent?.copy(alpha = 0.22f) ?: Color(0xFFE8EAF2))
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
