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
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.padding
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import com.example.model.LaptopProblemKind
import com.example.model.LaptopServiceKind
import com.example.R
import com.example.ui.components.FixoraPrimaryButton
import com.example.ui.components.FixoraTopBar
import com.example.ui.components.GamingLaptopGlbViewer
import com.example.ui.components.GlassCard
import com.example.ui.components.GlowingTagChip
import com.example.ui.components.InteractiveLaptop3D
import com.example.ui.components.ScanningLaserOverlay
import com.example.ui.components.glossyShineSweep
import com.example.ui.components.tactileClickable
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.MistText
import com.example.ui.theme.PremiumWhite
import com.example.ui.theme.PureWhiteInk
import com.example.ui.theme.PurpleAccent
import com.example.viewmodel.FixoraUiState

@Composable
fun DiagnosisScreen(
    state: FixoraUiState,
    onBack: () -> Unit,
    onSelectProblem: (LaptopProblemKind) -> Unit,
    onBookFix: (serviceKind: LaptopServiceKind, note: String) -> Unit
) {
    BackHandler(onBack = onBack)
    val selectedInfo = remember(state.problems, state.selectedProblem) {
        state.problems.find { it.kind == state.selectedProblem } ?: state.problems.first()
    }
    val selectedLivePrice = remember(state.services, selectedInfo) {
        state.services.firstOrNull { it.kind == selectedInfo.linkedServiceKind }?.startingPrice
    }
    val problemRows = remember(state.problems) { state.problems.chunked(2) }
    var showLiveGlb by remember { mutableStateOf(true) }

    val targetOrbit = remember(state.selectedProblem) {
        when (state.selectedProblem) {
            LaptopProblemKind.BROKEN_SCREEN -> "-12deg 64deg auto"
            LaptopProblemKind.KEYBOARD -> "18deg 44deg auto"
            LaptopProblemKind.BATTERY -> "-155deg 74deg auto"
            LaptopProblemKind.NOT_STARTING -> "66deg 72deg auto"
            LaptopProblemKind.HEATING -> "155deg 68deg auto"
            LaptopProblemKind.SLOW -> "-48deg 58deg auto"
            LaptopProblemKind.BLUE_SCREEN -> "4deg 68deg auto"
            LaptopProblemKind.WIFI -> "-64deg 66deg auto"
            LaptopProblemKind.SOUND -> "52deg 76deg auto"
            LaptopProblemKind.MOTHERBOARD -> "-145deg 52deg auto"
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        FixoraTopBar(
            title = "3D Laptop Diagnosis",
            subtitle = "Drag 3D laptop & tap any fault below",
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
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(236.dp)
                            .background(
                                Brush.radialGradient(
                                    listOf(
                                        selectedInfo.accent.copy(alpha = 0.22f),
                                        Color(0xFF141132),
                                        Color(0xFF0A091E)
                                    )
                                )
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        if (showLiveGlb) {
                            GamingLaptopGlbViewer(
                                modifier = Modifier.fillMaxSize(),
                                height = 236.dp,
                                backdropDrawableRes = R.drawable.img_scan_banner_1797753925665,
                                autoRotate = false,
                                cameraOrbit = targetOrbit,
                                accentColor = selectedInfo.accent,
                                showHintBadge = true
                            )
                        } else {
                            InteractiveLaptop3D(
                                height = 236.dp,
                                accentColor = selectedInfo.accent,
                                showBackSide = state.selectedProblem == LaptopProblemKind.BATTERY ||
                                    state.selectedProblem == LaptopProblemKind.MOTHERBOARD,
                                highlightedProblem = state.selectedProblem
                            )
                        }
                        ScanningLaserOverlay(
                            modifier = Modifier.fillMaxSize(),
                            color = selectedInfo.accent,
                            durationMs = 2800
                        )
                        Surface(
                            color = Color.White.copy(alpha = 0.94f),
                            shape = RoundedCornerShape(50),
                            shadowElevation = 4.dp,
                            border = BorderStroke(1.2.dp, selectedInfo.accent.copy(alpha = 0.45f)),
                            modifier = Modifier
                                .align(Alignment.TopStart)
                                .padding(12.dp)
                        ) {
                            Text(
                                text = "Zone: ${state.selectedProblem.hotspotZone.replaceFirstChar { it.uppercase() }}",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = selectedInfo.accent,
                                    fontWeight = FontWeight.Bold
                                ),
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            )
                        }

                        // 3D Shining Mode Switcher (Live 360° <-> 3D Hotspots)
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(12.dp)
                        ) {
                            Surface(
                                color = Color(0xFF3E1486),
                                shape = RoundedCornerShape(50),
                                modifier = Modifier
                                    .matchParentSize()
                                    .graphicsLayer { translationY = 3.dp.toPx() }
                            ) {}
                            Surface(
                                color = Color.Transparent,
                                shape = RoundedCornerShape(50),
                                border = BorderStroke(1.1.dp, Color.White.copy(alpha = 0.85f)),
                                modifier = Modifier
                                    .testTag("diagnosis_3d_mode_toggle")
                                    .tactileClickable(scaleDown = 0.94f, strongHaptic = true) {
                                        showLiveGlb = !showLiveGlb
                                    }
                            ) {
                                Text(
                                    text = if (showLiveGlb) "3D Hotspots" else "Live 360°",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        color = PureWhiteInk,
                                        fontWeight = FontWeight.ExtraBold
                                    ),
                                    modifier = Modifier
                                        .background(Brush.horizontalGradient(listOf(ElectricBlue, PurpleAccent)))
                                        .glossyShineSweep(durationMs = 2200, maxAlpha = 0.55f)
                                        .padding(horizontal = 12.dp, vertical = 6.dp)
                                )
                            }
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
                val density = LocalDensity.current
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    pair.forEach { info ->
                        val isSel = info.kind == state.selectedProblem
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(58.dp)
                        ) {
                            Surface(
                                color = if (isSel) info.accent.copy(alpha = 0.45f) else Color(0xFF9487CF).copy(alpha = 0.34f),
                                shape = RoundedCornerShape(16.dp),
                                shadowElevation = if (isSel) 9.dp else 4.dp,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(54.dp)
                                    .align(Alignment.BottomCenter)
                            ) {}
                            Surface(
                                color = if (isSel) info.accent.copy(alpha = 0.16f) else Color(0xF5FFFFFF),
                                shape = RoundedCornerShape(16.dp),
                                border = BorderStroke(if (isSel) 1.6.dp else 1.1.dp, if (isSel) info.accent else Color.White),
                                shadowElevation = 0.dp,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(54.dp)
                                    .align(Alignment.TopCenter)
                                    .testTag("diag_problem_${info.kind.name.lowercase()}")
                                    .tactileClickable(scaleDown = 0.96f) { onSelectProblem(info.kind) }
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .then(
                                            if (isSel) Modifier.glossyShineSweep(durationMs = 2400, maxAlpha = 0.48f)
                                            else Modifier
                                        )
                                        .padding(horizontal = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = info.kind.label,
                                        style = MaterialTheme.typography.labelMedium.copy(
                                            color = if (isSel) info.accent else PremiumWhite,
                                            fontWeight = if (isSel) FontWeight.ExtraBold else FontWeight.SemiBold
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
