package com.example.engineer.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.engineer.model.EngineerBooking
import com.example.engineer.model.EngineerUiState
import com.example.engineer.model.WorkflowStage
import com.example.engineer.ui.components.SectionHeading
import com.example.engineer.ui.components.StatusPill
import com.example.engineer.ui.theme.BorderSoft
import com.example.engineer.ui.theme.CoralAlert
import com.example.engineer.ui.theme.EngineerCard
import com.example.engineer.ui.theme.InkDark
import com.example.engineer.ui.theme.MistText
import com.example.engineer.ui.theme.PureWhite
import com.example.engineer.ui.theme.SoftChipBg
import com.example.engineer.ui.theme.UcBlack
import com.example.engineer.ui.theme.UcCharcoal
import com.example.engineer.ui.theme.UcGreen
import com.example.engineer.ui.theme.UcViolet
import com.example.engineer.ui.theme.VibrantOrange

@Composable
fun EngineerHomeTab(
    state: EngineerUiState,
    isGpsActive: Boolean,
    hasLocationPermission: Boolean,
    isGpsProviderEnabled: Boolean,
    lastCoords: Pair<Double, Double>?,
    onRequestPermission: () -> Unit,
    onOpenLocationSettings: () -> Unit,
    onSyncLocationNow: () -> Unit,
    onOpenJobs: () -> Unit,
    onOpenCalls: () -> Unit,
    onOpenBooking: (String) -> Unit,
    onAcceptAndStartJob: (String) -> Unit
) {
    val profile = state.profile
    val activeJobs = state.bookings.filter { it.status == "PENDING" || it.status == "ACTIVE" }
    val pendingUserCount = activeJobs.count {
        it.stageEnum == WorkflowStage.LOCATION_VERIFIED || it.stageEnum == WorkflowStage.ESTIMATE_GENERATED
    }
    val pausedCount = activeJobs.count {
        it.stageEnum == WorkflowStage.JOB_PAUSED || it.stageEnum == WorkflowStage.MATERIAL_AVAILABLE
    }
    val totalValue = activeJobs.sumOf { (it.price - it.discount).coerceAtLeast(0) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Urban Company Partner matte jet-black summary hero
        item {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = UcBlack,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "PARTNER HUB",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = PureWhite.copy(alpha = 0.65f),
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 1.2.sp,
                                    fontSize = 10.sp
                                )
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = profile?.displayName?.ifBlank { state.displayName } ?: state.displayName,
                                style = MaterialTheme.typography.headlineSmall.copy(color = PureWhite),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${profile?.specialty?.ifBlank { "Laptop Technician" } ?: "Laptop Technician"}  •  ${profile?.areaName?.ifBlank { "All Zones" } ?: "All Zones"}",
                                style = MaterialTheme.typography.bodySmall.copy(color = PureWhite.copy(alpha = 0.72f)),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        val gpsHealthy = isGpsActive && isGpsProviderEnabled
                        Surface(
                            color = if (gpsHealthy) UcGreen else VibrantOrange,
                            shape = RoundedCornerShape(6.dp),
                            border = BorderStroke(1.dp, PureWhite.copy(alpha = 0.14f))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(6.dp)
                                        .clip(CircleShape)
                                        .background(PureWhite)
                                )
                                Text(
                                    text = if (gpsHealthy) "GPS LIVE" else "GPS OFF",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        color = PureWhite,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 10.sp
                                    )
                                )
                            }
                        }
                    }

                    HorizontalDivider(thickness = 1.dp, color = PureWhite.copy(alpha = 0.12f))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        HeroMetric(label = "Pipeline Value", value = "₹$totalValue")
                        HeroMetric(label = "Open Jobs", value = "${activeJobs.size}")
                        HeroMetric(label = "Exp.", value = "${profile?.experienceYears ?: 1} Yrs")
                    }
                }
            }
        }

        // Always-On Live GPS Status Card (No manual off switch)
        item {
            val gpsHealthy = isGpsActive && isGpsProviderEnabled
            EngineerCard(
                modifier = Modifier.fillMaxWidth(),
                borderAccent = if (gpsHealthy) UcGreen else VibrantOrange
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
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(42.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(if (gpsHealthy) UcGreen.copy(alpha = 0.12f) else VibrantOrange.copy(alpha = 0.12f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    Icons.Rounded.MyLocation,
                                    contentDescription = "Live GPS status",
                                    tint = if (gpsHealthy) UcGreen else VibrantOrange,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Column {
                                Text(
                                    text = when {
                                        gpsHealthy -> "Live GPS • Always On"
                                        !hasLocationPermission -> "GPS Permission Required"
                                        else -> "Phone Location Is Off"
                                    },
                                    style = MaterialTheme.typography.titleSmall
                                )
                                Text(
                                    text = when {
                                        !hasLocationPermission -> "Allow location permission so Admin can track doorstep jobs"
                                        !isGpsProviderEnabled -> "Turn on device GPS in Android Location Settings"
                                        lastCoords != null -> "Admin live tracking: %.4f, %.4f".format(lastCoords.first, lastCoords.second)
                                        else -> "Acquiring live GPS coordinates..."
                                    },
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                        }
                        Surface(
                            color = (if (gpsHealthy) UcGreen else VibrantOrange).copy(alpha = 0.12f),
                            shape = RoundedCornerShape(8.dp),
                            border = BorderStroke(1.dp, (if (gpsHealthy) UcGreen else VibrantOrange).copy(alpha = 0.35f)),
                            modifier = Modifier.testTag("engineer_always_on_gps_badge")
                        ) {
                            Text(
                                text = if (gpsHealthy) "ACTIVE" else "NEEDED",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = if (gpsHealthy) UcGreen else VibrantOrange,
                                    fontWeight = FontWeight.Bold
                                ),
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                            )
                        }
                    }

                    when {
                        !hasLocationPermission -> {
                            Button(
                                onClick = onRequestPermission,
                                shape = RoundedCornerShape(10.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = UcBlack),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("engineer_allow_gps_button")
                            ) {
                                Icon(Icons.Rounded.MyLocation, contentDescription = null, tint = PureWhite, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Allow Always-On GPS", color = PureWhite, fontWeight = FontWeight.Bold)
                            }
                        }
                        !isGpsProviderEnabled -> {
                            Button(
                                onClick = onOpenLocationSettings,
                                shape = RoundedCornerShape(10.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = VibrantOrange),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("engineer_open_gps_settings_button")
                            ) {
                                Icon(Icons.Rounded.LocationOn, contentDescription = null, tint = PureWhite, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Turn On Device GPS", color = PureWhite, fontWeight = FontWeight.Bold)
                            }
                        }
                        else -> {
                            OutlinedButton(
                                onClick = onSyncLocationNow,
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, UcGreen),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("engineer_sync_gps_button")
                            ) {
                                Icon(Icons.Rounded.LocationOn, contentDescription = null, tint = UcGreen, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Sync GPS to Admin Now", color = UcGreen, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }

        // Sharp 3-column KPI grid
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                MetricTile("Open Jobs", activeJobs.size.toString(), UcBlack, Icons.AutoMirrored.Rounded.Assignment, Modifier.weight(1f), onOpenJobs)
                MetricTile("Awaiting User", pendingUserCount.toString(), VibrantOrange, Icons.Rounded.LocationOn, Modifier.weight(1f), onOpenJobs)
                MetricTile("Paused", pausedCount.toString(), UcViolet, Icons.Rounded.Verified, Modifier.weight(1f), onOpenJobs)
            }
        }

        // Incoming / Active WebRTC Call Banner
        if (state.activeCall != null) {
            val call = state.activeCall!!
            item {
                Surface(
                    color = CoralAlert,
                    shape = RoundedCornerShape(14.dp),
                    onClick = onOpenCalls,
                    modifier = Modifier.fillMaxWidth()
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
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(PureWhite.copy(alpha = 0.2f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Rounded.Call, contentDescription = null, tint = PureWhite, modifier = Modifier.size(20.dp))
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (call.status == "RINGING") "Incoming Call" else "Live Call Active",
                                style = MaterialTheme.typography.titleSmall.copy(color = PureWhite)
                            )
                            Text(
                                text = call.callerName,
                                style = MaterialTheme.typography.bodySmall.copy(color = PureWhite.copy(alpha = 0.86f))
                            )
                        }
                        Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null, tint = PureWhite)
                    }
                }
            }
        }

        item {
            Spacer(Modifier.height(2.dp))
            SectionHeading(
                title = "Assigned & Live Jobs",
                subtitle = "Doorstep requests synced with User & Admin"
            )
        }

        if (activeJobs.isEmpty()) {
            item {
                EngineerCard(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = UcGreen, modifier = Modifier.size(30.dp))
                        Text("You're all caught up", style = MaterialTheme.typography.titleSmall)
                        Text("New doorstep bookings appear here instantly.", style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        } else {
            items(activeJobs.take(5), key = { it.bookingId }) { job ->
                CompactHomeJobCard(
                    job = job,
                    onOpen = { onOpenBooking(job.bookingId) },
                    onAcceptAndStart = { onAcceptAndStartJob(job.bookingId) }
                )
            }
        }
    }
}

@Composable
private fun HeroMetric(label: String, value: String) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium.copy(
                color = PureWhite,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp
            )
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(
                color = PureWhite.copy(alpha = 0.62f),
                fontSize = 11.sp
            )
        )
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
    EngineerCard(modifier = modifier, onClick = onClick) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp, horizontal = 10.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(icon, contentDescription = label, tint = accent, modifier = Modifier.size(18.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge.copy(color = InkDark, fontWeight = FontWeight.Bold)
            )
            Text(text = label, style = MaterialTheme.typography.labelSmall.copy(color = MistText))
        }
    }
}

@Composable
private fun CompactHomeJobCard(
    job: EngineerBooking,
    onOpen: () -> Unit,
    onAcceptAndStart: () -> Unit
) {
    val stage = job.stageEnum
    val badgeColor = when (stage) {
        WorkflowStage.JOB_CLOSED, WorkflowStage.PAYMENT_RECEIVED,
        WorkflowStage.ESTIMATE_APPROVED, WorkflowStage.JOB_IN_PROGRESS,
        WorkflowStage.JOB_RESUMED, WorkflowStage.WORK_COMPLETED -> UcGreen
        WorkflowStage.JOB_PAUSED, WorkflowStage.ESTIMATE_GENERATED,
        WorkflowStage.LOCATION_VERIFIED -> VibrantOrange
        else -> UcViolet
    }
    EngineerCard(modifier = Modifier.fillMaxWidth(), onClick = onOpen) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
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
                }
                Spacer(Modifier.width(8.dp))
                StatusPill(
                    label = stage.label,
                    color = badgeColor
                )
            }

            HorizontalDivider(thickness = 1.dp, color = BorderSoft)

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = job.customerName.ifBlank { "Customer" },
                    style = MaterialTheme.typography.labelMedium.copy(color = MistText)
                )
                Text(
                    text = "₹${(job.price - job.discount).coerceAtLeast(0)}",
                    style = MaterialTheme.typography.titleSmall.copy(color = InkDark, fontWeight = FontWeight.Bold)
                )
            }

            if (stage == WorkflowStage.ASSIGNED) {
                Button(
                    onClick = onAcceptAndStart,
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = UcBlack),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("home_accept_start_${job.bookingId}")
                ) {
                    Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = PureWhite, modifier = Modifier.size(17.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Accept & Start Job", color = PureWhite, fontWeight = FontWeight.Bold)
                }
            } else {
                OutlinedButton(
                    onClick = onOpen,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, UcBlack),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("home_continue_${job.bookingId}")
                ) {
                    Text(
                        text = "Continue: ${stage.label} →",
                        color = UcBlack,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}
