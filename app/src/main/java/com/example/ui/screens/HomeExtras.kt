package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Computer
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Handshake
import androidx.compose.material.icons.rounded.LaptopMac
import androidx.compose.material.icons.rounded.LocalShipping
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Storage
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
import coil.compose.AsyncImage
import com.example.model.LaptopService
import com.example.model.OfferItem
import com.example.model.QuickActionItem
import com.example.model.QuickActionKind
import com.example.ui.components.drawableForLaptopService
import com.example.ui.components.tactileClickable
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.MistText
import com.example.ui.theme.PremiumWhite
import com.example.ui.theme.PureWhiteInk
import com.example.ui.theme.PurpleAccent
import com.example.ui.theme.SlateMuted
import com.example.ui.theme.SoftPink
import com.example.ui.theme.VibrantOrange

private val CardBorder = Color(0xFFE8EAF2)

/**
 * Clean, airy 3x2 Quick Services grid with crisp white surfaces and soft pastel icon circles.
 * Replaces loud stacked rainbow boxes for effortless Apple/Urban-Company clarity and 120fps scrolling.
 */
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
                    val icon: ImageVector = when (item.kind) {
                        QuickActionKind.LAPTOP_REPAIR -> Icons.Rounded.LaptopMac
                        QuickActionKind.COMPUTER_REPAIR -> Icons.Rounded.Computer
                        QuickActionKind.SOFTWARE_INSTALL -> Icons.Rounded.Download
                        QuickActionKind.DATA_RECOVERY -> Icons.Rounded.Storage
                        QuickActionKind.VIRUS_REMOVAL -> Icons.Rounded.Security
                        QuickActionKind.PERFORMANCE_BOOST -> Icons.Rounded.Speed
                    }
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .testTag("quick_action_${item.id}")
                            .tactileClickable(
                                rippleColor = item.startColor.copy(alpha = 0.14f),
                                scaleDown = 0.95f,
                                onClick = { onActionClick(item) }
                            ),
                        shape = RoundedCornerShape(16.dp),
                        color = Color.White,
                        border = BorderStroke(1.dp, CardBorder),
                        shadowElevation = 1.dp
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 8.dp, vertical = 10.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(item.startColor.copy(alpha = 0.12f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = icon,
                                    contentDescription = item.title,
                                    tint = item.startColor,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Text(
                                text = item.title,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = PremiumWhite,
                                    fontWeight = FontWeight.SemiBold
                                ),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * Clean single-layer Service Card with crisp product photo, clear pricing, and calm Book pill.
 */
@Composable
fun LaptopServiceGridCard(
    service: LaptopService,
    onBookClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .testTag("service_card_${service.id}")
            .tactileClickable(
                rippleColor = ElectricBlue.copy(alpha = 0.12f),
                scaleDown = 0.97f,
                onClick = onBookClick
            ),
        shape = RoundedCornerShape(18.dp),
        color = Color.White,
        border = BorderStroke(1.dp, CardBorder),
        shadowElevation = 2.dp
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(88.dp)
                    .padding(6.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xFFF4F6FA))
            ) {
                if (service.imageUrl.isNotBlank()) {
                    AsyncImage(
                        model = service.imageUrl,
                        contentDescription = service.name,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Image(
                        painter = painterResource(drawableForLaptopService(service.kind)),
                        contentDescription = service.name,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }
                Surface(
                    color = Color.White.copy(alpha = 0.94f),
                    shape = RoundedCornerShape(50),
                    shadowElevation = 1.dp,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(5.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Schedule,
                            contentDescription = null,
                            tint = MistText,
                            modifier = Modifier.size(10.dp)
                        )
                        Spacer(Modifier.width(3.dp))
                        Text(
                            text = service.duration,
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = PremiumWhite,
                                fontWeight = FontWeight.Medium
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
                        fontWeight = FontWeight.SemiBold
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = service.warrantyLabel + " warranty",
                    style = MaterialTheme.typography.labelSmall.copy(color = EmeraldSuccess, fontWeight = FontWeight.Medium),
                    maxLines = 1
                )
                Spacer(Modifier.height(3.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "₹${service.startingPrice}",
                            style = MaterialTheme.typography.titleSmall.copy(
                                color = PremiumWhite,
                                fontWeight = FontWeight.Bold
                            )
                        )
                        Text(
                            text = "₹${service.originalPrice}",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = SlateMuted,
                                textDecoration = TextDecoration.LineThrough
                            )
                        )
                    }

                    Surface(
                        color = ElectricBlue,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.tactileClickable(
                            rippleColor = Color.White.copy(alpha = 0.25f),
                            scaleDown = 0.92f,
                            strongHaptic = true,
                            onClick = onBookClick
                        )
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Book",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = PureWhiteInk,
                                    fontWeight = FontWeight.SemiBold
                                )
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * Calm 4-column feature strip with clean white cards and tinted icon wells.
 */
@Composable
fun HomeFeatureMiniStrip(
    onOpenDiagnosis: () -> Unit,
    onOpenSupport: () -> Unit,
    onOpenOffers: () -> Unit,
    onOpenTechnicians: () -> Unit,
    modifier: Modifier = Modifier
) {
    data class FeatureTile(val title: String, val icon: ImageVector, val color: Color, val onClick: () -> Unit)
    val tiles = listOf(
        FeatureTile("3D Scan", Icons.Rounded.ViewInAr, PurpleAccent, onOpenDiagnosis),
        FeatureTile("Support", Icons.Rounded.SupportAgent, SoftPink, onOpenSupport),
        FeatureTile("Warranty", Icons.Rounded.Shield, EmeraldSuccess, onOpenOffers),
        FeatureTile("Experts", Icons.Rounded.Handshake, ElectricBlue, onOpenTechnicians)
    )
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        tiles.forEach { t ->
            Surface(
                modifier = Modifier
                    .weight(1f)
                    .tactileClickable(
                        rippleColor = t.color.copy(alpha = 0.14f),
                        scaleDown = 0.94f,
                        onClick = t.onClick
                    ),
                shape = RoundedCornerShape(14.dp),
                color = Color.White,
                border = BorderStroke(1.dp, CardBorder)
            ) {
                Column(
                    modifier = Modifier.padding(vertical = 10.dp, horizontal = 4.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = t.icon,
                        contentDescription = t.title,
                        tint = t.color,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = t.title,
                        style = MaterialTheme.typography.labelSmall.copy(color = PremiumWhite, fontWeight = FontWeight.Medium),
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
    Surface(
        modifier = modifier
            .width(220.dp)
            .testTag("home_offer_${offer.id}")
            .tactileClickable(
                rippleColor = Color.White.copy(alpha = 0.25f),
                scaleDown = 0.96f,
                onClick = onApply
            ),
        shape = RoundedCornerShape(18.dp),
        color = offer.startColor,
        shadowElevation = 2.dp
    ) {
        Box(
            modifier = Modifier
                .background(Brush.linearGradient(listOf(offer.startColor, offer.endColor)))
                .padding(14.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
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
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                        )
                    }
                    if (offer.imageUrl.isNotBlank()) {
                        AsyncImage(
                            model = offer.imageUrl,
                            contentDescription = offer.title,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(28.dp)
                                .clip(RoundedCornerShape(8.dp))
                        )
                    } else {
                        Icon(Icons.Rounded.Bolt, contentDescription = null, tint = PureWhiteInk, modifier = Modifier.size(16.dp))
                    }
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
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(2.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = offer.code,
                        style = MaterialTheme.typography.labelSmall.copy(color = PureWhiteInk, fontWeight = FontWeight.Bold)
                    )
                    Surface(color = PureWhiteInk, shape = RoundedCornerShape(50)) {
                        Text(
                            text = "Apply",
                            style = MaterialTheme.typography.labelSmall.copy(color = offer.startColor, fontWeight = FontWeight.Bold),
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                        )
                    }
                }
            }
        }
    }
}

private data class TrustBadge(val title: String, val subtitle: String, val icon: ImageVector, val color: Color)

@Composable
fun TrustGrid(modifier: Modifier = Modifier) {
    val badges = listOf(
        TrustBadge("Verified Engineers", "Assigned by Admin", Icons.Rounded.VerifiedUser, ElectricBlue),
        TrustBadge("OEM Parts", "Serial-verified spares", Icons.Rounded.Memory, PurpleAccent),
        TrustBadge("Doorstep Service", "Home or office ESD kit", Icons.Rounded.LocalShipping, VibrantOrange),
        TrustBadge("Service Warranty", "Digital warranty cover", Icons.Rounded.Shield, EmeraldSuccess)
    )
    val rows = badges.chunked(2)
    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        rows.forEach { pair ->
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                pair.forEach { b ->
                    Surface(
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(16.dp),
                        color = Color.White,
                        border = BorderStroke(1.dp, CardBorder)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(11.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .background(b.color.copy(alpha = 0.12f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(imageVector = b.icon, contentDescription = b.title, tint = b.color, modifier = Modifier.size(18.dp))
                            }
                            Spacer(Modifier.width(9.dp))
                            Column {
                                Text(
                                    text = b.title,
                                    style = MaterialTheme.typography.labelMedium.copy(color = PremiumWhite, fontWeight = FontWeight.SemiBold),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = b.subtitle,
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
}
