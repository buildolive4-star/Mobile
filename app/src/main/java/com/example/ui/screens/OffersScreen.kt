package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.model.OfferItem
import com.example.ui.components.FixoraSectionHeader
import com.example.ui.components.GlassCard
import com.example.ui.components.tactileClickable
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.MistText
import com.example.ui.theme.PremiumWhite
import com.example.ui.theme.PureWhiteInk
import com.example.ui.theme.PurpleAccent
import com.example.ui.theme.SoftPink
import com.example.ui.theme.VibrantOrange
import com.example.viewmodel.FixoraUiState

@Composable
fun OffersScreen(
    state: FixoraUiState,
    onApplyOffer: (OfferItem) -> Unit,
    onTogglePrime: () -> Unit,
    onBack: (() -> Unit)? = null
) {
    if (onBack != null) {
        androidx.activity.compose.BackHandler(onBack = onBack)
    }
    androidx.compose.foundation.layout.Column(modifier = Modifier.fillMaxSize()) {
        if (onBack != null) {
            com.example.ui.components.FixoraTopBar(
                title = "Offers & Care+",
                subtitle = "Exclusive deals & loyalty points",
                onBack = onBack
            )
        }
        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (onBack == null) {
                item {
                    FixoraSectionHeader(
                        eyebrow = "Deals & Care+",
                        title = "Offers & Rewards"
                    )
                }
            }

        // Clean ARU Loyalty Vault card
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                color = ElectricBlue,
                shadowElevation = 3.dp
            ) {
                Box(
                    modifier = Modifier
                        .background(Brush.linearGradient(listOf(ElectricBlue, PurpleAccent)))
                        .padding(16.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text("ARU LOYALTY VAULT", style = MaterialTheme.typography.labelSmall.copy(color = Color.White.copy(alpha = 0.85f), fontWeight = FontWeight.SemiBold))
                                Text("${state.loyaltyPoints} Pts", style = MaterialTheme.typography.displaySmall.copy(color = PureWhiteInk, fontWeight = FontWeight.Bold))
                            }
                            Image(
                                painter = painterResource(R.drawable.sticker_gaming_laptop),
                                contentDescription = "ARU rewards",
                                contentScale = ContentScale.Fit,
                                modifier = Modifier.size(64.dp)
                            )
                        }
                        val completedCount = state.bookings.count { it.status == com.example.model.BookingStatus.COMPLETED }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Surface(
                                color = Color.White.copy(alpha = 0.22f),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(
                                    "$completedCount Completed Repairs",
                                    style = MaterialTheme.typography.labelSmall.copy(color = PureWhiteInk, fontWeight = FontWeight.SemiBold),
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 9.dp)
                                )
                            }
                            Surface(
                                color = Color.White.copy(alpha = 0.22f),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(
                                    "${state.activeOffers.size} Live Admin Deals",
                                    style = MaterialTheme.typography.labelSmall.copy(color = PureWhiteInk, fontWeight = FontWeight.SemiBold),
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 9.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        // Prime Membership Toggle
        item {
            GlassCard(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(18.dp)) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Image(
                        painter = painterResource(R.drawable.sticker_warranty_protected),
                        contentDescription = "ARU Care+ Prime",
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.size(46.dp)
                    )
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("ARU Care+ Prime", style = MaterialTheme.typography.titleSmall.copy(color = PremiumWhite, fontWeight = FontWeight.SemiBold))
                        Text("Free visits & 20% off spare parts", style = MaterialTheme.typography.labelSmall.copy(color = MistText))
                    }
                    Switch(
                        checked = state.primeActive,
                        onCheckedChange = { onTogglePrime() },
                        modifier = Modifier.testTag("offers_prime_switch")
                    )
                }
            }
        }

        // Active Featured Deal Card (live from Admin only)
        if (state.activeOffers.isNotEmpty()) {
            item {
                val featuredOffer = state.activeOffers.first()
                GlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    onClick = { onApplyOffer(featuredOffer) }
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(Icons.Rounded.CardGiftcard, contentDescription = null, tint = VibrantOrange, modifier = Modifier.size(22.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(featuredOffer.title, style = MaterialTheme.typography.titleSmall.copy(color = PremiumWhite, fontWeight = FontWeight.SemiBold))
                            Text("Tap to apply ${featuredOffer.code} • Min order ₹${featuredOffer.minOrder}", style = MaterialTheme.typography.labelSmall.copy(color = MistText))
                        }
                        Icon(Icons.Rounded.School, contentDescription = null, tint = SoftPink, modifier = Modifier.size(18.dp))
                    }
                }
            }
        }

        item {
            Text("Coupons & AMC Plans", style = MaterialTheme.typography.titleMedium.copy(color = PremiumWhite, fontWeight = FontWeight.SemiBold))
        }

        if (state.activeOffers.isEmpty()) {
            item {
                GlassCard(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(18.dp)) {
                    Text(
                        "No active promo offers published by ARU Admin right now.",
                        style = MaterialTheme.typography.bodySmall.copy(color = MistText),
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }
        }

        items(state.activeOffers, key = { it.id }) { offer ->
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .tactileClickable(scaleDown = 0.97f, strongHaptic = true, onClick = { onApplyOffer(offer) }),
                shape = RoundedCornerShape(18.dp),
                color = offer.startColor,
                shadowElevation = 2.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Brush.linearGradient(listOf(offer.startColor, offer.endColor)))
                        .padding(15.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    if (offer.imageUrl.isNotBlank()) {
                        AsyncImage(
                            model = offer.imageUrl,
                            contentDescription = offer.title,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(50.dp)
                                .clip(RoundedCornerShape(12.dp))
                        )
                        Spacer(Modifier.width(10.dp))
                    }
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Surface(
                            color = Color.White.copy(alpha = 0.24f),
                            shape = RoundedCornerShape(50),
                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.35f))
                        ) {
                            Text(
                                "${offer.badge} • ${offer.category}",
                                style = MaterialTheme.typography.labelSmall.copy(color = PureWhiteInk, fontWeight = FontWeight.SemiBold),
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                            )
                        }
                        Text(offer.title, style = MaterialTheme.typography.titleMedium.copy(color = PureWhiteInk, fontWeight = FontWeight.Bold))
                        Text(offer.subtitle, style = MaterialTheme.typography.bodySmall.copy(color = Color.White.copy(alpha = 0.92f)))
                    }
                    Spacer(Modifier.width(10.dp))
                    Surface(color = PureWhiteInk, shape = RoundedCornerShape(12.dp)) {
                        Column(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(offer.code, style = MaterialTheme.typography.labelSmall.copy(color = offer.startColor, fontWeight = FontWeight.Bold))
                            Text("APPLY", style = MaterialTheme.typography.labelSmall.copy(color = PremiumWhite, fontWeight = FontWeight.Bold))
                        }
                    }
                }
            }
        }

        // Warranty Offers strictly from ARU Admin
        item {
            Text(
                "Warranty Offers",
                style = MaterialTheme.typography.titleMedium.copy(color = PremiumWhite, fontWeight = FontWeight.SemiBold)
            )
        }
        if (state.warrantyOffers.isEmpty()) {
            item {
                GlassCard(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(18.dp)) {
                    Text(
                        "No warranty offers published by ARU Admin yet.",
                        style = MaterialTheme.typography.bodySmall.copy(color = MistText),
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }
        } else {
            items(state.warrantyOffers, key = { it.id }) { wo ->
                GlassCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("warranty_offer_${wo.id}"),
                    shape = RoundedCornerShape(18.dp),
                    highlightAccent = EmeraldSuccess
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        if (wo.imageUrl.isNotBlank()) {
                            AsyncImage(
                                model = wo.imageUrl,
                                contentDescription = wo.title,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(56.dp)
                                    .clip(RoundedCornerShape(12.dp))
                            )
                        } else {
                            Image(
                                painter = painterResource(R.drawable.sticker_warranty_protected),
                                contentDescription = wo.title,
                                contentScale = ContentScale.Fit,
                                modifier = Modifier.size(56.dp)
                            )
                        }
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Surface(color = EmeraldSuccess.copy(alpha = 0.12f), shape = RoundedCornerShape(50)) {
                                Text(
                                    text = listOf(wo.badge, wo.durationLabel).filter { it.isNotBlank() }.joinToString(" • "),
                                    style = MaterialTheme.typography.labelSmall.copy(color = EmeraldSuccess, fontWeight = FontWeight.Bold),
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                )
                            }
                            Text(wo.title, style = MaterialTheme.typography.titleSmall.copy(color = PremiumWhite, fontWeight = FontWeight.Bold))
                            if (wo.subtitle.isNotBlank()) {
                                Text(wo.subtitle, style = MaterialTheme.typography.bodySmall.copy(color = MistText))
                            }
                        }
                        Text(
                            text = if (wo.price > 0) "₹${wo.price}" else "FREE",
                            style = MaterialTheme.typography.titleMedium.copy(color = EmeraldSuccess, fontWeight = FontWeight.Bold)
                        )
                    }
                }
            }
        }
        }
    }
}
