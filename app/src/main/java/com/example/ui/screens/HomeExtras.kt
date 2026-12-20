package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Handshake
import androidx.compose.material.icons.rounded.LocalShipping
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.SupportAgent
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material.icons.rounded.ViewInAr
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.LaptopService
import com.example.model.OfferItem
import com.example.model.QuickActionItem
import com.example.ui.components.GlassCard
import com.example.ui.components.GlassSheenOverlay
import com.example.ui.components.QuickActionIconBadge
import com.example.ui.components.drawableForLaptopService
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.MistText
import com.example.ui.theme.PremiumWhite
import com.example.ui.theme.PureWhiteInk
import com.example.ui.theme.PurpleAccent
import com.example.ui.theme.SlateMuted
import com.example.ui.theme.SoftPink
import com.example.ui.theme.VibrantOrange

/**
 * Full-color glossy 3x2 Quick Services grid matching the vibrant mockup aesthetic.
 */
@Composable
fun QuickActionGrid(
    items: List<QuickActionItem>,
    onActionClick: (QuickActionItem) -> Unit,
    modifier: Modifier = Modifier
) {
    val rows = items.chunked(3)
    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(9.dp)) {
        rows.forEach { rowItems ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(9.dp)
            ) {
                rowItems.forEach { item ->
                    val shape = RoundedCornerShape(18.dp)
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(104.dp)
                            .shadow(
                                elevation = 8.dp,
                                shape = shape,
                                ambientColor = item.startColor.copy(alpha = 0.35f),
                                spotColor = item.endColor.copy(alpha = 0.4f)
                            )
                            .clip(shape)
                            .background(Brush.linearGradient(listOf(item.startColor, item.endColor)))
                            .border(1.dp, Color.White.copy(alpha = 0.42f), shape)
                            .testTag("quick_action_${item.id}")
                            .clickable { onActionClick(item) }
                    ) {
                        GlassSheenOverlay(durationMs = 4800, alpha = 0.16f)
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 9.dp, vertical = 9.dp),
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            QuickActionIconBadge(
                                kind = item.kind,
                                startColor = item.startColor,
                                endColor = item.endColor
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.Bottom,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = item.title,
                                        style = MaterialTheme.typography.labelMedium.copy(
                                            color = PureWhiteInk,
                                            fontWeight = FontWeight.Bold
                                        ),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = item.subtitle,
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            color = Color.White.copy(alpha = 0.88f)
                                        ),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Box(
                                    modifier = Modifier
                                        .size(22.dp)
                                        .clip(CircleShape)
                                        .background(Color.White.copy(alpha = 0.28f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                        contentDescription = null,
                                        tint = PureWhiteInk,
                                        modifier = Modifier.size(13.dp)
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

/**
 * Photorealistic 3D Product Service Card matching the glossy bordered mockup cards.
 */
@Composable
fun LaptopServiceGridCard(
    service: LaptopService,
    onBookClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(20.dp)
    Box(
        modifier = modifier
            .shadow(
                elevation = 8.dp,
                shape = shape,
                ambientColor = service.accentColor.copy(alpha = 0.22f),
                spotColor = service.secondaryColor.copy(alpha = 0.24f)
            )
            .clip(shape)
            .background(
                Brush.verticalGradient(
                    listOf(
                        service.accentColor.copy(alpha = 0.08f),
                        Color.White,
                        Color.White
                    )
                )
            )
            .border(
                width = 1.4.dp,
                brush = Brush.linearGradient(
                    listOf(
                        service.accentColor.copy(alpha = 0.48f),
                        service.secondaryColor.copy(alpha = 0.30f)
                    )
                ),
                shape = shape
            )
            .testTag("service_card_${service.id}")
            .clickable(onClick = onBookClick)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Top photorealistic 3D image banner with floating duration pill
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(98.dp)
                    .padding(6.dp)
                    .clip(RoundedCornerShape(15.dp))
            ) {
                Image(
                    painter = painterResource(drawableForLaptopService(service.kind)),
                    contentDescription = service.name,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                // Glossy top duration pill
                Surface(
                    color = Color.White.copy(alpha = 0.92f),
                    shape = RoundedCornerShape(50),
                    border = BorderStroke(1.dp, service.accentColor.copy(alpha = 0.30f)),
                    shadowElevation = 3.dp,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(6.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Schedule,
                            contentDescription = null,
                            tint = service.accentColor,
                            modifier = Modifier.size(11.dp)
                        )
                        Spacer(Modifier.width(3.dp))
                        Text(
                            text = service.duration,
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = PremiumWhite,
                                fontWeight = FontWeight.SemiBold
                            )
                        )
                    }
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 10.dp, end = 10.dp, top = 2.dp, bottom = 10.dp),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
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
                Spacer(Modifier.height(3.dp))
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
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.Shield,
                                contentDescription = null,
                                tint = EmeraldSuccess,
                                modifier = Modifier.size(11.dp)
                            )
                            Spacer(Modifier.width(3.dp))
                            Text(
                                text = "${service.warrantyLabel} Warranty",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = EmeraldSuccess,
                                    fontWeight = FontWeight.SemiBold
                                )
                            )
                        }
                    }

                    Box(
                        modifier = Modifier
                            .shadow(4.dp, RoundedCornerShape(11.dp), ambientColor = service.accentColor.copy(alpha = 0.35f))
                            .clip(RoundedCornerShape(11.dp))
                            .background(Brush.horizontalGradient(listOf(service.accentColor, service.secondaryColor)))
                            .clickable(onClick = onBookClick)
                            .padding(horizontal = 9.dp, vertical = 7.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "Book",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = PureWhiteInk,
                                    fontWeight = FontWeight.Bold
                                )
                            )
                            Spacer(Modifier.width(2.dp))
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                contentDescription = null,
                                tint = PureWhiteInk,
                                modifier = Modifier.size(12.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * 4-column vibrant glossy highlight tiles matching the bottom of the Home mockup.
 */
@Composable
fun HomeFeatureMiniStrip(
    onOpenDiagnosis: () -> Unit,
    onOpenSupport: () -> Unit,
    onOpenOffers: () -> Unit,
    onOpenTechnicians: () -> Unit,
    modifier: Modifier = Modifier
) {
    data class FeatureTile(
        val title: String,
        val subtitle: String,
        val icon: ImageVector,
        val start: Color,
        val end: Color,
        val onClick: () -> Unit
    )
    val tiles = listOf(
        FeatureTile("3D Diagnosis", "Spot 10 faults", Icons.Rounded.ViewInAr, PurpleAccent, Color(0xFF9333EA), onOpenDiagnosis),
        FeatureTile("24×7 Support", "Live Chat", Icons.Rounded.SupportAgent, SoftPink, Color(0xFFE11D48), onOpenSupport),
        FeatureTile("Warranty", "Assured", Icons.Rounded.Shield, Color(0xFF16A34A), Color(0xFF22C55E), onOpenOffers),
        FeatureTile("Trusted", "Service", Icons.Rounded.Handshake, ElectricBlue, Color(0xFF0EA5E9), onOpenTechnicians)
    )
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        tiles.forEach { t ->
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(82.dp)
                    .shadow(6.dp, RoundedCornerShape(16.dp), ambientColor = t.start.copy(alpha = 0.35f))
                    .clip(RoundedCornerShape(16.dp))
                    .background(Brush.verticalGradient(listOf(t.start, t.end)))
                    .border(1.dp, Color.White.copy(alpha = 0.38f), RoundedCornerShape(16.dp))
                    .clickable(onClick = t.onClick)
                    .padding(horizontal = 4.dp, vertical = 8.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                    Icon(
                        imageVector = t.icon,
                        contentDescription = t.title,
                        tint = PureWhiteInk,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(Modifier.height(5.dp))
                    Text(
                        text = t.title,
                        style = MaterialTheme.typography.labelSmall.copy(color = PureWhiteInk, fontWeight = FontWeight.Bold),
                        maxLines = 1,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = t.subtitle,
                        style = MaterialTheme.typography.labelSmall.copy(color = Color.White.copy(alpha = 0.85f)),
                        maxLines = 1,
                        textAlign = TextAlign.Center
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
            .shadow(8.dp, RoundedCornerShape(20.dp), ambientColor = offer.startColor.copy(alpha = 0.30f))
            .clip(RoundedCornerShape(20.dp))
            .background(Brush.linearGradient(listOf(offer.startColor, offer.endColor)))
            .border(1.dp, Color.White.copy(alpha = 0.38f), RoundedCornerShape(20.dp))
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
                        style = MaterialTheme.typography.labelSmall.copy(color = PureWhiteInk, fontWeight = FontWeight.SemiBold),
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
                Icon(Icons.Rounded.Bolt, contentDescription = null, tint = Color.White.copy(alpha = 0.92f), modifier = Modifier.size(18.dp))
            }
            Text(
                text = offer.title,
                style = MaterialTheme.typography.titleMedium.copy(color = PureWhiteInk, fontWeight = FontWeight.Bold),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = offer.subtitle,
                style = MaterialTheme.typography.labelSmall.copy(color = Color.White.copy(alpha = 0.90f)),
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
                    text = "Code: ${offer.code}",
                    style = MaterialTheme.typography.labelSmall.copy(color = PureWhiteInk, fontWeight = FontWeight.SemiBold)
                )
                Surface(color = PureWhiteInk, shape = RoundedCornerShape(50)) {
                    Text(
                        text = "Apply",
                        style = MaterialTheme.typography.labelSmall.copy(color = offer.startColor, fontWeight = FontWeight.Bold),
                        modifier = Modifier.padding(horizontal = 11.dp, vertical = 4.dp)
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
                                Icon(imageVector = b.icon, contentDescription = b.title, tint = b.color, modifier = Modifier.size(19.dp))
                            }
                            Spacer(Modifier.width(9.dp))
                            Column {
                                Text(
                                    text = b.title,
                                    style = MaterialTheme.typography.labelMedium.copy(color = PremiumWhite, fontWeight = FontWeight.Bold),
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
