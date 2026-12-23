package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.PurpleAccent

/**
 * Vibrant, glossy 3D studio background — crisp luminous base with soft multi-color ambient glows
 * (electric blue, royal purple, and warm sunset pink/gold) without continuous CPU redraws.
 */
@Composable
fun FixoraAmbientCanvas(
    modifier: Modifier = Modifier,
    glowIntensity: Float = 1f,
    showParticles: Boolean = false
) {
    Spacer(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFFFFF4FC),
                        Color(0xFFF4ECFF),
                        Color(0xFFEBEBFF),
                        Color(0xFFFFF2F8)
                    )
                )
            )
            .drawWithCache {
                val a = (glowIntensity * 0.22f).coerceIn(0f, 0.30f)
                val violetCenter = Offset(size.width * 0.88f, size.height * 0.06f)
                val violetRadius = size.width * 0.95f
                val violetBrush = Brush.radialGradient(
                    colors = listOf(Color(0xFF9333EA).copy(alpha = a), Color(0xFF6366F1).copy(alpha = a * 0.48f), Color.Transparent),
                    center = violetCenter,
                    radius = violetRadius
                )
                val pinkCenter = Offset(size.width * 0.08f, size.height * 0.28f)
                val pinkRadius = size.width * 0.80f
                val pinkBrush = Brush.radialGradient(
                    colors = listOf(Color(0xFFEC4899).copy(alpha = a * 0.82f), Color(0xFFF59E0B).copy(alpha = a * 0.34f), Color.Transparent),
                    center = pinkCenter,
                    radius = pinkRadius
                )
                val goldCenter = Offset(size.width * 0.85f, size.height * 0.86f)
                val goldRadius = size.width * 0.84f
                val goldBrush = Brush.radialGradient(
                    colors = listOf(Color(0xFFF59E0B).copy(alpha = a * 0.55f), Color(0xFFEC4899).copy(alpha = a * 0.42f), Color.Transparent),
                    center = goldCenter,
                    radius = goldRadius
                )
                val cyanCenter = Offset(size.width * 0.16f, size.height * 0.78f)
                val cyanRadius = size.width * 0.76f
                val cyanBrush = Brush.radialGradient(
                    colors = listOf(Color(0xFF06B6D4).copy(alpha = a * 0.58f), Color(0xFF7C3AED).copy(alpha = a * 0.30f), Color.Transparent),
                    center = cyanCenter,
                    radius = cyanRadius
                )
                onDrawBehind {
                    drawCircle(brush = violetBrush, radius = violetRadius, center = violetCenter)
                    drawCircle(brush = pinkBrush, radius = pinkRadius, center = pinkCenter)
                    drawCircle(brush = goldBrush, radius = goldRadius, center = goldCenter)
                    drawCircle(brush = cyanBrush, radius = cyanRadius, center = cyanCenter)
                }
            }
    )
}

/**
 * Crisp tactile click modifier: subtle spring compression, Material ripple, and real Android haptic tick.
 */
fun Modifier.tactileClickable(
    rippleColor: Color = ElectricBlue.copy(alpha = 0.14f),
    scaleDown: Float = 0.96f,
    enableTilt: Boolean = false,
    strongHaptic: Boolean = false,
    onClick: () -> Unit
): Modifier = composed {
    val haptic = LocalHapticFeedback.current
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) scaleDown else 1f,
        animationSpec = spring(dampingRatio = 0.65f, stiffness = 550f),
        label = "tactile_scale"
    )
    this
        .graphicsLayer {
            scaleX = scale
            scaleY = scale
        }
        .clickable(
            interactionSource = interactionSource,
            indication = androidx.compose.material3.ripple(color = rippleColor),
            onClick = {
                haptic.performHapticFeedback(
                    if (strongHaptic) HapticFeedbackType.LongPress else HapticFeedbackType.TextHandleMove
                )
                onClick()
            }
        )
}

/**
 * Glossy 3D elevated studio card with crisp highlight rim and smooth spring press feedback.
 */
@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(20.dp),
    borderColor: Color = Color(0xFFE3E4F6),
    borderWidth: Dp = 1.dp,
    highlightAccent: Color? = null,
    bevelDepthDp: Dp = 0.dp,
    onClick: (() -> Unit)? = null,
    content: @Composable BoxScope.() -> Unit
) {
    val accent = highlightAccent ?: ElectricBlue
    val haptic = LocalHapticFeedback.current
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (onClick != null && pressed) 0.97f else 1f,
        animationSpec = spring(dampingRatio = 0.66f, stiffness = 550f),
        label = "card_press"
    )

    val clickMod = if (onClick != null) {
        Modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clickable(
                interactionSource = interactionSource,
                indication = androidx.compose.material3.ripple(color = accent.copy(alpha = 0.14f)),
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onClick()
                }
            )
    } else Modifier

    Surface(
        modifier = modifier.then(clickMod),
        shape = shape,
        color = Color(0xFAFFFFFF),
        shadowElevation = if (onClick != null && pressed) 2.dp else 6.dp,
        border = BorderStroke(
            width = if (highlightAccent != null) 1.2.dp else borderWidth,
            brush = if (highlightAccent != null) {
                Brush.linearGradient(
                    listOf(
                        highlightAccent.copy(alpha = 0.42f),
                        Color(0xFFFFFFFF),
                        PurpleAccent.copy(alpha = 0.22f)
                    )
                )
            } else {
                Brush.linearGradient(
                    listOf(Color.White, borderColor, Color(0xFFDCDCF2))
                )
            }
        )
    ) {
        Box(content = content)
    }
}

fun Modifier.ambient3DFloat(phaseOffset: Float = 0f, amplitudeDp: Float = 3.5f): Modifier = this

@Composable
fun ScanningLaserOverlay(
    modifier: Modifier = Modifier,
    color: Color = ElectricBlue,
    durationMs: Int = 2400
) {
    val infinite = rememberInfiniteTransition(label = "laser_scan")
    val progress by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMs, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "scan_y"
    )

    Canvas(modifier = modifier.fillMaxSize()) {
        val y = size.height * (0.10f + 0.80f * progress)
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(Color.Transparent, color.copy(alpha = 0.18f), Color.Transparent),
                startY = y - 40f,
                endY = y + 40f
            ),
            topLeft = Offset(0f, y - 40f),
            size = Size(size.width, 80f)
        )
        drawLine(
            brush = Brush.horizontalGradient(
                colors = listOf(Color.Transparent, color, Color.White, color, Color.Transparent)
            ),
            start = Offset(0f, y),
            end = Offset(size.width, y),
            strokeWidth = 2.5f
        )
    }
}

@Composable
fun ShimmerSkeletonBar(
    modifier: Modifier = Modifier,
    height: Dp = 14.dp,
    shape: Shape = RoundedCornerShape(8.dp)
) {
    val infinite = rememberInfiniteTransition(label = "shimmer")
    val shift by infinite.animateFloat(
        initialValue = -1f,
        targetValue = 2f,
        animationSpec = infiniteRepeatable(
            animation = tween(1400, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "shift"
    )
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .clip(shape)
            .background(
                brush = Brush.linearGradient(
                    colors = listOf(Color(0xFFEEF1F7), Color(0xFFF8F9FC), Color(0xFFEEF1F7)),
                    start = Offset(shift * 400f, 0f),
                    end = Offset((shift + 0.6f) * 400f, 0f)
                )
            )
    )
}

fun Modifier.pressBounce(): Modifier = composed {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.96f else 1f,
        animationSpec = spring(dampingRatio = 0.65f, stiffness = 550f),
        label = "press_bounce"
    )
    this.graphicsLayer {
        scaleX = scale
        scaleY = scale
    }
}

/**
 * Intentionally clean no-op so glossy white diagonal stripes no longer clutter text or icons.
 */
@Composable
fun GlassSheenOverlay(
    modifier: Modifier = Modifier,
    sheenColor: Color = Color.White,
    alpha: Float = 0f,
    durationMs: Int = 4600
) {
    // Removed noisy diagonal stripe overlays for crisp, luxury clarity and 120fps scrolling.
}

@Composable
fun PulsingStatusDot(
    color: Color,
    modifier: Modifier = Modifier,
    sizeDp: Dp = 10.dp
) {
    val infinite = rememberInfiniteTransition(label = "pulse_dot")
    val ringScale by infinite.animateFloat(
        initialValue = 1f,
        targetValue = 1.9f,
        animationSpec = infiniteRepeatable(
            animation = tween(1500, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "ring_scale"
    )
    val ringAlpha by infinite.animateFloat(
        initialValue = 0.5f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(1500, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "ring_alpha"
    )

    Canvas(modifier = modifier.height(sizeDp)) {
        val center = Offset(size.width / 2f, size.height / 2f)
        val baseR = sizeDp.toPx() / 2f
        drawCircle(color = color.copy(alpha = ringAlpha), radius = baseR * ringScale, center = center)
        drawCircle(color = color, radius = baseR * 0.72f, center = center)
    }
}
