package com.example.ui.screens

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.ViewInAr
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.components.GlassSheenOverlay
import com.example.ui.components.tactileClickable
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.MistText
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.PremiumWhite
import com.example.ui.theme.PureWhiteInk
import com.example.ui.theme.PurpleAccent
import com.example.ui.theme.SoftPink
import com.example.ui.theme.VibrantOrange

/**
 * Ultra-fast, zero-lag Welcome Screen powered by Nano Banana 3D studio art.
 * Launches instantaneously with zero WebView delay and invites the user in with a tactile,
 * haptic-enabled "Get Started" 3D CTA button.
 */
@Composable
fun SplashScreen(onFinished: () -> Unit) {
    val infinite = rememberInfiniteTransition(label = "welcome_ring")
    val ringSpin by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(9000, easing = LinearEasing), RepeatMode.Restart),
        label = "ring_spin"
    )
    val artFloat by infinite.animateFloat(
        initialValue = -5f,
        targetValue = 5f,
        animationSpec = infiniteRepeatable(tween(2600, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "art_float"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(horizontal = 18.dp, vertical = 14.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top Brand Crest (AUR Gold Crown + crisp identity)
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Box(
                    modifier = Modifier
                        .size(66.dp)
                        .shadow(14.dp, CircleShape, ambientColor = PurpleAccent.copy(alpha = 0.45f), spotColor = Color(0xFFF59E0B).copy(alpha = 0.35f))
                        .clip(CircleShape)
                        .border(2.2.dp, Brush.linearGradient(listOf(Color(0xFFFDE047), ElectricBlue, PurpleAccent)), CircleShape)
                ) {
                    Image(
                        painter = painterResource(R.drawable.ic_aur_logo),
                        contentDescription = "AUR logo",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "AUR",
                    style = MaterialTheme.typography.headlineLarge.copy(
                        color = PremiumWhite,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 5.sp
                    )
                )
                Text(
                    text = "Next-Gen 3D Laptop Care",
                    style = MaterialTheme.typography.labelMedium.copy(
                        color = PurpleAccent,
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = 0.6.sp
                    )
                )
            }

            // Centerpiece: Instant Nano Banana 3D Welcome Showcase inside glowing orbital ring
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(vertical = 8.dp),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.size(310.dp)) {
                    val cx = size.width / 2f
                    val cy = size.height / 2f
                    val r1 = size.minDimension * 0.49f
                    rotate(degrees = ringSpin, pivot = Offset(cx, cy)) {
                        drawArc(
                            brush = Brush.sweepGradient(
                                listOf(ElectricBlue, NeonCyan, PurpleAccent, Color(0xFFFDE047), SoftPink, ElectricBlue)
                            ),
                            startAngle = 0f,
                            sweepAngle = 295f,
                            useCenter = false,
                            style = Stroke(width = 6f, cap = StrokeCap.Round),
                            topLeft = Offset(cx - r1, cy - r1),
                            size = androidx.compose.ui.geometry.Size(r1 * 2f, r1 * 2f)
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.92f)
                        .graphicsLayer { translationY = artFloat * density }
                        .shadow(22.dp, RoundedCornerShape(30.dp), ambientColor = ElectricBlue.copy(alpha = 0.35f), spotColor = PurpleAccent.copy(alpha = 0.35f))
                        .clip(RoundedCornerShape(30.dp))
                        .background(Color.White)
                        .border(
                            1.8.dp,
                            Brush.verticalGradient(listOf(Color.White, NeonCyan.copy(alpha = 0.55f), PurpleAccent.copy(alpha = 0.4f))),
                            RoundedCornerShape(30.dp)
                        )
                ) {
                    Image(
                        painter = painterResource(R.drawable.img_aur_welcome_art_1797757378730),
                        contentDescription = "Floating 3D gaming laptop inside orbital energy rings",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(340.dp)
                    )
                    GlassSheenOverlay(alpha = 0.14f)

                    // Floating top-left badge
                    Surface(
                        color = Color.White.copy(alpha = 0.94f),
                        shape = RoundedCornerShape(50),
                        border = BorderStroke(1.dp, ElectricBlue.copy(alpha = 0.25f)),
                        shadowElevation = 6.dp,
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Rounded.ViewInAr, contentDescription = null, tint = ElectricBlue, modifier = Modifier.size(14.dp))
                            Spacer(Modifier.width(5.dp))
                            Text(
                                text = "Interactive 3D Studio",
                                style = MaterialTheme.typography.labelSmall.copy(color = ElectricBlue, fontWeight = FontWeight.Bold)
                            )
                        }
                    }
                }
            }

            // Bottom Copy + Feature Pills + Tactile Extruded Get Started Button
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "Your Laptop, Repaired\nLike Magic.",
                        textAlign = TextAlign.Center,
                        style = MaterialTheme.typography.headlineMedium.copy(
                            color = PremiumWhite,
                            fontWeight = FontWeight.Bold,
                            lineHeight = 28.sp
                        )
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "Inspect in live 360° 3D, book certified doorstep engineers & track every step in real time.",
                        textAlign = TextAlign.Center,
                        style = MaterialTheme.typography.bodySmall.copy(color = MistText),
                        modifier = Modifier.padding(horizontal = 12.dp)
                    )
                }

                // 3 Crisp Highlight Pills
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    WelcomeFeaturePill("45-Min Visit", Icons.Rounded.Bolt, VibrantOrange, Modifier.weight(1f))
                    WelcomeFeaturePill("Live 3D Scan", Icons.Rounded.ViewInAr, PurpleAccent, Modifier.weight(1f))
                    WelcomeFeaturePill("24 Mo Cover", Icons.Rounded.Shield, EmeraldSuccess, Modifier.weight(1f))
                }

                // Stunning Tactile Extruded "Get Started" CTA Button
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(58.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .padding(top = 5.dp)
                            .shadow(
                                elevation = 18.dp,
                                shape = RoundedCornerShape(50),
                                ambientColor = ElectricBlue.copy(alpha = 0.55f),
                                spotColor = PurpleAccent.copy(alpha = 0.45f)
                            )
                            .clip(RoundedCornerShape(50))
                            .background(Color(0xFF1A2F82))
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(bottom = 5.dp)
                            .clip(RoundedCornerShape(50))
                            .background(Brush.horizontalGradient(listOf(ElectricBlue, PurpleAccent, NeonCyan)))
                            .border(
                                1.5.dp,
                                Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.78f), Color.White.copy(alpha = 0.2f))),
                                RoundedCornerShape(50)
                            )
                            .testTag("splash_enter_app_button")
                            .tactileClickable(
                                rippleColor = Color.White.copy(alpha = 0.3f),
                                scaleDown = 0.95f,
                                strongHaptic = true,
                                onClick = onFinished
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        GlassSheenOverlay(alpha = 0.20f)
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = "Get Started",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    color = PureWhiteInk,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 0.6.sp
                                )
                            )
                            Spacer(Modifier.width(10.dp))
                            Box(
                                modifier = Modifier
                                    .size(30.dp)
                                    .clip(CircleShape)
                                    .background(Color.White.copy(alpha = 0.25f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                    contentDescription = "Get started",
                                    tint = PureWhiteInk,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun WelcomeFeaturePill(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    color: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        color = Color.White.copy(alpha = 0.95f),
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, color.copy(alpha = 0.28f)),
        shadowElevation = 4.dp,
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(14.dp))
            Spacer(Modifier.width(4.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(
                    color = PremiumWhite,
                    fontWeight = FontWeight.Bold,
                    fontSize = 10.sp
                ),
                maxLines = 1
            )
        }
    }
}
