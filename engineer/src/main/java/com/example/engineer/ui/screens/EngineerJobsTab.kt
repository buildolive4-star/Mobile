package com.example.engineer.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Chat
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Directions
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.engineer.model.EngineerBooking
import com.example.engineer.model.EngineerUiState
import com.example.engineer.model.JobFilter
import com.example.engineer.ui.components.SectionHeading
import com.example.engineer.ui.components.StatusPill
import com.example.engineer.ui.theme.BorderSoft
import com.example.engineer.ui.theme.CanvasBg
import com.example.engineer.ui.theme.ElectricBlue
import com.example.engineer.ui.theme.EmeraldPrimary
import com.example.engineer.ui.theme.EngineerCard
import com.example.engineer.ui.theme.InkDark
import com.example.engineer.ui.theme.MistText
import com.example.engineer.ui.theme.PureWhite
import com.example.engineer.ui.theme.VibrantOrange

@Composable
fun EngineerJobsTab(
    state: EngineerUiState,
    onSelectFilter: (JobFilter) -> Unit,
    onOpenBooking: (String?) -> Unit,
    onRequestArrival: (String) -> Unit,
    onVerifyOtp: (bookingId: String, enteredOtp: String, expectedOtp: String) -> Unit = { _, _, _ -> }
) {
    val selected = state.selectedBookingId?.let { id ->
        state.bookings.firstOrNull { it.bookingId == id }
    }
    if (selected != null) {
        EngineerJobDetailScreen(
            job = selected,
            isBusy = state.isBusy,
            adminSupportPhone = state.storefront.supportPhone,
            adminWhatsapp = state.storefront.whatsappNumber,
            onBack = { onOpenBooking(null) },
            onRequestArrival = { onRequestArrival(selected.bookingId) },
            onVerifyOtp = { entered -> onVerifyOtp(selected.bookingId, entered, selected.arrivalOtp) }
        )
        return
    }

    val filtered = when (state.jobFilter) {
        JobFilter.ACTIVE -> state.bookings.filter { it.status == "PENDING" || it.status == "ACTIVE" }
        JobFilter.PENDING_USER -> state.bookings.filter { it.arrivalStatus == "PENDING_USER" }
        JobFilter.VERIFIED -> state.bookings.filter { it.arrivalStatus == "VERIFIED" }
        JobFilter.ALL -> state.bookings
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            SectionHeading(
                title = "Repair Jobs (${filtered.size})",
                subtitle = "Live orders from ARU User app"
            )
        }

        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                JobFilter.entries.forEach { filter ->
                    val isSelected = filter == state.jobFilter
                    FilterChip(
                        selected = isSelected,
                        onClick = { onSelectFilter(filter) },
                        label = {
                            Text(
                                text = filter.label,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                            )
                        },
                        shape = RoundedCornerShape(10.dp),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = InkDark,
                            selectedLabelColor = PureWhite
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = isSelected,
                            borderColor = BorderSoft,
                            selectedBorderColor = InkDark
                        ),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("job_filter_${filter.name.lowercase()}")
                    )
                }
            }
        }

        if (filtered.isEmpty()) {
            item {
                EngineerCard(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text("No jobs in this filter", style = MaterialTheme.typography.titleSmall)
                        Text("Dusra filter check karein ya naye booking ka wait karein.", style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        } else {
            items(filtered, key = { it.bookingId }) { job ->
                val accent = when (job.arrivalStatus) {
                    "VERIFIED" -> EmeraldPrimary
                    "PENDING_USER" -> VibrantOrange
                    else -> ElectricBlue
                }
                EngineerCard(
                    modifier = Modifier.fillMaxWidth(),
                    borderAccent = accent,
                    onClick = { onOpenBooking(job.bookingId) }
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.Top,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(job.serviceName, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text("${job.brandName} ${job.laptopName}", style = MaterialTheme.typography.bodySmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                            Spacer(Modifier.width(8.dp))
                            StatusPill(
                                label = when (job.arrivalStatus) {
                                    "VERIFIED" -> "Verified ✓"
                                    "PENDING_USER" -> "Awaiting User"
                                    else -> job.status
                                },
                                color = accent
                            )
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(Icons.Rounded.LocationOn, contentDescription = null, tint = MistText, modifier = Modifier.size(14.dp))
                            Text(
                                text = job.addressArea.ifBlank { "Doorstep" },
                                style = MaterialTheme.typography.labelSmall,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text("•", style = MaterialTheme.typography.labelSmall)
                            Text(
                                text = job.scheduledLabel,
                                style = MaterialTheme.typography.labelSmall.copy(color = InkDark, fontWeight = FontWeight.SemiBold)
                            )
                        }
                        if (job.problemNote.isNotBlank()) {
                            Text(
                                text = job.problemNote,
                                style = MaterialTheme.typography.bodySmall.copy(color = InkDark),
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "₹${(job.price - job.discount).coerceAtLeast(0)} (${job.paymentLabel})",
                                style = MaterialTheme.typography.labelLarge.copy(color = InkDark, fontWeight = FontWeight.Bold)
                            )
                            Text(
                                text = "View Details →",
                                style = MaterialTheme.typography.labelMedium.copy(color = InkDark, fontWeight = FontWeight.Bold)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun EngineerJobDetailScreen(
    job: EngineerBooking,
    isBusy: Boolean,
    adminSupportPhone: String,
    adminWhatsapp: String,
    onBack: () -> Unit,
    onRequestArrival: () -> Unit,
    onVerifyOtp: (String) -> Unit
) {
    BackHandler(onBack = onBack)
    val context = LocalContext.current
    val netAmount = (job.price - job.discount).coerceAtLeast(0)
    var otpInput by remember(job.bookingId) { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CanvasBg)
    ) {
        Surface(color = PureWhite, shadowElevation = 0.dp, border = BorderStroke(1.dp, BorderSoft)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("job_detail_back_button")) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = InkDark)
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text("Job Details", style = MaterialTheme.typography.titleMedium)
                    Text("#${job.bookingId.takeLast(8)}", style = MaterialTheme.typography.labelSmall)
                }
                StatusPill(
                    label = when (job.arrivalStatus) {
                        "VERIFIED" -> "Verified ✓"
                        "PENDING_USER" -> "Awaiting User"
                        else -> job.status
                    },
                    color = when (job.arrivalStatus) {
                        "VERIFIED" -> EmeraldPrimary
                        "PENDING_USER" -> VibrantOrange
                        else -> ElectricBlue
                    }
                )
            }
        }

        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                EngineerCard(modifier = Modifier.fillMaxWidth(), borderAccent = EmeraldPrimary) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(job.serviceName, style = MaterialTheme.typography.titleMedium)
                        Text("${job.brandName} ${job.laptopName}", style = MaterialTheme.typography.bodyMedium)
                        Text("Schedule: ${job.scheduledLabel}", style = MaterialTheme.typography.bodySmall)
                        Text(
                            text = "Payable: ₹$netAmount  •  ${job.paymentLabel}",
                            style = MaterialTheme.typography.labelLarge.copy(color = EmeraldPrimary, fontWeight = FontWeight.Bold)
                        )
                        Text("Status: ${job.statusLabel}", style = MaterialTheme.typography.labelSmall)
                    }
                }
            }

            item {
                EngineerCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Customer & Doorstep Address", style = MaterialTheme.typography.titleSmall)
                        Text(job.customerName.ifBlank { "ARU Customer" }, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold))
                        Text(
                            text = "Contact routed through ARU Admin Desk",
                            style = MaterialTheme.typography.labelSmall.copy(color = MistText)
                        )
                        Text(
                            text = job.addressText.ifBlank { job.addressArea },
                            style = MaterialTheme.typography.bodySmall.copy(color = InkDark)
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            if (adminSupportPhone.isNotBlank()) {
                                OutlinedButton(
                                    onClick = {
                                        val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:${adminSupportPhone.trim()}"))
                                        runCatching { context.startActivity(intent) }
                                    },
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.weight(1f).height(48.dp)
                                ) {
                                    Icon(Icons.Rounded.Call, contentDescription = "Call Admin", modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("Admin Call")
                                }
                            }
                            if (adminWhatsapp.isNotBlank()) {
                                OutlinedButton(
                                    onClick = {
                                        val digits = adminWhatsapp.filter(Char::isDigit)
                                        val waNumber = if (digits.length == 10) "91$digits" else digits
                                        val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://wa.me/$waNumber"))
                                        runCatching { context.startActivity(intent) }
                                    },
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.weight(1f).height(48.dp)
                                ) {
                                    Icon(Icons.AutoMirrored.Rounded.Chat, contentDescription = "WhatsApp Admin", modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("Admin WA")
                                }
                            }
                            if (job.destLat != 0.0 && job.destLng != 0.0) {
                                OutlinedButton(
                                    onClick = {
                                        val uri = Uri.parse("https://www.google.com/maps/dir/?api=1&destination=${job.destLat},${job.destLng}")
                                        runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, uri)) }
                                    },
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.weight(1f).height(48.dp)
                                ) {
                                    Icon(Icons.Rounded.Directions, contentDescription = "Open Map", modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("Map")
                                }
                            }
                        }
                    }
                }
            }

            if (job.selectedProblems.isNotEmpty() || job.problemNote.isNotBlank()) {
                item {
                    EngineerCard(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text("Reported Problem", style = MaterialTheme.typography.titleSmall)
                            if (job.selectedProblems.isNotEmpty()) {
                                Text(job.selectedProblems.joinToString(" • "), style = MaterialTheme.typography.labelMedium.copy(color = ElectricBlue))
                            }
                            if (job.problemNote.isNotBlank()) {
                                Text(job.problemNote, style = MaterialTheme.typography.bodySmall.copy(color = InkDark))
                            }
                        }
                    }
                }
            }

            if (job.issueImageUrls.isNotEmpty()) {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Customer Problem Photos", style = MaterialTheme.typography.titleSmall)
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            items(job.issueImageUrls) { url ->
                                AsyncImage(
                                    model = url,
                                    contentDescription = "Customer uploaded laptop issue photo",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .size(140.dp)
                                        .clip(RoundedCornerShape(16.dp))
                                        .background(Color(0xFFE2E8F0))
                                )
                            }
                        }
                    }
                }
            }
        }

        Surface(color = PureWhite, shadowElevation = 0.dp, border = BorderStroke(1.dp, BorderSoft)) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                when (job.arrivalStatus) {
                    "VERIFIED" -> {
                        Surface(
                            color = EmeraldPrimary.copy(alpha = 0.10f),
                            border = BorderStroke(1.dp, EmeraldPrimary.copy(alpha = 0.28f)),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = EmeraldPrimary)
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = "Arrival Verified by User • Admin Notified",
                                    style = MaterialTheme.typography.labelLarge.copy(color = EmeraldPrimary, fontWeight = FontWeight.Bold)
                                )
                            }
                        }
                    }
                    "PENDING_USER" -> {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            if (job.arrivalOtp.isNotBlank()) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    OutlinedTextField(
                                        value = otpInput,
                                        onValueChange = { raw -> otpInput = raw.filter(Char::isDigit).take(4) },
                                        label = { Text("4-Digit Customer OTP") },
                                        placeholder = { Text("e.g. 4821") },
                                        singleLine = true,
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                        shape = RoundedCornerShape(10.dp),
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("engineer_otp_input")
                                    )
                                    Button(
                                        onClick = { onVerifyOtp(otpInput) },
                                        enabled = !isBusy && otpInput.length == 4,
                                        shape = RoundedCornerShape(10.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = InkDark),
                                        modifier = Modifier
                                            .height(54.dp)
                                            .testTag("engineer_verify_otp_button")
                                    ) {
                                        Text("Verify", color = PureWhite, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                            Surface(
                                color = VibrantOrange.copy(alpha = 0.10f),
                                border = BorderStroke(1.dp, VibrantOrange.copy(alpha = 0.28f)),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = if (job.arrivalOtp.isNotBlank()) {
                                        "Ask customer for the 4-digit OTP shown in their ARU app, OR wait for them to tap Approve."
                                    } else {
                                        "Waiting for User to approve your arrival in ARU app..."
                                    },
                                    style = MaterialTheme.typography.labelSmall.copy(color = VibrantOrange, fontWeight = FontWeight.SemiBold),
                                    modifier = Modifier.padding(12.dp)
                                )
                            }
                        }
                    }
                    else -> {
                        Button(
                            onClick = onRequestArrival,
                            enabled = !isBusy && (job.status == "PENDING" || job.status == "ACTIVE"),
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = InkDark),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                                .testTag("detail_mark_arrived_button")
                        ) {
                            Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = PureWhite)
                            Spacer(Modifier.width(8.dp))
                            Text("I Have Arrived (Send User Approval)", color = PureWhite, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}
