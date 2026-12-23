package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ReceiptLong
import androidx.compose.material.icons.automirrored.rounded.ReceiptLong
import androidx.compose.material.icons.outlined.Build
import androidx.compose.material.icons.outlined.Engineering
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.LocalOffer
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.Engineering
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.LocalOffer
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.FixoraTab
import com.example.ui.theme.CoralAlert
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.PureWhiteInk
import com.example.ui.theme.PurpleAccent
import com.example.ui.theme.SoftPink
import com.example.ui.theme.VibrantOrange

private data class NavTabItem(
    val tab: FixoraTab,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

/**
 * Rock-solid, glowing, glassy bottom navigation dock styled to match the Welcome Studio theme.
 *
 * Placed in a pinned bottom slot (never overlapping scrolling cards mid-screen).
 * Automatically swaps Tab 4 between Offers (regular users) and Expert Portal (approved experts).
 */
@Composable
fun FloatingBottomNav(
    selectedTab: FixoraTab,
    onSelectTab: (FixoraTab) -> Unit,
    modifier: Modifier = Modifier,
    isApprovedExpert: Boolean = false,
    hasActiveBooking: Boolean = false,
    offersCount: Int = 0
) {
    val navItems = remember(isApprovedExpert) {
        listOf(
            NavTabItem(FixoraTab.HOME, Icons.Rounded.Home, Icons.Outlined.Home),
            NavTabItem(FixoraTab.SERVICES, Icons.Rounded.Build, Icons.Outlined.Build),
            NavTabItem(
                FixoraTab.BOOKINGS,
                Icons.AutoMirrored.Rounded.ReceiptLong,
                Icons.AutoMirrored.Outlined.ReceiptLong
            ),
            if (isApprovedExpert) {
                NavTabItem(FixoraTab.EXPERT_PORTAL, Icons.Rounded.Engineering, Icons.Outlined.Engineering)
            } else {
                NavTabItem(FixoraTab.OFFERS, Icons.Rounded.LocalOffer, Icons.Outlined.LocalOffer)
            },
            NavTabItem(FixoraTab.PROFILE, Icons.Rounded.Person, Icons.Outlined.Person)
        )
    }

    val selectedIndex = navItems.indexOfFirst { it.tab == selectedTab }.coerceAtLeast(0)
    val haptic = LocalHapticFeedback.current

    // Soft shimmering glass glow sweep matching the Welcome Studio palette
    val infinite = rememberInfiniteTransition(label = "dock_glow")
    val glowShift by infinite.animateFloat(
        initialValue = -0.3f,
        targetValue = 1.3f,
        animationSpec = infiniteRepeatable(
            animation = tween(3600, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "glow_shift"
    )
    val haloAlpha by infinite.animateFloat(
        initialValue = 0.24f,
        targetValue = 0.42f,
        animationSpec = infiniteRepeatable(
            animation = tween(2200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "halo_alpha"
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(
                Brush.verticalGradient(
                    listOf(
                        Color(0x00F4ECFF),
                        Color(0xEEF2EAFF),
                        Color(0xF8EDE4FF)
                    )
                )
            )
            .windowInsetsPadding(WindowInsets.navigationBars)
            .padding(horizontal = 12.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        // Subtle glowing neon aura directly beneath the glass dock
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(68.dp)
                .shadow(
                    elevation = 18.dp,
                    shape = RoundedCornerShape(32.dp),
                    ambientColor = PurpleAccent.copy(alpha = haloAlpha),
                    spotColor = SoftPink.copy(alpha = haloAlpha)
                )
                .clip(RoundedCornerShape(32.dp))
                .background(
                    Brush.horizontalGradient(
                        listOf(
                            VibrantOrange.copy(alpha = haloAlpha * 0.42f),
                            SoftPink.copy(alpha = haloAlpha * 0.55f),
                            PurpleAccent.copy(alpha = haloAlpha * 0.55f),
                            NeonCyan.copy(alpha = haloAlpha * 0.42f)
                        )
                    )
                )
        )

        // 3D Bottom Extrusion Lip beneath the floating dock
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .height(68.dp)
                .graphicsLayer { translationY = 5.dp.toPx() },
            shape = RoundedCornerShape(32.dp),
            color = Color(0xFF5B3FA8).copy(alpha = 0.40f),
            shadowElevation = 14.dp
        ) {}

        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .height(68.dp),
            shape = RoundedCornerShape(32.dp),
            color = Color(0xE8FFFFFF),
            shadowElevation = 0.dp,
            border = BorderStroke(
                width = 1.6.dp,
                brush = Brush.horizontalGradient(
                    listOf(
                        VibrantOrange.copy(alpha = 0.85f),
                        SoftPink.copy(alpha = 0.90f),
                        PurpleAccent.copy(alpha = 0.92f),
                        NeonCyan.copy(alpha = 0.85f)
                    )
                )
            )
        ) {
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.linearGradient(
                            colors = listOf(
                                Color(0x00FFFFFF),
                                Color(0x70FFFFFF),
                                Color(0x28F3E8FF),
                                Color(0x00FFFFFF)
                            ),
                            start = Offset(glowShift * 600f, 0f),
                            end = Offset((glowShift + 0.45f) * 600f, 160f)
                        )
                    )
                    .padding(horizontal = 6.dp, vertical = 6.dp)
            ) {
                val tabWidth = maxWidth / navItems.size
                val indicatorOffset by animateDpAsState(
                    targetValue = tabWidth * selectedIndex,
                    animationSpec = spring(dampingRatio = 0.72f, stiffness = 460f),
                    label = "nav_slide_x"
                )

                // Glowing 3D raised gradient pill under active tab
                Box(
                    modifier = Modifier
                        .offset(x = indicatorOffset)
                        .width(tabWidth)
                        .fillMaxHeight()
                        .padding(horizontal = 2.dp)
                ) {
                    // 3D lip under active pill
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .graphicsLayer { translationY = 3.dp.toPx() }
                            .clip(RoundedCornerShape(24.dp))
                            .background(Color(0xFF4C1D95).copy(alpha = 0.65f))
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(bottom = 2.dp)
                            .clip(RoundedCornerShape(24.dp))
                            .background(
                                Brush.linearGradient(
                                    listOf(
                                        Color(0xFF7C3AED),
                                        Color(0xFF9333EA),
                                        Color(0xFFEC4899)
                                    )
                                )
                            )
                            .glossyShineSweep(durationMs = 2400, maxAlpha = 0.52f)
                            .border(
                                width = 1.2.dp,
                                color = Color.White.copy(alpha = 0.76f),
                                shape = RoundedCornerShape(24.dp)
                            )
                    )
                }

                Row(
                    modifier = Modifier.fillMaxSize(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    navItems.forEach { item ->
                        val isSelected = item.tab == selectedTab
                        val interaction = remember { MutableInteractionSource() }
                        val pressed by interaction.collectIsPressedAsState()

                        val tint by animateColorAsState(
                            targetValue = if (isSelected) PureWhiteInk else Color(0xFF534770),
                            animationSpec = tween(160),
                            label = "nav_tint_${item.tab}"
                        )
                        val scale by animateFloatAsState(
                            targetValue = if (pressed) 0.90f else 1f,
                            animationSpec = spring(dampingRatio = 0.62f, stiffness = 540f),
                            label = "nav_scale_${item.tab}"
                        )

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .graphicsLayer {
                                    scaleX = scale
                                    scaleY = scale
                                }
                                .clip(RoundedCornerShape(24.dp))
                                .testTag("nav_tab_${item.tab.name.lowercase()}")
                                .clickable(
                                    interactionSource = interaction,
                                    indication = null,
                                    onClick = {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        onSelectTab(item.tab)
                                    }
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Box {
                                    Icon(
                                        imageVector = if (isSelected) item.selectedIcon else item.unselectedIcon,
                                        contentDescription = item.tab.label,
                                        tint = tint,
                                        modifier = Modifier.size(22.dp)
                                    )
                                    if (item.tab == FixoraTab.BOOKINGS && hasActiveBooking) {
                                        Box(
                                            modifier = Modifier
                                                .align(Alignment.TopEnd)
                                                .offset(x = 3.dp, y = (-2).dp)
                                                .size(8.dp)
                                                .clip(CircleShape)
                                                .background(if (isSelected) Color(0xFFFDE047) else NeonCyan)
                                                .border(1.dp, Color.White, CircleShape)
                                        )
                                    }
                                    if (item.tab == FixoraTab.EXPERT_PORTAL) {
                                        Box(
                                            modifier = Modifier
                                                .align(Alignment.TopEnd)
                                                .offset(x = 4.dp, y = (-2).dp)
                                                .size(8.dp)
                                                .clip(CircleShape)
                                                .background(EmeraldSuccess)
                                                .border(1.dp, Color.White, CircleShape)
                                        )
                                    }
                                    if (item.tab == FixoraTab.OFFERS && offersCount > 0) {
                                        Box(
                                            modifier = Modifier
                                                .align(Alignment.TopEnd)
                                                .offset(x = 8.dp, y = (-4).dp)
                                                .size(16.dp)
                                                .clip(CircleShape)
                                                .background(CoralAlert)
                                                .border(1.dp, Color.White, CircleShape),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = "$offersCount",
                                                style = MaterialTheme.typography.labelSmall.copy(
                                                    color = PureWhiteInk,
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 9.sp
                                                )
                                            )
                                        }
                                    }
                                }
                                Spacer(Modifier.height(2.dp))
                                Text(
                                    text = item.tab.label,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        color = tint,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold,
                                        fontSize = 10.sp,
                                        letterSpacing = 0.sp
                                    ),
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
