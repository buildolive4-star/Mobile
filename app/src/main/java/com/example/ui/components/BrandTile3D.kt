package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.LaptopMac
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.LaptopBrand
import com.example.ui.theme.MistText
import com.example.ui.theme.PremiumWhite
import com.example.ui.theme.PureWhiteInk

@Composable
fun BrandTile3D(
    brand: LaptopBrand,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    compact: Boolean = true
) {
    GlassCard(
        modifier = modifier
            .then(if (compact) Modifier.width(128.dp) else Modifier.fillMaxWidth())
            .testTag("brand_card_${brand.id}"),
        shape = RoundedCornerShape(20.dp),
        highlightAccent = brand.accentStart,
        onClick = onClick
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(if (compact) 44.dp else 52.dp)
                        .shadow(10.dp, RoundedCornerShape(15.dp), ambientColor = brand.accentStart.copy(alpha = 0.45f), spotColor = brand.accentEnd.copy(alpha = 0.45f))
                        .clip(RoundedCornerShape(15.dp))
                        .background(brand.accentStart.copy(alpha = 0.65f))
                        .padding(bottom = 3.dp)
                        .clip(RoundedCornerShape(15.dp))
                        .background(Brush.linearGradient(listOf(brand.accentStart, brand.accentEnd)))
                        .border(1.2.dp, androidx.compose.ui.graphics.Color.White.copy(alpha = 0.55f), RoundedCornerShape(15.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    if (brand.imageUrl.isNotBlank()) {
                        coil.compose.AsyncImage(
                            model = brand.imageUrl,
                            contentDescription = brand.name,
                            contentScale = androidx.compose.ui.layout.ContentScale.Crop,
                            modifier = Modifier.matchParentSize()
                        )
                    } else {
                        GlassSheenOverlay(durationMs = 4600, alpha = 0.22f)
                        Text(
                            text = brand.monogram,
                            style = (if (compact) MaterialTheme.typography.titleMedium else MaterialTheme.typography.titleLarge).copy(
                                color = PureWhiteInk,
                                fontWeight = FontWeight.Bold
                            )
                        )
                    }
                }
                Surface(
                    color = brand.accentStart.copy(alpha = 0.12f),
                    shape = RoundedCornerShape(50),
                    border = BorderStroke(1.dp, brand.accentStart.copy(alpha = 0.25f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.LaptopMac,
                            contentDescription = null,
                            tint = brand.accentStart,
                            modifier = Modifier.size(11.dp)
                        )
                        Spacer(Modifier.width(3.dp))
                        Text(
                            text = "${brand.modelCount}",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = brand.accentStart,
                                fontWeight = FontWeight.Bold
                            )
                        )
                    }
                }
            }
            Column {
                Text(
                    text = brand.name,
                    style = MaterialTheme.typography.titleSmall.copy(color = PremiumWhite, fontWeight = FontWeight.Bold),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(1.dp))
                Text(
                    text = brand.popularModelsText,
                    style = MaterialTheme.typography.bodySmall.copy(color = MistText),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
