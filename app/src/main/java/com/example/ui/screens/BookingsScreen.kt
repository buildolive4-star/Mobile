package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.BookingStatus
import com.example.ui.components.FixoraSectionHeader
import com.example.ui.components.GlassCard
import com.example.ui.components.GlowingTagChip
import com.example.ui.components.LaptopServiceArtwork3D
import com.example.ui.components.quickAccentForService
import com.example.ui.theme.CoralAlert
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.MistText
import com.example.ui.theme.PremiumWhite
import com.example.ui.theme.PureWhiteInk
import com.example.ui.theme.PurpleAccent
import com.example.ui.theme.VibrantOrange
import com.example.viewmodel.FixoraUiState

@Composable
fun BookingsScreen(
    state: FixoraUiState,
    onSelectFilter: (BookingStatus) -> Unit,
    onTrackRepair: (String) -> Unit,
    onCancelBooking: (String) -> Unit,
    onBookNew: () -> Unit
) {
    val filtered = remember(state.bookings, state.selectedBookingFilter) {
        state.bookings.filter { it.status == state.selectedBookingFilter }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 10.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            FixoraSectionHeader(
                eyebrow = "My Repairs",
                title = "Laptop Bookings",
                actionLabel = "Book New",
                onAction = onBookNew
            )
        }
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(BookingStatus.entries) { status ->
                    val isSel = state.selectedBookingFilter == status
                    val count = state.bookings.count { it.status == status }
                    Surface(
                        color = if (isSel) ElectricBlue else Color.White,
                        shape = RoundedCornerShape(50),
                        border = BorderStroke(1.dp, if (isSel) ElectricBlue else GlassBorder),
                        modifier = Modifier
                            .height(42.dp)
                            .testTag("booking_filter_${status.name.lowercase()}")
                            .clickable { onSelectFilter(status) }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                "${status.label} ($count)",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    color = if (isSel) PureWhiteInk else MistText,
                                    fontWeight = if (isSel) FontWeight.Bold else FontWeight.Medium
                                )
                            )
                        }
                    }
                }
            }
        }

        items(filtered, key = { it.bookingId }) { booking ->
            val (pCol, sCol) = quickAccentForService(booking.serviceKind)
            val isEstimateRejected = booking.workflowStage == "JOB_CLOSED_REJECTED" || booking.estimateDecision == "REJECTED"
            val isPaused = booking.workflowStage == "JOB_PAUSED"
            val isEstimatePending = booking.workflowStage == "ESTIMATE_GENERATED" && booking.estimateDecision == "PENDING"
            val badgeLabel = when {
                isEstimateRejected -> "Closed (Rejected)"
                isPaused -> "Paused • Parts"
                isEstimatePending -> "Approve Estimate"
                booking.workflowStage == "JOB_CLOSED" -> "Completed"
                else -> booking.status.label
            }
            val statusColor = when {
                isEstimateRejected -> CoralAlert
                isPaused || isEstimatePending -> VibrantOrange
                booking.status == BookingStatus.ACTIVE -> ElectricBlue
                booking.status == BookingStatus.PENDING -> VibrantOrange
                booking.status == BookingStatus.COMPLETED -> EmeraldSuccess
                else -> CoralAlert
            }
            val techName = state.technicians.find { it.id == booking.technicianId }?.name ?: "Awaiting Admin"

            GlassCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .animateItem()
                    .testTag("booking_card_${booking.bookingId}"),
                shape = RoundedCornerShape(22.dp),
                highlightAccent = statusColor,
                onClick = { onTrackRepair(booking.bookingId) }
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        LaptopServiceArtwork3D(
                            kind = booking.serviceKind,
                            primaryColor = pCol,
                            secondaryColor = sCol,
                            size = 52.dp
                        )
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(booking.laptopName, style = MaterialTheme.typography.titleMedium.copy(color = PremiumWhite, fontWeight = FontWeight.Bold))
                            Text(booking.serviceName, style = MaterialTheme.typography.bodySmall.copy(color = MistText))
                            Text("${booking.bookingId} • $techName", style = MaterialTheme.typography.labelSmall.copy(color = MistText))
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text("₹${booking.price}", style = MaterialTheme.typography.titleMedium.copy(color = PremiumWhite, fontWeight = FontWeight.Bold))
                            Spacer(Modifier.height(4.dp))
                            GlowingTagChip(label = badgeLabel, accent = statusColor)
                        }
                    }

                    if (booking.arrivalOtp.isNotBlank() &&
                        (booking.status == BookingStatus.ACTIVE || booking.status == BookingStatus.PENDING) &&
                        booking.arrivalStatus != "VERIFIED"
                    ) {
                        Surface(
                            color = Color(0xFFF1F1F3),
                            shape = RoundedCornerShape(8.dp),
                            border = BorderStroke(1.dp, Color(0xFFE8E8EA)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Service Start OTP",
                                    style = MaterialTheme.typography.labelSmall.copy(color = MistText, fontWeight = FontWeight.Medium)
                                )
                                Text(
                                    text = booking.arrivalOtp.toCharArray().joinToString(" "),
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        color = Color(0xFF111111),
                                        fontWeight = FontWeight.Bold,
                                        letterSpacing = 1.5.sp
                                    )
                                )
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${booking.scheduledLabel} • ${booking.etaText}",
                            style = MaterialTheme.typography.labelSmall.copy(color = statusColor, fontWeight = FontWeight.Bold)
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            if (booking.status == BookingStatus.ACTIVE || booking.status == BookingStatus.PENDING) {
                                Surface(
                                    color = CoralAlert.copy(alpha = 0.10f),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.clickable { onCancelBooking(booking.bookingId) }
                                ) {
                                    Text(
                                        "Cancel",
                                        style = MaterialTheme.typography.labelSmall.copy(color = CoralAlert, fontWeight = FontWeight.Bold),
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
                                    )
                                }
                            }
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(Color(0xFF111111))
                                    .clickable { onTrackRepair(booking.bookingId) }
                                    .padding(horizontal = 12.dp, vertical = 7.dp)
                            ) {
                                Text("Track Repair", style = MaterialTheme.typography.labelSmall.copy(color = PureWhiteInk, fontWeight = FontWeight.Bold))
                            }
                        }
                    }
                }
            }
        }

        if (filtered.isEmpty()) {
            item {
                GlassCard(modifier = Modifier.fillMaxWidth().animateItem(), shape = RoundedCornerShape(14.dp)) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(28.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        androidx.compose.foundation.Image(
                            painter = androidx.compose.ui.res.painterResource(com.example.R.drawable.sticker_repair_booking),
                            contentDescription = "Book a repair",
                            contentScale = androidx.compose.ui.layout.ContentScale.Fit,
                            modifier = Modifier.height(110.dp)
                        )
                        Spacer(Modifier.height(8.dp))
                        Text("No ${state.selectedBookingFilter.label.lowercase()} bookings", style = MaterialTheme.typography.titleMedium.copy(color = PremiumWhite, fontWeight = FontWeight.Bold))
                        Spacer(Modifier.height(4.dp))
                        Text("Book a doorstep laptop repair in 30 seconds.", style = MaterialTheme.typography.bodySmall.copy(color = MistText))
                        Spacer(Modifier.height(12.dp))
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(Color(0xFF111111))
                                .clickable(onClick = onBookNew)
                                .padding(horizontal = 18.dp, vertical = 10.dp)
                        ) {
                            Text("Book Repair", style = MaterialTheme.typography.labelMedium.copy(color = PureWhiteInk, fontWeight = FontWeight.Bold))
                        }
                    }
                }
            }
        }
    }
}
