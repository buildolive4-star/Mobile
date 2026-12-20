package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import com.example.R
import com.example.model.BookingDraft
import com.example.model.FixoraSeedData
import com.example.model.PhoneBrand
import com.example.model.PhoneModel
import com.example.model.RepairFulfillment
import com.example.model.ServiceCategory
import com.example.ui.components.FixoraGlassButton
import com.example.ui.components.FixoraPrimaryButton
import com.example.ui.components.FixoraTopBar
import com.example.ui.components.GlassCard
import com.example.ui.components.GlowingTagChip
import com.example.ui.components.ServiceArtwork3D
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.MidnightBlack
import com.example.ui.theme.MistText
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.PremiumWhite
import com.example.ui.theme.SlateMuted

private val stepLabels = listOf(
    "Select Service",
    "Select Device",
    "Describe Issue",
    "Upload Photos",
    "Service Mode",
    "Date & Time",
    "Confirm Booking"
)

@Composable
fun BookingFlowScreen(
    draft: BookingDraft,
    confirmedBookingId: String?,
    services: List<ServiceCategory>,
    brands: List<PhoneBrand>,
    models: List<PhoneModel>,
    estimate: Triple<Int, Int, Int>,
    onBack: () -> Unit,
    onStepChange: (Int) -> Unit,
    onUpdateDraft: ((BookingDraft) -> BookingDraft) -> Unit,
    onToggleIssueTag: (String) -> Unit,
    onAddPhotos: (List<String>) -> Unit,
    onRemovePhoto: (String) -> Unit,
    onApplyCoupon: (String) -> Unit,
    onConfirmBooking: () -> Unit,
    onTrackOrder: () -> Unit
) {
    BackHandler {
        if (confirmedBookingId != null || draft.step <= 1) onBack()
        else onStepChange(draft.step - 1)
    }

    if (confirmedBookingId != null) {
        BookingSuccessView(
            bookingId = confirmedBookingId,
            onTrackOrder = onTrackOrder,
            onDone = onBack
        )
        return
    }

    val progress = draft.step / 7f

    Column(
        modifier = Modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        FixoraTopBar(
            title = stepLabels[draft.step - 1],
            subtitle = "Step ${draft.step} of 7 • Express Booking",
            onBack = {
                if (draft.step <= 1) onBack() else onStepChange(draft.step - 1)
            }
        )

        // Glowing 7-step progress bar
        Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 6.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                for (i in 1..7) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(5.dp)
                            .clip(RoundedCornerShape(50))
                            .background(
                                if (i <= draft.step) Brush.horizontalGradient(listOf(ElectricBlue, NeonCyan))
                                else Brush.horizontalGradient(listOf(Color(0xFFDDE7F6), Color(0xFFDDE7F6)))
                            )
                    )
                }
            }
            Spacer(Modifier.height(4.dp))
            Text(
                text = "${(progress * 100).toInt()}% COMPLETE",
                style = MaterialTheme.typography.labelSmall.copy(color = NeonCyan)
            )
        }

        // Animated Step Content
        Box(modifier = Modifier.weight(1f)) {
            AnimatedContent(
                targetState = draft.step,
                transitionSpec = {
                    if (targetState > initialState) {
                        (slideInHorizontally { it / 3 } + fadeIn()) togetherWith
                            (slideOutHorizontally { -it / 3 } + fadeOut())
                    } else {
                        (slideInHorizontally { -it / 3 } + fadeIn()) togetherWith
                            (slideOutHorizontally { it / 3 } + fadeOut())
                    }
                },
                label = "booking_step"
            ) { step ->
                when (step) {
                    1 -> StepSelectService(
                        services = services,
                        selectedId = draft.selectedServiceId,
                        onSelect = { id -> onUpdateDraft { it.copy(selectedServiceId = id) } }
                    )
                    2 -> StepSelectDevice(
                        brands = brands,
                        models = models,
                        selectedModelId = draft.selectedModelId,
                        onSelectModel = { m ->
                            onUpdateDraft {
                                it.copy(
                                    selectedModelId = m.id,
                                    selectedColorName = m.colors.firstOrNull()?.name ?: "Obsidian Black",
                                    selectedStorage = m.storageVariants.firstOrNull() ?: "256 GB"
                                )
                            }
                        }
                    )
                    3 -> StepDescribeIssue(
                        description = draft.issueDescription,
                        selectedTags = draft.issueTags,
                        onDescriptionChange = { txt -> onUpdateDraft { it.copy(issueDescription = txt) } },
                        onToggleTag = onToggleIssueTag
                    )
                    4 -> StepUploadPhotos(
                        photoUris = draft.photoUris,
                        onAddPhotos = onAddPhotos,
                        onRemovePhoto = onRemovePhoto
                    )
                    5 -> StepFulfillment(
                        selected = draft.fulfillment,
                        onSelect = { mode -> onUpdateDraft { it.copy(fulfillment = mode) } }
                    )
                    6 -> StepDateTime(
                        selectedDateIdx = draft.selectedDateIndex,
                        selectedSlot = draft.selectedTimeSlot,
                        onSelectDate = { idx -> onUpdateDraft { it.copy(selectedDateIndex = idx) } },
                        onSelectSlot = { slot -> onUpdateDraft { it.copy(selectedTimeSlot = slot) } }
                    )
                    else -> StepConfirmSummary(
                        draft = draft,
                        service = services.find { it.id == draft.selectedServiceId } ?: services.first(),
                        model = models.find { it.id == draft.selectedModelId } ?: models.first(),
                        estimate = estimate,
                        onApplyCoupon = onApplyCoupon
                    )
                }
            }
        }

        // Bottom Navigation Buttons
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(MidnightBlack.copy(alpha = 0.94f))
                .padding(horizontal = 20.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (draft.step > 1) {
                FixoraGlassButton(
                    text = "Back",
                    onClick = { onStepChange(draft.step - 1) },
                    modifier = Modifier.weight(0.6f),
                    testTag = "booking_prev_button"
                )
            }
            FixoraPrimaryButton(
                text = if (draft.step == 7) "Confirm • $${estimate.third}" else "Continue",
                onClick = {
                    if (draft.step < 7) onStepChange(draft.step + 1) else onConfirmBooking()
                },
                testTag = if (draft.step == 7) "booking_confirm_button" else "booking_next_button",
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun StepSelectService(
    services: List<ServiceCategory>,
    selectedId: String,
    onSelect: (String) -> Unit
) {
    LazyColumn(
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(services, key = { it.id }) { service ->
            val active = service.id == selectedId
            GlassCard(
                onClick = { onSelect(service.id) },
                highlightAccent = if (active) NeonCyan else null,
                borderWidth = if (active) 1.5.dp else 1.dp,
                shape = RoundedCornerShape(22.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("book_srv_${service.id}")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(60.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(Color(0xFFEEF3FC)),
                        contentAlignment = Alignment.Center
                    ) {
                        ServiceArtwork3D(kind = service.kind, animate = active, modifier = Modifier.size(54.dp))
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(service.name, style = MaterialTheme.typography.titleMedium.copy(color = PremiumWhite))
                        Text(
                            "${service.turnaroundMinutes} • ${service.warrantyMonths}m warranty",
                            style = MaterialTheme.typography.bodySmall.copy(color = MistText)
                        )
                    }
                    Text(
                        "$${service.startingPrice}",
                        style = MaterialTheme.typography.titleMedium.copy(color = NeonCyan, fontWeight = FontWeight.Bold)
                    )
                    if (active) {
                        Spacer(Modifier.width(8.dp))
                        Icon(Icons.Rounded.CheckCircle, contentDescription = "Selected", tint = EmeraldSuccess, modifier = Modifier.size(20.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun StepSelectDevice(
    brands: List<PhoneBrand>,
    models: List<PhoneModel>,
    selectedModelId: String,
    onSelectModel: (PhoneModel) -> Unit
) {
    val activeModel = models.find { it.id == selectedModelId } ?: models.first()
    LazyColumn(
        contentPadding = PaddingValues(vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(brands, key = { it.id }) { b ->
                    val isSelected = b.id == activeModel.brandId
                    Surface(
                        color = if (isSelected) ElectricBlue else Color.White,
                        shape = RoundedCornerShape(50),
                        border = BorderStroke(1.dp, if (isSelected) ElectricBlue else GlassBorder),
                        modifier = Modifier.clickable {
                            models.firstOrNull { it.brandId == b.id }?.let(onSelectModel)
                        }
                    ) {
                        Text(
                            text = b.name,
                            style = MaterialTheme.typography.labelLarge.copy(
                                color = if (isSelected) Color.White else PremiumWhite
                            ),
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)
                        )
                    }
                }
            }
        }

        val brandModels = models.filter { it.brandId == activeModel.brandId }
        items(brandModels, key = { it.id }) { m ->
            val selected = m.id == selectedModelId
            GlassCard(
                onClick = { onSelectModel(m) },
                highlightAccent = if (selected) NeonCyan else null,
                borderWidth = if (selected) 1.5.dp else 1.dp,
                shape = RoundedCornerShape(22.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(m.name, style = MaterialTheme.typography.titleMedium.copy(color = PremiumWhite))
                        Text("${m.displaySpec} • ${m.batterySpec}", style = MaterialTheme.typography.bodySmall.copy(color = MistText))
                    }
                    if (selected) {
                        Icon(Icons.Rounded.CheckCircle, contentDescription = "Selected", tint = EmeraldSuccess)
                    } else {
                        GlowingTagChip(label = "$${m.startingRepairPrice}+", accent = ElectricBlue)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun StepDescribeIssue(
    description: String,
    selectedTags: Set<String>,
    onDescriptionChange: (String) -> Unit,
    onToggleTag: (String) -> Unit
) {
    LazyColumn(
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text(
                "Tap common symptoms or add notes for your technician.",
                style = MaterialTheme.typography.bodyMedium.copy(color = MistText)
            )
        }
        item {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                FixoraSeedData.issueQuickTags.forEach { tag ->
                    val active = tag in selectedTags
                    Surface(
                        color = if (active) ElectricBlue.copy(alpha = 0.14f) else Color.White,
                        shape = RoundedCornerShape(50),
                        border = BorderStroke(1.dp, if (active) NeonCyan else GlassBorder),
                        modifier = Modifier.clickable { onToggleTag(tag) }
                    ) {
                        Text(
                            text = tag,
                            style = MaterialTheme.typography.labelLarge.copy(
                                color = if (active) NeonCyan else PremiumWhite
                            ),
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)
                        )
                    }
                }
            }
        }
        item {
            OutlinedTextField(
                value = description,
                onValueChange = onDescriptionChange,
                placeholder = { Text("Example: Dropped on corner, faint green line on right edge…", color = SlateMuted) },
                minLines = 4,
                maxLines = 6,
                shape = RoundedCornerShape(20.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = Color.White,
                    unfocusedContainerColor = Color(0xF5FFFFFF),
                    focusedBorderColor = NeonCyan,
                    unfocusedBorderColor = GlassBorder,
                    focusedTextColor = PremiumWhite,
                    unfocusedTextColor = PremiumWhite,
                    cursorColor = NeonCyan
                ),
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun StepUploadPhotos(
    photoUris: List<String>,
    onAddPhotos: (List<String>) -> Unit,
    onRemovePhoto: (String) -> Unit
) {
    // Zero-permission Android Photo Picker per Google Play policy
    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickMultipleVisualMedia(maxItems = 4)
    ) { uris: List<Uri> ->
        if (uris.isNotEmpty()) {
            onAddPhotos(uris.map { it.toString() })
        }
    }

    LazyColumn(
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text(
                "Optional: attach up to 4 clear photos of your device so your technician packs the exact spare parts.",
                style = MaterialTheme.typography.bodyMedium.copy(color = MistText)
            )
        }
        item {
            GlassCard(
                onClick = {
                    photoPickerLauncher.launch(
                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                    )
                },
                highlightAccent = NeonCyan,
                shape = RoundedCornerShape(26.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(176.dp)
                    .testTag("booking_upload_photo_button")
            ) {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .size(58.dp)
                            .clip(CircleShape)
                            .background(ElectricBlue.copy(alpha = 0.25f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AddPhotoAlternate,
                            contentDescription = "Add device photos",
                            tint = NeonCyan,
                            modifier = Modifier.size(30.dp)
                        )
                    }
                    Spacer(Modifier.height(12.dp))
                    Text("Tap to open Photo Picker", style = MaterialTheme.typography.titleMedium.copy(color = PremiumWhite))
                    Text("Zero extra storage permissions needed", style = MaterialTheme.typography.labelSmall.copy(color = MistText))
                }
            }
        }
        if (photoUris.isNotEmpty()) {
            item {
                Text("ATTACHED (${photoUris.size}/4)", style = MaterialTheme.typography.labelSmall.copy(color = NeonCyan))
            }
            items(photoUris) { uri ->
                GlassCard(shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Rounded.Image, contentDescription = null, tint = NeonCyan, modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(10.dp))
                        Text(
                            text = uri.substringAfterLast("/").ifBlank { "Device photo" },
                            style = MaterialTheme.typography.bodySmall.copy(color = PremiumWhite),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(onClick = { onRemovePhoto(uri) }) {
                            Icon(Icons.Rounded.Close, contentDescription = "Remove photo", tint = MistText, modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun BookingSuccessView(
    bookingId: String,
    onTrackOrder: () -> Unit,
    onDone: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .size(210.dp)
                .clip(RoundedCornerShape(32.dp))
                .border(1.5.dp, NeonCyan.copy(alpha = 0.7f), RoundedCornerShape(32.dp))
        ) {
            Image(
                painter = painterResource(id = R.drawable.img_light_delivery_1797748967661),
                contentDescription = "Repair vault confirmed",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        }
        Spacer(Modifier.height(26.dp))
        GlowingTagChip(label = "BOOKING CONFIRMED", accent = EmeraldSuccess)
        Spacer(Modifier.height(12.dp))
        Text(
            text = "Your Repair Is Locked In",
            style = MaterialTheme.typography.displayMedium.copy(color = PremiumWhite),
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = "Booking ID: $bookingId\nOur Level-4 technician is preparing OEM modules & calibration tools.",
            style = MaterialTheme.typography.bodyMedium.copy(color = MistText),
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(30.dp))
        FixoraPrimaryButton(
            text = "Track Live Repair",
            onClick = onTrackOrder,
            testTag = "booking_success_track_button",
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(12.dp))
        FixoraGlassButton(
            text = "Back To Home",
            onClick = onDone,
            modifier = Modifier.fillMaxWidth()
        )
    }
}
