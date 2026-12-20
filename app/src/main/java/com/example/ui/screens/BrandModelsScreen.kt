package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Smartphone
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import com.example.model.PhoneBrand
import com.example.model.PhoneModel
import com.example.ui.components.BrandTile3D
import com.example.ui.components.FixoraTopBar
import com.example.ui.components.GlassCard
import com.example.ui.components.GlowingTagChip
import com.example.ui.theme.MistText
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.PremiumWhite

@Composable
fun BrandModelsScreen(
    initialBrandId: String,
    brands: List<PhoneBrand>,
    models: List<PhoneModel>,
    onBack: () -> Unit,
    onSelectModel: (String) -> Unit
) {
    BackHandler(onBack = onBack)

    var activeBrandId by remember(initialBrandId) { mutableStateOf(initialBrandId) }
    val activeBrand = brands.find { it.id == activeBrandId } ?: brands.first()
    val brandModels = remember(activeBrandId, models) {
        models.filter { it.brandId == activeBrandId }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        FixoraTopBar(
            title = "${activeBrand.name} Devices",
            subtitle = activeBrand.tagline,
            onBack = onBack
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(top = 8.dp, bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Horizontal 10-Brand Switcher
            item {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(brands, key = { it.id }) { brand ->
                        BrandTile3D(
                            brand = brand,
                            isSelected = brand.id == activeBrandId,
                            onClick = { activeBrandId = brand.id }
                        )
                    }
                }
            }

            item {
                Text(
                    text = "AVAILABLE MODELS (${brandModels.size})",
                    style = MaterialTheme.typography.labelSmall.copy(color = NeonCyan),
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 4.dp)
                )
            }

            items(brandModels, key = { it.id }) { model ->
                GlassCard(
                    onClick = { onSelectModel(model.id) },
                    highlightAccent = activeBrand.accentColor,
                    shape = RoundedCornerShape(26.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp)
                        .testTag("model_card_${model.id}")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Mini stylized 3D chassis preview
                        Box(
                            modifier = Modifier
                                .width(66.dp)
                                .height(106.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(
                                    Brush.linearGradient(
                                        listOf(
                                            model.colors.firstOrNull()?.edgeHighlight ?: activeBrand.accentColor,
                                            model.colors.firstOrNull()?.chassisHex ?: Color(0xFF1A2236)
                                        )
                                    )
                                )
                                .border(
                                    1.dp,
                                    activeBrand.accentColor.copy(alpha = 0.55f),
                                    RoundedCornerShape(16.dp)
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(4.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(
                                        Brush.verticalGradient(
                                            listOf(Color(0xFF1A2844), activeBrand.accentColor.copy(alpha = 0.65f), Color(0xFF101A2F))
                                        )
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Smartphone,
                                    contentDescription = model.name,
                                    tint = PremiumWhite.copy(alpha = 0.85f),
                                    modifier = Modifier.size(26.dp)
                                )
                            }
                        }

                        Spacer(Modifier.width(16.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                GlowingTagChip(label = model.releaseYear, accent = activeBrand.accentColor)
                                if (model.isPopular) {
                                    GlowingTagChip(label = "POPULAR", accent = NeonCyan)
                                }
                            }
                            Spacer(Modifier.height(8.dp))
                            Text(
                                text = model.name,
                                style = MaterialTheme.typography.titleLarge.copy(color = PremiumWhite),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${model.displaySpec} • ${model.chipset}",
                                style = MaterialTheme.typography.bodySmall.copy(color = MistText),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(Modifier.height(10.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    model.colors.forEach { swatch ->
                                        Box(
                                            modifier = Modifier
                                                .size(16.dp)
                                                .clip(CircleShape)
                                                .background(swatch.chassisHex)
                                                .border(1.dp, swatch.edgeHighlight, CircleShape)
                                        )
                                    }
                                }
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = "From $${model.startingRepairPrice}",
                                        style = MaterialTheme.typography.labelMedium.copy(
                                            color = NeonCyan,
                                            fontWeight = FontWeight.Bold
                                        )
                                    )
                                    Spacer(Modifier.width(4.dp))
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                        contentDescription = "Inspect ${model.name}",
                                        tint = NeonCyan,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
