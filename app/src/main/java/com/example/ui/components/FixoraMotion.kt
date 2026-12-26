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
import androidx.compose.foundation.Image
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.theme.ElectricBlue

/**
 * Clean, lightweight ambient backdrop with a soft frosted veil so foreground
 * typography, cards, and imagery stay crisp, calm, and high-contrast.
 */
@Composable
fun FixoraAmbientCanvas(
    modifier: Modifier = Modifier,
    glowIntensity: Float = 1f,
    showParticles: Boolean = false
) {
    Box(modifier = modifier.fillMaxSize()) {
        Image(
            painter = painterResource(R.drawable.bg_aru_main),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        Spacer(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color(0xC2FFFFFF),
                            Color(0xB8F8F7FC),
                            Color(0xB2F4F2FA),
                            Color(0xC8FFFFFF)
                        )
                    )
                )
        )
    }
}

/**
 * Crisp tactile click modifier: subtle press compression, Material ripple, and haptic tick.
 */
fun Modifier.tactileClickable(
    rippleColor: Color = ElectricBlue.copy(alpha = 0.12f),
    scaleDown: Float = 0.97f,
    enableTilt: Boolean = false,
    strongHaptic: Boolean = false,
    onClick: () -> Unit
): Modifier = composed {
    val haptic = LocalHapticFeedback.current
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) scaleDown else 1f,
        animationSpec = spring(dampingRatio = 0.72f, stiffness = 620f),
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
 * Clean, flat, compact frosted-glass card with a crisp 1dp border and gentle shadow.
 * Zero heavy bottom extrusion lips for a smooth, modern, professional feel.
 */
@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(16.dp),
    borderColor: Color = Color(0xFFE6E4F0),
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
        targetValue = if (onClick != null && pressed) 0.985f else 1f,
        animationSpec = spring(dampingRatio = 0.75f, stiffness = 650f),
        label = "card_press"
    )

    val clickMod = if (onClick != null) {
        Modifier.clickable(
            interactionSource = interactionSource,
            indication = androidx.compose.material3.ripple(color = accent.copy(alpha = 0.12f)),
            onClick = {
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onClick()
            }
        )
    } else Modifier

    Surface(
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .then(clickMod),
        shape = shape,
        color = Color(0xF5FFFFFF),
        shadowElevation = if (onClick != null) 2.dp else 1.dp,
        border = BorderStroke(
            width = if (highlightAccent != null) 1.2.dp else borderWidth,
            color = if (highlightAccent != null) highlightAccent.copy(alpha = 0.36f) else borderColor
        )
    ) {
        Box(content = content)
    }
}

/**
 * Clean no-op so buttons and badges stay crisp, matte-clean, and ultra-smooth at 120fps.
 */
fun Modifier.glossyShineSweep(
    durationMs: Int = 3600,
    maxAlpha: Float = 0f
): Modifier = this

fun Modifier.ambient3DFloat(phaseOffset: Float = 0f, amplitudeDp: Float = 0f): Modifier = this

@Composable
fun ScanningLaserOverlay(
    modifier: Modifier = Modifier,
    color: Color = ElectricBlue,
    durationMs: Int = 2400
) {
    // Kept as a no-op stub for clean minimal visuals.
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
                    colors = listOf(Color(0xFFEEF0F5), Color(0xFFF7F8FB), Color(0xFFEEF0F5)),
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
        targetValue = if (pressed) 0.97f else 1f,
        animationSpec = spring(dampingRatio = 0.72f, stiffness = 620f),
        label = "press_bounce"
    )
    this.graphicsLayer {
        scaleX = scale
        scaleY = scale
    }
}

@Composable
fun GlassSheenOverlay(
    modifier: Modifier = Modifier,
    sheenColor: Color = Color.White,
    alpha: Float = 0f,
    durationMs: Int = 4600
) {
    // Intentionally empty for crisp, distraction-free UI.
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
        targetValue = 1.85f,
        animationSpec = infiniteRepeatable(
            animation = tween(1600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "ring_scale"
    )
    val ringAlpha by infinite.animateFloat(
        initialValue = 0.45f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(1600, easing = FastOutSlowInEasing),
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
