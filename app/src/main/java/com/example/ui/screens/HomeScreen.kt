package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SupportAgent
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.FixoraSeedData
import com.example.model.LaptopBrand
import com.example.model.LaptopService
import com.example.model.OfferItem
import com.example.model.QuickActionItem
import com.example.ui.components.BrandTile3D
import com.example.ui.components.FixoraLogoWordmark
import com.example.ui.components.FixoraSectionHeader
import com.example.ui.components.GlassCard
import com.example.ui.components.GlassSheenOverlay
import com.example.ui.components.PulsingStatusDot
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.MistText
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.PremiumWhite
import com.example.ui.theme.PureWhiteInk
import com.example.ui.theme.PurpleAccent
import com.example.ui.theme.SlateMuted
import com.example.ui.theme.SoftPink
import com.example.ui.theme.VibrantOrange
import com.example.viewmodel.FixoraUiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    state: FixoraUiState,
    onSelectLocation: (String) -> Unit,
    onMarkNotificationsRead: () -> Unit,
    onSearchChange: (String) -> Unit,
    onOpenServices: () -> Unit,
    onOpenBrands: () -> Unit,
    onOpenBrandModels: (String) -> Unit,
    onOpenDiagnosis: () -> Unit,
    onOpenBooking: (serviceId: String?) -> Unit,
    onOpenTechnicians: () -> Unit,
    onOpenSupport: () -> Unit,
    onOpenProfile: () -> Unit,
    onApplyOffer: (OfferItem) -> Unit,
    onOpenActiveTracking: (String) -> Unit
) {
    var showLocationSheet by remember { mutableStateOf(false) }
    var showNotifSheet by remember { mutableStateOf(false) }

    val filteredServices = remember(state.searchQuery, state.services) {
        if (state.searchQuery.isBlank()) state.services
        else state.services.filter {
            it.name.contains(state.searchQuery, ignoreCase = true) ||
                it.category.contains(state.searchQuery, ignoreCase = true) ||
                it.shortDesc.contains(state.searchQuery, ignoreCase = true)
        }
    }
    val serviceRows = remember(filteredServices) { filteredServices.chunked(2) }
    val activeBooking = remember(state.bookings) {
        state.bookings.firstOrNull { it.status == com.example.model.BookingStatus.ACTIVE }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 8.dp, bottom = 104.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // 1. Compact Header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    FixoraLogoWordmark(compact = true)
                    Spacer(Modifier.height(2.dp))
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .clickable { showLocationSheet = true }
                            .padding(vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.LocationOn,
                            contentDescription = "Selected location",
                            tint = ElectricBlue,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(Modifier.width(3.dp))
                        Text(
                            text = state.selectedLocation,
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = MistText,
                                fontWeight = FontWeight.SemiBold
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Icon(
                            imageVector = Icons.Rounded.KeyboardArrowDown,
                            contentDescription = "Change location",
                            tint = ElectricBlue,
                            modifier = Modifier.size(15.dp)
                        )
                    }
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Surface(
                        color = Color.White,
                        shape = CircleShape,
                        shadowElevation = 4.dp,
                        border = BorderStroke(1.dp, GlassBorder),
                        modifier = Modifier.testTag("home_notifications_button")
                    ) {
                        Box {
                            IconButton(onClick = { showNotifSheet = true }) {
                                Icon(
                                    imageVector = Icons.Rounded.Notifications,
                                    contentDescription = "Notifications",
                                    tint = PremiumWhite,
                                    modifier = Modifier.size(21.dp)
                                )
                            }
                            if (state.unreadCount > 0) {
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .padding(10.dp)
                                        .size(9.dp)
                                        .clip(CircleShape)
                                        .background(SoftPink)
                                )
                            }
                        }
                    }
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .border(2.dp, Brush.linearGradient(listOf(ElectricBlue, PurpleAccent)), CircleShape)
                            .testTag("home_profile_avatar")
                            .clickable(onClick = onOpenProfile)
                    ) {
                        Image(
                            painter = painterResource(R.drawable.img_laptop_tech_1797751494247),
                            contentDescription = "Open profile",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                }
            }
        }

        // 2. Search Bar
        item {
            OutlinedTextField(
                value = state.searchQuery,
                onValueChange = onSearchChange,
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(6.dp, RoundedCornerShape(18.dp), ambientColor = PurpleAccent.copy(alpha = 0.12f))
                    .testTag("home_search_input"),
                placeholder = {
                    Text(
                        "Search screen, battery, RAM, SSD, MacBook...",
                        style = MaterialTheme.typography.bodyMedium.copy(color = SlateMuted),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                leadingIcon = {
                    Icon(Icons.Rounded.Search, contentDescription = "Search", tint = ElectricBlue)
                },
                singleLine = true,
                shape = RoundedCornerShape(18.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = Color.White,
                    unfocusedContainerColor = Color.White,
                    focusedBorderColor = ElectricBlue,
                    unfocusedBorderColor = GlassBorder,
                    focusedTextColor = PremiumWhite,
                    unfocusedTextColor = PremiumWhite
                )
            )
        }

        // 3. Vibrant Compact Hero Banner
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(214.dp)
                    .shadow(14.dp, RoundedCornerShape(24.dp), ambientColor = PurpleAccent.copy(alpha = 0.25f), spotColor = ElectricBlue.copy(alpha = 0.30f))
                    .clip(RoundedCornerShape(24.dp))
                    .background(Brush.linearGradient(listOf(ElectricBlue, PurpleAccent, NeonCyan)))
            ) {
                Image(
                    painter = painterResource(R.drawable.img_laptop_hero_1797751492408),
                    contentDescription = "3D technician repairing a floating laptop",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                // Crisp gradient scrim on left for effortless readability
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.horizontalGradient(
                                0.0f to Color(0xEC101730),
                                0.56f to Color(0xBF1E1B4B),
                                1.0f to Color(0x18000000)
                            )
                        )
                )
                GlassSheenOverlay(durationMs = 5200, alpha = 0.16f)

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Surface(
                        color = Color.White.copy(alpha = 0.20f),
                        shape = RoundedCornerShape(50),
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.35f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            PulsingStatusDot(color = Color(0xFF4ADE80), sizeDp = 8.dp)
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = "45-Min Doorstep Experts",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = PureWhiteInk,
                                    fontWeight = FontWeight.SemiBold
                                )
                            )
                        }
                    }

                    Column(modifier = Modifier.fillMaxWidth(0.76f)) {
                        Text(
                            text = "Your Laptop Deserves\nExpert Care",
                            style = MaterialTheme.typography.headlineMedium.copy(
                                color = PureWhiteInk,
                                fontWeight = FontWeight.Bold
                            ),
                            maxLines = 2
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "Certified doorstep repairs. Genuine parts. Transparent pricing.",
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = Color.White.copy(alpha = 0.90f)
                            ),
                            maxLines = 2
                        )
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Box(
                            modifier = Modifier
                                .height(42.dp)
                                .clip(RoundedCornerShape(13.dp))
                                .background(Brush.horizontalGradient(listOf(VibrantOrange, SoftPink)))
                                .testTag("hero_book_repair_button")
                                .clickable { onOpenBooking(null) }
                                .padding(horizontal = 16.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                "Book Repair",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    color = PureWhiteInk,
                                    fontWeight = FontWeight.Bold
                                )
                            )
                        }
                        Box(
                            modifier = Modifier
                                .height(42.dp)
                                .clip(RoundedCornerShape(13.dp))
                                .background(Color.White.copy(alpha = 0.22f))
                                .border(1.dp, Color.White.copy(alpha = 0.48f), RoundedCornerShape(13.dp))
                                .testTag("hero_explore_services_button")
                                .clickable(onClick = onOpenServices)
                                .padding(horizontal = 14.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                "Explore Services",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    color = PureWhiteInk,
                                    fontWeight = FontWeight.Bold
                                )
                            )
                        }
                    }
                }
            }
        }

        // Live Active Booking Ribbon
        if (activeBooking != null) {
            item {
                GlassCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("home_live_booking_ribbon"),
                    shape = RoundedCornerShape(18.dp),
                    highlightAccent = EmeraldSuccess,
                    onClick = { onOpenActiveTracking(activeBooking.bookingId) }
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            PulsingStatusDot(color = EmeraldSuccess, sizeDp = 10.dp)
                            Spacer(Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = "LIVE • ${activeBooking.laptopName}",
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        color = PremiumWhite,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${activeBooking.statusLabel} • ${activeBooking.etaText}",
                                    style = MaterialTheme.typography.labelSmall.copy(color = MistText),
                                    maxLines = 1
                                )
                            }
                        }
                        Surface(
                            color = EmeraldSuccess.copy(alpha = 0.14f),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text(
                                text = "Track →",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = EmeraldSuccess,
                                    fontWeight = FontWeight.Bold
                                ),
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
            }
        }

        // 4. Quick Actions (6 compact colorful 3D cards in 3x2 grid)
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                FixoraSectionHeader(
                    eyebrow = "Quick Services",
                    title = "Instant Actions",
                    actionLabel = "Diagnose",
                    onAction = onOpenDiagnosis
                )
                QuickActionGrid(
                    items = state.quickActions,
                    onActionClick = { qa: QuickActionItem -> onOpenBooking(qa.targetServiceId) }
                )
            }
        }

        // 5. All 12 Popular Laptop Services (compact 2-col grid)
        item {
            FixoraSectionHeader(
                eyebrow = "Popular Repairs",
                title = "Laptop Services & Upgrades",
                actionLabel = "View All 12",
                onAction = onOpenServices
            )
        }
        items(serviceRows) { pair ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                pair.forEach { srv: LaptopService ->
                    LaptopServiceGridCard(
                        service = srv,
                        onBookClick = { onOpenBooking(srv.id) },
                        modifier = Modifier.weight(1f)
                    )
                }
                if (pair.size == 1) Spacer(Modifier.weight(1f))
            }
        }

        // 6. Interactive 3D Diagnosis & Technicians Banner Row
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(20.dp))
                        .background(Brush.linearGradient(listOf(PurpleAccent, ElectricBlue)))
                        .testTag("home_diagnosis_banner")
                        .clickable(onClick = onOpenDiagnosis)
                        .padding(13.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = PureWhiteInk, modifier = Modifier.size(22.dp))
                        Text("3D Diagnosis", style = MaterialTheme.typography.titleSmall.copy(color = PureWhiteInk, fontWeight = FontWeight.Bold))
                        Text("Spot 10 laptop faults interactively", style = MaterialTheme.typography.labelSmall.copy(color = Color.White.copy(alpha = 0.85f)))
                    }
                }
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(20.dp))
                        .background(Brush.linearGradient(listOf(VibrantOrange, SoftPink)))
                        .testTag("home_support_banner")
                        .clickable(onClick = onOpenSupport)
                        .padding(13.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(Icons.Rounded.SupportAgent, contentDescription = null, tint = PureWhiteInk, modifier = Modifier.size(22.dp))
                        Text("24x7 Support", style = MaterialTheme.typography.titleSmall.copy(color = PureWhiteInk, fontWeight = FontWeight.Bold))
                        Text("Live chat, WhatsApp & warranty", style = MaterialTheme.typography.labelSmall.copy(color = Color.White.copy(alpha = 0.85f)))
                    }
                }
            }
        }

        // 7. Laptop Brands Carousel (8 brands)
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                FixoraSectionHeader(
                    eyebrow = "Supported Brands",
                    title = "Pick Your Laptop",
                    actionLabel = "All 8",
                    onAction = onOpenBrands
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(state.brands, key = { it.id }) { brand: LaptopBrand ->
                        BrandTile3D(
                            brand = brand,
                            onClick = { onOpenBrandModels(brand.id) },
                            compact = true
                        )
                    }
                }
            }
        }

        // 8. Offers Carousel
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                FixoraSectionHeader(
                    eyebrow = "Exclusive Offers",
                    title = "Offers & Care Plans",
                    actionLabel = "Experts",
                    onAction = onOpenTechnicians
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(state.offers, key = { it.id }) { offer ->
                        OfferMiniCarouselCard(
                            offer = offer,
                            onApply = { onApplyOffer(offer) }
                        )
                    }
                }
            }
        }

        // 9. Trust Section
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                FixoraSectionHeader(
                    eyebrow = "The FIXORA Promise",
                    title = "Why 40,000+ Trust Us"
                )
                TrustGrid()
            }
        }
    }

    if (showLocationSheet) {
        ModalBottomSheet(
            onDismissRequest = { showLocationSheet = false },
            containerColor = Color.White
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("Select Service Area", style = MaterialTheme.typography.titleLarge.copy(color = PremiumWhite, fontWeight = FontWeight.Bold))
                FixoraSeedData.locations.forEach { loc ->
                    val selected = loc == state.selectedLocation
                    Surface(
                        color = if (selected) ElectricBlue.copy(alpha = 0.10f) else Color(0xFFF7F6FC),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, if (selected) ElectricBlue else GlassBorder),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                onSelectLocation(loc)
                                showLocationSheet = false
                            }
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Rounded.LocationOn, contentDescription = null, tint = if (selected) ElectricBlue else MistText)
                                Spacer(Modifier.width(10.dp))
                                Text(loc, style = MaterialTheme.typography.bodyMedium.copy(color = PremiumWhite, fontWeight = FontWeight.Medium))
                            }
                            if (selected) Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = ElectricBlue)
                        }
                    }
                }
                Spacer(Modifier.height(16.dp))
            }
        }
    }

    if (showNotifSheet) {
        ModalBottomSheet(
            onDismissRequest = {
                onMarkNotificationsRead()
                showNotifSheet = false
            },
            containerColor = Color.White
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("Notifications", style = MaterialTheme.typography.titleLarge.copy(color = PremiumWhite, fontWeight = FontWeight.Bold))
                state.notifications.forEach { notif ->
                    GlassCard(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        highlightAccent = if (notif.isUnread) ElectricBlue else null
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(notif.title, style = MaterialTheme.typography.titleSmall.copy(color = PremiumWhite, fontWeight = FontWeight.Bold), modifier = Modifier.weight(1f))
                                Text(notif.timeAgo, style = MaterialTheme.typography.labelSmall.copy(color = SlateMuted))
                            }
                            Spacer(Modifier.height(3.dp))
                            Text(notif.body, style = MaterialTheme.typography.bodySmall.copy(color = MistText))
                        }
                    }
                }
                Spacer(Modifier.height(16.dp))
            }
        }
    }
}
