package com.example.ui.screens

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.LocalShipping
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Radar
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Smartphone
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.FixoraSeedData
import com.example.model.PhoneBrand
import com.example.model.PhoneModel
import com.example.model.RepairBooking
import com.example.model.ServiceCategory
import com.example.model.Technician
import com.example.ui.components.BrandTile3D
import com.example.ui.components.FixoraGlassButton
import com.example.ui.components.FixoraPrimaryButton
import com.example.ui.components.FixoraSectionHeader
import com.example.ui.components.GlassCard
import com.example.ui.components.GlassSheenOverlay
import com.example.ui.components.GlowingTagChip
import com.example.ui.components.PulsingStatusDot
import com.example.ui.components.RatingPill
import com.example.ui.components.ScanningLaserOverlay
import com.example.ui.components.ServiceArtwork3D
import com.example.ui.theme.DeepNavy
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.MidnightBlack
import com.example.ui.theme.MistText
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.PremiumWhite
import com.example.ui.theme.PurpleAccent
import com.example.ui.theme.SlateMuted
import com.example.viewmodel.FixoraUiState
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    uiState: FixoraUiState,
    services: List<ServiceCategory>,
    brands: List<PhoneBrand>,
    models: List<PhoneModel>,
    technicians: List<Technician>,
    onSelectLocation: (String) -> Unit,
    onSearchChange: (String) -> Unit,
    onMarkNotificationsRead: () -> Unit,
    onBookRepair: (serviceId: String?) -> Unit,
    onExploreServices: () -> Unit,
    onSelectBrand: (String) -> Unit,
    onSelectModel: (String) -> Unit,
    onOpenDiagnosis: () -> Unit,
    onOpenBookingsTab: () -> Unit,
    onOpenTechnician: (String) -> Unit,
    onOpenProfileTab: () -> Unit
) {
    var showLocationSheet by remember { mutableStateOf(false) }
    var showNotifSheet by remember { mutableStateOf(false) }

    val query = uiState.searchQuery.trim()
    val filteredServices = remember(query, services) {
        if (query.isBlank()) services.take(4)
        else services.filter {
            it.name.contains(query, true) || it.description.contains(query, true) || it.shortTag.contains(query, true)
        }
    }
    val filteredModels = remember(query, models) {
        if (query.isBlank()) emptyList()
        else models.filter {
            it.name.contains(query, true) || it.brandName.contains(query, true)
        }.take(4)
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(top = 8.dp, bottom = 122.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        // 1. Top Header Bar
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // 3D Profile Avatar
                Box(
                    modifier = Modifier
                        .size(50.dp)
                        .clip(CircleShape)
                        .background(Brush.linearGradient(listOf(ElectricBlue, NeonCyan, PurpleAccent)))
                        .padding(2.dp)
                        .clip(CircleShape)
                        .testTag("home_avatar_button")
                        .clickable(onClick = onOpenProfileTab)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_light_tech_clean_1797748998961),
                        contentDescription = "Customer profile avatar",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Good evening, ${uiState.userName.substringBefore(" ")}",
                        style = MaterialTheme.typography.titleMedium.copy(color = PremiumWhite),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    // Location selector chip
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .testTag("home_location_button")
                            .clickable { showLocationSheet = true }
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.LocationOn,
                            contentDescription = "Selected location",
                            tint = NeonCyan,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = uiState.selectedLocation,
                            style = MaterialTheme.typography.bodySmall.copy(color = MistText),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        Icon(
                            imageVector = Icons.Rounded.KeyboardArrowDown,
                            contentDescription = null,
                            tint = NeonCyan,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
                // Notification button
                Box(contentAlignment = Alignment.TopEnd) {
                    Surface(
                        color = Color.White,
                        shape = CircleShape,
                        border = BorderStroke(1.dp, GlassBorder),
                        modifier = Modifier.testTag("home_notification_button")
                    ) {
                        IconButton(onClick = { showNotifSheet = true }) {
                            Icon(
                                imageVector = Icons.Rounded.Notifications,
                                contentDescription = "Notifications",
                                tint = PremiumWhite,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                    if (uiState.unreadNotificationCount > 0) {
                        Box(
                            modifier = Modifier
                                .padding(top = 6.dp, end = 6.dp)
                                .size(10.dp)
                                .clip(CircleShape)
                                .background(NeonCyan)
                                .border(1.5.dp, MidnightBlack, CircleShape)
                        )
                    }
                }
            }
        }

        // 2. Futuristic Glass Search Bar
        item {
            OutlinedTextField(
                value = uiState.searchQuery,
                onValueChange = onSearchChange,
                placeholder = {
                    Text(
                        "Search iPhone screen, battery, camera…",
                        style = MaterialTheme.typography.bodyMedium.copy(color = SlateMuted),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Rounded.Search,
                        contentDescription = "Search",
                        tint = NeonCyan,
                        modifier = Modifier.size(20.dp)
                    )
                },
                trailingIcon = {
                    if (uiState.searchQuery.isNotEmpty()) {
                        IconButton(onClick = { onSearchChange("") }) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "Clear search",
                                tint = MistText,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(18.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = Color.White,
                    unfocusedContainerColor = Color(0xF5FFFFFF),
                    focusedBorderColor = NeonCyan.copy(alpha = 0.75f),
                    unfocusedBorderColor = GlassBorder,
                    focusedTextColor = PremiumWhite,
                    unfocusedTextColor = PremiumWhite,
                    cursorColor = NeonCyan
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .testTag("home_search_input")
            )
        }

        // Search quick model results when typing
        if (filteredModels.isNotEmpty()) {
            item {
                Column(modifier = Modifier.padding(horizontal = 20.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("MATCHING DEVICES", style = MaterialTheme.typography.labelSmall.copy(color = NeonCyan))
                    filteredModels.forEach { model ->
                        GlassCard(
                            onClick = { onSelectModel(model.id) },
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "${model.brandName} ${model.name}",
                                    style = MaterialTheme.typography.titleSmall.copy(color = PremiumWhite),
                                    modifier = Modifier.weight(1f)
                                )
                                Text(
                                    text = "From $${model.startingRepairPrice}",
                                    style = MaterialTheme.typography.labelMedium.copy(color = NeonCyan)
                                )
                            }
                        }
                    }
                }
            }
        }

        // 3. Massive Floating Hero Section + Quick Actions + Trust Strip
        if (query.isBlank()) {
            item {
                HomeQuickActionsRow(
                    onScreenTap = { onBookRepair("srv_display") },
                    onBatteryTap = { onBookRepair("srv_battery") },
                    onDiagnoseTap = onOpenDiagnosis,
                    onExpressTap = { onBookRepair(null) },
                    modifier = Modifier.padding(horizontal = 20.dp)
                )
            }
            item {
                HomeHeroShowcase(
                    onBookRepair = { onBookRepair(null) },
                    onExploreServices = onExploreServices,
                    modifier = Modifier.padding(horizontal = 20.dp)
                )
            }
            item {
                HomeTrustStatsStrip(
                    modifier = Modifier.padding(horizontal = 20.dp)
                )
            }
        }

        // 4. Live Active Booking Pill
        val activeBooking = uiState.activeBooking
        if (activeBooking != null && query.isBlank()) {
            item {
                ActiveBookingBanner(
                    booking = activeBooking,
                    onClick = onOpenBookingsTab,
                    modifier = Modifier.padding(horizontal = 20.dp)
                )
            }
        }

        // 5. 3D Service Categories Preview
        item {
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                FixoraSectionHeader(
                    eyebrow = "3D PRECISION LAB",
                    title = if (query.isBlank()) "Signature Services" else "Matching Services",
                    actionLabel = "All 8",
                    onAction = onExploreServices,
                    modifier = Modifier.padding(horizontal = 20.dp)
                )
                if (filteredServices.isEmpty()) {
                    Text(
                        text = "No service matched \"$query\". Try Display, Battery, or Camera.",
                        style = MaterialTheme.typography.bodyMedium.copy(color = MistText),
                        modifier = Modifier.padding(horizontal = 20.dp)
                    )
                } else {
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 20.dp),
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        items(filteredServices, key = { it.id }) { service ->
                            CompactServiceCard3D(
                                service = service,
                                onClick = { onBookRepair(service.id) }
                            )
                        }
                    }
                }
            }
        }

        // 6. Interactive Diagnosis Teaser Card
        if (query.isBlank()) {
            item {
                GlassCard(
                    onClick = onOpenDiagnosis,
                    highlightAccent = PurpleAccent,
                    shape = RoundedCornerShape(26.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp)
                        .testTag("home_diagnosis_card")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(58.dp)
                                .clip(RoundedCornerShape(18.dp))
                                .background(Brush.linearGradient(listOf(PurpleAccent, ElectricBlue))),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Radar,
                                contentDescription = "Interactive 3D Diagnosis",
                                tint = PremiumWhite,
                                modifier = Modifier.size(30.dp)
                            )
                        }
                        Spacer(Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            GlowingTagChip(label = "INTERACTIVE 3D", accent = NeonCyan)
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = "Tap-To-Diagnose Scanner",
                                style = MaterialTheme.typography.titleMedium.copy(color = PremiumWhite)
                            )
                            Text(
                                text = "Select Display, Camera, Battery or Port on our 3D phone for instant cost & time.",
                                style = MaterialTheme.typography.bodySmall.copy(color = MistText),
                                maxLines = 2
                            )
                        }
                        Spacer(Modifier.width(6.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                            contentDescription = null,
                            tint = NeonCyan,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }

        // 7. Brand Selection 3D Carousel (10 Brands)
        item {
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                FixoraSectionHeader(
                    eyebrow = "10 GLOBAL FLAGSHIPS",
                    title = "Choose Your Brand",
                    actionLabel = "Browse",
                    onAction = { onSelectBrand(brands.first().id) },
                    modifier = Modifier.padding(horizontal = 20.dp)
                )
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(brands, key = { it.id }) { brand ->
                        BrandTile3D(
                            brand = brand,
                            onClick = { onSelectBrand(brand.id) }
                        )
                    }
                }
            }
        }

        // 8. Certified Technicians Roster
        if (query.isBlank()) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    FixoraSectionHeader(
                        eyebrow = "LEVEL-4 SPECIALISTS",
                        title = "Top Doorstep Experts",
                        modifier = Modifier.padding(horizontal = 20.dp)
                    )
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 20.dp),
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        items(technicians, key = { it.id }) { tech ->
                            GlassCard(
                                onClick = { onOpenTechnician(tech.id) },
                                highlightAccent = tech.badgeColor,
                                shape = RoundedCornerShape(24.dp),
                                modifier = Modifier
                                    .width(236.dp)
                                    .testTag("home_tech_${tech.id}")
                            ) {
                                Row(
                                    modifier = Modifier.padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(56.dp)
                                            .clip(RoundedCornerShape(16.dp))
                                            .border(1.dp, tech.badgeColor.copy(alpha = 0.65f), RoundedCornerShape(16.dp))
                                    ) {
                                        Image(
                                            painter = painterResource(id = R.drawable.img_light_tech_clean_1797748998961),
                                            contentDescription = tech.name,
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier.fillMaxSize()
                                        )
                                    }
                                    Spacer(Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Text(
                                                text = tech.name,
                                                style = MaterialTheme.typography.titleSmall.copy(color = PremiumWhite),
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                                modifier = Modifier.weight(1f, fill = false)
                                            )
                                            Spacer(Modifier.width(4.dp))
                                            Icon(
                                                imageVector = Icons.Rounded.Verified,
                                                contentDescription = "Verified",
                                                tint = NeonCyan,
                                                modifier = Modifier.size(14.dp)
                                            )
                                        }
                                        Text(
                                            text = "${tech.experienceYears} yrs • ${tech.completedRepairs} fixes",
                                            style = MaterialTheme.typography.labelSmall.copy(color = MistText),
                                            maxLines = 1
                                        )
                                        Spacer(Modifier.height(6.dp))
                                        RatingPill(rating = tech.rating)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // 9. Why FIXORA Promise Showcase
        if (query.isBlank()) {
            item {
                GlassCard(
                    highlightAccent = ElectricBlue,
                    shape = RoundedCornerShape(28.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp)
                ) {
                    Box {
                        GlassSheenOverlay(alpha = 0.22f, durationMs = 5200)
                        Column(
                            modifier = Modifier.padding(20.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            GlowingTagChip(label = "THE FIXORA PROMISE", accent = ElectricBlue)
                            Text(
                                text = "Crafted like the hardware we restore.",
                                style = MaterialTheme.typography.titleLarge.copy(
                                    color = PremiumWhite,
                                    fontWeight = FontWeight.Bold
                                )
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                PromiseChip(Icons.Rounded.VerifiedUser, "OEM Grade", "Zero replicas", Modifier.weight(1f))
                                PromiseChip(Icons.Rounded.Verified, "Data Safe", "No wipe needed", Modifier.weight(1f))
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                PromiseChip(Icons.Rounded.AutoAwesome, "Laser Lab", "Factory seal", Modifier.weight(1f))
                                PromiseChip(Icons.Rounded.LocalShipping, "Safe Vault", "Insured return", Modifier.weight(1f))
                            }
                        }
                    }
                }
            }
        }
    }

    // Location selector sheet
    if (showLocationSheet) {
        ModalBottomSheet(
            onDismissRequest = { showLocationSheet = false },
            sheetState = rememberModalBottomSheetState(),
            containerColor = DeepNavy,
            contentColor = PremiumWhite
        ) {
            Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp)) {
                Text("Select Service Area", style = MaterialTheme.typography.headlineMedium.copy(color = PremiumWhite))
                Spacer(Modifier.height(6.dp))
                Text("Doorstep repair vans & flagship labs near you.", style = MaterialTheme.typography.bodyMedium.copy(color = MistText))
                Spacer(Modifier.height(16.dp))
                FixoraSeedData.availableLocations.forEach { loc ->
                    val selected = loc == uiState.selectedLocation
                    Surface(
                        color = if (selected) ElectricBlue.copy(alpha = 0.22f) else ObsidianSurface,
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, if (selected) NeonCyan else GlassBorder),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 5.dp)
                            .clickable {
                                onSelectLocation(loc)
                                showLocationSheet = false
                            }
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = if (selected) Icons.Rounded.CheckCircle else Icons.Rounded.LocationOn,
                                contentDescription = null,
                                tint = if (selected) NeonCyan else MistText
                            )
                            Spacer(Modifier.width(12.dp))
                            Text(loc, style = MaterialTheme.typography.titleMedium.copy(color = PremiumWhite))
                        }
                    }
                }
                Spacer(Modifier.height(22.dp))
            }
        }
    }

    // Notifications sheet
    if (showNotifSheet) {
        ModalBottomSheet(
            onDismissRequest = {
                onMarkNotificationsRead()
                showNotifSheet = false
            },
            sheetState = rememberModalBottomSheetState(),
            containerColor = DeepNavy,
            contentColor = PremiumWhite
        ) {
            Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp)) {
                Text("Live Alerts", style = MaterialTheme.typography.headlineMedium.copy(color = PremiumWhite))
                Spacer(Modifier.height(14.dp))
                uiState.notifications.forEach { note ->
                    GlassCard(
                        shape = RoundedCornerShape(18.dp),
                        highlightAccent = if (note.isUnread) NeonCyan else null,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 5.dp)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = note.title,
                                    style = MaterialTheme.typography.titleSmall.copy(color = PremiumWhite),
                                    modifier = Modifier.weight(1f)
                                )
                                Text(
                                    text = note.timeAgo,
                                    style = MaterialTheme.typography.labelSmall.copy(color = NeonCyan)
                                )
                            }
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = note.body,
                                style = MaterialTheme.typography.bodySmall.copy(color = MistText)
                            )
                        }
                    }
                }
                Spacer(Modifier.height(22.dp))
            }
        }
    }
}

@Composable
private fun HomeHeroShowcase(
    onBookRepair: () -> Unit,
    onExploreServices: () -> Unit,
    modifier: Modifier = Modifier
) {
    val infinite = rememberInfiniteTransition(label = "hero_float")
    val bob by infinite.animateFloat(
        initialValue = -5f,
        targetValue = 5f,
        animationSpec = infiniteRepeatable(
            animation = tween(2900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "bob"
    )

    GlassCard(
        shape = RoundedCornerShape(32.dp),
        borderWidth = 1.2.dp,
        highlightAccent = ElectricBlue,
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp)
        ) {
            // 3D Hero Stage
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(248.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .background(Color(0xFFF4F7FC))
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_light_hero_1797748968225),
                    contentDescription = "Floating 3D smartphone with glowing pedestal and precision tools",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            translationY = bob
                            scaleX = 1.04f
                            scaleY = 1.04f
                        }
                )
                ScanningLaserOverlay(color = NeonCyan.copy(alpha = 0.65f), durationMs = 3100)
                GlassSheenOverlay(alpha = 0.34f, durationMs = 4200)

                // Floating micro badges representing precision tools & parts
                Surface(
                    color = Color(0xF0FFFFFF),
                    shape = RoundedCornerShape(50),
                    border = BorderStroke(1.dp, NeonCyan.copy(alpha = 0.5f)),
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(12.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        PulsingStatusDot(color = EmeraldSuccess, modifier = Modifier.size(10.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("45-MIN EXPRESS", style = MaterialTheme.typography.labelSmall.copy(color = PremiumWhite))
                    }
                }

                Surface(
                    color = Color(0xF0FFFFFF),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, PurpleAccent.copy(alpha = 0.55f)),
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(12.dp)
                        .offset { IntOffset(0, (-bob * 0.7f).roundToInt()) }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            tint = NeonCyan,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text("OEM GRADE", style = MaterialTheme.typography.labelSmall.copy(color = NeonCyan))
                    }
                }
            }

            Spacer(Modifier.height(18.dp))

            Text(
                text = "Your Device Deserves Expert Care.",
                style = MaterialTheme.typography.headlineLarge.copy(
                    color = PremiumWhite,
                    fontWeight = FontWeight.Bold
                )
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = "Premium repairs. Trusted experts. Zero hassle.",
                style = MaterialTheme.typography.bodyMedium.copy(color = MistText)
            )
            Spacer(Modifier.height(18.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                FixoraPrimaryButton(
                    text = "Book A Repair",
                    onClick = onBookRepair,
                    leadingIcon = Icons.Rounded.Build,
                    trailingIcon = null,
                    testTag = "hero_book_repair_button",
                    modifier = Modifier.weight(1f)
                )
                FixoraGlassButton(
                    text = "Services",
                    onClick = onExploreServices,
                    testTag = "hero_explore_services_button",
                    modifier = Modifier.weight(0.76f)
                )
            }
        }
    }
}

@Composable
private fun ActiveBookingBanner(
    booking: RepairBooking,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    GlassCard(
        onClick = onClick,
        highlightAccent = NeonCyan,
        shape = RoundedCornerShape(22.dp),
        modifier = modifier
            .fillMaxWidth()
            .testTag("home_active_booking_banner")
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    PulsingStatusDot(color = NeonCyan, modifier = Modifier.size(10.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "LIVE REPAIR • ${booking.bookingId}",
                        style = MaterialTheme.typography.labelSmall.copy(color = NeonCyan)
                    )
                }
                Text(
                    text = booking.etaText,
                    style = MaterialTheme.typography.labelMedium.copy(color = EmeraldSuccess)
                )
            }
            Spacer(Modifier.height(8.dp))
            Text(
                text = "${booking.modelName} — ${booking.statusLabel}",
                style = MaterialTheme.typography.titleSmall.copy(color = PremiumWhite),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(10.dp))
            LinearProgressIndicator(
                progress = { booking.progressFraction },
                color = NeonCyan,
                trackColor = Color(0xFFDFE8F7),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(50))
            )
        }
    }
}

@Composable
private fun CompactServiceCard3D(
    service: ServiceCategory,
    onClick: () -> Unit
) {
    GlassCard(
        onClick = onClick,
        highlightAccent = service.accentHex,
        shape = RoundedCornerShape(24.dp),
        modifier = Modifier
            .width(172.dp)
            .testTag("home_service_${service.id}")
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(104.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(Color(0xFFEEF3FC)),
                contentAlignment = Alignment.Center
            ) {
                ServiceArtwork3D(
                    kind = service.kind,
                    modifier = Modifier.size(92.dp)
                )
            }
            Spacer(Modifier.height(12.dp))
            Text(
                text = service.name,
                style = MaterialTheme.typography.titleSmall.copy(color = PremiumWhite),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = service.turnaroundMinutes,
                style = MaterialTheme.typography.labelSmall.copy(color = MistText)
            )
            Spacer(Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "From $${service.startingPrice}",
                    style = MaterialTheme.typography.labelMedium.copy(color = service.accentHex)
                )
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                    contentDescription = "Explore ${service.name}",
                    tint = PremiumWhite,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}
