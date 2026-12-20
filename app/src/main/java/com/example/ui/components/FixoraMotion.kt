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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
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
import com.example.ui.theme.SoftPink
import com.example.ui.theme.VibrantOrange
import kotlin.math.cos
import kotlin.math.sin

/**
 * Ultra-3D volumetric ambient studio background with floating glowing glass orbs,
 * subtle perspective horizon grid lines, and drifting bokeh depth particles.
 */
@Composable
fun FixoraAmbientCanvas(
    modifier: Modifier = Modifier,
    glowIntensity: Float = 1f,
    showParticles: Boolean = true
) {
    val infinite = rememberInfiniteTransition(label = "ambient_3d_bg")
    val phase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 6.28318f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 15000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "phase"
    )
    val particleDrift by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 10000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "particles"
    )

    val seeds = remember {
        List(26) { idx ->
            Triple(
                ((idx * 37 + 7) % 100) / 100f,
                ((idx * 53 + 13) % 100) / 100f,
                2.0f + (idx % 5) * 0.9f
            )
        }
    }

    Canvas(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFFFDFDFF),
                        MidnightBlack,
                        Color(0xFFEBE7FB),
                        Color(0xFFE6EEFF)
                    )
                )
            )
    ) {
        val w = size.width
        val h = size.height
        val alphaScale = glowIntensity.coerceIn(0f, 1.3f)

        // Deep volumetric studio glow spheres
        val orb1 = Offset(w * (0.85f + 0.06f * cos(phase)), h * (0.10f + 0.04f * sin(phase)))
        drawCircle(
            brush = Brush.radialGradient(
                listOf(ElectricBlue.copy(alpha = 0.22f * alphaScale), NeonCyan.copy(alpha = 0.08f * alphaScale), Color.Transparent),
                center = orb1,
                radius = w * 0.85f
            ),
            radius = w * 0.85f,
            center = orb1
        )
        val orb2 = Offset(w * (0.10f + 0.05f * sin(phase)), h * (0.44f + 0.05f * cos(phase)))
        drawCircle(
            brush = Brush.radialGradient(
                listOf(PurpleAccent.copy(alpha = 0.16f * alphaScale), SoftPink.copy(alpha = 0.06f * alphaScale), Color.Transparent),
                center = orb2,
                radius = w * 0.78f
            ),
            radius = w * 0.78f,
            center = orb2
        )
        val orb3 = Offset(w * (0.82f + 0.05f * cos(phase * 1.3f)), h * 0.82f)
        drawCircle(
            brush = Brush.radialGradient(
                listOf(Color(0xFFF59E0B).copy(alpha = 0.10f * alphaScale), VibrantOrange.copy(alpha = 0.06f * alphaScale), Color.Transparent),
                center = orb3,
                radius = w * 0.65f
            ),
            radius = w * 0.65f,
            center = orb3
        )

        // Subtle 3D perspective studio floor grid near bottom
        val horizonY = h * 0.74f
        val vanishX = w * 0.5f
        for (i in 0..8) {
            val t = i / 8f
            val yLine = horizonY + (h - horizonY) * (t * t)
            drawLine(
                color = ElectricBlue.copy(alpha = 0.07f * alphaScale),
                start = Offset(0f, yLine),
                end = Offset(w, yLine),
                strokeWidth = 1.5f
            )
        }
        for (j in -5..5) {
            drawLine(
                color = PurpleAccent.copy(alpha = 0.06f * alphaScale),
                start = Offset(vanishX, horizonY),
                end = Offset(vanishX + j * w * 0.22f, h),
                strokeWidth = 1.5f
            )
        }

        // Floating 3D glossy glass spheres with specular highlight dots
        val sphereSpots = listOf(
            Triple(w * 0.11f, h * (0.16f + 0.015f * sin(phase)), 22f),
            Triple(w * 0.90f, h * (0.36f + 0.02f * cos(phase * 1.2f)), 18f),
            Triple(w * 0.16f, h * (0.72f + 0.018f * cos(phase)), 16f)
        )
        sphereSpots.forEachIndexed { i, (sx, sy, r) ->
            val tint = when (i) {
                0 -> ElectricBlue
                1 -> PurpleAccent
                else -> NeonCyan
            }
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color.White.copy(alpha = 0.92f), tint.copy(alpha = 0.28f), tint.copy(alpha = 0.10f)),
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

        // Floating depth bokeh particles
        if (showParticles && alphaScale > 0.1f) {
            seeds.forEachIndexed { i, (sx, sy, r) ->
                val yOffset = ((sy - particleDrift + 1f) % 1f)
                val twinkle = 0.35f + 0.65f * (0.5f + 0.5f * sin(phase * 2f + i))
                val col = when (i % 4) {
                    0 -> NeonCyan
                    1 -> ElectricBlue
                    2 -> PurpleAccent
                    else -> Color(0xFFF59E0B)
                }
                drawCircle(
                    color = col.copy(alpha = twinkle * 0.26f * alphaScale),
                    radius = r * 1.8f,
                    center = Offset(sx * w, yOffset * h)
                )
            }
        }
    }
}

/**
 * True extruded 3D Glass Card with physical bottom bevel lip, multi-stop specular border,
 * top glossy dome edge highlight, and interactive 3D perspective press tilt.
 */
@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(24.dp),
    borderColor: Color = GlassBorder,
    borderWidth: Dp = 1.2.dp,
    highlightAccent: Color? = null,
    bevelDepthDp: Dp = 3.dp,
    onClick: (() -> Unit)? = null,
    content: @Composable BoxScope.() -> Unit
) {
    val accent = highlightAccent ?: ElectricBlue
    val surfaceBg = Brush.linearGradient(
        colors = listOf(
            Color(0xFFFFFFFF),
            Color(0xFFF9F9FF),
            Color(0xFFF2F5FF)
        ),
        start = Offset(0f, 0f),
        end = Offset(420f, 420f)
    )
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (onClick != null && pressed) 0.962f else 1f,
        animationSpec = spring(dampingRatio = 0.58f, stiffness = 460f),
        label = "glass_press"
    )
    val tiltX by animateFloatAsState(
        targetValue = if (onClick != null && pressed) 5f else 0f,
        animationSpec = spring(dampingRatio = 0.58f, stiffness = 420f),
        label = "glass_tilt_x"
    )
    val pressOffsetY by animateFloatAsState(
        targetValue = if (onClick != null && pressed) bevelDepthDp.value * 0.8f else 0f,
        animationSpec = spring(dampingRatio = 0.58f, stiffness = 460f),
        label = "glass_drop_y"
    )

    val containerClickMod = if (onClick != null) {
        Modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
                rotationX = tiltX
                translationY = pressOffsetY * density
                cameraDistance = 14f * density
            }
            .clickable(
                interactionSource = interactionSource,
                indication = androidx.compose.material3.ripple(color = accent.copy(alpha = 0.14f)),
                onClick = onClick
            )
    } else Modifier

    Box(
        modifier = modifier
            .then(containerClickMod)
            .shadow(
                elevation = if (onClick != null && pressed) 5.dp else 16.dp,
                shape = shape,
                ambientColor = Color(0xFF6B8DD6).copy(alpha = 0.44f),
                spotColor = accent.copy(alpha = 0.28f)
            )
            // Bottom 3D extruded bevel thickness rim
            .drawBehind {
                drawRoundRect(
                    brush = Brush.horizontalGradient(
                        listOf(
                            accent.copy(alpha = 0.26f),
                            Color(0xFFCBD5E1).copy(alpha = 0.65f),
                            PurpleAccent.copy(alpha = 0.24f)
                        )
                    ),
                    topLeft = Offset(0f, bevelDepthDp.toPx()),
                    size = Size(size.width, size.height),
                    cornerRadius = CornerRadius(24.dp.toPx())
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
                        accent.copy(alpha = if (highlightAccent != null) 0.56f else 0.22f),
                        PurpleAccent.copy(alpha = 0.28f),
                        borderColor
                    )
                ),
                shape = shape
            )
            .drawBehind {
                // Crisp glossy top-edge 3D bevel highlight
                drawLine(
                    brush = Brush.horizontalGradient(
                        listOf(Color.Transparent, Color.White, Color.White, Color.Transparent)
                    ),
                    start = Offset(18f, 2f),
                    end = Offset(size.width - 18f, 2f),
                    strokeWidth = 3f
                )
                if (highlightAccent != null) {
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(highlightAccent.copy(alpha = 0.14f), Color.Transparent),
                            center = Offset(size.width * 0.88f, size.height * 0.10f),
                            radius = size.maxDimension * 0.64f
                        ),
                        radius = size.maxDimension * 0.64f,
                        center = Offset(size.width * 0.88f, size.height * 0.10f)
                    )
                }
            },
        content = content
    )
}

fun Modifier.ambient3DFloat(phaseOffset: Float = 0f, amplitudeDp: Float = 3.5f): Modifier = composed {
    val infinite = rememberInfiniteTransition(label = "float_3d")
    val t by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 6.28318f,
        animationSpec = infiniteRepeatable(
            animation = tween(3600, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "float_phase"
    )
    this.graphicsLayer {
        translationY = (sin(t + phaseOffset) * amplitudeDp) * density
    }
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
                colors = listOf(Color.Transparent, color.copy(alpha = 0.22f), Color.Transparent),
                startY = y - 56f,
                endY = y + 56f
            ),
            topLeft = Offset(0f, y - 56f),
            size = Size(size.width, 112f)
        )
        drawLine(
            brush = Brush.horizontalGradient(
                colors = listOf(Color.Transparent, color, Color(0xFF38BDF8), Color.White, color, Color.Transparent)
            ),
            start = Offset(0f, y),
            end = Offset(size.width, y),
            strokeWidth = 3.5f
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
        animationSpec = spring(dampingRatio = 0.58f, stiffness = 480f),
        label = "press_bounce"
    )
    this.graphicsLayer {
        scaleX = scale
        scaleY = scale
        rotationX = if (pressed) 4f else 0f
        cameraDistance = 12f * density
    }
}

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
        targetValue = 2.2f,
        animationSpec = infiniteRepeatable(
            animation = tween(1300, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "ring_scale"
    )
    val ringAlpha by infinite.animateFloat(
        initialValue = 0.6f,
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
        drawCircle(color = color.copy(alpha = ringAlpha), radius = baseR * ringScale, center = center)
        drawCircle(color = color, radius = baseR * 0.72f, center = center)
    }
}
