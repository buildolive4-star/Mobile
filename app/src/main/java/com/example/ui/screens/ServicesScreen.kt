package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Search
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ui.components.FixoraSectionHeader
import com.example.ui.components.GlassCard
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.MistText
import com.example.ui.theme.PremiumWhite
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
        contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 10.dp, bottom = 104.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            FixoraSectionHeader(
                eyebrow = "Service Marketplace",
                title = "All 12 Laptop Repairs",
                actionLabel = "Diagnose",
                onAction = onOpenDiagnosis
            )
        }
        item {
            OutlinedTextField(
                value = state.searchQuery,
                onValueChange = onSearchChange,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("services_search_input"),
                placeholder = { Text("Search display, battery, hinge, SSD...", style = MaterialTheme.typography.bodySmall.copy(color = SlateMuted)) },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = "Search", tint = ElectricBlue) },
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
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(categories) { cat ->
                    val selected = cat == state.selectedServiceCategory
                    Surface(
                        color = if (selected) ElectricBlue else Color.White,
                        shape = RoundedCornerShape(50),
                        border = BorderStroke(1.dp, if (selected) ElectricBlue else GlassBorder),
                        shadowElevation = if (selected) 4.dp else 1.dp,
                        modifier = Modifier
                            .height(40.dp)
                            .testTag("service_filter_$cat")
                            .clickable { onSelectCategory(cat) }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = cat,
                                style = MaterialTheme.typography.labelMedium.copy(
                                    color = if (selected) Color.White else MistText,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                )
                            )
                        }
                    }
                }
            }
        }
        item {
            GlassCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("services_diagnosis_prompt"),
                shape = RoundedCornerShape(18.dp),
                highlightAccent = PurpleAccent,
                onClick = onOpenDiagnosis
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = PurpleAccent)
                    Spacer(Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Not sure what's wrong?", style = MaterialTheme.typography.titleSmall.copy(color = PremiumWhite, fontWeight = FontWeight.Bold))
                        Text("Open our interactive 3D Laptop Fault Scanner", style = MaterialTheme.typography.labelSmall.copy(color = MistText))
                    }
                    Text("Scan →", style = MaterialTheme.typography.labelMedium.copy(color = PurpleAccent, fontWeight = FontWeight.Bold))
                }
            }
        }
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
                GlassCard(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(20.dp)) {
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
