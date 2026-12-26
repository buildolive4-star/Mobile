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
            .then(if (compact) Modifier.width(114.dp) else Modifier.fillMaxWidth())
            .testTag("brand_card_${brand.id}"),
        shape = RoundedCornerShape(14.dp),
        onClick = onClick
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(7.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(if (compact) 74.dp else 100.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(Brush.linearGradient(listOf(brand.accentStart, brand.accentEnd))),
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
                    Text(
                        text = brand.monogram,
                        style = (if (compact) MaterialTheme.typography.titleLarge else MaterialTheme.typography.headlineSmall).copy(
                            color = PureWhiteInk,
                            fontWeight = FontWeight.Bold
                        )
                    )
                }
                if (brand.modelCount > 0) {
                    Surface(
                        color = androidx.compose.ui.graphics.Color.White.copy(alpha = 0.92f),
                        shape = RoundedCornerShape(50),
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(4.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.LaptopMac,
                                contentDescription = null,
                                tint = brand.accentStart,
                                modifier = Modifier.size(10.dp)
                            )
                            Spacer(Modifier.width(2.dp))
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
            }
            Text(
                text = brand.name,
                style = MaterialTheme.typography.labelMedium.copy(
                    color = PremiumWhite,
                    fontWeight = FontWeight.SemiBold
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
