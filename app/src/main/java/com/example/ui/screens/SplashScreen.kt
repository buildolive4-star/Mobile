package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.RocketLaunch
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.components.tactileClickable
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.PureWhiteInk
import com.example.ui.theme.PurpleAccent

/**
 * Clean, smooth, instant-ready Welcome screen with zero 3D loading delays.
 */
@Composable
fun SplashScreen(
    onFinished: () -> Unit
) {
    Box(modifier = Modifier.fillMaxSize()) {
        Image(
            painter = painterResource(R.drawable.bg_welcome_studio),
            contentDescription = "ARU welcome background",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0.0f to Color(0x55FFFFFF),
                        0.45f to Color(0x28FFFFFF),
                        0.78f to Color(0x552E1065),
                        1.0f to Color(0xC81E1B4B)
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 20.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Top bar with clean Skip button
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = Color(0xEEFFFFFF),
                    border = BorderStroke(1.dp, Color(0xFFE4E2EE)),
                    shadowElevation = 2.dp,
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("welcome_skip_button")
                        .tactileClickable(scaleDown = 0.95f, onClick = onFinished)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = "Skip",
                            style = MaterialTheme.typography.labelLarge.copy(
                                color = Color(0xFF1E1B4B),
                                fontWeight = FontWeight.SemiBold
                            )
                        )
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                            contentDescription = "Skip welcome",
                            tint = PurpleAccent,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            Spacer(Modifier.height(10.dp))

            // Brand Logo & Wordmark
            Box(
                modifier = Modifier
                    .size(72.dp)
                    .clip(CircleShape)
                    .background(Color.White)
                    .padding(3.dp)
                    .clip(CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(R.drawable.ic_aur_logo),
                    contentDescription = "ARU logo",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }
            Spacer(Modifier.height(10.dp))
            Text(
                text = "ARU",
                style = MaterialTheme.typography.headlineLarge.copy(
                    color = Color(0xFF1E1B4B),
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 3.sp,
                    fontSize = 36.sp
                )
            )
            Surface(
                color = Color(0xF0FFFFFF),
                shape = RoundedCornerShape(50),
                border = BorderStroke(1.dp, PurpleAccent.copy(alpha = 0.25f))
            ) {
                Text(
                    text = "Laptop & Mobile Solution",
                    style = MaterialTheme.typography.labelLarge.copy(
                        color = PurpleAccent,
                        fontWeight = FontWeight.Bold
                    ),
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                )
            }

            // Hero visual
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(R.drawable.sticker_welcome_boy),
                    contentDescription = "ARU repair technician",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .fillMaxWidth(0.84f)
                        .align(Alignment.Center)
                )
            }

            // Clean glass trust strip
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = Color(0xB81E1B4B),
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.30f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    WelcomeTrustBadge(Icons.Rounded.Bolt, "Fast Service", Color(0xFFFDE047))
                    Box(modifier = Modifier.width(1.dp).height(18.dp).background(Color.White.copy(alpha = 0.25f)))
                    WelcomeTrustBadge(Icons.Rounded.VerifiedUser, "Verified Experts", Color(0xFF4ADE80))
                    Box(modifier = Modifier.width(1.dp).height(18.dp).background(Color.White.copy(alpha = 0.25f)))
                    WelcomeTrustBadge(Icons.Rounded.RocketLaunch, "Doorstep Fix", Color(0xFF93C5FD))
                }
            }

            Spacer(Modifier.height(14.dp))

            Text(
                text = "Trusted doorstep laptop repair with upfront pricing & warranty.",
                style = MaterialTheme.typography.bodySmall.copy(
                    color = Color.White.copy(alpha = 0.92f),
                    textAlign = TextAlign.Center
                ),
                modifier = Modifier.padding(horizontal = 16.dp)
            )

            Spacer(Modifier.height(14.dp))

            // Crisp instant-ready Get Started CTA
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = Color.Transparent,
                shadowElevation = 4.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("splash_enter_app_button")
                    .tactileClickable(scaleDown = 0.97f, onClick = onFinished)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.horizontalGradient(
                                listOf(ElectricBlue, PurpleAccent)
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = "Get Started",
                            style = MaterialTheme.typography.titleSmall.copy(
                                color = PureWhiteInk,
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp
                            )
                        )
                        Spacer(Modifier.width(8.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                            contentDescription = null,
                            tint = PureWhiteInk,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            Spacer(Modifier.height(8.dp))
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
        Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(15.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(
                color = Color.White,
                fontWeight = FontWeight.SemiBold,
                fontSize = 10.sp
            ),
            maxLines = 1
        )
    }
}
