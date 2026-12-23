package com.example.ui.screens

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material.icons.rounded.WorkHistory
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.R
import com.example.model.BookingStatus
import com.example.ui.components.AruStickerMapper
import com.example.ui.components.FixoraSectionHeader
import com.example.ui.components.GlassCard
import com.example.ui.components.GlowingTagChip
import com.example.ui.components.PulsingStatusDot
import com.example.ui.components.tactileClickable
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.MistText
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.PremiumWhite
import com.example.ui.theme.PureWhiteInk
import com.example.ui.theme.PurpleAccent
import com.example.ui.theme.SoftPink
import com.example.ui.theme.VibrantOrange
import com.example.viewmodel.FixoraUiState

/**
 * Dedicated Expert Portal tab shown in the Bottom Navigation Bar (replacing Offers)
 * automatically once ARU Admin approves the signed-in user as an Expert.
 */
@SuppressLint("MissingPermission")
@Composable
fun ExpertPortalScreen(
    state: FixoraUiState,
    onOpenSupport: () -> Unit,
    onTrackBooking: (String) -> Unit,
    onOpenOffers: () -> Unit,
    onUpdateLiveLocation: (Double, Double, String, Boolean, String) -> Unit = { _, _, _, _, _ -> },
    onRequestArrivalApproval: (String) -> Unit = {}
) {
    val context = LocalContext.current
    val myApp = state.myExpertApp
    val liveJobs = state.bookings.filter {
        it.status == BookingStatus.ACTIVE || it.status == BookingStatus.PENDING
    }
    var isOnTrip by remember { mutableStateOf(false) }
    var lastCoords by remember { mutableStateOf<Pair<Double, Double>?>(null) }
    var hasLocPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) ==
                PackageManager.PERMISSION_GRANTED
        )
    }
    val locPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasLocPermission = granted
        if (granted) isOnTrip = true
    }

    DisposableEffect(isOnTrip, hasLocPermission) {
        val locManager = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager
        val listener = object : LocationListener {
            override fun onLocationChanged(location: Location) {
                lastCoords = location.latitude to location.longitude
                onUpdateLiveLocation(
                    location.latitude,
                    location.longitude,
                    myApp?.areaName?.ifBlank { state.selectedLocation }.orEmpty(),
                    true,
                    liveJobs.firstOrNull()?.bookingId.orEmpty()
                )
            }
        }
        if (isOnTrip && hasLocPermission && locManager != null) {
            runCatching {
                val seed = locManager.getLastKnownLocation(LocationManager.GPS_PROVIDER)
                    ?: locManager.getLastKnownLocation(LocationManager.NETWORK_PROVIDER)
                if (seed != null) {
                    lastCoords = seed.latitude to seed.longitude
                    onUpdateLiveLocation(
                        seed.latitude,
                        seed.longitude,
                        myApp?.areaName?.ifBlank { state.selectedLocation }.orEmpty(),
                        true,
                        liveJobs.firstOrNull()?.bookingId.orEmpty()
                    )
                }
                if (locManager.isProviderEnabled(LocationManager.GPS_PROVIDER)) {
                    locManager.requestLocationUpdates(LocationManager.GPS_PROVIDER, 6_000L, 10f, listener)
                }
                if (locManager.isProviderEnabled(LocationManager.NETWORK_PROVIDER)) {
                    locManager.requestLocationUpdates(LocationManager.NETWORK_PROVIDER, 8_000L, 15f, listener)
                }
            }
        }
        onDispose {
            if (locManager != null) {
                runCatching { locManager.removeUpdates(listener) }
            }
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("expert_portal_screen"),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 10.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            FixoraSectionHeader(
                eyebrow = "Verified Technician",
                title = "Expert Portal",
                actionLabel = "Offers",
                onAction = onOpenOffers
            )
        }

        // Welcome-themed glowing Hero Card with Expert Technician sticker
        item {
            Surface(
                shape = RoundedCornerShape(26.dp),
                shadowElevation = 12.dp,
                color = Color.Transparent,
                border = BorderStroke(1.5.dp, Color.White.copy(alpha = 0.65f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.linearGradient(
                                listOf(PurpleAccent, ElectricBlue, SoftPink)
                            )
                        )
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Surface(
                            color = Color.White.copy(alpha = 0.24f),
                            shape = RoundedCornerShape(50)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                PulsingStatusDot(color = Color(0xFF4ADE80), sizeDp = 8.dp)
                                Text(
                                    text = "APPROVED • LIVE",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        color = PureWhiteInk,
                                        fontWeight = FontWeight.Bold
                                    )
                                )
                            }
                        }
                        Text(
                            text = myApp?.displayName?.ifBlank { state.userName } ?: state.userName,
                            style = MaterialTheme.typography.headlineSmall.copy(
                                color = PureWhiteInk,
                                fontWeight = FontWeight.ExtraBold
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = myApp?.specialty?.ifBlank { "Laptop Repair Specialist" }
                                ?: "Laptop Repair Specialist",
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = Color.White.copy(alpha = 0.92f)
                            ),
                            maxLines = 2
                        )
                    }
                    Image(
                        painter = painterResource(R.drawable.sticker_expert_technician),
                        contentDescription = "Verified ARU expert",
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.size(96.dp)
                    )
                }
            }
        }

        // Key Expert Stats
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                ExpertStatCard(
                    title = "${myApp?.experienceYears ?: 1} Yrs",
                    label = "Experience",
                    color = PurpleAccent,
                    icon = Icons.Rounded.WorkHistory,
                    modifier = Modifier.weight(1f)
                )
                ExpertStatCard(
                    title = myApp?.areaName?.ifBlank { state.selectedLocation }?.ifBlank { "Active" } ?: "Active",
                    label = "Service Area",
                    color = ElectricBlue,
                    icon = Icons.Rounded.LocationOn,
                    modifier = Modifier.weight(1f)
                )
                ExpertStatCard(
                    title = "${liveJobs.size}",
                    label = "Live Jobs",
                    color = EmeraldSuccess,
                    icon = Icons.Rounded.Verified,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Active Doorstep Trip GPS Sharing & Safety Check-In Notice
        item {
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                highlightAccent = if (isOnTrip) EmeraldSuccess else PurpleAccent
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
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
                                    .size(42.dp)
                                    .clip(CircleShape)
                                    .background((if (isOnTrip) EmeraldSuccess else PurpleAccent).copy(alpha = 0.14f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    Icons.Rounded.MyLocation,
                                    contentDescription = "Live GPS trip toggle",
                                    tint = if (isOnTrip) EmeraldSuccess else PurpleAccent
                                )
                            }
                            Column {
                                Text(
                                    text = if (isOnTrip) "Doorstep Trip LIVE" else "Start Doorstep Trip",
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        color = PremiumWhite,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                )
                                Text(
                                    text = if (isOnTrip) {
                                        lastCoords?.let { "GPS: %.4f, %.4f".format(it.first, it.second) }
                                            ?: "Acquiring GPS fix..."
                                    } else {
                                        "Shares live GPS with Admin while active"
                                    },
                                    style = MaterialTheme.typography.labelSmall.copy(color = MistText)
                                )
                            }
                        }
                        Switch(
                            checked = isOnTrip,
                            onCheckedChange = { enable ->
                                if (enable) {
                                    if (hasLocPermission) {
                                        isOnTrip = true
                                    } else {
                                        locPermissionLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION)
                                    }
                                } else {
                                    isOnTrip = false
                                    val c = lastCoords ?: ((myApp?.lat ?: 26.9124) to (myApp?.lng ?: 75.7873))
                                    onUpdateLiveLocation(
                                        c.first,
                                        c.second,
                                        myApp?.areaName?.ifBlank { state.selectedLocation }.orEmpty(),
                                        false,
                                        ""
                                    )
                                }
                            },
                            modifier = Modifier.testTag("expert_live_gps_switch")
                        )
                    }
                    Surface(
                        color = ElectricBlue.copy(alpha = 0.08f),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "Safety check-in: Admin can see your trip GPS on the Live Map and ring you via a visible two-way WebRTC call (no hidden recording).",
                            style = MaterialTheme.typography.labelSmall.copy(color = MistText),
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
                        )
                    }
                }
            }
        }

        // WebRTC Live Call Readiness Card
        item {
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                highlightAccent = NeonCyan
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Image(
                        painter = painterResource(R.drawable.sticker_customer_support),
                        contentDescription = "WebRTC support calls",
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.size(62.dp)
                    )
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text(
                            text = if (state.activeCall != null) "Incoming / Active Call!" else "Ready for WebRTC Calls",
                            style = MaterialTheme.typography.titleSmall.copy(
                                color = PremiumWhite,
                                fontWeight = FontWeight.Bold
                            )
                        )
                        Text(
                            text = if (state.activeCall != null) {
                                "Caller: ${state.activeCall.callerName}"
                            } else {
                                "Users & Admin can ring you visibly via WebRTC."
                            },
                            style = MaterialTheme.typography.bodySmall.copy(color = MistText)
                        )
                    }
                    Surface(
                        color = if (state.activeCall != null) EmeraldSuccess else ElectricBlue,
                        shape = CircleShape,
                        modifier = Modifier
                            .size(48.dp)
                            .tactileClickable(scaleDown = 0.92f, onClick = onOpenSupport)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Rounded.Call, contentDescription = "Open support", tint = PureWhiteInk, modifier = Modifier.size(20.dp))
                        }
                    }
                }
            }
        }

        // Profile Details Summary
        if (!myApp?.bio.isNullOrBlank() || !myApp?.phone.isNullOrBlank()) {
            item {
                GlassCard(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(20.dp), highlightAccent = PurpleAccent) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            "Public Expert Card",
                            style = MaterialTheme.typography.titleSmall.copy(color = PremiumWhite, fontWeight = FontWeight.Bold)
                        )
                        if (!myApp?.phone.isNullOrBlank()) {
                            Text("Contact: ${myApp?.phone}", style = MaterialTheme.typography.bodySmall.copy(color = MistText))
                        }
                        if (!myApp?.bio.isNullOrBlank()) {
                            Text(myApp?.bio.orEmpty(), style = MaterialTheme.typography.bodySmall.copy(color = PremiumWhite))
                        }
                    }
                }
            }
        }

        // Active Repairs / Jobs Section
        item {
            FixoraSectionHeader(
                eyebrow = "Queue",
                title = "Active Repairs (${liveJobs.size})"
            )
        }

        if (liveJobs.isEmpty()) {
            item {
                GlassCard(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(22.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Image(
                            painter = painterResource(R.drawable.sticker_doorstep_repair),
                            contentDescription = "Doorstep repair",
                            contentScale = ContentScale.Fit,
                            modifier = Modifier.size(64.dp)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                "No active repair jobs right now",
                                style = MaterialTheme.typography.titleSmall.copy(color = PremiumWhite, fontWeight = FontWeight.Bold)
                            )
                            Text(
                                "Approved bookings assigned to you will appear here live.",
                                style = MaterialTheme.typography.bodySmall.copy(color = MistText)
                            )
                        }
                    }
                }
            }
        } else {
            items(liveJobs, key = { it.bookingId }) { job ->
                GlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    highlightAccent = if (job.status == BookingStatus.ACTIVE) ElectricBlue else VibrantOrange,
                    onClick = { onTrackBooking(job.bookingId) }
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Image(
                                painter = painterResource(AruStickerMapper.forServiceKind(job.serviceKind)),
                                contentDescription = job.serviceName,
                                contentScale = ContentScale.Fit,
                                modifier = Modifier.size(54.dp)
                            )
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(job.serviceName, style = MaterialTheme.typography.titleSmall.copy(color = PremiumWhite, fontWeight = FontWeight.Bold), maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text("${job.laptopName} • ${job.addressArea.ifBlank { "Doorstep" }}", style = MaterialTheme.typography.labelSmall.copy(color = MistText), maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text(job.scheduledLabel, style = MaterialTheme.typography.labelSmall.copy(color = PurpleAccent, fontWeight = FontWeight.SemiBold))
                            }
                            GlowingTagChip(
                                label = job.status.label,
                                accent = if (job.status == BookingStatus.ACTIVE) ElectricBlue else VibrantOrange
                            )
                        }
                        when (job.arrivalStatus) {
                            "VERIFIED" -> GlowingTagChip(label = "Arrival Verified by User ✓", accent = EmeraldSuccess)
                            "PENDING_USER" -> GlowingTagChip(label = "Waiting for User Approval...", accent = VibrantOrange)
                            else -> {
                                Surface(
                                    color = EmeraldSuccess,
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(48.dp)
                                        .testTag("mark_arrived_${job.bookingId}")
                                        .clickable { onRequestArrivalApproval(job.bookingId) }
                                ) {
                                    Row(
                                        horizontalArrangement = Arrangement.Center,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = PureWhiteInk, modifier = Modifier.size(18.dp))
                                        Spacer(Modifier.width(6.dp))
                                        Text(
                                            text = "I Have Arrived (Ask User Approval)",
                                            style = MaterialTheme.typography.labelMedium.copy(color = PureWhiteInk, fontWeight = FontWeight.Bold)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Shortcut to User Offers (moved out of bottom nav into Profile & Portal)
        item {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("expert_portal_offers_shortcut")
                    .tactileClickable(scaleDown = 0.96f, onClick = onOpenOffers),
                shape = RoundedCornerShape(20.dp),
                color = Color.Transparent,
                shadowElevation = 6.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Brush.horizontalGradient(listOf(VibrantOrange, SoftPink)))
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Image(
                            painter = painterResource(R.drawable.sticker_warranty_protected),
                            contentDescription = "Offers and Care+",
                            contentScale = ContentScale.Fit,
                            modifier = Modifier.size(44.dp)
                        )
                        Column {
                            Text("Offers & Care+ Deals", style = MaterialTheme.typography.titleSmall.copy(color = PureWhiteInk, fontWeight = FontWeight.Bold))
                            Text("Moved to Profile • Tap to view", style = MaterialTheme.typography.labelSmall.copy(color = Color.White.copy(alpha = 0.90f)))
                        }
                    }
                    Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null, tint = PureWhiteInk)
                }
            }
        }
    }
}

@Composable
private fun ExpertStatCard(
    title: String,
    label: String,
    color: Color,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    modifier: Modifier = Modifier
) {
    GlassCard(modifier = modifier, shape = RoundedCornerShape(18.dp), highlightAccent = color) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(icon, contentDescription = label, tint = color, modifier = Modifier.size(20.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.labelLarge.copy(color = PremiumWhite, fontWeight = FontWeight.Bold),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(label, style = MaterialTheme.typography.labelSmall.copy(color = MistText), maxLines = 1)
        }
    }
}
