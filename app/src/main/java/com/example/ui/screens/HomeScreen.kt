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
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.ViewInAr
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.model.HomeBanner
import com.example.model.LaptopBrand
import com.example.model.LaptopService
import com.example.model.OfferItem
import com.example.model.QuickActionItem
import com.example.model.QuickCategoryItem
import com.example.model.WhyChooseItem
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import com.example.ui.components.BrandTile3D
import com.example.ui.components.FixoraSectionHeader
import com.example.ui.components.GamingLaptopGlbViewer
import com.example.ui.components.GlassCard
import com.example.ui.components.glossyShineSweep
import com.example.ui.components.tactileClickable
import com.example.ui.theme.CoralAlert
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.MistText
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.PremiumWhite
import com.example.ui.theme.PureWhiteInk
import com.example.ui.theme.PurpleAccent
import com.example.ui.theme.SlateMuted
import com.example.viewmodel.FixoraUiState

/**
 * Clean, spacious, 120fps Home Screen inspired by Apple Store & Urban Company.
 * - Zero cluttered nested bevels or rainbow box noise
 * - Zero auto-loading WebView blocking scroll (live 360° GLB launches cleanly on tap!)
 * - Crisp hierarchy, generous breathing room, and tactile haptic feedback everywhere
 */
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
    onQuickAction: (QuickActionItem) -> Unit,
    onOpenTechnicians: () -> Unit,
    onOpenSupport: () -> Unit,
    onOpenOffers: () -> Unit,
    onOpenProfile: () -> Unit,
    onApplyOffer: (OfferItem) -> Unit,
    onOpenActiveTracking: (String) -> Unit,
    onOpenCustomProblem: () -> Unit = onOpenServices,
    onOpenAllCategories: () -> Unit = onOpenServices,
    on3DModelReady: () -> Unit = {}
) {
    var showLocationSheet by remember { mutableStateOf(false) }
    var showNotifSheet by remember { mutableStateOf(false) }
    var homeOrbitIdx by remember { mutableIntStateOf(0) }
    var reset3DSignal by remember { mutableIntStateOf(0) }
    val homeOrbits = remember {
        listOf(
            "Hero" to "-26deg 72deg auto",
            "Front" to "0deg 75deg auto",
            "Side" to "62deg 72deg auto",
            "Back" to "152deg 74deg auto"
        )
    }

    val filteredServices = remember(state.searchQuery, state.activeServices) {
        if (state.searchQuery.isBlank()) state.activeServices.take(4)
        else state.activeServices.filter {
            it.name.contains(state.searchQuery, ignoreCase = true) ||
                it.category.contains(state.searchQuery, ignoreCase = true) ||
                it.shortDesc.contains(state.searchQuery, ignoreCase = true)
        }
    }
    val serviceRows = remember(filteredServices) { filteredServices.chunked(2) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // 1. Minimal Brand Header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Image(
                        painter = painterResource(R.drawable.ic_aur_logo),
                        contentDescription = "ARU logo",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .border(1.5.dp, Color(0xFFEAB308), CircleShape)
                    )
                    Spacer(Modifier.width(10.dp))
                    Column {
                        Text(
                            text = state.storeName.ifBlank { "ARU" },
                            style = MaterialTheme.typography.titleLarge.copy(
                                color = PremiumWhite,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 2.sp
                            )
                        )
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .clickable { showLocationSheet = true },
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = state.selectedLocation.ifBlank { "Select service area" },
                                style = MaterialTheme.typography.labelSmall.copy(color = MistText),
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
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(modifier = Modifier.testTag("home_notifications_button")) {
                        Surface(
                            color = Color.White,
                            shape = CircleShape,
                            border = BorderStroke(1.dp, Color(0xFFE6E9F2))
                        ) {
                            IconButton(onClick = { showNotifSheet = true }) {
                                Icon(
                                    imageVector = Icons.Rounded.Notifications,
                                    contentDescription = "Notifications",
                                    tint = PremiumWhite,
                                    modifier = Modifier.size(21.dp)
                                )
                            }
                        }
                        if (state.unreadCount > 0) {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .size(18.dp)
                                    .clip(CircleShape)
                                    .background(CoralAlert)
                                    .border(1.5.dp, Color.White, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "${state.unreadCount}",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        color = PureWhiteInk,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 9.sp
                                    )
                                )
                            }
                        }
                    }

                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(ElectricBlue.copy(alpha = 0.14f))
                            .border(1.5.dp, Color(0xFFE6E9F2), CircleShape)
                            .testTag("home_profile_avatar")
                            .tactileClickable(scaleDown = 0.92f, onClick = onOpenProfile),
                        contentAlignment = Alignment.Center
                    ) {
                        if (!state.userPhotoUrl.isNullOrBlank()) {
                            AsyncImage(
                                model = state.userPhotoUrl,
                                contentDescription = "Open profile",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        } else {
                            val initial = state.userName.trim().firstOrNull()?.uppercaseChar()?.toString() ?: "U"
                            Text(
                                text = initial,
                                style = MaterialTheme.typography.titleMedium.copy(
                                    color = ElectricBlue,
                                    fontWeight = FontWeight.Bold
                                )
                            )
                        }
                    }
                }
            }
        }

        // 2. Clean Search Field
        item {
            OutlinedTextField(
                value = state.searchQuery,
                onValueChange = onSearchChange,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("home_search_input"),
                placeholder = {
                    Text(
                        "Search screen, battery, RAM, SSD...",
                        style = MaterialTheme.typography.bodyMedium.copy(color = SlateMuted),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                leadingIcon = {
                    Icon(Icons.Rounded.Search, contentDescription = "Search", tint = MistText)
                },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = Color.White,
                    unfocusedContainerColor = Color.White,
                    focusedBorderColor = ElectricBlue,
                    unfocusedBorderColor = Color(0xFFE6E9F2),
                    focusedTextColor = PremiumWhite,
                    unfocusedTextColor = PremiumWhite
                )
            )
        }

        // 3. 16:9 Auto-Sliding Hero Carousel (Images or Cloudinary 3D GLB, slides every 3s)
        item {
            HomeHeroCarousel16x9(
                banners = state.homeBanners,
                storeTagline = state.storeTagline,
                onBookClick = { onOpenBooking(null) }
            )
        }

        // 4. Clean 3x2 Quick Services (dynamic 1:1 icons from Admin when available + Custom option)
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                FixoraSectionHeader(
                    eyebrow = "Quick Services",
                    title = "What needs fixing?",
                    actionLabel = "View All",
                    onAction = onOpenAllCategories
                )
                DynamicQuickCategoryGrid(
                    items = state.quickCategories,
                    onItemClick = { cat ->
                        val matched = state.activeServices.firstOrNull {
                            it.kind.name.equals(cat.targetKind, ignoreCase = true) ||
                                it.category.equals(cat.name, ignoreCase = true)
                        }
                        if (matched != null) onOpenBooking(matched.id) else onOpenAllCategories()
                    }
                )
                // 3D Raised & Shining Custom Problem Shortcut CTA
                Box(modifier = Modifier.fillMaxWidth().padding(bottom = 4.dp)) {
                    Surface(
                        color = Color(0xFF5B189A),
                        shape = RoundedCornerShape(18.dp),
                        shadowElevation = 11.dp,
                        modifier = Modifier
                            .matchParentSize()
                            .graphicsLayer { translationY = 4.dp.toPx() }
                    ) {}
                    Surface(
                        color = Color.Transparent,
                        shape = RoundedCornerShape(18.dp),
                        shadowElevation = 0.dp,
                        border = BorderStroke(1.3.dp, Color.White.copy(alpha = 0.78f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("home_custom_problem_shortcut")
                            .tactileClickable(scaleDown = 0.97f, strongHaptic = true, onClick = onOpenCustomProblem)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    Brush.horizontalGradient(
                                        listOf(ElectricBlue, PurpleAccent, Color(0xFFEC4899))
                                    )
                                )
                                .glossyShineSweep(durationMs = 2400, maxAlpha = 0.50f)
                                .padding(horizontal = 14.dp, vertical = 13.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                Image(
                                    painter = painterResource(R.drawable.sticker_hardware_repair),
                                    contentDescription = "Custom issue",
                                    contentScale = ContentScale.Fit,
                                    modifier = Modifier.size(42.dp)
                                )
                                Spacer(Modifier.width(10.dp))
                                Text(
                                    text = "Custom Problem? Upload 1–4 photos",
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        color = PureWhiteInk,
                                        fontWeight = FontWeight.ExtraBold
                                    ),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Surface(
                                color = Color.White.copy(alpha = 0.28f),
                                shape = RoundedCornerShape(50),
                                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.65f))
                            ) {
                                Text(
                                    text = "Open →",
                                    style = MaterialTheme.typography.labelSmall.copy(color = PureWhiteInk, fontWeight = FontWeight.ExtraBold),
                                    modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        // 5. Interactive 3D Laptop Studio (Live GLB Model — Demon removed, laptop 3D active)
        item {
            GlassCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("home_3d_glb_showcase"),
                shape = RoundedCornerShape(24.dp),
                highlightAccent = PurpleAccent
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Surface(
                                    color = PurpleAccent,
                                    shape = RoundedCornerShape(50),
                                    shadowElevation = 4.dp
                                ) {
                                    Text(
                                        text = "ARU 3D STUDIO",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            color = PureWhiteInk,
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 9.sp,
                                            letterSpacing = 0.8.sp
                                        ),
                                        modifier = Modifier
                                            .glossyShineSweep(durationMs = 2600, maxAlpha = 0.45f)
                                            .padding(horizontal = 9.dp, vertical = 3.dp)
                                    )
                                }
                            }
                            Spacer(Modifier.height(3.dp))
                            Text(
                                text = "Interactive 3D Laptop Inspector",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    color = PremiumWhite,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            )
                        }

                        // 3D Shining Scan Faults CTA Pill
                        Box(modifier = Modifier.padding(bottom = 3.dp)) {
                            Surface(
                                color = Color(0xFF3E1486),
                                shape = RoundedCornerShape(50),
                                modifier = Modifier
                                    .matchParentSize()
                                    .graphicsLayer { translationY = 3.dp.toPx() }
                            ) {}
                            Surface(
                                color = Color.Transparent,
                                shape = RoundedCornerShape(50),
                                border = BorderStroke(1.1.dp, Color.White.copy(alpha = 0.80f)),
                                modifier = Modifier
                                    .testTag("home_3d_scan_cta")
                                    .tactileClickable(scaleDown = 0.94f, strongHaptic = true, onClick = onOpenDiagnosis)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .background(Brush.horizontalGradient(listOf(ElectricBlue, PurpleAccent)))
                                        .glossyShineSweep(durationMs = 2200, maxAlpha = 0.55f)
                                        .padding(horizontal = 12.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.AutoAwesome,
                                        contentDescription = null,
                                        tint = PureWhiteInk,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Text(
                                        text = "Scan Faults",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            color = PureWhiteInk,
                                            fontWeight = FontWeight.ExtraBold
                                        )
                                    )
                                }
                            }
                        }
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .background(
                                Brush.radialGradient(
                                    listOf(Color(0xFFE0EEFF), Color(0xFFF3EBFF), Color(0xFFFAF8FF))
                                )
                            )
                            .border(1.2.dp, Color.White, RoundedCornerShape(18.dp))
                    ) {
                        GamingLaptopGlbViewer(
                            modifier = Modifier.fillMaxWidth(),
                            height = 220.dp,
                            cameraOrbit = homeOrbits[homeOrbitIdx].second,
                            resetSignal = reset3DSignal,
                            showHintBadge = true,
                            accentColor = PurpleAccent,
                            onLoaded = on3DModelReady
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Reset 3D Pill
                        Surface(
                            color = Color.White,
                            shape = RoundedCornerShape(50),
                            border = BorderStroke(1.2.dp, ElectricBlue.copy(alpha = 0.45f)),
                            shadowElevation = 4.dp,
                            modifier = Modifier
                                .height(36.dp)
                                .tactileClickable(scaleDown = 0.93f) {
                                    homeOrbitIdx = 0
                                    reset3DSignal++
                                }
                        ) {
                            Row(
                                modifier = Modifier
                                    .glossyShineSweep(durationMs = 2800, maxAlpha = 0.40f)
                                    .padding(horizontal = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(Icons.Rounded.Refresh, contentDescription = "Reset 3D view", tint = ElectricBlue, modifier = Modifier.size(14.dp))
                                Text(
                                    text = "Reset",
                                    style = MaterialTheme.typography.labelSmall.copy(color = ElectricBlue, fontWeight = FontWeight.Bold)
                                )
                            }
                        }

                        homeOrbits.forEachIndexed { idx, (label, _) ->
                            val selected = homeOrbitIdx == idx
                            Box(modifier = Modifier.weight(1f).padding(bottom = 2.dp)) {
                                Surface(
                                    color = if (selected) Color(0xFF43168F) else Color(0xFF9E92D6).copy(alpha = 0.42f),
                                    shape = RoundedCornerShape(50),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(36.dp)
                                        .graphicsLayer { translationY = 2.5.dp.toPx() }
                                ) {}
                                Surface(
                                    color = if (selected) Color.Transparent else Color(0xF0FFFFFF),
                                    shape = RoundedCornerShape(50),
                                    border = BorderStroke(
                                        1.1.dp,
                                        if (selected) Color.White.copy(alpha = 0.85f) else ElectricBlue.copy(alpha = 0.30f)
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(36.dp)
                                        .tactileClickable(scaleDown = 0.94f) { homeOrbitIdx = idx }
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .then(
                                                if (selected) {
                                                    Modifier
                                                        .background(Brush.horizontalGradient(listOf(ElectricBlue, PurpleAccent)))
                                                        .glossyShineSweep(durationMs = 2200, maxAlpha = 0.55f)
                                                } else Modifier.glossyShineSweep(durationMs = 3400, maxAlpha = 0.32f)
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = label,
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                color = if (selected) PureWhiteInk else PremiumWhite,
                                                fontWeight = FontWeight.ExtraBold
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

        // 6. Popular Repairs (2-col clean grid)
        item {
            FixoraSectionHeader(
                eyebrow = "Popular Repairs",
                title = "Transparent Pricing",
                actionLabel = "View All",
                onAction = onOpenServices
            )
        }
        if (serviceRows.isEmpty()) {
            item {
                GlassCard(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp)) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Live service catalog awaiting Admin", style = MaterialTheme.typography.titleSmall.copy(color = PremiumWhite, fontWeight = FontWeight.SemiBold))
                        Spacer(Modifier.height(4.dp))
                        Text("Services uploaded in ARU Admin will appear here automatically. You can still book a custom repair.", style = MaterialTheme.typography.bodySmall.copy(color = MistText))
                    }
                }
            }
        } else {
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
        }

        // 8. Calm 4-Tile Strip
        item {
            HomeFeatureMiniStrip(
                onOpenDiagnosis = onOpenDiagnosis,
                onOpenSupport = onOpenSupport,
                onOpenOffers = onOpenOffers,
                onOpenTechnicians = onOpenTechnicians
            )
        }

        // 9. Brands Carousel
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                FixoraSectionHeader(
                    eyebrow = "Brands",
                    title = "Pick Your Laptop",
                    actionLabel = if (state.brands.isNotEmpty()) "All ${state.brands.size}" else "View All",
                    onAction = onOpenBrands
                )
                if (state.brands.isEmpty()) {
                    GlassCard(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp)) {
                        Text(
                            "Brands added by ARU Admin appear here live.",
                            style = MaterialTheme.typography.bodySmall.copy(color = MistText),
                            modifier = Modifier.padding(14.dp)
                        )
                    }
                } else {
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
        }

        // 10. Offers Carousel
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                FixoraSectionHeader(
                    eyebrow = "Offers",
                    title = "Deals & Care+",
                    actionLabel = "See All",
                    onAction = onOpenOffers
                )
                if (state.activeOffers.isEmpty()) {
                    GlassCard(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp)) {
                        Text(
                            "No active promo offers right now. Check back soon!",
                            style = MaterialTheme.typography.bodySmall.copy(color = MistText),
                            modifier = Modifier.padding(14.dp)
                        )
                    }
                } else {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        items(state.activeOffers, key = { it.id }) { offer ->
                            OfferMiniCarouselCard(
                                offer = offer,
                                onApply = { onApplyOffer(offer) }
                            )
                        }
                    }
                }
            }
        }

        // 11. Trust Grid / Admin-Managed "Why Choose Us"
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                FixoraSectionHeader(
                    eyebrow = "Why Choose Us",
                    title = "ARU Quality Promise"
                )
                if (state.whyChooseUs.isNotEmpty()) {
                    DynamicWhyChooseGrid(items = state.whyChooseUs)
                } else {
                    TrustGrid()
                }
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
                if (state.serviceAreas.isEmpty()) {
                    Text(
                        "Service areas will appear here once added in ARU Admin -> Catalog -> Support.",
                        style = MaterialTheme.typography.bodySmall.copy(color = MistText)
                    )
                } else {
                    state.serviceAreas.forEach { loc ->
                        val selected = loc == state.selectedLocation
                        Surface(
                            color = if (selected) ElectricBlue.copy(alpha = 0.10f) else Color(0xFFF7F8FC),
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
                if (state.notifications.isEmpty()) {
                    Text("No booking alerts or active offers yet.", style = MaterialTheme.typography.bodySmall.copy(color = MistText))
                } else {
                    state.notifications.forEach { notif ->
                        GlassCard(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            highlightAccent = if (notif.isUnread) ElectricBlue else null
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text(notif.title, style = MaterialTheme.typography.titleSmall.copy(color = PremiumWhite, fontWeight = FontWeight.SemiBold), modifier = Modifier.weight(1f))
                                    Text(notif.timeAgo, style = MaterialTheme.typography.labelSmall.copy(color = SlateMuted))
                                }
                                Spacer(Modifier.height(3.dp))
                                Text(notif.body, style = MaterialTheme.typography.bodySmall.copy(color = MistText))
                            }
                        }
                    }
                }
                Spacer(Modifier.height(16.dp))
            }
        }
    }
}

@Composable
private fun HomeHeroCarousel16x9(
    banners: List<HomeBanner>,
    storeTagline: String,
    onBookClick: () -> Unit
) {
    if (banners.isEmpty()) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(16f / 9f),
            shape = RoundedCornerShape(22.dp),
            shadowElevation = 4.dp,
            color = Color(0xFF071746)
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                Image(
                    painter = painterResource(R.drawable.img_aur_hero_banner_v2_1797757378033),
                    contentDescription = "ARU laptop care banner",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.horizontalGradient(
                                0.0f to Color(0xEB051238),
                                0.50f to Color(0x880A2368),
                                1.0f to Color.Transparent
                            )
                        )
                )
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.fillMaxWidth(0.64f)) {
                        Text(
                            text = storeTagline.ifBlank { "Doorstep Laptop Care" },
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = Color(0xFF7DD3FC),
                                fontWeight = FontWeight.SemiBold
                            )
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "Your Laptop,\nGood as New.",
                            style = MaterialTheme.typography.headlineSmall.copy(
                                color = PureWhiteInk,
                                fontWeight = FontWeight.Bold,
                                lineHeight = 25.sp
                            )
                        )
                    }
                    Box(modifier = Modifier.padding(bottom = 3.dp)) {
                        Surface(
                            color = Color(0xFF93C5FD),
                            shape = RoundedCornerShape(50),
                            modifier = Modifier
                                .matchParentSize()
                                .graphicsLayer { translationY = 3.dp.toPx() }
                        ) {}
                        Surface(
                            color = PureWhiteInk,
                            shape = RoundedCornerShape(50),
                            border = BorderStroke(1.2.dp, Color.White),
                            modifier = Modifier
                                .testTag("hero_book_repair_button")
                                .tactileClickable(
                                    rippleColor = ElectricBlue.copy(alpha = 0.2f),
                                    scaleDown = 0.94f,
                                    strongHaptic = true,
                                    onClick = onBookClick
                                )
                        ) {
                            Row(
                                modifier = Modifier
                                    .glossyShineSweep(durationMs = 2400, maxAlpha = 0.50f)
                                    .padding(horizontal = 16.dp, vertical = 9.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    "Book Repair",
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        color = Color(0xFF0F172A),
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                )
                                Spacer(Modifier.width(4.dp))
                                Icon(
                                    Icons.AutoMirrored.Rounded.ArrowForward,
                                    contentDescription = null,
                                    tint = Color(0xFF0F172A),
                                    modifier = Modifier.size(15.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
        return
    }

    val pagerState = rememberPagerState(pageCount = { banners.size })
    val scope = rememberCoroutineScope()
    val haptic = LocalHapticFeedback.current
    LaunchedEffect(banners, pagerState.currentPage) {
        if (banners.size <= 1) return@LaunchedEffect
        val current = banners.getOrNull(pagerState.currentPage)
        val currentIsGlb = current != null && (
            current.mediaType.equals("GLB_3D", ignoreCase = true) ||
                current.mediaUrl.lowercase().contains(".glb")
            )
        delay(if (currentIsGlb) 40_000L else 3_000L)
        val next = (pagerState.currentPage + 1) % banners.size
        pagerState.animateScrollToPage(next)
    }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(16f / 9f)
                .clip(RoundedCornerShape(22.dp))
                .testTag("home_hero_carousel")
        ) {
            HorizontalPager(
                state = pagerState,
                modifier = Modifier.fillMaxSize()
            ) { page ->
                val banner = banners[page]
                val isGlb = banner.mediaType.equals("GLB_3D", ignoreCase = true) ||
                    banner.mediaUrl.lowercase().contains(".glb")
                val parsedBgColor = remember(banner.bgColorHex) {
                    banner.bgColorHex.takeIf { it.isNotBlank() }?.let { hex ->
                        runCatching { Color(android.graphics.Color.parseColor(hex)) }.getOrNull()
                    }
                }
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    shape = RoundedCornerShape(22.dp),
                    color = parsedBgColor ?: Color(0xFF071746)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .clickable(onClick = onBookClick)
                    ) {
                        if (isGlb) {
                            GamingLaptopGlbViewer(
                                modifier = Modifier.fillMaxSize(),
                                height = 200.dp,
                                glbUrl = banner.mediaUrl,
                                backdropImageUrl = banner.bgImageUrl,
                                backdropColor = parsedBgColor,
                                backdropDrawableRes = R.drawable.bg_welcome_studio,
                                interactive = true,
                                autoRotate = true,
                                showHintBadge = false
                            )
                            Surface(
                                color = Color.White.copy(alpha = 0.94f),
                                shape = RoundedCornerShape(50),
                                border = BorderStroke(1.dp, NeonCyan.copy(alpha = 0.65f)),
                                shadowElevation = 4.dp,
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(10.dp)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .glossyShineSweep(durationMs = 3600, maxAlpha = 0.24f)
                                        .padding(horizontal = 9.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(Icons.Rounded.ViewInAr, contentDescription = null, tint = ElectricBlue, modifier = Modifier.size(12.dp))
                                    Text(
                                        text = "3D",
                                        style = MaterialTheme.typography.labelSmall.copy(color = ElectricBlue, fontWeight = FontWeight.ExtraBold)
                                    )
                                }
                            }
                        } else {
                            // Clean full-bleed 16:9 image banner — ZERO dark scrim or forced text overlay
                            AsyncImage(
                                model = banner.mediaUrl,
                                contentDescription = banner.title.ifBlank { "Home banner ${page + 1}" },
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                    }
                }
            }

            if (banners.size > 1) {
                IconButton(
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        val prev = (pagerState.currentPage - 1 + banners.size) % banners.size
                        scope.launch { pagerState.animateScrollToPage(prev) }
                    },
                    modifier = Modifier
                        .align(Alignment.CenterStart)
                        .padding(start = 2.dp)
                        .testTag("hero_banner_prev")
                ) {
                    Surface(
                        color = Color(0xDCFFFFFF),
                        shape = CircleShape,
                        border = BorderStroke(1.dp, ElectricBlue.copy(alpha = 0.55f)),
                        shadowElevation = 6.dp,
                        modifier = Modifier.size(30.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.ChevronLeft,
                                contentDescription = "Previous banner",
                                tint = Color(0xFF0F172A),
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }

                IconButton(
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        val next = (pagerState.currentPage + 1) % banners.size
                        scope.launch { pagerState.animateScrollToPage(next) }
                    },
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .padding(end = 2.dp)
                        .testTag("hero_banner_next")
                ) {
                    Surface(
                        color = Color(0xDCFFFFFF),
                        shape = CircleShape,
                        border = BorderStroke(1.dp, ElectricBlue.copy(alpha = 0.55f)),
                        shadowElevation = 6.dp,
                        modifier = Modifier.size(30.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.ChevronRight,
                                contentDescription = "Next banner",
                                tint = Color(0xFF0F172A),
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }
        }
        if (banners.size > 1) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                banners.indices.forEach { idx ->
                    val active = pagerState.currentPage == idx
                    Box(
                        modifier = Modifier
                            .padding(horizontal = 3.dp)
                            .height(6.dp)
                            .width(if (active) 20.dp else 6.dp)
                            .clip(RoundedCornerShape(50))
                            .background(if (active) ElectricBlue else Color(0xFFD1D5DB))
                            .clickable {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                scope.launch { pagerState.animateScrollToPage(idx) }
                            }
                    )
                }
            }
        }
    }
}

/**
 * Shows ONLY 1 single horizontal row of 3 large visual cards across the screen
 * (no second row stacked underneath). Users scroll left-to-right to see more categories.
 */
@Composable
private fun DynamicQuickCategoryGrid(
    items: List<QuickCategoryItem>,
    onItemClick: (QuickCategoryItem) -> Unit
) {
    val displayItems = remember(items) {
        if (items.isNotEmpty()) items
        else com.example.ui.components.AruStickerMapper.defaultQuickShowcase.mapIndexed { idx, (label, _) ->
            QuickCategoryItem(
                id = "default_$idx",
                name = label,
                subtitle = "",
                iconUrl = "",
                targetKind = label.uppercase()
            )
        }
    }

    androidx.compose.foundation.layout.BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
        val gap = 9.dp
        val cardWidth = (maxWidth - gap * 2f) / 3f
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(gap),
            modifier = Modifier.fillMaxWidth()
        ) {
            items(displayItems, key = { it.id }) { item ->
                BigCategoryCard(
                    item = item,
                    onClick = { onItemClick(item) },
                    compact = true,
                    modifier = Modifier.width(cardWidth)
                )
            }
        }
    }
}

@Composable
private fun DynamicWhyChooseGrid(items: List<WhyChooseItem>) {
    val rows = remember(items) { items.chunked(2) }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        rows.forEach { pair ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                pair.forEach { item ->
                    GlassCard(
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(22.dp),
                        highlightAccent = PurpleAccent
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            if (item.imageUrl.isNotBlank()) {
                                AsyncImage(
                                    model = item.imageUrl,
                                    contentDescription = item.title,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(104.dp)
                                        .clip(RoundedCornerShape(16.dp))
                                )
                            }
                            Text(
                                text = item.title,
                                style = MaterialTheme.typography.labelLarge.copy(
                                    color = PremiumWhite,
                                    fontWeight = FontWeight.ExtraBold
                                ),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
                if (pair.size == 1) Spacer(Modifier.weight(1f))
            }
        }
    }
}
