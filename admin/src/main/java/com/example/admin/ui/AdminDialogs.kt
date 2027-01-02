package com.example.admin.ui

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.admin.data.ImgBbUploader
import com.example.admin.model.AdminBrand
import com.example.admin.model.AdminHubPresets
import com.example.admin.model.AdminModel
import com.example.admin.model.AdminOffer
import com.example.admin.model.AdminPriceCard
import com.example.admin.model.AdminService
import com.example.admin.model.AdminTechnician
import com.example.admin.theme.CoralAlert
import com.example.admin.theme.ElectricBlue
import com.example.admin.theme.EmeraldSuccess
import com.example.admin.theme.InkDark
import com.example.admin.theme.PureWhite
import com.example.admin.theme.PurpleAccent
import com.example.admin.theme.SlateMuted
import kotlinx.coroutines.launch
import java.util.Locale

private val ServiceKinds = listOf(
    "SCREEN",
    "BATTERY",
    "KEYBOARD",
    "CHARGING_PORT",
    "MOTHERBOARD",
    "RAM_UPGRADE",
    "SSD_UPGRADE",
    "WINDOWS_INSTALL",
    "CLEANING",
    "HINGE",
    "FAN",
    "OVERHEATING"
)

@Composable
fun ImgBbImagePickerField(
    imageUrl: String,
    onImageUploaded: (String) -> Unit,
    label: String = "Image (ImgBB)"
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var uploading by remember { mutableStateOf(false) }
    var uploadError by remember { mutableStateOf<String?>(null) }

    fun handlePickedUri(uri: Uri?) {
        if (uri == null) return
        val preBytes = ImgBbUploader.readUriBytesSafely(context, uri)
        uploadError = null
        uploading = true
        scope.launch {
            val res = ImgBbUploader.uploadImage(context, uri, preBytes)
            uploading = false
            res.onSuccess { url ->
                onImageUploaded(url)
            }.onFailure { err ->
                uploadError = err.localizedMessage ?: "ImgBB upload failed"
            }
        }
    }

    val picker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri -> handlePickedUri(uri) }

    val filePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri -> handlePickedUri(uri) }

    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(label, style = MaterialTheme.typography.labelMedium.copy(color = InkDark, fontWeight = FontWeight.SemiBold))
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            if (imageUrl.isNotBlank()) {
                AsyncImage(
                    model = imageUrl,
                    contentDescription = label,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(56.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFFF1F5F9))
                )
            }
            OutlinedButton(
                onClick = {
                    if (!uploading) {
                        picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                    }
                },
                enabled = !uploading,
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
            ) {
                if (uploading) {
                    CircularProgressIndicator(strokeWidth = 2.dp, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Uploading...")
                } else {
                    Icon(Icons.Rounded.AddPhotoAlternate, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(if (imageUrl.isBlank()) "Upload Photo" else "Change", maxLines = 1)
                }
            }
            OutlinedButton(
                onClick = {
                    if (!uploading) {
                        filePicker.launch("image/*")
                    }
                },
                enabled = !uploading,
                modifier = Modifier.height(48.dp)
            ) {
                Text("File", maxLines = 1)
            }
        }
        if (uploadError != null) {
            Text(uploadError!!, style = MaterialTheme.typography.labelSmall.copy(color = CoralAlert))
        } else if (imageUrl.isNotBlank()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Uploaded to ImgBB ✓", style = MaterialTheme.typography.labelSmall.copy(color = EmeraldSuccess))
                if (!uploading) {
                    IconButton(onClick = { onImageUploaded("") }) {
                        Icon(Icons.Rounded.Close, contentDescription = "Remove photo", tint = CoralAlert)
                    }
                }
            }
        }
    }
}

@Composable
fun ServiceEditorDialog(
    initial: AdminService?,
    onDismiss: () -> Unit,
    onSave: (AdminService) -> Unit
) {
    var name by remember { mutableStateOf(initial?.name ?: "") }
    var category by remember { mutableStateOf(initial?.category ?: "Hardware") }
    var kind by remember { mutableStateOf(initial?.kind ?: "SCREEN") }
    var shortDesc by remember { mutableStateOf(initial?.shortDesc ?: "") }
    var priceText by remember { mutableStateOf((initial?.price ?: 1499).toString()) }
    var origText by remember { mutableStateOf((initial?.originalPrice ?: 2099).toString()) }
    var duration by remember { mutableStateOf(initial?.duration ?: "45 min") }
    var warranty by remember { mutableStateOf(initial?.warrantyLabel ?: "12 Mo") }
    var imageUrl by remember { mutableStateOf(initial?.imageUrl ?: "") }
    var isPopular by remember { mutableStateOf(initial?.isPopular ?: true) }
    var isRecommended by remember { mutableStateOf(initial?.isRecommended ?: false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "Add Service" else "Edit Service") },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Service Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("service_name_input")
                )
                OutlinedTextField(
                    value = category,
                    onValueChange = { category = it },
                    label = { Text("Category (e.g. Display, Battery, Upgrade)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Text("Part / Type", style = MaterialTheme.typography.labelMedium)
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    ServiceKinds.forEach { k ->
                        FilterChip(
                            selected = kind == k,
                            onClick = { kind = k },
                            label = { Text(k.replace("_", " ")) }
                        )
                    }
                }
                OutlinedTextField(
                    value = shortDesc,
                    onValueChange = { shortDesc = it },
                    label = { Text("Short Description") },
                    maxLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = priceText,
                        onValueChange = { priceText = it.filter(Char::isDigit) },
                        label = { Text("Price ₹") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = origText,
                        onValueChange = { origText = it.filter(Char::isDigit) },
                        label = { Text("MRP ₹") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = duration,
                        onValueChange = { duration = it },
                        label = { Text("Duration") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = warranty,
                        onValueChange = { warranty = it },
                        label = { Text("Warranty") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
                ImgBbImagePickerField(imageUrl = imageUrl, onImageUploaded = { imageUrl = it }, label = "Service Photo")
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                    Text("Popular on Home", style = MaterialTheme.typography.bodySmall)
                    Switch(checked = isPopular, onCheckedChange = { isPopular = it })
                }
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                    Text("Recommended Pick", style = MaterialTheme.typography.bodySmall)
                    Switch(checked = isRecommended, onCheckedChange = { isRecommended = it })
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val p = (priceText.toIntOrNull() ?: 999).coerceIn(99, 50000)
                    val mrp = (origText.toIntOrNull() ?: (p + 500)).coerceAtLeast(p)
                    onSave(
                        AdminService(
                            id = initial?.id ?: "",
                            name = name.trim(),
                            category = category.trim().ifBlank { "Hardware" },
                            kind = kind,
                            shortDesc = shortDesc.trim(),
                            price = p,
                            originalPrice = mrp,
                            duration = duration.trim().ifBlank { "45 min" },
                            warrantyLabel = warranty.trim().ifBlank { "12 Mo" },
                            imageUrl = imageUrl,
                            isPopular = isPopular,
                            isRecommended = isRecommended,
                            enabled = initial?.enabled ?: true
                        )
                    )
                },
                enabled = name.isNotBlank() && (priceText.toIntOrNull() ?: 0) >= 99,
                modifier = Modifier.testTag("save_service_button")
            ) {
                Text("Save Service")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
fun BrandEditorDialog(
    initial: AdminBrand?,
    onDismiss: () -> Unit,
    onSave: (AdminBrand) -> Unit
) {
    var name by remember { mutableStateOf(initial?.name ?: "") }
    var monogram by remember { mutableStateOf(initial?.monogram ?: "") }
    var popularModelsText by remember { mutableStateOf(initial?.popularModelsText ?: "") }
    var accentIndex by remember { mutableIntStateOf(initial?.accentIndex ?: 0) }
    var imageUrl by remember { mutableStateOf(initial?.imageUrl ?: "") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "Add Laptop Brand" else "Edit Laptop Brand") },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = {
                        name = it
                        if (initial == null && monogram.length <= 2) {
                            monogram = it.trim().take(2).uppercase(Locale.ROOT)
                        }
                    },
                    label = { Text("Brand Name (e.g. Apple, ASUS ROG, Dell)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("brand_name_input")
                )
                OutlinedTextField(
                    value = monogram,
                    onValueChange = { monogram = it.take(6).uppercase(Locale.ROOT) },
                    label = { Text("Badge Monogram (e.g. AP, ROG)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = popularModelsText,
                    onValueChange = { popularModelsText = it },
                    label = { Text("Popular Series Summary") },
                    maxLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )
                Text("Accent Style", style = MaterialTheme.typography.labelMedium)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    (0..4).forEach { idx ->
                        FilterChip(
                            selected = accentIndex == idx,
                            onClick = { accentIndex = idx },
                            label = { Text("Style ${idx + 1}") }
                        )
                    }
                }
                ImgBbImagePickerField(imageUrl = imageUrl, onImageUploaded = { imageUrl = it }, label = "Brand Logo / Photo")
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(
                        AdminBrand(
                            id = initial?.id ?: "",
                            name = name.trim(),
                            monogram = monogram.trim().ifBlank { name.trim().take(2).uppercase(Locale.ROOT) },
                            popularModelsText = popularModelsText.trim(),
                            imageUrl = imageUrl,
                            accentIndex = accentIndex
                        )
                    )
                },
                enabled = name.isNotBlank(),
                modifier = Modifier.testTag("save_brand_button")
            ) {
                Text("Save Brand")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
fun ModelEditorDialog(
    initial: AdminModel?,
    brands: List<AdminBrand>,
    onDismiss: () -> Unit,
    onSave: (AdminModel) -> Unit
) {
    val firstBrand = brands.firstOrNull()
    var selectedBrandId by remember { mutableStateOf(initial?.brandId?.takeIf { it.isNotBlank() } ?: firstBrand?.id.orEmpty()) }
    var selectedBrandName by remember { mutableStateOf(initial?.brandName?.takeIf { it.isNotBlank() } ?: firstBrand?.name.orEmpty()) }
    var name by remember { mutableStateOf(initial?.name ?: "") }
    var processor by remember { mutableStateOf(initial?.processor ?: "Intel Core i7 / Ryzen 7") }
    var ram by remember { mutableStateOf(initial?.ram ?: "16 GB DDR5") }
    var storage by remember { mutableStateOf(initial?.storage ?: "512 GB NVMe") }
    var screenSize by remember { mutableStateOf(initial?.screenSize ?: "15.6\"") }
    var startPrice by remember { mutableStateOf((initial?.startingRepairPrice ?: 1499).toString()) }
    var imageUrl by remember { mutableStateOf(initial?.imageUrl ?: "") }
    var isPopular by remember { mutableStateOf(initial?.isPopular ?: true) }
    val finishChoices = remember {
        listOf("Silver Frost", "Midnight Slate", "Ocean Blue", "Quartz Rose", "Space Gray", "Cosmic Gold")
    }
    var selectedFinishes by remember { mutableStateOf(initial?.finishes ?: emptyList()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "Add Laptop Model" else "Edit Laptop Model") },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("Select Brand", style = MaterialTheme.typography.labelMedium)
                if (brands.isEmpty()) {
                    Text("Please add a Brand first in the Brands section.", style = MaterialTheme.typography.labelSmall.copy(color = CoralAlert))
                } else {
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        brands.forEach { brand ->
                            FilterChip(
                                selected = selectedBrandId == brand.id,
                                onClick = {
                                    selectedBrandId = brand.id
                                    selectedBrandName = brand.name
                                },
                                label = { Text(brand.name) }
                            )
                        }
                    }
                }
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Model Name (e.g. ROG Strix G16)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("model_name_input")
                )
                OutlinedTextField(
                    value = processor,
                    onValueChange = { processor = it },
                    label = { Text("Processor") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = ram,
                        onValueChange = { ram = it },
                        label = { Text("RAM") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = storage,
                        onValueChange = { storage = it },
                        label = { Text("Storage") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = screenSize,
                        onValueChange = { screenSize = it },
                        label = { Text("Display") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = startPrice,
                        onValueChange = { startPrice = it.filter(Char::isDigit) },
                        label = { Text("Start ₹") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
                ImgBbImagePickerField(imageUrl = imageUrl, onImageUploaded = { imageUrl = it }, label = "Laptop Photo (ImgBB)")
                Text("Available Finishes (only selected appear in User app)", style = MaterialTheme.typography.labelMedium)
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    finishChoices.forEach { fin ->
                        val isSel = fin in selectedFinishes
                        FilterChip(
                            selected = isSel,
                            onClick = {
                                selectedFinishes = if (isSel) selectedFinishes - fin else selectedFinishes + fin
                            },
                            label = { Text(fin) }
                        )
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                    Text("Featured / Popular Model", style = MaterialTheme.typography.bodySmall)
                    Switch(checked = isPopular, onCheckedChange = { isPopular = it })
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(
                        AdminModel(
                            id = initial?.id ?: "",
                            brandId = selectedBrandId,
                            brandName = selectedBrandName,
                            name = name.trim(),
                            processor = processor.trim(),
                            ram = ram.trim(),
                            storage = storage.trim(),
                            screenSize = screenSize.trim(),
                            startingRepairPrice = (startPrice.toIntOrNull() ?: 999).coerceIn(99, 50000),
                            imageUrl = imageUrl,
                            glbUrl = "",
                            finishes = selectedFinishes,
                            isPopular = isPopular
                        )
                    )
                },
                enabled = selectedBrandId.isNotBlank() && name.isNotBlank(),
                modifier = Modifier.testTag("save_model_button")
            ) {
                Text("Save Model")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
fun OfferEditorDialog(
    initial: AdminOffer?,
    onDismiss: () -> Unit,
    onSave: (AdminOffer) -> Unit
) {
    var code by remember { mutableStateOf(initial?.code ?: "") }
    var badge by remember { mutableStateOf(initial?.badge ?: "DEAL") }
    var title by remember { mutableStateOf(initial?.title ?: "") }
    var subtitle by remember { mutableStateOf(initial?.subtitle ?: "") }
    var category by remember { mutableStateOf(initial?.category ?: "Repair") }
    var discountText by remember { mutableStateOf((initial?.discountAmount ?: 300).toString()) }
    var minOrderText by remember { mutableStateOf((initial?.minOrder ?: 999).toString()) }
    var imageUrl by remember { mutableStateOf(initial?.imageUrl ?: "") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "Add Promo Offer" else "Edit Promo Offer") },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = code,
                        onValueChange = { code = it.uppercase(Locale.ROOT).filter { ch -> ch.isLetterOrDigit() }.take(20) },
                        label = { Text("Promo Code") },
                        singleLine = true,
                        modifier = Modifier.weight(1.3f).testTag("offer_code_input")
                    )
                    OutlinedTextField(
                        value = badge,
                        onValueChange = { badge = it.uppercase(Locale.ROOT).take(16) },
                        label = { Text("Badge") },
                        singleLine = true,
                        modifier = Modifier.weight(0.9f)
                    )
                }
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Offer Title") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = subtitle,
                    onValueChange = { subtitle = it },
                    label = { Text("Details / Terms") },
                    maxLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = category,
                    onValueChange = { category = it },
                    label = { Text("Category (Repair, Display, Battery)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = discountText,
                        onValueChange = { discountText = it.filter(Char::isDigit) },
                        label = { Text("Discount ₹") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = minOrderText,
                        onValueChange = { minOrderText = it.filter(Char::isDigit) },
                        label = { Text("Min Order ₹") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
                ImgBbImagePickerField(imageUrl = imageUrl, onImageUploaded = { imageUrl = it }, label = "Offer Banner Photo")
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(
                        AdminOffer(
                            id = initial?.id ?: "",
                            code = code.trim(),
                            badge = badge.trim().ifBlank { "DEAL" },
                            title = title.trim(),
                            subtitle = subtitle.trim(),
                            category = category.trim().ifBlank { "Repair" },
                            enabled = initial?.enabled ?: true,
                            discountAmount = (discountText.toIntOrNull() ?: 200).coerceIn(0, 20000),
                            minOrder = (minOrderText.toIntOrNull() ?: 0).coerceIn(0, 50000),
                            imageUrl = imageUrl
                        )
                    )
                },
                enabled = code.isNotBlank() && title.isNotBlank(),
                modifier = Modifier.testTag("save_offer_button")
            ) {
                Text("Save Offer")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
fun TechnicianEditorDialog(
    initial: AdminTechnician?,
    onDismiss: () -> Unit,
    onSave: (AdminTechnician) -> Unit
) {
    val defaultHub = AdminHubPresets.hubs.first()
    var name by remember { mutableStateOf(initial?.name ?: "") }
    var title by remember { mutableStateOf(initial?.title ?: "Senior Laptop Hardware Engineer") }
    var phone by remember { mutableStateOf(initial?.phone ?: "") }
    var expText by remember { mutableStateOf((initial?.experienceYears ?: 5).toString()) }
    var baseChargeText by remember { mutableStateOf((initial?.baseCharge ?: 199).toString()) }
    var repairsText by remember { mutableStateOf((initial?.completedRepairs ?: 0).toString()) }
    var skillsText by remember { mutableStateOf(initial?.skills?.joinToString(", ") ?: "Display, Motherboard, Thermal") }
    var selectedHub by remember {
        mutableStateOf(
            AdminHubPresets.hubs.find { it.name == initial?.areaName }
                ?: defaultHub.copy(
                    name = initial?.areaName ?: defaultHub.name,
                    mapX = initial?.mapX ?: defaultHub.mapX,
                    mapY = initial?.mapY ?: defaultHub.mapY,
                    lat = initial?.lat ?: defaultHub.lat,
                    lng = initial?.lng ?: defaultHub.lng
                )
        )
    }
    var imageUrl by remember { mutableStateOf(initial?.imageUrl ?: "") }
    var isAvailable by remember { mutableStateOf(initial?.isAvailable ?: true) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "Add Field Engineer" else "Edit Field Engineer") },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Engineer Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("tech_name_input")
                )
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Specialization Title") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it },
                    label = { Text("Phone Number") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = expText,
                        onValueChange = { expText = it.filter(Char::isDigit) },
                        label = { Text("Exp (yrs)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = baseChargeText,
                        onValueChange = { baseChargeText = it.filter(Char::isDigit) },
                        label = { Text("Visit ₹") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = repairsText,
                        onValueChange = { repairsText = it.filter(Char::isDigit) },
                        label = { Text("Jobs") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
                OutlinedTextField(
                    value = skillsText,
                    onValueChange = { skillsText = it },
                    label = { Text("Skills (comma separated)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Text("Dispatch Hub", style = MaterialTheme.typography.labelMedium)
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    AdminHubPresets.hubs.forEach { hub ->
                        FilterChip(
                            selected = selectedHub.name == hub.name,
                            onClick = { selectedHub = hub },
                            label = { Text(hub.name) }
                        )
                    }
                }
                ImgBbImagePickerField(imageUrl = imageUrl, onImageUploaded = { imageUrl = it }, label = "Engineer Photo")
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                    Text("Online / Available", style = MaterialTheme.typography.bodySmall)
                    Switch(checked = isAvailable, onCheckedChange = { isAvailable = it })
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val skills = skillsText.split(",").map { it.trim() }.filter { it.isNotBlank() }
                        .ifEmpty { listOf("Laptop Repair") }
                    onSave(
                        AdminTechnician(
                            id = initial?.id ?: "",
                            name = name.trim(),
                            title = title.trim().ifBlank { "Laptop Hardware Engineer" },
                            experienceYears = (expText.toIntOrNull() ?: 4).coerceIn(0, 50),
                            rating = initial?.rating ?: 4.9,
                            completedRepairs = (repairsText.toIntOrNull() ?: 0).coerceIn(0, 99999),
                            isAvailable = isAvailable,
                            distanceText = initial?.distanceText ?: "Ready • ETA 20 min",
                            baseCharge = (baseChargeText.toIntOrNull() ?: 199).coerceIn(0, 5000),
                            phone = phone.trim(),
                            imageUrl = imageUrl,
                            skills = skills,
                            mapX = selectedHub.mapX,
                            mapY = selectedHub.mapY,
                            lat = selectedHub.lat,
                            lng = selectedHub.lng,
                            areaName = selectedHub.name
                        )
                    )
                },
                enabled = name.isNotBlank(),
                modifier = Modifier.testTag("save_tech_button")
            ) {
                Text("Save Engineer")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
fun CoAdminInviteDialog(
    onDismiss: () -> Unit,
    onCreate: (
        name: String,
        password: String,
        perms: com.example.admin.model.AdminPermissions,
        areaName: String,
        serviceLat: Double,
        serviceLng: Double,
        serviceRadiusKm: Double
    ) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var showPassword by remember { mutableStateOf(false) }
    var canOrders by remember { mutableStateOf(true) }
    var canCatalog by remember { mutableStateOf(true) }
    var canSupport by remember { mutableStateOf(true) }
    var canExperts by remember { mutableStateOf(true) }
    var canMap by remember { mutableStateOf(true) }
    var canHome by remember { mutableStateOf(false) }
    var areaName by remember { mutableStateOf("Jaipur Zone") }
    var radiusText by remember { mutableStateOf("10") }
    var serviceLat by remember { mutableStateOf(26.9124) }
    var serviceLng by remember { mutableStateOf(75.7873) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Create Co-Admin Login & Zone") },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    "Share Name & Password with your Co-Admin. Choose exact permissions and tap the map to set their service zone.",
                    style = MaterialTheme.typography.bodySmall.copy(color = SlateMuted)
                )
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Co-Admin Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("invite_name_input")
                )
                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    label = { Text("Password (min 4 chars)") },
                    singleLine = true,
                    visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                    trailingIcon = {
                        IconButton(onClick = { showPassword = !showPassword }) {
                            Icon(
                                imageVector = if (showPassword) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                                contentDescription = if (showPassword) "Hide password" else "Show password"
                            )
                        }
                    },
                    modifier = Modifier.fillMaxWidth().testTag("invite_password_input")
                )
                Text("Permissions Access", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold, color = InkDark))
                PermToggleRow("Orders & Bookings", canOrders) { canOrders = it }
                PermToggleRow("Services / Brands / Models / Deals", canCatalog) { canCatalog = it }
                PermToggleRow("Home Banners / Categories / Why Us", canHome) { canHome = it }
                PermToggleRow("Support, FAQs, AI Prompts & Complaints", canSupport) { canSupport = it }
                PermToggleRow("Experts & Customer Profiles", canExperts) { canExperts = it }
                PermToggleRow("Live Dispatch Map", canMap) { canMap = it }
                Text("Service Area (Tap map to pin)", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold, color = InkDark))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = areaName,
                        onValueChange = { areaName = it },
                        label = { Text("Area Name") },
                        singleLine = true,
                        modifier = Modifier.weight(1.4f)
                    )
                    OutlinedTextField(
                        value = radiusText,
                        onValueChange = { radiusText = it.filter(Char::isDigit) },
                        label = { Text("Radius km") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(0.8f)
                    )
                }
                val radiusKm = (radiusText.toDoubleOrNull() ?: 10.0).coerceIn(1.0, 200.0)
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
                    modifier = Modifier.fillMaxWidth().height(180.dp)
                ) {
                    AdminLeafletMapView(
                        markers = listOf(
                            AdminLeafletMarker(
                                id = "zone_preview",
                                lat = serviceLat,
                                lng = serviceLng,
                                title = areaName.ifBlank { "Service Zone" },
                                subtitle = "${radiusKm.toInt()} km radius",
                                colorHex = "#7C3AED",
                                radiusMeters = radiusKm * 1000.0
                            )
                        ),
                        centerLat = serviceLat,
                        centerLng = serviceLng,
                        zoom = 10,
                        onMapTap = { lat, lng ->
                            serviceLat = lat
                            serviceLng = lng
                        }
                    )
                }
                Text(
                    String.format(Locale.US, "Pinned: %.4f, %.4f (%d km)", serviceLat, serviceLng, radiusKm.toInt()),
                    style = MaterialTheme.typography.labelSmall.copy(color = PurpleAccent)
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val radiusKm = (radiusText.toDoubleOrNull() ?: 10.0).coerceIn(1.0, 200.0)
                    onCreate(
                        name.trim(),
                        password.trim(),
                        com.example.admin.model.AdminPermissions(
                            canOrders = canOrders,
                            canCatalog = canCatalog,
                            canSupport = canSupport,
                            canExperts = canExperts,
                            canMap = canMap,
                            canHome = canHome
                        ),
                        areaName.trim().ifBlank { "Assigned Zone" },
                        serviceLat,
                        serviceLng,
                        radiusKm
                    )
                },
                enabled = name.trim().isNotEmpty() && password.trim().length >= 4,
                colors = ButtonDefaults.buttonColors(containerColor = PurpleAccent),
                modifier = Modifier.testTag("create_invite_confirm_button")
            ) {
                Text("Create Login")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
private fun PermToggleRow(label: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, style = MaterialTheme.typography.bodySmall.copy(color = InkDark), modifier = Modifier.weight(1f))
        Switch(checked = checked, onCheckedChange = onChange)
    }
}

@Composable
fun PriceCardEditorDialog(
    initial: AdminPriceCard?,
    onDismiss: () -> Unit,
    onSave: (AdminPriceCard) -> Unit
) {
    var issueTitle by remember { mutableStateOf(initial?.issueTitle ?: "") }
    var category by remember { mutableStateOf(initial?.category ?: "Display") }
    var serviceKind by remember { mutableStateOf(initial?.serviceKind ?: "SCREEN") }
    var partsPriceText by remember { mutableStateOf((initial?.partsPrice ?: 1800).toString()) }
    var labourPriceText by remember { mutableStateOf((initial?.labourPrice ?: 499).toString()) }
    var warrantyLabel by remember { mutableStateOf(initial?.warrantyLabel ?: "6 Months Warranty") }
    var details by remember { mutableStateOf(initial?.details ?: "") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "Add Issue Price Card" else "Edit Price Card") },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = issueTitle,
                    onValueChange = { issueTitle = it },
                    label = { Text("Issue Title (e.g. FHD IPS Screen Replacement)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("price_card_title_input")
                )
                OutlinedTextField(
                    value = category,
                    onValueChange = { category = it },
                    label = { Text("Category (e.g. Display, Battery, Keyboard)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Text("Service Kind", style = MaterialTheme.typography.labelMedium)
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    ServiceKinds.forEach { k ->
                        FilterChip(
                            selected = serviceKind == k,
                            onClick = { serviceKind = k },
                            label = { Text(k.replace("_", " ")) }
                        )
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = partsPriceText,
                        onValueChange = { partsPriceText = it.filter(Char::isDigit) },
                        label = { Text("Parts ₹") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = labourPriceText,
                        onValueChange = { labourPriceText = it.filter(Char::isDigit) },
                        label = { Text("Labour ₹") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
                OutlinedTextField(
                    value = warrantyLabel,
                    onValueChange = { warrantyLabel = it },
                    label = { Text("Warranty (e.g. 6 Months Warranty)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = details,
                    onValueChange = { details = it },
                    label = { Text("Issue Scope & Included Checks Details") },
                    minLines = 3,
                    maxLines = 5,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(
                        AdminPriceCard(
                            id = initial?.id ?: "",
                            issueTitle = issueTitle.trim(),
                            category = category.trim().ifBlank { "Hardware" },
                            serviceKind = serviceKind,
                            partsPrice = (partsPriceText.toIntOrNull() ?: 0).coerceIn(0, 100000),
                            labourPrice = (labourPriceText.toIntOrNull() ?: 0).coerceIn(0, 50000),
                            warrantyLabel = warrantyLabel.trim().ifBlank { "90 Days Warranty" },
                            details = details.trim(),
                            enabled = initial?.enabled ?: true
                        )
                    )
                },
                enabled = issueTitle.isNotBlank(),
                modifier = Modifier.testTag("save_price_card_button")
            ) {
                Text("Save Price Card")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
