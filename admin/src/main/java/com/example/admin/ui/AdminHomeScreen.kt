package com.example.admin.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Cancel
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Dashboard
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.LocalOffer
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material.icons.rounded.Navigation
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material.icons.rounded.SupportAgent
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.admin.R
import com.example.admin.model.AdminBooking
import com.example.admin.model.AdminSeed
import com.example.admin.model.AdminTab
import com.example.admin.model.AdminUiState
import com.example.admin.theme.AdminCard
import com.example.admin.theme.CoralAlert
import com.example.admin.theme.ElectricBlue
import com.example.admin.theme.EmeraldSuccess
import com.example.admin.theme.InkDark
import com.example.admin.theme.MistText
import com.example.admin.theme.PureWhite
import com.example.admin.theme.PurpleAccent
import com.example.admin.theme.SlateMuted
import com.example.admin.theme.VibrantOrange

@Composable
fun AdminHomeScreen(
    state: AdminUiState,
    onSelectTab: (AdminTab) -> Unit,
    onRefreshSync: () -> Unit,
    onOpenUserApp: () -> Unit,
    onFilterOrders: (String) -> Unit,
    onAssignTech: (String, String) -> Unit,
    onAdvanceOrder: (String) -> Unit,
    onCancelOrder: (String) -> Unit,
    onSelectTech: (String) -> Unit,
    onMoveTech: (String) -> Unit,
    onToggleTech: (String) -> Unit,
    onAdjustPrice: (String, Int) -> Unit,
    onToggleService: (String) -> Unit,
    onToggleOffer: (String) -> Unit,
    onReplyChat: (String) -> Unit,
    onResolveComplaint: (String) -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF7F8FC))
            .windowInsetsPadding(WindowInsets.statusBars)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Top Bar
            Surface(color = PureWhite, shadowElevation = 2.dp, modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Image(
                            painter = painterResource(R.drawable.ic_aur_logo),
                            contentDescription = "ARU Admin logo",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .border(1.5.dp, Color(0xFFFDE047), CircleShape)
                        )
                        Spacer(Modifier.width(10.dp))
                        Column {
                            Text("ARU Admin", style = MaterialTheme.typography.titleMedium)
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(7.dp)
                                        .clip(CircleShape)
                                        .background(if (state.isConnectedToUserApp) EmeraldSuccess else VibrantOrange)
                                )
                                Spacer(Modifier.width(5.dp))
                                Text(
                                    if (state.isConnectedToUserApp) "Synced Live with ARU User" else "Local Mode • Install ARU User",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        color = if (state.isConnectedToUserApp) EmeraldSuccess else VibrantOrange,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 10.sp
                                    ),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }

                    IconButton(onClick = onRefreshSync) {
                        Icon(Icons.Rounded.Refresh, contentDescription = "Refresh sync", tint = ElectricBlue)
                    }

                    Surface(
                        color = Color(0xFFEEF2FF),
                        shape = RoundedCornerShape(50),
                        border = BorderStroke(1.dp, ElectricBlue.copy(alpha = 0.25f)),
                        onClick = onOpenUserApp
                    ) {
                        Row(modifier = Modifier.padding(horizontal = 11.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.AutoMirrored.Rounded.OpenInNew, contentDescription = "Open ARU User app", tint = ElectricBlue, modifier = Modifier.size(14.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("ARU User", style = MaterialTheme.typography.labelSmall.copy(color = ElectricBlue, fontWeight = FontWeight.Bold))
                        }
                    }
                }
            }

            AnimatedContent(
                targetState = state.tab,
                transitionSpec = { fadeIn(tween(160)) togetherWith fadeOut(tween(120)) },
                label = "admin_tabs",
                modifier = Modifier.weight(1f)
            ) { tab ->
                when (tab) {
                    AdminTab.DASHBOARD -> DashboardTab(state, onSelectTab, onAdvanceOrder)
                    AdminTab.ORDERS -> OrdersTab(state, onFilterOrders, onAssignTech, onAdvanceOrder, onCancelOrder) { techId ->
                        onSelectTech(techId)
                        onSelectTab(AdminTab.MAP)
                    }
                    AdminTab.MAP -> MapTab(state, onSelectTech, onMoveTech, onAdvanceOrder)
                    AdminTab.CATALOG -> CatalogTab(state, onAdjustPrice, onToggleService, onToggleOffer, onReplyChat, onResolveComplaint)
                    AdminTab.TEAM -> TeamTab(state, onToggleTech) { techId ->
                        onSelectTech(techId)
                        onSelectTab(AdminTab.MAP)
                    }
                }
            }
        }

        // Frosted White 5-Tab Bottom Navigation Bar
        Surface(
            color = PureWhite.copy(alpha = 0.97f),
            shape = RoundedCornerShape(28.dp),
            shadowElevation = 10.dp,
            border = BorderStroke(1.dp, Color(0xFFE6E9F2)),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(horizontal = 14.dp, vertical = 10.dp)
                .windowInsetsPadding(WindowInsets.navigationBars)
                .fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 6.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                AdminTab.entries.forEach { tab ->
                    val selected = tab == state.tab
                    val icon = when (tab) {
                        AdminTab.DASHBOARD -> Icons.Rounded.Dashboard
                        AdminTab.ORDERS -> Icons.Rounded.ReceiptLong
                        AdminTab.MAP -> Icons.Rounded.Map
                        AdminTab.CATALOG -> Icons.Rounded.Storefront
                        AdminTab.TEAM -> Icons.Rounded.Groups
                    }
                    val badge = if (tab == AdminTab.ORDERS) state.pendingCount + state.unreadOrders else 0
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(52.dp)
                            .clip(RoundedCornerShape(20.dp))
                            .background(if (selected) Color(0xFFEEF2FF) else Color.Transparent)
                            .clickable { onSelectTab(tab) },
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Box {
                                Icon(icon, contentDescription = tab.label, tint = if (selected) ElectricBlue else SlateMuted, modifier = Modifier.size(21.dp))
                                if (badge > 0) {
                                    Box(
                                        modifier = Modifier
                                            .align(Alignment.TopEnd)
                                            .offset(x = 6.dp, y = (-3).dp)
                                            .size(16.dp)
                                            .clip(CircleShape)
                                            .background(CoralAlert),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(badge.coerceAtMost(9).toString(), style = MaterialTheme.typography.labelSmall.copy(color = PureWhite, fontSize = 9.sp, fontWeight = FontWeight.Bold))
                                    }
                                }
                            }
                            Spacer(Modifier.height(2.dp))
                            Text(tab.label, style = MaterialTheme.typography.labelSmall.copy(color = if (selected) ElectricBlue else SlateMuted, fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium, fontSize = 10.sp), maxLines = 1)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DashboardTab(state: AdminUiState, onSelectTab: (AdminTab) -> Unit, onAdvanceOrder: (String) -> Unit) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 104.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                KpiCard("Revenue Today", "₹${state.todayRevenue}", "Active + Completed", ElectricBlue, Modifier.weight(1f))
                KpiCard("Pending Orders", "${state.pendingCount}", "Tap to manage", VibrantOrange, Modifier.weight(1f)) { onSelectTab(AdminTab.ORDERS) }
            }
        }
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                KpiCard("Active Repairs", "${state.activeCount}", "Track live map", EmeraldSuccess, Modifier.weight(1f)) { onSelectTab(AdminTab.MAP) }
                KpiCard("Online Techs", "${state.onlineTechsCount}/${state.technicians.size}", "Available", PurpleAccent, Modifier.weight(1f)) { onSelectTab(AdminTab.TEAM) }
            }
        }
        item {
            AdminCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column {
                            Text("Weekly Revenue", style = MaterialTheme.typography.titleSmall)
                            Text("₹1,55,800 total • +18% vs last wk", style = MaterialTheme.typography.labelSmall.copy(color = EmeraldSuccess, fontWeight = FontWeight.SemiBold))
                        }
                        Surface(color = Color(0xFFEEF2FF), shape = RoundedCornerShape(50)) {
                            Text("Live", style = MaterialTheme.typography.labelSmall.copy(color = ElectricBlue, fontWeight = FontWeight.Bold), modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp))
                        }
                    }
                    val pts = AdminSeed.weeklyRevenue
                    val maxV = pts.maxOf { it.second } * 1.15f
                    Canvas(modifier = Modifier.fillMaxWidth().height(110.dp)) {
                        val gap = 14.dp.toPx()
                        val barW = (size.width - gap * (pts.size - 1)) / pts.size
                        pts.forEachIndexed { idx, (_, v) ->
                            val bh = size.height * (v / maxV).coerceIn(0.12f, 1f)
                            drawRoundRect(
                                color = if (idx == 5) ElectricBlue else Color(0xFFDCE7FF),
                                topLeft = Offset(idx * (barW + gap), size.height - bh),
                                size = Size(barW, bh),
                                cornerRadius = CornerRadius(10f, 10f)
                            )
                        }
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        pts.forEach { (d, _) -> Text(d, style = MaterialTheme.typography.labelSmall.copy(color = SlateMuted, fontSize = 10.sp)) }
                    }
                }
            }
        }
        item { Text("Live Order Queue", style = MaterialTheme.typography.titleMedium) }
        items(state.bookings.filter { it.status == "PENDING" || it.status == "ACTIVE" }.take(3), key = { it.bookingId }) { b ->
            AdminCard(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(18.dp)) {
                Row(modifier = Modifier.fillMaxWidth().padding(13.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("${b.bookingId} • ${b.status}", style = MaterialTheme.typography.labelSmall.copy(color = if (b.status == "PENDING") VibrantOrange else ElectricBlue, fontWeight = FontWeight.Bold))
                        Text(b.laptopName, style = MaterialTheme.typography.titleSmall)
                        Text("${b.serviceName} • ₹${b.price}", style = MaterialTheme.typography.labelSmall)
                    }
                    Surface(color = ElectricBlue, shape = RoundedCornerShape(12.dp), onClick = { onAdvanceOrder(b.bookingId) }) {
                        Row(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                            Text(if (b.status == "PENDING") "Accept" else "Next", style = MaterialTheme.typography.labelSmall.copy(color = PureWhite, fontWeight = FontWeight.Bold))
                            Spacer(Modifier.width(3.dp))
                            Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null, tint = PureWhite, modifier = Modifier.size(14.dp))
                        }
                    }
                }
            }
        }
        item {
            AdminCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Live Sync Activity", style = MaterialTheme.typography.titleSmall)
                    state.logs.take(5).forEach { log ->
                        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            Box(modifier = Modifier.size(7.dp).clip(CircleShape).background(if (log.isAlert) VibrantOrange else ElectricBlue))
                            Spacer(Modifier.width(8.dp))
                            Text(log.message, style = MaterialTheme.typography.bodySmall.copy(color = InkDark), modifier = Modifier.weight(1f), maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Spacer(Modifier.width(6.dp))
                            Text(log.time, style = MaterialTheme.typography.labelSmall.copy(color = SlateMuted, fontSize = 10.sp))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun OrdersTab(
    state: AdminUiState,
    onFilterOrders: (String) -> Unit,
    onAssignTech: (String, String) -> Unit,
    onAdvanceOrder: (String) -> Unit,
    onCancelOrder: (String) -> Unit,
    onLocateTech: (String) -> Unit
) {
    val filters = listOf("All", "Pending", "Active", "Completed", "Cancelled")
    val filtered = remember(state.bookings, state.orderFilter) {
        if (state.orderFilter == "All") state.bookings else state.bookings.filter { it.status.equals(state.orderFilter, ignoreCase = true) }
    }
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 104.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(filters) { f ->
                    val sel = f == state.orderFilter
                    Surface(
                        color = if (sel) ElectricBlue else PureWhite,
                        shape = RoundedCornerShape(50),
                        border = BorderStroke(1.dp, if (sel) ElectricBlue else Color(0xFFE2E8F0)),
                        onClick = { onFilterOrders(f) }
                    ) {
                        Text(f, style = MaterialTheme.typography.labelMedium.copy(color = if (sel) PureWhite else InkDark, fontWeight = if (sel) FontWeight.Bold else FontWeight.Medium), modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp))
                    }
                }
            }
        }
        items(filtered, key = { it.bookingId }) { b ->
            OrderCard(b, state, onAssignTech, onAdvanceOrder, onCancelOrder, onLocateTech)
        }
    }
}

@Composable
private fun OrderCard(
    b: AdminBooking,
    state: AdminUiState,
    onAssignTech: (String, String) -> Unit,
    onAdvanceOrder: (String) -> Unit,
    onCancelOrder: (String) -> Unit,
    onLocateTech: (String) -> Unit
) {
    var showAssign by remember { mutableStateOf(false) }
    val tech = state.technicians.find { it.id == b.technicianId }
    val color = when (b.status) {
        "PENDING" -> VibrantOrange
        "ACTIVE" -> ElectricBlue
        "COMPLETED" -> EmeraldSuccess
        else -> CoralAlert
    }
    AdminCard(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text(b.bookingId, style = MaterialTheme.typography.labelSmall.copy(color = MistText, fontWeight = FontWeight.Bold))
                Surface(color = color.copy(alpha = 0.14f), shape = RoundedCornerShape(50)) {
                    Text(b.status, style = MaterialTheme.typography.labelSmall.copy(color = color, fontWeight = FontWeight.Bold), modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp))
                }
            }
            Column {
                Text(b.laptopName, style = MaterialTheme.typography.titleMedium)
                Text("${b.serviceName} • ₹${b.price}", style = MaterialTheme.typography.bodySmall)
                Text("${b.addressArea} • Tech: ${tech?.name ?: "Unassigned"}", style = MaterialTheme.typography.labelSmall.copy(color = SlateMuted))
            }
            if (showAssign) {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(state.technicians, key = { it.id }) { t ->
                        val active = t.id == b.technicianId
                        Surface(
                            color = if (active) ElectricBlue else Color(0xFFF1F5F9),
                            shape = RoundedCornerShape(50),
                            onClick = { onAssignTech(b.bookingId, t.id); showAssign = false }
                        ) {
                            Text(t.name.substringBefore(" "), style = MaterialTheme.typography.labelSmall.copy(color = if (active) PureWhite else InkDark, fontWeight = FontWeight.SemiBold), modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp))
                        }
                    }
                }
            }
            if (b.status == "PENDING" || b.status == "ACTIVE") {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Surface(color = ElectricBlue, shape = RoundedCornerShape(12.dp), modifier = Modifier.weight(1f).height(40.dp), onClick = { onAdvanceOrder(b.bookingId) }) {
                        Row(horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = PureWhite, modifier = Modifier.size(15.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(if (b.status == "PENDING") "Accept" else "Advance", style = MaterialTheme.typography.labelSmall.copy(color = PureWhite, fontWeight = FontWeight.Bold))
                        }
                    }
                    Surface(color = Color(0xFFEEF2FF), shape = RoundedCornerShape(12.dp), modifier = Modifier.height(40.dp), onClick = { showAssign = !showAssign }) {
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 10.dp)) {
                            Text("Assign", style = MaterialTheme.typography.labelSmall.copy(color = ElectricBlue, fontWeight = FontWeight.Bold))
                        }
                    }
                    Surface(color = EmeraldSuccess.copy(alpha = 0.12f), shape = RoundedCornerShape(12.dp), modifier = Modifier.size(40.dp), onClick = { onLocateTech(b.technicianId) }) {
                        Box(contentAlignment = Alignment.Center) { Icon(Icons.Rounded.Map, contentDescription = "Open on map", tint = EmeraldSuccess, modifier = Modifier.size(18.dp)) }
                    }
                    Surface(color = CoralAlert.copy(alpha = 0.12f), shape = RoundedCornerShape(12.dp), modifier = Modifier.size(40.dp), onClick = { onCancelOrder(b.bookingId) }) {
                        Box(contentAlignment = Alignment.Center) { Icon(Icons.Rounded.Cancel, contentDescription = "Cancel", tint = CoralAlert, modifier = Modifier.size(18.dp)) }
                    }
                }
            }
        }
    }
}

@Composable
private fun MapTab(state: AdminUiState, onSelectTech: (String) -> Unit, onMoveTech: (String) -> Unit, onAdvanceOrder: (String) -> Unit) {
    val tech = state.technicians.find { it.id == state.selectedTechId } ?: state.technicians.first()
    val job = state.bookings.firstOrNull { it.technicianId == tech.id && (it.status == "ACTIVE" || it.status == "PENDING") }
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 104.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Column {
                Text("Live Dispatch Map", style = MaterialTheme.typography.titleMedium)
                Text("Move any engineer GPS stop — updates ARU User tracking live", style = MaterialTheme.typography.labelSmall)
            }
        }
        item { AdminDispatchMap(state.technicians, state.bookings, tech.id, onSelectTech, height = 330.dp) }
        item {
            AdminCard(modifier = Modifier.fillMaxWidth(), borderAccent = ElectricBlue) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Image(painterResource(R.drawable.img_laptop_tech_1797751494247), contentDescription = tech.name, contentScale = ContentScale.Crop, modifier = Modifier.size(48.dp).clip(RoundedCornerShape(14.dp)))
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(tech.name, style = MaterialTheme.typography.titleSmall)
                            Text(tech.areaName, style = MaterialTheme.typography.labelSmall.copy(color = ElectricBlue, fontWeight = FontWeight.SemiBold))
                            Text(tech.distanceText, style = MaterialTheme.typography.labelSmall)
                        }
                        Surface(color = Color(0xFFFEF3C7), shape = RoundedCornerShape(50)) {
                            Row(modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Rounded.Star, contentDescription = null, tint = Color(0xFFD97706), modifier = Modifier.size(13.dp))
                                Spacer(Modifier.width(2.dp))
                                Text("${tech.rating}", style = MaterialTheme.typography.labelSmall.copy(color = Color(0xFF92400E), fontWeight = FontWeight.Bold))
                            }
                        }
                    }
                    if (job != null) {
                        Surface(color = Color(0xFFF1F5F9), shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Text("Job ${job.bookingId}", style = MaterialTheme.typography.labelSmall.copy(color = ElectricBlue, fontWeight = FontWeight.Bold))
                                Text("${job.laptopName} • ${job.serviceName}", style = MaterialTheme.typography.bodySmall.copy(color = InkDark, fontWeight = FontWeight.SemiBold))
                                Text("Dest: ${job.addressArea} • ${job.etaText}", style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Surface(color = ElectricBlue, shape = RoundedCornerShape(14.dp), modifier = Modifier.weight(1f).height(46.dp), onClick = { onMoveTech(tech.id) }) {
                            Row(horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Rounded.Navigation, contentDescription = null, tint = PureWhite, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Move Next Stop →", style = MaterialTheme.typography.labelMedium.copy(color = PureWhite, fontWeight = FontWeight.Bold))
                            }
                        }
                        if (job != null) {
                            Surface(color = EmeraldSuccess, shape = RoundedCornerShape(14.dp), modifier = Modifier.height(46.dp), onClick = { onAdvanceOrder(job.bookingId) }) {
                                Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 14.dp)) {
                                    Text("Next Stage", style = MaterialTheme.typography.labelSmall.copy(color = PureWhite, fontWeight = FontWeight.Bold))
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
private fun CatalogTab(
    state: AdminUiState,
    onAdjustPrice: (String, Int) -> Unit,
    onToggleService: (String) -> Unit,
    onToggleOffer: (String) -> Unit,
    onReplyChat: (String) -> Unit,
    onResolveComplaint: (String) -> Unit
) {
    var replyText by remember { mutableStateOf("") }
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 104.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            AdminCard(modifier = Modifier.fillMaxWidth(), borderAccent = PurpleAccent) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.SupportAgent, contentDescription = null, tint = PurpleAccent)
                        Spacer(Modifier.width(8.dp))
                        Text("Live Reply to User Chat", style = MaterialTheme.typography.titleSmall)
                    }
                    state.chats.takeLast(2).forEach { msg ->
                        Text("${if (msg.isFromUser) "User" else "Support"}: ${msg.text}", style = MaterialTheme.typography.labelSmall.copy(color = if (msg.isFromUser) ElectricBlue else MistText), maxLines = 2, overflow = TextOverflow.Ellipsis)
                    }
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = replyText,
                            onValueChange = { replyText = it },
                            placeholder = { Text("Type live reply...") },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.weight(1f),
                            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = PurpleAccent, unfocusedBorderColor = Color(0xFFE2E8F0), focusedContainerColor = PureWhite, unfocusedContainerColor = PureWhite)
                        )
                        Surface(
                            color = PurpleAccent,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.size(48.dp),
                            onClick = { if (replyText.isNotBlank()) { onReplyChat(replyText); replyText = "" } }
                        ) {
                            Box(contentAlignment = Alignment.Center) { Icon(Icons.AutoMirrored.Rounded.Send, contentDescription = "Send", tint = PureWhite, modifier = Modifier.size(20.dp)) }
                        }
                    }
                }
            }
        }
        item {
            AdminCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Complaint Tickets", style = MaterialTheme.typography.titleSmall)
                    state.complaints.forEach { c ->
                        val resolved = c.status.contains("Resolved", ignoreCase = true)
                        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("${c.id} • ${c.subject}", style = MaterialTheme.typography.labelMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text(c.status, style = MaterialTheme.typography.labelSmall.copy(color = if (resolved) EmeraldSuccess else VibrantOrange))
                            }
                            if (!resolved) {
                                Surface(color = EmeraldSuccess.copy(alpha = 0.14f), shape = RoundedCornerShape(10.dp), onClick = { onResolveComplaint(c.id) }) {
                                    Text("Resolve", style = MaterialTheme.typography.labelSmall.copy(color = EmeraldSuccess, fontWeight = FontWeight.Bold), modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp))
                                }
                            }
                        }
                    }
                }
            }
        }
        item { Text("Live Service Pricing", style = MaterialTheme.typography.titleMedium) }
        items(state.services, key = { it.id }) { s ->
            AdminCard(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp)) {
                Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(s.name, style = MaterialTheme.typography.labelLarge.copy(color = if (s.enabled) InkDark else SlateMuted), maxLines = 1)
                        Text("₹${s.price} • ${if (s.enabled) "Live" else "Paused"}", style = MaterialTheme.typography.labelSmall.copy(color = if (s.enabled) ElectricBlue else SlateMuted))
                    }
                    Surface(color = Color(0xFFF1F5F9), shape = CircleShape, modifier = Modifier.size(34.dp), onClick = { onAdjustPrice(s.id, -100) }) {
                        Box(contentAlignment = Alignment.Center) { Icon(Icons.Rounded.Remove, contentDescription = "Decrease", tint = InkDark, modifier = Modifier.size(16.dp)) }
                    }
                    Spacer(Modifier.width(6.dp))
                    Surface(color = Color(0xFFEEF2FF), shape = CircleShape, modifier = Modifier.size(34.dp), onClick = { onAdjustPrice(s.id, 100) }) {
                        Box(contentAlignment = Alignment.Center) { Icon(Icons.Rounded.Add, contentDescription = "Increase", tint = ElectricBlue, modifier = Modifier.size(16.dp)) }
                    }
                    Spacer(Modifier.width(6.dp))
                    Switch(checked = s.enabled, onCheckedChange = { onToggleService(s.id) })
                }
            }
        }
        item { Text("Promo Offers Control", style = MaterialTheme.typography.titleMedium) }
        items(state.offers, key = { it.id }) { o ->
            AdminCard(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp)) {
                Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.LocalOffer, contentDescription = null, tint = if (o.enabled) VibrantOrange else SlateMuted, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("${o.code} • ${o.title}", style = MaterialTheme.typography.labelLarge, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text(if (o.enabled) "Active for Users" else "Paused", style = MaterialTheme.typography.labelSmall.copy(color = if (o.enabled) EmeraldSuccess else SlateMuted))
                    }
                    Switch(checked = o.enabled, onCheckedChange = { onToggleOffer(o.id) })
                }
            }
        }
    }
}

@Composable
private fun TeamTab(state: AdminUiState, onToggleTech: (String) -> Unit, onLocateTech: (String) -> Unit) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 104.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item { Text("Field Engineers (${state.onlineTechsCount} Online)", style = MaterialTheme.typography.titleMedium) }
        items(state.technicians, key = { it.id }) { tech ->
            val jobs = state.bookings.count { it.technicianId == tech.id && (it.status == "ACTIVE" || it.status == "PENDING") }
            AdminCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Image(painterResource(R.drawable.img_laptop_tech_1797751494247), contentDescription = tech.name, contentScale = ContentScale.Crop, modifier = Modifier.size(48.dp).clip(RoundedCornerShape(14.dp)))
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(tech.name, style = MaterialTheme.typography.titleSmall)
                            Text(tech.title, style = MaterialTheme.typography.labelSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text("${tech.completedRepairs} repairs • $jobs active", style = MaterialTheme.typography.labelSmall.copy(color = SlateMuted))
                        }
                        Switch(checked = tech.isAvailable, onCheckedChange = { onToggleTech(tech.id) })
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Surface(color = Color(0xFFFEF3C7), shape = RoundedCornerShape(50)) {
                            Text("★ ${tech.rating}", style = MaterialTheme.typography.labelSmall.copy(color = Color(0xFF92400E), fontWeight = FontWeight.Bold), modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp))
                        }
                        Surface(color = Color(0xFFEEF2FF), shape = RoundedCornerShape(10.dp), onClick = { onLocateTech(tech.id) }) {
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
    }
}

@Composable
private fun KpiCard(title: String, value: String, sub: String, accent: Color, modifier: Modifier = Modifier, onClick: (() -> Unit)? = null) {
    AdminCard(modifier = modifier, shape = RoundedCornerShape(18.dp), onClick = onClick) {
        Column(modifier = Modifier.padding(13.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text(title, style = MaterialTheme.typography.labelSmall)
            Text(value, style = MaterialTheme.typography.headlineSmall.copy(color = accent))
            Text(sub, style = MaterialTheme.typography.labelSmall.copy(color = SlateMuted, fontSize = 10.sp))
        }
    }
}
