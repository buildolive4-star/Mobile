package com.example.engineer.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Assignment
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.Home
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.engineer.model.EngineerTab
import com.example.engineer.ui.theme.BorderSoft
import com.example.engineer.ui.theme.CoralAlert
import com.example.engineer.ui.theme.InkDark
import com.example.engineer.ui.theme.PureWhite
import com.example.engineer.ui.theme.SlateMuted
import com.example.engineer.ui.theme.UcBlack
import com.example.engineer.ui.theme.UcGreen

@Composable
fun StatusPill(
    label: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        color = color.copy(alpha = 0.10f),
        shape = RoundedCornerShape(6.dp),
        border = BorderStroke(1.dp, color.copy(alpha = 0.22f))
    ) {
        Text(
            text = label.uppercase(),
            style = MaterialTheme.typography.labelSmall.copy(
                color = color,
                fontWeight = FontWeight.Bold,
                fontSize = 10.sp,
                letterSpacing = 0.4.sp
            ),
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
        )
    }
}

@Composable
fun EngineerBottomBar(
    currentTab: EngineerTab,
    activeJobsCount: Int,
    ringingCallsCount: Int,
    onSelect: (EngineerTab) -> Unit
) {
    Surface(
        color = PureWhite,
        shadowElevation = 0.dp
    ) {
        Column {
            HorizontalDivider(thickness = 1.dp, color = BorderSoft)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .windowInsetsPadding(WindowInsets.navigationBars)
                    .height(62.dp)
                    .padding(horizontal = 6.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                EngineerTab.entries.forEach { tab ->
                    val selected = tab == currentTab
                    val icon: ImageVector = when (tab) {
                        EngineerTab.HOME -> Icons.Rounded.Home
                        EngineerTab.JOBS -> Icons.AutoMirrored.Rounded.Assignment
                        EngineerTab.CALENDAR -> Icons.Rounded.CalendarMonth
                        EngineerTab.CALLS -> Icons.Rounded.Call
                        EngineerTab.PROFILE -> Icons.Rounded.Person
                    }
                    val badge = when (tab) {
                        EngineerTab.JOBS -> activeJobsCount
                        EngineerTab.CALLS -> ringingCallsCount
                        else -> 0
                    }
                    val tint by animateColorAsState(
                        targetValue = if (selected) UcBlack else SlateMuted,
                        animationSpec = tween(160),
                        label = "tab_tint"
                    )

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .height(62.dp)
                            .testTag("engineer_tab_${tab.name.lowercase()}")
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null,
                                onClick = { onSelect(tab) }
                            ),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Top
                    ) {
                        Box(
                            modifier = Modifier
                                .width(28.dp)
                                .height(2.5.dp)
                                .background(if (selected) UcBlack else Color.Transparent, RoundedCornerShape(bottomStart = 2.dp, bottomEnd = 2.dp))
                        )
                        Spacer(Modifier.height(9.dp))
                        Box {
                            Icon(
                                imageVector = icon,
                                contentDescription = tab.label,
                                tint = tint,
                                modifier = Modifier.size(22.dp)
                            )
                            if (badge > 0) {
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .size(15.dp)
                                        .clip(CircleShape)
                                        .background(if (tab == EngineerTab.CALLS) CoralAlert else UcGreen),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = badge.coerceAtMost(9).toString(),
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            color = PureWhite,
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    )
                                }
                            }
                        }
                        Spacer(Modifier.height(3.dp))
                        Text(
                            text = tab.label,
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = tint,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                fontSize = 10.sp
                            ),
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun SectionHeading(
    title: String,
    subtitle: String? = null,
    trailing: (@Composable () -> Unit)? = null
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium.copy(
                    color = InkDark,
                    fontWeight = FontWeight.Bold
                )
            )
            if (!subtitle.isNullOrBlank()) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
        if (trailing != null) {
            Spacer(Modifier.width(8.dp))
            trailing()
        }
    }
}
