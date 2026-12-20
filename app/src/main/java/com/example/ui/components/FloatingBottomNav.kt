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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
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

@Composable
fun FloatingBottomNav(
    selectedTab: FixoraTab,
    onSelectTab: (FixoraTab) -> Unit,
    modifier: Modifier = Modifier,
    hasActiveBooking: Boolean = false,
    offersCount: Int = 5
) {
    val barShape = RoundedCornerShape(30.dp)
    Box(
        modifier = modifier
            .fillMaxWidth()
            .windowInsetsPadding(WindowInsets.navigationBars)
            .padding(horizontal = 14.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(72.dp)
                .shadow(
                    elevation = 24.dp,
                    shape = barShape,
                    ambientColor = Color(0xFF5D85D8).copy(alpha = 0.48f),
                    spotColor = PurpleAccent.copy(alpha = 0.28f)
                )
                .clip(barShape)
                .background(Color(0xFFD9E2F5))
                .padding(bottom = 3.dp)
                .clip(barShape)
                .background(Color(0xFAFFFFFF))
                .border(
                    width = 1.3.dp,
                    brush = Brush.verticalGradient(listOf(Color.White, GlassBorder)),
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
                    targetValue = if (isSelected) -4f else 0f,
                    animationSpec = spring(dampingRatio = 0.56f, stiffness = 400f),
                    label = "nav_lift_${item.tab}"
                )
                val scale by animateFloatAsState(
                    targetValue = if (isSelected) 1.04f else 1f,
                    animationSpec = spring(dampingRatio = 0.56f, stiffness = 400f),
                    label = "nav_scale_${item.tab}"
                )
                val interaction = remember { MutableInteractionSource() }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(56.dp)
                        .graphicsLayer {
                            translationY = lift
                            scaleX = scale
                            scaleY = scale
                        }
                        .then(
                            if (isSelected) {
                                Modifier
                                    .shadow(8.dp, RoundedCornerShape(20.dp), ambientColor = ElectricBlue.copy(alpha = 0.30f))
                                    .clip(RoundedCornerShape(20.dp))
                                    .background(
                                        Brush.verticalGradient(
                                            listOf(ElectricBlue.copy(alpha = 0.18f), NeonCyan.copy(alpha = 0.14f))
                                        )
                                    )
                                    .border(1.2.dp, Color.White.copy(alpha = 0.85f), RoundedCornerShape(20.dp))
                            } else {
                                Modifier.clip(RoundedCornerShape(20.dp))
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
                                modifier = Modifier.size(23.dp)
                            )
                            if (item.tab == FixoraTab.BOOKINGS && hasActiveBooking) {
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .offset(x = 3.dp, y = (-2).dp)
                                        .size(8.dp)
                                        .clip(CircleShape)
                                        .background(ElectricBlue)
                                        .border(1.dp, Color.White, CircleShape)
                                )
                            }
                            if (item.tab == FixoraTab.OFFERS && offersCount > 0) {
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .offset(x = 9.dp, y = (-5).dp)
                                        .size(18.dp)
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
                                            fontSize = 10.sp
                                        )
                                    )
                                }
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
