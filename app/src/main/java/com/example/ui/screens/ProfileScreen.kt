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
import androidx.compose.foundation.BorderStroke
import androidx.compose.ui.graphics.graphicsLayer
import com.example.R
import com.example.ui.components.GlassCard
import com.example.ui.components.glossyShineSweep
import com.example.ui.components.tactileClickable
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
    onOpenExpertApplication: () -> Unit = {},
    onOpenOffers: () -> Unit = {},
    onTogglePush: () -> Unit,
    onToggleEta: () -> Unit,
    onToggleWarrantySync: () -> Unit,
    onSignOut: () -> Unit
) {
    var nameInput by remember(state.userName) { mutableStateOf(state.userName) }
    var phoneInput by remember(state.userPhone) { mutableStateOf(state.userPhone) }
    var addressInput by remember(state.savedAddressText) { mutableStateOf(state.savedAddressText) }
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 10.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Clean 3D Shining User Profile Header
        item {
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                highlightAccent = PurpleAccent
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Brush.linearGradient(listOf(ElectricBlue, PurpleAccent)))
                        .glossyShineSweep(durationMs = 2800, maxAlpha = 0.42f)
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
                        Box(modifier = Modifier.padding(bottom = 3.dp)) {
                            Surface(
                                color = Color(0xFF3E1486),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .matchParentSize()
                                    .graphicsLayer { translationY = 3.dp.toPx() }
                            ) {}
                            Surface(
                                color = Color.Transparent,
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.2.dp, Color.White.copy(alpha = 0.8f)),
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("profile_save_info_button")
                                    .tactileClickable(scaleDown = 0.94f, strongHaptic = true) {
                                        onSaveProfileInfo(nameInput, phoneInput, addressInput)
                                    }
                            ) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier
                                        .background(Brush.horizontalGradient(listOf(ElectricBlue, PurpleAccent)))
                                        .glossyShineSweep(durationMs = 2300, maxAlpha = 0.55f)
                                        .padding(horizontal = 18.dp)
                                ) {
                                    Text("Save Profile", style = MaterialTheme.typography.labelMedium.copy(color = PureWhiteInk, fontWeight = FontWeight.ExtraBold))
                                }
                            }
                        }
                    }
                }
            }
        }

        // 3D Shining Apply as Expert CTA Button (opens dedicated ExpertApplicationScreen)
        item {
            val myApp = state.myExpertApp
            Box(modifier = Modifier.fillMaxWidth().padding(bottom = 5.dp)) {
                Surface(
                    color = Color(0xFF1E3A8A),
                    shape = RoundedCornerShape(22.dp),
                    shadowElevation = 11.dp,
                    modifier = Modifier
                        .matchParentSize()
                        .graphicsLayer { translationY = 5.dp.toPx() }
                ) {}
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("profile_open_expert_button")
                        .tactileClickable(scaleDown = 0.96f, strongHaptic = true, onClick = onOpenExpertApplication),
                    shape = RoundedCornerShape(22.dp),
                    color = Color.Transparent,
                    shadowElevation = 0.dp,
                    border = BorderStroke(1.3.dp, Color.White.copy(alpha = 0.8f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.linearGradient(
                                    listOf(ElectricBlue, PurpleAccent, Color(0xFF06B6D4))
                                )
                            )
                            .glossyShineSweep(durationMs = 2400, maxAlpha = 0.52f)
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Image(
                                painter = painterResource(R.drawable.sticker_expert_technician),
                                contentDescription = "Apply as Expert",
                                contentScale = ContentScale.Fit,
                                modifier = Modifier.size(56.dp)
                            )
                            Spacer(Modifier.width(12.dp))
                            Column {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = if (myApp == null) "Apply as Expert" else "Expert Profile",
                                        style = MaterialTheme.typography.titleMedium.copy(
                                            color = PureWhiteInk,
                                            fontWeight = FontWeight.ExtraBold
                                        )
                                    )
                                    if (myApp != null) {
                                        Surface(
                                            color = Color.White,
                                            shape = RoundedCornerShape(50)
                                        ) {
                                            val statusColor = when (myApp.status.uppercase()) {
                                                "APPROVED" -> EmeraldSuccess
                                                "REJECTED" -> Color(0xFFDC2626)
                                                "PAUSED" -> VibrantOrange
                                                else -> ElectricBlue
                                            }
                                            Text(
                                                text = myApp.status,
                                                style = MaterialTheme.typography.labelSmall.copy(
                                                    color = statusColor,
                                                    fontWeight = FontWeight.Bold
                                                ),
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                            )
                                        }
                                    }
                                }
                                Text(
                                    text = when (myApp?.status?.uppercase()) {
                                        "APPROVED" -> "Live for WebRTC support calls • Tap to view"
                                        "PENDING" -> "Pending ARU Admin approval • Tap to view"
                                        "PAUSED" -> "Paused by Admin • Tap for details"
                                        "REJECTED" -> "Tap to update & reapply"
                                        else -> "Join ARU technicians & take live support calls"
                                    },
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        color = Color.White.copy(alpha = 0.90f)
                                    )
                                )
                            }
                        }
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.24f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                contentDescription = "Open Expert Application",
                                tint = PureWhiteInk,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }
        }

        // Offers & Care+ card (moved into Profile when user is an Approved Expert)
        if (state.myExpertApp?.status?.equals("APPROVED", ignoreCase = true) == true) {
            item {
                Box(modifier = Modifier.fillMaxWidth().padding(bottom = 5.dp)) {
                    Surface(
                        color = Color(0xFF7E1D5D),
                        shape = RoundedCornerShape(20.dp),
                        shadowElevation = 11.dp,
                        modifier = Modifier
                            .matchParentSize()
                            .graphicsLayer { translationY = 4.dp.toPx() }
                    ) {}
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("profile_offers_button")
                            .tactileClickable(scaleDown = 0.96f, strongHaptic = true, onClick = onOpenOffers),
                        shape = RoundedCornerShape(20.dp),
                        shadowElevation = 0.dp,
                        color = Color.Transparent,
                        border = BorderStroke(1.3.dp, Color.White.copy(alpha = 0.8f))
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Brush.linearGradient(listOf(PurpleAccent, SoftPink, VibrantOrange)))
                                .glossyShineSweep(durationMs = 2400, maxAlpha = 0.50f)
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Image(
                                    painter = painterResource(R.drawable.sticker_warranty_protected),
                                    contentDescription = "Offers and Care+",
                                    contentScale = ContentScale.Fit,
                                    modifier = Modifier.size(48.dp)
                                )
                                Column {
                                    Text(
                                        "Offers & Care+ Deals",
                                        style = MaterialTheme.typography.titleSmall.copy(color = PureWhiteInk, fontWeight = FontWeight.ExtraBold)
                                    )
                                    Text(
                                        "${state.activeOffers.size} active deals • ${state.loyaltyPoints} pts",
                                        style = MaterialTheme.typography.labelSmall.copy(color = Color.White.copy(alpha = 0.92f))
                                    )
                                }
                            }
                            Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null, tint = PureWhiteInk)
                        }
                    }
                }
            }
        }

        // 3D Shining Support CTA
        item {
            Box(modifier = Modifier.fillMaxWidth().padding(bottom = 5.dp)) {
                Surface(
                    color = Color(0xFF9A3412),
                    shape = RoundedCornerShape(18.dp),
                    shadowElevation = 10.dp,
                    modifier = Modifier
                        .matchParentSize()
                        .graphicsLayer { translationY = 4.dp.toPx() }
                ) {}
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("profile_support_button")
                        .tactileClickable(scaleDown = 0.96f, strongHaptic = true, onClick = onOpenSupport),
                    shape = RoundedCornerShape(18.dp),
                    color = Color.Transparent,
                    shadowElevation = 0.dp,
                    border = BorderStroke(1.3.dp, Color.White.copy(alpha = 0.8f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Brush.linearGradient(listOf(VibrantOrange, SoftPink)))
                            .glossyShineSweep(durationMs = 2500, maxAlpha = 0.50f)
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Image(
                                painter = painterResource(R.drawable.sticker_customer_support),
                                contentDescription = "Customer Support",
                                contentScale = ContentScale.Fit,
                                modifier = Modifier.size(48.dp)
                            )
                            Spacer(Modifier.width(10.dp))
                            Column {
                                Text("Customer Support & Warranty", style = MaterialTheme.typography.titleSmall.copy(color = PureWhiteInk, fontWeight = FontWeight.ExtraBold))
                                Text("Live chat, WhatsApp, Call & tickets", style = MaterialTheme.typography.labelSmall.copy(color = Color.White.copy(alpha = 0.88f)))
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

        // 3D Raised Sign Out CTA
        item {
            Box(modifier = Modifier.fillMaxWidth().padding(bottom = 4.dp)) {
                Surface(
                    color = Color(0xFFDC2626).copy(alpha = 0.25f),
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .graphicsLayer { translationY = 3.dp.toPx() }
                ) {}
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("sign_out_button")
                        .tactileClickable(scaleDown = 0.96f, onClick = onSignOut),
                    shape = RoundedCornerShape(18.dp),
                    color = Color(0xFFFEF2F2),
                    border = BorderStroke(1.2.dp, Color(0xFFFCA5A5))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .glossyShineSweep(durationMs = 3000, maxAlpha = 0.40f),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Sign Out of Google Account",
                            style = MaterialTheme.typography.labelLarge.copy(
                                color = Color(0xFFB91C1C),
                                fontWeight = FontWeight.ExtraBold
                            )
                        )
                    }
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
