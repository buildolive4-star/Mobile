package com.example.ui.screens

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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.CreditCard
import androidx.compose.material.icons.rounded.LaptopMac
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.SupportAgent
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.components.GlassCard
import com.example.ui.components.GlassSheenOverlay
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.MistText
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.PremiumWhite
import com.example.ui.theme.PureWhiteInk
import com.example.ui.theme.PurpleAccent
import com.example.ui.theme.SoftPink
import com.example.ui.theme.VibrantOrange
import com.example.viewmodel.FixoraUiState

@Composable
fun ProfileScreen(
    state: FixoraUiState,
    onOpenSavedLaptop: (String) -> Unit,
    onOpenSupport: () -> Unit,
    onOpenBookings: () -> Unit,
    onOpenTechnicians: () -> Unit,
    onTogglePush: () -> Unit,
    onToggleEta: () -> Unit,
    onToggleWarrantySync: () -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 10.dp, bottom = 104.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // User Profile Header (Extruded 3D Card)
        item {
            Box(modifier = Modifier.fillMaxWidth()) {
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .padding(top = 6.dp)
                        .shadow(16.dp, RoundedCornerShape(25.dp), ambientColor = ElectricBlue.copy(alpha = 0.44f))
                        .clip(RoundedCornerShape(25.dp))
                        .background(Brush.horizontalGradient(listOf(Color(0xFF1E3A8A), Color(0xFF4C1D95))))
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 6.dp)
                        .clip(RoundedCornerShape(25.dp))
                        .background(Brush.linearGradient(listOf(ElectricBlue, PurpleAccent)))
                        .border(1.4.dp, Color.White.copy(alpha = 0.55f), RoundedCornerShape(25.dp))
                ) {
                    GlassSheenOverlay(durationMs = 4600, alpha = 0.22f)
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                    Image(
                        painter = painterResource(R.drawable.img_laptop_tech_1797751494247),
                        contentDescription = "User avatar",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(66.dp)
                            .clip(CircleShape)
                            .border(2.5.dp, Color.White, CircleShape)
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(state.userName, style = MaterialTheme.typography.titleLarge.copy(color = PureWhiteInk, fontWeight = FontWeight.Bold))
                        Text(state.userEmail, style = MaterialTheme.typography.bodySmall.copy(color = Color.White.copy(alpha = 0.85f)))
                        Text(state.userPhone, style = MaterialTheme.typography.labelSmall.copy(color = Color.White.copy(alpha = 0.85f)))
                        Spacer(Modifier.height(4.dp))
                        Surface(color = Color.White.copy(alpha = 0.22f), shape = RoundedCornerShape(50)) {
                            Text(
                                "${state.loyaltyPoints} pts • ${if (state.primeActive) "Care+ Prime" else "Standard"}",
                                style = MaterialTheme.typography.labelSmall.copy(color = PureWhiteInk, fontWeight = FontWeight.Bold),
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
                            )
                        }
                    }
                    Image(
                        painter = painterResource(R.drawable.ic_aur_logo),
                        contentDescription = "App logo",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .border(1.5.dp, Color(0xFFFDE047), CircleShape)
                    )
                    }
                }
            }
        }

        // Quick Stats
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                StatChip("Laptops", "${state.savedLaptops.size}", ElectricBlue, Modifier.weight(1f))
                StatChip("Bookings", "${state.bookings.size}", PurpleAccent, Modifier.weight(1f), onClick = onOpenBookings)
                StatChip("Engineers", "${state.technicians.size}", VibrantOrange, Modifier.weight(1f), onClick = onOpenTechnicians)
            }
        }

        // Saved Laptops
        item {
            GlassCard(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(20.dp), highlightAccent = ElectricBlue) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.LaptopMac, contentDescription = null, tint = ElectricBlue)
                        Spacer(Modifier.width(8.dp))
                        Text("Saved Laptops", style = MaterialTheme.typography.titleSmall.copy(color = PremiumWhite, fontWeight = FontWeight.Bold))
                    }
                    state.savedLaptops.forEach { lap ->
                        Surface(
                            color = Color(0xFFF7F6FC),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onOpenSavedLaptop(lap.modelId) }
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(lap.name, style = MaterialTheme.typography.titleSmall.copy(color = PremiumWhite, fontWeight = FontWeight.Bold))
                                    Text(lap.specs, style = MaterialTheme.typography.labelSmall.copy(color = MistText))
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    Text("${lap.healthPct}% Health", style = MaterialTheme.typography.labelSmall.copy(color = EmeraldSuccess, fontWeight = FontWeight.Bold))
                                    Text(lap.warrantyText, style = MaterialTheme.typography.labelSmall.copy(color = ElectricBlue))
                                }
                            }
                        }
                    }
                }
            }
        }

        // Warranty Certificates
        item {
            GlassCard(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(20.dp), highlightAccent = EmeraldSuccess) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Shield, contentDescription = null, tint = EmeraldSuccess)
                        Spacer(Modifier.width(8.dp))
                        Text("Warranty Certificates", style = MaterialTheme.typography.titleSmall.copy(color = PremiumWhite, fontWeight = FontWeight.Bold))
                    }
                    state.warranties.forEach { cert ->
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("${cert.laptopName} • ${cert.coveredService}", style = MaterialTheme.typography.labelMedium.copy(color = PremiumWhite, fontWeight = FontWeight.Bold))
                                Text(cert.certNumber, style = MaterialTheme.typography.labelSmall.copy(color = ElectricBlue))
                            }
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(7.dp)
                                    .clip(RoundedCornerShape(50))
                                    .background(Color(0xFFE2DDF5))
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth(cert.remainingFraction)
                                        .height(7.dp)
                                        .clip(RoundedCornerShape(50))
                                        .background(Brush.horizontalGradient(listOf(EmeraldSuccess, NeonCyan)))
                                )
                            }
                            Text("Valid till ${cert.validTill}", style = MaterialTheme.typography.labelSmall.copy(color = MistText))
                        }
                    }
                }
            }
        }

        // Saved Addresses & Payments
        item {
            GlassCard(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(20.dp), highlightAccent = PurpleAccent) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.LocationOn, contentDescription = null, tint = PurpleAccent)
                        Spacer(Modifier.width(8.dp))
                        Text("Saved Addresses", style = MaterialTheme.typography.titleSmall.copy(color = PremiumWhite, fontWeight = FontWeight.Bold))
                    }
                    state.savedAddresses.forEach { addr ->
                        Column {
                            Text(addr.label, style = MaterialTheme.typography.labelMedium.copy(color = PremiumWhite, fontWeight = FontWeight.Bold))
                            Text(addr.fullAddress, style = MaterialTheme.typography.labelSmall.copy(color = MistText))
                        }
                    }
                    Spacer(Modifier.height(2.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.CreditCard, contentDescription = null, tint = VibrantOrange, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("UPI: aarav@okaxis • Visa •••• 4912", style = MaterialTheme.typography.labelSmall.copy(color = MistText, fontWeight = FontWeight.SemiBold))
                    }
                }
            }
        }

        // Support CTA (Extruded 3D Card)
        item {
            Box(modifier = Modifier.fillMaxWidth()) {
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .padding(top = 5.dp)
                        .shadow(12.dp, RoundedCornerShape(21.dp), ambientColor = VibrantOrange.copy(alpha = 0.42f))
                        .clip(RoundedCornerShape(21.dp))
                        .background(Brush.horizontalGradient(listOf(Color(0xFFB45309), Color(0xFF9D174D))))
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 5.dp)
                        .clip(RoundedCornerShape(21.dp))
                        .background(Brush.linearGradient(listOf(VibrantOrange, SoftPink)))
                        .border(1.2.dp, Color.White.copy(alpha = 0.55f), RoundedCornerShape(21.dp))
                        .testTag("profile_support_button")
                        .clickable(onClick = onOpenSupport)
                ) {
                    GlassSheenOverlay(durationMs = 4900, alpha = 0.20f)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.SupportAgent, contentDescription = null, tint = PureWhiteInk, modifier = Modifier.size(26.dp))
                            Spacer(Modifier.width(12.dp))
                            Column {
                                Text("Customer Support & Warranty Help", style = MaterialTheme.typography.titleSmall.copy(color = PureWhiteInk, fontWeight = FontWeight.Bold))
                                Text("Live chat, WhatsApp, Call & Complaint tracker", style = MaterialTheme.typography.labelSmall.copy(color = Color.White.copy(alpha = 0.88f)))
                            }
                        }
                        Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null, tint = PureWhiteInk)
                    }
                }
            }
        }

        // Settings Toggles
        item {
            GlassCard(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(20.dp)) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Settings & Alerts", style = MaterialTheme.typography.titleSmall.copy(color = PremiumWhite, fontWeight = FontWeight.Bold))
                    SettingRow("Push Notifications", "Order alerts & discount drops", state.pushNotificationsEnabled, onTogglePush)
                    SettingRow("Live ETA Alerts", "Technician arrival countdown", state.liveEtaAlertsEnabled, onToggleEta)
                    SettingRow("Auto Warranty Sync", "Store digital seals automatically", state.autoWarrantySyncEnabled, onToggleWarrantySync)
                }
            }
        }
    }
}

@Composable
private fun StatChip(label: String, value: String, color: Color, modifier: Modifier = Modifier, onClick: (() -> Unit)? = null) {
    GlassCard(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        highlightAccent = color,
        onClick = onClick
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(value, style = MaterialTheme.typography.titleLarge.copy(color = color, fontWeight = FontWeight.Bold))
            Text(label, style = MaterialTheme.typography.labelSmall.copy(color = MistText))
        }
    }
}

@Composable
private fun SettingRow(title: String, subtitle: String, checked: Boolean, onToggle: () -> Unit) {
    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.labelMedium.copy(color = PremiumWhite, fontWeight = FontWeight.SemiBold))
            Text(subtitle, style = MaterialTheme.typography.labelSmall.copy(color = MistText))
        }
        Switch(checked = checked, onCheckedChange = { onToggle() })
    }
}
