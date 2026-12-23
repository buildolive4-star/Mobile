package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.DeveloperBoard
import androidx.compose.material.icons.rounded.LaptopMac
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material.icons.rounded.ViewInAr
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ui.components.FixoraGlassButton
import com.example.ui.components.FixoraPrimaryButton
import com.example.ui.components.FixoraTopBar
import com.example.ui.components.GamingLaptopGlbViewer
import com.example.ui.components.GlassCard
import com.example.ui.components.InteractiveLaptop3D
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.MistText
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.PremiumWhite
import com.example.ui.theme.PureWhiteInk
import com.example.ui.theme.PurpleAccent
import com.example.ui.theme.VibrantOrange
import com.example.viewmodel.FixoraUiState

@Composable
fun LaptopModelDetailScreen(
    state: FixoraUiState,
    modelId: String,
    onBack: () -> Unit,
    onSelectFinish: (Int) -> Unit,
    onDiagnose: () -> Unit,
    onBookRepair: () -> Unit
) {
    BackHandler(onBack = onBack)
    val model = remember(state.models, modelId) {
        state.models.find { it.id == modelId } ?: state.models.firstOrNull()
    }
    if (model == null) {
        Column(modifier = Modifier.fillMaxSize()) {
            FixoraTopBar(title = "Laptop Studio", subtitle = "Model unavailable", onBack = onBack)
            GlassCard(modifier = Modifier.fillMaxWidth().padding(16.dp), shape = RoundedCornerShape(20.dp)) {
                Text("Select a laptop model once ARU Admin publishes models.", style = MaterialTheme.typography.bodySmall.copy(color = MistText), modifier = Modifier.padding(18.dp))
            }
        }
        return
    }
    val hasFinishes = model.finishes.isNotEmpty()
    val finishIndex = if (hasFinishes) state.selectedModelFinishIndex.coerceIn(0, model.finishes.lastIndex) else 0
    val activeFinish = if (hasFinishes) model.finishes[finishIndex] else com.example.model.LaptopFinish(
        name = "",
        lidColor = Color(0xFFCBD5E1),
        deckColor = Color(0xFF94A3B8),
        accentColor = ElectricBlue
    )

    var useRealGlb by remember { mutableStateOf(true) }
    var resetSignal by remember { mutableIntStateOf(0) }
    val orbitPresets = remember {
        listOf(
            "Hero" to "-28deg 72deg auto",
            "Front" to "0deg 78deg auto",
            "Side" to "90deg 76deg auto",
            "Back" to "180deg 72deg auto"
        )
    }
    var orbitIdx by remember { mutableIntStateOf(0) }

    Column(modifier = Modifier.fillMaxSize()) {
        FixoraTopBar(
            title = model.name,
            subtitle = "${model.brandName} • Interactive 3D Studio",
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
                    highlightAccent = activeFinish.accentColor
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Rounded.ViewInAr, contentDescription = null, tint = ElectricBlue, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(5.dp))
                                Text(
                                    text = if (useRealGlb) "Live 3D GLB Model" else "Color Preview",
                                    style = MaterialTheme.typography.labelSmall.copy(color = ElectricBlue, fontWeight = FontWeight.Bold)
                                )
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Surface(
                                    color = Color(0xFFF3F5FA),
                                    shape = RoundedCornerShape(50),
                                    modifier = Modifier.clickable {
                                        orbitIdx = 0
                                        resetSignal++
                                    }
                                ) {
                                    Text(
                                        text = "Reset",
                                        style = MaterialTheme.typography.labelSmall.copy(color = PremiumWhite, fontWeight = FontWeight.SemiBold),
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                    )
                                }
                                Surface(
                                    color = activeFinish.accentColor.copy(alpha = 0.12f),
                                    shape = RoundedCornerShape(50),
                                    border = BorderStroke(1.dp, activeFinish.accentColor.copy(alpha = 0.3f)),
                                    modifier = Modifier
                                        .testTag("toggle_laptop_3d_mode")
                                        .clickable { useRealGlb = !useRealGlb }
                                ) {
                                    Text(
                                        text = if (useRealGlb) "Color 3D" else "Live GLB",
                                        style = MaterialTheme.typography.labelSmall.copy(color = activeFinish.accentColor, fontWeight = FontWeight.Bold),
                                        modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp)
                                    )
                                }
                            }
                        }

                        Spacer(Modifier.height(8.dp))

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(268.dp)
                                .clip(RoundedCornerShape(18.dp))
                                .background(
                                    Brush.radialGradient(
                                        listOf(Color(0xFFE0ECFF), Color(0xFFF3ECFF), Color(0xFFFAF9FE))
                                    )
                                )
                        ) {
                            if (useRealGlb) {
                                GamingLaptopGlbViewer(
                                    height = 268.dp,
                                    glbUrl = model.glbUrl,
                                    posterImageUrl = model.imageUrl,
                                    autoRotate = orbitIdx == 0,
                                    interactive = true,
                                    cameraOrbit = orbitPresets[orbitIdx].second,
                                    rotationSpeed = "18deg",
                                    resetSignal = resetSignal,
                                    accentColor = activeFinish.accentColor
                                )
                            } else {
                                InteractiveLaptop3D(
                                    height = 268.dp,
                                    lidColor = activeFinish.lidColor,
                                    deckColor = activeFinish.deckColor,
                                    accentColor = activeFinish.accentColor,
                                    showBackSide = orbitIdx == 3,
                                    interactive = true,
                                    resetTrigger = resetSignal
                                )
                            }
                        }

                        Spacer(Modifier.height(10.dp))

                        // Camera Angle Presets
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            orbitPresets.forEachIndexed { idx, (label, _) ->
                                val isSel = idx == orbitIdx
                                Surface(
                                    color = if (isSel) ElectricBlue else Color(0xFFF4F3FB),
                                    shape = RoundedCornerShape(12.dp),
                                    border = BorderStroke(1.dp, if (isSel) ElectricBlue else GlassBorder),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("orbit_preset_${label.lowercase()}")
                                        .clickable { orbitIdx = idx }
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            text = label,
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                color = if (isSel) PureWhiteInk else PremiumWhite,
                                                fontWeight = FontWeight.Bold
                                            )
                                        )
                                    }
                                }
                            }
                        }

                        if (hasFinishes) {
                            Spacer(Modifier.height(10.dp))
                            // Finish selector swatches — strictly Admin-selected finishes only
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Text("Finish:", style = MaterialTheme.typography.labelMedium.copy(color = MistText))
                                model.finishes.forEachIndexed { idx, fin ->
                                    val selected = idx == finishIndex
                                    Box(
                                        modifier = Modifier
                                            .size(34.dp)
                                            .clip(CircleShape)
                                            .background(fin.lidColor)
                                            .border(
                                                width = if (selected) 3.dp else 1.dp,
                                                color = if (selected) fin.accentColor else GlassBorder,
                                                shape = CircleShape
                                            )
                                            .clickable {
                                                onSelectFinish(idx)
                                                useRealGlb = false
                                            }
                                    )
                                }
                                Text(
                                    text = activeFinish.name,
                                    style = MaterialTheme.typography.labelMedium.copy(color = PremiumWhite, fontWeight = FontWeight.Bold)
                                )
                            }
                        }
                    }
                }
            }

            item {
                Text("Hardware Configuration", style = MaterialTheme.typography.titleMedium.copy(color = PremiumWhite, fontWeight = FontWeight.Bold))
                Spacer(Modifier.height(8.dp))
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        SpecMiniTile("Processor", model.processor, Icons.Rounded.DeveloperBoard, ElectricBlue, Modifier.weight(1f))
                        SpecMiniTile("RAM Memory", model.ram, Icons.Rounded.Memory, PurpleAccent, Modifier.weight(1f))
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        SpecMiniTile("Storage", model.storage, Icons.Rounded.Storage, NeonCyan, Modifier.weight(1f))
                        SpecMiniTile("Display", model.screenSize, Icons.Rounded.LaptopMac, VibrantOrange, Modifier.weight(1f))
                    }
                }
            }

            item {
                GlassCard(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(18.dp), highlightAccent = ElectricBlue) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("Doorstep repair starts at", style = MaterialTheme.typography.labelSmall.copy(color = MistText))
                            Text("₹${model.startingRepairPrice}", style = MaterialTheme.typography.headlineMedium.copy(color = PremiumWhite, fontWeight = FontWeight.Bold))
                        }
                        Text("OEM Parts • 12 Mo Warranty", style = MaterialTheme.typography.labelSmall.copy(color = ElectricBlue, fontWeight = FontWeight.Bold))
                    }
                }
            }
        }

        // Sticky Dual Action Bar
        Surface(color = Color.White, shadowElevation = 10.dp) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .windowInsetsPadding(WindowInsets.navigationBars)
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                FixoraGlassButton(
                    text = "Diagnose",
                    leadingIcon = Icons.Rounded.AutoAwesome,
                    accentColor = PurpleAccent,
                    onClick = onDiagnose,
                    modifier = Modifier.weight(0.45f),
                    testTag = "model_diagnose_button"
                )
                FixoraPrimaryButton(
                    text = "Book Repair",
                    onClick = onBookRepair,
                    modifier = Modifier.weight(0.55f),
                    testTag = "model_book_button"
                )
            }
        }
    }
}

@Composable
private fun SpecMiniTile(
    label: String,
    value: String,
    icon: ImageVector,
    color: Color,
    modifier: Modifier = Modifier
) {
    GlassCard(modifier = modifier, shape = RoundedCornerShape(16.dp), highlightAccent = color) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(color.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(18.dp))
            }
            Spacer(Modifier.width(9.dp))
            Column {
                Text(label, style = MaterialTheme.typography.labelSmall.copy(color = MistText))
                Text(value, style = MaterialTheme.typography.labelMedium.copy(color = PremiumWhite, fontWeight = FontWeight.Bold), maxLines = 1)
            }
        }
    }
}
