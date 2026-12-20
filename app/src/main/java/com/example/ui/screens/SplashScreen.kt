package com.example.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.components.FixoraAmbientCanvas
import com.example.ui.components.ScanningLaserOverlay
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.MidnightBlack
import com.example.ui.theme.MistText
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.PremiumWhite
import com.example.ui.theme.PureWhiteInk
import com.example.ui.theme.PurpleAccent
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(onFinished: () -> Unit) {
    val logoAlpha = remember { Animatable(0f) }
    val logoScale = remember { Animatable(0.84f) }
    val loadProgress = remember { Animatable(0f) }

    val infinite = rememberInfiniteTransition(label = "splash_motion")
    val phoneFloat by infinite.animateFloat(
        initialValue = -10f,
        targetValue = 10f,
        animationSpec = infiniteRepeatable(
            animation = tween(2400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "float"
    )
    val phoneTilt by infinite.animateFloat(
        initialValue = -7f,
        targetValue = 7f,
        animationSpec = infiniteRepeatable(
            animation = tween(3200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "tilt"
    )

    LaunchedEffect(Unit) {
        logoAlpha.animateTo(1f, animationSpec = tween(700, easing = FastOutSlowInEasing))
        logoScale.animateTo(1f, animationSpec = tween(800, easing = FastOutSlowInEasing))
        loadProgress.animateTo(1f, animationSpec = tween(1650, easing = LinearEasing))
        delay(200)
        onFinished()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MidnightBlack)
    ) {
        FixoraAmbientCanvas(glowIntensity = 1.0f, showParticles = true)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 28.dp, vertical = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Spacer(Modifier.height(10.dp))

            // Hero rotating 3D titanium smartphone on bright glass pedestal
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(340.dp),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(286.dp)
                        .graphicsLayer {
                            translationY = phoneFloat
                            rotationY = phoneTilt
                            cameraDistance = 12f * density
                        }
                        .shadow(
                            elevation = 24.dp,
                            shape = RoundedCornerShape(36.dp),
                            ambientColor = Color(0xFF9CB6E2).copy(alpha = 0.5f),
                            spotColor = ElectricBlue.copy(alpha = 0.25f)
                        )
                        .clip(RoundedCornerShape(36.dp))
                        .background(PureWhiteInk)
                        .border(
                            width = 1.2.dp,
                            brush = Brush.linearGradient(
                                listOf(ElectricBlue.copy(alpha = 0.45f), Color.White, NeonCyan.copy(alpha = 0.45f))
                            ),
                            shape = RoundedCornerShape(36.dp)
                        )
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_light_hero_1797748968225),
                        contentDescription = "FIXORA 3D Titanium Smartphone",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    ScanningLaserOverlay(color = ElectricBlue, durationMs = 2000)
                }
            }

            // Floating 3D FIXORA logo & reveal
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .alpha(logoAlpha.value)
                    .graphicsLayer {
                        scaleX = logoScale.value
                        scaleY = logoScale.value
                    }
            ) {
                Box(
                    modifier = Modifier
                        .size(66.dp)
                        .shadow(18.dp, RoundedCornerShape(20.dp), ambientColor = ElectricBlue, spotColor = ElectricBlue)
                        .clip(RoundedCornerShape(20.dp))
                        .background(Brush.linearGradient(listOf(ElectricBlue, NeonCyan, PurpleAccent))),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "F",
                        style = MaterialTheme.typography.displayLarge.copy(
                            color = PureWhiteInk,
                            fontWeight = FontWeight.Bold
                        )
                    )
                }
                Spacer(Modifier.height(18.dp))
                Text(
                    text = "FIXORA",
                    style = MaterialTheme.typography.displayLarge.copy(
                        color = PremiumWhite,
                        letterSpacing = 6.sp,
                        fontWeight = FontWeight.Bold
                    )
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "Your Device. Our Expertise.",
                    style = MaterialTheme.typography.bodyLarge.copy(color = MistText)
                )
            }

            // Minimal loading beam
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.fillMaxWidth(0.72f)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(5.dp)
                        .clip(RoundedCornerShape(50))
                        .background(Color(0xFFDDE7F6))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(loadProgress.value)
                            .height(5.dp)
                            .clip(RoundedCornerShape(50))
                            .background(Brush.horizontalGradient(listOf(ElectricBlue, NeonCyan)))
                    )
                }
                Spacer(Modifier.height(10.dp))
                Text(
                    text = "INITIALIZING PRECISION LAB",
                    style = MaterialTheme.typography.labelSmall.copy(color = ElectricBlue)
                )
            }
        }
    }
}
