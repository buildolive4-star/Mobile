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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.CreditCard
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.LocalOffer
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Smartphone
import androidx.compose.material.icons.rounded.SupportAgent
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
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
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.PaymentMethodItem
import com.example.model.SavedAddress
import com.example.model.SavedDevice
import com.example.model.WarrantyCard
import com.example.ui.components.GlassCard
import com.example.ui.components.GlowingTagChip
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.MidnightBlack
import com.example.ui.theme.MistText
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.PremiumWhite
import com.example.ui.theme.PurpleAccent
import com.example.viewmodel.FixoraUiState

@Composable
fun ProfileScreen(
    uiState: FixoraUiState,
    savedDevices: List<SavedDevice>,
    savedAddresses: List<SavedAddress>,
    paymentMethods: List<PaymentMethodItem>,
    warranties: List<WarrantyCard>,
    onInspectDevice: (String) -> Unit,
    onOpenBookings: () -> Unit,
    onOpenOffers: () -> Unit,
    onToggleDoorstepAlerts: (Boolean) -> Unit,
    onToggleHaptics: (Boolean) -> Unit,
    onToggleAmbientGlow: (Boolean) -> Unit,
    onSupportTap: () -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(top = 12.dp, bottom = 124.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        // User Header Card
        item {
            GlassCard(
                highlightAccent = ElectricBlue,
                shape = RoundedCornerShape(30.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
            ) {
                Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(68.dp)
                                .clip(CircleShape)
                                .background(Brush.linearGradient(listOf(ElectricBlue, NeonCyan, PurpleAccent)))
                                .padding(2.5.dp)
                                .clip(CircleShape)
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.img_light_tech_clean_1797748998961),
                                contentDescription = "User avatar",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                        Spacer(Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(uiState.userName, style = MaterialTheme.typography.headlineMedium.copy(color = PremiumWhite))
                            Text(uiState.userEmail, style = MaterialTheme.typography.bodySmall.copy(color = MistText))
                            Text(uiState.userPhone, style = MaterialTheme.typography.labelSmall.copy(color = NeonCyan))
                        }
                        if (uiState.isPrimeMember) {
                            GlowingTagChip(label = "PRIME", accent = NeonCyan)
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        ProfileStatBox("${savedDevices.size}", "Devices", Modifier.weight(1f))
                        ProfileStatBox("${uiState.bookings.size}", "Repairs", Modifier.weight(1f))
                        ProfileStatBox("${uiState.loyaltyPoints}", "Points", Modifier.weight(1f))
                    }
                }
            }
        }

        // Saved Devices
        item {
            Column(modifier = Modifier.padding(horizontal = 20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("SAVED DEVICES", style = MaterialTheme.typography.labelSmall.copy(color = NeonCyan))
                savedDevices.forEach { device ->
                    GlassCard(
                        onClick = { onInspectDevice(device.modelId) },
                        highlightAccent = NeonCyan,
                        shape = RoundedCornerShape(22.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("profile_device_${device.id}")
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(46.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(ElectricBlue.copy(alpha = 0.22f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Rounded.Smartphone, contentDescription = null, tint = NeonCyan)
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text("${device.brandName} ${device.modelName}", style = MaterialTheme.typography.titleSmall.copy(color = PremiumWhite))
                                Text("${device.colorName} • ${device.storage} • Battery ${device.healthPercent}%", style = MaterialTheme.typography.labelSmall.copy(color = MistText))
                            }
                            Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = "Inspect", tint = NeonCyan, modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }
        }

        // Warranty Vault
        item {
            Column(modifier = Modifier.padding(horizontal = 20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("DIGITAL WARRANTY VAULT", style = MaterialTheme.typography.labelSmall.copy(color = NeonCyan))
                warranties.forEach { w ->
                    GlassCard(
                        highlightAccent = EmeraldSuccess,
                        shape = RoundedCornerShape(22.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Rounded.VerifiedUser, contentDescription = null, tint = EmeraldSuccess, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(8.dp))
                                    Text(w.deviceName, style = MaterialTheme.typography.titleSmall.copy(color = PremiumWhite))
                                }
                                Text(w.certificateId, style = MaterialTheme.typography.labelSmall.copy(color = EmeraldSuccess))
                            }
                            Text("${w.serviceCovered} • Expires ${w.expiresOn}", style = MaterialTheme.typography.bodySmall.copy(color = MistText))
                            LinearProgressIndicator(
                                progress = { w.remainingFraction },
                                color = EmeraldSuccess,
                                trackColor = Color(0xFFDFE8F7),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(5.dp)
                                    .clip(RoundedCornerShape(50))
                            )
                        }
                    }
                }
            }
        }

        // Saved Addresses & Payment Methods
        item {
            GlassCard(
                shape = RoundedCornerShape(24.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("ADDRESSES & PAYMENTS", style = MaterialTheme.typography.labelSmall.copy(color = NeonCyan))
                    savedAddresses.forEach { addr ->
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.LocationOn, contentDescription = null, tint = NeonCyan, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(addr.label, style = MaterialTheme.typography.titleSmall.copy(color = PremiumWhite))
                                Text(addr.addressLine, style = MaterialTheme.typography.bodySmall.copy(color = MistText))
                            }
                        }
                    }
                    paymentMethods.take(2).forEach { pm ->
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.CreditCard, contentDescription = null, tint = PurpleAccent, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(pm.label, style = MaterialTheme.typography.titleSmall.copy(color = PremiumWhite))
                                Text(pm.maskedDetail, style = MaterialTheme.typography.bodySmall.copy(color = MistText))
                            }
                        }
                    }
                }
            }
        }

        // Quick Actions (History, Coupons, Help)
        item {
            Column(modifier = Modifier.padding(horizontal = 20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                ProfileActionRow(Icons.Rounded.History, "Repair History & Invoices", onOpenBookings)
                ProfileActionRow(Icons.Rounded.LocalOffer, "My Coupons & Rewards", onOpenOffers)
                ProfileActionRow(Icons.Rounded.SupportAgent, "24/7 Concierge Help & Support", onSupportTap)
            }
        }

        // Settings Switches
        item {
            GlassCard(
                shape = RoundedCornerShape(24.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("EXPERIENCE SETTINGS", style = MaterialTheme.typography.labelSmall.copy(color = NeonCyan))
                    SettingToggleRow("Doorstep Live Alerts", "Van ETA & calibration updates", uiState.doorstepAlertsEnabled, onToggleDoorstepAlerts)
                    SettingToggleRow("Ambient 3D Glow", "Dynamic nebula light particles", uiState.ambientGlowEnabled, onToggleAmbientGlow)
                    SettingToggleRow("Haptic Feedback", "Micro-interaction touch pulses", uiState.hapticsEnabled, onToggleHaptics)
                }
            }
        }
    }
}

@Composable
private fun ProfileStatBox(value: String, label: String, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(Color(0xFFEEF4FC))
            .border(1.dp, GlassBorder, RoundedCornerShape(16.dp))
            .padding(vertical = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(value, style = MaterialTheme.typography.titleLarge.copy(color = NeonCyan, fontWeight = FontWeight.Bold))
            Text(label, style = MaterialTheme.typography.labelSmall.copy(color = MistText))
        }
    }
}

@Composable
private fun ProfileActionRow(icon: ImageVector, label: String, onClick: () -> Unit) {
    Surface(
        color = Color.White,
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, GlassBorder),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, contentDescription = null, tint = NeonCyan, modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(12.dp))
            Text(label, style = MaterialTheme.typography.titleSmall.copy(color = PremiumWhite), modifier = Modifier.weight(1f))
            Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null, tint = MistText, modifier = Modifier.size(16.dp))
        }
    }
}

@Composable
private fun SettingToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleSmall.copy(color = PremiumWhite))
            Text(subtitle, style = MaterialTheme.typography.bodySmall.copy(color = MistText))
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = ElectricBlue,
                uncheckedTrackColor = Color(0xFFDDE7F6),
                uncheckedBorderColor = GlassBorder
            )
        )
    }
}
