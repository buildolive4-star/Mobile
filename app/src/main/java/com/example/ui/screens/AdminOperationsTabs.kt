package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.LocalOffer
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material.icons.rounded.Navigation
import androidx.compose.material.icons.rounded.Remove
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.BookingStatus
import com.example.ui.components.GlassCard
import com.example.ui.components.MultiTechDispatchMap
import com.example.ui.components.RatingPill
import com.example.ui.components.tactileClickable
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.MistText
import com.example.ui.theme.PremiumWhite
import com.example.ui.theme.PureWhiteInk
import com.example.ui.theme.PurpleAccent
import com.example.ui.theme.SlateMuted
import com.example.ui.theme.VibrantOrange
import com.example.viewmodel.FixoraUiState

@Composable
fun AdminMapTab(
    state: FixoraUiState,
    onSelectMapTech: (String) -> Unit,
    onMoveTechNextStop: (String) -> Unit,
    onAdvanceOrder: (String) -> Unit
) {
    val selectedTech = state.technicians.find { it.id == state.selectedMapTechId } ?: state.technicians.first()
    val activeBooking = state.bookings.firstOrNull {
        it.technicianId == selectedTech.id && (it.status == BookingStatus.ACTIVE || it.status == BookingStatus.PENDING)
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 104.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Column {
                Text("Live Dispatch Map", style = MaterialTheme.typography.titleMedium.copy(color = PremiumWhite, fontWeight = FontWeight.Bold))
                Text("Tap any engineer pin & move GPS live to sync with User Tracking", style = MaterialTheme.typography.labelSmall.copy(color = MistText))
            }
        }

        item {
            MultiTechDispatchMap(
                technicians = state.technicians,
                bookings = state.bookings,
                selectedTechId = selectedTech.id,
                onSelectTech = onSelectMapTech,
                height = 330.dp
            )
        }

        // Selected Engineer Control Card
        item {
            GlassCard(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(22.dp), highlightAccent = ElectricBlue) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Image(
                            painter = painterResource(R.drawable.img_laptop_tech_1797751494247),
                            contentDescription = selectedTech.name,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(50.dp)
                                .clip(RoundedCornerShape(14.dp))
                        )
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(selectedTech.name, style = MaterialTheme.typography.titleSmall.copy(color = PremiumWhite, fontWeight = FontWeight.Bold))
                            Text(selectedTech.areaName, style = MaterialTheme.typography.labelSmall.copy(color = ElectricBlue, fontWeight = FontWeight.SemiBold))
                            Text(selectedTech.distanceText, style = MaterialTheme.typography.labelSmall.copy(color = MistText))
                        }
                        RatingPill(selectedTech.rating)
                    }

                    if (activeBooking != null) {
                        Surface(
                            color = Color(0xFFF1F5F9),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Text("Assigned Job • ${activeBooking.bookingId}", style = MaterialTheme.typography.labelSmall.copy(color = ElectricBlue, fontWeight = FontWeight.Bold))
                                Text("${activeBooking.laptopName} • ${activeBooking.serviceName}", style = MaterialTheme.typography.bodySmall.copy(color = PremiumWhite, fontWeight = FontWeight.SemiBold))
                                Text("Dest: ${activeBooking.addressArea} • Status: ${activeBooking.etaText}", style = MaterialTheme.typography.labelSmall.copy(color = MistText))
                            }
                        }
                    } else {
                        Text("No active job right now — Engineer ready for dispatch.", style = MaterialTheme.typography.bodySmall.copy(color = SlateMuted))
                    }

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Surface(
                            color = ElectricBlue,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(46.dp)
                                .testTag("admin_move_tech_gps_button")
                                .tactileClickable(scaleDown = 0.95f, strongHaptic = true) { onMoveTechNextStop(selectedTech.id) }
                        ) {
                            Row(horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Rounded.Navigation, contentDescription = null, tint = PureWhiteInk, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Move Next Stop →", style = MaterialTheme.typography.labelMedium.copy(color = PureWhiteInk, fontWeight = FontWeight.Bold))
                            }
                        }
                        if (activeBooking != null) {
                            Surface(
                                color = EmeraldSuccess,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .height(46.dp)
                                    .tactileClickable(scaleDown = 0.95f) { onAdvanceOrder(activeBooking.bookingId) }
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 14.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = PureWhiteInk, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("Next Stage", style = MaterialTheme.typography.labelSmall.copy(color = PureWhiteInk, fontWeight = FontWeight.Bold))
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AdminCatalogTab(
    state: FixoraUiState,
    onAdjustServicePrice: (String, Int) -> Unit,
    onToggleServiceEnabled: (String) -> Unit,
    onToggleOfferEnabled: (String) -> Unit,
    onReplyChat: (String) -> Unit,
    onResolveComplaint: (String) -> Unit
) {
    var replyText by remember { mutableStateOf("") }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 104.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Live Support Chat Reply Box
        item {
            GlassCard(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(20.dp), highlightAccent = PurpleAccent) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.SupportAgent, contentDescription = null, tint = PurpleAccent)
                        Spacer(Modifier.width(8.dp))
                        Text("Reply to User Support Chat", style = MaterialTheme.typography.titleSmall.copy(color = PremiumWhite, fontWeight = FontWeight.Bold))
                    }
                    state.chatMessages.takeLast(2).forEach { msg ->
                        Text(
                            "${if (msg.isFromUser) "User" else "Support"}: ${msg.text}",
                            style = MaterialTheme.typography.labelSmall.copy(color = if (msg.isFromUser) ElectricBlue else MistText),
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = replyText,
                            onValueChange = { replyText = it },
                            placeholder = { Text("Type live reply...", style = MaterialTheme.typography.bodySmall) },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.weight(1f),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = PurpleAccent,
                                unfocusedBorderColor = Color(0xFFE2E8F0),
                                focusedContainerColor = Color.White,
                                unfocusedContainerColor = Color.White
                            )
                        )
                        Surface(
                            color = PurpleAccent,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("admin_reply_chat_button")
                                .tactileClickable(scaleDown = 0.92f) {
                                    if (replyText.isNotBlank()) {
                                        onReplyChat(replyText)
                                        replyText = ""
                                    }
                                }
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(Icons.AutoMirrored.Rounded.Send, contentDescription = "Send reply", tint = PureWhiteInk, modifier = Modifier.size(20.dp))
                            }
                        }
                    }
                }
            }
        }

        // Complaints / Tickets
        item {
            GlassCard(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(20.dp)) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Complaint Tickets", style = MaterialTheme.typography.titleSmall.copy(color = PremiumWhite, fontWeight = FontWeight.Bold))
                    state.complaints.forEach { cmp ->
                        val resolved = cmp.status.contains("Resolved", ignoreCase = true)
                        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("${cmp.id} • ${cmp.subject}", style = MaterialTheme.typography.labelMedium.copy(color = PremiumWhite, fontWeight = FontWeight.SemiBold), maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text(cmp.status, style = MaterialTheme.typography.labelSmall.copy(color = if (resolved) EmeraldSuccess else VibrantOrange))
                            }
                            if (!resolved) {
                                Surface(
                                    color = EmeraldSuccess.copy(alpha = 0.14f),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.tactileClickable(scaleDown = 0.94f) { onResolveComplaint(cmp.id) }
                                ) {
                                    Text(
                                        "Resolve",
                                        style = MaterialTheme.typography.labelSmall.copy(color = EmeraldSuccess, fontWeight = FontWeight.Bold),
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Live Service Prices
        item {
            Text("Live Service Pricing", style = MaterialTheme.typography.titleMedium.copy(color = PremiumWhite, fontWeight = FontWeight.Bold))
        }
        items(state.services.take(8), key = { it.id }) { srv ->
            val enabled = srv.id !in state.disabledServiceIds
            GlassCard(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp)) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(srv.name, style = MaterialTheme.typography.labelLarge.copy(color = if (enabled) PremiumWhite else SlateMuted, fontWeight = FontWeight.Bold), maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text("₹${srv.startingPrice} • ${if (enabled) "Live" else "Paused"}", style = MaterialTheme.typography.labelSmall.copy(color = if (enabled) ElectricBlue else SlateMuted))
                    }
                    Surface(
                        color = Color(0xFFF1F5F9),
                        shape = CircleShape,
                        modifier = Modifier
                            .size(34.dp)
                            .tactileClickable(scaleDown = 0.9f) { onAdjustServicePrice(srv.id, -100) }
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Rounded.Remove, contentDescription = "Decrease price", tint = PremiumWhite, modifier = Modifier.size(16.dp))
                        }
                    }
                    Spacer(Modifier.width(6.dp))
                    Surface(
                        color = Color(0xFFEEF2FF),
                        shape = CircleShape,
                        modifier = Modifier
                            .size(34.dp)
                            .tactileClickable(scaleDown = 0.9f) { onAdjustServicePrice(srv.id, 100) }
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Rounded.Add, contentDescription = "Increase price", tint = ElectricBlue, modifier = Modifier.size(16.dp))
                        }
                    }
                    Spacer(Modifier.width(6.dp))
                    Switch(checked = enabled, onCheckedChange = { onToggleServiceEnabled(srv.id) })
                }
            }
        }

        // Promo Offers Live Toggle
        item {
            Text("Promo Offers Control", style = MaterialTheme.typography.titleMedium.copy(color = PremiumWhite, fontWeight = FontWeight.Bold))
        }
        items(state.offers, key = { it.id }) { offer ->
            val enabled = offer.id !in state.disabledOfferIds
            GlassCard(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp)) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Rounded.LocalOffer, contentDescription = null, tint = if (enabled) VibrantOrange else SlateMuted, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("${offer.code} • ${offer.title}", style = MaterialTheme.typography.labelLarge.copy(color = PremiumWhite, fontWeight = FontWeight.Bold), maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text(if (enabled) "Active for Users" else "Paused", style = MaterialTheme.typography.labelSmall.copy(color = if (enabled) EmeraldSuccess else SlateMuted))
                    }
                    Switch(checked = enabled, onCheckedChange = { onToggleOfferEnabled(offer.id) })
                }
            }
        }
    }
}

@Composable
fun AdminTeamTab(
    state: FixoraUiState,
    onToggleTechAvailability: (String) -> Unit,
    onOpenMapForTech: (String) -> Unit,
    onSwitchToUser: () -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 104.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Text("Field Engineers (${state.onlineTechsCount} Online)", style = MaterialTheme.typography.titleMedium.copy(color = PremiumWhite, fontWeight = FontWeight.Bold))
        }

        items(state.technicians, key = { it.id }) { tech ->
            val assignedCount = state.bookings.count { it.technicianId == tech.id && (it.status == BookingStatus.ACTIVE || it.status == BookingStatus.PENDING) }
            GlassCard(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(20.dp)) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Image(
                            painter = painterResource(R.drawable.img_laptop_tech_1797751494247),
                            contentDescription = tech.name,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(48.dp)
                                .clip(RoundedCornerShape(14.dp))
                        )
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(tech.name, style = MaterialTheme.typography.titleSmall.copy(color = PremiumWhite, fontWeight = FontWeight.Bold))
                            Text(tech.title, style = MaterialTheme.typography.labelSmall.copy(color = MistText), maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text("${tech.completedRepairs} repairs • $assignedCount active", style = MaterialTheme.typography.labelSmall.copy(color = SlateMuted))
                        }
                        Switch(checked = tech.isAvailable, onCheckedChange = { onToggleTechAvailability(tech.id) })
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        RatingPill(tech.rating)
                        Surface(
                            color = Color(0xFFEEF2FF),
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, ElectricBlue.copy(alpha = 0.25f)),
                            modifier = Modifier.tactileClickable(scaleDown = 0.94f) { onOpenMapForTech(tech.id) }
                        ) {
                            Row(modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Rounded.Map, contentDescription = null, tint = ElectricBlue, modifier = Modifier.size(14.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Locate on Map", style = MaterialTheme.typography.labelSmall.copy(color = ElectricBlue, fontWeight = FontWeight.Bold))
                            }
                        }
                    }
                }
            }
        }

        item {
            Spacer(Modifier.height(4.dp))
            Surface(
                color = ElectricBlue,
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .tactileClickable(scaleDown = 0.96f, strongHaptic = true, onClick = onSwitchToUser)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Brush.horizontalGradient(listOf(ElectricBlue, PurpleAccent))),
                    contentAlignment = Alignment.Center
                ) {
                    Text("Switch Back to User App", style = MaterialTheme.typography.titleSmall.copy(color = PureWhiteInk, fontWeight = FontWeight.Bold))
                }
            }
        }
    }
}
