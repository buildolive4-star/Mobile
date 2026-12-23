package com.example.ui.screens

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Android
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.LaptopMac
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.RocketLaunch
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material.icons.rounded.Window
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.components.glossyShineSweep
import com.example.ui.components.tactileClickable

/**
 * Full-screen vibrant 3D Welcome Interface built from the user's supplied studio background
 * and transparent character, devices, and "Get Started" stickers.
 *
 * The "Get Started" sticker button unlocks only once the Home 3D model finishes loading
 * (or gracefully falls back to the interactive native 3D model if offline/timeout).
 */
@Composable
fun SplashScreen(
    is3DReady: Boolean,
    onFinished: () -> Unit
) {
    val infinite = rememberInfiniteTransition(label = "welcome_float")
    val boyFloatY by infinite.animateFloat(
        initialValue = -5f,
        targetValue = 5f,
        animationSpec = infiniteRepeatable(tween(2400, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "boy_float"
    )
    val iconFloatA by infinite.animateFloat(
        initialValue = -7f,
        targetValue = 7f,
        animationSpec = infiniteRepeatable(tween(2100, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "icon_a"
    )
    val iconFloatB by infinite.animateFloat(
        initialValue = 6f,
        targetValue = -6f,
        animationSpec = infiniteRepeatable(tween(2500, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "icon_b"
    )
    val btnScale by animateFloatAsState(
        targetValue = if (is3DReady) 1f else 0.94f,
        animationSpec = spring(dampingRatio = 0.55f, stiffness = 360f),
        label = "btn_ready_scale"
    )
    val btnAlpha by animateFloatAsState(
        targetValue = if (is3DReady) 1f else 0.45f,
        animationSpec = tween(350),
        label = "btn_ready_alpha"
    )

    Box(modifier = Modifier.fillMaxSize()) {
        // 1. Vibrant supplied studio room & glowing circular podium background
        Image(
            painter = painterResource(R.drawable.bg_welcome_studio),
            contentDescription = "ARU welcome studio background",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )

        // Subtle top-to-bottom tint for razor-sharp badge readability
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0.0f to Color(0x33FFFFFF),
                        0.38f to Color.Transparent,
                        0.76f to Color(0x284C1D95),
                        1.0f to Color(0xA83B0764)
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 14.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // 2. Top bar with 3D Glossy Skip > pill
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(modifier = Modifier.height(52.dp)) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = Color(0xFF86198F).copy(alpha = 0.45f),
                        shadowElevation = 8.dp,
                        modifier = Modifier
                            .height(48.dp)
                            .width(96.dp)
                            .align(Alignment.BottomCenter)
                    ) {}
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = Color.White.copy(alpha = 0.96f),
                        border = BorderStroke(1.6.dp, Color(0xFFD946EF)),
                        shadowElevation = 0.dp,
                        modifier = Modifier
                            .height(48.dp)
                            .width(96.dp)
                            .align(Alignment.TopCenter)
                            .testTag("welcome_skip_button")
                            .tactileClickable(scaleDown = 0.93f, strongHaptic = true, onClick = onFinished)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .glossyShineSweep(durationMs = 2400, maxAlpha = 0.55f)
                                .padding(horizontal = 16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = "Skip",
                                style = MaterialTheme.typography.labelLarge.copy(
                                    color = Color(0xFF1E1B4B),
                                    fontWeight = FontWeight.ExtraBold
                                )
                            )
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                contentDescription = "Skip welcome",
                                tint = Color(0xFF9333EA),
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }

            // 3. Bold 3D ARU Wordmark + Crown + "Laptop & Mobile Solution" pill
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 2.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(contentAlignment = Alignment.TopStart) {
                        Icon(
                            imageVector = Icons.Rounded.WorkspacePremium,
                            contentDescription = "Crown",
                            tint = Color(0xFFFACC15),
                            modifier = Modifier
                                .size(34.dp)
                                .offset(x = (-10).dp, y = (-14).dp)
                                .graphicsLayer { rotationZ = -18f }
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "A",
                                style = TextStyle(
                                    brush = Brush.linearGradient(
                                        listOf(Color(0xFFFFA000), Color(0xFFEC4899), Color(0xFF7C3AED))
                                    ),
                                    fontSize = 62.sp,
                                    fontWeight = FontWeight.Black,
                                    letterSpacing = 2.sp
                                )
                            )
                            Text(
                                text = "RU",
                                style = TextStyle(
                                    color = Color(0xFF111827),
                                    fontSize = 60.sp,
                                    fontWeight = FontWeight.Black,
                                    letterSpacing = 2.sp
                                ),
                                modifier = Modifier.graphicsLayer { shadowElevation = 10f }
                            )
                        }
                    }
                    Surface(
                        color = Color.White.copy(alpha = 0.94f),
                        shape = RoundedCornerShape(50),
                        border = BorderStroke(2.dp, Brush.horizontalGradient(listOf(Color(0xFFEC4899), Color(0xFF7C3AED), Color(0xFFF59E0B)))),
                        shadowElevation = 6.dp,
                        modifier = Modifier.offset(y = (-6).dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 18.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Laptop & Mobile ",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    color = Color(0xFF0F172A),
                                    fontWeight = FontWeight.ExtraBold
                                )
                            )
                            Text(
                                text = "Solution",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    color = Color(0xFFA21CAF),
                                    fontWeight = FontWeight.Black
                                )
                            )
                        }
                    }
                }
            }

            // 4. Layered Character Sticker + Floating 3D Icon Cubes + Devices Sticker on Podium
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                // Boy character sticker centered slightly above podium
                Image(
                    painter = painterResource(R.drawable.sticker_welcome_boy),
                    contentDescription = "ARU tech expert character",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .fillMaxWidth(0.92f)
                        .align(Alignment.TopCenter)
                        .padding(top = 2.dp)
                        .graphicsLayer { translationY = boyFloatY }
                )

                // Floating colorful 3D icon cubes around character matching reference mockup
                Floating3DIconTile(
                    icon = Icons.Rounded.Build,
                    gradientColors = listOf(Color(0xFFFF4D6D), Color(0xFFE11D48)),
                    rotationDeg = -14f,
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(start = 4.dp, top = 16.dp)
                        .graphicsLayer { translationY = iconFloatA }
                )
                Floating3DIconTile(
                    icon = Icons.Rounded.Settings,
                    gradientColors = listOf(Color(0xFF38BDF8), Color(0xFF0284C7)),
                    rotationDeg = -10f,
                    modifier = Modifier
                        .align(Alignment.CenterStart)
                        .padding(start = 0.dp)
                        .offset(y = (-26).dp)
                        .graphicsLayer { translationY = iconFloatB }
                )
                Floating3DIconTile(
                    icon = Icons.Rounded.LaptopMac,
                    gradientColors = listOf(Color(0xFFA855F7), Color(0xFF6D28D9)),
                    rotationDeg = -12f,
                    modifier = Modifier
                        .align(Alignment.CenterStart)
                        .padding(start = 6.dp)
                        .offset(y = 44.dp)
                        .graphicsLayer { translationY = iconFloatA }
                )
                Floating3DIconTile(
                    icon = Icons.Rounded.PhoneAndroid,
                    gradientColors = listOf(Color(0xFFFACC15), Color(0xFFEA580C)),
                    rotationDeg = 14f,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(end = 6.dp, top = 18.dp)
                        .graphicsLayer { translationY = iconFloatB }
                )
                Floating3DIconTile(
                    icon = Icons.Rounded.Android,
                    gradientColors = listOf(Color(0xFF4ADE80), Color(0xFF16A34A)),
                    rotationDeg = 12f,
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .padding(end = 2.dp)
                        .offset(y = (-22).dp)
                        .graphicsLayer { translationY = iconFloatA }
                )
                Floating3DIconTile(
                    icon = Icons.Rounded.Window,
                    gradientColors = listOf(Color(0xFFF472B6), Color(0xFFDB2777)),
                    rotationDeg = 15f,
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .padding(end = 4.dp)
                        .offset(y = 46.dp)
                        .graphicsLayer { translationY = iconFloatB }
                )

                // Devices sticker anchored right onto the glowing circular podium
                Image(
                    painter = painterResource(R.drawable.sticker_welcome_devices),
                    contentDescription = "3D laptop, mobile and repair accessories",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .fillMaxWidth(0.95f)
                        .height(175.dp)
                        .align(Alignment.BottomCenter)
                        .offset(y = 6.dp)
                )
            }

            // 5. Glass Feature Highlights Pill Strip with 3D Shine
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = Color(0xC22E1065),
                border = BorderStroke(1.2.dp, Color.White.copy(alpha = 0.55f)),
                shadowElevation = 8.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp, vertical = 6.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .glossyShineSweep(durationMs = 3200, maxAlpha = 0.35f)
                        .padding(horizontal = 10.dp, vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    WelcomeTrustBadge(Icons.Rounded.Bolt, "Fast Service", Color(0xFFFDE047))
                    Box(modifier = Modifier.width(1.dp).height(20.dp).background(Color.White.copy(alpha = 0.3f)))
                    WelcomeTrustBadge(Icons.Rounded.VerifiedUser, "Trusted Support", Color(0xFF4ADE80))
                    Box(modifier = Modifier.width(1.dp).height(20.dp).background(Color.White.copy(alpha = 0.3f)))
                    WelcomeTrustBadge(Icons.Rounded.RocketLaunch, "Smart Solutions", Color(0xFFF472B6))
                }
            }

            // 6. 3D "Get Started" Sticker Button with moving shine sweep once 3D ready
            Box(
                modifier = Modifier
                    .fillMaxWidth(0.88f)
                    .height(82.dp)
                    .graphicsLayer {
                        scaleX = btnScale
                        scaleY = btnScale
                    }
                    .clip(RoundedCornerShape(40.dp))
                    .then(
                        if (is3DReady) Modifier.glossyShineSweep(durationMs = 2000, maxAlpha = 0.52f)
                        else Modifier
                    )
                    .testTag("splash_enter_app_button")
                    .then(
                        if (is3DReady) {
                            Modifier.tactileClickable(
                                rippleColor = Color.White.copy(alpha = 0.3f),
                                scaleDown = 0.93f,
                                strongHaptic = true,
                                onClick = onFinished
                            )
                        } else Modifier
                    ),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(R.drawable.sticker_btn_get_started),
                    contentDescription = if (is3DReady) "Get Started" else "Preparing 3D model",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .fillMaxSize()
                        .alpha(btnAlpha)
                )
                if (!is3DReady) {
                    Surface(
                        color = Color(0xEE1E1B4B),
                        shape = RoundedCornerShape(50),
                        border = BorderStroke(1.dp, Color(0xFFFDE047).copy(alpha = 0.7f)),
                        shadowElevation = 6.dp
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(14.dp),
                                strokeWidth = 2.dp,
                                color = Color(0xFFFDE047)
                            )
                            Text(
                                text = "Loading 3D Model...",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold
                                )
                            )
                        }
                    }
                }
            }

            // 7. Decorative pill dots matching reference mockup
            Row(
                horizontalArrangement = Arrangement.spacedBy(7.dp),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(top = 2.dp, bottom = 4.dp)
            ) {
                Box(modifier = Modifier.size(9.dp).clip(CircleShape).background(Color(0xFFFACC15)))
                Box(modifier = Modifier.size(7.dp).clip(CircleShape).background(Color.White.copy(alpha = 0.85f)))
                Box(modifier = Modifier.size(7.dp).clip(CircleShape).background(Color.White.copy(alpha = 0.55f)))
            }
        }
    }
}

@Composable
private fun Floating3DIconTile(
    icon: ImageVector,
    gradientColors: List<Color>,
    rotationDeg: Float,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .size(48.dp)
            .graphicsLayer { rotationZ = rotationDeg }
            .shadow(10.dp, RoundedCornerShape(14.dp), spotColor = gradientColors.last().copy(alpha = 0.55f))
            .clip(RoundedCornerShape(14.dp))
            .background(Brush.linearGradient(gradientColors))
            .padding(2.dp),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clip(RoundedCornerShape(12.dp))
                .background(
                    Brush.verticalGradient(
                        listOf(Color.White.copy(alpha = 0.35f), Color.Transparent)
                    )
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(26.dp)
            )
        }
    }
}

@Composable
private fun WelcomeTrustBadge(
    icon: ImageVector,
    label: String,
    tint: Color
) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(16.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(
                color = Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = 10.sp
            ),
            maxLines = 1
        )
    }
}
