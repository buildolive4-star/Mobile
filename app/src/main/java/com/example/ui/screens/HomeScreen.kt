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
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Mic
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.BookingStatus
import com.example.model.FixoraSeedData
import com.example.model.LaptopBrand
import com.example.model.LaptopService
import com.example.model.OfferItem
import com.example.model.QuickActionItem
import com.example.ui.components.BrandTile3D
import com.example.ui.components.FixoraSectionHeader
import com.example.ui.components.GamingLaptopGlbViewer
import com.example.ui.components.GlassCard
import com.example.ui.components.GlassSheenOverlay
import com.example.ui.components.PulsingStatusDot
import com.example.ui.components.ambient3DFloat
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
    onOpenOffers: () -> Unit,
    onOpenProfile: () -> Unit,
    onApplyOffer: (OfferItem) -> Unit,
    onOpenActiveTracking: (String) -> Unit
) {
    var showLocationSheet by remember { mutableStateOf(false) }
    var showNotifSheet by remember { mutableStateOf(false) }

    val filteredServices = remember(state.searchQuery, state.services) {
        if (state.searchQuery.isBlank()) state.services.take(4)
        else state.services.filter {
            it.name.contains(state.searchQuery, ignoreCase = true) ||
                it.category.contains(state.searchQuery, ignoreCase = true) ||
                it.shortDesc.contains(state.searchQuery, ignoreCase = true)
        }
    }
    val serviceRows = remember(filteredServices) { filteredServices.chunked(2) }
    val activeBooking = remember(state.bookings) {
        state.bookings.firstOrNull { it.status == BookingStatus.ACTIVE }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 6.dp, bottom = 104.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // 1. Sleek Brand Header (Shield Logo + FIXORA + Tagline + Notif Badge + Avatar)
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
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .shadow(10.dp, CircleShape, ambientColor = ElectricBlue.copy(alpha = 0.45f), spotColor = PurpleAccent.copy(alpha = 0.45f))
                            .clip(CircleShape)
                            .border(2.dp, Brush.linearGradient(listOf(Color(0xFFFDE047), ElectricBlue, PurpleAccent)), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Image(
                            painter = painterResource(R.drawable.ic_aur_logo),
                            contentDescription = "App logo",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                    Spacer(Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "AUR",
                            style = MaterialTheme.typography.headlineMedium.copy(
                                color = PremiumWhite,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 2.6.sp
                            )
                        )
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .clickable { showLocationSheet = true },
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Repair • Upgrade • Optimize",
                                style = MaterialTheme.typography.labelSmall.copy(color = MistText),
                                maxLines = 1
                            )
                            Spacer(Modifier.width(4.dp))
                            Icon(
                                imageVector = Icons.Rounded.KeyboardArrowDown,
                                contentDescription = "Change location",
                                tint = ElectricBlue,
                                modifier = Modifier.size(14.dp)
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
                            shadowElevation = 6.dp,
                            border = BorderStroke(1.dp, GlassBorder)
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
                        if (state.unreadCount > 0) {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .size(20.dp)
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
                                        fontSize = 10.sp
                                    )
                                )
                            }
                        }
                    }

                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .shadow(6.dp, CircleShape, ambientColor = ElectricBlue.copy(alpha = 0.28f))
                            .clip(CircleShape)
                            .border(2.dp, Brush.linearGradient(listOf(ElectricBlue, NeonCyan)), CircleShape)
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

        // 2. Crisp Pill Search Bar with Mic Icon
        item {
            OutlinedTextField(
                value = state.searchQuery,
                onValueChange = onSearchChange,
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(6.dp, RoundedCornerShape(50), ambientColor = ElectricBlue.copy(alpha = 0.14f))
                    .testTag("home_search_input"),
                placeholder = {
                    Text(
                        "Search laptop repair, battery, RAM, SSD...",
                        style = MaterialTheme.typography.bodyMedium.copy(color = SlateMuted),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                leadingIcon = {
                    Icon(Icons.Rounded.Search, contentDescription = "Search", tint = ElectricBlue)
                },
                trailingIcon = {
                    IconButton(onClick = onOpenDiagnosis) {
                        Icon(Icons.Rounded.Mic, contentDescription = "Quick diagnose", tint = ElectricBlue)
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(50),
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

        // 3. Royal-Blue 3D Extruded Commercial Hero Banner (Golden Yellow Book Repair CTA)
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(220.dp)
                    .ambient3DFloat(phaseOffset = 0f, amplitudeDp = 2.5f)
                    .shadow(
                        elevation = 22.dp,
                        shape = RoundedCornerShape(26.dp),
                        ambientColor = ElectricBlue.copy(alpha = 0.45f),
                        spotColor = NeonCyan.copy(alpha = 0.40f)
                    )
                    .clip(RoundedCornerShape(26.dp))
                    .background(Color(0xFF0A1D56))
                    .padding(bottom = 4.dp)
                    .clip(RoundedCornerShape(26.dp))
                    .background(Brush.linearGradient(listOf(Color(0xFF0A1D56), ElectricBlue, NeonCyan)))
                    .border(1.3.dp, Color.White.copy(alpha = 0.48f), RoundedCornerShape(26.dp))
            ) {
                Image(
                    painter = painterResource(R.drawable.img_hero_glow_laptop_1797753896132),
                    contentDescription = "Glowing 3D laptop with protective shield and precision tools",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                // Clean left-side vignette for ultra-sharp white/cyan typography contrast
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.horizontalGradient(
                                0.0f to Color(0xEB07143A),
                                0.50f to Color(0x9E0B256B),
                                1.0f to Color.Transparent
                            )
                        )
                )
                GlassSheenOverlay(durationMs = 5400, alpha = 0.14f)

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Surface(
                        color = Color.White.copy(alpha = 0.18f),
                        shape = RoundedCornerShape(50),
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.34f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Rounded.Bolt, contentDescription = null, tint = Color(0xFFFDE047), modifier = Modifier.size(14.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = "45-Min Doorstep Experts",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = PureWhiteInk,
                                    fontWeight = FontWeight.SemiBold
                                )
                            )
                        }
                    }

                    Column(modifier = Modifier.fillMaxWidth(0.64f)) {
                        Text(
                            text = "Your Laptop\nDeserves",
                            style = MaterialTheme.typography.headlineMedium.copy(
                                color = PureWhiteInk,
                                fontWeight = FontWeight.Bold,
                                lineHeight = 26.sp
                            )
                        )
                        Text(
                            text = "Expert Care",
                            style = MaterialTheme.typography.headlineLarge.copy(
                                color = Color(0xFF38BDF8),
                                fontWeight = FontWeight.Bold
                            )
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "Certified doorstep repairs. Genuine parts. Transparent pricing.",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = Color.White.copy(alpha = 0.88f)
                            ),
                            maxLines = 2
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Box(
                            modifier = Modifier
                                .height(42.dp)
                                .shadow(6.dp, RoundedCornerShape(50), ambientColor = Color(0xFFF59E0B))
                                .clip(RoundedCornerShape(50))
                                .background(Brush.horizontalGradient(listOf(Color(0xFFFDE047), Color(0xFFF59E0B))))
                                .testTag("hero_book_repair_button")
                                .clickable { onOpenBooking(null) }
                                .padding(horizontal = 16.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    "Book Repair",
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        color = Color(0xFF0F172A),
                                        fontWeight = FontWeight.Bold
                                    )
                                )
                                Spacer(Modifier.width(4.dp))
                                Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null, tint = Color(0xFF0F172A), modifier = Modifier.size(15.dp))
                            }
                        }
                        // Sleek subtle carousel indicator pills
                        Row(horizontalArrangement = Arrangement.spacedBy(5.dp), verticalAlignment = Alignment.CenterVertically) {
                            Box(Modifier.width(18.dp).height(5.dp).clip(RoundedCornerShape(50)).background(Color.White))
                            repeat(3) {
                                Box(Modifier.size(5.dp).clip(CircleShape).background(Color.White.copy(alpha = 0.45f)))
                            }
                        }
                    }
                }
            }
        }

        // 4. Live Active Booking Ribbon
        if (activeBooking != null) {
            item {
                GlassCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("home_live_booking_ribbon"),
                    shape = RoundedCornerShape(18.dp),
                    highlightAccent = ElectricBlue,
                    onClick = { onOpenActiveTracking(activeBooking.bookingId) }
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            Surface(
                                color = EmeraldSuccess.copy(alpha = 0.14f),
                                shape = RoundedCornerShape(50)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    PulsingStatusDot(color = EmeraldSuccess, sizeDp = 7.dp)
                                    Spacer(Modifier.width(4.dp))
                                    Text("LIVE", style = MaterialTheme.typography.labelSmall.copy(color = EmeraldSuccess, fontWeight = FontWeight.Bold))
                                }
                            }
                            Spacer(Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = activeBooking.laptopName,
                                    style = MaterialTheme.typography.titleSmall.copy(color = PremiumWhite, fontWeight = FontWeight.Bold),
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
                            color = ElectricBlue.copy(alpha = 0.12f),
                            shape = RoundedCornerShape(50),
                            border = BorderStroke(1.dp, ElectricBlue.copy(alpha = 0.30f))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Rounded.LocationOn, contentDescription = null, tint = ElectricBlue, modifier = Modifier.size(13.dp))
                                Spacer(Modifier.width(3.dp))
                                Text("Track →", style = MaterialTheme.typography.labelSmall.copy(color = ElectricBlue, fontWeight = FontWeight.Bold))
                            }
                        }
                    }
                }
            }
        }

        // 4b. Live Interactive 3D Gaming Laptop GLB Showcase Card with Angle Controls
        item {
            val homeOrbits = remember {
                listOf(
                    "Hero" to "-30deg 72deg 108%",
                    "Front" to "0deg 76deg 102%",
                    "Side" to "90deg 74deg 108%",
                    "Back" to "180deg 70deg 106%"
                )
            }
            var homeOrbitIdx by remember { mutableIntStateOf(0) }

            GlassCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("home_3d_glb_showcase"),
                shape = RoundedCornerShape(26.dp),
                highlightAccent = PurpleAccent,
                bevelDepthDp = 4.dp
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
                                    .size(36.dp)
                                    .shadow(6.dp, RoundedCornerShape(12.dp), ambientColor = PurpleAccent.copy(alpha = 0.45f))
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(Brush.linearGradient(listOf(ElectricBlue, PurpleAccent)))
                                    .border(1.dp, Color.White.copy(alpha = 0.5f), RoundedCornerShape(12.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.ViewInAr,
                                    contentDescription = null,
                                    tint = PureWhiteInk,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Spacer(Modifier.width(9.dp))
                            Column {
                                Text(
                                    text = "AUR 3D Laptop Studio",
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        color = PremiumWhite,
                                        fontWeight = FontWeight.Bold
                                    )
                                )
                                Text(
                                    text = "360° Live GLB • Drag or tap angle",
                                    style = MaterialTheme.typography.labelSmall.copy(color = MistText)
                                )
                            }
                        }
                        Surface(
                            color = PurpleAccent.copy(alpha = 0.14f),
                            shape = RoundedCornerShape(50),
                            border = BorderStroke(1.dp, PurpleAccent.copy(alpha = 0.35f)),
                            modifier = Modifier.clickable(onClick = onOpenDiagnosis)
                        ) {
                            Text(
                                text = "Scan 3D →",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = PurpleAccent,
                                    fontWeight = FontWeight.Bold
                                ),
                                modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp)
                            )
                        }
                    }

                    Spacer(Modifier.height(8.dp))

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(220.dp)
                            .clip(RoundedCornerShape(18.dp))
                            .border(1.dp, Color.White.copy(alpha = 0.85f), RoundedCornerShape(18.dp))
                            .background(
                                Brush.radialGradient(
                                    listOf(Color(0xFFDCEBFF), Color(0xFFF1E8FF), Color(0xFFFAF9FE))
                                )
                            )
                    ) {
                        GamingLaptopGlbViewer(
                            height = 220.dp,
                            autoRotate = homeOrbitIdx == 0,
                            interactive = true,
                            cameraOrbit = homeOrbits[homeOrbitIdx].second,
                            rotationSpeed = "22deg",
                            accentColor = PurpleAccent
                        )
                    }

                    Spacer(Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(7.dp)
                    ) {
                        homeOrbits.forEachIndexed { idx, (label, _) ->
                            val isSel = idx == homeOrbitIdx
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(34.dp)
                                    .shadow(if (isSel) 6.dp else 1.dp, RoundedCornerShape(11.dp), ambientColor = PurpleAccent.copy(alpha = 0.35f))
                                    .clip(RoundedCornerShape(11.dp))
                                    .background(
                                        if (isSel) Brush.horizontalGradient(listOf(ElectricBlue, PurpleAccent))
                                        else Brush.horizontalGradient(listOf(Color(0xFFF3F2FC), Color(0xFFF3F2FC)))
                                    )
                                    .border(1.dp, if (isSel) Color.White.copy(alpha = 0.45f) else GlassBorder, RoundedCornerShape(11.dp))
                                    .clickable { homeOrbitIdx = idx },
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

        // 5. Full-Color Glossy Quick Services (3x2)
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

        // 6. Photorealistic Popular Repairs (2-col grid)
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

        // 7. 4-Tile Colorful Feature Strip (3D Diagnosis, 24x7 Support, Warranty Assured, Trusted Service)
        item {
            HomeFeatureMiniStrip(
                onOpenDiagnosis = onOpenDiagnosis,
                onOpenSupport = onOpenSupport,
                onOpenOffers = onOpenOffers,
                onOpenTechnicians = onOpenTechnicians
            )
        }

        // 8. Brands Carousel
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

        // 9. Offers Carousel
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                FixoraSectionHeader(
                    eyebrow = "Exclusive Offers",
                    title = "Offers & Care Plans",
                    actionLabel = "See All",
                    onAction = onOpenOffers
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

        // 10. Trust Section
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                FixoraSectionHeader(
                    eyebrow = "The AUR Promise",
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
