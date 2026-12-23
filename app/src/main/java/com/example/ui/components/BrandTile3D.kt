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
            .then(if (compact) Modifier.width(126.dp) else Modifier.fillMaxWidth())
            .testTag("brand_card_${brand.id}"),
        shape = RoundedCornerShape(22.dp),
        highlightAccent = brand.accentStart,
        onClick = onClick
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(if (compact) 86.dp else 112.dp)
                    .shadow(8.dp, RoundedCornerShape(16.dp), ambientColor = brand.accentStart.copy(alpha = 0.35f), spotColor = brand.accentEnd.copy(alpha = 0.35f))
                    .clip(RoundedCornerShape(16.dp))
                    .background(Brush.linearGradient(listOf(brand.accentStart, brand.accentEnd)))
                    .glossyShineSweep(durationMs = 3000, maxAlpha = 0.36f)
                    .border(1.2.dp, androidx.compose.ui.graphics.Color.White.copy(alpha = 0.65f), RoundedCornerShape(16.dp)),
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
                        style = (if (compact) MaterialTheme.typography.headlineSmall else MaterialTheme.typography.headlineMedium).copy(
                            color = PureWhiteInk,
                            fontWeight = FontWeight.ExtraBold
                        )
                    )
                }
                if (brand.modelCount > 0) {
                    Surface(
                        color = androidx.compose.ui.graphics.Color.White.copy(alpha = 0.90f),
                        shape = RoundedCornerShape(50),
                        border = BorderStroke(1.dp, brand.accentStart.copy(alpha = 0.28f)),
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(5.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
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
                style = MaterialTheme.typography.labelLarge.copy(color = PremiumWhite, fontWeight = FontWeight.ExtraBold),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
