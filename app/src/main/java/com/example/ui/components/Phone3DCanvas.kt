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
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.example.model.DiagnosisArea
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.PremiumWhite
import com.example.ui.theme.PurpleAccent
import kotlin.math.cos
import kotlin.math.roundToInt

/**
 * Interactive 3D rotatable smartphone preview supporting:
 * - Touch drag rotation (rotationY & rotationX)
 * - Programmatic front/back 3D flip
 * - Live titanium color customization
 * - Optional interactive repair diagnosis hotspots with animated glowing outlines
 */
@Composable
fun InteractivePhone3D(
    chassisColor: Color,
    edgeHighlight: Color,
    modifier: Modifier = Modifier,
    showBack: Boolean = false,
    allowDragRotation: Boolean = true,
    selectedDiagnosisArea: DiagnosisArea? = null,
    onSelectDiagnosisArea: ((DiagnosisArea) -> Unit)? = null,
    modelBadgeText: String = "PRO TITANIUM"
) {
    var dragYaw by remember { mutableFloatStateOf(0f) }
    var dragPitch by remember { mutableFloatStateOf(0f) }

    val targetYaw = (if (showBack) 180f else 0f) + dragYaw
    val animatedYaw by animateFloatAsState(
        targetValue = targetYaw,
        animationSpec = spring(dampingRatio = 0.72f, stiffness = 220f),
        label = "yaw"
    )
    val animatedPitch by animateFloatAsState(
        targetValue = dragPitch.coerceIn(-22f, 22f),
        animationSpec = spring(dampingRatio = 0.72f, stiffness = 220f),
        label = "pitch"
    )

    val infinite = rememberInfiniteTransition(label = "phone_float")
    val floatOffset by infinite.animateFloat(
        initialValue = -6f,
        targetValue = 6f,
        animationSpec = infiniteRepeatable(
            animation = tween(2800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "float_y"
    )
    val glowPulse by infinite.animateFloat(
        initialValue = 0.45f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glow_pulse"
    )

    // Normalize angle so back renders cleanly when rotated past 90 deg
    val normalizedYaw = ((animatedYaw % 360f) + 360f) % 360f
    val showingBackFace = normalizedYaw in 90f..270f

    val dragModifier = if (allowDragRotation) {
        Modifier.pointerInput(Unit) {
            detectDragGestures(
                onDrag = { change, dragAmount ->
                    change.consume()
                    dragYaw += dragAmount.x * 0.55f
                    dragPitch -= dragAmount.y * 0.25f
                }
            )
        }
    } else Modifier

    Box(
        modifier = modifier
            .then(dragModifier)
            .drawBehind {
                // Pedestal glowing ring beneath floating phone
                val ringY = size.height * 0.91f
                drawOval(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            ElectricBlue.copy(alpha = 0.42f * glowPulse),
                            NeonCyan.copy(alpha = 0.16f),
                            Color.Transparent
                        ),
                        center = Offset(size.width / 2f, ringY),
                        radius = size.width * 0.48f
                    ),
                    topLeft = Offset(size.width * 0.12f, ringY - 22f),
                    size = Size(size.width * 0.76f, 44f)
                )
                drawOval(
                    color = NeonCyan.copy(alpha = 0.45f * glowPulse),
                    topLeft = Offset(size.width * 0.18f, ringY - 12f),
                    size = Size(size.width * 0.64f, 24f),
                    style = Stroke(width = 2.2f)
                )
            },
        contentAlignment = Alignment.Center
    ) {
        // The 3D rotated phone body
        Box(
            modifier = Modifier
                .size(width = 186.dp, height = 342.dp)
                .graphicsLayer {
                    translationY = floatOffset
                    rotationY = animatedYaw
                    rotationX = animatedPitch
                    cameraDistance = 14f * density
                }
        ) {
            // Draw body
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height
                val depthShift = -cos(Math.toRadians(normalizedYaw.toDouble())).toFloat() * 10f

                // Outer depth chassis slab
                drawRoundRect(
                    color = chassisColor.copy(alpha = 0.78f),
                    topLeft = Offset(depthShift.coerceAtLeast(-10f), 4f),
                    size = Size(w, h),
                    cornerRadius = CornerRadius(34.dp.toPx(), 34.dp.toPx())
                )

                // Main titanium frame
                drawRoundRect(
                    brush = Brush.linearGradient(
                        colors = listOf(edgeHighlight, chassisColor, edgeHighlight.copy(alpha = 0.65f))
                    ),
                    topLeft = Offset.Zero,
                    size = Size(w, h),
                    cornerRadius = CornerRadius(34.dp.toPx(), 34.dp.toPx())
                )

                if (!showingBackFace) {
                    // FRONT OLED DISPLAY
                    val inset = 7.dp.toPx()
                    drawRoundRect(
                        color = Color(0xFF050811),
                        topLeft = Offset(inset, inset),
                        size = Size(w - inset * 2, h - inset * 2),
                        cornerRadius = CornerRadius(28.dp.toPx(), 28.dp.toPx())
                    )
                    // Ambient glowing wallpaper
                    drawRoundRect(
                        brush = Brush.linearGradient(
                            colors = listOf(
                                Color(0xFF0B1C40),
                                ElectricBlue.copy(alpha = 0.55f),
                                PurpleAccent.copy(alpha = 0.42f),
                                Color(0xFF070F22)
                            ),
                            start = Offset(0f, 0f),
                            end = Offset(w, h)
                        ),
                        topLeft = Offset(inset + 3.dp.toPx(), inset + 3.dp.toPx()),
                        size = Size(w - (inset + 3.dp.toPx()) * 2, h - (inset + 3.dp.toPx()) * 2),
                        cornerRadius = CornerRadius(25.dp.toPx(), 25.dp.toPx())
                    )
                    // Diagonal specular glass sheen
                    drawLine(
                        brush = Brush.linearGradient(
                            listOf(Color.Transparent, Color.White.copy(alpha = 0.16f), Color.Transparent)
                        ),
                        start = Offset(w * 0.15f, h * 0.08f),
                        end = Offset(w * 0.85f, h * 0.92f),
                        strokeWidth = 42.dp.toPx()
                    )
                    // Glowing arc on screen
                    drawCircle(
                        brush = Brush.radialGradient(
                            listOf(NeonCyan.copy(alpha = 0.35f * glowPulse), Color.Transparent),
                            center = Offset(w * 0.5f, h * 0.44f),
                            radius = w * 0.44f
                        ),
                        radius = w * 0.44f,
                        center = Offset(w * 0.5f, h * 0.44f)
                    )
                    // Dynamic island pill
                    drawRoundRect(
                        color = Color.Black,
                        topLeft = Offset(w * 0.33f, 20.dp.toPx()),
                        size = Size(w * 0.34f, 15.dp.toPx()),
                        cornerRadius = CornerRadius(8.dp.toPx(), 8.dp.toPx())
                    )
                    // Speaker grille top
                    drawRoundRect(
                        color = Color(0xFF283754),
                        topLeft = Offset(w * 0.38f, 10.dp.toPx()),
                        size = Size(w * 0.24f, 3.dp.toPx()),
                        cornerRadius = CornerRadius(2.dp.toPx(), 2.dp.toPx())
                    )
                    // Bottom USB-C glow indicator
                    drawRoundRect(
                        color = NeonCyan.copy(alpha = 0.7f * glowPulse),
                        topLeft = Offset(w * 0.41f, h - 7.dp.toPx()),
                        size = Size(w * 0.18f, 4.dp.toPx()),
                        cornerRadius = CornerRadius(2.dp.toPx(), 2.dp.toPx())
                    )
                    // Gesture pill
                    drawRoundRect(
                        color = Color.White.copy(alpha = 0.65f),
                        topLeft = Offset(w * 0.32f, h - 20.dp.toPx()),
                        size = Size(w * 0.36f, 4.dp.toPx()),
                        cornerRadius = CornerRadius(2.dp.toPx(), 2.dp.toPx())
                    )
                } else {
                    // BACK PANEL
                    val inset = 4.dp.toPx()
                    drawRoundRect(
                        brush = Brush.linearGradient(
                            colors = listOf(
                                chassisColor.copy(alpha = 0.96f),
                                Color(0xFF141B2B),
                                chassisColor
                            )
                        ),
                        topLeft = Offset(inset, inset),
                        size = Size(w - inset * 2, h - inset * 2),
                        cornerRadius = CornerRadius(31.dp.toPx(), 31.dp.toPx())
                    )
                    // MagSafe ring hint
                    drawCircle(
                        color = edgeHighlight.copy(alpha = 0.22f),
                        radius = w * 0.22f,
                        center = Offset(w * 0.5f, h * 0.52f),
                        style = Stroke(width = 3.dp.toPx())
                    )
                    // Pro Camera Island
                    val islandSize = w * 0.44f
                    val islandTop = 20.dp.toPx()
                    val islandLeft = 18.dp.toPx()
                    drawRoundRect(
                        brush = Brush.linearGradient(
                            listOf(edgeHighlight.copy(alpha = 0.55f), Color(0xFF0E1422))
                        ),
                        topLeft = Offset(islandLeft, islandTop),
                        size = Size(islandSize, islandSize),
                        cornerRadius = CornerRadius(20.dp.toPx(), 20.dp.toPx())
                    )
                    // Triple sapphire lenses
                    val lensCenters = listOf(
                        Offset(islandLeft + islandSize * 0.29f, islandTop + islandSize * 0.29f),
                        Offset(islandLeft + islandSize * 0.29f, islandTop + islandSize * 0.72f),
                        Offset(islandLeft + islandSize * 0.71f, islandTop + islandSize * 0.50f)
                    )
                    lensCenters.forEach { lc ->
                        drawCircle(Color(0xFF050812), radius = 15.dp.toPx(), center = lc)
                        drawCircle(edgeHighlight.copy(alpha = 0.7f), radius = 15.dp.toPx(), center = lc, style = Stroke(2.dp.toPx()))
                        drawCircle(
                            brush = Brush.radialGradient(listOf(ElectricBlue.copy(alpha = 0.75f), Color(0xFF0B0E24))),
                            radius = 9.dp.toPx(),
                            center = lc
                        )
                        drawCircle(Color.White.copy(alpha = 0.65f), radius = 2.5.dp.toPx(), center = lc + Offset(-3f, -3f))
                    }
                    // Flash LED
                    drawCircle(Color(0xFFFFEAB0), radius = 4.5.dp.toPx(), center = Offset(islandLeft + islandSize * 0.72f, islandTop + islandSize * 0.22f))
                }

                // Highlight selected diagnosis region with glowing neon frame
                if (selectedDiagnosisArea != null) {
                    val hlColor = NeonCyan
                    when (selectedDiagnosisArea) {
                        DiagnosisArea.DISPLAY -> if (!showingBackFace) {
                            drawRoundRect(
                                color = hlColor.copy(alpha = 0.75f * glowPulse),
                                topLeft = Offset(10.dp.toPx(), 10.dp.toPx()),
                                size = Size(w - 20.dp.toPx(), h - 20.dp.toPx()),
                                cornerRadius = CornerRadius(24.dp.toPx(), 24.dp.toPx()),
                                style = Stroke(width = 3.5.dp.toPx())
                            )
                        }
                        DiagnosisArea.CAMERA -> {
                            drawRoundRect(
                                color = PurpleAccent.copy(alpha = 0.9f * glowPulse),
                                topLeft = Offset(14.dp.toPx(), 16.dp.toPx()),
                                size = Size(w * 0.50f, w * 0.50f),
                                cornerRadius = CornerRadius(22.dp.toPx(), 22.dp.toPx()),
                                style = Stroke(width = 3.5.dp.toPx())
                            )
                        }
                        DiagnosisArea.BATTERY -> {
                            drawRoundRect(
                                brush = Brush.verticalGradient(listOf(EmeraldSuccess, NeonCyan)),
                                topLeft = Offset(w * 0.20f, h * 0.34f),
                                size = Size(w * 0.60f, h * 0.36f),
                                cornerRadius = CornerRadius(18.dp.toPx(), 18.dp.toPx()),
                                style = Stroke(width = 3.5.dp.toPx())
                            )
                        }
                        DiagnosisArea.CHARGING_PORT -> {
                            drawRoundRect(
                                color = NeonCyan,
                                topLeft = Offset(w * 0.24f, h - 28.dp.toPx()),
                                size = Size(w * 0.52f, 26.dp.toPx()),
                                cornerRadius = CornerRadius(12.dp.toPx(), 12.dp.toPx()),
                                style = Stroke(width = 3.5.dp.toPx())
                            )
                        }
                        DiagnosisArea.SPEAKER -> {
                            drawRoundRect(
                                color = NeonCyan,
                                topLeft = Offset(w * 0.22f, 4.dp.toPx()),
                                size = Size(w * 0.56f, 26.dp.toPx()),
                                cornerRadius = CornerRadius(12.dp.toPx(), 12.dp.toPx()),
                                style = Stroke(width = 3.5.dp.toPx())
                            )
                        }
                        DiagnosisArea.BACK_PANEL -> {
                            drawRoundRect(
                                color = ElectricBlue.copy(alpha = 0.9f * glowPulse),
                                topLeft = Offset(6.dp.toPx(), 6.dp.toPx()),
                                size = Size(w - 12.dp.toPx(), h - 12.dp.toPx()),
                                cornerRadius = CornerRadius(30.dp.toPx(), 30.dp.toPx()),
                                style = Stroke(width = 4.dp.toPx())
                            )
                        }
                    }
                }
            }

            // Subtle floating center badge on front face when not in diagnosis
            if (!showingBackFace && onSelectDiagnosisArea == null) {
                Column(
                    modifier = Modifier.align(Alignment.Center),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "FIXORA",
                        style = MaterialTheme.typography.labelLarge.copy(color = Color.White.copy(alpha = 0.94f))
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = modelBadgeText,
                        style = MaterialTheme.typography.labelSmall.copy(color = Color(0xFF7BE7FF))
                    )
                }
            }
        }

        // Interactive hotspot pins when in Diagnosis mode
        if (onSelectDiagnosisArea != null) {
            val hotspots = listOf(
                Triple(DiagnosisArea.SPEAKER, -66 to -135, "Speaker"),
                Triple(DiagnosisArea.CAMERA, 64 to -108, "Camera"),
                Triple(DiagnosisArea.DISPLAY, -78 to -24, "Display"),
                Triple(DiagnosisArea.BATTERY, 74 to 14, "Battery"),
                Triple(DiagnosisArea.BACK_PANEL, -72 to 82, "Back"),
                Triple(DiagnosisArea.CHARGING_PORT, 60 to 132, "Port")
            )
            hotspots.forEach { (area, coords, shortName) ->
                val isSelected = area == selectedDiagnosisArea
                Box(
                    modifier = Modifier
                        .offset {
                            IntOffset(
                                x = (coords.first.dp.toPx()).roundToInt(),
                                y = (coords.second.dp.toPx() + floatOffset * 0.5f).roundToInt()
                            )
                        }
                        .clip(RoundedCornerShape(50))
                        .background(
                            if (isSelected) ElectricBlue else Color(0xF5FFFFFF)
                        )
                        .border(
                            width = if (isSelected) 2.dp else 1.dp,
                            color = if (isSelected) Color.White else ElectricBlue.copy(alpha = 0.45f),
                            shape = RoundedCornerShape(50)
                        )
                        .testTag("hotspot_${area.name.lowercase()}")
                        .clickable { onSelectDiagnosisArea(area) }
                        .padding(horizontal = 11.dp, vertical = 6.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = shortName,
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = if (isSelected) Color.White else PremiumWhite
                        )
                    )
                }
            }
        }
    }
}
