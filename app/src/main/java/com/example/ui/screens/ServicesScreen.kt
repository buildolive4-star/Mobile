package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Radar
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.ServiceCategory
import com.example.model.ServiceKind
import com.example.ui.components.FixoraGlassButton
import com.example.ui.components.GlassCard
import com.example.ui.components.GlowingTagChip
import com.example.ui.components.ServiceArtwork3D
import com.example.ui.components.ShimmerSkeletonBar
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.MidnightBlack
import com.example.ui.theme.MistText
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.PremiumWhite
import com.example.ui.theme.PurpleAccent
import kotlinx.coroutines.delay

@Composable
fun ServicesScreen(
    services: List<ServiceCategory>,
    selectedFilter: String,
    onSelectFilter: (String) -> Unit,
    onExploreService: (String) -> Unit,
    onOpenDiagnosis: () -> Unit
) {
    val filters = listOf("All", "Screen & Power", "Audio & Optics", "Deep Lab")
    var isLoadingSkeleton by remember { mutableStateOf(true) }

    LaunchedEffect(Unit) {
        delay(280)
        isLoadingSkeleton = false
    }

    val displayed = remember(services, selectedFilter) {
        when (selectedFilter) {
            "Screen & Power" -> services.filter { it.kind in setOf(ServiceKind.DISPLAY, ServiceKind.BATTERY, ServiceKind.CHARGING) }
            "Audio & Optics" -> services.filter { it.kind in setOf(ServiceKind.CAMERA, ServiceKind.SPEAKER) }
            "Deep Lab" -> services.filter { it.kind in setOf(ServiceKind.WATER_DAMAGE, ServiceKind.MOTHERBOARD, ServiceKind.SOFTWARE) }
            else -> services
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(top = 12.dp, bottom = 124.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Column(modifier = Modifier.padding(horizontal = 20.dp)) {
                Text("FIXORA CATALOG", style = MaterialTheme.typography.labelSmall.copy(color = NeonCyan))
                Spacer(Modifier.height(4.dp))
                Text(
                    "3D Repair Services",
                    style = MaterialTheme.typography.displayMedium.copy(color = PremiumWhite)
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    "Eight specialist labs equipped with OEM-grade modules & laser calibration.",
                    style = MaterialTheme.typography.bodyMedium.copy(color = MistText)
                )
            }
        }

        // Filter Chips
        item {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(filters) { filter ->
                    val active = filter == selectedFilter
                    Surface(
                        color = if (active) ElectricBlue else Color.White,
                        shape = RoundedCornerShape(50),
                        border = BorderStroke(1.dp, if (active) ElectricBlue else GlassBorder),
                        modifier = Modifier
                            .testTag("service_filter_${filter.lowercase().replace(" ", "_")}")
                            .clickable { onSelectFilter(filter) }
                    ) {
                        Text(
                            text = filter,
                            style = MaterialTheme.typography.labelLarge.copy(
                                color = if (active) Color.White else PremiumWhite
                            ),
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
                        )
                    }
                }
            }
        }

        // Quick 3D Diagnosis shortcut
        item {
            FixoraGlassButton(
                text = "Not sure? Launch 3D Diagnosis Scanner",
                onClick = onOpenDiagnosis,
                leadingIcon = Icons.Rounded.Radar,
                accentColor = PurpleAccent,
                testTag = "services_open_diagnosis_button",
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
            )
        }

        if (isLoadingSkeleton) {
            items(3) {
                GlassCard(
                    shape = RoundedCornerShape(26.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp)
                ) {
                    Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        ShimmerSkeletonBar(height = 96.dp, modifier = Modifier.width(96.dp), shape = RoundedCornerShape(20.dp))
                        Spacer(Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            ShimmerSkeletonBar(height = 18.dp, modifier = Modifier.fillMaxWidth(0.65f))
                            ShimmerSkeletonBar(height = 12.dp)
                            ShimmerSkeletonBar(height = 12.dp, modifier = Modifier.fillMaxWidth(0.45f))
                        }
                    }
                }
            }
        } else {
            itemsIndexed(displayed, key = { _, s -> s.id }) { index, service ->
                AnimatedVisibility(
                    visible = true,
                    enter = fadeIn() + slideInVertically { (index + 1) * 18 }
                ) {
                    FullServiceCard3D(
                        service = service,
                        onExplore = { onExploreService(service.id) },
                        modifier = Modifier.padding(horizontal = 20.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun FullServiceCard3D(
    service: ServiceCategory,
    onExplore: () -> Unit,
    modifier: Modifier = Modifier
) {
    GlassCard(
        onClick = onExplore,
        highlightAccent = service.accentHex,
        shape = RoundedCornerShape(28.dp),
        modifier = modifier
            .fillMaxWidth()
            .testTag("service_card_${service.id}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // 3D Artwork Stage
            Box(
                modifier = Modifier
                    .size(106.dp)
                    .clip(RoundedCornerShape(22.dp))
                    .background(
                        Brush.radialGradient(
                            colors = listOf(service.accentHex.copy(alpha = 0.16f), Color(0xFFF0F5FD))
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                ServiceArtwork3D(
                    kind = service.kind,
                    modifier = Modifier.size(94.dp)
                )
            }

            Spacer(Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    GlowingTagChip(label = service.shortTag, accent = service.accentHex)
                    Text(
                        text = "$${service.startingPrice}",
                        style = MaterialTheme.typography.titleLarge.copy(
                            color = service.accentHex,
                            fontWeight = FontWeight.Bold
                        )
                    )
                }
                Spacer(Modifier.height(8.dp))
                Text(
                    text = service.name,
                    style = MaterialTheme.typography.titleLarge.copy(color = PremiumWhite),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = service.description,
                    style = MaterialTheme.typography.bodySmall.copy(color = MistText),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.Schedule,
                            contentDescription = null,
                            tint = MistText,
                            modifier = Modifier.size(13.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(service.turnaroundMinutes, style = MaterialTheme.typography.labelSmall.copy(color = MistText))
                        Spacer(Modifier.width(10.dp))
                        Icon(
                            imageVector = Icons.Rounded.VerifiedUser,
                            contentDescription = null,
                            tint = NeonCyan,
                            modifier = Modifier.size(13.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text("${service.warrantyMonths}m", style = MaterialTheme.typography.labelSmall.copy(color = NeonCyan))
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(ElectricBlue.copy(alpha = 0.25f))
                            .padding(horizontal = 10.dp, vertical = 5.dp)
                    ) {
                        Text("Explore", style = MaterialTheme.typography.labelSmall.copy(color = PremiumWhite))
                        Spacer(Modifier.width(3.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                            contentDescription = null,
                            tint = NeonCyan,
                            modifier = Modifier.size(12.dp)
                        )
                    }
                }
            }
        }
    }
}
