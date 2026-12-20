package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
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
import androidx.compose.material.icons.outlined.Build
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.LocalOffer
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.LocalOffer
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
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
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.PureWhiteInk
import com.example.ui.theme.PurpleAccent
import com.example.ui.theme.SlateMuted

private data class NavTabItem(
    val tab: FixoraTab,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

private val navItems = listOf(
    NavTabItem(FixoraTab.HOME, Icons.Rounded.Home, Icons.Outlined.Home),
    NavTabItem(FixoraTab.SERVICES, Icons.Rounded.Build, Icons.Outlined.Build),
    NavTabItem(FixoraTab.BOOKINGS, Icons.Rounded.ReceiptLong, Icons.Outlined.ReceiptLong),
    NavTabItem(FixoraTab.OFFERS, Icons.Rounded.LocalOffer, Icons.Outlined.LocalOffer),
    NavTabItem(FixoraTab.PROFILE, Icons.Rounded.Person, Icons.Outlined.Person)
)

/**
 * Luxury 5-tab floating 3D frosted glass navigation dock with a smooth sliding gradient indicator
 * pill, spring-bounce icon elevation, active dot indicator, and tactile haptic feedback on every tap.
 */
@Composable
fun FloatingBottomNav(
    selectedTab: FixoraTab,
    onSelectTab: (FixoraTab) -> Unit,
    modifier: Modifier = Modifier,
    hasActiveBooking: Boolean = false,
    offersCount: Int = 5
) {
    val barShape = RoundedCornerShape(30.dp)
    val selectedIndex = navItems.indexOfFirst { it.tab == selectedTab }.coerceAtLeast(0)
    val haptic = LocalHapticFeedback.current

    Box(
        modifier = modifier
            .fillMaxWidth()
            .windowInsetsPadding(WindowInsets.navigationBars)
            .padding(horizontal = 12.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        // Outer extruded 3D glass capsule dock
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(68.dp)
                .shadow(
                    elevation = 18.dp,
                    shape = barShape,
                    ambientColor = Color(0xFF4C6FC4).copy(alpha = 0.42f),
                    spotColor = PurpleAccent.copy(alpha = 0.30f)
                )
                .clip(barShape)
                .background(Color(0xFFD5DEF3))
                .padding(bottom = 3.dp)
                .clip(barShape)
                .background(
                    Brush.verticalGradient(
                        listOf(Color(0xFFFFFFFF), Color(0xF5F7F9FF))
                    )
                )
                .border(
                    width = 1.4.dp,
                    brush = Brush.verticalGradient(listOf(Color.White, GlassBorder)),
                    shape = barShape
                )
                .padding(horizontal = 6.dp, vertical = 5.dp)
        ) {
            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val tabWidth = maxWidth / navItems.size
                val indicatorOffset by animateDpAsState(
                    targetValue = tabWidth * selectedIndex,
                    animationSpec = spring(dampingRatio = 0.68f, stiffness = 420f),
                    label = "nav_slide_x"
                )

                // Smoothly sliding glowing 3D gradient active pill behind selected tab
                Box(
                    modifier = Modifier
                        .offset(x = indicatorOffset)
                        .width(tabWidth)
                        .fillMaxHeight()
                        .padding(horizontal = 2.dp)
                        .shadow(
                            elevation = 8.dp,
                            shape = RoundedCornerShape(22.dp),
                            ambientColor = ElectricBlue.copy(alpha = 0.42f),
                            spotColor = PurpleAccent.copy(alpha = 0.32f)
                        )
                        .clip(RoundedCornerShape(22.dp))
                        .background(
                            Brush.linearGradient(
                                listOf(ElectricBlue, PurpleAccent, NeonCyan)
                            )
                        )
                        .border(
                            width = 1.1.dp,
                            brush = Brush.verticalGradient(
                                listOf(Color.White.copy(alpha = 0.72f), Color.White.copy(alpha = 0.16f))
                            ),
                            shape = RoundedCornerShape(22.dp)
                        )
                )

                // 5 tactile interactive tabs
                Row(
                    modifier = Modifier.fillMaxSize(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    navItems.forEach { item ->
                        val isSelected = item.tab == selectedTab
                        val interaction = remember { MutableInteractionSource() }
                        val pressed by interaction.collectIsPressedAsState()

                        val iconTint by animateColorAsState(
                            targetValue = if (isSelected) PureWhiteInk else SlateMuted,
                            animationSpec = tween(180),
                            label = "nav_tint_${item.tab}"
                        )
                        val textColor by animateColorAsState(
                            targetValue = if (isSelected) PureWhiteInk else SlateMuted,
                            animationSpec = tween(180),
                            label = "nav_text_${item.tab}"
                        )
                        val scale by animateFloatAsState(
                            targetValue = when {
                                pressed -> 0.88f
                                isSelected -> 1.05f
                                else -> 1f
                            },
                            animationSpec = spring(dampingRatio = 0.54f, stiffness = 500f),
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
                                .clip(RoundedCornerShape(22.dp))
                                .testTag("nav_tab_${item.tab.name.lowercase()}")
                                .clickable(
                                    interactionSource = interaction,
                                    indication = null,
                                    onClick = {
                                        haptic.performHapticFeedback(
                                            if (isSelected) HapticFeedbackType.TextHandleMove
                                            else HapticFeedbackType.LongPress
                                        )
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
                                        tint = iconTint,
                                        modifier = Modifier.size(if (isSelected) 22.dp else 21.dp)
                                    )
                                    if (item.tab == FixoraTab.BOOKINGS && hasActiveBooking) {
                                        Box(
                                            modifier = Modifier
                                                .align(Alignment.TopEnd)
                                                .offset(x = 3.dp, y = (-2).dp)
                                                .size(8.dp)
                                                .clip(CircleShape)
                                                .background(if (isSelected) Color(0xFFFDE047) else ElectricBlue)
                                                .border(1.dp, Color.White, CircleShape)
                                        )
                                    }
                                    if (item.tab == FixoraTab.OFFERS && offersCount > 0) {
                                        Box(
                                            modifier = Modifier
                                                .align(Alignment.TopEnd)
                                                .offset(x = 9.dp, y = (-5).dp)
                                                .size(17.dp)
                                                .clip(CircleShape)
                                                .background(CoralAlert)
                                                .border(1.2.dp, Color.White, CircleShape),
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
                                        color = textColor,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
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
