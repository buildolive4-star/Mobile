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
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
import com.example.ui.components.GlassCard
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.MistText
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.PremiumWhite
import com.example.ui.theme.PureWhiteInk
import com.example.ui.theme.PurpleAccent
import com.example.ui.theme.SlateMuted
import com.example.ui.theme.SoftPink
import com.example.ui.theme.VibrantOrange
import androidx.compose.material.icons.rounded.Engineering
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import com.example.viewmodel.FixoraUiState

@Composable
fun ProfileScreen(
    state: FixoraUiState,
    onOpenSavedLaptop: (String) -> Unit,
    onOpenSupport: () -> Unit,
    onOpenBookings: () -> Unit,
    onOpenTechnicians: () -> Unit,
    onSaveAddress: (String) -> Unit,
    onSaveProfileInfo: (name: String, phone: String, address: String) -> Unit = { _, _, addr -> onSaveAddress(addr) },
    onSubmitExpertApp: (
        phone: String,
        specialty: String,
        experienceYears: Int,
        bio: String,
        areaName: String
    ) -> Unit = { _, _, _, _, _ -> },
    onTogglePush: () -> Unit,
    onToggleEta: () -> Unit,
    onToggleWarrantySync: () -> Unit,
    onSignOut: () -> Unit
) {
    var nameInput by remember(state.userName) { mutableStateOf(state.userName) }
    var phoneInput by remember(state.userPhone) { mutableStateOf(state.userPhone) }
    var addressInput by remember(state.savedAddressText) { mutableStateOf(state.savedAddressText) }
    var expertPhone by remember(state.userPhone) { mutableStateOf(state.userPhone) }
    var expertSpecialty by remember { mutableStateOf("") }
    var expertYears by remember { mutableStateOf("2") }
    var expertBio by remember { mutableStateOf("") }
    var expertArea by remember(state.selectedLocation) { mutableStateOf(state.selectedLocation) }
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 10.dp, bottom = 104.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Clean User Profile Header
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                color = ElectricBlue,
                shadowElevation = 3.dp
            ) {
                Row(
                    modifier = Modifier
                        .background(Brush.linearGradient(listOf(ElectricBlue, PurpleAccent)))
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(62.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.22f))
                            .border(2.dp, Color.White, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        if (!state.userPhotoUrl.isNullOrBlank()) {
                            AsyncImage(
                                model = state.userPhotoUrl,
                                contentDescription = "User avatar",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        } else {
                            val initial = state.userName.trim().firstOrNull()?.uppercaseChar()?.toString() ?: "U"
                            Text(
                                text = initial,
                                style = MaterialTheme.typography.headlineMedium.copy(
                                    color = PureWhiteInk,
                                    fontWeight = FontWeight.Bold
                                )
                            )
                        }
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(state.userName, style = MaterialTheme.typography.titleLarge.copy(color = PureWhiteInk, fontWeight = FontWeight.Bold))
                        Text(state.userEmail, style = MaterialTheme.typography.bodySmall.copy(color = Color.White.copy(alpha = 0.88f)))
                        Text(state.userPhone, style = MaterialTheme.typography.labelSmall.copy(color = Color.White.copy(alpha = 0.88f)))
                        Spacer(Modifier.height(4.dp))
                        Surface(color = Color.White.copy(alpha = 0.22f), shape = RoundedCornerShape(50)) {
                            Text(
                                "${state.loyaltyPoints} pts • ${if (state.primeActive) "Care+ Prime" else "Standard"}",
                                style = MaterialTheme.typography.labelSmall.copy(color = PureWhiteInk, fontWeight = FontWeight.SemiBold),
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
                            )
                        }
                    }
                    Image(
                        painter = painterResource(R.drawable.ic_aur_logo),
                        contentDescription = "App logo",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(42.dp)
                            .clip(CircleShape)
                            .border(1.5.dp, Color(0xFFFDE047), CircleShape)
                    )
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
                    if (state.savedLaptops.isEmpty()) {
                        Text(
                            "Laptops you book for repair appear here automatically.",
                            style = MaterialTheme.typography.bodySmall.copy(color = MistText)
                        )
                    } else {
                        state.savedLaptops.forEach { lap ->
                            Surface(
                                color = Color(0xFFF7F6FC),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { if (lap.modelId.isNotBlank()) onOpenSavedLaptop(lap.modelId) }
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
                    if (state.warranties.isEmpty()) {
                        Text(
                            "Completed repairs unlock verified digital warranty seals here.",
                            style = MaterialTheme.typography.bodySmall.copy(color = MistText)
                        )
                    } else {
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
        }

        // Cloud Synced Profile Details (Visible to ARU Admin)
        item {
            GlassCard(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(20.dp), highlightAccent = PurpleAccent) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.LocationOn, contentDescription = null, tint = PurpleAccent)
                        Spacer(Modifier.width(8.dp))
                        Text("My Profile & Doorstep Address", style = MaterialTheme.typography.titleSmall.copy(color = PremiumWhite, fontWeight = FontWeight.Bold))
                    }
                    OutlinedTextField(
                        value = nameInput,
                        onValueChange = { nameInput = it },
                        modifier = Modifier.fillMaxWidth().testTag("profile_name_input"),
                        label = { Text("Full Name") },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = Color(0xFFF7F6FC),
                            unfocusedContainerColor = Color(0xFFF7F6FC),
                            focusedBorderColor = PurpleAccent,
                            unfocusedBorderColor = GlassBorder
                        )
                    )
                    OutlinedTextField(
                        value = phoneInput,
                        onValueChange = { phoneInput = it },
                        modifier = Modifier.fillMaxWidth().testTag("profile_phone_input"),
                        label = { Text("Phone Number") },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = Color(0xFFF7F6FC),
                            unfocusedContainerColor = Color(0xFFF7F6FC),
                            focusedBorderColor = PurpleAccent,
                            unfocusedBorderColor = GlassBorder
                        )
                    )
                    OutlinedTextField(
                        value = addressInput,
                        onValueChange = { addressInput = it },
                        modifier = Modifier.fillMaxWidth().testTag("profile_address_input"),
                        label = { Text("Doorstep Address (${state.selectedLocation})") },
                        placeholder = { Text("House no, street, landmark...", style = MaterialTheme.typography.bodySmall.copy(color = SlateMuted)) },
                        minLines = 2,
                        maxLines = 3,
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = Color(0xFFF7F6FC),
                            unfocusedContainerColor = Color(0xFFF7F6FC),
                            focusedBorderColor = PurpleAccent,
                            unfocusedBorderColor = GlassBorder
                        )
                    )
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.CreditCard, contentDescription = null, tint = VibrantOrange, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Synced with ARU Admin", style = MaterialTheme.typography.labelSmall.copy(color = MistText, fontWeight = FontWeight.SemiBold))
                        }
                        Surface(
                            color = PurpleAccent,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("profile_save_info_button")
                                .clickable { onSaveProfileInfo(nameInput, phoneInput, addressInput) }
                        ) {
                            Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 16.dp)) {
                                Text("Save Profile", style = MaterialTheme.typography.labelMedium.copy(color = PureWhiteInk, fontWeight = FontWeight.Bold))
                            }
                        }
                    }
                }
            }
        }

        // Apply as Expert (Admin approves -> appears in Support WebRTC calls)
        item {
            val myApp = state.myExpertApp
            GlassCard(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(20.dp), highlightAccent = ElectricBlue) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            Icon(Icons.Rounded.Engineering, contentDescription = null, tint = ElectricBlue)
                            Spacer(Modifier.width(8.dp))
                            Text("Apply as Expert", style = MaterialTheme.typography.titleSmall.copy(color = PremiumWhite, fontWeight = FontWeight.Bold))
                        }
                        if (myApp != null) {
                            val badgeColor = when (myApp.status.uppercase()) {
                                "APPROVED" -> EmeraldSuccess
                                "REJECTED" -> Color(0xFFDC2626)
                                "PAUSED" -> VibrantOrange
                                else -> ElectricBlue
                            }
                            Surface(color = badgeColor.copy(alpha = 0.14f), shape = RoundedCornerShape(50)) {
                                Text(
                                    myApp.status,
                                    style = MaterialTheme.typography.labelSmall.copy(color = badgeColor, fontWeight = FontWeight.Bold),
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }
                    if (myApp != null) {
                        Text(
                            text = when (myApp.status.uppercase()) {
                                "APPROVED" -> "You are APPROVED! Users can call you via WebRTC from Support -> Call Expert."
                                "REJECTED" -> "Your previous application was rejected. You may submit an updated application."
                                "PAUSED" -> "Your expert profile is currently paused by ARU Admin."
                                else -> "Your application is pending ARU Admin approval."
                            },
                            style = MaterialTheme.typography.bodySmall.copy(color = MistText)
                        )
                    } else {
                        Text(
                            "Join ARU as a verified laptop technician to receive in-app WebRTC support calls.",
                            style = MaterialTheme.typography.bodySmall.copy(color = MistText)
                        )
                    }
                    if (myApp == null || myApp.status.equals("REJECTED", ignoreCase = true)) {
                        OutlinedTextField(
                            value = expertPhone,
                            onValueChange = { expertPhone = it },
                            modifier = Modifier.fillMaxWidth().testTag("expert_phone_input"),
                            label = { Text("Phone") },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp)
                        )
                        OutlinedTextField(
                            value = expertSpecialty,
                            onValueChange = { expertSpecialty = it },
                            modifier = Modifier.fillMaxWidth().testTag("expert_specialty_input"),
                            label = { Text("Specialty (e.g., Motherboard, MacBook)") },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp)
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = expertYears,
                                onValueChange = { expertYears = it.filter { ch -> ch.isDigit() } },
                                modifier = Modifier.weight(0.4f),
                                label = { Text("Yrs Exp") },
                                singleLine = true,
                                shape = RoundedCornerShape(14.dp)
                            )
                            OutlinedTextField(
                                value = expertArea,
                                onValueChange = { expertArea = it },
                                modifier = Modifier.weight(0.6f),
                                label = { Text("Service Area") },
                                singleLine = true,
                                shape = RoundedCornerShape(14.dp)
                            )
                        }
                        OutlinedTextField(
                            value = expertBio,
                            onValueChange = { expertBio = it },
                            modifier = Modifier.fillMaxWidth(),
                            label = { Text("Short Bio") },
                            minLines = 2,
                            maxLines = 3,
                            shape = RoundedCornerShape(14.dp)
                        )
                        Button(
                            onClick = {
                                onSubmitExpertApp(
                                    expertPhone,
                                    expertSpecialty,
                                    expertYears.toIntOrNull() ?: 1,
                                    expertBio,
                                    expertArea
                                )
                            },
                            enabled = expertPhone.isNotBlank() && expertSpecialty.isNotBlank(),
                            colors = ButtonDefaults.buttonColors(containerColor = ElectricBlue),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth().height(48.dp).testTag("expert_apply_submit_button")
                        ) {
                            Text("Submit Expert Application", color = PureWhiteInk, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // Clean Support CTA
        item {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("profile_support_button")
                    .clickable(onClick = onOpenSupport),
                shape = RoundedCornerShape(18.dp),
                color = VibrantOrange
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Brush.linearGradient(listOf(VibrantOrange, SoftPink)))
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.SupportAgent, contentDescription = null, tint = PureWhiteInk, modifier = Modifier.size(24.dp))
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text("Customer Support & Warranty", style = MaterialTheme.typography.titleSmall.copy(color = PureWhiteInk, fontWeight = FontWeight.SemiBold))
                            Text("Live chat, WhatsApp, Call & tickets", style = MaterialTheme.typography.labelSmall.copy(color = Color.White.copy(alpha = 0.88f)))
                        }
                    }
                    Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null, tint = PureWhiteInk)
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

        // Sign Out CTA
        item {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("sign_out_button")
                    .clickable(onClick = onSignOut),
                shape = RoundedCornerShape(18.dp),
                color = Color(0xFFFEF2F2),
                border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFFCA5A5))
            ) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(
                        text = "Sign Out of Google Account",
                        style = MaterialTheme.typography.labelLarge.copy(
                            color = Color(0xFFB91C1C),
                            fontWeight = FontWeight.Bold
                        )
                    )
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
