package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.ui.graphics.Color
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

private data class NavTabItem(
    val tab: FixoraTab,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

/**
 * Clean, compact, stable pinned bottom navigation bar with a subtle frosted white
 * finish and smooth spring-sliding active pill. Zero heavy idle animations.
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

    Surface(
        modifier = modifier.fillMaxWidth(),
        color = Color.White,
        shadowElevation = 0.dp
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            HorizontalDivider(thickness = 1.dp, color = Color(0xFFE8E8EA))
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth()
                    .windowInsetsPadding(WindowInsets.navigationBars)
                    .height(60.dp)
            ) {
                val tabWidth = maxWidth / navItems.size
                val indicatorOffset by animateDpAsState(
                    targetValue = (tabWidth * selectedIndex) + (tabWidth - 28.dp) / 2,
                    animationSpec = spring(dampingRatio = 0.80f, stiffness = 560f),
                    label = "nav_slide_x"
                )

                // Urban Company-style top matte black indicator bar
                Box(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .offset(x = indicatorOffset)
                        .width(28.dp)
                        .height(2.5.dp)
                        .clip(RoundedCornerShape(bottomStart = 2.dp, bottomEnd = 2.dp))
                        .background(Color(0xFF111111))
                )

                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    navItems.forEach { item ->
                        val isSelected = item.tab == selectedTab
                        val interaction = remember { MutableInteractionSource() }

                        val tint by animateColorAsState(
                            targetValue = if (isSelected) Color(0xFF111111) else Color(0xFF71717A),
                            animationSpec = tween(150),
                            label = "nav_tint_${item.tab}"
                        )

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .testTag("nav_tab_${item.tab.name.lowercase()}")
                                .clickable(
                                    interactionSource = interaction,
                                    indication = androidx.compose.material3.ripple(color = Color(0x14111111)),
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
                                        modifier = Modifier.size(21.dp)
                                    )
                                    if (item.tab == FixoraTab.BOOKINGS && hasActiveBooking) {
                                        Box(
                                            modifier = Modifier
                                                .align(Alignment.TopEnd)
                                                .offset(x = 3.dp, y = (-2).dp)
                                                .size(7.dp)
                                                .clip(CircleShape)
                                                .background(EmeraldSuccess)
                                                .border(1.dp, Color.White, CircleShape)
                                        )
                                    }
                                    if (item.tab == FixoraTab.EXPERT_PORTAL) {
                                        Box(
                                            modifier = Modifier
                                                .align(Alignment.TopEnd)
                                                .offset(x = 4.dp, y = (-2).dp)
                                                .size(7.dp)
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
                                                .size(15.dp)
                                                .clip(CircleShape)
                                                .background(Color(0xFF111111))
                                                .border(1.dp, Color.White, CircleShape),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = "$offersCount",
                                                style = MaterialTheme.typography.labelSmall.copy(
                                                    color = PureWhiteInk,
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 8.sp
                                                )
                                            )
                                        }
                                    }
                                }
                                Spacer(Modifier.height(3.dp))
                                Text(
                                    text = item.tab.label,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        color = tint,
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
