package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Computer
import androidx.compose.material.icons.rounded.DeveloperBoard
import androidx.compose.material.icons.rounded.Keyboard
import androidx.compose.material.icons.rounded.LaptopMac
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.ThumbUp
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.draw.clip
import coil.compose.AsyncImage
import com.example.ui.components.GlassCard
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.GlassBorder
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.graphics.graphicsLayer
import com.example.R
import com.example.model.QuickCategoryItem
import com.example.ui.components.AruStickerMapper
import com.example.ui.components.glossyShineSweep
import com.example.ui.components.tactileClickable
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.MistText
import com.example.ui.theme.PremiumWhite
import com.example.ui.theme.PureWhiteInk
import com.example.ui.theme.PurpleAccent
import com.example.ui.theme.SlateMuted
import com.example.viewmodel.FixoraUiState

@Composable
fun ServicesScreen(
    state: FixoraUiState,
    onSearchChange: (String) -> Unit,
    onSelectCategory: (String) -> Unit,
    onOpenDiagnosis: () -> Unit,
    onBookService: (String) -> Unit,
    onOpenCustomProblem: () -> Unit = {}
) {
    val categories = remember(state.activeServices) {
        listOf("All", "Popular", "Recommended") + state.activeServices.map { it.category }.distinct()
    }
    val filtered = remember(state.activeServices, state.selectedServiceCategory, state.searchQuery) {
        state.activeServices.filter { srv ->
            val matchesCat = when (state.selectedServiceCategory) {
                "All" -> true
                "Popular" -> srv.isPopular
                "Recommended" -> srv.isRecommended
                else -> srv.category == state.selectedServiceCategory
            }
            val matchesQuery = state.searchQuery.isBlank() ||
                srv.name.contains(state.searchQuery, ignoreCase = true) ||
                srv.shortDesc.contains(state.searchQuery, ignoreCase = true) ||
                srv.category.contains(state.searchQuery, ignoreCase = true)
            matchesCat && matchesQuery
        }
    }
    val rows = remember(filtered) { filtered.chunked(2) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Clean header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "SERVICES",
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = ElectricBlue,
                            fontWeight = FontWeight.SemiBold
                        )
                    )
                    Text(
                        text = if (state.activeServices.isNotEmpty()) "${state.activeServices.size} Live Repairs" else "Service Catalog",
                        style = MaterialTheme.typography.headlineMedium.copy(
                            color = PremiumWhite,
                            fontWeight = FontWeight.Bold
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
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
                        border = BorderStroke(1.2.dp, Color.White.copy(alpha = 0.85f)),
                        modifier = Modifier
                            .testTag("services_header_diagnose_button")
                            .tactileClickable(scaleDown = 0.94f, strongHaptic = true, onClick = onOpenDiagnosis)
                    ) {
                        Row(
                            modifier = Modifier
                                .background(Brush.horizontalGradient(listOf(ElectricBlue, PurpleAccent)))
                                .glossyShineSweep(durationMs = 2200, maxAlpha = 0.55f)
                                .padding(horizontal = 15.dp, vertical = 9.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                "Diagnose",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    color = PureWhiteInk,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            )
                            Spacer(Modifier.width(4.dp))
                            Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null, tint = PureWhiteInk, modifier = Modifier.size(15.dp))
                        }
                    }
                }
            }
        }

        // PROMINENT COLORFUL 3D CUSTOM PROBLEM BUTTON (opens dedicated CustomProblemScreen)
        item {
            CustomProblemCtaCard(
                feeAmount = state.customProblemFee,
                onClick = onOpenCustomProblem
            )
        }

        // Clean search bar
        item {
            OutlinedTextField(
                value = state.searchQuery,
                onValueChange = onSearchChange,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("services_search_input"),
                placeholder = {
                    Text("Search display, battery, hinge, SSD...", style = MaterialTheme.typography.bodyMedium.copy(color = SlateMuted))
                },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = "Search", tint = MistText) },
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

        // Crisp flat filter chips
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(categories) { cat ->
                    val selected = cat == state.selectedServiceCategory
                    val icon: ImageVector = when (cat) {
                        "All" -> Icons.Rounded.Apps
                        "Popular" -> Icons.Rounded.Star
                        "Recommended" -> Icons.Rounded.ThumbUp
                        "Display" -> Icons.Rounded.LaptopMac
                        "Input" -> Icons.Rounded.Keyboard
                        "Board Lab" -> Icons.Rounded.DeveloperBoard
                        "Upgrades" -> Icons.Rounded.Memory
                        "Software" -> Icons.Rounded.Computer
                        else -> Icons.Rounded.Tune
                    }
                    Box(modifier = Modifier.padding(bottom = 2.dp)) {
                        Surface(
                            color = if (selected) Color(0xFF3E1486) else Color(0xFF8B7EC8).copy(alpha = 0.34f),
                            shape = RoundedCornerShape(50),
                            modifier = Modifier
                                .matchParentSize()
                                .graphicsLayer { translationY = 2.5.dp.toPx() }
                        ) {}
                        Surface(
                            color = if (selected) Color.Transparent else Color(0xFAFFFFFF),
                            shape = RoundedCornerShape(50),
                            border = BorderStroke(1.2.dp, if (selected) Color.White.copy(alpha = 0.85f) else Color(0xFFD8D7F8)),
                            modifier = Modifier
                                .testTag("service_filter_$cat")
                                .tactileClickable(scaleDown = 0.94f, onClick = { onSelectCategory(cat) })
                        ) {
                            Row(
                                modifier = Modifier
                                    .then(
                                        if (selected) {
                                            Modifier
                                                .background(Brush.horizontalGradient(listOf(ElectricBlue, PurpleAccent)))
                                                .glossyShineSweep(durationMs = 2300, maxAlpha = 0.52f)
                                        } else Modifier.glossyShineSweep(durationMs = 3600, maxAlpha = 0.30f)
                                    )
                                    .padding(horizontal = 13.dp, vertical = 9.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = icon,
                                    contentDescription = null,
                                    tint = if (selected) PureWhiteInk else MistText,
                                    modifier = Modifier.size(15.dp)
                                )
                                Spacer(Modifier.width(5.dp))
                                Text(
                                    text = cat,
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        color = if (selected) PureWhiteInk else PremiumWhite,
                                        fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.SemiBold
                                    )
                                )
                            }
                        }
                    }
                }
            }
        }

        // Clean 3D Fault Scanner card
        item {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(92.dp)
                    .testTag("services_diagnosis_prompt")
                    .tactileClickable(scaleDown = 0.97f, strongHaptic = true, onClick = onOpenDiagnosis),
                shape = RoundedCornerShape(20.dp),
                color = Color(0xFFF3F0FF),
                border = BorderStroke(1.dp, PurpleAccent.copy(alpha = 0.18f))
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    Image(
                        painter = painterResource(R.drawable.img_scan_banner_1797753925665),
                        contentDescription = "Interactive 3D laptop fault scanner banner",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.horizontalGradient(
                                    0.0f to Color.Transparent,
                                    0.32f to Color(0xE0F3F0FF),
                                    1.0f to Color(0xF5F3F0FF)
                                )
                            )
                    )
                    Image(
                        painter = painterResource(R.drawable.sticker_ai_scanner),
                        contentDescription = "AI 3D Fault Scanner",
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .align(Alignment.CenterStart)
                            .padding(start = 10.dp)
                            .size(82.dp)
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(start = 104.dp, end = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Not sure what's wrong?",
                                style = MaterialTheme.typography.titleSmall.copy(color = PremiumWhite, fontWeight = FontWeight.SemiBold),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "Run our 3D Fault Scanner",
                                style = MaterialTheme.typography.labelSmall.copy(color = MistText),
                                maxLines = 1
                            )
                        }
                        Surface(
                            color = Color.Transparent,
                            shape = RoundedCornerShape(50),
                            shadowElevation = 6.dp,
                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.8f))
                        ) {
                            Text(
                                "Scan →",
                                style = MaterialTheme.typography.labelSmall.copy(color = PureWhiteInk, fontWeight = FontWeight.ExtraBold),
                                modifier = Modifier
                                    .background(Brush.horizontalGradient(listOf(ElectricBlue, PurpleAccent)))
                                    .glossyShineSweep(durationMs = 2200, maxAlpha = 0.55f)
                                    .padding(horizontal = 13.dp, vertical = 8.dp)
                            )
                        }
                    }
                }
            }
        }

        // Clean 2-column Service Grid
        items(rows, key = { pair -> pair.joinToString("_") { it.id } }) { pair ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .animateItem(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                pair.forEach { srv ->
                    LaptopServiceGridCard(
                        service = srv,
                        onBookClick = { onBookService(srv.id) },
                        modifier = Modifier.weight(1f)
                    )
                }
                if (pair.size == 1) Spacer(Modifier.weight(1f))
            }
        }

        if (filtered.isEmpty()) {
            if (state.activeServices.isEmpty()) {
                val quickShowcase = if (state.quickCategories.isNotEmpty()) {
                    state.quickCategories
                } else {
                    AruStickerMapper.defaultQuickShowcase.mapIndexed { idx, (label, _) ->
                        QuickCategoryItem(
                            id = "srv_showcase_$idx",
                            name = label,
                            subtitle = "Tap to diagnose & book",
                            iconUrl = "",
                            targetKind = label.uppercase()
                        )
                    }
                }
                val quickRows = quickShowcase.chunked(2)
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = "Quick Repair Categories",
                            style = MaterialTheme.typography.titleMedium.copy(
                                color = PremiumWhite,
                                fontWeight = FontWeight.Bold
                            )
                        )
                        Text(
                            text = "Tap any issue to run 3D scan or submit a custom request",
                            style = MaterialTheme.typography.labelSmall.copy(color = MistText)
                        )
                    }
                }
                items(quickRows) { pair ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        pair.forEach { cat ->
                            BigCategoryCard(
                                item = cat,
                                onClick = {
                                    val matching = state.activeServices.firstOrNull {
                                        it.name.contains(cat.name, ignoreCase = true) ||
                                            it.category.contains(cat.name, ignoreCase = true)
                                    }
                                    if (matching != null) onBookService(matching.id) else onOpenDiagnosis()
                                },
                                modifier = Modifier.weight(1f)
                            )
                        }
                        if (pair.size == 1) Spacer(Modifier.weight(1f))
                    }
                }
            } else {
                item {
                    Surface(
                        color = Color.White,
                        shape = RoundedCornerShape(18.dp),
                        border = BorderStroke(1.dp, Color(0xFFE6E9F2)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "No matching services",
                                style = MaterialTheme.typography.titleMedium.copy(color = PremiumWhite, fontWeight = FontWeight.SemiBold)
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = "Try clearing search or picking 'All'",
                                style = MaterialTheme.typography.bodySmall.copy(color = MistText)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CustomProblemCtaCard(
    feeAmount: Int,
    onClick: () -> Unit
) {
    Box(modifier = Modifier.fillMaxWidth().padding(bottom = 5.dp)) {
        Surface(
            modifier = Modifier
                .matchParentSize()
                .graphicsLayer { translationY = 5.dp.toPx() },
            shape = RoundedCornerShape(24.dp),
            color = Color(0xFF4C1D95),
            shadowElevation = 12.dp
        ) {}
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("services_open_custom_problem_button")
                .tactileClickable(scaleDown = 0.96f, strongHaptic = true, onClick = onClick),
            shape = RoundedCornerShape(24.dp),
            color = Color.Transparent,
            shadowElevation = 0.dp,
            border = BorderStroke(1.4.dp, Color.White.copy(alpha = 0.82f))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.linearGradient(
                            listOf(
                                Color(0xFF7C3AED),
                                ElectricBlue,
                                Color(0xFFEC4899)
                            )
                        )
                    )
                    .glossyShineSweep(durationMs = 2300, maxAlpha = 0.55f)
                    .padding(16.dp)
            ) {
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
                            .size(58.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(Color.White.copy(alpha = 0.24f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Image(
                            painter = painterResource(R.drawable.sticker_hardware_repair),
                            contentDescription = "Custom Problem",
                            contentScale = ContentScale.Fit,
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(3.dp)
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "Custom Problem",
                            style = MaterialTheme.typography.titleMedium.copy(
                                color = PureWhiteInk,
                                fontWeight = FontWeight.ExtraBold
                            )
                        )
                        Text(
                            text = "Upload 1–4 photos & describe issue",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = Color.White.copy(alpha = 0.92f)
                            )
                        )
                        Spacer(Modifier.height(4.dp))
                        Surface(
                            color = Color.White.copy(alpha = 0.22f),
                            shape = RoundedCornerShape(50)
                        ) {
                            Text(
                                text = "Assessment ₹$feeAmount • Tap to Open",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = PureWhiteInk,
                                    fontWeight = FontWeight.Bold
                                ),
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                            )
                        }
                    }
                }
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(Color.White),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                        contentDescription = "Open Custom Problem page",
                        tint = PurpleAccent,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
        }
        }
    }
}
