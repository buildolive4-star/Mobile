package com.example.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.collectIsDraggedAsState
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
import androidx.compose.material.icons.rounded.Search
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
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
import com.example.ui.components.GlassCard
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
    onOpenAllCategories: () -> Unit = onOpenServices
) {
    var showLocationSheet by remember { mutableStateOf(false) }
    var showNotifSheet by remember { mutableStateOf(false) }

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
        contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 8.dp, bottom = 20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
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

        // 3. 16:9 Auto-Sliding Hero Image Carousel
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
                // Compact Custom Problem Shortcut CTA
                Surface(
                    color = Color.Transparent,
                    shape = RoundedCornerShape(14.dp),
                    shadowElevation = 2.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("home_custom_problem_shortcut")
                        .tactileClickable(scaleDown = 0.98f, onClick = onOpenCustomProblem)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Brush.horizontalGradient(listOf(ElectricBlue, PurpleAccent)))
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            Image(
                                painter = painterResource(R.drawable.sticker_hardware_repair),
                                contentDescription = "Custom issue",
                                contentScale = ContentScale.Fit,
                                modifier = Modifier.size(34.dp)
                            )
                            Spacer(Modifier.width(10.dp))
                            Text(
                                text = "Custom Problem? Add photos",
                                style = MaterialTheme.typography.labelLarge.copy(
                                    color = PureWhiteInk,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 13.sp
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
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = PureWhiteInk,
                                    fontWeight = FontWeight.SemiBold
                                ),
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                            )
                        }
                    }
                }
            }
        }

        // 5. Compact Quick Fault Diagnosis Card (replaces heavy 3D GLB WebView)
        item {
            GlassCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("home_diagnosis_banner"),
                shape = RoundedCornerShape(16.dp),
                highlightAccent = PurpleAccent,
                onClick = onOpenDiagnosis
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.horizontalGradient(
                                listOf(Color(0xFFF3F0FF), Color(0xFFFFFFFF))
                            )
                        )
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Image(
                        painter = painterResource(R.drawable.sticker_ai_scanner),
                        contentDescription = "Quick Fault Diagnosis",
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.size(54.dp)
                    )
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = "Quick Fault Diagnosis",
                            style = MaterialTheme.typography.titleSmall.copy(
                                color = PremiumWhite,
                                fontWeight = FontWeight.Bold
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "Pick your issue & get instant cost estimate",
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = MistText,
                                fontSize = 12.sp
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Surface(
                        color = Color.Transparent,
                        shape = RoundedCornerShape(50)
                    ) {
                        Row(
                            modifier = Modifier
                                .background(Brush.horizontalGradient(listOf(ElectricBlue, PurpleAccent)))
                                .padding(horizontal = 12.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AutoAwesome,
                                contentDescription = null,
                                tint = PureWhiteInk,
                                modifier = Modifier.size(13.dp)
                            )
                            Text(
                                text = "Check",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = PureWhiteInk,
                                    fontWeight = FontWeight.SemiBold
                                )
                            )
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
                    Surface(
                        color = PureWhiteInk,
                        shape = RoundedCornerShape(50),
                        modifier = Modifier
                            .testTag("hero_book_repair_button")
                            .tactileClickable(
                                rippleColor = ElectricBlue.copy(alpha = 0.2f),
                                scaleDown = 0.95f,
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
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }
                }
            }
        }
        return
    }

    val imageBanners = remember(banners) {
        banners.filter {
            it.mediaUrl.isNotBlank() &&
                !it.mediaType.equals("GLB_3D", ignoreCase = true) &&
                !it.mediaUrl.lowercase().contains(".glb")
        }
    }
    if (imageBanners.isEmpty()) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(16f / 9f)
                .clickable(onClick = onBookClick),
            shape = RoundedCornerShape(18.dp),
            color = Color(0xFFF3F0FF)
        ) {
            Image(
                painter = painterResource(R.drawable.img_aur_hero_banner_v2_1797757378033),
                contentDescription = "ARU laptop care banner",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        }
        return
    }

    val context = LocalContext.current
    val pagerState = rememberPagerState(pageCount = { imageBanners.size })
    val isDragged by pagerState.interactionSource.collectIsDraggedAsState()
    val scope = rememberCoroutineScope()
    val haptic = LocalHapticFeedback.current
    val slideEasing = remember { CubicBezierEasing(0.22f, 1f, 0.36f, 1f) }

    LaunchedEffect(imageBanners.size, pagerState.currentPage, isDragged) {
        if (imageBanners.size <= 1 || isDragged) return@LaunchedEffect
        delay(3_800L)
        val next = (pagerState.currentPage + 1) % imageBanners.size
        pagerState.animateScrollToPage(
            page = next,
            animationSpec = tween(durationMillis = 520, easing = slideEasing)
        )
    }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(16f / 9f)
                .clip(RoundedCornerShape(18.dp))
                .background(Color(0xFFF3F0FF))
                .testTag("home_hero_carousel")
        ) {
            HorizontalPager(
                state = pagerState,
                pageSpacing = 10.dp,
                beyondViewportPageCount = imageBanners.size.coerceAtMost(3),
                modifier = Modifier.fillMaxSize()
            ) { page ->
                val banner = imageBanners[page]
                val pageOffset = (pagerState.currentPage - page) + pagerState.currentPageOffsetFraction
                val absOffset = kotlin.math.abs(pageOffset).coerceIn(0f, 1f)

                Surface(
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            val scale = 1f - (absOffset * 0.04f)
                            scaleX = scale
                            scaleY = scale
                            alpha = 1f - (absOffset * 0.18f)
                        },
                    shape = RoundedCornerShape(18.dp),
                    color = Color(0xFFF3F0FF)
                ) {
                    val req = remember(banner.mediaUrl) {
                        ImageRequest.Builder(context)
                            .data(banner.mediaUrl)
                            .crossfade(220)
                            .build()
                    }
                    AsyncImage(
                        model = req,
                        contentDescription = banner.title.ifBlank { "Home banner ${page + 1}" },
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxSize()
                            .clickable(onClick = onBookClick)
                    )
                }
            }

            if (imageBanners.size > 1) {
                IconButton(
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        val prev = (pagerState.currentPage - 1 + imageBanners.size) % imageBanners.size
                        scope.launch {
                            pagerState.animateScrollToPage(
                                page = prev,
                                animationSpec = tween(durationMillis = 420, easing = slideEasing)
                            )
                        }
                    },
                    modifier = Modifier
                        .align(Alignment.CenterStart)
                        .testTag("hero_banner_prev")
                ) {
                    Surface(
                        color = Color(0xD8FFFFFF),
                        shape = CircleShape,
                        shadowElevation = 2.dp,
                        modifier = Modifier.size(30.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.ChevronLeft,
                                contentDescription = "Previous banner",
                                tint = Color(0xFF1E1B4B),
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }

                IconButton(
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        val next = (pagerState.currentPage + 1) % imageBanners.size
                        scope.launch {
                            pagerState.animateScrollToPage(
                                page = next,
                                animationSpec = tween(durationMillis = 420, easing = slideEasing)
                            )
                        }
                    },
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .testTag("hero_banner_next")
                ) {
                    Surface(
                        color = Color(0xD8FFFFFF),
                        shape = CircleShape,
                        shadowElevation = 2.dp,
                        modifier = Modifier.size(30.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.ChevronRight,
                                contentDescription = "Next banner",
                                tint = Color(0xFF1E1B4B),
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }
        }
        if (imageBanners.size > 1) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                imageBanners.indices.forEach { idx ->
                    val active = pagerState.currentPage == idx
                    val dotWidth by animateDpAsState(
                        targetValue = if (active) 20.dp else 6.dp,
                        animationSpec = tween(260, easing = slideEasing),
                        label = "dot_width_$idx"
                    )
                    val dotColor by animateColorAsState(
                        targetValue = if (active) PurpleAccent else Color(0xFFCFCBE0),
                        animationSpec = tween(220),
                        label = "dot_color_$idx"
                    )
                    Box(
                        modifier = Modifier
                            .padding(horizontal = 3.dp)
                            .height(6.dp)
                            .width(dotWidth)
                            .clip(RoundedCornerShape(50))
                            .background(dotColor)
                            .clickable {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                scope.launch {
                                    pagerState.animateScrollToPage(
                                        page = idx,
                                        animationSpec = tween(durationMillis = 420, easing = slideEasing)
                                    )
                                }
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
