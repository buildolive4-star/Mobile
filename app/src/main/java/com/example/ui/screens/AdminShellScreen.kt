package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Assignment
import androidx.compose.material.icons.rounded.Cancel
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Dashboard
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material.icons.rounded.PersonOutline
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material3.Icon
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
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.AdminTab
import com.example.model.BookingStatus
import com.example.model.FixoraSeedData
import com.example.model.LaptopBooking
import com.example.ui.components.GlassCard
import com.example.ui.components.PulsingStatusDot
import com.example.ui.components.tactileClickable
import com.example.ui.theme.CoralAlert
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
fun AdminShellScreen(
    state: FixoraUiState,
    onSelectTab: (AdminTab) -> Unit,
    onSwitchToUser: () -> Unit,
    onFilterOrders: (String) -> Unit,
    onAssignTech: (String, String) -> Unit,
    onAdvanceOrder: (String) -> Unit,
    onCancelOrder: (String) -> Unit,
    onOpenOrderOnMap: (String) -> Unit,
    onSelectMapTech: (String) -> Unit,
    onMoveTechNextStop: (String) -> Unit,
    onToggleTechAvailability: (String) -> Unit,
    onAdjustServicePrice: (String, Int) -> Unit,
    onToggleServiceEnabled: (String) -> Unit,
    onToggleOfferEnabled: (String) -> Unit,
    onReplyChat: (String) -> Unit,
    onResolveComplaint: (String) -> Unit
) {
    BackHandler {
        if (state.adminTab != AdminTab.DASHBOARD) onSelectTab(AdminTab.DASHBOARD)
        else onSwitchToUser()
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Crisp Admin Header with 1-tap User App switch
            Surface(
                color = Color.White,
                shadowElevation = 2.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Image(
                            painter = painterResource(R.drawable.ic_aur_logo),
                            contentDescription = "ARU logo",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .border(1.5.dp, Color(0xFFFDE047), CircleShape)
                        )
                        Spacer(Modifier.width(10.dp))
                        Column {
                            Text(
                                "ARU Admin",
                                style = MaterialTheme.typography.titleMedium.copy(color = PremiumWhite, fontWeight = FontWeight.Bold)
                            )
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                PulsingStatusDot(color = EmeraldSuccess, sizeDp = 7.dp)
                                Spacer(Modifier.width(5.dp))
                                Text(
                                    "Live synced with User App",
                                    style = MaterialTheme.typography.labelSmall.copy(color = EmeraldSuccess, fontWeight = FontWeight.SemiBold)
                                )
                            }
                        }
                    }

                    Surface(
                        color = Color(0xFFEEF2FF),
                        shape = RoundedCornerShape(50),
                        border = BorderStroke(1.dp, ElectricBlue.copy(alpha = 0.25f)),
                        modifier = Modifier
                            .height(40.dp)
                            .testTag("admin_switch_to_user_button")
                            .tactileClickable(scaleDown = 0.94f, strongHaptic = true, onClick = onSwitchToUser)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Rounded.PersonOutline, contentDescription = "Switch to User App", tint = ElectricBlue, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(5.dp))
                            Text(
                                "User App",
                                style = MaterialTheme.typography.labelSmall.copy(color = ElectricBlue, fontWeight = FontWeight.Bold)
                            )
                        }
                    }
                }
            }

            // Tab Content
            AnimatedContent(
                targetState = state.adminTab,
                transitionSpec = { fadeIn(tween(160)) togetherWith fadeOut(tween(120)) },
                label = "admin_tab_switch",
                modifier = Modifier.weight(1f)
            ) { tab ->
                when (tab) {
                    AdminTab.DASHBOARD -> AdminDashboardTab(
                        state = state,
                        onOpenOrders = { onSelectTab(AdminTab.ORDERS) },
                        onOpenMap = { onSelectTab(AdminTab.MAP) },
                        onOpenCatalog = { onSelectTab(AdminTab.CATALOG) },
                        onAdvanceOrder = onAdvanceOrder,
                        onSwitchToUser = onSwitchToUser
                    )

                    AdminTab.ORDERS -> AdminOrdersTab(
                        state = state,
                        onFilterOrders = onFilterOrders,
                        onAssignTech = onAssignTech,
                        onAdvanceOrder = onAdvanceOrder,
                        onCancelOrder = onCancelOrder,
                        onOpenOrderOnMap = onOpenOrderOnMap
                    )

                    AdminTab.MAP -> AdminMapTab(
                        state = state,
                        onSelectMapTech = onSelectMapTech,
                        onMoveTechNextStop = onMoveTechNextStop,
                        onAdvanceOrder = onAdvanceOrder
                    )

                    AdminTab.CATALOG -> AdminCatalogTab(
                        state = state,
                        onAdjustServicePrice = onAdjustServicePrice,
                        onToggleServiceEnabled = onToggleServiceEnabled,
                        onToggleOfferEnabled = onToggleOfferEnabled,
                        onReplyChat = onReplyChat,
                        onResolveComplaint = onResolveComplaint
                    )

                    AdminTab.TEAM -> AdminTeamTab(
                        state = state,
                        onToggleTechAvailability = onToggleTechAvailability,
                        onOpenMapForTech = { techId ->
                            onSelectMapTech(techId)
                            onSelectTab(AdminTab.MAP)
                        },
                        onSwitchToUser = onSwitchToUser
                    )
                }
            }
        }

        // Calm Frosted White 5-Tab Admin Bottom Bar
        AdminBottomNav(
            selectedTab = state.adminTab,
            unreadOrders = state.adminUnreadOrders + state.pendingOrdersCount,
            onSelectTab = onSelectTab,
            modifier = Modifier.align(Alignment.BottomCenter)
        )
    }
}

@Composable
private fun AdminDashboardTab(
    state: FixoraUiState,
    onOpenOrders: () -> Unit,
    onOpenMap: () -> Unit,
    onOpenCatalog: () -> Unit,
    onAdvanceOrder: (String) -> Unit,
    onSwitchToUser: () -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 104.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // 2x2 Crisp KPI Cards
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                AdminKpiCard("Revenue Today", "₹${state.todayRevenue}", "Active + Paid", ElectricBlue, Modifier.weight(1f))
                AdminKpiCard("Pending Orders", "${state.pendingOrdersCount}", "Tap to assign", VibrantOrange, Modifier.weight(1f), onOpenOrders)
            }
        }
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                AdminKpiCard("Active Repairs", "${state.activeOrdersCount}", "Live on map", EmeraldSuccess, Modifier.weight(1f), onOpenMap)
                AdminKpiCard("Online Techs", "${state.onlineTechsCount}/${state.technicians.size}", "Ready now", PurpleAccent, Modifier.weight(1f))
            }
        }

        // Weekly Revenue Bar Chart
        item {
            GlassCard(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(20.dp)) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column {
                            Text("Weekly Revenue", style = MaterialTheme.typography.titleSmall.copy(color = PremiumWhite, fontWeight = FontWeight.Bold))
                            Text("Total ₹1,55,800 • +18% vs last wk", style = MaterialTheme.typography.labelSmall.copy(color = EmeraldSuccess, fontWeight = FontWeight.SemiBold))
                        }
                        Surface(color = Color(0xFFEEF2FF), shape = RoundedCornerShape(50)) {
                            Text("Live", style = MaterialTheme.typography.labelSmall.copy(color = ElectricBlue, fontWeight = FontWeight.Bold), modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp))
                        }
                    }

                    val points = FixoraSeedData.weeklyRevenuePoints
                    val maxVal = (points.maxOf { it.second } * 1.15f)
                    Canvas(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(110.dp)
                    ) {
                        val gap = 14.dp.toPx()
                        val barW = (size.width - gap * (points.size - 1)) / points.size
                        points.forEachIndexed { idx, (_, value) ->
                            val frac = (value / maxVal).coerceIn(0.12f, 1f)
                            val bh = size.height * frac
                            val x = idx * (barW + gap)
                            val y = size.height - bh
                            val isPeak = idx == 5
                            drawRoundRect(
                                color = if (isPeak) ElectricBlue else Color(0xFFDCE7FF),
                                topLeft = Offset(x, y),
                                size = Size(barW, bh),
                                cornerRadius = CornerRadius(10f, 10f)
                            )
                        }
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        points.forEach { (day, _) ->
                            Text(day, style = MaterialTheme.typography.labelSmall.copy(color = SlateMuted, fontSize = 10.sp))
                        }
                    }
                }
            }
        }

        // Quick Dispatch Action Row
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                QuickAdminPill("Manage Orders", Icons.Rounded.Assignment, ElectricBlue, Modifier.weight(1f), onOpenOrders)
                QuickAdminPill("Live Map", Icons.Rounded.Map, EmeraldSuccess, Modifier.weight(1f), onOpenMap)
                QuickAdminPill("Prices/Chat", Icons.Rounded.Storefront, PurpleAccent, Modifier.weight(1f), onOpenCatalog)
            }
        }

        // Recent Pending/Active Orders Quick Queue
        item {
            Text("Live Order Queue", style = MaterialTheme.typography.titleMedium.copy(color = PremiumWhite, fontWeight = FontWeight.Bold))
        }
        items(state.bookings.filter { it.status == BookingStatus.PENDING || it.status == BookingStatus.ACTIVE }.take(3), key = { it.bookingId }) { booking ->
            GlassCard(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(18.dp)) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(13.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("${booking.bookingId} • ${booking.status.label}", style = MaterialTheme.typography.labelSmall.copy(color = if (booking.status == BookingStatus.PENDING) VibrantOrange else ElectricBlue, fontWeight = FontWeight.Bold))
                        Text(booking.laptopName, style = MaterialTheme.typography.titleSmall.copy(color = PremiumWhite, fontWeight = FontWeight.Bold))
                        Text("${booking.serviceName} • ₹${booking.price}", style = MaterialTheme.typography.labelSmall.copy(color = MistText))
                    }
                    Surface(
                        color = ElectricBlue,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .height(40.dp)
                            .tactileClickable(scaleDown = 0.94f) { onAdvanceOrder(booking.bookingId) }
                    ) {
                        Row(modifier = Modifier.padding(horizontal = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                            Text(if (booking.status == BookingStatus.PENDING) "Accept" else "Next", style = MaterialTheme.typography.labelSmall.copy(color = PureWhiteInk, fontWeight = FontWeight.Bold))
                            Spacer(Modifier.width(3.dp))
                            Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null, tint = PureWhiteInk, modifier = Modifier.size(14.dp))
                        }
                    }
                }
            }
        }

        // Live Sync Activity Feed
        item {
            GlassCard(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(20.dp)) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Live Sync Activity", style = MaterialTheme.typography.titleSmall.copy(color = PremiumWhite, fontWeight = FontWeight.Bold))
                    state.activityLogs.take(5).forEach { log ->
                        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(7.dp)
                                    .clip(CircleShape)
                                    .background(if (log.isAlert) VibrantOrange else ElectricBlue)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(log.message, style = MaterialTheme.typography.bodySmall.copy(color = PremiumWhite), modifier = Modifier.weight(1f), maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Spacer(Modifier.width(6.dp))
                            Text(log.time, style = MaterialTheme.typography.labelSmall.copy(color = SlateMuted, fontSize = 10.sp))
                        }
                    }
                }
            }
        }

        // Switch Back Shortcut
        item {
            Surface(
                color = ElectricBlue,
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .tactileClickable(scaleDown = 0.96f, strongHaptic = true, onClick = onSwitchToUser)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Brush.horizontalGradient(listOf(ElectricBlue, PurpleAccent))),
                    contentAlignment = Alignment.Center
                ) {
                    Text("Test Live in User App →", style = MaterialTheme.typography.titleSmall.copy(color = PureWhiteInk, fontWeight = FontWeight.Bold))
                }
            }
        }
    }
}

@Composable
private fun AdminOrdersTab(
    state: FixoraUiState,
    onFilterOrders: (String) -> Unit,
    onAssignTech: (String, String) -> Unit,
    onAdvanceOrder: (String) -> Unit,
    onCancelOrder: (String) -> Unit,
    onOpenOrderOnMap: (String) -> Unit
) {
    val filters = listOf("All", "Pending", "Active", "Completed", "Cancelled")
    val filtered = remember(state.bookings, state.selectedAdminOrderFilter) {
        when (state.selectedAdminOrderFilter) {
            "Pending" -> state.bookings.filter { it.status == BookingStatus.PENDING }
            "Active" -> state.bookings.filter { it.status == BookingStatus.ACTIVE }
            "Completed" -> state.bookings.filter { it.status == BookingStatus.COMPLETED }
            "Cancelled" -> state.bookings.filter { it.status == BookingStatus.CANCELLED }
            else -> state.bookings
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 104.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(filters) { filter ->
                    val selected = filter == state.selectedAdminOrderFilter
                    Surface(
                        color = if (selected) ElectricBlue else Color.White,
                        shape = RoundedCornerShape(50),
                        border = BorderStroke(1.dp, if (selected) ElectricBlue else Color(0xFFE2E8F0)),
                        modifier = Modifier
                            .testTag("admin_order_filter_$filter")
                            .tactileClickable(scaleDown = 0.94f) { onFilterOrders(filter) }
                    ) {
                        Text(
                            text = filter,
                            style = MaterialTheme.typography.labelMedium.copy(
                                color = if (selected) PureWhiteInk else PremiumWhite,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                            ),
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp)
                        )
                    }
                }
            }
        }

        items(filtered, key = { it.bookingId }) { booking ->
            AdminOrderCard(
                booking = booking,
                state = state,
                onAssignTech = { techId -> onAssignTech(booking.bookingId, techId) },
                onAdvance = { onAdvanceOrder(booking.bookingId) },
                onCancel = { onCancelOrder(booking.bookingId) },
                onOpenMap = { onOpenOrderOnMap(booking.bookingId) }
            )
        }
    }
}

@Composable
private fun AdminOrderCard(
    booking: LaptopBooking,
    state: FixoraUiState,
    onAssignTech: (String) -> Unit,
    onAdvance: () -> Unit,
    onCancel: () -> Unit,
    onOpenMap: () -> Unit
) {
    var showAssign by remember { mutableStateOf(false) }
    val tech = state.technicians.find { it.id == booking.technicianId }
    val badgeColor = when (booking.status) {
        BookingStatus.PENDING -> VibrantOrange
        BookingStatus.ACTIVE -> ElectricBlue
        BookingStatus.COMPLETED -> EmeraldSuccess
        BookingStatus.CANCELLED -> CoralAlert
    }

    GlassCard(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(20.dp)) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text(booking.bookingId, style = MaterialTheme.typography.labelSmall.copy(color = MistText, fontWeight = FontWeight.Bold))
                Surface(color = badgeColor.copy(alpha = 0.14f), shape = RoundedCornerShape(50)) {
                    Text(
                        booking.status.label,
                        style = MaterialTheme.typography.labelSmall.copy(color = badgeColor, fontWeight = FontWeight.Bold),
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
                    )
                }
            }
            Column {
                Text(booking.laptopName, style = MaterialTheme.typography.titleMedium.copy(color = PremiumWhite, fontWeight = FontWeight.Bold))
                Text("${booking.serviceName} • ₹${booking.price}", style = MaterialTheme.typography.bodySmall.copy(color = MistText))
                Text("Area: ${booking.addressArea} • Tech: ${tech?.name ?: "Unassigned"}", style = MaterialTheme.typography.labelSmall.copy(color = SlateMuted))
            }

            if (showAssign) {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(state.technicians, key = { it.id }) { t ->
                        val active = t.id == booking.technicianId
                        Surface(
                            color = if (active) ElectricBlue else Color(0xFFF1F5F9),
                            shape = RoundedCornerShape(50),
                            modifier = Modifier.clickable {
                                onAssignTech(t.id)
                                showAssign = false
                            }
                        ) {
                            Text(
                                t.name.substringBefore(" "),
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = if (active) PureWhiteInk else PremiumWhite,
                                    fontWeight = FontWeight.SemiBold
                                ),
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
            }

            if (booking.status == BookingStatus.PENDING || booking.status == BookingStatus.ACTIVE) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Surface(
                        color = ElectricBlue,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(40.dp)
                            .testTag("admin_advance_${booking.bookingId}")
                            .tactileClickable(scaleDown = 0.95f, onClick = onAdvance)
                    ) {
                        Row(horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = PureWhiteInk, modifier = Modifier.size(15.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(if (booking.status == BookingStatus.PENDING) "Accept" else "Advance", style = MaterialTheme.typography.labelSmall.copy(color = PureWhiteInk, fontWeight = FontWeight.Bold))
                        }
                    }
                    Surface(
                        color = Color(0xFFEEF2FF),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .height(40.dp)
                            .clickable { showAssign = !showAssign }
                    ) {
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 10.dp)) {
                            Text("Assign", style = MaterialTheme.typography.labelSmall.copy(color = ElectricBlue, fontWeight = FontWeight.Bold))
                        }
                    }
                    Surface(
                        color = EmeraldSuccess.copy(alpha = 0.12f),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .size(40.dp)
                            .clickable(onClick = onOpenMap)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Rounded.Map, contentDescription = "Track on map", tint = EmeraldSuccess, modifier = Modifier.size(18.dp))
                        }
                    }
                    Surface(
                        color = CoralAlert.copy(alpha = 0.12f),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .size(40.dp)
                            .clickable(onClick = onCancel)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Rounded.Cancel, contentDescription = "Cancel order", tint = CoralAlert, modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminKpiCard(
    title: String,
    value: String,
    subtitle: String,
    accent: Color,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null
) {
    GlassCard(modifier = modifier, shape = RoundedCornerShape(18.dp), onClick = onClick) {
        Column(modifier = Modifier.padding(13.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text(title, style = MaterialTheme.typography.labelSmall.copy(color = MistText, fontWeight = FontWeight.Medium))
            Text(value, style = MaterialTheme.typography.headlineSmall.copy(color = accent, fontWeight = FontWeight.Bold))
            Text(subtitle, style = MaterialTheme.typography.labelSmall.copy(color = SlateMuted, fontSize = 10.sp))
        }
    }
}

@Composable
private fun QuickAdminPill(label: String, icon: ImageVector, color: Color, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Surface(
        color = Color.White,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, color.copy(alpha = 0.2f)),
        shadowElevation = 1.dp,
        modifier = modifier
            .tactileClickable(scaleDown = 0.95f, onClick = onClick)
    ) {
        Column(modifier = Modifier.padding(vertical = 10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(icon, contentDescription = label, tint = color, modifier = Modifier.size(20.dp))
            Spacer(Modifier.height(3.dp))
            Text(label, style = MaterialTheme.typography.labelSmall.copy(color = PremiumWhite, fontWeight = FontWeight.SemiBold, fontSize = 10.sp), maxLines = 1)
        }
    }
}

@Composable
private fun AdminBottomNav(
    selectedTab: AdminTab,
    unreadOrders: Int,
    onSelectTab: (AdminTab) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        color = Color.White.copy(alpha = 0.97f),
        shape = RoundedCornerShape(28.dp),
        shadowElevation = 10.dp,
        border = BorderStroke(1.dp, Color(0xFFE6E9F2)),
        modifier = modifier
            .padding(horizontal = 14.dp, vertical = 10.dp)
            .windowInsetsPadding(WindowInsets.navigationBars)
            .fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 6.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            AdminTab.entries.forEach { tab ->
                val selected = tab == selectedTab
                val icon = when (tab) {
                    AdminTab.DASHBOARD -> Icons.Rounded.Dashboard
                    AdminTab.ORDERS -> Icons.Rounded.ReceiptLong
                    AdminTab.MAP -> Icons.Rounded.Map
                    AdminTab.CATALOG -> Icons.Rounded.Storefront
                    AdminTab.TEAM -> Icons.Rounded.Groups
                }
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .background(if (selected) Color(0xFFEEF2FF) else Color.Transparent)
                        .testTag("admin_nav_${tab.name.lowercase()}")
                        .tactileClickable(scaleDown = 0.94f) { onSelectTab(tab) },
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Box {
                            Icon(
                                icon,
                                contentDescription = tab.label,
                                tint = if (selected) ElectricBlue else SlateMuted,
                                modifier = Modifier.size(21.dp)
                            )
                            if (tab == AdminTab.ORDERS && unreadOrders > 0) {
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .offset(x = 6.dp, y = (-3).dp)
                                        .size(16.dp)
                                        .clip(CircleShape)
                                        .background(CoralAlert),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        unreadOrders.coerceAtMost(9).toString(),
                                        style = MaterialTheme.typography.labelSmall.copy(color = PureWhiteInk, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                                    )
                                }
                            }
                        }
                        Spacer(Modifier.height(2.dp))
                        Text(
                            tab.label,
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = if (selected) ElectricBlue else SlateMuted,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                fontSize = 10.sp
                            ),
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}
