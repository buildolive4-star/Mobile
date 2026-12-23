package com.example.admin.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.admin.model.AdminBooking
import com.example.admin.model.AdminCoAdminInvite
import com.example.admin.model.AdminExpertLocation
import com.example.admin.model.AdminMemberRecord
import com.example.admin.model.AdminTechnician
import com.example.admin.theme.ElectricBlue
import com.example.admin.theme.EmeraldSuccess
import com.example.admin.theme.MistText
import com.example.admin.theme.PureWhite
import com.example.admin.theme.PurpleAccent
import com.example.admin.theme.VibrantOrange

@Composable
fun AdminDispatchMap(
    technicians: List<AdminTechnician>,
    bookings: List<AdminBooking>,
    selectedTechId: String?,
    onSelectTech: (String) -> Unit,
    modifier: Modifier = Modifier,
    coAdminInvites: List<AdminCoAdminInvite> = emptyList(),
    coAdmins: List<AdminMemberRecord> = emptyList(),
    expertLocations: List<AdminExpertLocation> = emptyList(),
    showCoAdminAreas: Boolean = false,
    height: Dp = 320.dp
) {
    val activeBookings = remember(bookings) {
        bookings.filter { it.status == "ACTIVE" || it.status == "PENDING" }
    }

    val markers = remember(technicians, activeBookings, selectedTechId, coAdminInvites, coAdmins, expertLocations, showCoAdminAreas) {
        buildList {
            expertLocations.forEach { loc ->
                if (loc.lat != 0.0 || loc.lng != 0.0) {
                    add(
                        AdminLeafletMarker(
                            id = "exp_${loc.userId}",
                            lat = loc.lat,
                            lng = loc.lng,
                            title = "${loc.displayName} (${if (loc.isOnTrip) "ON TRIP" else "LIVE"})",
                            subtitle = buildString {
                                append(loc.areaName.ifBlank { "Live GPS" })
                                if (loc.activeBookingId.isNotBlank()) append(" • ${loc.activeBookingId}")
                            },
                            colorHex = if (loc.isOnTrip) "#EC4899" else "#7C3AED"
                        )
                    )
                }
            }
            if (showCoAdminAreas) {
                coAdminInvites.filter { it.active }.forEach { inv ->
                    add(
                        AdminLeafletMarker(
                            id = "inv_${inv.inviteHash}",
                            lat = inv.serviceLat,
                            lng = inv.serviceLng,
                            title = "Co-Admin Zone: ${inv.displayName}",
                            subtitle = "${inv.areaName.ifBlank { "Service Area" }} • ${inv.serviceRadiusKm.toInt()} km",
                            colorHex = "#7C3AED",
                            radiusMeters = inv.serviceRadiusKm * 1000.0
                        )
                    )
                }
                coAdmins.filter { it.active }.forEach { m ->
                    add(
                        AdminLeafletMarker(
                            id = "mem_${m.uid}",
                            lat = m.serviceLat,
                            lng = m.serviceLng,
                            title = "Co-Admin: ${m.displayName}",
                            subtitle = "${m.areaName.ifBlank { "Assigned Zone" }} • ${m.serviceRadiusKm.toInt()} km",
                            colorHex = "#9333EA",
                            radiusMeters = m.serviceRadiusKm * 1000.0
                        )
                    )
                }
            }
            activeBookings.forEach { b ->
                val lat = if (b.customerLat != 0.0) b.customerLat else b.destLat
                val lng = if (b.customerLng != 0.0) b.customerLng else b.destLng
                if (lat != 0.0 || lng != 0.0) {
                    add(
                        AdminLeafletMarker(
                            id = "job_${b.bookingId}",
                            lat = lat,
                            lng = lng,
                            title = "${b.bookingId} (${b.status})",
                            subtitle = "${b.laptopName} • ${b.addressArea}",
                            colorHex = if (b.status == "ACTIVE") "#10B981" else "#F97316"
                        )
                    )
                }
            }
            technicians.forEach { tech ->
                val hasActive = activeBookings.any { it.technicianId == tech.id && it.status == "ACTIVE" }
                val color = when {
                    !tech.isAvailable -> "#64748B"
                    hasActive -> "#2563EB"
                    else -> "#0EA5E9"
                }
                add(
                    AdminLeafletMarker(
                        id = tech.id,
                        lat = tech.lat,
                        lng = tech.lng,
                        title = tech.name,
                        subtitle = "${tech.areaName} • ${tech.distanceText}",
                        colorHex = color
                    )
                )
            }
        }
    }

    val routePoints = remember(technicians, activeBookings, selectedTechId) {
        val selTech = technicians.find { it.id == selectedTechId } ?: return@remember emptyList()
        val job = activeBookings.firstOrNull { it.technicianId == selTech.id } ?: return@remember emptyList()
        val jLat = if (job.customerLat != 0.0) job.customerLat else job.destLat
        val jLng = if (job.customerLng != 0.0) job.customerLng else job.destLng
        if (jLat == 0.0 && jLng == 0.0) emptyList()
        else listOf(selTech.lat to selTech.lng, jLat to jLng)
    }

    val centerLat = markers.firstOrNull()?.lat ?: 26.9124
    val centerLng = markers.firstOrNull()?.lng ?: 75.7873

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .height(height),
        shape = RoundedCornerShape(24.dp),
        color = Color(0xFFEEF2FF),
        border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
        shadowElevation = 2.dp
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            AdminLeafletMapView(
                markers = markers,
                routePoints = routePoints,
                centerLat = centerLat,
                centerLng = centerLng,
                zoom = if (showCoAdminAreas) 9 else 12,
                onMarkerClick = { clickedId ->
                    if (technicians.any { it.id == clickedId }) {
                        onSelectTech(clickedId)
                    } else if (clickedId.startsWith("job_")) {
                        val bookingId = clickedId.removePrefix("job_")
                        bookings.find { it.bookingId == bookingId }?.technicianId?.let {
                            if (it.isNotBlank()) onSelectTech(it)
                        }
                    }
                }
            )
            Surface(
                color = PureWhite.copy(alpha = 0.95f),
                shape = RoundedCornerShape(50),
                border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(10.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    MapDot(ElectricBlue, "Tech")
                    MapDot(EmeraldSuccess, "Active")
                    MapDot(VibrantOrange, "Pending")
                    if (expertLocations.isNotEmpty()) MapDot(Color(0xFFEC4899), "Expert")
                    if (showCoAdminAreas) MapDot(PurpleAccent, "Zones")
                }
            }
        }
    }
}

@Composable
private fun MapDot(color: Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(modifier = Modifier.size(7.dp).clip(CircleShape).background(color))
        Spacer(Modifier.width(3.dp))
        Text(
            label,
            style = MaterialTheme.typography.labelSmall.copy(
                color = MistText,
                fontSize = 9.sp,
                fontWeight = FontWeight.SemiBold
            )
        )
    }
}
