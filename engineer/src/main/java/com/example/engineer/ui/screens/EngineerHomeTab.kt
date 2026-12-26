package com.example.engineer.ui.screens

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
import androidx.compose.material.icons.automirrored.rounded.Assignment
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.engineer.model.EngineerBooking
import com.example.engineer.model.EngineerUiState
import com.example.engineer.ui.components.SectionHeading
import com.example.engineer.ui.components.StatusPill
import com.example.engineer.ui.theme.CoralAlert
import com.example.engineer.ui.theme.ElectricBlue
import com.example.engineer.ui.theme.EmeraldPrimary
import com.example.engineer.ui.theme.EngineerCard
import com.example.engineer.ui.theme.InkDark
import com.example.engineer.ui.theme.MistText
import com.example.engineer.ui.theme.PureWhite
import com.example.engineer.ui.theme.TealAccent
import com.example.engineer.ui.theme.VibrantOrange

@Composable
fun EngineerHomeTab(
    state: EngineerUiState,
    isTripActive: Boolean,
    lastCoords: Pair<Double, Double>?,
    onToggleTrip: (Boolean) -> Unit,
    onSyncLocationNow: () -> Unit,
    onOpenJobs: () -> Unit,
    onOpenCalls: () -> Unit,
    onOpenBooking: (String) -> Unit,
    onRequestArrival: (String) -> Unit
) {
    val profile = state.profile
    val activeJobs = state.bookings.filter { it.status == "PENDING" || it.status == "ACTIVE" }
    val pendingUserCount = activeJobs.count { it.arrivalStatus == "PENDING_USER" }
    val verifiedCount = activeJobs.count { it.arrivalStatus == "VERIFIED" }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Surface(
                shape = RoundedCornerShape(22.dp),
                shadowElevation = 4.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Brush.horizontalGradient(listOf(EmeraldPrimary, TealAccent)))
                        .padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = profile?.displayName?.ifBlank { state.displayName } ?: state.displayName,
                                style = MaterialTheme.typography.titleLarge.copy(color = PureWhite, fontWeight = FontWeight.Bold),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = profile?.specialty?.ifBlank { "Laptop Repair Specialist" } ?: "Laptop Repair Specialist",
                                style = MaterialTheme.typography.bodySmall.copy(color = PureWhite.copy(alpha = 0.9f)),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Surface(
                            color = PureWhite.copy(alpha = 0.22f),
                            shape = RoundedCornerShape(50)
                        ) {
                            Text(
                                text = if (isTripActive) "LIVE GPS" else "APPROVED",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = PureWhite,
                                    fontWeight = FontWeight.Bold
                                ),
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                            )
                        }
                    }
                    Text(
                        text = "Area: ${profile?.areaName?.ifBlank { "All Service Zones" } ?: "All Service Zones"}  •  ${profile?.experienceYears ?: 1} Yrs Exp",
                        style = MaterialTheme.typography.labelSmall.copy(color = PureWhite.copy(alpha = 0.92f))
                    )
                }
            }
        }

        // Live Doorstep GPS Broadcast Card
        item {
            EngineerCard(
                modifier = Modifier.fillMaxWidth(),
                borderAccent = if (isTripActive) EmeraldPrimary else ElectricBlue
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .background((if (isTripActive) EmeraldPrimary else ElectricBlue).copy(alpha = 0.14f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    Icons.Rounded.MyLocation,
                                    contentDescription = "Live GPS status",
                                    tint = if (isTripActive) EmeraldPrimary else ElectricBlue,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                            Column {
                                Text(
                                    text = if (isTripActive) "Doorstep Trip LIVE" else "Start Doorstep Trip",
                                    style = MaterialTheme.typography.titleSmall
                                )
                                Text(
                                    text = if (isTripActive) {
                                        lastCoords?.let { "GPS: %.4f, %.4f".format(it.first, it.second) }
                                            ?: "Acquiring GPS location..."
                                    } else {
                                        "Live location Admin map par dikhegi"
                                    },
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                        }
                        Switch(
                            checked = isTripActive,
                            onCheckedChange = onToggleTrip,
                            colors = SwitchDefaults.colors(checkedTrackColor = EmeraldPrimary),
                            modifier = Modifier.testTag("engineer_trip_switch")
                        )
                    }

                    if (isTripActive) {
                        Button(
                            onClick = onSyncLocationNow,
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary.copy(alpha = 0.12f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("engineer_sync_gps_button")
                        ) {
                            Icon(Icons.Rounded.LocationOn, contentDescription = null, tint = EmeraldPrimary, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Update GPS to Admin Now", color = EmeraldPrimary, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // Quick Stats Row
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                MetricTile("Active", activeJobs.size.toString(), EmeraldPrimary, Icons.AutoMirrored.Rounded.Assignment, Modifier.weight(1f), onOpenJobs)
                MetricTile("Awaiting", pendingUserCount.toString(), VibrantOrange, Icons.Rounded.LocationOn, Modifier.weight(1f), onOpenJobs)
                MetricTile("Verified", verifiedCount.toString(), ElectricBlue, Icons.Rounded.Verified, Modifier.weight(1f), onOpenJobs)
            }
        }

        // Incoming / Active WebRTC Call Banner
        if (state.activeCall != null) {
            val call = state.activeCall!!
            item {
                EngineerCard(
                    modifier = Modifier.fillMaxWidth(),
                    borderAccent = CoralAlert,
                    onClick = onOpenCalls
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(CoralAlert.copy(alpha = 0.14f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Rounded.Call, contentDescription = null, tint = CoralAlert)
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (call.status == "RINGING") "Incoming Call" else "Active Call",
                                style = MaterialTheme.typography.titleSmall.copy(color = CoralAlert)
                            )
                            Text(call.callerName, style = MaterialTheme.typography.bodySmall)
                        }
                        StatusPill(label = call.status, color = CoralAlert)
                    }
                }
            }
        }

        item {
            SectionHeading(
                title = "Live Repair Queue",
                subtitle = "Doorstep jobs synced with User & Admin"
            )
        }

        if (activeJobs.isEmpty()) {
            item {
                EngineerCard(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = EmeraldPrimary, modifier = Modifier.size(30.dp))
                        Text("No pending jobs right now", style = MaterialTheme.typography.titleSmall)
                        Text("Naye bookings aate hi yahan real-time show honge.", style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        } else {
            items(activeJobs.take(5), key = { it.bookingId }) { job ->
                CompactHomeJobCard(
                    job = job,
                    onOpen = { onOpenBooking(job.bookingId) },
                    onRequestArrival = { onRequestArrival(job.bookingId) }
                )
            }
        }
    }
}

@Composable
private fun MetricTile(
    label: String,
    value: String,
    accent: Color,
    icon: ImageVector,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    EngineerCard(modifier = modifier, borderAccent = accent, onClick = onClick) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(icon, contentDescription = label, tint = accent, modifier = Modifier.size(20.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium.copy(color = InkDark, fontWeight = FontWeight.Bold)
            )
            Text(text = label, style = MaterialTheme.typography.labelSmall.copy(color = MistText))
        }
    }
}

@Composable
private fun CompactHomeJobCard(
    job: EngineerBooking,
    onOpen: () -> Unit,
    onRequestArrival: () -> Unit
) {
    EngineerCard(
        modifier = Modifier.fillMaxWidth(),
        borderAccent = when (job.arrivalStatus) {
            "VERIFIED" -> EmeraldPrimary
            "PENDING_USER" -> VibrantOrange
            else -> ElectricBlue
        },
        onClick = onOpen
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = job.serviceName,
                        style = MaterialTheme.typography.titleSmall,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${job.laptopName} • ${job.addressArea}",
                        style = MaterialTheme.typography.bodySmall,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${job.customerName.ifBlank { "Customer" }} • ₹${(job.price - job.discount).coerceAtLeast(0)}",
                        style = MaterialTheme.typography.labelSmall.copy(color = EmeraldPrimary, fontWeight = FontWeight.SemiBold)
                    )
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

            if (job.arrivalStatus == "NONE") {
                Button(
                    onClick = onRequestArrival,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("home_mark_arrived_${job.bookingId}")
                ) {
                    Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = PureWhite, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Mark Arrived (User Approval)", color = PureWhite, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
