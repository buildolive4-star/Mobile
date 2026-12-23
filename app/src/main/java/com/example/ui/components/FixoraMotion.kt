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
import androidx.compose.foundation.Image
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.PurpleAccent

/**
 * Vibrant, glossy 3D studio background backed by the new ARU studio artwork with a
 * subtle frosted veil so cards, 3D models, and headings shine cleanly with high contrast.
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
                            Color(0x6EFFFFFF),
                            Color(0x52FFF5FC),
                            Color(0x46F4EEFF),
                            Color(0x58FFFFFF)
                        )
                    )
                )
        )
    }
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
 * Tactile 3D raised frosted-glass card with a solid bottom extrusion lip,
 * specular top bevel highlight, glossy diagonal shine, and physical press-down feedback.
 */
@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(22.dp),
    borderColor: Color = Color(0xFFD8D7F8),
    borderWidth: Dp = 1.4.dp,
    highlightAccent: Color? = null,
    bevelDepthDp: Dp = 5.dp,
    onClick: (() -> Unit)? = null,
    content: @Composable BoxScope.() -> Unit
) {
    val accent = highlightAccent ?: PurpleAccent
    val haptic = LocalHapticFeedback.current
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val depth = if (bevelDepthDp > 0.dp) bevelDepthDp else 4.dp
    val pressOffsetPx = androidx.compose.ui.platform.LocalDensity.current.run {
        (if (onClick != null && pressed) depth * 0.72f else 0.dp).toPx()
    }
    val animOffsetY by animateFloatAsState(
        targetValue = pressOffsetPx,
        animationSpec = spring(dampingRatio = 0.62f, stiffness = 620f),
        label = "card_3d_press_y"
    )
    val scale by animateFloatAsState(
        targetValue = if (onClick != null && pressed) 0.985f else 1f,
        animationSpec = spring(dampingRatio = 0.66f, stiffness = 580f),
        label = "card_press"
    )

    val lipColor = if (highlightAccent != null) {
        highlightAccent.copy(alpha = 0.42f)
    } else {
        Color(0xFF7C6BB8).copy(alpha = 0.34f)
    }

    val clickMod = if (onClick != null) {
        Modifier.clickable(
            interactionSource = interactionSource,
            indication = androidx.compose.material3.ripple(color = accent.copy(alpha = 0.16f)),
            onClick = {
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onClick()
            }
        )
    } else Modifier

    Box(
        modifier = modifier.graphicsLayer {
            scaleX = scale
            scaleY = scale
        }
    ) {
        // 3D Bottom Extrusion Lip
        Surface(
            modifier = Modifier
                .matchParentSize()
                .graphicsLayer { translationY = depth.toPx() },
            shape = shape,
            color = lipColor,
            shadowElevation = if (onClick != null && pressed) 2.dp else 11.dp
        ) {}

        // Raised Crystal-Clear 3D Glass Top Face
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .graphicsLayer { translationY = animOffsetY }
                .then(clickMod),
            shape = shape,
            color = Color(0xECFFFFFF),
            shadowElevation = 0.dp,
            border = BorderStroke(
                width = if (highlightAccent != null) 1.6.dp else borderWidth,
                brush = Brush.verticalGradient(
                    listOf(
                        Color.White,
                        if (highlightAccent != null) highlightAccent.copy(alpha = 0.55f) else borderColor.copy(alpha = 0.92f),
                        if (highlightAccent != null) highlightAccent.copy(alpha = 0.34f) else Color(0xFFB4A5F5).copy(alpha = 0.65f)
                    )
                )
            )
        ) {
            Box(
                modifier = Modifier.background(
                    Brush.verticalGradient(
                        listOf(
                            Color.White.copy(alpha = 0.30f),
                            Color.Transparent,
                            if (highlightAccent != null) highlightAccent.copy(alpha = 0.05f) else Color(0xFFEDE9FE).copy(alpha = 0.14f)
                        )
                    )
                ),
                content = content
            )
        }
    }
}

/**
 * Crisp, narrow intermittent specular diamond glint for 3D buttons and glowing pills.
 * Pauses cleanly between sweeps so gradients, icons, and text remain 100% vivid and never dull.
 */
fun Modifier.glossyShineSweep(
    durationMs: Int = 3600,
    maxAlpha: Float = 0.24f
): Modifier = composed {
    val cycleMs = durationMs.coerceAtLeast(3200)
    val infinite = rememberInfiniteTransition(label = "glossy_shine")
    val progress by infinite.animateFloat(
        initialValue = -0.35f,
        targetValue = 3.1f,
        animationSpec = infiniteRepeatable(
            animation = tween(cycleMs, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "shine_sweep"
    )
    this.drawWithCache {
        onDrawWithContent {
            drawContent()
            if (progress in -0.25f..1.25f) {
                val w = size.width
                val h = size.height
                val cx = w * progress
                val band = (w * 0.14f).coerceIn(22f, 46f)
                val peak = maxAlpha.coerceAtMost(0.28f)
                drawRect(
                    brush = Brush.linearGradient(
                        colors = listOf(
                            Color.Transparent,
                            Color.White.copy(alpha = peak * 0.35f),
                            Color.White.copy(alpha = peak),
                            Color.White.copy(alpha = peak * 0.35f),
                            Color.Transparent
                        ),
                        start = Offset(cx - band, 0f),
                        end = Offset(cx + band * 0.75f, h)
                    )
                )
            }
        }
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
