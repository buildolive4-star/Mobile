package com.example.ui.screens

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Stars
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.OfferCoupon
import com.example.ui.components.FixoraPrimaryButton
import com.example.ui.components.GlassCard
import com.example.ui.components.GlassSheenOverlay
import com.example.ui.components.GlowingTagChip
import com.example.ui.theme.AmberHighlight
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.MidnightBlack
import com.example.ui.theme.MistText
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.PremiumWhite
import com.example.ui.theme.PurpleAccent

@Composable
fun OffersScreen(
    coupons: List<OfferCoupon>,
    loyaltyPoints: Int,
    isPrimeMember: Boolean,
    appliedCouponCode: String?,
    onApplyCoupon: (String) -> Unit,
    onRedeemPoints: (Int, OfferCoupon) -> Unit,
    onTogglePrime: () -> Unit,
    onCopyReferral: () -> Unit
) {
    val infinite = rememberInfiniteTransition(label = "offer_float")
    val floatY by infinite.animateFloat(
        initialValue = -3f,
        targetValue = 3f,
        animationSpec = infiniteRepeatable(tween(2400, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "fy"
    )

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(top = 12.dp, bottom = 124.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        item {
            Column(modifier = Modifier.padding(horizontal = 20.dp)) {
                Text("REWARDS VAULT", style = MaterialTheme.typography.labelSmall.copy(color = NeonCyan))
                Spacer(Modifier.height(4.dp))
                Text("Offers & Rewards", style = MaterialTheme.typography.displayMedium.copy(color = PremiumWhite))
            }
        }

        // Loyalty Points Card
        item {
            GlassCard(
                highlightAccent = AmberHighlight,
                shape = RoundedCornerShape(28.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
            ) {
                Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.Stars, contentDescription = null, tint = AmberHighlight, modifier = Modifier.size(24.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("FIXORA POINTS", style = MaterialTheme.typography.labelMedium.copy(color = AmberHighlight))
                        }
                        GlowingTagChip(label = "PLATINUM TIER", accent = AmberHighlight)
                    }
                    Text(
                        text = "$loyaltyPoints pts",
                        style = MaterialTheme.typography.displayMedium.copy(
                            color = PremiumWhite,
                            fontWeight = FontWeight.Bold
                        )
                    )
                    Text(
                        text = "Redeem 500 pts to unlock $30 off your next screen repair.",
                        style = MaterialTheme.typography.bodySmall.copy(color = MistText)
                    )
                    LinearProgressIndicator(
                        progress = { (loyaltyPoints / 3000f).coerceIn(0f, 1f) },
                        color = AmberHighlight,
                        trackColor = Color(0xFFDFE8F7),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(7.dp)
                            .clip(RoundedCornerShape(50))
                    )
                    Surface(
                        color = AmberHighlight.copy(alpha = 0.2f),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, AmberHighlight.copy(alpha = 0.5f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("offers_redeem_points_button")
                            .clickable { onRedeemPoints(500, coupons.first()) }
                    ) {
                        Row(
                            modifier = Modifier.padding(vertical = 13.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = AmberHighlight, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("Redeem 500 pts → FIXORA30", style = MaterialTheme.typography.labelLarge.copy(color = PremiumWhite))
                        }
                    }
                }
            }
        }

        // Floating 3D Coupon Cards
        item {
            Text(
                "FLOATING 3D VOUCHERS",
                style = MaterialTheme.typography.labelSmall.copy(color = NeonCyan),
                modifier = Modifier.padding(horizontal = 20.dp)
            )
        }

        itemsIndexed(coupons, key = { _, c -> c.id }) { idx, coupon ->
            val applied = appliedCouponCode == coupon.code
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .graphicsLayer {
                        translationY = if (idx % 2 == 0) floatY else -floatY
                        rotationZ = if (idx % 2 == 0) -0.4f else 0.4f
                    }
                    .clip(RoundedCornerShape(26.dp))
                    .background(
                        Brush.linearGradient(
                            colors = listOf(coupon.accentStart.copy(alpha = 0.14f), Color.White)
                        )
                    )
                    .border(
                        width = if (applied) 1.6.dp else 1.dp,
                        brush = Brush.linearGradient(listOf(coupon.accentEnd, Color.White.copy(alpha = 0.14f))),
                        shape = RoundedCornerShape(26.dp)
                    )
                    .testTag("coupon_card_${coupon.code}")
                    .clickable { onApplyCoupon(coupon.code) }
            ) {
                GlassSheenOverlay(alpha = 0.30f, durationMs = 4500 + idx * 450)
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        GlowingTagChip(label = coupon.badge, accent = coupon.accentEnd)
                        Text(coupon.validUntil, style = MaterialTheme.typography.labelSmall.copy(color = MistText))
                    }
                    Text(coupon.title, style = MaterialTheme.typography.titleLarge.copy(color = PremiumWhite))
                    Text(coupon.subtitle, style = MaterialTheme.typography.bodySmall.copy(color = MistText))
                    Spacer(Modifier.height(4.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color(0xFFEEF6FF))
                                .border(1.dp, coupon.accentEnd.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(coupon.code, style = MaterialTheme.typography.labelMedium.copy(color = NeonCyan))
                            Spacer(Modifier.width(8.dp))
                            Icon(Icons.Rounded.ContentCopy, contentDescription = "Apply coupon", tint = NeonCyan, modifier = Modifier.size(14.dp))
                        }
                        Text(
                            text = if (applied) "APPLIED ✓" else "Tap to Apply",
                            style = MaterialTheme.typography.labelLarge.copy(
                                color = if (applied) EmeraldSuccess else PremiumWhite
                            )
                        )
                    }
                }
            }
        }

        // Referral Rewards Card
        item {
            GlassCard(
                highlightAccent = PurpleAccent,
                shape = RoundedCornerShape(26.dp),
                onClick = onCopyReferral,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .testTag("offers_referral_card")
            ) {
                Row(
                    modifier = Modifier.padding(18.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(54.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(Brush.linearGradient(listOf(PurpleAccent, ElectricBlue))),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Rounded.CardGiftcard, contentDescription = null, tint = PremiumWhite, modifier = Modifier.size(28.dp))
                    }
                    Spacer(Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Invite & Earn $25", style = MaterialTheme.typography.titleMedium.copy(color = PremiumWhite))
                        Text("Share code FIX-AARAV25 with friends for instant repair credits.", style = MaterialTheme.typography.bodySmall.copy(color = MistText))
                    }
                }
            }
        }

        // FIXORA Prime Membership Card
        item {
            GlassCard(
                highlightAccent = NeonCyan,
                shape = RoundedCornerShape(28.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
            ) {
                Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.WorkspacePremium, contentDescription = null, tint = NeonCyan, modifier = Modifier.size(26.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("FIXORA PRIME", style = MaterialTheme.typography.titleLarge.copy(color = PremiumWhite, fontWeight = FontWeight.Bold))
                    }
                    Text(
                        "2x screen shield replacements, priority 30-min dispatch & 24-month extended warranty coverage.",
                        style = MaterialTheme.typography.bodyMedium.copy(color = MistText)
                    )
                    FixoraPrimaryButton(
                        text = if (isPrimeMember) "Prime Active • Preview On" else "Activate Prime • $9/mo",
                        onClick = onTogglePrime,
                        testTag = "offers_prime_button",
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}
