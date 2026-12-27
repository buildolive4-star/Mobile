package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.HomeRepairService
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Storefront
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.model.FixoraSeedData
import com.example.model.LaptopServiceKind
import com.example.model.ServiceFulfillment
import com.example.ui.components.FixoraPrimaryButton
import com.example.ui.components.FixoraTopBar
import com.example.ui.components.GlassCard
import com.example.ui.components.LaptopServiceArtwork3D
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.MistText
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.PremiumWhite
import com.example.ui.theme.PureWhiteInk
import com.example.ui.theme.PurpleAccent
import com.example.ui.theme.SlateMuted
import android.Manifest
import android.content.pm.PackageManager
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import com.example.viewmodel.FixoraUiState

@Composable
fun BookingFlowScreen(
    state: FixoraUiState,
    estimate: Triple<Int, Int, Int>,
    onBack: () -> Unit,
    onSelectService: (String) -> Unit,
    onSelectModel: (String) -> Unit,
    onCustomLaptopChange: (String) -> Unit,
    onDescriptionChange: (String) -> Unit,
    onPhotosPicked: (List<String>) -> Unit,
    onRemovePhoto: (String) -> Unit,
    onSelectFulfillment: (ServiceFulfillment) -> Unit,
    onAddressChange: (String) -> Unit,
    onCustomerNameChange: (String) -> Unit = {},
    onCustomerPhoneChange: (String) -> Unit = {},
    onAutofetchLocation: () -> Unit = {},
    onSelectDate: (Int) -> Unit,
    onSelectSlot: (String) -> Unit,
    onProceedToPayment: () -> Unit
) {
    BackHandler(onBack = onBack)
    val draft = state.bookingDraft
    val selectedService = remember(state.services, draft.selectedServiceId) {
        state.services.find { it.id == draft.selectedServiceId } ?: state.services.firstOrNull()
    }
    val selectedModel = remember(state.models, draft.selectedModelId) {
        state.models.find { it.id == draft.selectedModelId } ?: state.models.firstOrNull()
    }
    val (subtotal, discount, total) = estimate

    val context = LocalContext.current
    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickMultipleVisualMedia(4)
    ) { uris ->
        onPhotosPicked(uris.map { it.toString() })
    }
    val locationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { grants ->
        val granted = grants[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            grants[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (granted) onAutofetchLocation()
    }

    Column(modifier = Modifier.fillMaxSize()) {
        FixoraTopBar(
            title = "Book Laptop Repair",
            subtitle = "Step 1 of 2 • Configure repair & pickup slot",
            onBack = onBack
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(6.dp)
                    .clip(RoundedCornerShape(50))
                    .background(Brush.horizontalGradient(listOf(ElectricBlue, PurpleAccent)))
            )
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(6.dp)
                    .clip(RoundedCornerShape(50))
                    .background(Color(0xFFE2DDF5))
            )
        }

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Selected summary card
            item {
                val accent = selectedService?.accentColor ?: ElectricBlue
                val laptopDisplay = draft.customLaptopName.trim().ifBlank { selectedModel?.name ?: "Custom Laptop" }
                GlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    highlightAccent = accent
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        LaptopServiceArtwork3D(
                            kind = selectedService?.kind ?: LaptopServiceKind.SCREEN,
                            primaryColor = accent,
                            secondaryColor = selectedService?.secondaryColor ?: PurpleAccent,
                            size = 54.dp,
                            imageUrl = selectedService?.imageUrl.orEmpty()
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                selectedService?.name ?: "Custom Laptop Repair",
                                style = MaterialTheme.typography.titleMedium.copy(color = PremiumWhite, fontWeight = FontWeight.Bold)
                            )
                            Text(
                                "$laptopDisplay • ${selectedService?.duration ?: "45 min"}",
                                style = MaterialTheme.typography.bodySmall.copy(color = MistText)
                            )
                        }
                        Text("₹$total", style = MaterialTheme.typography.headlineSmall.copy(color = ElectricBlue, fontWeight = FontWeight.Bold))
                    }
                }
            }

            // Pick or enter laptop model
            item {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Your Laptop Model", style = MaterialTheme.typography.titleSmall.copy(color = PremiumWhite, fontWeight = FontWeight.Bold))
                    if (state.models.isNotEmpty()) {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(state.models.take(10), key = { it.id }) { m ->
                                val isSel = m.id == draft.selectedModelId && draft.customLaptopName.isBlank()
                                Surface(
                                    color = if (isSel) ElectricBlue else Color.White,
                                    shape = RoundedCornerShape(14.dp),
                                    border = BorderStroke(1.dp, if (isSel) ElectricBlue else GlassBorder),
                                    modifier = Modifier
                                        .height(48.dp)
                                        .clickable {
                                            onSelectModel(m.id)
                                            onCustomLaptopChange("")
                                        }
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            m.name,
                                            style = MaterialTheme.typography.labelMedium.copy(
                                                color = if (isSel) PureWhiteInk else PremiumWhite,
                                                fontWeight = FontWeight.SemiBold
                                            ),
                                            maxLines = 1
                                        )
                                    }
                                }
                            }
                        }
                    }
                    OutlinedTextField(
                        value = draft.customLaptopName,
                        onValueChange = onCustomLaptopChange,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("booking_custom_laptop_input"),
                        placeholder = {
                            Text(
                                if (state.models.isEmpty()) "Enter your laptop name (e.g., Dell XPS 15)" else "Or type your exact laptop model...",
                                style = MaterialTheme.typography.bodySmall.copy(color = SlateMuted)
                            )
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = Color.White,
                            unfocusedContainerColor = Color.White,
                            focusedBorderColor = ElectricBlue,
                            unfocusedBorderColor = GlassBorder
                        )
                    )
                }
            }

            // Pick repair service
            item {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Select Repair Service", style = MaterialTheme.typography.titleSmall.copy(color = PremiumWhite, fontWeight = FontWeight.Bold))
                    if (state.activeServices.isEmpty()) {
                        Text(
                            "No preset service items from Admin yet — describe your fault below.",
                            style = MaterialTheme.typography.labelSmall.copy(color = MistText)
                        )
                    } else {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(state.activeServices, key = { it.id }) { s ->
                                val isSel = s.id == draft.selectedServiceId
                                Surface(
                                    color = if (isSel) s.accentColor else Color.White,
                                    shape = RoundedCornerShape(14.dp),
                                    border = BorderStroke(1.dp, if (isSel) s.accentColor else GlassBorder),
                                    modifier = Modifier
                                        .height(48.dp)
                                        .clickable { onSelectService(s.id) }
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            "${s.name} • ₹${s.startingPrice}",
                                            style = MaterialTheme.typography.labelMedium.copy(
                                                color = if (isSel) PureWhiteInk else PremiumWhite,
                                                fontWeight = FontWeight.SemiBold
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

            // Problem description + Upload photos to ImgBB
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Describe Issue & Photos", style = MaterialTheme.typography.titleSmall.copy(color = PremiumWhite, fontWeight = FontWeight.Bold))
                    OutlinedTextField(
                        value = draft.problemDescription,
                        onValueChange = onDescriptionChange,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("booking_description_input"),
                        placeholder = { Text("E.g., Screen flickers when opening lid, battery dies fast...", style = MaterialTheme.typography.bodySmall.copy(color = SlateMuted)) },
                        minLines = 2,
                        maxLines = 3,
                        shape = RoundedCornerShape(16.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = Color.White,
                            unfocusedContainerColor = Color.White,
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
                            color = PurpleAccent.copy(alpha = 0.10f),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, PurpleAccent.copy(alpha = 0.35f)),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("booking_upload_photo_button")
                                .clickable {
                                    photoPicker.launch(
                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                    )
                                }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Rounded.AddPhotoAlternate, contentDescription = "Upload photo", tint = PurpleAccent, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    "Add Photos (${draft.photoUris.size}/4)",
                                    style = MaterialTheme.typography.labelMedium.copy(color = PurpleAccent, fontWeight = FontWeight.Bold)
                                )
                            }
                        }
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            itemsIndexed(draft.photoUris) { idx, uri ->
                                Box(modifier = Modifier.size(56.dp)) {
                                    AsyncImage(
                                        model = uri,
                                        contentDescription = "Issue photo ${idx + 1}",
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .clip(RoundedCornerShape(12.dp))
                                    )
                                    Box(
                                        modifier = Modifier
                                            .align(Alignment.TopEnd)
                                            .size(22.dp)
                                            .clip(CircleShape)
                                            .background(Color.Black.copy(alpha = 0.65f))
                                            .clickable { onRemovePhoto(uri) },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            Icons.Rounded.Close,
                                            contentDescription = "Remove photo",
                                            tint = Color.White,
                                            modifier = Modifier.size(14.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Doorstep vs Workshop toggle
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Service Mode", style = MaterialTheme.typography.titleSmall.copy(color = PremiumWhite, fontWeight = FontWeight.Bold))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        ServiceFulfillment.entries.forEach { mode ->
                            val isSel = draft.fulfillment == mode
                            val icon = if (mode == ServiceFulfillment.DOORSTEP) Icons.Rounded.HomeRepairService else Icons.Rounded.Storefront
                            GlassCard(
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("fulfillment_${mode.name.lowercase()}"),
                                shape = RoundedCornerShape(18.dp),
                                borderColor = if (isSel) ElectricBlue else GlassBorder,
                                borderWidth = if (isSel) 1.8.dp else 1.dp,
                                highlightAccent = if (isSel) ElectricBlue else null,
                                onClick = { onSelectFulfillment(mode) }
                            ) {
                                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Icon(icon, contentDescription = null, tint = if (isSel) ElectricBlue else MistText, modifier = Modifier.size(22.dp))
                                    Text(mode.title, style = MaterialTheme.typography.titleSmall.copy(color = PremiumWhite, fontWeight = FontWeight.Bold))
                                    Text(mode.subtitle, style = MaterialTheme.typography.labelSmall.copy(color = MistText), maxLines = 2)
                                }
                            }
                        }
                    }
                }
            }

            // Pre-payment Customer Details + GPS Location Autofetch
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Your Details & Address", style = MaterialTheme.typography.titleSmall.copy(color = PremiumWhite, fontWeight = FontWeight.Bold))
                        Surface(
                            color = ElectricBlue.copy(alpha = 0.12f),
                            shape = RoundedCornerShape(50),
                            border = BorderStroke(1.dp, ElectricBlue.copy(alpha = 0.35f)),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("booking_autofetch_location_button")
                                .clickable {
                                    val fine = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
                                    val coarse = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
                                    if (fine || coarse) {
                                        onAutofetchLocation()
                                    } else {
                                        locationPermissionLauncher.launch(
                                            arrayOf(
                                                Manifest.permission.ACCESS_FINE_LOCATION,
                                                Manifest.permission.ACCESS_COARSE_LOCATION
                                            )
                                        )
                                    }
                                }
                        ) {
                            Row(modifier = Modifier.padding(horizontal = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Rounded.MyLocation, contentDescription = "Autofetch location", tint = ElectricBlue, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(5.dp))
                                Text(
                                    if (state.isFetchingLocation) "Fetching..." else "Autofetch",
                                    style = MaterialTheme.typography.labelSmall.copy(color = ElectricBlue, fontWeight = FontWeight.Bold)
                                )
                            }
                        }
                    }
                    OutlinedTextField(
                        value = draft.customerName,
                        onValueChange = onCustomerNameChange,
                        modifier = Modifier.fillMaxWidth().testTag("booking_customer_name_input"),
                        leadingIcon = { Icon(Icons.Rounded.Person, contentDescription = null, tint = ElectricBlue) },
                        placeholder = { Text("Full Name", style = MaterialTheme.typography.bodySmall.copy(color = SlateMuted)) },
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = Color.White,
                            unfocusedContainerColor = Color.White,
                            focusedBorderColor = ElectricBlue,
                            unfocusedBorderColor = GlassBorder
                        )
                    )
                    OutlinedTextField(
                        value = draft.customerPhone,
                        onValueChange = onCustomerPhoneChange,
                        modifier = Modifier.fillMaxWidth().testTag("booking_customer_phone_input"),
                        leadingIcon = { Icon(Icons.Rounded.Phone, contentDescription = null, tint = ElectricBlue) },
                        placeholder = { Text("Phone Number", style = MaterialTheme.typography.bodySmall.copy(color = SlateMuted)) },
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = Color.White,
                            unfocusedContainerColor = Color.White,
                            focusedBorderColor = ElectricBlue,
                            unfocusedBorderColor = GlassBorder
                        )
                    )
                    if (state.savedAddressText.isNotBlank() && draft.customAddress != state.savedAddressText) {
                        Surface(
                            color = ElectricBlue.copy(alpha = 0.08f),
                            shape = RoundedCornerShape(50),
                            border = BorderStroke(1.dp, ElectricBlue.copy(alpha = 0.35f)),
                            modifier = Modifier
                                .height(48.dp)
                                .clickable { onAddressChange(state.savedAddressText) }
                        ) {
                            Row(modifier = Modifier.padding(horizontal = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Rounded.LocationOn, contentDescription = null, tint = ElectricBlue, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    "Use saved: ${state.savedAddressText}",
                                    style = MaterialTheme.typography.labelSmall.copy(color = ElectricBlue, fontWeight = FontWeight.SemiBold),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                    OutlinedTextField(
                        value = draft.customAddress,
                        onValueChange = onAddressChange,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("booking_address_input"),
                        leadingIcon = { Icon(Icons.Rounded.LocationOn, contentDescription = null, tint = ElectricBlue) },
                        placeholder = { Text("Flat / House no, Street, Landmark...", style = MaterialTheme.typography.bodySmall.copy(color = SlateMuted)) },
                        minLines = 2,
                        maxLines = 3,
                        shape = RoundedCornerShape(16.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = Color.White,
                            unfocusedContainerColor = Color.White,
                            focusedBorderColor = ElectricBlue,
                            unfocusedBorderColor = GlassBorder
                        )
                    )
                }
            }

            // Urban Company-style Real Date & 30-Minute Start Time Picker
            item {
                val bookingDates = remember { FixoraSeedData.bookingDates }
                val slotRows = remember { FixoraSeedData.bookingSlots.chunked(3) }
                val selectedDatePair = bookingDates.getOrElse(draft.dateIndex) { bookingDates.first() }
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color.White)
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Select date & start time",
                        style = MaterialTheme.typography.titleSmall.copy(
                            color = Color(0xFF111111),
                            fontWeight = FontWeight.Bold
                        )
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        itemsIndexed(bookingDates) { idx, (dayName, dateNum) ->
                            val isSel = idx == draft.dateIndex
                            Surface(
                                color = if (isSel) Color(0xFFF5F3FF) else Color.White,
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(
                                    width = if (isSel) 1.5.dp else 1.dp,
                                    color = if (isSel) Color(0xFF6E42E5) else Color(0xFFE4E4E7)
                                ),
                                modifier = Modifier
                                    .width(68.dp)
                                    .height(64.dp)
                                    .testTag("booking_date_$idx")
                                    .clickable { onSelectDate(idx) }
                            ) {
                                Column(
                                    modifier = Modifier.fillMaxSize(),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center
                                ) {
                                    Text(
                                        text = dayName,
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            color = if (isSel) Color(0xFF52525B) else Color(0xFF71717A),
                                            fontWeight = FontWeight.Medium
                                        )
                                    )
                                    Spacer(Modifier.height(2.dp))
                                    Text(
                                        text = dateNum,
                                        style = MaterialTheme.typography.titleMedium.copy(
                                            color = Color(0xFF111111),
                                            fontWeight = FontWeight.Bold
                                        )
                                    )
                                }
                            }
                        }
                    }

                    Surface(
                        color = Color(0xFFF5F5F5),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.HomeRepairService,
                                contentDescription = null,
                                tint = Color(0xFF3F3F46),
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "Selected: ${FixoraSeedData.formatBookingDateLabel(draft.dateIndex)} • Assigned by ARU Admin",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = Color(0xFF27272A),
                                    fontWeight = FontWeight.Medium
                                )
                            )
                        }
                    }

                    Text(
                        text = "Select start time of service",
                        style = MaterialTheme.typography.titleSmall.copy(
                            color = Color(0xFF111111),
                            fontWeight = FontWeight.Bold
                        )
                    )

                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        slotRows.forEach { rowSlots ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                rowSlots.forEach { slot ->
                                    val isSel = slot == draft.timeSlot
                                    Surface(
                                        color = if (isSel) Color(0xFF111111) else Color.White,
                                        shape = RoundedCornerShape(8.dp),
                                        border = BorderStroke(
                                            1.dp,
                                            if (isSel) Color(0xFF111111) else Color(0xFFE4E4E7)
                                        ),
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(48.dp)
                                            .testTag("booking_slot_${slot.replace(" ", "_")}")
                                            .clickable { onSelectSlot(slot) }
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Text(
                                                text = slot,
                                                style = MaterialTheme.typography.labelMedium.copy(
                                                    color = if (isSel) Color.White else Color(0xFF111111),
                                                    fontWeight = if (isSel) FontWeight.Bold else FontWeight.Medium
                                                ),
                                                maxLines = 1
                                            )
                                        }
                                    }
                                }
                                repeat(3 - rowSlots.size) {
                                    Spacer(modifier = Modifier.weight(1f))
                                }
                            }
                        }
                    }
                    // Keep reference crisp for clarity
                    if (selectedDatePair.second.isBlank()) {
                        Spacer(Modifier.height(0.dp))
                    }
                }
            }

            // Estimate breakdown
            item {
                GlassCard(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(18.dp), highlightAccent = EmeraldSuccess) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Subtotal", style = MaterialTheme.typography.bodySmall.copy(color = MistText))
                            Text("₹$subtotal", style = MaterialTheme.typography.bodySmall.copy(color = PremiumWhite, fontWeight = FontWeight.SemiBold))
                        }
                        if (state.primeActive) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Care+ Doorstep Visit", style = MaterialTheme.typography.bodySmall.copy(color = EmeraldSuccess))
                                Text("FREE", style = MaterialTheme.typography.bodySmall.copy(color = EmeraldSuccess, fontWeight = FontWeight.Bold))
                            }
                        }
                        if (discount > 0) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Coupon (${draft.appliedCouponCode})", style = MaterialTheme.typography.bodySmall.copy(color = EmeraldSuccess))
                                Text("-₹$discount", style = MaterialTheme.typography.bodySmall.copy(color = EmeraldSuccess, fontWeight = FontWeight.Bold))
                            }
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Estimated Total", style = MaterialTheme.typography.titleMedium.copy(color = PremiumWhite, fontWeight = FontWeight.Bold))
                            Text("₹$total", style = MaterialTheme.typography.titleLarge.copy(color = ElectricBlue, fontWeight = FontWeight.Bold))
                        }
                    }
                }
            }
        }

        Surface(color = Color.White, shadowElevation = 10.dp) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .windowInsetsPadding(WindowInsets.navigationBars)
                    .padding(horizontal = 14.dp, vertical = 10.dp)
            ) {
                FixoraPrimaryButton(
                    text = "Proceed To Payment • ₹$total",
                    onClick = onProceedToPayment,
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "booking_proceed_payment_button"
                )
            }
        }
    }
}
