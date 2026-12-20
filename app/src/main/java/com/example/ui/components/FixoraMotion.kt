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
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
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
import com.example.ui.theme.MidnightBlack
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.PurpleAccent
import com.example.ui.theme.SoftPink
import com.example.ui.theme.VibrantOrange

/**
 * High-performance GPU-cached volumetric 3D studio ambient background.
 * Uses drawWithCache so there are ZERO continuous CPU redraws — locked 60/120fps scrolling.
 */
@Composable
fun FixoraAmbientCanvas(
    modifier: Modifier = Modifier,
    glowIntensity: Float = 1f,
    showParticles: Boolean = true
) {
    val seeds = remember {
        List(18) { idx ->
            Triple(
                ((idx * 37 + 11) % 100) / 100f,
                ((idx * 53 + 17) % 100) / 100f,
                2.5f + (idx % 4) * 1.4f
            )
        }
    }

    Spacer(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFFFDFDFF),
                        MidnightBlack,
                        Color(0xFFECE8FC),
                        Color(0xFFE6EEFF)
                    )
                )
            )
            .drawWithCache {
                val w = size.width
                val h = size.height
                val a = glowIntensity.coerceIn(0f, 1.3f)

                val orb1Center = Offset(w * 0.86f, h * 0.11f)
                val orb1Brush = Brush.radialGradient(
                    listOf(ElectricBlue.copy(alpha = 0.22f * a), NeonCyan.copy(alpha = 0.08f * a), Color.Transparent),
                    center = orb1Center,
                    radius = w * 0.82f
                )
                val orb2Center = Offset(w * 0.10f, h * 0.44f)
                val orb2Brush = Brush.radialGradient(
                    listOf(PurpleAccent.copy(alpha = 0.15f * a), SoftPink.copy(alpha = 0.06f * a), Color.Transparent),
                    center = orb2Center,
                    radius = w * 0.74f
                )
                val orb3Center = Offset(w * 0.82f, h * 0.84f)
                val orb3Brush = Brush.radialGradient(
                    listOf(Color(0xFFF59E0B).copy(alpha = 0.09f * a), VibrantOrange.copy(alpha = 0.05f * a), Color.Transparent),
                    center = orb3Center,
                    radius = w * 0.62f
                )

                val horizonY = h * 0.74f
                val vanishX = w * 0.5f

                onDrawBehind {
                    drawCircle(brush = orb1Brush, radius = w * 0.82f, center = orb1Center)
                    drawCircle(brush = orb2Brush, radius = w * 0.74f, center = orb2Center)
                    drawCircle(brush = orb3Brush, radius = w * 0.62f, center = orb3Center)

                    // Subtle 3D perspective studio floor grid near bottom
                    for (i in 0..6) {
                        val t = i / 6f
                        val yLine = horizonY + (h - horizonY) * (t * t)
                        drawLine(
                            color = ElectricBlue.copy(alpha = 0.06f * a),
                            start = Offset(0f, yLine),
                            end = Offset(w, yLine),
                            strokeWidth = 1.4f
                        )
                    }
                    for (j in -4..4) {
                        drawLine(
                            color = PurpleAccent.copy(alpha = 0.05f * a),
                            start = Offset(vanishX, horizonY),
                            end = Offset(vanishX + j * w * 0.24f, h),
                            strokeWidth = 1.4f
                        )
                    }

                    // Crisp floating 3D glossy glass spheres
                    val spheres = listOf(
                        Triple(w * 0.11f, h * 0.16f, 18f),
                        Triple(w * 0.90f, h * 0.36f, 15f),
                        Triple(w * 0.14f, h * 0.72f, 14f)
                    )
                    spheres.forEachIndexed { idx, (sx, sy, r) ->
                        val tint = when (idx) {
                            0 -> ElectricBlue
                            1 -> PurpleAccent
                            else -> NeonCyan
                        }
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(Color.White.copy(alpha = 0.92f), tint.copy(alpha = 0.28f), tint.copy(alpha = 0.08f)),
                                center = Offset(sx - r * 0.35f, sy - r * 0.35f),
                                radius = r * 1.5f
                            ),
                            radius = r,
                            center = Offset(sx, sy)
                        )
                        drawCircle(
                            color = Color.White.copy(alpha = 0.95f),
                            radius = r * 0.26f,
                            center = Offset(sx - r * 0.32f, sy - r * 0.32f)
                        )
                    }

                    if (showParticles && a > 0.1f) {
                        seeds.forEachIndexed { idx, (sx, sy, r) ->
                            val col = when (idx % 4) {
                                0 -> NeonCyan
                                1 -> ElectricBlue
                                2 -> PurpleAccent
                                else -> Color(0xFFF59E0B)
                            }
                            drawCircle(
                                color = col.copy(alpha = 0.18f * a),
                                radius = r,
                                center = Offset(sx * w, sy * h)
                            )
                        }
                    }
                }
            }
    )
}

/**
 * Reusable tactile touch modifier giving spring-bounce compression, subtle 3D press tilt,
 * crisp Material ripple, and real Android haptic feedback on every tap.
 */
fun Modifier.tactileClickable(
    rippleColor: Color = ElectricBlue.copy(alpha = 0.18f),
    scaleDown: Float = 0.945f,
    enableTilt: Boolean = true,
    strongHaptic: Boolean = false,
    onClick: () -> Unit
): Modifier = composed {
    val haptic = LocalHapticFeedback.current
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) scaleDown else 1f,
        animationSpec = spring(dampingRatio = 0.52f, stiffness = 520f),
        label = "tactile_scale"
    )
    val tiltX by animateFloatAsState(
        targetValue = if (enableTilt && pressed) 4.5f else 0f,
        animationSpec = spring(dampingRatio = 0.56f, stiffness = 500f),
        label = "tactile_tilt"
    )
    this
        .graphicsLayer {
            scaleX = scale
            scaleY = scale
            rotationX = tiltX
            cameraDistance = 12f * density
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
 * Extruded 3D Glass Card with physical bottom bevel lip, multi-stop specular border,
 * top glossy dome edge highlight, and tactile haptic press tilt — optimized for 60/120fps.
 */
@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(22.dp),
    borderColor: Color = GlassBorder,
    borderWidth: Dp = 1.2.dp,
    highlightAccent: Color? = null,
    bevelDepthDp: Dp = 3.dp,
    onClick: (() -> Unit)? = null,
    content: @Composable BoxScope.() -> Unit
) {
    val accent = highlightAccent ?: ElectricBlue
    val haptic = LocalHapticFeedback.current
    val surfaceBg = remember {
        Brush.linearGradient(
            colors = listOf(Color(0xFFFFFFFF), Color(0xFFF9F9FF), Color(0xFFF2F5FF)),
            start = Offset(0f, 0f),
            end = Offset(420f, 420f)
        )
    }
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (onClick != null && pressed) 0.962f else 1f,
        animationSpec = spring(dampingRatio = 0.54f, stiffness = 500f),
        label = "glass_press"
    )
    val pressOffsetY by animateFloatAsState(
        targetValue = if (onClick != null && pressed) bevelDepthDp.value * 0.7f else 0f,
        animationSpec = spring(dampingRatio = 0.54f, stiffness = 500f),
        label = "glass_drop_y"
    )

    val containerClickMod = if (onClick != null) {
        Modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
                translationY = pressOffsetY * density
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

    Box(
        modifier = modifier
            .then(containerClickMod)
            .shadow(
                elevation = if (onClick != null && pressed) 4.dp else 10.dp,
                shape = shape,
                ambientColor = Color(0xFF6B8DD6).copy(alpha = 0.34f),
                spotColor = accent.copy(alpha = 0.22f)
            )
            .drawBehind {
                drawRoundRect(
                    color = accent.copy(alpha = 0.18f),
                    topLeft = Offset(0f, bevelDepthDp.toPx()),
                    size = Size(size.width, size.height),
                    cornerRadius = CornerRadius(22.dp.toPx())
                )
            }
            .padding(bottom = if (onClick != null && pressed) 1.dp else bevelDepthDp)
            .clip(shape)
            .background(brush = surfaceBg, shape = shape)
            .border(
                width = borderWidth,
                brush = Brush.linearGradient(
                    colors = listOf(
                        Color.White,
                        accent.copy(alpha = if (highlightAccent != null) 0.48f else 0.22f),
                        PurpleAccent.copy(alpha = 0.20f),
                        borderColor
                    )
                ),
                shape = shape
            )
            .drawWithCache {
                val topLineBrush = Brush.horizontalGradient(
                    listOf(Color.Transparent, Color.White, Color.White, Color.Transparent)
                )
                val cornerGlow = if (highlightAccent != null) {
                    Brush.radialGradient(
                        colors = listOf(highlightAccent.copy(alpha = 0.12f), Color.Transparent),
                        center = Offset(size.width * 0.88f, size.height * 0.10f),
                        radius = size.maxDimension * 0.58f
                    )
                } else null
                onDrawBehind {
                    drawLine(
                        brush = topLineBrush,
                        start = Offset(18f, 2f),
                        end = Offset(size.width - 18f, 2f),
                        strokeWidth = 2.6f
                    )
                    if (cornerGlow != null) {
                        drawCircle(
                            brush = cornerGlow,
                            radius = size.maxDimension * 0.58f,
                            center = Offset(size.width * 0.88f, size.height * 0.10f)
                        )
                    }
                }
            },
        content = content
    )
}

/**
 * Zero-overhead replacement preserving API compatibility so scrolling stays locked at 60/120fps.
 */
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
        val y = size.height * (0.08f + 0.84f * progress)
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(Color.Transparent, color.copy(alpha = 0.22f), Color.Transparent),
                startY = y - 48f,
                endY = y + 48f
            ),
            topLeft = Offset(0f, y - 48f),
            size = Size(size.width, 96f)
        )
        drawLine(
            brush = Brush.horizontalGradient(
                colors = listOf(Color.Transparent, color, Color(0xFF38BDF8), Color.White, color, Color.Transparent)
            ),
            start = Offset(0f, y),
            end = Offset(size.width, y),
            strokeWidth = 3.2f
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
                    colors = listOf(Color(0xFFE7EEF8), Color(0xFFF6F9FE), Color(0xFFE7EEF8)),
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
        targetValue = if (pressed) 0.95f else 1f,
        animationSpec = spring(dampingRatio = 0.54f, stiffness = 500f),
        label = "press_bounce"
    )
    this.graphicsLayer {
        scaleX = scale
        scaleY = scale
        rotationX = if (pressed) 3.5f else 0f
        cameraDistance = 12f * density
    }
}

/**
 * GPU-cached crisp static diagonal glass specular highlight (0% continuous redraw cost).
 * Eliminates the ~15 simultaneous infinite Canvas animations that caused lag while scrolling.
 */
@Composable
fun GlassSheenOverlay(
    modifier: Modifier = Modifier,
    sheenColor: Color = Color.White,
    alpha: Float = 0.24f,
    durationMs: Int = 4600
) {
    Spacer(
        modifier = modifier
            .fillMaxSize()
            .drawWithCache {
                val sheenBrush = Brush.linearGradient(
                    colors = listOf(
                        Color.Transparent,
                        sheenColor.copy(alpha = alpha * 0.65f),
                        sheenColor.copy(alpha = alpha),
                        Color.Transparent
                    ),
                    start = Offset(size.width * 0.12f, 0f),
                    end = Offset(size.width * 0.62f, size.height)
                )
                onDrawBehind {
                    drawRect(brush = sheenBrush)
                }
            }
    )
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
        targetValue = 2.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(1400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "ring_scale"
    )
    val ringAlpha by infinite.animateFloat(
        initialValue = 0.55f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(1400, easing = FastOutSlowInEasing),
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
