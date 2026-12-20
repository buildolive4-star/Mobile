package com.example.ui.screens

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.components.GamingLaptopGlbViewer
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
        animationSpec = tween(durationMillis = 3600, easing = FastOutSlowInEasing),
        label = "splash_progress"
    )

    val infinite = rememberInfiniteTransition(label = "splash_anim")
    val ringSpin by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(7500, easing = LinearEasing), RepeatMode.Restart),
        label = "ring_spin"
    )
    val logoYaw by infinite.animateFloat(
        initialValue = -10f,
        targetValue = 10f,
        animationSpec = infiniteRepeatable(tween(2800, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "logo_yaw"
    )

    LaunchedEffect(Unit) {
        progressTarget = 1f
        delay(4200L)
        onFinished()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(horizontal = 20.dp, vertical = 18.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // New AUR Gold Crown Emblem floating in 3D
            Box(
                modifier = Modifier
                    .graphicsLayer {
                        rotationY = logoYaw
                        cameraDistance = 12f * density
                    }
                    .size(86.dp)
                    .shadow(18.dp, CircleShape, ambientColor = PurpleAccent.copy(alpha = 0.45f), spotColor = ElectricBlue.copy(alpha = 0.45f))
                    .clip(CircleShape)
                    .border(2.5.dp, Brush.linearGradient(listOf(Color(0xFFFDE047), ElectricBlue, PurpleAccent)), CircleShape)
            ) {
                Image(
                    painter = painterResource(R.drawable.ic_aur_logo),
                    contentDescription = "App logo",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }

            Spacer(Modifier.height(10.dp))

            Text(
                text = "AUR",
                style = MaterialTheme.typography.displayLarge.copy(
                    color = PremiumWhite,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 5.sp
                )
            )
            Text(
                text = "Ultra-3D Laptop Repair & Tech Care",
                style = MaterialTheme.typography.titleSmall.copy(
                    color = PurpleAccent,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 0.5.sp
                )
            )

            Spacer(Modifier.height(16.dp))

            // Real Interactive 3D Gaming Laptop GLB Showcase inside Rotating Neon Rings
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(290.dp),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.size(280.dp)) {
                    val cx = size.width / 2f
                    val cy = size.height / 2f
                    val r1 = size.minDimension * 0.48f
                    val r2 = size.minDimension * 0.42f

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
                    rotate(degrees = -ringSpin * 1.35f, pivot = Offset(cx, cy)) {
                        drawArc(
                            brush = Brush.sweepGradient(listOf(Color(0xFFFDE047), VibrantOrange, PurpleAccent, Color.Transparent)),
                            startAngle = 35f,
                            sweepAngle = 200f,
                            useCenter = false,
                            style = Stroke(width = 4.5f, cap = StrokeCap.Round),
                            topLeft = Offset(cx - r2, cy - r2),
                            size = androidx.compose.ui.geometry.Size(r2 * 2f, r2 * 2f)
                        )
                    }
                    for (i in 0..7) {
                        val a = Math.toRadians((ringSpin + i * 45).toDouble())
                        val rad = if (i % 2 == 0) r1 else r2
                        val px = cx + (cos(a) * rad).toFloat()
                        val py = cy + (sin(a) * rad).toFloat()
                        val col = when (i % 4) {
                            0 -> ElectricBlue
                            1 -> Color(0xFFF59E0B)
                            2 -> PurpleAccent
                            else -> NeonCyan
                        }
                        drawCircle(col, radius = if (i % 2 == 0) 6.5f else 4.5f, center = Offset(px, py))
                    }
                }

                // Tilted 3D gyroscopic orbital ring
                Canvas(
                    modifier = Modifier
                        .size(300.dp)
                        .graphicsLayer {
                            rotationX = 68f
                            rotationZ = ringSpin * 0.4f
                            cameraDistance = 12f * density
                        }
                ) {
                    val cx = size.width / 2f
                    val cy = size.height / 2f
                    val rad = size.minDimension * 0.48f
                    drawCircle(
                        brush = Brush.sweepGradient(listOf(Color(0xFFFDE047), ElectricBlue, PurpleAccent, NeonCyan, Color(0xFFFDE047))),
                        radius = rad,
                        center = Offset(cx, cy),
                        style = Stroke(width = 8f)
                    )
                }

                // Live GLB 3D Gaming Laptop Model!
                Surface(
                    color = Color.White.copy(alpha = 0.70f),
                    shape = RoundedCornerShape(30.dp),
                    border = BorderStroke(1.5.dp, Color.White),
                    shadowElevation = 20.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(256.dp)
                        .graphicsLayer {
                            rotationX = 2f
                            cameraDistance = 16f * density
                        }
                ) {
                    GamingLaptopGlbViewer(
                        height = 256.dp,
                        autoRotate = true,
                        interactive = true,
                        cameraOrbit = "-28deg 72deg 108%",
                        rotationSpeed = "28deg",
                        accentColor = ElectricBlue
                    )
                }
            }

            Spacer(Modifier.height(18.dp))

            // Smooth Gradient Progress Bar
            Column(
                modifier = Modifier.fillMaxWidth(0.84f),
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
                            .fillMaxWidth(progress.coerceIn(0.06f, 1f))
                            .height(8.dp)
                            .clip(RoundedCornerShape(50))
                            .background(Brush.horizontalGradient(listOf(ElectricBlue, PurpleAccent, NeonCyan, VibrantOrange)))
                    )
                }
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Loading live 3D workspace...",
                        style = MaterialTheme.typography.bodySmall.copy(color = MistText)
                    )
                    Text(
                        text = "${(progress * 100).toInt()}%",
                        style = MaterialTheme.typography.labelMedium.copy(color = ElectricBlue, fontWeight = FontWeight.SemiBold)
                    )
                }
            }

            Spacer(Modifier.height(18.dp))

            // Instant Enter AUR 3D Extruded CTA Button
            Box(
                modifier = Modifier
                    .height(52.dp)
                    .shadow(16.dp, RoundedCornerShape(50), ambientColor = ElectricBlue.copy(alpha = 0.5f), spotColor = PurpleAccent.copy(alpha = 0.5f))
                    .clip(RoundedCornerShape(50))
                    .background(Color(0xFF1E3A8A))
                    .padding(bottom = 4.dp)
                    .clip(RoundedCornerShape(50))
                    .background(Brush.horizontalGradient(listOf(ElectricBlue, PurpleAccent, NeonCyan)))
                    .border(1.2.dp, Color.White.copy(alpha = 0.55f), RoundedCornerShape(50))
                    .testTag("splash_enter_app_button")
                    .clickable(onClick = onFinished)
                    .padding(horizontal = 30.dp),
                contentAlignment = Alignment.Center
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "Enter AUR 3D",
                        style = MaterialTheme.typography.labelLarge.copy(
                            color = PureWhiteInk,
                            fontWeight = FontWeight.Bold
                        )
                    )
                    Spacer(Modifier.width(8.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                        contentDescription = null,
                        tint = PureWhiteInk,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}
