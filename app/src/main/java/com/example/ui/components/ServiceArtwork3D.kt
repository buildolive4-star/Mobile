package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import com.example.model.ServiceKind
import com.example.ui.theme.AmberHighlight
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.PurpleAccent
import kotlin.math.cos
import kotlin.math.sin

/**
 * Bespoke futuristic 3D Canvas artwork for all 8 FIXORA service categories.
 */
@Composable
fun ServiceArtwork3D(
    kind: ServiceKind,
    modifier: Modifier = Modifier,
    animate: Boolean = true
) {
    val infinite = rememberInfiniteTransition(label = "srv_art_$kind")
    val pulse by if (animate) {
        infinite.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(2600, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "pulse"
        )
    } else {
        androidx.compose.runtime.remember { androidx.compose.runtime.mutableFloatStateOf(0.5f) }
    }
    val spin by if (animate) {
        infinite.animateFloat(
            initialValue = 0f,
            targetValue = 360f,
            animationSpec = infiniteRepeatable(
                animation = tween(9000, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "spin"
        )
    } else {
        androidx.compose.runtime.remember { androidx.compose.runtime.mutableFloatStateOf(0f) }
    }

    Canvas(modifier = modifier) {
        when (kind) {
            ServiceKind.DISPLAY -> drawDisplayRepair3D(pulse)
            ServiceKind.BATTERY -> drawBattery3D(pulse)
            ServiceKind.CHARGING -> drawCharging3D(pulse)
            ServiceKind.CAMERA -> drawCameraLens3D(pulse, spin)
            ServiceKind.SPEAKER -> drawSpeakerWaves3D(pulse)
            ServiceKind.WATER_DAMAGE -> drawWaterDamage3D(pulse)
            ServiceKind.MOTHERBOARD -> drawMotherboard3D(pulse)
            ServiceKind.SOFTWARE -> drawSoftwareCircuit3D(pulse, spin)
        }
    }
}

private fun DrawScope.drawDisplayRepair3D(pulse: Float) {
    val w = size.width
    val h = size.height
    val cx = w / 2f
    val cy = h / 2f

    // Back glow halo
    drawCircle(
        brush = Brush.radialGradient(
            listOf(NeonCyan.copy(alpha = 0.36f + 0.14f * pulse), Color.Transparent),
            center = Offset(cx, cy),
            radius = w * 0.56f
        ),
        radius = w * 0.56f,
        center = Offset(cx, cy)
    )

    rotate(-14f, pivot = Offset(cx, cy)) {
        val pw = w * 0.44f
        val ph = h * 0.72f
        val left = cx - pw / 2f
        val top = cy - ph / 2f + (pulse - 0.5f) * 6f

        // 3D depth edge
        drawRoundRect(
            color = Color(0xFF1F3868),
            topLeft = Offset(left + 5f, top + 6f),
            size = Size(pw, ph),
            cornerRadius = CornerRadius(14f, 14f)
        )
        // Titanium chassis
        drawRoundRect(
            brush = Brush.linearGradient(
                listOf(Color(0xFF5674A8), Color(0xFF141E34), NeonCyan.copy(alpha = 0.65f))
            ),
            topLeft = Offset(left, top),
            size = Size(pw, ph),
            cornerRadius = CornerRadius(14f, 14f)
        )
        // Glass OLED panel
        drawRoundRect(
            brush = Brush.linearGradient(
                listOf(Color(0xFF0A244D), ElectricBlue.copy(alpha = 0.75f), Color(0xFF091224)),
                start = Offset(left, top),
                end = Offset(left + pw, top + ph)
            ),
            topLeft = Offset(left + 4f, top + 4f),
            size = Size(pw - 8f, ph - 8f),
            cornerRadius = CornerRadius(11f, 11f)
        )
        // Glowing fracture web
        val impact = Offset(left + pw * 0.32f, top + ph * 0.34f)
        val crackTargets = listOf(
            Offset(left + 4f, top + 12f),
            Offset(left + pw * 0.78f, top + 6f),
            Offset(left + pw - 5f, top + ph * 0.45f),
            Offset(left + pw * 0.56f, top + ph * 0.85f),
            Offset(left + 5f, top + ph * 0.68f)
        )
        crackTargets.forEach { end ->
            drawLine(
                color = NeonCyan.copy(alpha = 0.92f),
                start = impact,
                end = end,
                strokeWidth = 2.2f,
                cap = StrokeCap.Round
            )
            val mid = Offset((impact.x + end.x) / 2f, (impact.y + end.y) / 2f)
            drawLine(
                color = Color.White.copy(alpha = 0.65f),
                start = mid,
                end = Offset(mid.x + 8f, mid.y - 6f),
                strokeWidth = 1.2f
            )
        }
        drawCircle(
            color = Color.White,
            radius = 3.5f + 2f * pulse,
            center = impact
        )
        // Dynamic island
        drawRoundRect(
            color = Color.Black,
            topLeft = Offset(cx - pw * 0.14f, top + 10f),
            size = Size(pw * 0.28f, 6f),
            cornerRadius = CornerRadius(3f, 3f)
        )
    }
    // Floating glass shards
    drawCircle(NeonCyan.copy(alpha = 0.7f), radius = 3.5f, center = Offset(w * 0.22f, h * (0.28f + 0.05f * pulse)))
    drawCircle(Color.White.copy(alpha = 0.55f), radius = 2.5f, center = Offset(w * 0.82f, h * (0.68f - 0.05f * pulse)))
}

private fun DrawScope.drawBattery3D(pulse: Float) {
    val w = size.width
    val h = size.height
    val cx = w / 2f
    val cy = h / 2f

    drawCircle(
        brush = Brush.radialGradient(
            listOf(EmeraldSuccess.copy(alpha = 0.34f + 0.15f * pulse), Color.Transparent),
            center = Offset(cx, cy),
            radius = w * 0.55f
        ),
        radius = w * 0.55f,
        center = Offset(cx, cy)
    )

    val bw = w * 0.42f
    val bh = h * 0.64f
    val left = cx - bw / 2f
    val top = cy - bh / 2f + 4f + (pulse - 0.5f) * 5f

    // Terminal cap
    drawRoundRect(
        brush = Brush.horizontalGradient(listOf(Color(0xFF476385), Color(0xFFB5E6FF), Color(0xFF283E5E))),
        topLeft = Offset(cx - bw * 0.24f, top - 9f),
        size = Size(bw * 0.48f, 12f),
        cornerRadius = CornerRadius(4f, 4f)
    )
    // Outer glass body
    drawRoundRect(
        brush = Brush.horizontalGradient(listOf(Color(0xFF132238), Color(0xFF243B5C), Color(0xFF0E182B))),
        topLeft = Offset(left, top),
        size = Size(bw, bh),
        cornerRadius = CornerRadius(14f, 14f)
    )
    drawRoundRect(
        brush = Brush.linearGradient(listOf(EmeraldSuccess.copy(alpha = 0.7f), NeonCyan.copy(alpha = 0.4f))),
        topLeft = Offset(left, top),
        size = Size(bw, bh),
        cornerRadius = CornerRadius(14f, 14f),
        style = Stroke(width = 2.5f)
    )
    // Energy liquid fill
    val fillFrac = 0.62f + 0.24f * pulse
    val fillH = (bh - 14f) * fillFrac
    drawRoundRect(
        brush = Brush.verticalGradient(listOf(NeonCyan, EmeraldSuccess, Color(0xFF0B9E6A))),
        topLeft = Offset(left + 6f, top + bh - 7f - fillH),
        size = Size(bw - 12f, fillH),
        cornerRadius = CornerRadius(9f, 9f)
    )
    // Glowing lightning bolt
    val bolt = Path().apply {
        moveTo(cx + 4f, cy - 18f)
        lineTo(cx - 10f, cy + 2f)
        lineTo(cx + 1f, cy + 2f)
        lineTo(cx - 5f, cy + 22f)
        lineTo(cx + 12f, cy - 2f)
        lineTo(cx + 1f, cy - 2f)
        close()
    }
    drawPath(bolt, color = Color.White)
    // Energy rings
    drawCircle(
        color = EmeraldSuccess.copy(alpha = 0.45f * (1f - pulse)),
        radius = w * (0.28f + 0.2f * pulse),
        center = Offset(cx, cy),
        style = Stroke(width = 2f)
    )
}

private fun DrawScope.drawCharging3D(pulse: Float) {
    val w = size.width
    val h = size.height
    val cx = w / 2f
    val cy = h / 2f

    drawCircle(
        brush = Brush.radialGradient(
            listOf(ElectricBlue.copy(alpha = 0.42f), Color.Transparent),
            center = Offset(cx, cy),
            radius = w * 0.56f
        ),
        radius = w * 0.56f,
        center = Offset(cx, cy)
    )

    rotate(-28f, pivot = Offset(cx, cy)) {
        // Metallic USB-C tip
        drawRoundRect(
            brush = Brush.horizontalGradient(listOf(Color(0xFF6B85AD), Color.White, Color(0xFF3E557A))),
            topLeft = Offset(cx - w * 0.11f, cy - h * 0.34f),
            size = Size(w * 0.22f, h * 0.18f),
            cornerRadius = CornerRadius(6f, 6f)
        )
        // Pin slit
        drawRoundRect(
            color = NeonCyan,
            topLeft = Offset(cx - w * 0.055f, cy - h * 0.29f),
            size = Size(w * 0.11f, 6f),
            cornerRadius = CornerRadius(3f, 3f)
        )
        // Anodized connector body
        drawRoundRect(
            brush = Brush.verticalGradient(listOf(Color(0xFF287BFF), Color(0xFF162544), Color(0xFF0E1830))),
            topLeft = Offset(cx - w * 0.16f, cy - h * 0.16f),
            size = Size(w * 0.32f, h * 0.34f),
            cornerRadius = CornerRadius(12f, 12f)
        )
        drawRoundRect(
            color = NeonCyan.copy(alpha = 0.65f),
            topLeft = Offset(cx - w * 0.16f, cy - h * 0.16f),
            size = Size(w * 0.32f, h * 0.34f),
            cornerRadius = CornerRadius(12f, 12f),
            style = Stroke(2f)
        )
        // Glowing power band
        drawRoundRect(
            color = NeonCyan.copy(alpha = 0.65f + 0.35f * pulse),
            topLeft = Offset(cx - w * 0.11f, cy - h * 0.01f),
            size = Size(w * 0.22f, 5f),
            cornerRadius = CornerRadius(2.5f, 2.5f)
        )
        // Cable tail
        drawLine(
            brush = Brush.verticalGradient(listOf(Color(0xFF314D80), PurpleAccent.copy(alpha = 0.7f))),
            start = Offset(cx, cy + h * 0.18f),
            end = Offset(cx, cy + h * 0.44f),
            strokeWidth = 10f,
            cap = StrokeCap.Round
        )
    }

    // Power spark dots at tip
    drawCircle(NeonCyan.copy(alpha = 0.85f), radius = 3.5f + 2f * pulse, center = Offset(cx - 18f, cy - 28f))
    drawCircle(Color.White.copy(alpha = 0.9f), radius = 2.5f, center = Offset(cx + 8f, cy - 34f))
}

private fun DrawScope.drawCameraLens3D(pulse: Float, spin: Float) {
    val w = size.width
    val h = size.height
    val cx = w / 2f
    val cy = h / 2f
    val r = minOf(w, h) * 0.36f

    drawCircle(
        brush = Brush.radialGradient(
            listOf(PurpleAccent.copy(alpha = 0.38f), Color.Transparent),
            center = Offset(cx, cy),
            radius = w * 0.56f
        ),
        radius = w * 0.56f,
        center = Offset(cx, cy)
    )

    // Titanium outer housing
    drawCircle(
        brush = Brush.linearGradient(listOf(Color(0xFF7B90B8), Color(0xFF141B2D), Color(0xFF5370A6))),
        radius = r,
        center = Offset(cx, cy)
    )
    drawCircle(
        color = Color(0xFF0A101E),
        radius = r * 0.82f,
        center = Offset(cx, cy)
    )
    // Cyan optics ring
    drawCircle(
        brush = Brush.sweepGradient(listOf(NeonCyan, PurpleAccent, ElectricBlue, NeonCyan)),
        radius = r * 0.74f,
        center = Offset(cx, cy),
        style = Stroke(width = 3.5f)
    )
    // Deep sapphire glass core
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(ElectricBlue.copy(alpha = 0.85f), Color(0xFF1D1047), Color(0xFF050814)),
            center = Offset(cx - r * 0.14f, cy - r * 0.14f),
            radius = r * 0.78f
        ),
        radius = r * 0.65f,
        center = Offset(cx, cy)
    )
    // Rotating aperture blades hint
    rotate(spin * 0.4f, pivot = Offset(cx, cy)) {
        for (i in 0 until 6) {
            val angle = Math.toRadians((i * 60).toDouble())
            val p1 = Offset(cx + (r * 0.25f * cos(angle)).toFloat(), cy + (r * 0.25f * sin(angle)).toFloat())
            val p2 = Offset(cx + (r * 0.55f * cos(angle + 0.4)).toFloat(), cy + (r * 0.55f * sin(angle + 0.4)).toFloat())
            drawLine(NeonCyan.copy(alpha = 0.45f), p1, p2, strokeWidth = 2f)
        }
    }
    // Inner reflection dot
    drawCircle(
        color = Color(0xFF060812),
        radius = r * 0.28f,
        center = Offset(cx, cy)
    )
    drawCircle(
        color = Color.White.copy(alpha = 0.75f + 0.2f * pulse),
        radius = r * 0.11f,
        center = Offset(cx - r * 0.24f, cy - r * 0.22f)
    )
    drawCircle(
        color = NeonCyan.copy(alpha = 0.7f),
        radius = r * 0.06f,
        center = Offset(cx + r * 0.22f, cy + r * 0.2f)
    )
}

private fun DrawScope.drawSpeakerWaves3D(pulse: Float) {
    val w = size.width
    val h = size.height
    val cx = w / 2f
    val cy = h / 2f

    drawCircle(
        brush = Brush.radialGradient(
            listOf(NeonCyan.copy(alpha = 0.30f), Color.Transparent),
            center = Offset(cx, cy),
            radius = w * 0.55f
        ),
        radius = w * 0.55f,
        center = Offset(cx, cy)
    )

    // Expanding sound rings
    for (i in 0..2) {
        val phase = (pulse + i * 0.33f) % 1f
        drawCircle(
            color = (if (i % 2 == 0) NeonCyan else PurpleAccent).copy(alpha = (1f - phase) * 0.65f),
            radius = w * (0.22f + phase * 0.28f),
            center = Offset(cx, cy),
            style = Stroke(width = 3f)
        )
    }

    // Speaker metallic cone
    drawCircle(
        brush = Brush.linearGradient(listOf(Color(0xFF4B6694), Color(0xFF10182B))),
        radius = minOf(w, h) * 0.27f,
        center = Offset(cx, cy)
    )
    drawCircle(
        brush = Brush.radialGradient(listOf(ElectricBlue, Color(0xFF0A1226))),
        radius = minOf(w, h) * 0.19f,
        center = Offset(cx, cy)
    )
    drawCircle(
        color = NeonCyan,
        radius = minOf(w, h) * (0.08f + 0.015f * pulse),
        center = Offset(cx, cy)
    )
}

private fun DrawScope.drawWaterDamage3D(pulse: Float) {
    val w = size.width
    val h = size.height
    val cx = w / 2f
    val cy = h / 2f

    drawCircle(
        brush = Brush.radialGradient(
            listOf(ElectricBlue.copy(alpha = 0.38f), Color.Transparent),
            center = Offset(cx, cy),
            radius = w * 0.56f
        ),
        radius = w * 0.56f,
        center = Offset(cx, cy)
    )

    // Center glossy droplet
    val drop = Path().apply {
        moveTo(cx, cy - h * 0.32f)
        cubicTo(
            cx + w * 0.26f, cy - h * 0.04f,
            cx + w * 0.28f, cy + h * 0.28f,
            cx, cy + h * 0.32f
        )
        cubicTo(
            cx - w * 0.28f, cy + h * 0.28f,
            cx - w * 0.26f, cy - h * 0.04f,
            cx, cy - h * 0.32f
        )
        close()
    }
    drawPath(
        path = drop,
        brush = Brush.linearGradient(
            listOf(NeonCyan.copy(alpha = 0.92f), ElectricBlue, Color(0xFF0B2C66)),
            start = Offset(cx - 25f, cy - 30f),
            end = Offset(cx + 25f, cy + 35f)
        )
    )
    drawPath(drop, color = Color.White.copy(alpha = 0.45f), style = Stroke(width = 2f))
    // Specular highlight arc
    drawCircle(
        color = Color.White.copy(alpha = 0.78f),
        radius = w * 0.055f,
        center = Offset(cx - w * 0.08f, cy + h * 0.05f)
    )
    // Floating satellite droplets
    drawCircle(NeonCyan.copy(alpha = 0.85f), radius = 6f, center = Offset(w * 0.22f, h * (0.34f + 0.06f * pulse)))
    drawCircle(ElectricBlue.copy(alpha = 0.9f), radius = 8f, center = Offset(w * 0.79f, h * (0.40f - 0.06f * pulse)))
    drawCircle(Color.White.copy(alpha = 0.7f), radius = 4f, center = Offset(w * 0.74f, h * (0.72f + 0.04f * pulse)))
}

private fun DrawScope.drawMotherboard3D(pulse: Float) {
    val w = size.width
    val h = size.height
    val cx = w / 2f
    val cy = h / 2f

    drawCircle(
        brush = Brush.radialGradient(
            listOf(AmberHighlight.copy(alpha = 0.24f), ElectricBlue.copy(alpha = 0.18f), Color.Transparent),
            center = Offset(cx, cy),
            radius = w * 0.56f
        ),
        radius = w * 0.56f,
        center = Offset(cx, cy)
    )

    // Gold pins
    val chipSize = minOf(w, h) * 0.46f
    val left = cx - chipSize / 2f
    val top = cy - chipSize / 2f
    val pinStep = chipSize / 5f
    for (i in 0..4) {
        val offset = pinStep * (i + 0.5f)
        drawLine(AmberHighlight, Offset(left - 12f, top + offset), Offset(left, top + offset), strokeWidth = 3f, cap = StrokeCap.Round)
        drawLine(AmberHighlight, Offset(left + chipSize, top + offset), Offset(left + chipSize + 12f, top + offset), strokeWidth = 3f, cap = StrokeCap.Round)
        drawLine(NeonCyan, Offset(left + offset, top - 12f), Offset(left + offset, top), strokeWidth = 3f, cap = StrokeCap.Round)
        drawLine(NeonCyan, Offset(left + offset, top + chipSize), Offset(left + offset, top + chipSize + 12f), strokeWidth = 3f, cap = StrokeCap.Round)
    }

    // PCB chip slab
    drawRoundRect(
        brush = Brush.linearGradient(listOf(Color(0xFF1D3354), Color(0xFF0A1426))),
        topLeft = Offset(left, top),
        size = Size(chipSize, chipSize),
        cornerRadius = CornerRadius(10f, 10f)
    )
    drawRoundRect(
        brush = Brush.linearGradient(listOf(AmberHighlight, ElectricBlue, NeonCyan)),
        topLeft = Offset(left, top),
        size = Size(chipSize, chipSize),
        cornerRadius = CornerRadius(10f, 10f),
        style = Stroke(width = 2.5f)
    )
    // Inner processor die glow
    drawRoundRect(
        brush = Brush.linearGradient(listOf(ElectricBlue.copy(alpha = 0.7f + 0.25f * pulse), PurpleAccent)),
        topLeft = Offset(cx - chipSize * 0.24f, cy - chipSize * 0.24f),
        size = Size(chipSize * 0.48f, chipSize * 0.48f),
        cornerRadius = CornerRadius(6f, 6f)
    )
    drawCircle(Color.White.copy(alpha = 0.7f * pulse + 0.25f), radius = 4f, center = Offset(cx, cy))
}

private fun DrawScope.drawSoftwareCircuit3D(pulse: Float, spin: Float) {
    val w = size.width
    val h = size.height
    val cx = w / 2f
    val cy = h / 2f

    drawCircle(
        brush = Brush.radialGradient(
            listOf(PurpleAccent.copy(alpha = 0.36f), Color.Transparent),
            center = Offset(cx, cy),
            radius = w * 0.56f
        ),
        radius = w * 0.56f,
        center = Offset(cx, cy)
    )

    // Orbiting hologram ring
    rotate(spin * 0.35f, pivot = Offset(cx, cy)) {
        drawArc(
            brush = Brush.sweepGradient(listOf(PurpleAccent, NeonCyan, EmeraldSuccess, PurpleAccent)),
            startAngle = 0f,
            sweepAngle = 290f,
            useCenter = false,
            topLeft = Offset(cx - w * 0.34f, cy - w * 0.34f),
            size = Size(w * 0.68f, w * 0.68f),
            style = Stroke(width = 3.5f, cap = StrokeCap.Round)
        )
    }

    // Neural cube core
    val r = minOf(w, h) * 0.23f
    val hex = Path().apply {
        for (i in 0 until 6) {
            val a = Math.toRadians((i * 60 - 30).toDouble())
            val px = cx + (r * cos(a)).toFloat()
            val py = cy + (r * sin(a)).toFloat()
            if (i == 0) moveTo(px, py) else lineTo(px, py)
        }
        close()
    }
    drawPath(hex, brush = Brush.linearGradient(listOf(PurpleAccent, ElectricBlue, NeonCyan)))
    drawPath(hex, color = Color.White.copy(alpha = 0.65f), style = Stroke(2f))
    // Nodes around core
    for (i in 0 until 6) {
        val a = Math.toRadians((i * 60 - 30).toDouble())
        val node = Offset(cx + (r * 1.4f * cos(a)).toFloat(), cy + (r * 1.4f * sin(a)).toFloat())
        drawCircle(
            color = if (i % 2 == 0) NeonCyan else EmeraldSuccess,
            radius = 3.5f + 1.5f * pulse,
            center = node
        )
    }
}
