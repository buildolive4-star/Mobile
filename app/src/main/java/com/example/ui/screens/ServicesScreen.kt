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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.Computer
import androidx.compose.material.icons.rounded.DeveloperBoard
import androidx.compose.material.icons.rounded.Keyboard
import androidx.compose.material.icons.rounded.LaptopMac
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.ThumbUp
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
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
import com.example.ui.components.GlassSheenOverlay
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.MistText
import com.example.ui.theme.NeonCyan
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
    onBookService: (String) -> Unit
) {
    val categories = remember(state.services) {
        listOf("All", "Popular", "Recommended") + state.services.map { it.category }.distinct()
    }
    val filtered = remember(state.services, state.selectedServiceCategory, state.searchQuery) {
        state.services.filter { srv ->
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
        contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 8.dp, bottom = 104.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // 1. Vibrant Header matching Services mockup
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "SERVICE MARKETPLACE",
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = ElectricBlue,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.9.sp
                        )
                    )
                    Text(
                        text = "All 12 Laptop Repairs",
                        style = MaterialTheme.typography.headlineLarge.copy(
                            color = PremiumWhite,
                            fontWeight = FontWeight.Bold
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "Repair • Upgrade • Optimize",
                        style = MaterialTheme.typography.labelSmall.copy(color = MistText)
                    )
                }
                Box {
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .padding(top = 4.dp)
                            .shadow(10.dp, RoundedCornerShape(50), ambientColor = ElectricBlue.copy(alpha = 0.45f))
                            .clip(RoundedCornerShape(50))
                            .background(Color(0xFF0A4EB8))
                    )
                    Box(
                        modifier = Modifier
                            .padding(bottom = 4.dp)
                            .height(42.dp)
                            .clip(RoundedCornerShape(50))
                            .background(Brush.horizontalGradient(listOf(ElectricBlue, Color(0xFF0EA5E9))))
                            .border(1.2.dp, Color.White.copy(alpha = 0.65f), RoundedCornerShape(50))
                            .testTag("services_header_diagnose_button")
                            .clickable(onClick = onOpenDiagnosis)
                            .padding(horizontal = 15.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                "Diagnose",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    color = PureWhiteInk,
                                    fontWeight = FontWeight.Bold
                                )
                            )
                            Spacer(Modifier.width(4.dp))
                            Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null, tint = PureWhiteInk, modifier = Modifier.size(15.dp))
                        }
                    }
                }
            }
        }

        // 2. Pill Search Bar
        item {
            OutlinedTextField(
                value = state.searchQuery,
                onValueChange = onSearchChange,
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(6.dp, RoundedCornerShape(50), ambientColor = ElectricBlue.copy(alpha = 0.14f))
                    .testTag("services_search_input"),
                placeholder = {
                    Text(
                        "Search display, battery, hinge, SSD...",
                        style = MaterialTheme.typography.bodyMedium.copy(color = SlateMuted)
                    )
                },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = "Search", tint = ElectricBlue) },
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

        // 3. Icon-Enhanced Category Chips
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
                    Box {
                        Box(
                            modifier = Modifier
                                .matchParentSize()
                                .padding(top = 3.dp)
                                .shadow(if (selected) 8.dp else 4.dp, RoundedCornerShape(50), ambientColor = if (selected) ElectricBlue.copy(alpha = 0.42f) else Color.Black.copy(alpha = 0.08f))
                                .clip(RoundedCornerShape(50))
                                .background(if (selected) Color(0xFF0F56CC) else Color(0xFFDCE3F2))
                        )
                        Surface(
                            color = if (selected) ElectricBlue else Color.White,
                            shape = RoundedCornerShape(50),
                            border = BorderStroke(1.1.dp, if (selected) Color.White.copy(alpha = 0.65f) else Color.White),
                            modifier = Modifier
                                .padding(bottom = 3.dp)
                                .height(40.dp)
                                .testTag("service_filter_$cat")
                                .clickable { onSelectCategory(cat) }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 13.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = icon,
                                    contentDescription = null,
                                    tint = if (selected) PureWhiteInk else ElectricBlue,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(Modifier.width(5.dp))
                                Text(
                                    text = cat,
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        color = if (selected) PureWhiteInk else PremiumWhite,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                    )
                                )
                            }
                        }
                    }
                }
            }
        }

        // 4. Photorealistic 3D Fault Scanner Banner
        item {
            Box(modifier = Modifier.fillMaxWidth()) {
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .padding(top = 6.dp)
                        .shadow(16.dp, RoundedCornerShape(23.dp), ambientColor = PurpleAccent.copy(alpha = 0.42f))
                        .clip(RoundedCornerShape(23.dp))
                        .background(Brush.horizontalGradient(listOf(Color(0xFF4C1D95), Color(0xFF1E3A8A))))
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 6.dp)
                        .height(106.dp)
                        .clip(RoundedCornerShape(23.dp))
                        .background(Brush.horizontalGradient(listOf(PurpleAccent, ElectricBlue, NeonCyan)))
                        .border(1.4.dp, Color.White.copy(alpha = 0.72f), RoundedCornerShape(23.dp))
                        .testTag("services_diagnosis_prompt")
                        .clickable(onClick = onOpenDiagnosis)
                ) {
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
                                0.35f to Color(0xCCEDE9FE),
                                1.0f to Color(0xE6F5F3FF)
                            )
                        )
                )
                GlassSheenOverlay(durationMs = 4600, alpha = 0.16f)
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(start = 114.dp, end = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Not sure what's wrong?",
                            style = MaterialTheme.typography.titleSmall.copy(
                                color = PremiumWhite,
                                fontWeight = FontWeight.Bold
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "Open our interactive 3D Laptop Fault Scanner",
                            style = MaterialTheme.typography.labelSmall.copy(color = MistText),
                            maxLines = 2
                        )
                    }
                    Spacer(Modifier.width(8.dp))
                    Box {
                        Box(
                            modifier = Modifier
                                .matchParentSize()
                                .padding(top = 3.dp)
                                .shadow(8.dp, RoundedCornerShape(50), ambientColor = PurpleAccent)
                                .clip(RoundedCornerShape(50))
                                .background(Color(0xFF4C1D95))
                        )
                        Box(
                            modifier = Modifier
                                .padding(bottom = 3.dp)
                                .height(40.dp)
                                .clip(RoundedCornerShape(50))
                                .background(Brush.horizontalGradient(listOf(PurpleAccent, Color(0xFF9333EA))))
                                .border(1.dp, Color.White.copy(alpha = 0.55f), RoundedCornerShape(50))
                                .padding(horizontal = 14.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    "Scan",
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        color = PureWhiteInk,
                                        fontWeight = FontWeight.Bold
                                    )
                                )
                                Spacer(Modifier.width(3.dp))
                                Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null, tint = PureWhiteInk, modifier = Modifier.size(14.dp))
                            }
                        }
                    }
                }
            }
            }
        }

        // 5. Photorealistic 2-Column Service Grid (all 12)
        items(rows) { pair ->
            Row(
                modifier = Modifier.fillMaxWidth(),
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
            item {
                Surface(
                    color = Color.White,
                    shape = RoundedCornerShape(20.dp),
                    border = BorderStroke(1.dp, GlassBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("No matching laptop services", style = MaterialTheme.typography.titleMedium.copy(color = PremiumWhite, fontWeight = FontWeight.Bold))
                        Spacer(Modifier.height(4.dp))
                        Text("Try clearing search or picking 'All'", style = MaterialTheme.typography.bodySmall.copy(color = MistText))
                    }
                }
            }
        }
    }
}
