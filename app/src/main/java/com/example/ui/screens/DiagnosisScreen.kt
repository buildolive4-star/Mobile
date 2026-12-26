package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.LaptopProblemKind
import com.example.model.LaptopServiceKind
import com.example.ui.components.FixoraPrimaryButton
import com.example.ui.components.FixoraTopBar
import com.example.ui.components.GlassCard
import com.example.ui.components.GlowingTagChip
import com.example.ui.components.tactileClickable
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.EmeraldSuccess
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
    val selectedInfo = remember(state.problems, state.selectedProblem) {
        state.problems.find { it.kind == state.selectedProblem } ?: state.problems.first()
    }
    val selectedLivePrice = remember(state.services, selectedInfo) {
        state.services.firstOrNull { it.kind == selectedInfo.linkedServiceKind }?.startingPrice
    }
    val problemRows = remember(state.problems) { state.problems.chunked(2) }

    Column(modifier = Modifier.fillMaxSize()) {
        FixoraTopBar(
            title = "Laptop Diagnosis",
            subtitle = "Select an issue for instant estimate & checklist",
            onBack = onBack
        )

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Compact Selected Issue Summary Hero Card (no 3D WebView)
            item {
                GlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    highlightAccent = selectedInfo.accent
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        // Clean Banner Header
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(112.dp)
                                .background(
                                    Brush.horizontalGradient(
                                        listOf(
                                            selectedInfo.accent.copy(alpha = 0.14f),
                                            selectedInfo.accent.copy(alpha = 0.05f)
                                        )
                                    )
                                )
                                .padding(14.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxSize(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(76.dp)
                                        .clip(RoundedCornerShape(16.dp))
                                        .background(Color.White.copy(alpha = 0.90f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Image(
                                        painter = painterResource(R.drawable.sticker_ai_scanner),
                                        contentDescription = "Fault diagnosis",
                                        contentScale = ContentScale.Fit,
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .padding(4.dp)
                                    )
                                }
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        GlowingTagChip(
                                            label = selectedInfo.severityTag,
                                            accent = selectedInfo.accent
                                        )
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(
                                                Icons.Rounded.Schedule,
                                                contentDescription = null,
                                                tint = MistText,
                                                modifier = Modifier.size(13.dp)
                                            )
                                            Spacer(Modifier.width(3.dp))
                                            Text(
                                                selectedInfo.estimatedTime,
                                                style = MaterialTheme.typography.labelSmall.copy(
                                                    color = MistText,
                                                    fontWeight = FontWeight.Medium
                                                )
                                            )
                                        }
                                    }
                                    Text(
                                        selectedInfo.title,
                                        style = MaterialTheme.typography.titleMedium.copy(
                                            color = PremiumWhite,
                                            fontWeight = FontWeight.Bold
                                        ),
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        "Zone: ${state.selectedProblem.hotspotZone.replaceFirstChar { it.uppercase() }}",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            color = selectedInfo.accent,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    )
                                }
                            }
                        }

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = 14.dp, end = 14.dp, bottom = 14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                selectedInfo.description,
                                style = MaterialTheme.typography.bodySmall.copy(color = MistText)
                            )
                            Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                                selectedInfo.fixPoints.forEach { pt ->
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            Icons.Rounded.CheckCircle,
                                            contentDescription = null,
                                            tint = EmeraldSuccess,
                                            modifier = Modifier.size(15.dp)
                                        )
                                        Spacer(Modifier.width(7.dp))
                                        Text(
                                            pt,
                                            style = MaterialTheme.typography.bodySmall.copy(
                                                color = PremiumWhite,
                                                fontWeight = FontWeight.Medium
                                            )
                                        )
                                    }
                                }
                            }
                            HorizontalDivider(thickness = 1.dp, color = Color(0xFFECEAF4))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    "Estimated Fix Cost",
                                    style = MaterialTheme.typography.labelMedium.copy(color = MistText)
                                )
                                Text(
                                    selectedLivePrice?.let { "₹$it" } ?: "Get Quote",
                                    style = MaterialTheme.typography.titleLarge.copy(
                                        color = selectedInfo.accent,
                                        fontWeight = FontWeight.Bold
                                    )
                                )
                            }
                        }
                    }
                }
            }

            item {
                Text(
                    "Common Laptop Issues",
                    style = MaterialTheme.typography.titleSmall.copy(
                        color = PremiumWhite,
                        fontWeight = FontWeight.Bold
                    ),
                    modifier = Modifier.padding(top = 2.dp, start = 2.dp)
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
                            color = if (isSel) info.accent.copy(alpha = 0.12f) else Color(0xF6FFFFFF),
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(
                                width = if (isSel) 1.5.dp else 1.dp,
                                color = if (isSel) info.accent else Color(0xFFE6E4F0)
                            ),
                            shadowElevation = if (isSel) 2.dp else 0.dp,
                            modifier = Modifier
                                .weight(1f)
                                .height(50.dp)
                                .testTag("diag_problem_${info.kind.name.lowercase()}")
                                .tactileClickable(scaleDown = 0.97f) { onSelectProblem(info.kind) }
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(horizontal = 11.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = info.kind.label,
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        color = if (isSel) info.accent else PremiumWhite,
                                        fontWeight = if (isSel) FontWeight.Bold else FontWeight.Medium
                                    ),
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                Spacer(Modifier.width(4.dp))
                                val itemPrice = state.services.firstOrNull { it.kind == info.linkedServiceKind }?.startingPrice
                                Text(
                                    text = itemPrice?.let { "₹$it" } ?: "Quote",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        color = if (isSel) info.accent else MistText,
                                        fontWeight = FontWeight.SemiBold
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
                        "More Issues (${state.dynamicProblems.size})",
                        style = MaterialTheme.typography.titleSmall.copy(
                            color = PremiumWhite,
                            fontWeight = FontWeight.Bold
                        ),
                        modifier = Modifier.padding(top = 4.dp, start = 2.dp)
                    )
                }
                items(state.dynamicProblems, key = { it.id }) { dp ->
                    GlassCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("diag_dynamic_problem_${dp.id}"),
                        shape = RoundedCornerShape(14.dp),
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
                                Text(
                                    dp.title,
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        color = PremiumWhite,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                )
                                if (dp.description.isNotBlank()) {
                                    Text(
                                        dp.description,
                                        style = MaterialTheme.typography.bodySmall.copy(color = MistText),
                                        maxLines = 2
                                    )
                                }
                            }
                            Text(
                                if (dp.estimatedCost > 0) "₹${dp.estimatedCost}" else "Quote",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    color = ElectricBlue,
                                    fontWeight = FontWeight.Bold
                                )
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
                    shape = RoundedCornerShape(14.dp),
                    highlightAccent = ElectricBlue,
                    onClick = { onBookFix(LaptopServiceKind.SCREEN, "Custom Laptop Problem") }
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            Icons.Rounded.Build,
                            contentDescription = "Custom problem",
                            tint = ElectricBlue,
                            modifier = Modifier.size(20.dp)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                "Custom Problem",
                                style = MaterialTheme.typography.titleSmall.copy(
                                    color = PremiumWhite,
                                    fontWeight = FontWeight.SemiBold
                                )
                            )
                            Text(
                                "Didn't find your issue? Book a custom checkup.",
                                style = MaterialTheme.typography.bodySmall.copy(color = MistText)
                            )
                        }
                        Text(
                            "Book →",
                            style = MaterialTheme.typography.labelMedium.copy(
                                color = ElectricBlue,
                                fontWeight = FontWeight.Bold
                            )
                        )
                    }
                }
            }
        }

        Surface(color = Color(0xFAFFFFFF), shadowElevation = 6.dp) {
            Column(modifier = Modifier.fillMaxWidth()) {
                HorizontalDivider(thickness = 1.dp, color = Color(0xFFECEAF4))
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
}
