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
import com.example.R
import com.example.ui.components.tactileClickable
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.MistText
import com.example.ui.theme.PremiumWhite
import com.example.ui.theme.PureWhiteInk
import com.example.ui.theme.PurpleAccent
import com.example.ui.theme.SlateMuted
import com.example.viewmodel.FixoraUiState

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ServicesScreen(
    state: FixoraUiState,
    onSearchChange: (String) -> Unit,
    onSelectCategory: (String) -> Unit,
    onOpenDiagnosis: () -> Unit,
    onBookService: (String) -> Unit,
    onSubmitCustomProblem: (
        selectedProblems: List<String>,
        description: String,
        photoUris: List<String>,
        laptopName: String
    ) -> Unit = { _, _, _, _ -> }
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

        // PROMINENT CUSTOM PROBLEM CARD AT THE VERY TOP
        item {
            CustomProblemTopCard(
                state = state,
                onSubmitCustomProblem = onSubmitCustomProblem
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

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CustomProblemTopCard(
    state: FixoraUiState,
    onSubmitCustomProblem: (List<String>, String, List<String>, String) -> Unit
) {
    var expanded by remember { mutableStateOf(true) }
    var laptopName by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    val selectedProblems = remember { mutableStateListOf<String>() }
    val photoUris = remember { mutableStateListOf<String>() }

    val problemChoices = remember(state.dynamicProblems) {
        val base = if (state.dynamicProblems.isNotEmpty()) {
            state.dynamicProblems.map { it.title }
        } else {
            state.problems.map { it.kind.label }
        }
        (base + "Custom").distinct()
    }

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickMultipleVisualMedia(4)
    ) { uris ->
        val merged = (photoUris + uris.map { it.toString() }).distinct().take(4)
        photoUris.clear()
        photoUris.addAll(merged)
    }

    GlassCard(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("services_custom_problem_card"),
        shape = RoundedCornerShape(22.dp),
        highlightAccent = ElectricBlue
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { expanded = !expanded },
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(ElectricBlue.copy(alpha = 0.14f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Rounded.Build, contentDescription = "Custom problem", tint = ElectricBlue, modifier = Modifier.size(20.dp))
                    }
                    Spacer(Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "Custom Problem",
                            style = MaterialTheme.typography.titleMedium.copy(
                                color = PremiumWhite,
                                fontWeight = FontWeight.Bold
                            )
                        )
                        Text(
                            text = "Upload 1–4 photos • Assessment ₹${state.customProblemFee}",
                            style = MaterialTheme.typography.labelSmall.copy(color = MistText)
                        )
                    }
                }
                Surface(
                    color = ElectricBlue.copy(alpha = 0.12f),
                    shape = RoundedCornerShape(50)
                ) {
                    Text(
                        text = "₹${state.customProblemFee}",
                        style = MaterialTheme.typography.labelMedium.copy(
                            color = ElectricBlue,
                            fontWeight = FontWeight.Bold
                        ),
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
            }

            if (expanded) {
                Text(
                    text = "Select Laptop Problem(s)",
                    style = MaterialTheme.typography.labelMedium.copy(
                        color = PremiumWhite,
                        fontWeight = FontWeight.SemiBold
                    )
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    problemChoices.forEach { label ->
                        val picked = label in selectedProblems
                        Surface(
                            color = if (picked) ElectricBlue else Color(0xFFF3F5FA),
                            shape = RoundedCornerShape(50),
                            border = BorderStroke(1.dp, if (picked) ElectricBlue else GlassBorder),
                            modifier = Modifier
                                .testTag("custom_problem_chip_$label")
                                .clickable {
                                    if (picked) selectedProblems.remove(label)
                                    else selectedProblems.add(label)
                                }
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = if (picked) PureWhiteInk else PremiumWhite,
                                    fontWeight = FontWeight.SemiBold
                                ),
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = laptopName,
                    onValueChange = { laptopName = it },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("custom_problem_laptop_input"),
                    placeholder = { Text("Laptop model (e.g., HP Pavilion 15)", style = MaterialTheme.typography.bodySmall.copy(color = SlateMuted)) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = Color(0xFFF7F8FC),
                        unfocusedContainerColor = Color(0xFFF7F8FC),
                        focusedBorderColor = ElectricBlue,
                        unfocusedBorderColor = GlassBorder
                    )
                )

                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("custom_problem_desc_input"),
                    placeholder = { Text("Describe your exact issue...", style = MaterialTheme.typography.bodySmall.copy(color = SlateMuted)) },
                    minLines = 2,
                    maxLines = 3,
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = Color(0xFFF7F8FC),
                        unfocusedContainerColor = Color(0xFFF7F8FC),
                        focusedBorderColor = ElectricBlue,
                        unfocusedBorderColor = GlassBorder
                    )
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        color = PurpleAccent.copy(alpha = 0.12f),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, PurpleAccent.copy(alpha = 0.35f)),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("custom_problem_add_photos_button")
                            .clickable {
                                photoPicker.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Rounded.AddPhotoAlternate, contentDescription = "Add photos", tint = PurpleAccent, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = "Photos (${photoUris.size}/4)",
                                style = MaterialTheme.typography.labelMedium.copy(color = PurpleAccent, fontWeight = FontWeight.Bold)
                            )
                        }
                    }

                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        itemsIndexed(photoUris) { idx, uri ->
                            Box(modifier = Modifier.size(48.dp)) {
                                AsyncImage(
                                    model = uri,
                                    contentDescription = "Issue photo ${idx + 1}",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .clip(RoundedCornerShape(10.dp))
                                )
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .size(20.dp)
                                        .clip(CircleShape)
                                        .background(Color.Black.copy(alpha = 0.68f))
                                        .clickable { photoUris.remove(uri) },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Rounded.Close, contentDescription = "Remove photo", tint = Color.White, modifier = Modifier.size(12.dp))
                                }
                            }
                        }
                    }
                }

                Button(
                    onClick = {
                        val chosen = if (selectedProblems.isEmpty()) listOf("Custom") else selectedProblems.toList()
                        onSubmitCustomProblem(chosen, description, photoUris.toList(), laptopName)
                        laptopName = ""
                        description = ""
                        selectedProblems.clear()
                        photoUris.clear()
                    },
                    enabled = !state.isSubmittingBooking && (description.isNotBlank() || selectedProblems.isNotEmpty() || photoUris.isNotEmpty()),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldSuccess),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("custom_problem_submit_button")
                ) {
                    Text(
                        text = if (state.isSubmittingBooking) "Uploading & Sending..." else "Submit Request • ₹${state.customProblemFee} (Razorpay Ready)",
                        style = MaterialTheme.typography.labelLarge.copy(color = PureWhiteInk, fontWeight = FontWeight.Bold)
                    )
                }
                Text(
                    text = "Razorpay online gateway integration is pending — request goes straight to ARU Admin for verification & confirmation.",
                    style = MaterialTheme.typography.labelSmall.copy(color = MistText)
                )
            }
        }
    }
}
