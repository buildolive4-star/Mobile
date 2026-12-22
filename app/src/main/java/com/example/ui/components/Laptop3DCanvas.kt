package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.model.LaptopProblemKind
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.PurpleAccent
import com.example.ui.theme.SoftPink
import com.example.ui.theme.VibrantOrange

/**
 * Interactive persistent-rotation 3D Laptop Canvas with full 360° drag rotation,
 * studio pedestal glow, dual hinge barrels, backlit keyboard, and fault zone sonar callouts.
 */
@Composable
fun InteractiveLaptop3D(
    modifier: Modifier = Modifier,
    height: Dp = 240.dp,
    lidColor: Color = Color(0xFFCBD5E1),
    deckColor: Color = Color(0xFFE2E8F0),
    accentColor: Color = ElectricBlue,
    showBackSide: Boolean = false,
    highlightedProblem: LaptopProblemKind? = null,
    interactive: Boolean = true,
    resetTrigger: Int = 0
) {
    var dragYaw by remember { mutableFloatStateOf(-12f) }
    var dragPitch by remember { mutableFloatStateOf(-6f) }

    LaunchedEffect(resetTrigger, showBackSide) {
        dragYaw = -12f
        dragPitch = -6f
    }

    val flipTarget = if (showBackSide) 180f else 0f
    val animatedYaw by animateFloatAsState(
        targetValue = flipTarget + dragYaw,
        animationSpec = spring(dampingRatio = 0.78f, stiffness = 240f),
        label = "laptop_yaw"
    )
    val animatedPitch by animateFloatAsState(
        targetValue = dragPitch,
        animationSpec = spring(dampingRatio = 0.78f, stiffness = 280f),
        label = "laptop_pitch"
    )

    val infinite = rememberInfiniteTransition(label = "laptop_float")
    val floatY by infinite.animateFloat(
        initialValue = -4f,
        targetValue = 4f,
        animationSpec = infiniteRepeatable(
            animation = tween(2600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "float_y"
    )
    val pulse by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1300, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "hotspot_pulse"
    )

    val density = LocalDensity.current.density
    val gestureMod = if (interactive) {
        Modifier.pointerInput(Unit) {
            detectDragGestures(
                onDrag = { change, dragAmount ->
                    change.consume()
                    dragYaw = (dragYaw + dragAmount.x * 0.45f).coerceIn(-1800f, 1800f)
                    dragPitch = (dragPitch - dragAmount.y * 0.30f).coerceIn(-28f, 30f)
                }
            )
        }
    } else Modifier

    val normalizedYaw = ((animatedYaw % 360f) + 360f) % 360f
    val isShowingBack = normalizedYaw in 90f..270f

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .then(gestureMod),
        contentAlignment = Alignment.Center
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    translationY = floatY * density
                    rotationY = if (isShowingBack) animatedYaw - 180f else animatedYaw
                    rotationX = animatedPitch
                    cameraDistance = 16f * density
                }
        ) {
            val w = size.width
            val h = size.height
            val cx = w / 2f

            // Studio platform halo beneath laptop
            drawOval(
                brush = Brush.radialGradient(
                    colors = listOf(accentColor.copy(alpha = 0.28f), PurpleAccent.copy(alpha = 0.14f), Color.Transparent),
                    center = Offset(cx, h * 0.87f),
                    radius = w * 0.44f
                ),
                topLeft = Offset(w * 0.10f, h * 0.77f),
                size = Size(w * 0.80f, h * 0.18f)
            )
            drawOval(
                brush = Brush.horizontalGradient(
                    listOf(Color.Transparent, accentColor.copy(alpha = 0.58f), NeonCyan.copy(alpha = 0.58f), Color.Transparent)
                ),
                topLeft = Offset(w * 0.16f, h * 0.83f),
                size = Size(w * 0.68f, h * 0.08f),
                style = Stroke(width = 2.5f)
            )

            if (isShowingBack) {
                // Sleek Aluminum Back Lid View
                val lidW = w * 0.68f
                val lidH = h * 0.58f
                val lx = cx - lidW / 2f
                val ly = h * 0.16f

                drawRoundRect(
                    brush = Brush.linearGradient(
                        colors = listOf(lidColor, Color.White.copy(alpha = 0.82f), lidColor.copy(alpha = 0.92f)),
                        start = Offset(lx, ly),
                        end = Offset(lx + lidW, ly + lidH)
                    ),
                    topLeft = Offset(lx, ly),
                    size = Size(lidW, lidH),
                    cornerRadius = CornerRadius(24f)
                )
                drawRoundRect(
                    color = accentColor.copy(alpha = 0.42f),
                    topLeft = Offset(lx, ly),
                    size = Size(lidW, lidH),
                    cornerRadius = CornerRadius(24f),
                    style = Stroke(width = 3f)
                )
                // Signature dual hinge bar
                drawRoundRect(
                    color = Color(0xFF1E293B),
                    topLeft = Offset(lx + lidW * 0.08f, ly + lidH - 8f),
                    size = Size(lidW * 0.84f, 18f),
                    cornerRadius = CornerRadius(9f)
                )
                // Thermal exhaust vents
                for (i in 0..9) {
                    drawLine(
                        color = accentColor.copy(alpha = 0.55f),
                        start = Offset(lx + lidW * (0.17f + i * 0.072f), ly + lidH + 14f),
                        end = Offset(lx + lidW * (0.17f + i * 0.072f), ly + lidH + 22f),
                        strokeWidth = 3.2f
                    )
                }
                // Luminous emblem circle
                drawCircle(
                    brush = Brush.linearGradient(listOf(accentColor, PurpleAccent)),
                    radius = lidH * 0.11f,
                    center = Offset(cx, ly + lidH * 0.46f)
                )
                drawCircle(
                    color = Color.White.copy(alpha = 0.88f),
                    radius = lidH * 0.05f,
                    center = Offset(cx, ly + lidH * 0.46f)
                )
            } else {
                // Open 3D Laptop Front View
                val screenW = w * 0.66f
                val screenH = h * 0.52f
                val sx = cx - screenW / 2f
                val sy = h * 0.10f

                // Outer lid bevel
                drawRoundRect(
                    brush = Brush.linearGradient(listOf(lidColor, Color.White, lidColor)),
                    topLeft = Offset(sx - 6f, sy - 6f),
                    size = Size(screenW + 12f, screenH + 12f),
                    cornerRadius = CornerRadius(22f)
                )
                // Dark display bezel
                drawRoundRect(
                    color = Color(0xFF0F172A),
                    topLeft = Offset(sx, sy),
                    size = Size(screenW, screenH),
                    cornerRadius = CornerRadius(18f)
                )
                // Vibrant glowing desktop wallpaper
                drawRoundRect(
                    brush = Brush.linearGradient(
                        colors = listOf(accentColor, PurpleAccent, NeonCyan),
                        start = Offset(sx + 10f, sy + 14f),
                        end = Offset(sx + screenW - 10f, sy + screenH - 14f)
                    ),
                    topLeft = Offset(sx + 10f, sy + 14f),
                    size = Size(screenW - 20f, screenH - 28f),
                    cornerRadius = CornerRadius(11f)
                )
                // Glass reflection diagonal on display
                val sheenPath = Path().apply {
                    moveTo(sx + screenW * 0.14f, sy + 14f)
                    lineTo(sx + screenW * 0.42f, sy + 14f)
                    lineTo(sx + screenW * 0.22f, sy + screenH - 14f)
                    lineTo(sx + screenW * 0.06f, sy + screenH - 14f)
                    close()
                }
                drawPath(sheenPath, color = Color.White.copy(alpha = 0.18f))
                // Mini camera notch dot
                drawCircle(Color(0xFF38BDF8), radius = 3.5f, center = Offset(cx, sy + 8f))

                // Twin precision hinge barrels
                drawRoundRect(
                    color = Color(0xFF1E293B),
                    topLeft = Offset(sx + screenW * 0.10f, sy + screenH + 1f),
                    size = Size(screenW * 0.16f, 6f),
                    cornerRadius = CornerRadius(4f)
                )
                drawRoundRect(
                    color = Color(0xFF1E293B),
                    topLeft = Offset(sx + screenW * 0.74f, sy + screenH + 1f),
                    size = Size(screenW * 0.16f, 6f),
                    cornerRadius = CornerRadius(4f)
                )

                // Lower keyboard deck (trapezoid 3D perspective)
                val deckTopY = sy + screenH + 5f
                val deckBotY = deckTopY + h * 0.21f
                val deckPath = Path().apply {
                    moveTo(sx - 8f, deckTopY)
                    lineTo(sx + screenW + 8f, deckTopY)
                    lineTo(sx + screenW + w * 0.105f, deckBotY)
                    lineTo(sx - w * 0.105f, deckBotY)
                    close()
                }
                drawPath(
                    path = deckPath,
                    brush = Brush.verticalGradient(listOf(deckColor, Color.White, lidColor))
                )
                // Front metallic lip + RGB underglow strip
                drawRoundRect(
                    brush = Brush.horizontalGradient(listOf(lidColor, Color.White, lidColor)),
                    topLeft = Offset(sx - w * 0.105f, deckBotY - 2f),
                    size = Size(screenW + w * 0.21f, h * 0.038f),
                    cornerRadius = CornerRadius(10f)
                )
                drawLine(
                    brush = Brush.horizontalGradient(listOf(Color.Transparent, accentColor, NeonCyan, Color.Transparent)),
                    start = Offset(sx, deckBotY + h * 0.034f),
                    end = Offset(sx + screenW, deckBotY + h * 0.034f),
                    strokeWidth = 3f
                )
                // Backlit keyboard rows
                for (r in 0..2) {
                    val rowT = (r + 1) / 4.8f
                    val rowY = deckTopY + (deckBotY - deckTopY) * rowT
                    val rowInset = (1f - rowT) * w * 0.03f
                    val cols = 9
                    val totalW = screenW - rowInset * 2f - 10f
                    val kw = totalW / cols - 4f
                    val startX = sx + rowInset + 6f
                    for (c in 0 until cols) {
                        drawRoundRect(
                            color = Color(0xFF1E293B).copy(alpha = 0.88f),
                            topLeft = Offset(startX + c * (kw + 4f), rowY),
                            size = Size(kw, h * 0.023f),
                            cornerRadius = CornerRadius(3f)
                        )
                        drawLine(
                            color = accentColor.copy(alpha = 0.40f),
                            start = Offset(startX + c * (kw + 4f) + 2f, rowY + h * 0.021f),
                            end = Offset(startX + c * (kw + 4f) + kw - 2f, rowY + h * 0.021f),
                            strokeWidth = 1.4f
                        )
                    }
                }
                // Precision glass trackpad
                drawRoundRect(
                    color = Color(0xFF94A3B8).copy(alpha = 0.45f),
                    topLeft = Offset(cx - w * 0.115f, deckBotY - h * 0.056f),
                    size = Size(w * 0.23f, h * 0.044f),
                    cornerRadius = CornerRadius(6f)
                )
                drawRoundRect(
                    color = accentColor.copy(alpha = 0.35f),
                    topLeft = Offset(cx - w * 0.115f, deckBotY - h * 0.056f),
                    size = Size(w * 0.23f, h * 0.044f),
                    cornerRadius = CornerRadius(6f),
                    style = Stroke(width = 1.5f)
                )
            }

            // Interactive Problem Hotspot Highlight
            if (highlightedProblem != null) {
                val (hx, hy, hotColor) = when (highlightedProblem) {
                    LaptopProblemKind.BROKEN_SCREEN -> Triple(cx, h * 0.34f, ElectricBlue)
                    LaptopProblemKind.KEYBOARD -> Triple(cx, h * 0.71f, PurpleAccent)
                    LaptopProblemKind.BATTERY -> Triple(w * 0.30f, h * 0.75f, EmeraldSuccess)
                    LaptopProblemKind.NOT_STARTING -> Triple(w * 0.74f, h * 0.66f, VibrantOrange)
                    LaptopProblemKind.HEATING -> Triple(cx, h * 0.63f, VibrantOrange)
                    LaptopProblemKind.SLOW -> Triple(w * 0.62f, h * 0.71f, NeonCyan)
                    LaptopProblemKind.BLUE_SCREEN -> Triple(cx, h * 0.36f, ElectricBlue)
                    LaptopProblemKind.WIFI -> Triple(w * 0.68f, h * 0.21f, NeonCyan)
                    LaptopProblemKind.SOUND -> Triple(w * 0.24f, h * 0.68f, SoftPink)
                    LaptopProblemKind.MOTHERBOARD -> Triple(cx, h * 0.69f, SoftPink)
                }

                drawCircle(
                    color = hotColor.copy(alpha = 0.42f * (1f - pulse)),
                    radius = w * (0.06f + 0.075f * pulse),
                    center = Offset(hx, hy)
                )
                drawCircle(
                    color = hotColor.copy(alpha = 0.28f),
                    radius = w * 0.065f,
                    center = Offset(hx, hy)
                )
                drawCircle(
                    color = hotColor,
                    radius = w * 0.032f,
                    center = Offset(hx, hy)
                )
                drawCircle(
                    color = Color.White,
                    radius = w * 0.015f,
                    center = Offset(hx, hy)
                )
            }
        }
    }
}
