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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.ui.components.FixoraGlassButton
import com.example.ui.components.FixoraPrimaryButton
import com.example.ui.components.FixoraTopBar
import com.example.ui.components.GlassCard
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.MistText
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.PremiumWhite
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
            FixoraTopBar(title = "Laptop Details", subtitle = "Model unavailable", onBack = onBack)
            GlassCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                shape = RoundedCornerShape(16.dp)
            ) {
                Text(
                    "Select a laptop model once ARU Admin publishes models.",
                    style = MaterialTheme.typography.bodySmall.copy(color = MistText),
                    modifier = Modifier.padding(16.dp)
                )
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

    Column(modifier = Modifier.fillMaxSize()) {
        FixoraTopBar(
            title = model.name,
            subtitle = "${model.brandName} • Model Specs",
            onBack = onBack
        )

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item {
                GlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    highlightAccent = activeFinish.accentColor
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(200.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(
                                    Brush.verticalGradient(
                                        listOf(
                                            activeFinish.accentColor.copy(alpha = 0.09f),
                                            Color(0xFFF6F5FB)
                                        )
                                    )
                                )
                                .border(1.dp, Color(0xFFE6E4F0), RoundedCornerShape(14.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            if (model.imageUrl.isNotBlank()) {
                                AsyncImage(
                                    model = model.imageUrl,
                                    contentDescription = model.name,
                                    contentScale = ContentScale.Fit,
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(14.dp)
                                )
                            } else {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.LaptopMac,
                                        contentDescription = model.name,
                                        tint = activeFinish.accentColor,
                                        modifier = Modifier.size(64.dp)
                                    )
                                    Text(
                                        text = model.brandName,
                                        style = MaterialTheme.typography.labelMedium.copy(
                                            color = MistText,
                                            fontWeight = FontWeight.Medium
                                        )
                                    )
                                }
                            }
                        }

                        if (hasFinishes) {
                            Spacer(Modifier.height(10.dp))
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    "Finish:",
                                    style = MaterialTheme.typography.labelMedium.copy(color = MistText)
                                )
                                model.finishes.forEachIndexed { idx, fin ->
                                    val selected = idx == finishIndex
                                    Box(
                                        modifier = Modifier
                                            .size(30.dp)
                                            .clip(CircleShape)
                                            .background(fin.lidColor)
                                            .border(
                                                width = if (selected) 2.5.dp else 1.dp,
                                                color = if (selected) fin.accentColor else GlassBorder,
                                                shape = CircleShape
                                            )
                                            .clickable { onSelectFinish(idx) }
                                    )
                                }
                                Text(
                                    text = activeFinish.name,
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        color = PremiumWhite,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                )
                            }
                        }
                    }
                }
            }

            item {
                Text(
                    "Hardware Specs",
                    style = MaterialTheme.typography.titleSmall.copy(
                        color = PremiumWhite,
                        fontWeight = FontWeight.Bold
                    ),
                    modifier = Modifier.padding(start = 2.dp, top = 2.dp)
                )
                Spacer(Modifier.height(6.dp))
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        SpecMiniTile("Processor", model.processor, Icons.Rounded.DeveloperBoard, ElectricBlue, Modifier.weight(1f))
                        SpecMiniTile("RAM", model.ram, Icons.Rounded.Memory, PurpleAccent, Modifier.weight(1f))
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        SpecMiniTile("Storage", model.storage, Icons.Rounded.Storage, NeonCyan, Modifier.weight(1f))
                        SpecMiniTile("Display", model.screenSize, Icons.Rounded.LaptopMac, VibrantOrange, Modifier.weight(1f))
                    }
                }
            }

            item {
                GlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    highlightAccent = ElectricBlue
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                "Doorstep repair starts at",
                                style = MaterialTheme.typography.labelSmall.copy(color = MistText)
                            )
                            Text(
                                "₹${model.startingRepairPrice}",
                                style = MaterialTheme.typography.headlineSmall.copy(
                                    color = PremiumWhite,
                                    fontWeight = FontWeight.Bold
                                )
                            )
                        }
                        Surface(
                            color = ElectricBlue.copy(alpha = 0.10f),
                            shape = RoundedCornerShape(50),
                            border = BorderStroke(1.dp, ElectricBlue.copy(alpha = 0.25f))
                        ) {
                            Text(
                                "OEM Parts • Warranty",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = ElectricBlue,
                                    fontWeight = FontWeight.SemiBold
                                ),
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                            )
                        }
                    }
                }
            }
        }

        // Clean Sticky Dual Action Bar
        Surface(color = Color(0xFAFFFFFF), shadowElevation = 6.dp) {
            Column(modifier = Modifier.fillMaxWidth()) {
                HorizontalDivider(thickness = 1.dp, color = Color(0xFFECEAF4))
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
}

@Composable
private fun SpecMiniTile(
    label: String,
    value: String,
    icon: ImageVector,
    color: Color,
    modifier: Modifier = Modifier
) {
    GlassCard(modifier = modifier, shape = RoundedCornerShape(14.dp)) {
        Row(
            modifier = Modifier.padding(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(RoundedCornerShape(9.dp))
                    .background(color.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(16.dp))
            }
            Spacer(Modifier.width(8.dp))
            Column {
                Text(label, style = MaterialTheme.typography.labelSmall.copy(color = MistText))
                Text(
                    value,
                    style = MaterialTheme.typography.labelMedium.copy(
                        color = PremiumWhite,
                        fontWeight = FontWeight.SemiBold
                    ),
                    maxLines = 1
                )
            }
        }
    }
}
