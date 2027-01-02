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
import androidx.compose.material.icons.automirrored.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.Cancel
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Dashboard
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material.icons.rounded.Navigation
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.admin.R
import com.example.admin.model.AdminBooking
import com.example.admin.model.AdminBrand
import com.example.admin.model.AdminCoAdminInvite
import com.example.admin.model.AdminMemberRecord
import com.example.admin.model.AdminModel
import com.example.admin.model.AdminOffer
import com.example.admin.model.AdminService
import com.example.admin.model.AdminStorefrontConfig
import com.example.admin.model.AdminTab
import com.example.admin.model.AdminTechnician
import com.example.admin.model.AdminUiState
import com.example.admin.model.CatalogSection
import com.example.admin.theme.AdminCard
import com.example.admin.theme.BorderSoft
import com.example.admin.theme.CanvasBg
import com.example.admin.theme.CoralAlert
import com.example.admin.theme.ElectricBlue
import com.example.admin.theme.EmeraldSuccess
import com.example.admin.theme.InkDark
import com.example.admin.theme.MistText
import com.example.admin.theme.PureWhite
import com.example.admin.theme.PurpleAccent
import com.example.admin.theme.SlateMuted
import com.example.admin.theme.SoftChipBg
import com.example.admin.theme.VibrantOrange

@Composable
fun AdminHomeScreen(
    state: AdminUiState,
    onSelectTab: (AdminTab) -> Unit,
    onSelectCatalogSection: (CatalogSection) -> Unit,
    onRefreshSync: () -> Unit,
    onOpenUserApp: () -> Unit,
    onSignOut: () -> Unit,
    onFilterOrders: (String) -> Unit,
    onAssignTech: (String, String) -> Unit,
    onAdvanceOrder: (String) -> Unit,
    onCancelOrder: (String) -> Unit,
    onSelectTech: (String) -> Unit,
    onMoveTech: (String) -> Unit,
    onSaveTech: (AdminTechnician) -> Unit,
    onDeleteTech: (String) -> Unit,
    onToggleTech: (String) -> Unit,
    onSaveService: (AdminService) -> Unit,
    onDeleteService: (String) -> Unit,
    onAdjustPrice: (String, Int) -> Unit,
    onToggleService: (String) -> Unit,
    onSaveBrand: (AdminBrand) -> Unit,
    onDeleteBrand: (String) -> Unit,
    onSaveModel: (AdminModel) -> Unit,
    onDeleteModel: (String) -> Unit,
    onSaveOffer: (AdminOffer) -> Unit,
    onDeleteOffer: (String) -> Unit,
    onToggleOffer: (String) -> Unit,
    onOpenCustomerChat: (String) -> Unit,
    onUpdateComplaint: (String, String, String, String, Boolean) -> Unit,
    onSaveStorefront: (AdminStorefrontConfig) -> Unit,
    onSaveBanner: (com.example.admin.model.AdminHomeBanner) -> Unit,
    onDeleteBanner: (String) -> Unit,
    onSaveCategory: (com.example.admin.model.AdminQuickCategory) -> Unit,
    onDeleteCategory: (String) -> Unit,
    onSaveWhy: (com.example.admin.model.AdminWhyChooseUs) -> Unit,
    onDeleteWhy: (String) -> Unit,
    onSaveProblem: (com.example.admin.model.AdminLaptopProblem) -> Unit,
    onDeleteProblem: (String) -> Unit,
    onSaveWarranty: (com.example.admin.model.AdminWarrantyOffer) -> Unit,
    onDeleteWarranty: (String) -> Unit,
    onSavePriceCard: (com.example.admin.model.AdminPriceCard) -> Unit,
    onDeletePriceCard: (String) -> Unit,
    onTogglePriceCard: (String) -> Unit,
    onSaveFaq: (com.example.admin.model.AdminFaq) -> Unit,
    onDeleteFaq: (String) -> Unit,
    onSaveAiConfig: (com.example.admin.model.AdminAiConfig) -> Unit,
    onSetExpertStatus: (String, String) -> Unit,
    onCreateCoAdminInvite: (
        String,
        String,
        com.example.admin.model.AdminPermissions,
        String,
        Double,
        Double,
        Double
    ) -> Unit,
    onToggleInviteActive: (AdminCoAdminInvite) -> Unit,
    onDeleteInvite: (String) -> Unit,
    onSetCoAdminActive: (AdminMemberRecord, Boolean) -> Unit,
    onCallExpert: (String, String) -> Unit = { _, _ -> }
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(CanvasBg)
            .windowInsetsPadding(WindowInsets.statusBars)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            Surface(color = PureWhite, shadowElevation = 0.dp, modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.fillMaxWidth()) {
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
                                    .size(36.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .border(1.dp, BorderSoft, RoundedCornerShape(10.dp))
                            )
                            Spacer(Modifier.width(10.dp))
                            Column {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Text("ARU Admin", style = MaterialTheme.typography.titleMedium)
                                    Surface(
                                        color = if (state.isSuperAdmin) InkDark else SoftChipBg,
                                        shape = RoundedCornerShape(6.dp)
                                    ) {
                                        Text(
                                            text = if (state.isSuperAdmin) "SUPER ADMIN" else "CO-ADMIN",
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                color = if (state.isSuperAdmin) PureWhite else PurpleAccent,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 9.sp
                                            ),
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    val dotColor = if (state.isConnectedToUserApp) EmeraldSuccess else VibrantOrange
                                    val statusText = if (state.isConnectedToUserApp) {
                                        if (state.isSuperAdmin) "Live • ${state.adminEmail}" else "Live • ${state.adminDisplayName}"
                                    } else {
                                        "Syncing Firebase..."
                                    }
                                    Box(modifier = Modifier.size(6.dp).clip(CircleShape).background(dotColor))
                                    Spacer(Modifier.width(5.dp))
                                    Text(
                                        statusText,
                                        style = MaterialTheme.typography.labelSmall.copy(color = MistText, fontWeight = FontWeight.Medium, fontSize = 10.sp),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }

                        IconButton(onClick = onRefreshSync) {
                            Icon(Icons.Rounded.Refresh, contentDescription = "Refresh sync", tint = InkDark)
                        }

                        Surface(
                            color = SoftChipBg,
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, BorderSoft),
                            modifier = Modifier.minimumInteractiveComponentSize().testTag("open_user_app_button"),
                            onClick = onOpenUserApp
                        ) {
                            Row(modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.AutoMirrored.Rounded.OpenInNew, contentDescription = "Open ARU User app", tint = InkDark, modifier = Modifier.size(14.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("ARU User", style = MaterialTheme.typography.labelSmall.copy(color = InkDark, fontWeight = FontWeight.Bold))
                            }
                        }
                    }
                    HorizontalDivider(thickness = 1.dp, color = BorderSoft)
                }
            }

            state.connectionError?.let { err ->
                Surface(
                    color = CoralAlert.copy(alpha = 0.12f),
                    border = BorderStroke(1.dp, CoralAlert.copy(alpha = 0.35f)),
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 6.dp),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(
                        text = err,
                        style = MaterialTheme.typography.labelSmall.copy(color = CoralAlert, fontWeight = FontWeight.SemiBold),
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                    )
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
                    AdminTab.MAP -> MapTab(state, onSelectTech, onMoveTech, onAdvanceOrder, onCallExpert)
                    AdminTab.CATALOG -> CatalogTab(
                        state = state,
                        onSelectSection = onSelectCatalogSection,
                        onSaveService = onSaveService,
                        onDeleteService = onDeleteService,
                        onAdjustPrice = onAdjustPrice,
                        onToggleService = onToggleService,
                        onSaveBrand = onSaveBrand,
                        onDeleteBrand = onDeleteBrand,
                        onSaveModel = onSaveModel,
                        onDeleteModel = onDeleteModel,
                        onSaveOffer = onSaveOffer,
                        onDeleteOffer = onDeleteOffer,
                        onToggleOffer = onToggleOffer,
                        onOpenCustomerChat = onOpenCustomerChat,
                        onUpdateComplaint = onUpdateComplaint,
                        onSaveStorefront = onSaveStorefront,
                        onSaveBanner = onSaveBanner,
                        onDeleteBanner = onDeleteBanner,
                        onSaveCategory = onSaveCategory,
                        onDeleteCategory = onDeleteCategory,
                        onSaveWhy = onSaveWhy,
                        onDeleteWhy = onDeleteWhy,
                        onSaveProblem = onSaveProblem,
                        onDeleteProblem = onDeleteProblem,
                        onSaveWarranty = onSaveWarranty,
                        onDeleteWarranty = onDeleteWarranty,
                        onSavePriceCard = onSavePriceCard,
                        onDeletePriceCard = onDeletePriceCard,
                        onTogglePriceCard = onTogglePriceCard,
                        onSaveFaq = onSaveFaq,
                        onDeleteFaq = onDeleteFaq,
                        onSaveAiConfig = onSaveAiConfig,
                        onSetExpertStatus = onSetExpertStatus
                    )
                    AdminTab.TEAM -> TeamTab(
                        state = state,
                        onSaveTech = onSaveTech,
                        onDeleteTech = onDeleteTech,
                        onToggleTech = onToggleTech,
                        onLocateTech = { techId ->
                            onSelectTech(techId)
                            onSelectTab(AdminTab.MAP)
                        },
                        onCreateCoAdminInvite = onCreateCoAdminInvite,
                        onToggleInviteActive = onToggleInviteActive,
                        onDeleteInvite = onDeleteInvite,
                        onSetCoAdminActive = onSetCoAdminActive,
                        onSignOut = onSignOut
                    )
                }
            }

            Surface(
                color = PureWhite,
                shadowElevation = 0.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    HorizontalDivider(thickness = 1.dp, color = BorderSoft)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .windowInsetsPadding(WindowInsets.navigationBars)
                            .padding(horizontal = 6.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        val visibleTabs = remember(state.adminRole, state.myPermissions) {
                            AdminTab.entries.filter { t ->
                                when (t) {
                                    AdminTab.DASHBOARD, AdminTab.TEAM -> true
                                    AdminTab.ORDERS -> state.can { it.canOrders }
                                    AdminTab.MAP -> state.can { it.canMap }
                                    AdminTab.CATALOG -> state.can { it.canCatalog || it.canHome || it.canSupport || it.canExperts }
                                }
                            }
                        }
                        visibleTabs.forEach { tab ->
                            val selected = tab == state.tab
                            val icon = when (tab) {
                                AdminTab.DASHBOARD -> Icons.Rounded.Dashboard
                                AdminTab.ORDERS -> Icons.AutoMirrored.Rounded.ReceiptLong
                                AdminTab.MAP -> Icons.Rounded.Map
                                AdminTab.CATALOG -> Icons.Rounded.Storefront
                                AdminTab.TEAM -> Icons.Rounded.Groups
                            }
                            val badge = if (tab == AdminTab.ORDERS) state.pendingCount + state.unreadOrders else 0
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(58.dp)
                                    .clickable { onSelectTab(tab) },
                                contentAlignment = Alignment.Center
                            ) {
                                if (selected) {
                                    Box(
                                        modifier = Modifier
                                            .align(Alignment.TopCenter)
                                            .width(28.dp)
                                            .height(2.5.dp)
                                            .clip(RoundedCornerShape(bottomStart = 2.dp, bottomEnd = 2.dp))
                                            .background(InkDark)
                                    )
                                }
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Box {
                                        Icon(icon, contentDescription = tab.label, tint = if (selected) InkDark else SlateMuted, modifier = Modifier.size(21.dp))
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
                                    Spacer(Modifier.height(3.dp))
                                    Text(
                                        tab.label,
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            color = if (selected) InkDark else SlateMuted,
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
        }
    }
}

@Composable
private fun DashboardTab(state: AdminUiState, onSelectTab: (AdminTab) -> Unit, onAdvanceOrder: (String) -> Unit) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Surface(
                color = InkDark,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                "OPERATIONS HUB",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = PureWhite.copy(alpha = 0.65f),
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 1.sp,
                                    fontSize = 10.sp
                                )
                            )
                            Text(
                                "₹${state.todayRevenue}",
                                style = MaterialTheme.typography.headlineSmall.copy(
                                    color = PureWhite,
                                    fontSize = 28.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            )
                            Text(
                                "Active + Completed Order Value",
                                style = MaterialTheme.typography.labelSmall.copy(color = PureWhite.copy(alpha = 0.7f))
                            )
                        }
                        Surface(
                            color = if (state.isConnectedToUserApp) EmeraldSuccess else VibrantOrange,
                            shape = RoundedCornerShape(6.dp)
                        ) {
                            Text(
                                if (state.isConnectedToUserApp) "LIVE SYNC" else "SYNCING",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = PureWhite,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 10.sp
                                ),
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                    HorizontalDivider(thickness = 1.dp, color = PureWhite.copy(alpha = 0.14f))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Pending", style = MaterialTheme.typography.labelSmall.copy(color = PureWhite.copy(alpha = 0.6f), fontSize = 10.sp))
                            Text("${state.pendingCount}", style = MaterialTheme.typography.titleMedium.copy(color = PureWhite))
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Active", style = MaterialTheme.typography.labelSmall.copy(color = PureWhite.copy(alpha = 0.6f), fontSize = 10.sp))
                            Text("${state.activeCount}", style = MaterialTheme.typography.titleMedium.copy(color = PureWhite))
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Online Team", style = MaterialTheme.typography.labelSmall.copy(color = PureWhite.copy(alpha = 0.6f), fontSize = 10.sp))
                            Text("${state.onlineTechsCount}/${state.technicians.size}", style = MaterialTheme.typography.titleMedium.copy(color = PureWhite))
                        }
                    }
                }
            }
        }
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                KpiCard("Pending Orders", "${state.pendingCount}", "Tap to manage", VibrantOrange, Modifier.weight(1f)) { onSelectTab(AdminTab.ORDERS) }
                KpiCard("Active Repairs", "${state.activeCount}", "Track live map", EmeraldSuccess, Modifier.weight(1f)) { onSelectTab(AdminTab.MAP) }
            }
        }
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                KpiCard("Completed", "${state.completedCount}", "Total delivered", InkDark, Modifier.weight(1f)) { onSelectTab(AdminTab.ORDERS) }
                KpiCard("Online Engineers", "${state.onlineTechsCount}/${state.technicians.size}", "Team roster", PurpleAccent, Modifier.weight(1f)) { onSelectTab(AdminTab.TEAM) }
            }
        }
        item {
            val statusBars = listOf(
                Triple("Pending", state.pendingCount.toFloat(), VibrantOrange),
                Triple("Active", state.activeCount.toFloat(), InkDark),
                Triple("Done", state.completedCount.toFloat(), EmeraldSuccess),
                Triple("Cancelled", state.cancelledCount.toFloat(), CoralAlert)
            )
            val maxV = (statusBars.maxOfOrNull { it.second } ?: 1f).coerceAtLeast(1f)
            AdminCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column {
                            Text("Order Breakdown", style = MaterialTheme.typography.titleSmall)
                            Text(
                                if (state.bookings.isEmpty()) "Waiting for live bookings" else "${state.bookings.size} live bookings • ₹${state.todayRevenue}",
                                style = MaterialTheme.typography.labelSmall.copy(color = MistText, fontWeight = FontWeight.Medium)
                            )
                        }
                        Surface(color = SoftChipBg, shape = RoundedCornerShape(6.dp)) {
                            Text("LIVE", style = MaterialTheme.typography.labelSmall.copy(color = InkDark, fontWeight = FontWeight.Bold, fontSize = 10.sp), modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp))
                        }
                    }
                    Canvas(modifier = Modifier.fillMaxWidth().height(88.dp)) {
                        val gap = 18.dp.toPx()
                        val barW = (size.width - gap * (statusBars.size - 1)) / statusBars.size
                        statusBars.forEachIndexed { idx, (_, value, barColor) ->
                            val bh = if (value <= 0f) size.height * 0.08f else size.height * (value / maxV).coerceIn(0.18f, 1f)
                            drawRoundRect(
                                color = if (value <= 0f) BorderSoft else barColor,
                                topLeft = Offset(idx * (barW + gap), size.height - bh),
                                size = Size(barW, bh),
                                cornerRadius = CornerRadius(8f, 8f)
                            )
                        }
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        statusBars.forEach { (label, value, _) ->
                            Text("$label (${value.toInt()})", style = MaterialTheme.typography.labelSmall.copy(color = SlateMuted, fontSize = 10.sp))
                        }
                    }
                }
            }
        }
        item {
            AdminCard(modifier = Modifier.fillMaxWidth()) {
                Row(modifier = Modifier.fillMaxWidth().padding(14.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column {
                        Text("Storefront Catalog", style = MaterialTheme.typography.titleSmall)
                        Text("${state.brands.size} brands • ${state.models.size} models • ${state.services.size} services", style = MaterialTheme.typography.labelSmall.copy(color = SlateMuted))
                    }
                    Surface(color = SoftChipBg, shape = RoundedCornerShape(10.dp), border = BorderStroke(1.dp, BorderSoft), modifier = Modifier.minimumInteractiveComponentSize(), onClick = { onSelectTab(AdminTab.CATALOG) }) {
                        Text("Manage", style = MaterialTheme.typography.labelSmall.copy(color = InkDark, fontWeight = FontWeight.Bold), modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp))
                    }
                }
            }
        }
        item { Text("Live Order Queue", style = MaterialTheme.typography.titleMedium) }
        val openQueue = state.bookings.filter { it.status == "PENDING" || it.status == "ACTIVE" }.take(3)
        if (openQueue.isEmpty()) {
            item {
                AdminCard(modifier = Modifier.fillMaxWidth()) {
                    Text("No pending or active orders right now.", style = MaterialTheme.typography.bodySmall.copy(color = SlateMuted), modifier = Modifier.padding(14.dp))
                }
            }
        } else {
            items(openQueue, key = { it.bookingId }) { b ->
                AdminCard(modifier = Modifier.fillMaxWidth()) {
                    Row(modifier = Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("${b.bookingId} • ${b.status}", style = MaterialTheme.typography.labelSmall.copy(color = if (b.status == "PENDING") VibrantOrange else EmeraldSuccess, fontWeight = FontWeight.Bold))
                            Text(b.laptopName, style = MaterialTheme.typography.titleSmall)
                            Text("${b.serviceName} • ₹${b.price}", style = MaterialTheme.typography.labelSmall)
                        }
                        Surface(color = InkDark, shape = RoundedCornerShape(10.dp), modifier = Modifier.minimumInteractiveComponentSize(), onClick = { onAdvanceOrder(b.bookingId) }) {
                            Row(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                                Text(if (b.status == "PENDING") "Accept" else "Next", style = MaterialTheme.typography.labelSmall.copy(color = PureWhite, fontWeight = FontWeight.Bold))
                                Spacer(Modifier.width(3.dp))
                                Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null, tint = PureWhite, modifier = Modifier.size(14.dp))
                            }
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
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(filters) { f ->
                    val sel = f == state.orderFilter
                    Surface(
                        color = if (sel) InkDark else PureWhite,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, if (sel) InkDark else BorderSoft),
                        modifier = Modifier.height(48.dp),
                        onClick = { onFilterOrders(f) }
                    ) {
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 16.dp)) {
                            Text(f, style = MaterialTheme.typography.labelMedium.copy(color = if (sel) PureWhite else InkDark, fontWeight = if (sel) FontWeight.Bold else FontWeight.Medium))
                        }
                    }
                }
            }
        }
        if (filtered.isEmpty()) {
            item {
                AdminCard(modifier = Modifier.fillMaxWidth()) {
                    Text("No orders in '${state.orderFilter}'. New customer bookings appear here in real time.", style = MaterialTheme.typography.bodySmall.copy(color = SlateMuted), modifier = Modifier.padding(16.dp))
                }
            }
        } else {
            items(filtered, key = { it.bookingId }) { b ->
                OrderCard(b, state, onAssignTech, onAdvanceOrder, onCancelOrder, onLocateTech)
            }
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
    val isRejectedClosed = b.workflowStage == "JOB_CLOSED_REJECTED" || b.estimateDecision == "REJECTED"
    val isPaused = b.workflowStage == "JOB_PAUSED"
    val color = when {
        isRejectedClosed -> CoralAlert
        isPaused -> VibrantOrange
        b.status == "PENDING" -> VibrantOrange
        b.status == "ACTIVE" -> ElectricBlue
        b.status == "COMPLETED" -> EmeraldSuccess
        else -> CoralAlert
    }
    val badgeLabel = when {
        isRejectedClosed -> "CLOSED • REJECTED"
        b.workflowStage.isNotBlank() -> b.workflowStage.replace('_', ' ')
        else -> b.status
    }
    AdminCard(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text(b.bookingId, style = MaterialTheme.typography.labelSmall.copy(color = MistText, fontWeight = FontWeight.Bold))
                Surface(color = color.copy(alpha = 0.12f), shape = RoundedCornerShape(6.dp)) {
                    Text(badgeLabel, style = MaterialTheme.typography.labelSmall.copy(color = color, fontWeight = FontWeight.Bold, fontSize = 10.sp), modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp))
                }
            }
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(b.laptopName, style = MaterialTheme.typography.titleMedium)
                Text("${b.serviceName} • ₹${b.price}", style = MaterialTheme.typography.bodySmall)
                Text("${b.addressArea}${if (b.addressText.isNotBlank()) " • ${b.addressText}" else ""}", style = MaterialTheme.typography.labelSmall.copy(color = SlateMuted))
                Text("Engineer: ${tech?.name ?: "Unassigned"}", style = MaterialTheme.typography.labelSmall.copy(color = InkDark, fontWeight = FontWeight.SemiBold))
                if (b.arrivalOtp.isNotBlank() && (b.status == "PENDING" || b.status == "ACTIVE")) {
                    Surface(
                        color = SoftChipBg,
                        shape = RoundedCornerShape(6.dp),
                        border = BorderStroke(1.dp, BorderSoft)
                    ) {
                        Text(
                            "OTP: ${b.arrivalOtp}",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = InkDark,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.sp,
                                fontSize = 10.sp
                            ),
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }
                if (b.arrivalStatus != "NONE") {
                    val (arrLabel, arrColor) = when (b.arrivalStatus) {
                        "VERIFIED" -> "Arrival Verified ✓" to EmeraldSuccess
                        "PENDING_USER" -> "Pending OTP / Approval" to VibrantOrange
                        else -> "Not Arrived" to SlateMuted
                    }
                    Surface(color = arrColor.copy(alpha = 0.12f), shape = RoundedCornerShape(6.dp)) {
                        Text(
                            arrLabel,
                            style = MaterialTheme.typography.labelSmall.copy(color = arrColor, fontWeight = FontWeight.Bold, fontSize = 10.sp),
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }
                if (b.estimateTotal > 0) {
                    val issueSuffix = if (b.estimateIssueTitle.isNotBlank()) " • ${b.estimateIssueTitle}" else ""
                    Text(
                        "Estimate: ₹${b.estimateTotal} (${b.estimateDecision})$issueSuffix",
                        style = MaterialTheme.typography.labelSmall.copy(color = InkDark, fontWeight = FontWeight.SemiBold)
                    )
                    if (b.visitChargeAdjusted > 0 || b.commissionAmount > 0) {
                        Text(
                            buildString {
                                if (b.visitChargeAdjusted > 0) append("Visit Adjusted: -₹${b.visitChargeAdjusted}")
                                if (b.commissionAmount > 0) {
                                    if (isNotEmpty()) append(" • ")
                                    append("Comm (${b.commissionPercent}%): ₹${b.commissionAmount} • Partner Net: ₹${b.partnerNetEarning}")
                                }
                            },
                            style = MaterialTheme.typography.labelSmall.copy(color = ElectricBlue, fontWeight = FontWeight.Medium)
                        )
                    }
                }
                if (isRejectedClosed && b.rejectionReason.isNotBlank()) {
                    val rem = if (b.rejectionRemarks.isNotBlank()) " — ${b.rejectionRemarks}" else ""
                    Text(
                        "Rejected Reason: ${b.rejectionReason}$rem",
                        style = MaterialTheme.typography.labelSmall.copy(color = CoralAlert, fontWeight = FontWeight.Bold)
                    )
                }
                if (b.workflowStage == "JOB_PAUSED" && b.materialPausedReason.isNotBlank()) {
                    Text(
                        "Paused: ${b.materialPausedReason} (~${b.materialExpectedDays}d)",
                        style = MaterialTheme.typography.labelSmall.copy(color = VibrantOrange, fontWeight = FontWeight.Bold)
                    )
                }
                if (b.invoiceNumber.isNotBlank()) {
                    val payInfo = if (b.paymentMethodCollected.isNotBlank()) " • Paid (${b.paymentMethodCollected})" else ""
                    Text(
                        "Invoice: ${b.invoiceNumber} • ₹${b.invoiceTotal}$payInfo",
                        style = MaterialTheme.typography.labelSmall.copy(color = EmeraldSuccess, fontWeight = FontWeight.Bold)
                    )
                }
                if (b.problemNote.isNotBlank()) {
                    Text("Issue: ${b.problemNote}", style = MaterialTheme.typography.labelSmall.copy(color = InkDark))
                }
            }
            if (b.issueImageUrls.isNotEmpty() || b.proofImageUrls.isNotEmpty()) {
                val combined = (b.issueImageUrls + b.proofImageUrls).distinct()
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(combined) { imgUrl ->
                        AsyncImage(
                            model = imgUrl,
                            contentDescription = "Booking / proof photo",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.size(64.dp).clip(RoundedCornerShape(10.dp)).background(Color(0xFFF1F5F9))
                        )
                    }
                }
            }
            if (showAssign) {
                if (state.technicians.isEmpty()) {
                    Text("Add an engineer in Team tab before assigning.", style = MaterialTheme.typography.labelSmall.copy(color = CoralAlert))
                } else {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(state.technicians, key = { it.id }) { t ->
                            val active = t.id == b.technicianId
                            Surface(
                                color = if (active) ElectricBlue else Color(0xFFF1F5F9),
                                shape = RoundedCornerShape(50),
                                modifier = Modifier.minimumInteractiveComponentSize(),
                                onClick = { onAssignTech(b.bookingId, t.id); showAssign = false }
                            ) {
                                Text(t.name.substringBefore(" "), style = MaterialTheme.typography.labelSmall.copy(color = if (active) PureWhite else InkDark, fontWeight = FontWeight.SemiBold), modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp))
                            }
                        }
                    }
                }
            }
            if (b.status == "PENDING" || b.status == "ACTIVE") {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Surface(color = InkDark, shape = RoundedCornerShape(10.dp), modifier = Modifier.weight(1f).height(48.dp), onClick = { onAdvanceOrder(b.bookingId) }) {
                        Row(horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = PureWhite, modifier = Modifier.size(15.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(if (b.status == "PENDING") "Accept" else "Advance", style = MaterialTheme.typography.labelSmall.copy(color = PureWhite, fontWeight = FontWeight.Bold))
                        }
                    }
                    Surface(color = SoftChipBg, border = BorderStroke(1.dp, BorderSoft), shape = RoundedCornerShape(10.dp), modifier = Modifier.height(48.dp), onClick = { showAssign = !showAssign }) {
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 12.dp)) {
                            Text("Assign", style = MaterialTheme.typography.labelSmall.copy(color = InkDark, fontWeight = FontWeight.Bold))
                        }
                    }
                    Surface(color = EmeraldSuccess.copy(alpha = 0.12f), shape = RoundedCornerShape(10.dp), modifier = Modifier.size(48.dp), onClick = { onLocateTech(b.technicianId) }) {
                        Box(contentAlignment = Alignment.Center) { Icon(Icons.Rounded.Map, contentDescription = "Open on map", tint = EmeraldSuccess, modifier = Modifier.size(18.dp)) }
                    }
                    Surface(color = CoralAlert.copy(alpha = 0.12f), shape = RoundedCornerShape(10.dp), modifier = Modifier.size(48.dp), onClick = { onCancelOrder(b.bookingId) }) {
                        Box(contentAlignment = Alignment.Center) { Icon(Icons.Rounded.Cancel, contentDescription = "Cancel", tint = CoralAlert, modifier = Modifier.size(18.dp)) }
                    }
                }
            }
        }
    }
}

@Composable
private fun MapTab(
    state: AdminUiState,
    onSelectTech: (String) -> Unit,
    onMoveTech: (String) -> Unit,
    onAdvanceOrder: (String) -> Unit,
    onCallExpert: (String, String) -> Unit
) {
    val tech = state.technicians.find { it.id == state.selectedTechId } ?: state.technicians.firstOrNull()
    val job = if (tech != null) state.bookings.firstOrNull { it.technicianId == tech.id && (it.status == "ACTIVE" || it.status == "PENDING") } else null
    val approvedExperts = remember(state.expertApplications) {
        state.expertApplications.filter { it.status == "APPROVED" }
    }
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Column {
                Text("Live Dispatch Map", style = MaterialTheme.typography.titleMedium)
                Text("Track doorstep experts, verify arrivals & place check-in calls", style = MaterialTheme.typography.labelSmall)
            }
        }
        item {
            AdminDispatchMap(
                technicians = state.technicians,
                bookings = state.bookings,
                selectedTechId = tech?.id,
                onSelectTech = onSelectTech,
                coAdminInvites = state.coAdminInvites,
                coAdmins = state.coAdmins,
                expertLocations = state.expertLocations,
                showCoAdminAreas = state.isSuperAdmin,
                height = 330.dp
            )
        }
        item {
            Text("Live Field Experts (GPS)", style = MaterialTheme.typography.titleMedium)
        }
        if (state.expertLocations.isEmpty() && approvedExperts.isEmpty()) {
            item {
                AdminCard(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        "No live field experts yet. Approve experts in Control → Experts; once they start a doorstep trip, live GPS appears here.",
                        style = MaterialTheme.typography.bodySmall.copy(color = SlateMuted),
                        modifier = Modifier.padding(14.dp)
                    )
                }
            }
        } else {
            val locationByUid = state.expertLocations.associateBy { it.userId }
            val combinedIds = (state.expertLocations.map { it.userId } + approvedExperts.map { it.userId }).distinct()
            items(combinedIds, key = { "exp_card_$it" }) { uid ->
                val loc = locationByUid[uid]
                val app = approvedExperts.find { it.userId == uid }
                val displayName = loc?.displayName?.ifBlank { app?.displayName.orEmpty() } ?: app?.displayName ?: "Field Expert"
                val isOnTrip = loc?.isOnTrip == true
                val statusLabel = when {
                    isOnTrip -> "TRIP LIVE"
                    loc != null -> "IDLE"
                    else -> "OFFLINE"
                }
                val statusColor = when {
                    isOnTrip -> Color(0xFFEC4899)
                    loc != null -> EmeraldSuccess
                    else -> SlateMuted
                }
                val linkedJob = state.bookings.firstOrNull {
                    (it.expertUid == uid || (loc?.activeBookingId?.isNotBlank() == true && it.bookingId == loc.activeBookingId)) &&
                        (it.status == "ACTIVE" || it.status == "PENDING")
                }
                AdminCard(modifier = Modifier.fillMaxWidth(), borderAccent = if (isOnTrip) Color(0xFFEC4899) else null) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                Box(
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(CircleShape)
                                        .background(statusColor.copy(alpha = 0.14f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Rounded.LocationOn, contentDescription = null, tint = statusColor, modifier = Modifier.size(20.dp))
                                }
                                Spacer(Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(displayName, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    val coordText = if (loc != null) {
                                        "${loc.areaName.ifBlank { "Live GPS" }} • %.4f, %.4f".format(java.util.Locale.US, loc.lat, loc.lng)
                                    } else {
                                        app?.areaName?.ifBlank { "Awaiting trip GPS" } ?: "Awaiting trip GPS"
                                    }
                                    Text(coordText, style = MaterialTheme.typography.labelSmall.copy(color = SlateMuted), maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                            }
                            Surface(color = statusColor.copy(alpha = 0.12f), shape = RoundedCornerShape(6.dp)) {
                                Text(
                                    statusLabel,
                                    style = MaterialTheme.typography.labelSmall.copy(color = statusColor, fontWeight = FontWeight.Bold, fontSize = 10.sp),
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                        if (linkedJob != null) {
                            val (arrText, arrColor) = when (linkedJob.arrivalStatus) {
                                "VERIFIED" -> "Arrival Verified ✓" to EmeraldSuccess
                                "PENDING_USER" -> "Pending User Approval" to VibrantOrange
                                else -> "Not Arrived" to SlateMuted
                            }
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Icon(Icons.Rounded.VerifiedUser, contentDescription = null, tint = arrColor, modifier = Modifier.size(14.dp))
                                Text(
                                    "${linkedJob.bookingId} • $arrText",
                                    style = MaterialTheme.typography.labelSmall.copy(color = arrColor, fontWeight = FontWeight.SemiBold)
                                )
                            }
                        }
                        Surface(
                            color = InkDark,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("call_expert_checkin_$uid"),
                            onClick = { onCallExpert(uid, displayName) }
                        ) {
                            Row(horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Rounded.Call, contentDescription = "Call Expert", tint = PureWhite, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    "Call Expert (Check-In)",
                                    style = MaterialTheme.typography.labelMedium.copy(color = PureWhite, fontWeight = FontWeight.Bold)
                                )
                            }
                        }
                    }
                }
            }
        }
        item {
            Text("Assigned Engineers", style = MaterialTheme.typography.titleMedium)
        }
        item {
            if (tech == null) {
                AdminCard(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        "No engineers added yet. Add field engineers in the Team tab to assign jobs and update live GPS tracking.",
                        style = MaterialTheme.typography.bodySmall.copy(color = SlateMuted),
                        modifier = Modifier.padding(16.dp)
                    )
                }
            } else {
                AdminCard(modifier = Modifier.fillMaxWidth(), borderAccent = ElectricBlue) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            if (tech.imageUrl.isNotBlank()) {
                                AsyncImage(model = tech.imageUrl, contentDescription = tech.name, contentScale = ContentScale.Crop, modifier = Modifier.size(48.dp).clip(RoundedCornerShape(14.dp)))
                            } else {
                                Image(painterResource(R.drawable.img_laptop_tech_1797751494247), contentDescription = tech.name, contentScale = ContentScale.Crop, modifier = Modifier.size(48.dp).clip(RoundedCornerShape(14.dp)))
                            }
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
                            val (arrLabel, arrColor) = when (job.arrivalStatus) {
                                "VERIFIED" -> "Arrival Verified ✓" to EmeraldSuccess
                                "PENDING_USER" -> "Pending User Approval" to VibrantOrange
                                else -> "Not Arrived" to SlateMuted
                            }
                            Surface(color = Color(0xFFF1F5F9), shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
                                Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                        Text("Job ${job.bookingId}", style = MaterialTheme.typography.labelSmall.copy(color = ElectricBlue, fontWeight = FontWeight.Bold))
                                        Surface(color = arrColor.copy(alpha = 0.14f), shape = RoundedCornerShape(50)) {
                                            Text(
                                                arrLabel,
                                                style = MaterialTheme.typography.labelSmall.copy(color = arrColor, fontWeight = FontWeight.Bold, fontSize = 10.sp),
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                            )
                                        }
                                    }
                                    Text("${job.laptopName} • ${job.serviceName}", style = MaterialTheme.typography.bodySmall.copy(color = InkDark, fontWeight = FontWeight.SemiBold))
                                    Text("Dest: ${job.addressArea} • ${job.etaText}", style = MaterialTheme.typography.labelSmall)
                                }
                            }
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Surface(color = InkDark, shape = RoundedCornerShape(10.dp), modifier = Modifier.weight(1f).height(48.dp), onClick = { onMoveTech(tech.id) }) {
                                Row(horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Rounded.Navigation, contentDescription = null, tint = PureWhite, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("Move Next Stop →", style = MaterialTheme.typography.labelMedium.copy(color = PureWhite, fontWeight = FontWeight.Bold))
                                }
                            }
                            if (job != null) {
                                Surface(color = EmeraldSuccess, shape = RoundedCornerShape(10.dp), modifier = Modifier.height(48.dp), onClick = { onAdvanceOrder(job.bookingId) }) {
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
}

@Composable
private fun KpiCard(title: String, value: String, sub: String, accent: Color, modifier: Modifier = Modifier, onClick: (() -> Unit)? = null) {
    AdminCard(modifier = modifier, shape = RoundedCornerShape(14.dp), onClick = onClick) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Box(modifier = Modifier.size(7.dp).clip(CircleShape).background(accent))
                Text(title, style = MaterialTheme.typography.labelSmall.copy(color = MistText))
            }
            Text(value, style = MaterialTheme.typography.headlineSmall.copy(color = InkDark))
            Text(sub, style = MaterialTheme.typography.labelSmall.copy(color = SlateMuted, fontSize = 10.sp))
        }
    }
}
