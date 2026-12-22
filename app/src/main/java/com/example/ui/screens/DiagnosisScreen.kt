package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.LaptopProblemKind
import com.example.model.LaptopServiceKind
import com.example.ui.components.FixoraPrimaryButton
import com.example.ui.components.FixoraTopBar
import com.example.ui.components.GamingLaptopGlbViewer
import com.example.ui.components.GlassCard
import com.example.ui.components.GlowingTagChip
import com.example.ui.components.InteractiveLaptop3D
import com.example.ui.components.ScanningLaserOverlay
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.MistText
import com.example.ui.theme.PremiumWhite
import com.example.viewmodel.FixoraUiState

@Composable
fun DiagnosisScreen(
    state: FixoraUiState,
    onBack: () -> Unit,
    onSelectProblem: (LaptopProblemKind) -> Unit,
    onBookFix: (serviceKind: LaptopServiceKind, note: String) -> Unit
) {
    BackHandler(onBack = onBack)
    var showLiveGlb by remember { mutableStateOf(true) }
    val selectedInfo = remember(state.problems, state.selectedProblem) {
        state.problems.find { it.kind == state.selectedProblem } ?: state.problems.first()
    }
    val selectedLivePrice = remember(state.services, selectedInfo) {
        state.services.firstOrNull { it.kind == selectedInfo.linkedServiceKind }?.startingPrice
    }
    val problemRows = remember(state.problems) { state.problems.chunked(2) }

    Column(modifier = Modifier.fillMaxSize()) {
        FixoraTopBar(
            title = "3D Laptop Diagnosis",
            subtitle = "Tap any fault below to spotlight the hardware zone",
            onBack = onBack
        )

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                GlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    highlightAccent = selectedInfo.accent
                ) {
                    val targetOrbit = remember(state.selectedProblem) {
                        when (state.selectedProblem) {
                            LaptopProblemKind.BROKEN_SCREEN -> "0deg 74deg auto"
                            LaptopProblemKind.KEYBOARD -> "0deg 50deg auto"
                            LaptopProblemKind.BATTERY -> "-38deg 70deg auto"
                            LaptopProblemKind.NOT_STARTING -> "45deg 68deg auto"
                            LaptopProblemKind.HEATING -> "180deg 66deg auto"
                            LaptopProblemKind.SLOW -> "24deg 58deg auto"
                            LaptopProblemKind.BLUE_SCREEN -> "0deg 76deg auto"
                            LaptopProblemKind.WIFI -> "-150deg 70deg auto"
                            LaptopProblemKind.SOUND -> "-55deg 74deg auto"
                            LaptopProblemKind.MOTHERBOARD -> "180deg 58deg auto"
                        }
                    }
                    Box(modifier = Modifier.fillMaxWidth()) {
                        if (showLiveGlb) {
                            GamingLaptopGlbViewer(
                                height = 250.dp,
                                autoRotate = false,
                                interactive = true,
                                cameraOrbit = targetOrbit,
                                accentColor = selectedInfo.accent
                            )
                        } else {
                            InteractiveLaptop3D(
                                height = 250.dp,
                                accentColor = selectedInfo.accent,
                                highlightedProblem = state.selectedProblem,
                                interactive = true
                            )
                        }
                        ScanningLaserOverlay(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(250.dp),
                            color = selectedInfo.accent,
                            durationMs = 2800
                        )
                        Surface(
                            color = Color.White.copy(alpha = 0.92f),
                            shape = RoundedCornerShape(50),
                            border = BorderStroke(1.dp, selectedInfo.accent.copy(alpha = 0.35f)),
                            modifier = Modifier
                                .align(Alignment.TopStart)
                                .padding(12.dp)
                        ) {
                            Text(
                                text = "Focus: ${state.selectedProblem.hotspotZone.replaceFirstChar { it.uppercase() }}",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = selectedInfo.accent,
                                    fontWeight = FontWeight.SemiBold
                                ),
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                            )
                        }
                        Surface(
                            color = Color.White.copy(alpha = 0.92f),
                            shape = RoundedCornerShape(50),
                            border = BorderStroke(1.dp, selectedInfo.accent.copy(alpha = 0.35f)),
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(12.dp)
                                .clickable { showLiveGlb = !showLiveGlb }
                        ) {
                            Text(
                                text = if (showLiveGlb) "3D Hotspots" else "Live 360°",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = selectedInfo.accent,
                                    fontWeight = FontWeight.Bold
                                ),
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                            )
                        }
                    }
                }
            }

            item {
                GlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    highlightAccent = selectedInfo.accent
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            GlowingTagChip(label = selectedInfo.severityTag, accent = selectedInfo.accent)
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Rounded.Schedule, contentDescription = null, tint = MistText, modifier = Modifier.size(14.dp))
                                Spacer(Modifier.width(4.dp))
                                Text(selectedInfo.estimatedTime, style = MaterialTheme.typography.labelSmall.copy(color = MistText, fontWeight = FontWeight.Bold))
                            }
                        }
                        Text(selectedInfo.title, style = MaterialTheme.typography.titleLarge.copy(color = PremiumWhite, fontWeight = FontWeight.Bold))
                        Text(selectedInfo.description, style = MaterialTheme.typography.bodySmall.copy(color = MistText))
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            selectedInfo.fixPoints.forEach { pt ->
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = EmeraldSuccess, modifier = Modifier.size(15.dp))
                                    Spacer(Modifier.width(7.dp))
                                    Text(pt, style = MaterialTheme.typography.labelMedium.copy(color = PremiumWhite))
                                }
                            }
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Estimated Fix Cost", style = MaterialTheme.typography.labelMedium.copy(color = MistText))
                            Text(
                                selectedLivePrice?.let { "₹$it" } ?: "Get Quote",
                                style = MaterialTheme.typography.headlineSmall.copy(color = selectedInfo.accent, fontWeight = FontWeight.Bold)
                            )
                        }
                    }
                }
            }

            item {
                Text(
                    "Select Laptop Problem (10)",
                    style = MaterialTheme.typography.titleMedium.copy(color = PremiumWhite, fontWeight = FontWeight.Bold)
                )
            }

            items(problemRows) { pair ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    pair.forEach { info ->
                        val isSel = info.kind == state.selectedProblem
                        Surface(
                            color = if (isSel) info.accent.copy(alpha = 0.14f) else Color.White,
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(if (isSel) 1.6.dp else 1.dp, if (isSel) info.accent else GlassBorder),
                            shadowElevation = if (isSel) 4.dp else 1.dp,
                            modifier = Modifier
                                .weight(1f)
                                .height(54.dp)
                                .testTag("diag_problem_${info.kind.name.lowercase()}")
                                .clickable { onSelectProblem(info.kind) }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = info.kind.label,
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        color = if (isSel) info.accent else PremiumWhite,
                                        fontWeight = if (isSel) FontWeight.Bold else FontWeight.SemiBold
                                    ),
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                val itemPrice = state.services.firstOrNull { it.kind == info.linkedServiceKind }?.startingPrice
                                Text(
                                    text = itemPrice?.let { "₹$it" } ?: "Quote",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        color = if (isSel) info.accent else MistText,
                                        fontWeight = FontWeight.Bold
                                    )
                                )
                            }
                        }
                    }
                    if (pair.size == 1) Spacer(Modifier.weight(1f))
                }
            }

            if (state.dynamicProblems.isNotEmpty()) {
                item {
                    Text(
                        "More Admin-Added Problems (${state.dynamicProblems.size})",
                        style = MaterialTheme.typography.titleMedium.copy(color = PremiumWhite, fontWeight = FontWeight.Bold)
                    )
                }
                items(state.dynamicProblems, key = { it.id }) { dp ->
                    GlassCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("diag_dynamic_problem_${dp.id}"),
                        shape = RoundedCornerShape(16.dp),
                        onClick = {
                            val kind = runCatching { LaptopServiceKind.valueOf(dp.linkedServiceKind) }
                                .getOrDefault(LaptopServiceKind.SCREEN)
                            onBookFix(kind, dp.title)
                        }
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(dp.title, style = MaterialTheme.typography.labelLarge.copy(color = PremiumWhite, fontWeight = FontWeight.Bold))
                                if (dp.description.isNotBlank()) {
                                    Text(dp.description, style = MaterialTheme.typography.bodySmall.copy(color = MistText), maxLines = 2)
                                }
                            }
                            Text(
                                if (dp.estimatedCost > 0) "₹${dp.estimatedCost}" else "Quote",
                                style = MaterialTheme.typography.labelMedium.copy(color = ElectricBlue, fontWeight = FontWeight.Bold)
                            )
                        }
                    }
                }
            }

            item {
                GlassCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("diag_custom_problem_button"),
                    shape = RoundedCornerShape(16.dp),
                    highlightAccent = ElectricBlue,
                    onClick = { onBookFix(LaptopServiceKind.SCREEN, "Custom Laptop Problem") }
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(Icons.Rounded.Build, contentDescription = "Custom problem", tint = ElectricBlue)
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Custom Problem", style = MaterialTheme.typography.titleSmall.copy(color = PremiumWhite, fontWeight = FontWeight.Bold))
                            Text("Didn't find your issue? Book a custom diagnosis.", style = MaterialTheme.typography.bodySmall.copy(color = MistText))
                        }
                        Text("Book →", style = MaterialTheme.typography.labelMedium.copy(color = ElectricBlue, fontWeight = FontWeight.Bold))
                    }
                }
            }
        }

        Surface(color = Color.White, shadowElevation = 10.dp) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .windowInsetsPadding(WindowInsets.navigationBars)
                    .padding(horizontal = 14.dp, vertical = 10.dp)
            ) {
                FixoraPrimaryButton(
                    text = selectedLivePrice?.let { "Book This Fix • ₹$it" } ?: "Request Fix Quote",
                    onClick = { onBookFix(selectedInfo.linkedServiceKind, selectedInfo.title) },
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "diagnosis_book_fix_button"
                )
            }
        }
    }
}
