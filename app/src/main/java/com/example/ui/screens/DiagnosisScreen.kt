package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.DiagnosisArea
import com.example.model.DiagnosisPart
import com.example.model.PhoneModel
import com.example.ui.components.FixoraPrimaryButton
import com.example.ui.components.FixoraTopBar
import com.example.ui.components.GlassCard
import com.example.ui.components.GlowingTagChip
import com.example.ui.components.InteractivePhone3D
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.MidnightBlack
import com.example.ui.theme.MistText
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.PremiumWhite

@Composable
fun DiagnosisScreen(
    model: PhoneModel,
    parts: List<DiagnosisPart>,
    selectedArea: DiagnosisArea,
    onSelectArea: (DiagnosisArea) -> Unit,
    onBack: () -> Unit,
    onProceedToBooking: (serviceId: String, note: String) -> Unit
) {
    BackHandler(onBack = onBack)

    val activePart = parts.find { it.area == selectedArea } ?: parts.first()
    val showBackForPart = selectedArea == DiagnosisArea.CAMERA || selectedArea == DiagnosisArea.BACK_PANEL
    val activeColor = model.colors.first()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        FixoraTopBar(
            title = "3D Repair Diagnosis",
            subtitle = "Tap any glowing component on ${model.name}",
            onBack = onBack
        )

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(top = 6.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Interactive 3D Phone with Hotspots
            item {
                GlassCard(
                    shape = RoundedCornerShape(30.dp),
                    highlightAccent = NeonCyan,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp)
                ) {
                    InteractivePhone3D(
                        chassisColor = activeColor.chassisHex,
                        edgeHighlight = activeColor.edgeHighlight,
                        showBack = showBackForPart,
                        allowDragRotation = true,
                        selectedDiagnosisArea = selectedArea,
                        onSelectDiagnosisArea = onSelectArea,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(352.dp)
                    )
                }
            }

            // Quick Selector Pills for All 6 Components
            item {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(DiagnosisArea.entries) { area ->
                        val active = area == selectedArea
                        Surface(
                            color = if (active) ElectricBlue else Color.White,
                            shape = RoundedCornerShape(50),
                            border = BorderStroke(1.dp, if (active) ElectricBlue else GlassBorder),
                            modifier = Modifier
                                .testTag("diag_chip_${area.name.lowercase()}")
                                .clickable { onSelectArea(area) }
                        ) {
                            Text(
                                text = area.label,
                                style = MaterialTheme.typography.labelLarge.copy(
                                    color = if (active) Color.White else PremiumWhite
                                ),
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
                            )
                        }
                    }
                }
            }

            // Animated Diagnosis Breakdown Card
            item {
                AnimatedContent(
                    targetState = activePart,
                    transitionSpec = { fadeIn() togetherWith fadeOut() },
                    label = "diag_card"
                ) { part ->
                    GlassCard(
                        highlightAccent = ElectricBlue,
                        shape = RoundedCornerShape(26.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                GlowingTagChip(label = part.severityLabel, accent = NeonCyan)
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Rounded.Schedule,
                                        contentDescription = null,
                                        tint = MistText,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Spacer(Modifier.width(4.dp))
                                    Text(
                                        text = part.estimatedTime,
                                        style = MaterialTheme.typography.labelMedium.copy(color = MistText)
                                    )
                                }
                            }

                            Text(
                                text = part.title,
                                style = MaterialTheme.typography.titleLarge.copy(color = PremiumWhite)
                            )
                            Text(
                                text = part.problemDescription,
                                style = MaterialTheme.typography.bodyMedium.copy(color = MistText)
                            )

                            // Cost Highlight Strip
                            Surface(
                                color = Color(0xFFEEF6FF),
                                shape = RoundedCornerShape(16.dp),
                                border = BorderStroke(1.dp, NeonCyan.copy(alpha = 0.35f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text("ESTIMATED COST", style = MaterialTheme.typography.labelSmall.copy(color = MistText))
                                        Text("Parts + Calibration", style = MaterialTheme.typography.bodySmall.copy(color = NeonCyan))
                                    }
                                    Text(
                                        text = "$${part.estimatedCost}",
                                        style = MaterialTheme.typography.headlineLarge.copy(
                                            color = EmeraldSuccess,
                                            fontWeight = FontWeight.Bold
                                        )
                                    )
                                }
                            }

                            Text(
                                text = "RECOMMENDED FIX",
                                style = MaterialTheme.typography.labelSmall.copy(color = NeonCyan)
                            )
                            part.recommendations.forEach { rec ->
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.CheckCircle,
                                        contentDescription = null,
                                        tint = EmeraldSuccess,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = rec,
                                        style = MaterialTheme.typography.bodySmall.copy(color = PremiumWhite)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Sticky CTA
        FixoraPrimaryButton(
            text = "Book ${activePart.area.label} Repair • $${activePart.estimatedCost}",
            onClick = {
                onProceedToBooking(
                    activePart.linkedServiceId,
                    "Diagnosed area: ${activePart.area.label} — ${activePart.title}"
                )
            },
            leadingIcon = Icons.Rounded.Build,
            testTag = "diagnosis_proceed_button",
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 14.dp)
        )
    }
}
