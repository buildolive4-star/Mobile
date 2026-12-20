package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.OfferItem
import com.example.ui.components.FixoraSectionHeader
import com.example.ui.components.GlassCard
import com.example.ui.components.GlassSheenOverlay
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
    onRedeemPoints: (Int, String) -> Unit,
    onTogglePrime: () -> Unit,
    onCopyReferral: () -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 10.dp, bottom = 104.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            FixoraSectionHeader(
                eyebrow = "Deals & Care+",
                title = "Offers & Membership"
            )
        }

        // Loyalty Points Hero (Extruded 3D Vault)
        item {
            Box(modifier = Modifier.fillMaxWidth()) {
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .padding(top = 6.dp)
                        .shadow(16.dp, RoundedCornerShape(25.dp), ambientColor = PurpleAccent.copy(alpha = 0.44f))
                        .clip(RoundedCornerShape(25.dp))
                        .background(Brush.horizontalGradient(listOf(Color(0xFF4C1D95), Color(0xFF1E3A8A))))
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 6.dp)
                        .clip(RoundedCornerShape(25.dp))
                        .background(Brush.linearGradient(listOf(PurpleAccent, ElectricBlue, SoftPink)))
                        .border(1.4.dp, Color.White.copy(alpha = 0.55f), RoundedCornerShape(25.dp))
                ) {
                    GlassSheenOverlay(durationMs = 4400, alpha = 0.24f)
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text("AUR LOYALTY VAULT", style = MaterialTheme.typography.labelSmall.copy(color = Color.White.copy(alpha = 0.90f), fontWeight = FontWeight.Bold))
                                Text("${state.loyaltyPoints} Pts", style = MaterialTheme.typography.displaySmall.copy(color = PureWhiteInk, fontWeight = FontWeight.Bold))
                            }
                            Box(
                                modifier = Modifier
                                    .size(54.dp)
                                    .shadow(10.dp, CircleShape, ambientColor = Color(0xFFFDE047).copy(alpha = 0.5f))
                                    .clip(CircleShape)
                                    .background(Color(0xFF0A0A0C))
                                    .border(2.dp, Color(0xFFFDE047), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Image(
                                    painter = painterResource(R.drawable.ic_aur_logo),
                                    contentDescription = "AUR gold crown emblem",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                            }
                        }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Surface(
                            color = Color.White.copy(alpha = 0.22f),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .clickable { onRedeemPoints(300, "₹300 Cleaning Voucher") }
                        ) {
                            Text(
                                "300 pts • Free Clean",
                                style = MaterialTheme.typography.labelSmall.copy(color = PureWhiteInk, fontWeight = FontWeight.Bold),
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 9.dp)
                            )
                        }
                        Surface(
                            color = Color.White.copy(alpha = 0.22f),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .clickable { onRedeemPoints(600, "₹500 Repair Voucher") }
                        ) {
                            Text(
                                "600 pts • ₹500 Off",
                                style = MaterialTheme.typography.labelSmall.copy(color = PureWhiteInk, fontWeight = FontWeight.Bold),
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
            GlassCard(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(20.dp), highlightAccent = EmeraldSuccess) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Rounded.WorkspacePremium, contentDescription = null, tint = EmeraldSuccess, modifier = Modifier.size(28.dp))
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("AUR Care+ Prime", style = MaterialTheme.typography.titleMedium.copy(color = PremiumWhite, fontWeight = FontWeight.Bold))
                        Text("Free doorstep visits, 20% off spare parts & priority tech", style = MaterialTheme.typography.labelSmall.copy(color = MistText))
                    }
                    Switch(
                        checked = state.primeActive,
                        onCheckedChange = { onTogglePrime() },
                        modifier = Modifier.testTag("offers_prime_switch")
                    )
                }
            }
        }

        // Referral & Student Banner Row
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                GlassCard(
                    modifier = Modifier
                        .weight(1f)
                        .clickable(onClick = onCopyReferral),
                    shape = RoundedCornerShape(18.dp),
                    highlightAccent = VibrantOrange
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Icon(Icons.Rounded.CardGiftcard, contentDescription = null, tint = VibrantOrange)
                        Text("Refer & Earn ₹400", style = MaterialTheme.typography.titleSmall.copy(color = PremiumWhite, fontWeight = FontWeight.Bold))
                        Text("Share code FIXAARAV", style = MaterialTheme.typography.labelSmall.copy(color = MistText))
                    }
                }
                GlassCard(
                    modifier = Modifier
                        .weight(1f)
                        .clickable {
                            state.offers.find { it.code == "STUDENT25" }?.let(onApplyOffer)
                        },
                    shape = RoundedCornerShape(18.dp),
                    highlightAccent = SoftPink
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Icon(Icons.Rounded.School, contentDescription = null, tint = SoftPink)
                        Text("Student 25% Off", style = MaterialTheme.typography.titleSmall.copy(color = PremiumWhite, fontWeight = FontWeight.Bold))
                        Text("Tap to apply STUDENT25", style = MaterialTheme.typography.labelSmall.copy(color = MistText))
                    }
                }
            }
        }

        item {
            Text("3D Coupons & AMC Plans", style = MaterialTheme.typography.titleMedium.copy(color = PremiumWhite, fontWeight = FontWeight.Bold))
        }

        items(state.offers, key = { it.id }) { offer ->
            Box(modifier = Modifier.fillMaxWidth()) {
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .padding(top = 5.dp)
                        .shadow(12.dp, RoundedCornerShape(23.dp), ambientColor = offer.startColor.copy(alpha = 0.36f))
                        .clip(RoundedCornerShape(23.dp))
                        .background(lerp(offer.endColor, Color.Black, 0.28f))
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 5.dp)
                        .clip(RoundedCornerShape(23.dp))
                        .background(Brush.linearGradient(listOf(offer.startColor, offer.endColor)))
                        .border(1.2.dp, Color.White.copy(alpha = 0.55f), RoundedCornerShape(23.dp))
                        .clickable { onApplyOffer(offer) }
                ) {
                    GlassSheenOverlay(durationMs = 4600, alpha = 0.20f)
                    Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Surface(
                            color = Color.White.copy(alpha = 0.24f),
                            shape = RoundedCornerShape(50),
                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.35f))
                        ) {
                            Text(
                                "${offer.badge} • ${offer.category}",
                                style = MaterialTheme.typography.labelSmall.copy(color = PureWhiteInk, fontWeight = FontWeight.SemiBold),
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
                            )
                        }
                        Text(offer.title, style = MaterialTheme.typography.titleLarge.copy(color = PureWhiteInk, fontWeight = FontWeight.Bold))
                        Text(offer.subtitle, style = MaterialTheme.typography.bodySmall.copy(color = Color.White.copy(alpha = 0.9f)))
                    }
                    Spacer(Modifier.width(10.dp))
                    Surface(color = PureWhiteInk, shape = RoundedCornerShape(14.dp)) {
                        Column(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(offer.code, style = MaterialTheme.typography.labelSmall.copy(color = offer.startColor, fontWeight = FontWeight.Bold))
                            Text("APPLY", style = MaterialTheme.typography.labelSmall.copy(color = PremiumWhite, fontWeight = FontWeight.Bold))
                        }
                    }
                }
            }
            }
        }
    }
}
