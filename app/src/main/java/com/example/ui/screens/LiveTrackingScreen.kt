package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.ui.components.FixoraTopBar
import com.example.ui.components.GlassCard
import com.example.ui.components.LaptopServiceArtwork3D
import com.example.ui.components.PulsingStatusDot
import com.example.ui.components.RatingPill
import com.example.ui.components.LeafletMapView
import com.example.ui.components.LeafletMarker
import com.example.ui.components.quickAccentForService
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.MistText
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.PremiumWhite
import com.example.ui.theme.PureWhiteInk
import com.example.ui.theme.PurpleAccent
import com.example.ui.theme.SlateMuted
import com.example.viewmodel.FixoraUiState

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.TextButton
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.example.model.EstimateRejectionReasons

@Composable
fun LiveTrackingScreen(
    state: FixoraUiState,
    bookingId: String,
    onBack: () -> Unit,
    onOpenSupport: () -> Unit,
    onApproveArrival: (String) -> Unit = {},
    onApproveEstimate: (String) -> Unit = {},
    onRejectEstimate: (bookingId: String, reasonCode: String, remarks: String) -> Unit = { _, _, _ -> }
) {
    BackHandler(onBack = onBack)
    val context = LocalContext.current
    var showRejectDialog by remember(bookingId) { mutableStateOf(false) }
    var selectedRejectCode by remember(bookingId) { mutableStateOf("PRICE_TOO_HIGH") }
    var rejectRemarks by remember(bookingId) { mutableStateOf("") }
    val booking = remember(state.bookings, bookingId) {
        state.bookings.find { it.bookingId == bookingId } ?: state.bookings.firstOrNull()
    }
    if (booking == null) {
        Column(modifier = Modifier.fillMaxSize()) {
            FixoraTopBar(title = "Live Repair Tracking", subtitle = "Booking unavailable", onBack = onBack)
            GlassCard(modifier = Modifier.fillMaxWidth().padding(16.dp), shape = RoundedCornerShape(20.dp)) {
                Text("No active repair booking found.", style = MaterialTheme.typography.bodySmall.copy(color = MistText), modifier = Modifier.padding(18.dp))
            }
        }
        return
    }
    val tech = remember(state.technicians, booking.technicianId) {
        if (booking.technicianId.isBlank() || booking.technicianId == "unassigned") null
        else state.technicians.find { it.id == booking.technicianId }
    }
    val (pColor, sColor) = quickAccentForService(booking.serviceKind)
    val animProgress by animateFloatAsState(
        targetValue = booking.progress.coerceIn(0.05f, 1f),
        animationSpec = tween(900),
        label = "track_progress"
    )

    Column(modifier = Modifier.fillMaxSize()) {
        FixoraTopBar(
            title = "Live Repair Tracking",
            subtitle = "ID: ${booking.bookingId}",
            onBack = onBack
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Hero ETA Status Card
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(24.dp))
                        .background(Brush.linearGradient(listOf(ElectricBlue, PurpleAccent, NeonCyan)))
                        .padding(16.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            LaptopServiceArtwork3D(
                                kind = booking.serviceKind,
                                primaryColor = Color.White,
                                secondaryColor = Color(0xFFBAE6FD),
                                size = 54.dp
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    PulsingStatusDot(color = Color(0xFF4ADE80), sizeDp = 8.dp)
                                    Spacer(Modifier.width(6.dp))
                                    Text(
                                        booking.statusLabel,
                                        style = MaterialTheme.typography.labelSmall.copy(color = Color.White.copy(alpha = 0.92f), fontWeight = FontWeight.SemiBold)
                                    )
                                }
                                Text(booking.laptopName, style = MaterialTheme.typography.titleLarge.copy(color = PureWhiteInk, fontWeight = FontWeight.Bold))
                                Text(booking.serviceName, style = MaterialTheme.typography.bodySmall.copy(color = Color.White.copy(alpha = 0.85f)))
                            }
                            Surface(color = Color.White.copy(alpha = 0.22f), shape = RoundedCornerShape(14.dp)) {
                                Column(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text("ETA", style = MaterialTheme.typography.labelSmall.copy(color = Color.White.copy(alpha = 0.85f)))
                                    Text(booking.etaText, style = MaterialTheme.typography.labelMedium.copy(color = PureWhiteInk, fontWeight = FontWeight.Bold))
                                }
                            }
                        }

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(50))
                                .background(Color.White.copy(alpha = 0.25f))
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(animProgress)
                                    .height(8.dp)
                                    .clip(RoundedCornerShape(50))
                                    .background(Color.White)
                            )
                        }
                    }
                }
            }

            // Doorstep Service OTP Card (Urban Company style)
            if (booking.arrivalOtp.isNotBlank() &&
                (booking.status == com.example.model.BookingStatus.PENDING || booking.status == com.example.model.BookingStatus.ACTIVE) &&
                booking.arrivalStatus != "VERIFIED"
            ) {
                item {
                    Surface(
                        color = Color(0xFF111111),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Text(
                                    text = "START SERVICE OTP",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        color = Color.White.copy(alpha = 0.65f),
                                        fontWeight = FontWeight.Bold,
                                        letterSpacing = 1.sp
                                    )
                                )
                                Text(
                                    text = "Share this 4-digit code with your engineer at doorstep",
                                    style = MaterialTheme.typography.bodySmall.copy(color = Color.White.copy(alpha = 0.85f))
                                )
                            }
                            Spacer(Modifier.width(12.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                booking.arrivalOtp.take(4).forEach { digit ->
                                    Surface(
                                        color = Color.White,
                                        shape = RoundedCornerShape(8.dp)
                                    ) {
                                        Text(
                                            text = digit.toString(),
                                            style = MaterialTheme.typography.titleMedium.copy(
                                                color = Color(0xFF111111),
                                                fontWeight = FontWeight.Bold
                                            ),
                                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Doorstep Arrival Approval Card — Admin only receives confirmation once User approves or OTP is verified
            if (booking.arrivalStatus == "PENDING_USER" || booking.arrivalStatus == "VERIFIED") {
                item {
                    val isVerified = booking.arrivalStatus == "VERIFIED"
                    GlassCard(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        highlightAccent = if (isVerified) EmeraldSuccess else Color(0xFFD97706)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = if (isVerified) "Arrival Verified ✓" else "Expert Has Arrived!",
                                style = MaterialTheme.typography.titleSmall.copy(
                                    color = if (isVerified) EmeraldSuccess else Color(0xFFB45309),
                                    fontWeight = FontWeight.Bold
                                )
                            )
                            Text(
                                text = if (isVerified) {
                                    "Doorstep verification complete. Admin has been notified."
                                } else {
                                    "Share the 4-digit OTP above with the engineer OR tap Approve once they are physically at your doorstep."
                                },
                                style = MaterialTheme.typography.bodySmall.copy(color = MistText)
                            )
                            if (!isVerified) {
                                Surface(
                                    color = EmeraldSuccess,
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(48.dp)
                                        .testTag("approve_expert_arrival_button")
                                        .clickable { onApproveArrival(booking.bookingId) }
                                ) {
                                    Row(
                                        horizontalArrangement = Arrangement.Center,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(Icons.Rounded.Check, contentDescription = null, tint = PureWhiteInk, modifier = Modifier.size(18.dp))
                                        Spacer(Modifier.width(6.dp))
                                        Text(
                                            text = "Approve Expert Arrival",
                                            style = MaterialTheme.typography.labelLarge.copy(color = PureWhiteInk, fontWeight = FontWeight.Bold)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Diagnosis summary
            if (booking.diagnosisNote.isNotBlank()) {
                item {
                    GlassCard(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp), highlightAccent = ElectricBlue) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text("Appliance Diagnosis", style = MaterialTheme.typography.titleSmall.copy(color = PremiumWhite, fontWeight = FontWeight.Bold))
                            Text(booking.diagnosisNote, style = MaterialTheme.typography.bodySmall.copy(color = MistText))
                        }
                    }
                }
            }

            // Customer Estimate Review (Approve / Reject with mandatory reason)
            if (booking.estimateTotal > 0) {
                item {
                    val isPending = booking.estimateDecision == "PENDING"
                    val isApproved = booking.estimateDecision == "APPROVED"
                    val isRejected = booking.estimateDecision == "REJECTED" || booking.workflowStage == "JOB_CLOSED_REJECTED"
                    val accent = when {
                        isApproved -> EmeraldSuccess
                        isRejected -> Color(0xFFDC2626)
                        else -> Color(0xFFD97706)
                    }
                    GlassCard(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp), highlightAccent = accent) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = if (isPending) "Customer Estimate Review" else "Quotation Summary",
                                    style = MaterialTheme.typography.titleSmall.copy(color = PremiumWhite, fontWeight = FontWeight.Bold)
                                )
                                Surface(color = accent.copy(alpha = 0.12f), shape = RoundedCornerShape(6.dp)) {
                                    Text(
                                        text = when {
                                            isApproved -> "APPROVED"
                                            isRejected -> "REJECTED"
                                            else -> "ACTION REQUIRED"
                                        },
                                        style = MaterialTheme.typography.labelSmall.copy(color = accent, fontWeight = FontWeight.Bold, fontSize = 10.sp),
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                    )
                                }
                            }
                            val matchedPriceCard = remember(state.priceCards, booking.estimatePriceCardId) {
                                state.priceCards.firstOrNull { it.id == booking.estimatePriceCardId }
                            }
                            if (booking.estimateIssueTitle.isNotBlank()) {
                                Surface(
                                    color = Color(0xFFF1F5F9),
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                        Text(
                                            text = "Price Card: ${booking.estimateIssueTitle}",
                                            style = MaterialTheme.typography.labelMedium.copy(color = PremiumWhite, fontWeight = FontWeight.Bold)
                                        )
                                        if (matchedPriceCard != null) {
                                            Text(
                                                text = "Warranty: ${matchedPriceCard.warrantyLabel}" +
                                                    if (matchedPriceCard.details.isNotBlank()) " • ${matchedPriceCard.details}" else "",
                                                style = MaterialTheme.typography.labelSmall.copy(color = MistText)
                                            )
                                        }
                                    }
                                }
                            }
                            Text(
                                "Parts: ₹${booking.estimatePartsCost}  •  Labour: ₹${booking.estimateLabourCost}  •  Tax: ₹${booking.estimateTax}",
                                style = MaterialTheme.typography.bodySmall.copy(color = MistText)
                            )
                            if (booking.visitChargeAdjusted > 0) {
                                Text(
                                    "Visit Charge Adjusted: -₹${booking.visitChargeAdjusted}",
                                    style = MaterialTheme.typography.labelMedium.copy(color = EmeraldSuccess, fontWeight = FontWeight.Bold)
                                )
                            }
                            Text(
                                "Total Estimate: ₹${booking.estimateTotal}",
                                style = MaterialTheme.typography.titleMedium.copy(color = PremiumWhite, fontWeight = FontWeight.Bold)
                            )
                            if (booking.estimateNote.isNotBlank()) {
                                Text(booking.estimateNote, style = MaterialTheme.typography.labelSmall.copy(color = MistText))
                            }
                            if (isPending) {
                                Text(
                                    "Please select one decision to proceed or close this request.",
                                    style = MaterialTheme.typography.labelSmall.copy(color = accent, fontWeight = FontWeight.Medium)
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                    OutlinedButton(
                                        onClick = { showRejectDialog = true },
                                        shape = RoundedCornerShape(10.dp),
                                        border = BorderStroke(1.dp, Color(0xFFDC2626)),
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(48.dp)
                                            .testTag("estimate_reject_button")
                                    ) {
                                        Text("Reject", color = Color(0xFFDC2626), fontWeight = FontWeight.Bold)
                                    }
                                    Button(
                                        onClick = { onApproveEstimate(booking.bookingId) },
                                        shape = RoundedCornerShape(10.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldSuccess),
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(48.dp)
                                            .testTag("estimate_approve_button")
                                    ) {
                                        Text("Approve", color = PureWhiteInk, fontWeight = FontWeight.Bold)
                                    }
                                }
                            } else if (isRejected) {
                                Surface(
                                    color = Color(0xFFDC2626).copy(alpha = 0.08f),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                        Text(
                                            "Job Closed — Estimate Rejected",
                                            style = MaterialTheme.typography.labelMedium.copy(color = Color(0xFFDC2626), fontWeight = FontWeight.Bold)
                                        )
                                        if (booking.rejectionReason.isNotBlank()) {
                                            Text(
                                                "Reason: ${EstimateRejectionReasons.labelFor(booking.rejectionReason)}",
                                                style = MaterialTheme.typography.bodySmall.copy(color = PremiumWhite)
                                            )
                                        }
                                        if (booking.rejectionRemarks.isNotBlank()) {
                                            Text(
                                                "Remarks: ${booking.rejectionRemarks}",
                                                style = MaterialTheme.typography.labelSmall.copy(color = MistText)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Material unavailable / Job paused banner
            if (booking.workflowStage == "JOB_PAUSED" || booking.workflowStage == "MATERIAL_AVAILABLE") {
                item {
                    val amber = Color(0xFFD97706)
                    GlassCard(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp), highlightAccent = amber) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = if (booking.workflowStage == "JOB_PAUSED") "Job Paused • Spare Part Unavailable" else "Spare Parts Available • Revisit Pending",
                                style = MaterialTheme.typography.titleSmall.copy(color = amber, fontWeight = FontWeight.Bold)
                            )
                            if (booking.materialPausedReason.isNotBlank()) {
                                Text("Reason: ${booking.materialPausedReason}", style = MaterialTheme.typography.bodySmall.copy(color = PremiumWhite))
                            }
                            if (booking.materialExpectedDays > 0) {
                                Text(
                                    "Expected timeline: ~${booking.materialExpectedDays} day${if (booking.materialExpectedDays == 1) "" else "s"}",
                                    style = MaterialTheme.typography.labelSmall.copy(color = MistText)
                                )
                            }
                        }
                    }
                }
            }

            // Work Proof Photos
            if (booking.proofImageUrls.isNotEmpty()) {
                item {
                    GlassCard(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp), highlightAccent = EmeraldSuccess) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("Work Completion Proof Photos", style = MaterialTheme.typography.titleSmall.copy(color = PremiumWhite, fontWeight = FontWeight.Bold))
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(booking.proofImageUrls) { url ->
                                    AsyncImage(
                                        model = url,
                                        contentDescription = "Engineer uploaded repair proof",
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier
                                            .size(88.dp)
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(Color(0xFFE5E7EB))
                                    )
                                }
                            }
                            if (booking.proofNote.isNotBlank()) {
                                Text(booking.proofNote, style = MaterialTheme.typography.labelSmall.copy(color = MistText))
                            }
                        }
                    }
                }
            }

            // Invoice & Payment Status Card
            if (booking.invoiceNumber.isNotBlank() || booking.workflowStage == "JOB_CLOSED") {
                item {
                    val isClosed = booking.workflowStage == "JOB_CLOSED"
                    GlassCard(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp), highlightAccent = EmeraldSuccess) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = if (isClosed) "Job Closed • Successful Completion ✓" else "Final Invoice Ready",
                                style = MaterialTheme.typography.titleSmall.copy(color = EmeraldSuccess, fontWeight = FontWeight.Bold)
                            )
                            if (booking.invoiceNumber.isNotBlank()) {
                                Text("Invoice: ${booking.invoiceNumber}", style = MaterialTheme.typography.labelMedium.copy(color = PremiumWhite, fontWeight = FontWeight.SemiBold))
                                if (booking.estimateIssueTitle.isNotBlank()) {
                                    Text("Issue: ${booking.estimateIssueTitle}", style = MaterialTheme.typography.labelSmall.copy(color = MistText))
                                }
                                Text("Subtotal: ₹${booking.invoiceSubtotal}  •  Taxes: ₹${booking.invoiceTax}", style = MaterialTheme.typography.bodySmall.copy(color = MistText))
                                if (booking.visitChargeAdjusted > 0) {
                                    Text(
                                        "Visit Charge Adjusted: -₹${booking.visitChargeAdjusted}",
                                        style = MaterialTheme.typography.labelMedium.copy(color = EmeraldSuccess, fontWeight = FontWeight.Bold)
                                    )
                                }
                                Text("Final Total: ₹${booking.invoiceTotal}", style = MaterialTheme.typography.titleMedium.copy(color = PremiumWhite, fontWeight = FontWeight.Bold))
                            }
                            if (booking.paymentMethodCollected.isNotBlank()) {
                                Text(
                                    "Payment Received (${booking.paymentMethodCollected})",
                                    style = MaterialTheme.typography.labelMedium.copy(color = EmeraldSuccess, fontWeight = FontWeight.Bold)
                                )
                            }
                        }
                    }
                }
            }

            // Live Interactive Leaflet OpenStreetMap Tracking
            if (tech != null) {
                item {
                    val destLat = if (booking.customerLat != 0.0) booking.customerLat else booking.destLat
                    val destLng = if (booking.customerLng != 0.0) booking.customerLng else booking.destLng
                    val techLat = if (tech.lat != 0.0) tech.lat else destLat + 0.015
                    val techLng = if (tech.lng != 0.0) tech.lng else destLng + 0.015
                    val markers = remember(tech, destLat, destLng, booking.laptopName) {
                        listOf(
                            LeafletMarker(
                                id = "tech_${tech.id}",
                                lat = techLat,
                                lng = techLng,
                                title = tech.name,
                                subtitle = "Engineer • ${booking.etaText}",
                                colorHex = "#2563EB"
                            ),
                            LeafletMarker(
                                id = "dest_${booking.bookingId}",
                                lat = destLat,
                                lng = destLng,
                                title = booking.laptopName,
                                subtitle = booking.addressText.ifBlank { booking.addressArea },
                                colorHex = "#10B981"
                            )
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        shadowElevation = 2.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(230.dp)
                            .testTag("tracking_leaflet_map")
                    ) {
                        LeafletMapView(
                            markers = markers,
                            routePoints = listOf(techLat to techLng, destLat to destLng),
                            centerLat = (techLat + destLat) / 2.0,
                            centerLng = (techLng + destLng) / 2.0,
                            zoom = 13,
                            interactive = true,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                }

                // Assigned Technician Card
                item {
                    GlassCard(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(20.dp), highlightAccent = tech.accentStart) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (tech.imageUrl.isNotBlank()) {
                                AsyncImage(
                                    model = tech.imageUrl,
                                    contentDescription = tech.name,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .size(54.dp)
                                        .clip(RoundedCornerShape(16.dp))
                                )
                            } else {
                                Image(
                                    painter = painterResource(R.drawable.img_laptop_tech_1797751494247),
                                    contentDescription = tech.name,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .size(54.dp)
                                        .clip(RoundedCornerShape(16.dp))
                                )
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(tech.name, style = MaterialTheme.typography.titleMedium.copy(color = PremiumWhite, fontWeight = FontWeight.Bold))
                                Text("${tech.title} • Managed via Admin", style = MaterialTheme.typography.labelSmall.copy(color = MistText))
                                Spacer(Modifier.height(3.dp))
                                RatingPill(rating = tech.rating)
                            }
                            Surface(
                                color = ElectricBlue,
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("tracking_call_admin_button")
                                    .clickable {
                                        if (state.supportPhone.isNotBlank()) {
                                            val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:${state.supportPhone.trim()}"))
                                            runCatching { context.startActivity(intent) }
                                        } else {
                                            onOpenSupport()
                                        }
                                    }
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 14.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Rounded.Call, contentDescription = "Call Admin Desk", tint = PureWhiteInk, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("Admin", style = MaterialTheme.typography.labelMedium.copy(color = PureWhiteInk, fontWeight = FontWeight.Bold))
                                }
                            }
                        }
                    }
                }
            } else {
                item {
                    GlassCard(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(18.dp), highlightAccent = ElectricBlue) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text("Awaiting Admin Dispatch", style = MaterialTheme.typography.titleSmall.copy(color = PremiumWhite, fontWeight = FontWeight.Bold))
                            Text(
                                "Your booking is live in ARU Admin. Once an engineer is assigned, live GPS tracking and call button will appear here automatically.",
                                style = MaterialTheme.typography.bodySmall.copy(color = MistText)
                            )
                        }
                    }
                }
            }

            if (booking.addressText.isNotBlank() || booking.problemNote.isNotBlank() || booking.issueImageUrls.isNotEmpty()) {
                item {
                    GlassCard(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(18.dp), highlightAccent = PurpleAccent) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text("Job Details & Uploaded Photos", style = MaterialTheme.typography.titleSmall.copy(color = PremiumWhite, fontWeight = FontWeight.Bold))
                            if (booking.addressText.isNotBlank()) {
                                Text("Address: ${booking.addressText}", style = MaterialTheme.typography.bodySmall.copy(color = MistText))
                            }
                            if (booking.problemNote.isNotBlank()) {
                                Text("Note: ${booking.problemNote}", style = MaterialTheme.typography.bodySmall.copy(color = MistText))
                            }
                            if (booking.issueImageUrls.isNotEmpty()) {
                                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    items(booking.issueImageUrls) { imgUrl ->
                                        AsyncImage(
                                            model = imgUrl,
                                            contentDescription = "Uploaded issue photo",
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier
                                                .size(64.dp)
                                                .clip(RoundedCornerShape(12.dp))
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Animated Vertical Timeline
            item {
                GlassCard(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(22.dp), highlightAccent = pColor) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        Text("Live Repair Timeline", style = MaterialTheme.typography.titleMedium.copy(color = PremiumWhite, fontWeight = FontWeight.Bold))
                        booking.milestones.forEachIndexed { idx, ms ->
                            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.Top) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Box(
                                        modifier = Modifier
                                            .size(26.dp)
                                            .clip(CircleShape)
                                            .background(
                                                when {
                                                    ms.isDone -> EmeraldSuccess
                                                    ms.isCurrent -> ElectricBlue
                                                    else -> Color(0xFFE2DDF5)
                                                }
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        if (ms.isDone) {
                                            Icon(Icons.Rounded.Check, contentDescription = null, tint = PureWhiteInk, modifier = Modifier.size(15.dp))
                                        } else if (ms.isCurrent) {
                                            PulsingStatusDot(color = PureWhiteInk, sizeDp = 8.dp)
                                        }
                                    }
                                    if (idx < booking.milestones.lastIndex) {
                                        Box(
                                            modifier = Modifier
                                                .width(2.dp)
                                                .height(34.dp)
                                                .background(if (ms.isDone) EmeraldSuccess.copy(alpha = 0.6f) else Color(0xFFE2DDF5))
                                        )
                                    }
                                }
                                Spacer(Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        Text(
                                            ms.title,
                                            style = MaterialTheme.typography.titleSmall.copy(
                                                color = if (ms.isCurrent) ElectricBlue else PremiumWhite,
                                                fontWeight = FontWeight.Bold
                                            )
                                        )
                                        Text(ms.timeText, style = MaterialTheme.typography.labelSmall.copy(color = SlateMuted))
                                    }
                                    Text(ms.subtitle, style = MaterialTheme.typography.bodySmall.copy(color = MistText))
                                }
                            }
                        }
                    }
                }
            }

            // Payment & Support Footer Card
            item {
                GlassCard(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(18.dp), highlightAccent = sColor) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.AutoMirrored.Rounded.ReceiptLong, contentDescription = null, tint = ElectricBlue)
                            Spacer(Modifier.width(10.dp))
                            Column {
                                Text("₹${booking.price} • ${booking.paymentLabel}", style = MaterialTheme.typography.titleSmall.copy(color = PremiumWhite, fontWeight = FontWeight.Bold))
                                Text("Scheduled: ${booking.scheduledLabel}", style = MaterialTheme.typography.labelSmall.copy(color = MistText))
                            }
                        }
                        Surface(
                            color = PurpleAccent.copy(alpha = 0.12f),
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, PurpleAccent.copy(alpha = 0.3f)),
                            modifier = Modifier.clickable(onClick = onOpenSupport)
                        ) {
                            Text(
                                "Need Help?",
                                style = MaterialTheme.typography.labelSmall.copy(color = PurpleAccent, fontWeight = FontWeight.Bold),
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
                            )
                        }
                    }
                }
            }
        }
    }

    if (showRejectDialog) {
        val isOther = selectedRejectCode == "OTHER"
        val canSubmit = !isOther || rejectRemarks.trim().isNotEmpty()
        AlertDialog(
            onDismissRequest = { showRejectDialog = false },
            title = {
                Text(
                    "Reject Estimate",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        "Please select a reason. The job will close as Estimate Rejected (no repair performed).",
                        style = MaterialTheme.typography.bodySmall.copy(color = MistText)
                    )
                    EstimateRejectionReasons.options.forEach { (code, label) ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { selectedRejectCode = code }
                                .padding(vertical = 2.dp)
                        ) {
                            RadioButton(
                                selected = selectedRejectCode == code,
                                onClick = { selectedRejectCode = code }
                            )
                            Text(label, style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                    if (isOther) {
                        OutlinedTextField(
                            value = rejectRemarks,
                            onValueChange = { rejectRemarks = it },
                            label = { Text("Enter reason (mandatory)") },
                            minLines = 2,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("reject_remarks_input")
                        )
                    }
                }
            },
            dismissButton = {
                TextButton(onClick = { showRejectDialog = false }) {
                    Text("Cancel")
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onRejectEstimate(booking.bookingId, selectedRejectCode, rejectRemarks.trim())
                        showRejectDialog = false
                    },
                    enabled = canSubmit,
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFDC2626)),
                    modifier = Modifier.testTag("confirm_reject_estimate_button")
                ) {
                    Text("Confirm Reject", color = PureWhiteInk, fontWeight = FontWeight.Bold)
                }
            }
        )
    }
}
