package com.example.ui.screens

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.components.GlassSheenOverlay
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.MistText
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.PremiumWhite
import com.example.ui.theme.PureWhiteInk
import com.example.ui.theme.PurpleAccent
import com.example.ui.theme.SoftPink
import com.example.ui.theme.VibrantOrange
import kotlinx.coroutines.delay
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun SplashScreen(onFinished: () -> Unit) {
    var progressTarget by remember { mutableFloatStateOf(0f) }
    val progress by animateFloatAsState(
        targetValue = progressTarget,
        animationSpec = tween(durationMillis = 2000, easing = FastOutSlowInEasing),
        label = "splash_progress"
    )

    val infinite = rememberInfiniteTransition(label = "splash_anim")
    val ringSpin by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(7500, easing = LinearEasing), RepeatMode.Restart),
        label = "ring_spin"
    )
    val floatY by infinite.animateFloat(
        initialValue = -7f,
        targetValue = 7f,
        animationSpec = infiniteRepeatable(tween(2400, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "float_laptop"
    )
    val logoYaw by infinite.animateFloat(
        initialValue = -12f,
        targetValue = 12f,
        animationSpec = infiniteRepeatable(tween(3000, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "logo_yaw"
    )

    LaunchedEffect(Unit) {
        progressTarget = 1f
        delay(2250L)
        onFinished()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Rotating FIXORA 3D Emblem
            Box(
                modifier = Modifier
                    .graphicsLayer {
                        rotationY = logoYaw
                        cameraDistance = 12f * density
                    }
                    .shadow(16.dp, RoundedCornerShape(22.dp), ambientColor = PurpleAccent.copy(alpha = 0.4f), spotColor = ElectricBlue.copy(alpha = 0.4f))
                    .size(68.dp)
                    .clip(RoundedCornerShape(22.dp))
                    .background(Brush.linearGradient(listOf(ElectricBlue, PurpleAccent, NeonCyan))),
                contentAlignment = Alignment.Center
            ) {
                GlassSheenOverlay(durationMs = 2600, alpha = 0.35f)
                Text(
                    text = "F",
                    style = MaterialTheme.typography.displayMedium.copy(
                        color = PureWhiteInk,
                        fontWeight = FontWeight.Bold
                    )
                )
            }

            Spacer(Modifier.height(26.dp))

            // Hero Floating Laptop with Colorful Neon Energy Rings
            Box(
                modifier = Modifier.size(290.dp),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val cx = size.width / 2f
                    val cy = size.height / 2f
                    val r1 = size.minDimension * 0.47f
                    val r2 = size.minDimension * 0.41f

                    rotate(degrees = ringSpin, pivot = Offset(cx, cy)) {
                        drawArc(
                            brush = Brush.sweepGradient(listOf(ElectricBlue, NeonCyan, PurpleAccent, SoftPink, VibrantOrange, ElectricBlue)),
                            startAngle = 0f,
                            sweepAngle = 290f,
                            useCenter = false,
                            style = Stroke(width = 7f, cap = StrokeCap.Round),
                            topLeft = Offset(cx - r1, cy - r1),
                            size = androidx.compose.ui.geometry.Size(r1 * 2f, r1 * 2f)
                        )
                    }
                    rotate(degrees = -ringSpin * 1.4f, pivot = Offset(cx, cy)) {
                        drawArc(
                            brush = Brush.sweepGradient(listOf(VibrantOrange, SoftPink, PurpleAccent, Color.Transparent)),
                            startAngle = 40f,
                            sweepAngle = 200f,
                            useCenter = false,
                            style = Stroke(width = 4.5f, cap = StrokeCap.Round),
                            topLeft = Offset(cx - r2, cy - r2),
                            size = androidx.compose.ui.geometry.Size(r2 * 2f, r2 * 2f)
                        )
                    }

                    // Orbiting luminous particles
                    for (i in 0..7) {
                        val a = Math.toRadians((ringSpin + i * 45).toDouble())
                        val rad = if (i % 2 == 0) r1 else r2
                        val px = cx + (cos(a) * rad).toFloat()
                        val py = cy + (sin(a) * rad).toFloat()
                        val col = when (i % 4) {
                            0 -> ElectricBlue
                            1 -> PurpleAccent
                            2 -> VibrantOrange
                            else -> NeonCyan
                        }
                        drawCircle(col, radius = if (i % 2 == 0) 7f else 5f, center = Offset(px, py))
                    }
                }

                Box(
                    modifier = Modifier
                        .size(216.dp)
                        .graphicsLayer { translationY = floatY * density }
                        .shadow(22.dp, CircleShape, ambientColor = ElectricBlue.copy(alpha = 0.35f), spotColor = PurpleAccent.copy(alpha = 0.35f))
                        .clip(CircleShape)
                        .background(Color.White)
                        .border(3.dp, Color.White, CircleShape)
                ) {
                    Image(
                        painter = painterResource(R.drawable.img_laptop_splash_1797751493626),
                        contentDescription = "Floating 3D laptop repair studio render",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    GlassSheenOverlay(durationMs = 3400, alpha = 0.25f)
                }
            }

            Spacer(Modifier.height(26.dp))

            Text(
                text = "FIXORA",
                style = MaterialTheme.typography.displayLarge.copy(
                    color = PremiumWhite,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 3.2.sp
                )
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = "Premium Laptop Repair & Tech Care",
                style = MaterialTheme.typography.titleSmall.copy(
                    color = PurpleAccent,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 0.4.sp
                )
            )
            Spacer(Modifier.height(28.dp))

            // Smooth Gradient Progress Bar
            Column(
                modifier = Modifier.fillMaxWidth(0.76f),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(50))
                        .background(Color(0xFFE2DDF5))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(progress.coerceIn(0.05f, 1f))
                            .height(8.dp)
                            .clip(RoundedCornerShape(50))
                            .background(Brush.horizontalGradient(listOf(ElectricBlue, PurpleAccent, NeonCyan, VibrantOrange)))
                    )
                }
                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Preparing diagnostics workspace...",
                        style = MaterialTheme.typography.bodySmall.copy(color = MistText)
                    )
                    Text(
                        text = "${(progress * 100).toInt()}%",
                        style = MaterialTheme.typography.labelMedium.copy(color = ElectricBlue, fontWeight = FontWeight.SemiBold)
                    )
                }
            }
        }
    }
}
