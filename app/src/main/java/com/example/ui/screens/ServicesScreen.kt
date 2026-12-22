package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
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
    onBookService: (String) -> Unit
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
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 96.dp),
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
                Surface(
                    color = ElectricBlue,
                    shape = RoundedCornerShape(50),
                    modifier = Modifier
                        .testTag("services_header_diagnose_button")
                        .tactileClickable(scaleDown = 0.94f, strongHaptic = true, onClick = onOpenDiagnosis)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "Diagnose",
                            style = MaterialTheme.typography.labelMedium.copy(
                                color = PureWhiteInk,
                                fontWeight = FontWeight.SemiBold
                            )
                        )
                        Spacer(Modifier.width(4.dp))
                        Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null, tint = PureWhiteInk, modifier = Modifier.size(15.dp))
                    }
                }
            }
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
                    Surface(
                        color = if (selected) ElectricBlue else Color.White,
                        shape = RoundedCornerShape(50),
                        border = BorderStroke(1.dp, if (selected) ElectricBlue else Color(0xFFE6E9F2)),
                        modifier = Modifier
                            .testTag("service_filter_$cat")
                            .tactileClickable(scaleDown = 0.94f, onClick = { onSelectCategory(cat) })
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 13.dp, vertical = 9.dp),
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
                                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium
                                )
                            )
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
                        Surface(color = PurpleAccent, shape = RoundedCornerShape(50)) {
                            Text(
                                "Scan →",
                                style = MaterialTheme.typography.labelSmall.copy(color = PureWhiteInk, fontWeight = FontWeight.SemiBold),
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                            )
                        }
                    }
                }
            }
        }

        // Clean 2-column Service Grid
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
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(1.dp, Color(0xFFE6E9F2)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = if (state.activeServices.isEmpty()) "Waiting for ARU Admin catalog" else "No matching services",
                            style = MaterialTheme.typography.titleMedium.copy(color = PremiumWhite, fontWeight = FontWeight.SemiBold)
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = if (state.activeServices.isEmpty()) "Services uploaded in ARU Admin will appear here live." else "Try clearing search or picking 'All'",
                            style = MaterialTheme.typography.bodySmall.copy(color = MistText)
                        )
                    }
                }
            }
        }
    }
}
