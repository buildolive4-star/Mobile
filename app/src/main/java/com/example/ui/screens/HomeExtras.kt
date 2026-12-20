package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.LocalShipping
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.LaptopService
import com.example.model.OfferItem
import com.example.model.QuickActionItem
import com.example.ui.components.GlassCard
import com.example.ui.components.GlassSheenOverlay
import com.example.ui.components.LaptopServiceArtwork3D
import com.example.ui.components.QuickActionIconBadge
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.MistText
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.PremiumWhite
import com.example.ui.theme.PureWhiteInk
import com.example.ui.theme.PurpleAccent
import com.example.ui.theme.SlateMuted
import com.example.ui.theme.SoftPink
import com.example.ui.theme.VibrantOrange

@Composable
fun QuickActionGrid(
    items: List<QuickActionItem>,
    onActionClick: (QuickActionItem) -> Unit,
    modifier: Modifier = Modifier
) {
    val rows = items.chunked(3)
    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        rows.forEach { rowItems ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                rowItems.forEach { item ->
                    GlassCard(
                        modifier = Modifier
                            .weight(1f)
                            .testTag("quick_action_${item.id}"),
                        shape = RoundedCornerShape(18.dp),
                        highlightAccent = item.startColor,
                        onClick = { onActionClick(item) }
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 10.dp, horizontal = 6.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            QuickActionIconBadge(
                                kind = item.kind,
                                startColor = item.startColor,
                                endColor = item.endColor
                            )
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = item.title,
                                style = MaterialTheme.typography.labelMedium.copy(
                                    color = PremiumWhite,
                                    fontWeight = FontWeight.Bold
                                ),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = item.subtitle,
                                style = MaterialTheme.typography.labelSmall.copy(color = MistText),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun LaptopServiceGridCard(
    service: LaptopService,
    onBookClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    GlassCard(
        modifier = modifier.testTag("service_card_${service.id}"),
        shape = RoundedCornerShape(20.dp),
        highlightAccent = service.accentColor,
        onClick = onBookClick
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(11.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                LaptopServiceArtwork3D(
                    kind = service.kind,
                    primaryColor = service.accentColor,
                    secondaryColor = service.secondaryColor,
                    size = 48.dp
                )
                Surface(
                    color = service.accentColor.copy(alpha = 0.12f),
                    shape = RoundedCornerShape(50),
                    border = BorderStroke(1.dp, service.accentColor.copy(alpha = 0.25f))
                ) {
                    Text(
                        text = service.duration,
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = service.accentColor,
                            fontWeight = FontWeight.Bold
                        ),
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                    )
                }
            }
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = service.name,
                    style = MaterialTheme.typography.titleSmall.copy(
                        color = PremiumWhite,
                        fontWeight = FontWeight.Bold
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = service.shortDesc,
                    style = MaterialTheme.typography.labelSmall.copy(color = MistText),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "₹${service.startingPrice}",
                            style = MaterialTheme.typography.titleSmall.copy(
                                color = PremiumWhite,
                                fontWeight = FontWeight.Bold
                            )
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = "₹${service.originalPrice}",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = SlateMuted,
                                textDecoration = TextDecoration.LineThrough
                            )
                        )
                    }
                    Text(
                        text = "${service.warrantyLabel} Warranty",
                        style = MaterialTheme.typography.labelSmall.copy(color = EmeraldSuccess, fontWeight = FontWeight.Medium)
                    )
                }
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(Brush.linearGradient(listOf(service.accentColor, service.secondaryColor)))
                        .clickable(onClick = onBookClick)
                        .padding(horizontal = 12.dp, vertical = 7.dp)
                ) {
                    Text(
                        text = "Book",
                        style = MaterialTheme.typography.labelMedium.copy(
                            color = PureWhiteInk,
                            fontWeight = FontWeight.SemiBold
                        )
                    )
                }
            }
        }
    }
}

@Composable
fun OfferMiniCarouselCard(
    offer: OfferItem,
    onApply: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .width(232.dp)
            .clip(RoundedCornerShape(22.dp))
            .background(Brush.linearGradient(listOf(offer.startColor, offer.endColor)))
            .testTag("home_offer_${offer.id}")
            .clickable(onClick = onApply)
    ) {
        GlassSheenOverlay(durationMs = 4200, alpha = 0.22f)
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    color = Color.White.copy(alpha = 0.24f),
                    shape = RoundedCornerShape(50)
                ) {
                    Text(
                        text = offer.badge,
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = PureWhiteInk,
                            fontWeight = FontWeight.Bold
                        ),
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
                Icon(
                    imageVector = Icons.Rounded.Bolt,
                    contentDescription = null,
                    tint = Color.White.copy(alpha = 0.9f),
                    modifier = Modifier.size(18.dp)
                )
            }
            Text(
                text = offer.title,
                style = MaterialTheme.typography.titleMedium.copy(
                    color = PureWhiteInk,
                    fontWeight = FontWeight.Bold
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = offer.subtitle,
                style = MaterialTheme.typography.labelSmall.copy(color = Color.White.copy(alpha = 0.88f)),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(2.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "CODE: ${offer.code}",
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = PureWhiteInk,
                        fontWeight = FontWeight.Bold
                    )
                )
                Surface(color = PureWhiteInk, shape = RoundedCornerShape(50)) {
                    Text(
                        text = "Apply",
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = offer.startColor,
                            fontWeight = FontWeight.Bold
                        ),
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }
        }
    }
}

private data class TrustBadge(val title: String, val subtitle: String, val icon: ImageVector, val color: Color)

@Composable
fun TrustGrid(modifier: Modifier = Modifier) {
    val badges = listOf(
        TrustBadge("Verified Engineers", "Background-checked & certified", Icons.Rounded.VerifiedUser, ElectricBlue),
        TrustBadge("OEM Spare Parts", "Serial-verified components", Icons.Rounded.Memory, PurpleAccent),
        TrustBadge("Doorstep Service", "45-min arrival with ESD kit", Icons.Rounded.LocalShipping, VibrantOrange),
        TrustBadge("Service Warranty", "Up to 24-month digital cover", Icons.Rounded.Shield, EmeraldSuccess)
    )
    val rows = badges.chunked(2)
    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        rows.forEach { pair ->
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                pair.forEach { b ->
                    GlassCard(
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(18.dp),
                        highlightAccent = b.color
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(11.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(b.color.copy(alpha = 0.14f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = b.icon,
                                    contentDescription = b.title,
                                    tint = b.color,
                                    modifier = Modifier.size(19.dp)
                                )
                            }
                            Spacer(Modifier.width(9.dp))
                            Column {
                                Text(
                                    text = b.title,
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        color = PremiumWhite,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = b.subtitle,
                                    style = MaterialTheme.typography.labelSmall.copy(color = MistText),
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
