package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.Storage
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.ui.components.BrandTile3D
import com.example.ui.components.FixoraTopBar
import com.example.ui.components.GlassCard
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.MistText
import com.example.ui.theme.PremiumWhite
import com.example.ui.theme.PureWhiteInk
import com.example.ui.theme.PurpleAccent
import com.example.viewmodel.FixoraUiState

@Composable
fun LaptopBrandsScreen(
    state: FixoraUiState,
    onBack: () -> Unit,
    onSelectBrand: (String) -> Unit
) {
    BackHandler(onBack = onBack)
    val rows = remember(state.brands) { state.brands.chunked(2) }

    Column(modifier = Modifier.fillMaxSize()) {
        FixoraTopBar(
            title = "Laptop Brands",
            subtitle = if (state.brands.isNotEmpty()) "${state.brands.size} live OEM ecosystems" else "Awaiting ARU Admin brands",
            onBack = onBack
        )
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (rows.isEmpty()) {
                item {
                    GlassCard(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(20.dp)) {
                        Column(modifier = Modifier.padding(20.dp)) {
                            Text("No brands added yet", style = MaterialTheme.typography.titleMedium.copy(color = PremiumWhite, fontWeight = FontWeight.Bold))
                            Spacer(Modifier.height(4.dp))
                            Text("Brands uploaded by ARU Admin appear here immediately.", style = MaterialTheme.typography.bodySmall.copy(color = MistText))
                        }
                    }
                }
            }
            items(rows) { pair ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    pair.forEach { brand ->
                        BrandTile3D(
                            brand = brand,
                            onClick = { onSelectBrand(brand.id) },
                            compact = false,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    if (pair.size == 1) Spacer(Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
fun LaptopModelsScreen(
    state: FixoraUiState,
    initialBrandId: String,
    onBack: () -> Unit,
    onSwitchBrand: (String) -> Unit,
    onSelectModel: (String) -> Unit
) {
    BackHandler(onBack = onBack)
    val activeBrand = state.brands.find { it.id == initialBrandId } ?: state.brands.firstOrNull()
    val brandModels = remember(state.models, activeBrand?.id) {
        if (activeBrand == null) emptyList() else state.models.filter { it.brandId == activeBrand.id }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        FixoraTopBar(
            title = if (activeBrand != null) "${activeBrand.name} Laptops" else "Laptop Models",
            subtitle = "${brandModels.size} supported models ready",
            onBack = onBack
        )
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (activeBrand == null) {
                item {
                    GlassCard(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(20.dp)) {
                        Text(
                            "No brands or laptop models published by Admin yet.",
                            style = MaterialTheme.typography.bodySmall.copy(color = MistText),
                            modifier = Modifier.padding(18.dp)
                        )
                    }
                }
            } else {
                item {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(state.brands, key = { it.id }) { b ->
                            val isSel = b.id == activeBrand.id
                            Surface(
                                color = if (isSel) b.accentStart else Color.White,
                                shape = RoundedCornerShape(50),
                                border = BorderStroke(1.dp, if (isSel) b.accentStart else GlassBorder),
                                modifier = Modifier
                                    .height(48.dp)
                                    .clickable { onSwitchBrand(b.id) }
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 14.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        b.name,
                                        style = MaterialTheme.typography.labelMedium.copy(
                                            color = if (isSel) PureWhiteInk else MistText,
                                            fontWeight = if (isSel) FontWeight.Bold else FontWeight.Medium
                                        )
                                    )
                                }
                            }
                        }
                    }
                }
                if (brandModels.isEmpty()) {
                    item {
                        GlassCard(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(20.dp)) {
                            Text(
                                "No models uploaded under ${activeBrand.name} yet.",
                                style = MaterialTheme.typography.bodySmall.copy(color = MistText),
                                modifier = Modifier.padding(18.dp)
                            )
                        }
                    }
                }
                items(brandModels, key = { it.id }) { model ->
                    GlassCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .animateItem()
                            .testTag("model_card_${model.id}"),
                        shape = RoundedCornerShape(22.dp),
                        highlightAccent = activeBrand.accentStart,
                        onClick = { onSelectModel(model.id) }
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(58.dp)
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(Brush.linearGradient(listOf(activeBrand.accentStart, activeBrand.accentEnd))),
                                contentAlignment = Alignment.Center
                            ) {
                                if (model.imageUrl.isNotBlank()) {
                                    AsyncImage(
                                        model = model.imageUrl,
                                        contentDescription = model.name,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                } else {
                                    Text(
                                        text = activeBrand.monogram,
                                        style = MaterialTheme.typography.headlineSmall.copy(
                                            color = PureWhiteInk,
                                            fontWeight = FontWeight.Bold
                                        )
                                    )
                                }
                            }
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                Text(
                                    text = model.name,
                                    style = MaterialTheme.typography.titleMedium.copy(color = PremiumWhite, fontWeight = FontWeight.Bold),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${model.processor} • ${model.screenSize}",
                                    style = MaterialTheme.typography.labelSmall.copy(color = MistText),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Rounded.Memory, contentDescription = null, tint = ElectricBlue, modifier = Modifier.size(13.dp))
                                        Spacer(Modifier.width(3.dp))
                                        Text(model.ram, style = MaterialTheme.typography.labelSmall.copy(color = ElectricBlue, fontWeight = FontWeight.SemiBold))
                                    }
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Rounded.Storage, contentDescription = null, tint = PurpleAccent, modifier = Modifier.size(13.dp))
                                        Spacer(Modifier.width(3.dp))
                                        Text(model.storage, style = MaterialTheme.typography.labelSmall.copy(color = PurpleAccent, fontWeight = FontWeight.SemiBold))
                                    }
                                }
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = "₹${model.startingRepairPrice}",
                                    style = MaterialTheme.typography.titleSmall.copy(color = PremiumWhite, fontWeight = FontWeight.Bold)
                                )
                                Spacer(Modifier.height(4.dp))
                                Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = "Open model", tint = ElectricBlue, modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }
            }
        }
    }
}
