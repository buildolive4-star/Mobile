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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.MidnightBlack
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.PurpleAccent
import kotlin.math.cos
import kotlin.math.sin

/**
 * Airy animated pearl-white background with delicate drifting sky-blue, cyan, and lavender aura halos.
 */
@Composable
fun FixoraAmbientCanvas(
    modifier: Modifier = Modifier,
    glowIntensity: Float = 1f,
    showParticles: Boolean = true
) {
    val infinite = rememberInfiniteTransition(label = "ambient_bg")
    val phase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 6.28318f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 16000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "phase"
    )
    val particleDrift by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 11000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "particles"
    )

    val seeds = remember {
        List(22) { idx ->
            Triple(
                ((idx * 37) % 100) / 100f,
                ((idx * 53 + 11) % 100) / 100f,
                1.6f + (idx % 4) * 0.8f
            )
        }
    }

    Canvas(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(0xFFFCFBFF), MidnightBlack, Color(0xFFEEEBFA))
                )
            )
    ) {
        val w = size.width
        val h = size.height
        val alphaScale = glowIntensity.coerceIn(0f, 1.25f)

        // Soft sky-blue studio glow top-right
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(ElectricBlue.copy(alpha = 0.14f * alphaScale), Color.Transparent),
                center = Offset(
                    x = w * (0.82f + 0.06f * cos(phase)),
                    y = h * (0.12f + 0.04f * sin(phase))
                ),
                radius = w * 0.85f
            ),
            radius = w * 0.85f,
            center = Offset(
                x = w * (0.82f + 0.06f * cos(phase)),
                y = h * (0.12f + 0.04f * sin(phase))
            )
        )

        // Soft pastel lavender aura mid-left
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(PurpleAccent.copy(alpha = 0.10f * alphaScale), Color.Transparent),
                center = Offset(
                    x = w * (0.12f + 0.05f * sin(phase)),
                    y = h * (0.48f + 0.05f * cos(phase))
                ),
                radius = w * 0.78f
            ),
            radius = w * 0.78f,
            center = Offset(
                x = w * (0.12f + 0.05f * sin(phase)),
                y = h * (0.48f + 0.05f * cos(phase))
            )
        )

        // Soft ice-cyan bottom wash
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(NeonCyan.copy(alpha = 0.11f * alphaScale), Color.Transparent),
                center = Offset(w * 0.58f, h * 0.90f),
                radius = w * 0.70f
            ),
            radius = w * 0.70f,
            center = Offset(w * 0.58f, h * 0.90f)
        )

        // Subtle architectural micro-dot grid
        if (alphaScale > 0.2f) {
            val step = w / 12f
            var y = step * 0.6f
            while (y < h) {
                var x = step * 0.6f
                while (x < w) {
                    drawCircle(
                        color = Color(0xFF8AA4CF).copy(alpha = 0.14f * alphaScale),
                        radius = 1.4f,
                        center = Offset(x, y)
                    )
                    x += step
                }
                y += step
            }
        }

        if (showParticles && alphaScale > 0.1f) {
            seeds.forEachIndexed { i, (sx, sy, r) ->
                val yOffset = ((sy - particleDrift + 1f) % 1f)
                val twinkle = 0.30f + 0.50f * (0.5f + 0.5f * sin(phase * 2f + i))
                val col = when (i % 3) {
                    0 -> NeonCyan
                    1 -> ElectricBlue
                    else -> PurpleAccent
                }
                drawCircle(
                    color = col.copy(alpha = twinkle * 0.24f * alphaScale),
                    radius = r * 1.6f,
                    center = Offset(sx * w, yOffset * h)
                )
            }
        }
    }
}

/**
 * Frosted pearl-white ceramic glass card with delicate blue-tinted elevation and crisp hairline rim.
 */
@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(24.dp),
    borderColor: Color = GlassBorder,
    borderWidth: Dp = 1.dp,
    highlightAccent: Color? = null,
    onClick: (() -> Unit)? = null,
    content: @Composable BoxScope.() -> Unit
) {
    val surfaceBg = Brush.linearGradient(
        colors = listOf(
            Color(0xFFFFFFFF),
            Color(0xFFF6F9FF)
        ),
        start = Offset(0f, 0f),
        end = Offset(400f, 400f)
    )
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (onClick != null && pressed) 0.965f else 1f,
        animationSpec = spring(dampingRatio = 0.62f, stiffness = 460f),
        label = "glass_press"
    )
    val tiltX by animateFloatAsState(
        targetValue = if (onClick != null && pressed) 3.5f else 0f,
        animationSpec = spring(dampingRatio = 0.62f, stiffness = 420f),
        label = "glass_tilt_x"
    )

    val clickMod = if (onClick != null) {
        Modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
                rotationX = tiltX
                cameraDistance = 12f * density
            }
            .shadow(
                elevation = if (pressed) 5.dp else 14.dp,
                shape = shape,
                ambientColor = Color(0xFF7B98D1).copy(alpha = 0.42f),
                spotColor = (highlightAccent ?: ElectricBlue).copy(alpha = 0.24f)
            )
            .clip(shape)
            .clickable(
                interactionSource = interactionSource,
                indication = androidx.compose.material3.ripple(color = ElectricBlue.copy(alpha = 0.14f)),
                onClick = onClick
            )
    } else {
        Modifier
            .shadow(
                elevation = 12.dp,
                shape = shape,
                ambientColor = Color(0xFF7B98D1).copy(alpha = 0.34f),
                spotColor = (highlightAccent ?: ElectricBlue).copy(alpha = 0.18f)
            )
            .clip(shape)
    }

    Box(
        modifier = modifier
            .then(clickMod)
            .background(brush = surfaceBg, shape = shape)
            .border(
                width = borderWidth,
                brush = Brush.linearGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.95f),
                        (highlightAccent ?: borderColor).copy(alpha = if (highlightAccent != null) 0.52f else 0.90f),
                        borderColor.copy(alpha = 0.72f)
                    )
                ),
                shape = shape
            )
            .drawBehind {
                // Glossy top-edge 3D specular bevel highlight
                drawLine(
                    color = Color.White.copy(alpha = 0.85f),
                    start = Offset(20f, 1.5f),
                    end = Offset(size.width - 20f, 1.5f),
                    strokeWidth = 2.5f
                )
                if (highlightAccent != null) {
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(highlightAccent.copy(alpha = 0.12f), Color.Transparent),
                            center = Offset(size.width * 0.88f, size.height * 0.12f),
                            radius = size.maxDimension * 0.62f
                        ),
                        radius = size.maxDimension * 0.62f,
                        center = Offset(size.width * 0.88f, size.height * 0.12f)
                    )
                }
            },
        content = content
    )
}

@Composable
fun ScanningLaserOverlay(
    modifier: Modifier = Modifier,
    color: Color = ElectricBlue,
    durationMs: Int = 2600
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
                colors = listOf(
                    Color.Transparent,
                    color.copy(alpha = 0.16f),
                    Color.Transparent
                ),
                startY = y - 50f,
                endY = y + 50f
            ),
            topLeft = Offset(0f, y - 50f),
            size = androidx.compose.ui.geometry.Size(size.width, 100f)
        )
        drawLine(
            brush = Brush.horizontalGradient(
                colors = listOf(Color.Transparent, color, Color(0xFF00D9FF), color, Color.Transparent)
            ),
            start = Offset(0f, y),
            end = Offset(size.width, y),
            strokeWidth = 3f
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
                    colors = listOf(
                        Color(0xFFE7EEF8),
                        Color(0xFFF6F9FE),
                        Color(0xFFE7EEF8)
                    ),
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
        animationSpec = spring(dampingRatio = 0.6f, stiffness = 500f),
        label = "press_bounce"
    )
    this.graphicsLayer {
        scaleX = scale
        scaleY = scale
    }
}

/**
 * Silky animated diagonal light-sheen reflection sweep across hero and floating coupon cards.
 */
@Composable
fun GlassSheenOverlay(
    modifier: Modifier = Modifier,
    sheenColor: Color = Color.White,
    alpha: Float = 0.28f,
    durationMs: Int = 4600
) {
    val infinite = rememberInfiniteTransition(label = "glass_sheen")
    val sweep by infinite.animateFloat(
        initialValue = -0.6f,
        targetValue = 1.6f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMs, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "sheen_sweep"
    )

    Canvas(modifier = modifier.fillMaxSize()) {
        val xCenter = size.width * sweep
        val band = size.width * 0.28f
        drawLine(
            brush = Brush.horizontalGradient(
                colors = listOf(Color.Transparent, sheenColor.copy(alpha = alpha), Color.Transparent),
                startX = xCenter - band,
                endX = xCenter + band
            ),
            start = Offset(xCenter - size.height * 0.25f, 0f),
            end = Offset(xCenter + size.height * 0.25f, size.height),
            strokeWidth = band
        )
    }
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
        targetValue = 2.1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1300, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "ring_scale"
    )
    val ringAlpha by infinite.animateFloat(
        initialValue = 0.55f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(1300, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "ring_alpha"
    )

    Canvas(modifier = modifier.height(sizeDp)) {
        val center = Offset(size.width / 2f, size.height / 2f)
        val baseR = sizeDp.toPx() / 2f
        drawCircle(
            color = color.copy(alpha = ringAlpha),
            radius = baseR * ringScale,
            center = center
        )
        drawCircle(
            color = color,
            radius = baseR * 0.72f,
            center = center
        )
    }
}
