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
 * Clean, airy studio background — zero visual noise, zero continuous CPU redraws.
 * Crisp white-to-lavender base with one whisper-soft top ambient glow.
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
                        Color(0xFFFFFFFF),
                        Color(0xFFF7F8FC),
                        Color(0xFFF3F4FA)
                    )
                )
            )
            .drawWithCache {
                val a = (glowIntensity * 0.09f).coerceIn(0f, 0.14f)
                val glowCenter = Offset(size.width * 0.85f, size.height * 0.06f)
                val glowRadius = size.width * 0.9f
                val glowBrush = Brush.radialGradient(
                    colors = listOf(ElectricBlue.copy(alpha = a), PurpleAccent.copy(alpha = a * 0.45f), Color.Transparent),
                    center = glowCenter,
                    radius = glowRadius
                )
                onDrawBehind {
                    drawCircle(brush = glowBrush, radius = glowRadius, center = glowCenter)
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
 * Clean, single-layer Apple/Urban-Company style elevated card.
 * Zero nested shadow boxes, zero heavy bevel lips, locked 120fps scrolling.
 */
@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(20.dp),
    borderColor: Color = Color(0xFFE8EAF2),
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
        targetValue = if (onClick != null && pressed) 0.975f else 1f,
        animationSpec = spring(dampingRatio = 0.68f, stiffness = 550f),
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
                indication = androidx.compose.material3.ripple(color = accent.copy(alpha = 0.12f)),
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onClick()
                }
            )
    } else Modifier

    Surface(
        modifier = modifier.then(clickMod),
        shape = shape,
        color = Color.White,
        shadowElevation = if (onClick != null && pressed) 1.dp else 2.dp,
        border = BorderStroke(
            width = borderWidth,
            color = if (highlightAccent != null) highlightAccent.copy(alpha = 0.18f) else borderColor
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
