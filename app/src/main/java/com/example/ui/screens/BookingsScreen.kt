package com.example.ui.screens

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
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
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CreditCard
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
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
import com.example.R
import com.example.model.RepairBooking
import com.example.model.Technician
import com.example.ui.components.FixoraPrimaryButton
import com.example.ui.components.GlassCard
import com.example.ui.components.GlowingTagChip
import com.example.ui.components.PulsingStatusDot
import com.example.ui.components.RatingPill
import com.example.ui.components.ServiceArtwork3D
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.HairlineDivider
import com.example.ui.theme.MidnightBlack
import com.example.ui.theme.MistText
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.PremiumWhite

@Composable
fun BookingsScreen(
    bookings: List<RepairBooking>,
    technicians: List<Technician>,
    onOpenTechnician: (String) -> Unit,
    onBookNewRepair: () -> Unit
) {
    var showActiveOnly by remember { mutableStateOf(true) }
    val filtered = remember(bookings, showActiveOnly) {
        bookings.filter { it.isActive == showActiveOnly }
    }

    val infinite = rememberInfiniteTransition(label = "timeline_pulse")
    val glowPulse by infinite.animateFloat(
        initialValue = 0.5f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            tween(1200, easing = FastOutSlowInEasing),
            RepeatMode.Reverse
        ),
        label = "pulse"
    )

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(top = 12.dp, bottom = 124.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        item {
            Column(modifier = Modifier.padding(horizontal = 20.dp)) {
                Text("LIVE TELEMETRY", style = MaterialTheme.typography.labelSmall.copy(color = NeonCyan))
                Spacer(Modifier.height(4.dp))
                Text("My Bookings", style = MaterialTheme.typography.displayMedium.copy(color = PremiumWhite))
            }
        }

        // Active / History Segment
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(Color.White)
                    .border(1.dp, GlassBorder, RoundedCornerShape(18.dp))
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                listOf(true to "Active (${bookings.count { it.isActive }})", false to "Completed (${bookings.count { !it.isActive }})")
                    .forEach { (isActiveTab, label) ->
                        val selected = showActiveOnly == isActiveTab
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(
                                    if (selected) Brush.horizontalGradient(listOf(ElectricBlue, NeonCyan))
                                    else Brush.horizontalGradient(listOf(Color.Transparent, Color.Transparent))
                                )
                                .testTag(if (isActiveTab) "bookings_tab_active" else "bookings_tab_history")
                                .clickable { showActiveOnly = isActiveTab },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelLarge.copy(
                                    color = if (selected) Color.White else MistText,
                                    fontWeight = FontWeight.Bold
                                )
                            )
                        }
                    }
            }
        }

        if (filtered.isEmpty()) {
            item {
                GlassCard(
                    shape = RoundedCornerShape(26.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("No repairs in this view yet", style = MaterialTheme.typography.titleMedium.copy(color = PremiumWhite))
                        Spacer(Modifier.height(6.dp))
                        Text("Schedule a doorstep express repair anytime.", style = MaterialTheme.typography.bodySmall.copy(color = MistText))
                        Spacer(Modifier.height(16.dp))
                        FixoraPrimaryButton(
                            text = "Book A Repair",
                            onClick = onBookNewRepair,
                            leadingIcon = Icons.Rounded.Add,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        } else {
            items(filtered, key = { it.bookingId }) { booking ->
                val tech = technicians.find { it.id == booking.technicianId } ?: technicians.first()
                BookingDetailCard(
                    booking = booking,
                    technician = tech,
                    glowPulse = glowPulse,
                    onOpenTechnician = { onOpenTechnician(tech.id) },
                    modifier = Modifier.padding(horizontal = 20.dp)
                )
            }
        }
    }
}

@Composable
private fun BookingDetailCard(
    booking: RepairBooking,
    technician: Technician,
    glowPulse: Float,
    onOpenTechnician: () -> Unit,
    modifier: Modifier = Modifier
) {
    GlassCard(
        highlightAccent = if (booking.isActive) NeonCyan else EmeraldSuccess,
        shape = RoundedCornerShape(28.dp),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Header row
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(60.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color(0xFFEEF3FC)),
                    contentAlignment = Alignment.Center
                ) {
                    ServiceArtwork3D(kind = booking.serviceKind, animate = booking.isActive, modifier = Modifier.size(54.dp))
                }
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        if (booking.isActive) PulsingStatusDot(color = NeonCyan, modifier = Modifier.size(9.dp))
                        Text(booking.bookingId, style = MaterialTheme.typography.labelSmall.copy(color = NeonCyan))
                    }
                    Spacer(Modifier.height(2.dp))
                    Text("${booking.brandName} ${booking.modelName}", style = MaterialTheme.typography.titleMedium.copy(color = PremiumWhite))
                    Text(booking.serviceName, style = MaterialTheme.typography.bodySmall.copy(color = MistText))
                }
                GlowingTagChip(
                    label = booking.etaText,
                    accent = if (booking.isActive) NeonCyan else EmeraldSuccess
                )
            }

            // Progress bar
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(booking.statusLabel, style = MaterialTheme.typography.titleSmall.copy(color = PremiumWhite))
                    Text("${(booking.progressFraction * 100).toInt()}%", style = MaterialTheme.typography.labelMedium.copy(color = NeonCyan))
                }
                LinearProgressIndicator(
                    progress = { booking.progressFraction },
                    color = if (booking.isActive) NeonCyan else EmeraldSuccess,
                    trackColor = Color(0xFFDFE8F7),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(7.dp)
                        .clip(RoundedCornerShape(50))
                )
            }

            HorizontalDivider(color = HairlineDivider)

            // Futuristic Animated Progress Timeline
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("REPAIR TIMELINE", style = MaterialTheme.typography.labelSmall.copy(color = NeonCyan))
                booking.timeline.forEachIndexed { idx, step ->
                    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.Top) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Box(
                                modifier = Modifier
                                    .size(20.dp)
                                    .clip(CircleShape)
                                    .background(
                                        when {
                                            step.isDone -> EmeraldSuccess
                                            step.isCurrent -> NeonCyan.copy(alpha = glowPulse)
                                            else -> Color(0xFFD5E1F2)
                                        }
                                    )
                                    .border(
                                        width = if (step.isCurrent) 2.dp else 0.dp,
                                        color = if (step.isCurrent) Color.White else Color.Transparent,
                                        shape = CircleShape
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                if (step.isDone) {
                                    Icon(Icons.Rounded.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(12.dp))
                                }
                            }
                            if (idx != booking.timeline.lastIndex) {
                                Box(
                                    modifier = Modifier
                                        .width(2.dp)
                                        .height(22.dp)
                                        .background(if (step.isDone) EmeraldSuccess.copy(alpha = 0.7f) else Color(0xFF202D4A))
                                )
                            }
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = step.title,
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        color = if (step.isDone || step.isCurrent) PremiumWhite else MistText
                                    )
                                )
                                Text(
                                    text = step.timestamp,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        color = if (step.isCurrent) NeonCyan else MistText
                                    )
                                )
                            }
                            Text(step.subtitle, style = MaterialTheme.typography.bodySmall.copy(color = MistText))
                        }
                    }
                }
            }

            // Technician Card
            Surface(
                color = Color(0xFFF3F7FE),
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(1.dp, GlassBorder),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("booking_tech_card_${technician.id}")
                    .clickable(onClick = onOpenTechnician)
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_light_tech_clean_1797748998961),
                        contentDescription = technician.name,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(46.dp)
                            .clip(RoundedCornerShape(14.dp))
                    )
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(technician.name, style = MaterialTheme.typography.titleSmall.copy(color = PremiumWhite))
                            Spacer(Modifier.width(4.dp))
                            Icon(Icons.Rounded.Verified, contentDescription = null, tint = NeonCyan, modifier = Modifier.size(14.dp))
                        }
                        Text(technician.distanceText, style = MaterialTheme.typography.labelSmall.copy(color = MistText))
                    }
                    RatingPill(rating = technician.rating)
                    Spacer(Modifier.width(6.dp))
                    Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = "View technician", tint = NeonCyan, modifier = Modifier.size(16.dp))
                }
            }

            // Payment & Schedule Footer
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.CreditCard, contentDescription = null, tint = NeonCyan, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(booking.paymentStatus, style = MaterialTheme.typography.labelSmall.copy(color = MistText))
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.Schedule, contentDescription = null, tint = MistText, modifier = Modifier.size(14.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = "$${booking.totalAmount - booking.discountAmount}",
                        style = MaterialTheme.typography.titleMedium.copy(color = EmeraldSuccess, fontWeight = FontWeight.Bold)
                    )
                }
            }
        }
    }
}
