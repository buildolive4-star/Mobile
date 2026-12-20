package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.FixoraTab
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.NeonCyan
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

@Composable
fun FloatingBottomNav(
    selectedTab: FixoraTab,
    onSelectTab: (FixoraTab) -> Unit,
    modifier: Modifier = Modifier,
    hasActiveBooking: Boolean = false
) {
    val barShape = RoundedCornerShape(30.dp)
    Box(
        modifier = modifier
            .fillMaxWidth()
            .windowInsetsPadding(WindowInsets.navigationBars)
            .padding(horizontal = 16.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(68.dp)
                .shadow(
                    elevation = 18.dp,
                    shape = barShape,
                    ambientColor = Color(0xFF9AB4DE).copy(alpha = 0.45f),
                    spotColor = ElectricBlue.copy(alpha = 0.22f)
                )
                .clip(barShape)
                .background(Color(0xF7FFFFFF))
                .border(
                    width = 1.dp,
                    color = GlassBorder,
                    shape = barShape
                )
                .padding(horizontal = 8.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            navItems.forEach { item ->
                val isSelected = item.tab == selectedTab
                val iconTint by animateColorAsState(
                    targetValue = if (isSelected) ElectricBlue else SlateMuted,
                    label = "nav_tint_${item.tab}"
                )
                val lift by animateFloatAsState(
                    targetValue = if (isSelected) -2f else 0f,
                    animationSpec = spring(dampingRatio = 0.62f, stiffness = 420f),
                    label = "nav_lift_${item.tab}"
                )
                val interaction = remember { MutableInteractionSource() }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(54.dp)
                        .clip(RoundedCornerShape(22.dp))
                        .background(
                            if (isSelected) {
                                Brush.verticalGradient(
                                    listOf(ElectricBlue.copy(alpha = 0.14f), NeonCyan.copy(alpha = 0.10f))
                                )
                            } else {
                                Brush.verticalGradient(listOf(Color.Transparent, Color.Transparent))
                            }
                        )
                        .testTag("nav_tab_${item.tab.name.lowercase()}")
                        .clickable(
                            interactionSource = interaction,
                            indication = androidx.compose.material3.ripple(color = ElectricBlue.copy(alpha = 0.15f)),
                            onClick = { onSelectTab(item.tab) }
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.graphicsLayer { translationY = lift }
                    ) {
                        Box {
                            Icon(
                                imageVector = if (isSelected) item.selectedIcon else item.unselectedIcon,
                                contentDescription = item.tab.label,
                                tint = iconTint,
                                modifier = Modifier.size(22.dp)
                            )
                            if (item.tab == FixoraTab.BOOKINGS && hasActiveBooking) {
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .size(7.dp)
                                        .clip(RoundedCornerShape(50))
                                        .background(ElectricBlue)
                                )
                            }
                        }
                        Spacer(Modifier.height(3.dp))
                        Text(
                            text = item.tab.label,
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = if (isSelected) ElectricBlue else SlateMuted,
                                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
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
