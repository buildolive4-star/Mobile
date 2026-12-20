package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Computer
import androidx.compose.material.icons.rounded.LaptopMac
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.model.LaptopServiceKind
import com.example.model.QuickActionKind
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.PureWhiteInk
import com.example.ui.theme.PurpleAccent
import com.example.ui.theme.SoftPink
import com.example.ui.theme.VibrantOrange
import kotlin.math.cos
import kotlin.math.sin

/**
 * Colorful bespoke procedural 3D hardware illustrations for all 12 laptop repair services.
 */
@Composable
fun LaptopServiceArtwork3D(
    kind: LaptopServiceKind,
    primaryColor: Color,
    secondaryColor: Color,
    modifier: Modifier = Modifier,
    size: Dp = 56.dp
) {
    val infinite = rememberInfiniteTransition(label = "srv_3d_${kind.name}")
    val pulse by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(2200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse"
    )
    val spin by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(4800, easing = androidx.compose.animation.core.LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "spin"
    )

    Box(
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(size * 0.28f))
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        primaryColor.copy(alpha = 0.16f),
                        secondaryColor.copy(alpha = 0.24f)
                    )
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = this.size.width
            val h = this.size.height
            val cx = w / 2f
            val cy = h / 2f

            // Ambient soft glow
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(primaryColor.copy(alpha = 0.35f), Color.Transparent),
                    center = Offset(cx, cy),
                    radius = w * 0.5f
                ),
                radius = w * 0.5f,
                center = Offset(cx, cy)
            )

            when (kind) {
                LaptopServiceKind.SCREEN -> {
                    // Mini 3D open laptop with glowing cracked-to-clean panel
                    drawRoundRect(
                        brush = Brush.linearGradient(listOf(primaryColor, secondaryColor)),
                        topLeft = Offset(w * 0.16f, h * 0.20f),
                        size = Size(w * 0.68f, h * 0.44f),
                        cornerRadius = CornerRadius(w * 0.08f)
                    )
                    drawRoundRect(
                        brush = Brush.linearGradient(listOf(Color(0xFF0F172A), Color(0xFF1E3A8A))),
                        topLeft = Offset(w * 0.21f, h * 0.25f),
                        size = Size(w * 0.58f, h * 0.34f),
                        cornerRadius = CornerRadius(w * 0.04f)
                    )
                    val crack = Path().apply {
                        moveTo(w * 0.35f, h * 0.26f)
                        lineTo(w * 0.48f, h * 0.40f)
                        lineTo(w * 0.62f, h * 0.34f)
                    }
                    drawPath(crack, Color(0xFF7DD3FC).copy(alpha = 0.6f + 0.4f * pulse), style = Stroke(w * 0.03f, cap = StrokeCap.Round))
                    drawRoundRect(
                        color = Color(0xFFE2E8F0),
                        topLeft = Offset(w * 0.09f, h * 0.66f),
                        size = Size(w * 0.82f, h * 0.12f),
                        cornerRadius = CornerRadius(w * 0.05f)
                    )
                }

                LaptopServiceKind.KEYBOARD -> {
                    drawRoundRect(
                        brush = Brush.linearGradient(listOf(Color(0xFF1E293B), Color(0xFF334155))),
                        topLeft = Offset(w * 0.10f, h * 0.28f),
                        size = Size(w * 0.80f, h * 0.46f),
                        cornerRadius = CornerRadius(w * 0.09f)
                    )
                    for (r in 0..2) {
                        for (c in 0..4) {
                            val isLit = (r + c) % 3 == 0
                            drawRoundRect(
                                color = if (isLit) secondaryColor.copy(alpha = 0.65f + 0.35f * pulse) else Color(0xFFE2E8F0),
                                topLeft = Offset(w * (0.17f + c * 0.135f), h * (0.35f + r * 0.11f)),
                                size = Size(w * 0.105f, h * 0.08f),
                                cornerRadius = CornerRadius(w * 0.02f)
                            )
                        }
                    }
                }

                LaptopServiceKind.BATTERY -> {
                    drawRoundRect(
                        brush = Brush.linearGradient(listOf(Color(0xFF1E293B), Color(0xFF334155))),
                        topLeft = Offset(w * 0.16f, h * 0.30f),
                        size = Size(w * 0.62f, h * 0.40f),
                        cornerRadius = CornerRadius(w * 0.08f)
                    )
                    drawRoundRect(
                        color = Color(0xFF475569),
                        topLeft = Offset(w * 0.78f, h * 0.42f),
                        size = Size(w * 0.08f, h * 0.16f),
                        cornerRadius = CornerRadius(w * 0.03f)
                    )
                    val fillW = w * (0.34f + 0.16f * pulse)
                    drawRoundRect(
                        brush = Brush.horizontalGradient(listOf(primaryColor, secondaryColor)),
                        topLeft = Offset(w * 0.22f, h * 0.36f),
                        size = Size(fillW, h * 0.28f),
                        cornerRadius = CornerRadius(w * 0.05f)
                    )
                    val bolt = Path().apply {
                        moveTo(cx + w * 0.02f, h * 0.35f)
                        lineTo(cx - w * 0.08f, h * 0.51f)
                        lineTo(cx + w * 0.01f, h * 0.51f)
                        lineTo(cx - w * 0.03f, h * 0.65f)
                        lineTo(cx + w * 0.09f, h * 0.47f)
                        lineTo(cx, h * 0.47f)
                        close()
                    }
                    drawPath(bolt, Color.White)
                }

                LaptopServiceKind.MOTHERBOARD -> {
                    drawRoundRect(
                        brush = Brush.linearGradient(listOf(Color(0xFF0F766E), Color(0xFF0D9488))),
                        topLeft = Offset(w * 0.16f, h * 0.18f),
                        size = Size(w * 0.68f, h * 0.64f),
                        cornerRadius = CornerRadius(w * 0.10f)
                    )
                    drawRoundRect(
                        brush = Brush.linearGradient(listOf(primaryColor, secondaryColor)),
                        topLeft = Offset(w * 0.34f, h * 0.34f),
                        size = Size(w * 0.32f, h * 0.32f),
                        cornerRadius = CornerRadius(w * 0.06f)
                    )
                    val traceColor = Color(0xFFFDE68A).copy(alpha = 0.85f)
                    drawLine(traceColor, Offset(w * 0.22f, cy), Offset(w * 0.34f, cy), strokeWidth = w * 0.03f)
                    drawLine(traceColor, Offset(w * 0.66f, cy), Offset(w * 0.78f, cy), strokeWidth = w * 0.03f)
                    drawLine(traceColor, Offset(cx, h * 0.24f), Offset(cx, h * 0.34f), strokeWidth = w * 0.03f)
                    drawLine(traceColor, Offset(cx, h * 0.66f), Offset(cx, h * 0.76f), strokeWidth = w * 0.03f)
                }

                LaptopServiceKind.CHARGING_PORT -> {
                    drawRoundRect(
                        brush = Brush.linearGradient(listOf(primaryColor, secondaryColor)),
                        topLeft = Offset(w * 0.30f, h * 0.16f),
                        size = Size(w * 0.40f, h * 0.36f),
                        cornerRadius = CornerRadius(w * 0.08f)
                    )
                    drawRoundRect(
                        color = Color(0xFF1E293B),
                        topLeft = Offset(w * 0.38f, h * 0.52f),
                        size = Size(w * 0.24f, h * 0.16f),
                        cornerRadius = CornerRadius(w * 0.04f)
                    )
                    drawLine(
                        brush = Brush.verticalGradient(listOf(secondaryColor, primaryColor)),
                        start = Offset(cx, h * 0.68f),
                        end = Offset(cx, h * 0.86f),
                        strokeWidth = w * 0.11f,
                        cap = StrokeCap.Round
                    )
                    drawCircle(Color.White.copy(alpha = 0.85f), radius = w * (0.04f + 0.02f * pulse), center = Offset(cx, h * 0.34f))
                }

                LaptopServiceKind.RAM_UPGRADE -> {
                    rotate(degrees = -14f, pivot = Offset(cx, cy)) {
                        drawRoundRect(
                            brush = Brush.linearGradient(listOf(primaryColor, secondaryColor)),
                            topLeft = Offset(w * 0.12f, h * 0.32f),
                            size = Size(w * 0.76f, h * 0.34f),
                            cornerRadius = CornerRadius(w * 0.06f)
                        )
                        for (i in 0..3) {
                            drawRoundRect(
                                color = Color(0xFF0F172A),
                                topLeft = Offset(w * (0.18f + i * 0.17f), h * 0.38f),
                                size = Size(w * 0.13f, h * 0.18f),
                                cornerRadius = CornerRadius(w * 0.02f)
                            )
                        }
                        for (p in 0..7) {
                            drawRect(
                                color = Color(0xFFFBBF24),
                                topLeft = Offset(w * (0.16f + p * 0.09f), h * 0.63f),
                                size = Size(w * 0.055f, h * 0.06f)
                            )
                        }
                    }
                }

                LaptopServiceKind.SSD_UPGRADE -> {
                    rotate(degrees = 12f, pivot = Offset(cx, cy)) {
                        drawRoundRect(
                            brush = Brush.linearGradient(listOf(Color(0xFF0F172A), primaryColor)),
                            topLeft = Offset(w * 0.14f, h * 0.30f),
                            size = Size(w * 0.72f, h * 0.38f),
                            cornerRadius = CornerRadius(w * 0.07f)
                        )
                        drawRoundRect(
                            brush = Brush.horizontalGradient(listOf(secondaryColor, Color.White.copy(alpha = 0.75f))),
                            topLeft = Offset(w * 0.22f, h * 0.38f),
                            size = Size(w * 0.36f, h * 0.12f),
                            cornerRadius = CornerRadius(w * 0.03f)
                        )
                        drawCircle(Color(0xFF22D3EE), radius = w * 0.055f, center = Offset(w * 0.72f, h * 0.49f))
                        drawRect(Color(0xFFF59E0B), topLeft = Offset(w * 0.14f, h * 0.38f), size = Size(w * 0.05f, h * 0.22f))
                    }
                }

                LaptopServiceKind.WINDOWS_INSTALL -> {
                    val gap = w * 0.05f
                    val sq = w * 0.26f
                    val left = cx - sq - gap / 2f
                    val top = cy - sq - gap / 2f
                    drawRoundRect(primaryColor, Offset(left, top), Size(sq, sq), CornerRadius(w * 0.05f))
                    drawRoundRect(secondaryColor, Offset(left + sq + gap, top), Size(sq, sq), CornerRadius(w * 0.05f))
                    drawRoundRect(secondaryColor.copy(alpha = 0.85f), Offset(left, top + sq + gap), Size(sq, sq), CornerRadius(w * 0.05f))
                    drawRoundRect(PurpleAccent, Offset(left + sq + gap, top + sq + gap), Size(sq, sq), CornerRadius(w * 0.05f))
                }

                LaptopServiceKind.CLEANING -> {
                    drawCircle(
                        brush = Brush.radialGradient(listOf(primaryColor.copy(alpha = 0.5f), secondaryColor.copy(alpha = 0.2f))),
                        radius = w * 0.34f,
                        center = Offset(cx, cy)
                    )
                    // Sparkle stars
                    val starOffsets = listOf(Offset(cx - w * 0.14f, cy - h * 0.10f), Offset(cx + w * 0.16f, cy - h * 0.14f), Offset(cx + w * 0.04f, cy + h * 0.16f))
                    starOffsets.forEachIndexed { idx, off ->
                        val r = w * (if (idx == 0) 0.13f else 0.09f) * (0.9f + 0.18f * pulse)
                        drawLine(Color.White, Offset(off.x - r, off.y), Offset(off.x + r, off.y), strokeWidth = w * 0.045f, cap = StrokeCap.Round)
                        drawLine(Color.White, Offset(off.x, off.y - r), Offset(off.x, off.y + r), strokeWidth = w * 0.045f, cap = StrokeCap.Round)
                    }
                }

                LaptopServiceKind.HINGE -> {
                    drawRoundRect(Color(0xFF334155), Offset(w * 0.14f, h * 0.22f), Size(w * 0.26f, h * 0.42f), CornerRadius(w * 0.06f))
                    drawRoundRect(brush = Brush.linearGradient(listOf(primaryColor, secondaryColor)), Offset(w * 0.34f, h * 0.42f), Size(w * 0.52f, h * 0.20f), CornerRadius(w * 0.10f))
                    drawCircle(Color.White, radius = w * 0.08f, center = Offset(w * 0.40f, h * 0.52f))
                    drawCircle(primaryColor, radius = w * 0.04f, center = Offset(w * 0.40f, h * 0.52f))
                }

                LaptopServiceKind.FAN -> {
                    drawCircle(Color(0xFF1E293B), radius = w * 0.36f, center = Offset(cx, cy))
                    rotate(degrees = spin, pivot = Offset(cx, cy)) {
                        for (i in 0..5) {
                            val angle = Math.toRadians((i * 60).toDouble())
                            val bx = cx + (cos(angle) * w * 0.21f).toFloat()
                            val by = cy + (sin(angle) * w * 0.21f).toFloat()
                            drawCircle(
                                color = if (i % 2 == 0) primaryColor else secondaryColor,
                                radius = w * 0.11f,
                                center = Offset(bx, by)
                            )
                        }
                    }
                    drawCircle(Color.White, radius = w * 0.10f, center = Offset(cx, cy))
                }

                LaptopServiceKind.OVERHEATING -> {
                    drawRoundRect(
                        color = Color(0xFF1E293B),
                        topLeft = Offset(cx - w * 0.11f, h * 0.16f),
                        size = Size(w * 0.22f, h * 0.48f),
                        cornerRadius = CornerRadius(w * 0.11f)
                    )
                    drawCircle(primaryColor, radius = w * 0.19f, center = Offset(cx, h * 0.68f))
                    drawLine(
                        brush = Brush.verticalGradient(listOf(secondaryColor, primaryColor)),
                        start = Offset(cx, h * (0.34f - 0.10f * pulse)),
                        end = Offset(cx, h * 0.68f),
                        strokeWidth = w * 0.10f,
                        cap = StrokeCap.Round
                    )
                }
            }
        }
    }
}

@Composable
fun QuickActionIconBadge(
    kind: QuickActionKind,
    startColor: Color,
    endColor: Color,
    modifier: Modifier = Modifier
) {
    val icon: ImageVector = when (kind) {
        QuickActionKind.LAPTOP_REPAIR -> Icons.Rounded.LaptopMac
        QuickActionKind.COMPUTER_REPAIR -> Icons.Rounded.Computer
        QuickActionKind.SOFTWARE_INSTALL -> Icons.Rounded.Bolt
        QuickActionKind.DATA_RECOVERY -> Icons.Rounded.Storage
        QuickActionKind.VIRUS_REMOVAL -> Icons.Rounded.Security
        QuickActionKind.PERFORMANCE_BOOST -> Icons.Rounded.Speed
    }
    Box(
        modifier = modifier
            .size(38.dp)
            .shadow(4.dp, RoundedCornerShape(12.dp), ambientColor = startColor.copy(alpha = 0.3f), spotColor = endColor.copy(alpha = 0.35f))
            .clip(RoundedCornerShape(12.dp))
            .background(Brush.linearGradient(listOf(startColor, endColor))),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = PureWhiteInk,
            modifier = Modifier.size(20.dp)
        )
    }
}

fun quickAccentForService(kind: LaptopServiceKind): Pair<Color, Color> = when (kind) {
    LaptopServiceKind.SCREEN -> ElectricBlue to NeonCyan
    LaptopServiceKind.KEYBOARD -> PurpleAccent to SoftPink
    LaptopServiceKind.BATTERY -> EmeraldSuccess to NeonCyan
    LaptopServiceKind.MOTHERBOARD -> VibrantOrange to PurpleAccent
    LaptopServiceKind.CHARGING_PORT -> ElectricBlue to PurpleAccent
    LaptopServiceKind.RAM_UPGRADE -> PurpleAccent to ElectricBlue
    LaptopServiceKind.SSD_UPGRADE -> NeonCyan to ElectricBlue
    LaptopServiceKind.WINDOWS_INSTALL -> ElectricBlue to NeonCyan
    LaptopServiceKind.CLEANING -> EmeraldSuccess to ElectricBlue
    LaptopServiceKind.HINGE -> SoftPink to VibrantOrange
    LaptopServiceKind.FAN -> NeonCyan to PurpleAccent
    LaptopServiceKind.OVERHEATING -> VibrantOrange to SoftPink
}
