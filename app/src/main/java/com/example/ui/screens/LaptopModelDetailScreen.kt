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
import androidx.compose.foundation.Image
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import coil.compose.AsyncImage
import com.example.R
import com.example.ui.components.FixoraGlassButton
import com.example.ui.components.FixoraPrimaryButton
import com.example.ui.components.FixoraTopBar
import com.example.ui.components.GlassCard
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

    Column(modifier = Modifier.fillMaxSize()) {
        FixoraTopBar(
            title = model.name,
            subtitle = "${model.brandName} • Hardware Specs & Care",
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
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(228.dp)
                                .clip(RoundedCornerShape(20.dp))
                                .background(
                                    Brush.radialGradient(
                                        listOf(Color(0xFFE0ECFF), Color(0xFFF3ECFF), Color(0xFFFAF9FE))
                                    )
                                )
                                .border(
                                    1.3.dp,
                                    Brush.verticalGradient(
                                        listOf(Color.White, activeFinish.accentColor.copy(alpha = 0.35f))
                                    ),
                                    RoundedCornerShape(20.dp)
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            if (model.imageUrl.isNotBlank()) {
                                AsyncImage(
                                    model = model.imageUrl,
                                    contentDescription = model.name,
                                    contentScale = ContentScale.Fit,
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(10.dp)
                                )
                            } else {
                                Image(
                                    painter = painterResource(R.drawable.img_hero_glow_laptop_1797753896132),
                                    contentDescription = model.name,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                            }
                            Surface(
                                color = Color.White.copy(alpha = 0.92f),
                                shape = RoundedCornerShape(50),
                                shadowElevation = 4.dp,
                                border = BorderStroke(1.dp, activeFinish.accentColor.copy(alpha = 0.35f)),
                                modifier = Modifier
                                    .align(Alignment.TopStart)
                                    .padding(10.dp)
                            ) {
                                Text(
                                    text = model.brandName,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        color = activeFinish.accentColor,
                                        fontWeight = FontWeight.ExtraBold
                                    ),
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                )
                            }
                        }

                        if (hasFinishes) {
                            Spacer(Modifier.height(12.dp))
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
                                            .clickable { onSelectFinish(idx) }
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
