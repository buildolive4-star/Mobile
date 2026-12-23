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
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Notifications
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
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material.icons.rounded.Build
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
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
import com.example.ui.components.BrandTile3D
import com.example.ui.components.FixoraSectionHeader
import com.example.ui.components.GamingLaptopGlbViewer
import com.example.ui.components.GlassCard
import com.example.ui.components.InteractiveLaptop3D
import com.example.ui.components.tactileClickable
import com.example.ui.theme.CoralAlert
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.MistText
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
    on3DModelReady: () -> Unit = {}
) {
    var showLocationSheet by remember { mutableStateOf(false) }
    var showNotifSheet by remember { mutableStateOf(false) }
    var homeOrbitIdx by remember { mutableIntStateOf(0) }
    var reset3DSignal by remember { mutableIntStateOf(0) }

    val homeOrbits = remember {
        listOf(
            "Hero" to "-30deg 72deg 108%",
            "Front" to "0deg 76deg 102%",
            "Side" to "90deg 74deg 108%",
            "Back" to "180deg 70deg 106%"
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
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 96.dp),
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
                    actionLabel = if (state.activeServices.isNotEmpty()) "All ${state.activeServices.size}" else "Catalog",
                    onAction = onOpenServices
                )
                if (state.quickCategories.isNotEmpty()) {
                    DynamicQuickCategoryGrid(
                        items = state.quickCategories,
                        onItemClick = { cat ->
                            val matched = state.activeServices.firstOrNull {
                                it.kind.name.equals(cat.targetKind, ignoreCase = true) ||
                                    it.category.equals(cat.name, ignoreCase = true)
                            }
                            if (matched != null) onOpenBooking(matched.id) else onOpenServices()
                        }
                    )
                } else {
                    QuickActionGrid(
                        items = state.quickActions,
                        onActionClick = onQuickAction
                    )
                }
                Surface(
                    color = Color.Transparent,
                    shape = RoundedCornerShape(18.dp),
                    shadowElevation = 8.dp,
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.55f)),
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
                            .padding(horizontal = 14.dp, vertical = 13.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(Color.White.copy(alpha = 0.22f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Rounded.Build, contentDescription = "Custom issue", tint = PureWhiteInk, modifier = Modifier.size(18.dp))
                            }
                            Spacer(Modifier.width(10.dp))
                            Text(
                                text = "Custom Problem? Upload 1–4 photos",
                                style = MaterialTheme.typography.labelLarge.copy(
                                    color = PureWhiteInk,
                                    fontWeight = FontWeight.Bold
                                ),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Surface(
                            color = Color.White.copy(alpha = 0.24f),
                            shape = RoundedCornerShape(50)
                        ) {
                            Text(
                                text = "Open →",
                                style = MaterialTheme.typography.labelSmall.copy(color = PureWhiteInk, fontWeight = FontWeight.Bold),
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                            )
                        }
                    }
                }
            }
        }

        // 6. Direct Live 3D Studio Card (GLB loads automatically with NO launch button)
        item {
            GlassCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("home_3d_glb_showcase"),
                shape = RoundedCornerShape(24.dp),
                highlightAccent = PurpleAccent
            ) {
                Column(modifier = Modifier.fillMaxWidth().padding(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(
                                        Brush.linearGradient(listOf(PurpleAccent, ElectricBlue, Color(0xFFEC4899)))
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Rounded.ViewInAr, contentDescription = null, tint = PureWhiteInk, modifier = Modifier.size(20.dp))
                            }
                            Spacer(Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = "ARU 3D Studio",
                                    style = MaterialTheme.typography.titleSmall.copy(color = PremiumWhite, fontWeight = FontWeight.Bold)
                                )
                                Text(
                                    text = "Drag or pinch to spin live 360°",
                                    style = MaterialTheme.typography.labelSmall.copy(color = MistText)
                                )
                            }
                        }
                        Surface(
                            color = Color.Transparent,
                            shape = RoundedCornerShape(50),
                            shadowElevation = 4.dp,
                            modifier = Modifier.tactileClickable(scaleDown = 0.93f, onClick = onOpenDiagnosis)
                        ) {
                            Box(
                                modifier = Modifier
                                    .background(Brush.horizontalGradient(listOf(ElectricBlue, PurpleAccent)))
                                    .padding(horizontal = 12.dp, vertical = 7.dp)
                            ) {
                                Text(
                                    text = "Scan Faults",
                                    style = MaterialTheme.typography.labelSmall.copy(color = PureWhiteInk, fontWeight = FontWeight.Bold)
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(10.dp))

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(220.dp)
                            .clip(RoundedCornerShape(18.dp))
                            .background(
                                Brush.radialGradient(
                                    listOf(Color(0xFFDCEBFF), Color(0xFFF2E6FF), Color(0xFFFFEEF6))
                                )
                            )
                            .border(
                                1.dp,
                                Brush.linearGradient(
                                    listOf(ElectricBlue.copy(alpha = 0.25f), PurpleAccent.copy(alpha = 0.22f), Color(0xFFEC4899).copy(alpha = 0.18f))
                                ),
                                RoundedCornerShape(18.dp)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        GamingLaptopGlbViewer(
                            height = 220.dp,
                            autoRotate = homeOrbitIdx == 0,
                            interactive = true,
                            cameraOrbit = homeOrbits[homeOrbitIdx].second,
                            rotationSpeed = "20deg",
                            resetSignal = reset3DSignal,
                            accentColor = PurpleAccent,
                            onLoaded = on3DModelReady
                        )
                        Surface(
                            color = Color.White.copy(alpha = 0.94f),
                            shape = RoundedCornerShape(50),
                            shadowElevation = 4.dp,
                            border = BorderStroke(1.dp, PurpleAccent.copy(alpha = 0.25f)),
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(10.dp)
                                .tactileClickable(scaleDown = 0.92f) {
                                    homeOrbitIdx = 0
                                    reset3DSignal++
                                }
                        ) {
                            Text(
                                text = "Reset",
                                style = MaterialTheme.typography.labelSmall.copy(color = PurpleAccent, fontWeight = FontWeight.Bold),
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                            )
                        }
                    }

                    Spacer(Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        homeOrbits.forEachIndexed { idx, (label, _) ->
                            val isSel = idx == homeOrbitIdx
                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .tactileClickable(scaleDown = 0.93f, onClick = { homeOrbitIdx = idx }),
                                shape = RoundedCornerShape(12.dp),
                                color = if (isSel) Color.Transparent else Color(0xFFF3F1FC),
                                shadowElevation = if (isSel) 4.dp else 0.dp
                            ) {
                                Box(
                                    modifier = Modifier
                                        .then(
                                            if (isSel) Modifier.background(
                                                Brush.horizontalGradient(listOf(ElectricBlue, PurpleAccent))
                                            ) else Modifier
                                        )
                                        .padding(vertical = 8.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = label,
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            color = if (isSel) PureWhiteInk else PremiumWhite,
                                            fontWeight = FontWeight.Bold
                                        )
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // 7. Popular Repairs (2-col clean grid)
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
                    Surface(
                        color = PureWhiteInk,
                        shape = RoundedCornerShape(50),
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
                            modifier = Modifier.padding(horizontal = 15.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                "Book Repair",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    color = Color(0xFF0F172A),
                                    fontWeight = FontWeight.Bold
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
        return
    }

    val pagerState = rememberPagerState(pageCount = { banners.size })
    LaunchedEffect(banners.size) {
        if (banners.size <= 1) return@LaunchedEffect
        while (true) {
            delay(3000L)
            val next = (pagerState.currentPage + 1) % banners.size
            pagerState.animateScrollToPage(next)
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        HorizontalPager(
            state = pagerState,
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(16f / 9f)
                .clip(RoundedCornerShape(22.dp))
                .testTag("home_hero_carousel")
        ) { page ->
            val banner = banners[page]
            val isGlb = banner.mediaType.equals("GLB_3D", ignoreCase = true) ||
                banner.mediaUrl.lowercase().contains(".glb")
            Surface(
                modifier = Modifier.fillMaxSize(),
                shape = RoundedCornerShape(22.dp),
                color = Color(0xFF071746)
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    if (isGlb) {
                        GamingLaptopGlbViewer(
                            modifier = Modifier.fillMaxSize(),
                            height = 200.dp,
                            glbUrl = banner.mediaUrl,
                            autoRotate = true,
                            interactive = true,
                            showHintBadge = false,
                            accentColor = ElectricBlue
                        )
                    } else {
                        AsyncImage(
                            model = banner.mediaUrl,
                            contentDescription = banner.title.ifBlank { "Home banner ${page + 1}" },
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                    if (!isGlb && (banner.title.isNotBlank() || banner.subtitle.isNotBlank() || banner.ctaLabel.isNotBlank())) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.horizontalGradient(
                                        0.0f to Color(0xD9051238),
                                        0.55f to Color(0x660A2368),
                                        1.0f to Color.Transparent
                                    )
                                )
                        )
                    }
                    if (banner.title.isNotBlank() || banner.subtitle.isNotBlank() || banner.ctaLabel.isNotBlank()) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(14.dp),
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.fillMaxWidth(0.72f)) {
                                if (banner.subtitle.isNotBlank()) {
                                    Text(
                                        text = banner.subtitle,
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            color = Color(0xFF7DD3FC),
                                            fontWeight = FontWeight.SemiBold
                                        ),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                if (banner.title.isNotBlank()) {
                                    Text(
                                        text = banner.title,
                                        style = MaterialTheme.typography.titleLarge.copy(
                                            color = PureWhiteInk,
                                            fontWeight = FontWeight.Bold
                                        ),
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                            if (banner.ctaLabel.isNotBlank()) {
                                Surface(
                                    color = PureWhiteInk,
                                    shape = RoundedCornerShape(50),
                                    modifier = Modifier
                                        .testTag("hero_book_repair_button")
                                        .tactileClickable(scaleDown = 0.94f, strongHaptic = true, onClick = onBookClick)
                                ) {
                                    Text(
                                        text = banner.ctaLabel,
                                        style = MaterialTheme.typography.labelMedium.copy(
                                            color = Color(0xFF0F172A),
                                            fontWeight = FontWeight.Bold
                                        ),
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp)
                                    )
                                }
                            }
                        }
                    }
                    if (isGlb) {
                        Surface(
                            color = Color.Black.copy(alpha = 0.55f),
                            shape = RoundedCornerShape(50),
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(10.dp)
                        ) {
                            Text(
                                text = "3D",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold
                                ),
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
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
                            .width(if (active) 18.dp else 6.dp)
                            .clip(RoundedCornerShape(50))
                            .background(if (active) ElectricBlue else Color(0xFFD1D5DB))
                    )
                }
            }
        }
    }
}

@Composable
private fun DynamicQuickCategoryGrid(
    items: List<QuickCategoryItem>,
    onItemClick: (QuickCategoryItem) -> Unit
) {
    val rows = remember(items) { items.chunked(3) }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        rows.forEach { rowItems ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                rowItems.forEach { item ->
                    GlassCard(
                        modifier = Modifier
                            .weight(1f)
                            .testTag("quick_cat_${item.id}"),
                        shape = RoundedCornerShape(16.dp),
                        onClick = { onItemClick(item) }
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(10.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            if (item.iconUrl.isNotBlank()) {
                                AsyncImage(
                                    model = item.iconUrl,
                                    contentDescription = item.name,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .size(52.dp)
                                        .aspectRatio(1f)
                                        .clip(RoundedCornerShape(12.dp))
                                )
                            } else {
                                Box(
                                    modifier = Modifier
                                        .size(52.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(ElectricBlue.copy(alpha = 0.12f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Rounded.Build, contentDescription = item.name, tint = ElectricBlue, modifier = Modifier.size(24.dp))
                                }
                            }
                            Text(
                                text = item.name,
                                style = MaterialTheme.typography.labelMedium.copy(
                                    color = PremiumWhite,
                                    fontWeight = FontWeight.SemiBold
                                ),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                textAlign = TextAlign.Center
                            )
                            if (item.subtitle.isNotBlank()) {
                                Text(
                                    text = item.subtitle,
                                    style = MaterialTheme.typography.labelSmall.copy(color = MistText),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                }
                repeat(3 - rowItems.size) { Spacer(Modifier.weight(1f)) }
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
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            if (item.imageUrl.isNotBlank()) {
                                AsyncImage(
                                    model = item.imageUrl,
                                    contentDescription = item.title,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                )
                            }
                            Text(
                                text = item.title,
                                style = MaterialTheme.typography.titleSmall.copy(
                                    color = PremiumWhite,
                                    fontWeight = FontWeight.Bold
                                ),
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                            if (item.subtitle.isNotBlank()) {
                                Text(
                                    text = item.subtitle,
                                    style = MaterialTheme.typography.bodySmall.copy(color = MistText),
                                    maxLines = 3,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
                if (pair.size == 1) Spacer(Modifier.weight(1f))
            }
        }
    }
}
