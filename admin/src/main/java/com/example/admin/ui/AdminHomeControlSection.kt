package com.example.admin.ui

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.ViewInAr
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.admin.model.AdminHomeBanner
import com.example.admin.model.AdminLaptopProblem
import com.example.admin.model.AdminQuickCategory
import com.example.admin.model.AdminWarrantyOffer
import com.example.admin.model.AdminWhyChooseUs
import com.example.admin.theme.AdminCard
import com.example.admin.theme.CoralAlert
import com.example.admin.theme.ElectricBlue
import com.example.admin.theme.EmeraldSuccess
import com.example.admin.theme.InkDark
import com.example.admin.theme.PureWhite
import com.example.admin.theme.PurpleAccent
import com.example.admin.theme.SlateMuted

@Composable
fun HomeControlCards(
    banners: List<AdminHomeBanner>,
    categories: List<AdminQuickCategory>,
    whyItems: List<AdminWhyChooseUs>,
    onSaveBanner: (AdminHomeBanner) -> Unit,
    onDeleteBanner: (String) -> Unit,
    onSaveCategory: (AdminQuickCategory) -> Unit,
    onDeleteCategory: (String) -> Unit,
    onSaveWhy: (AdminWhyChooseUs) -> Unit,
    onDeleteWhy: (String) -> Unit
) {
    var editingBanner by remember { mutableStateOf<AdminHomeBanner?>(null) }
    var showNewBanner by remember { mutableStateOf(false) }
    var editingCat by remember { mutableStateOf<AdminQuickCategory?>(null) }
    var showNewCat by remember { mutableStateOf(false) }
    var editingWhy by remember { mutableStateOf<AdminWhyChooseUs?>(null) }
    var showNewWhy by remember { mutableStateOf(false) }

    if (showNewBanner || editingBanner != null) {
        BannerEditorDialog(
            initial = editingBanner,
            onDismiss = { showNewBanner = false; editingBanner = null },
            onSave = { onSaveBanner(it); showNewBanner = false; editingBanner = null }
        )
    }
    if (showNewCat || editingCat != null) {
        CategoryEditorDialog(
            initial = editingCat,
            onDismiss = { showNewCat = false; editingCat = null },
            onSave = { onSaveCategory(it); showNewCat = false; editingCat = null }
        )
    }
    if (showNewWhy || editingWhy != null) {
        WhyChooseEditorDialog(
            initial = editingWhy,
            onDismiss = { showNewWhy = false; editingWhy = null },
            onSave = { onSaveWhy(it); showNewWhy = false; editingWhy = null }
        )
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        // 16:9 Hero Banners (3-sec carousel + Cloudinary 3D GLB)
        AdminCard(modifier = Modifier.fillMaxWidth(), borderAccent = ElectricBlue) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("16:9 Home Carousel (${banners.size})", style = MaterialTheme.typography.titleSmall)
                        Text("Auto-slides every 3s • ImgBB photos or Cloudinary 3D .glb", style = MaterialTheme.typography.labelSmall.copy(color = SlateMuted))
                    }
                    Surface(
                        color = ElectricBlue,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.height(48.dp).testTag("add_banner_button"),
                        onClick = { showNewBanner = true }
                    ) {
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 12.dp)) {
                            Text("+ Banner", style = MaterialTheme.typography.labelSmall.copy(color = PureWhite, fontWeight = FontWeight.Bold))
                        }
                    }
                }
                if (banners.isEmpty()) {
                    Text("No hero banners yet. Add an image or Cloudinary .glb 3D link.", style = MaterialTheme.typography.bodySmall.copy(color = SlateMuted))
                } else {
                    banners.forEach { b ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (b.mediaType == "GLB_3D") {
                                Surface(color = PurpleAccent.copy(alpha = 0.14f), shape = RoundedCornerShape(10.dp), modifier = Modifier.size(48.dp)) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(Icons.Rounded.ViewInAr, contentDescription = "3D GLB", tint = PurpleAccent)
                                    }
                                }
                            } else {
                                AsyncImage(
                                    model = b.mediaUrl,
                                    contentDescription = b.title,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.size(width = 64.dp, height = 38.dp).clip(RoundedCornerShape(8.dp))
                                )
                            }
                            Spacer(Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(b.title.ifBlank { b.mediaType }, style = MaterialTheme.typography.labelLarge, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text("${b.mediaType} • #${b.order}", style = MaterialTheme.typography.labelSmall.copy(color = if (b.enabled) EmeraldSuccess else SlateMuted))
                            }
                            IconButton(onClick = { editingBanner = b }) {
                                Icon(Icons.Rounded.Edit, contentDescription = "Edit banner", tint = ElectricBlue)
                            }
                            IconButton(onClick = { onDeleteBanner(b.id) }) {
                                Icon(Icons.Rounded.Delete, contentDescription = "Delete banner", tint = CoralAlert)
                            }
                        }
                    }
                }
            }
        }

        // What Needs Fixing Categories (1:1 Icon Upload)
        AdminCard(modifier = Modifier.fillMaxWidth(), borderAccent = PurpleAccent) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("What Needs Fixing? (${categories.size})", style = MaterialTheme.typography.titleSmall)
                        Text("Custom category name + 1:1 icon image (ImgBB)", style = MaterialTheme.typography.labelSmall.copy(color = SlateMuted))
                    }
                    Surface(
                        color = PurpleAccent,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.height(48.dp).testTag("add_category_button"),
                        onClick = { showNewCat = true }
                    ) {
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 12.dp)) {
                            Text("+ Category", style = MaterialTheme.typography.labelSmall.copy(color = PureWhite, fontWeight = FontWeight.Bold))
                        }
                    }
                }
                if (categories.isEmpty()) {
                    Text("No custom categories yet. Add Screen, Battery, Software, etc. with 1:1 icons.", style = MaterialTheme.typography.bodySmall.copy(color = SlateMuted))
                } else {
                    categories.forEach { c ->
                        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            if (c.iconUrl.isNotBlank()) {
                                AsyncImage(
                                    model = c.iconUrl,
                                    contentDescription = c.name,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.size(40.dp).clip(RoundedCornerShape(10.dp))
                                )
                            } else {
                                Surface(color = Color(0xFFEEF2FF), shape = RoundedCornerShape(10.dp), modifier = Modifier.size(40.dp)) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(Icons.Rounded.Image, contentDescription = null, tint = ElectricBlue, modifier = Modifier.size(18.dp))
                                    }
                                }
                            }
                            Spacer(Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(c.name, style = MaterialTheme.typography.labelLarge, maxLines = 1)
                                Text("${c.subtitle} • ${c.targetKind}", style = MaterialTheme.typography.labelSmall.copy(color = SlateMuted), maxLines = 1)
                            }
                            IconButton(onClick = { editingCat = c }) {
                                Icon(Icons.Rounded.Edit, contentDescription = "Edit category", tint = ElectricBlue)
                            }
                            IconButton(onClick = { onDeleteCategory(c.id) }) {
                                Icon(Icons.Rounded.Delete, contentDescription = "Delete category", tint = CoralAlert)
                            }
                        }
                    }
                }
            }
        }

        // Why Choose Us cards
        AdminCard(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Why Choose Us (${whyItems.size})", style = MaterialTheme.typography.titleSmall)
                        Text("Build your own trust highlights for Home", style = MaterialTheme.typography.labelSmall.copy(color = SlateMuted))
                    }
                    Surface(
                        color = EmeraldSuccess,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.height(48.dp).testTag("add_why_button"),
                        onClick = { showNewWhy = true }
                    ) {
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 12.dp)) {
                            Text("+ Card", style = MaterialTheme.typography.labelSmall.copy(color = PureWhite, fontWeight = FontWeight.Bold))
                        }
                    }
                }
                if (whyItems.isEmpty()) {
                    Text("No 'Why Choose Us' cards added yet.", style = MaterialTheme.typography.bodySmall.copy(color = SlateMuted))
                } else {
                    whyItems.forEach { w ->
                        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            if (w.imageUrl.isNotBlank()) {
                                AsyncImage(model = w.imageUrl, contentDescription = w.title, contentScale = ContentScale.Crop, modifier = Modifier.size(38.dp).clip(RoundedCornerShape(8.dp)))
                                Spacer(Modifier.width(10.dp))
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(w.title, style = MaterialTheme.typography.labelLarge, maxLines = 1)
                                Text(w.subtitle, style = MaterialTheme.typography.labelSmall.copy(color = SlateMuted), maxLines = 2)
                            }
                            IconButton(onClick = { editingWhy = w }) {
                                Icon(Icons.Rounded.Edit, contentDescription = "Edit card", tint = ElectricBlue)
                            }
                            IconButton(onClick = { onDeleteWhy(w.id) }) {
                                Icon(Icons.Rounded.Delete, contentDescription = "Delete card", tint = CoralAlert)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ProblemsControlCards(
    problems: List<AdminLaptopProblem>,
    onSaveProblem: (AdminLaptopProblem) -> Unit,
    onDeleteProblem: (String) -> Unit
) {
    var editing by remember { mutableStateOf<AdminLaptopProblem?>(null) }
    var showNew by remember { mutableStateOf(false) }

    if (showNew || editing != null) {
        ProblemEditorDialog(
            initial = editing,
            onDismiss = { showNew = false; editing = null },
            onSave = { onSaveProblem(it); showNew = false; editing = null }
        )
    }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text("Laptop Problems (${problems.size})", style = MaterialTheme.typography.titleMedium)
            Surface(color = ElectricBlue, shape = RoundedCornerShape(10.dp), modifier = Modifier.height(48.dp).testTag("add_problem_button"), onClick = { showNew = true }) {
                Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 12.dp)) {
                    Text("+ Problem", style = MaterialTheme.typography.labelSmall.copy(color = PureWhite, fontWeight = FontWeight.Bold))
                }
            }
        }
        if (problems.isEmpty()) {
            AdminCard(modifier = Modifier.fillMaxWidth()) {
                Text("No custom laptop problems added. Users will also always see a 'Custom' option.", style = MaterialTheme.typography.bodySmall.copy(color = SlateMuted), modifier = Modifier.padding(14.dp))
            }
        } else {
            problems.forEach { p ->
                AdminCard(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp)) {
                    Row(modifier = Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(p.title, style = MaterialTheme.typography.titleSmall)
                            Text("₹${p.estimatedCost} • ${p.estimatedTime} • ${p.severityTag}", style = MaterialTheme.typography.labelSmall.copy(color = ElectricBlue))
                        }
                        IconButton(onClick = { editing = p }) { Icon(Icons.Rounded.Edit, contentDescription = "Edit", tint = ElectricBlue) }
                        IconButton(onClick = { onDeleteProblem(p.id) }) { Icon(Icons.Rounded.Delete, contentDescription = "Delete", tint = CoralAlert) }
                    }
                }
            }
        }
    }
}

@Composable
fun WarrantyControlCards(
    offers: List<AdminWarrantyOffer>,
    onSave: (AdminWarrantyOffer) -> Unit,
    onDelete: (String) -> Unit
) {
    var editing by remember { mutableStateOf<AdminWarrantyOffer?>(null) }
    var showNew by remember { mutableStateOf(false) }

    if (showNew || editing != null) {
        WarrantyOfferDialog(
            initial = editing,
            onDismiss = { showNew = false; editing = null },
            onSave = { onSave(it); showNew = false; editing = null }
        )
    }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text("Warranty Offers (${offers.size})", style = MaterialTheme.typography.titleMedium)
            Surface(color = ElectricBlue, shape = RoundedCornerShape(10.dp), modifier = Modifier.height(48.dp).testTag("add_warranty_button"), onClick = { showNew = true }) {
                Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 12.dp)) {
                    Text("+ Warranty", style = MaterialTheme.typography.labelSmall.copy(color = PureWhite, fontWeight = FontWeight.Bold))
                }
            }
        }
        if (offers.isEmpty()) {
            AdminCard(modifier = Modifier.fillMaxWidth()) {
                Text("Only Admin-added warranty offers appear on the User app.", style = MaterialTheme.typography.bodySmall.copy(color = SlateMuted), modifier = Modifier.padding(14.dp))
            }
        } else {
            offers.forEach { w ->
                AdminCard(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp)) {
                    Row(modifier = Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        if (w.imageUrl.isNotBlank()) {
                            AsyncImage(model = w.imageUrl, contentDescription = w.title, contentScale = ContentScale.Crop, modifier = Modifier.size(40.dp).clip(RoundedCornerShape(8.dp)))
                            Spacer(Modifier.width(10.dp))
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(w.title, style = MaterialTheme.typography.titleSmall)
                            Text("${w.durationLabel} • ₹${w.price} • ${if (w.enabled) "Live" else "Hidden"}", style = MaterialTheme.typography.labelSmall.copy(color = if (w.enabled) EmeraldSuccess else SlateMuted))
                        }
                        IconButton(onClick = { editing = w }) { Icon(Icons.Rounded.Edit, contentDescription = "Edit", tint = ElectricBlue) }
                        IconButton(onClick = { onDelete(w.id) }) { Icon(Icons.Rounded.Delete, contentDescription = "Delete", tint = CoralAlert) }
                    }
                }
            }
        }
    }
}

@Composable
private fun BannerEditorDialog(initial: AdminHomeBanner?, onDismiss: () -> Unit, onSave: (AdminHomeBanner) -> Unit) {
    var title by remember { mutableStateOf(initial?.title.orEmpty()) }
    var subtitle by remember { mutableStateOf(initial?.subtitle.orEmpty()) }
    var mediaType by remember { mutableStateOf(initial?.mediaType ?: "IMAGE") }
    var mediaUrl by remember { mutableStateOf(initial?.mediaUrl.orEmpty()) }
    var bgImageUrl by remember { mutableStateOf(initial?.bgImageUrl.orEmpty()) }
    var bgColorHex by remember { mutableStateOf(initial?.bgColorHex.orEmpty()) }
    var cta by remember { mutableStateOf(initial?.ctaLabel.orEmpty()) }
    var orderText by remember { mutableStateOf((initial?.order ?: 0).toString()) }
    var enabled by remember { mutableStateOf(initial?.enabled ?: true) }
    val backdropPresets = remember {
        listOf(
            "Studio Auto" to "",
            "Cosmic Violet" to "#2E1065",
            "Electric Indigo" to "#1E1B4B",
            "Midnight Blue" to "#0B193D",
            "Emerald Dark" to "#064E3B",
            "Ruby Sunset" to "#7C2D12",
            "Obsidian" to "#0F172A"
        )
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "Add 16:9 Home Banner" else "Edit Banner") },
        text = {
            Column(modifier = Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(selected = mediaType == "IMAGE", onClick = { mediaType = "IMAGE" }, label = { Text("Image (16:9)") })
                    FilterChip(selected = mediaType == "GLB_3D", onClick = { mediaType = "GLB_3D" }, label = { Text("3D Model (.glb)") })
                }
                if (mediaType == "IMAGE") {
                    ImgBbImagePickerField(imageUrl = mediaUrl, onImageUploaded = { mediaUrl = it }, label = "16:9 Banner Image (ImgBB)")
                    Text(
                        "Just upload the image & press Save — title/subtitle/button are completely optional.",
                        style = MaterialTheme.typography.labelSmall.copy(color = SlateMuted)
                    )
                } else {
                    OutlinedTextField(
                        value = mediaUrl,
                        onValueChange = { mediaUrl = it },
                        label = { Text("Cloudinary 3D .glb URL (https://...)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Text(
                        "Holds on Home banner for 40 sec automatically. Choose a custom 3D backdrop image or color below (optional):",
                        style = MaterialTheme.typography.labelSmall.copy(color = SlateMuted)
                    )
                    ImgBbImagePickerField(
                        imageUrl = bgImageUrl,
                        onImageUploaded = { bgImageUrl = it },
                        label = "3D Backdrop Image (Optional, ImgBB)"
                    )
                    androidx.compose.foundation.lazy.LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(backdropPresets) { (label, hex) ->
                            FilterChip(
                                selected = bgColorHex.equals(hex, ignoreCase = true),
                                onClick = { bgColorHex = hex },
                                label = { Text(label) }
                            )
                        }
                    }
                }
                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Title (Optional)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = subtitle, onValueChange = { subtitle = it }, label = { Text("Subtitle (Optional)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = cta, onValueChange = { cta = it }, label = { Text("Button Label (Optional)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = orderText, onValueChange = { orderText = it.filter(Char::isDigit) }, label = { Text("Order (0, 1, 2...)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.fillMaxWidth())
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                    Text("Visible on Home")
                    Switch(checked = enabled, onCheckedChange = { enabled = it })
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(
                        AdminHomeBanner(
                            id = initial?.id.orEmpty(),
                            title = title,
                            subtitle = subtitle,
                            mediaType = mediaType,
                            mediaUrl = mediaUrl,
                            bgImageUrl = bgImageUrl,
                            bgColorHex = bgColorHex,
                            ctaLabel = cta,
                            order = orderText.toIntOrNull() ?: 0,
                            enabled = enabled
                        )
                    )
                },
                enabled = mediaUrl.startsWith("https://"),
                colors = ButtonDefaults.buttonColors(containerColor = ElectricBlue)
            ) { Text("Save") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@Composable
private fun CategoryEditorDialog(initial: AdminQuickCategory?, onDismiss: () -> Unit, onSave: (AdminQuickCategory) -> Unit) {
    var name by remember { mutableStateOf(initial?.name.orEmpty()) }
    var subtitle by remember { mutableStateOf(initial?.subtitle.orEmpty()) }
    var iconUrl by remember { mutableStateOf(initial?.iconUrl.orEmpty()) }
    var targetKind by remember { mutableStateOf(initial?.targetKind ?: "SCREEN") }
    var orderText by remember { mutableStateOf((initial?.order ?: 0).toString()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "Add Category (1:1 Icon)" else "Edit Category") },
        text = {
            Column(modifier = Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                ImgBbImagePickerField(imageUrl = iconUrl, onImageUploaded = { iconUrl = it }, label = "1:1 Icon Image (ImgBB)")
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Category Name") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = subtitle, onValueChange = { subtitle = it }, label = { Text("Short Subtitle") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = targetKind, onValueChange = { targetKind = it }, label = { Text("Target Kind (SCREEN/BATTERY/CUSTOM)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = orderText, onValueChange = { orderText = it.filter(Char::isDigit) }, label = { Text("Order") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.fillMaxWidth())
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(AdminQuickCategory(initial?.id.orEmpty(), name, subtitle, iconUrl, targetKind, orderText.toIntOrNull() ?: 0, true)) },
                enabled = name.isNotBlank(),
                colors = ButtonDefaults.buttonColors(containerColor = ElectricBlue)
            ) { Text("Save") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@Composable
private fun WhyChooseEditorDialog(initial: AdminWhyChooseUs?, onDismiss: () -> Unit, onSave: (AdminWhyChooseUs) -> Unit) {
    var title by remember { mutableStateOf(initial?.title.orEmpty()) }
    var subtitle by remember { mutableStateOf(initial?.subtitle.orEmpty()) }
    var imageUrl by remember { mutableStateOf(initial?.imageUrl.orEmpty()) }
    var orderText by remember { mutableStateOf((initial?.order ?: 0).toString()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "Add 'Why Choose Us' Card" else "Edit Card") },
        text = {
            Column(modifier = Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                ImgBbImagePickerField(imageUrl = imageUrl, onImageUploaded = { imageUrl = it }, label = "Optional Icon/Image (ImgBB)")
                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Heading") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = subtitle, onValueChange = { subtitle = it }, label = { Text("Description") }, minLines = 2, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = orderText, onValueChange = { orderText = it.filter(Char::isDigit) }, label = { Text("Order") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.fillMaxWidth())
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(AdminWhyChooseUs(initial?.id.orEmpty(), title, subtitle, imageUrl, orderText.toIntOrNull() ?: 0, true)) },
                enabled = title.isNotBlank(),
                colors = ButtonDefaults.buttonColors(containerColor = ElectricBlue)
            ) { Text("Save") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@Composable
private fun ProblemEditorDialog(initial: AdminLaptopProblem?, onDismiss: () -> Unit, onSave: (AdminLaptopProblem) -> Unit) {
    var title by remember { mutableStateOf(initial?.title.orEmpty()) }
    var desc by remember { mutableStateOf(initial?.description.orEmpty()) }
    var costText by remember { mutableStateOf((initial?.estimatedCost ?: 499).toString()) }
    var time by remember { mutableStateOf(initial?.estimatedTime ?: "45 min") }
    var severity by remember { mutableStateOf(initial?.severityTag ?: "Medium") }
    var kind by remember { mutableStateOf(initial?.linkedServiceKind ?: "SCREEN") }
    var points by remember { mutableStateOf(initial?.fixPoints?.joinToString(", ").orEmpty()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "Add Laptop Problem" else "Edit Problem") },
        text = {
            Column(modifier = Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Problem Title") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = desc, onValueChange = { desc = it }, label = { Text("Description") }, minLines = 2, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = costText, onValueChange = { costText = it.filter(Char::isDigit) }, label = { Text("Estimated Cost (₹)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = time, onValueChange = { time = it }, label = { Text("Estimated Time") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = severity, onValueChange = { severity = it }, label = { Text("Severity (Low/Medium/High)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = kind, onValueChange = { kind = it }, label = { Text("Service Kind") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = points, onValueChange = { points = it }, label = { Text("Fix Checklist (comma separated)") }, modifier = Modifier.fillMaxWidth())
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(
                        AdminLaptopProblem(
                            id = initial?.id.orEmpty(),
                            title = title,
                            description = desc,
                            severityTag = severity,
                            estimatedTime = time,
                            estimatedCost = costText.toIntOrNull() ?: 0,
                            linkedServiceKind = kind,
                            fixPoints = points.split(",").map { it.trim() }.filter { it.isNotBlank() },
                            hotspotZone = kind.lowercase(),
                            enabled = true
                        )
                    )
                },
                enabled = title.isNotBlank(),
                colors = ButtonDefaults.buttonColors(containerColor = ElectricBlue)
            ) { Text("Save") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@Composable
private fun WarrantyOfferDialog(initial: AdminWarrantyOffer?, onDismiss: () -> Unit, onSave: (AdminWarrantyOffer) -> Unit) {
    var title by remember { mutableStateOf(initial?.title.orEmpty()) }
    var subtitle by remember { mutableStateOf(initial?.subtitle.orEmpty()) }
    var badge by remember { mutableStateOf(initial?.badge ?: "WARRANTY") }
    var duration by remember { mutableStateOf(initial?.durationLabel ?: "6 Months") }
    var priceText by remember { mutableStateOf((initial?.price ?: 0).toString()) }
    var imageUrl by remember { mutableStateOf(initial?.imageUrl.orEmpty()) }
    var enabled by remember { mutableStateOf(initial?.enabled ?: true) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "Add Warranty Offer" else "Edit Warranty Offer") },
        text = {
            Column(modifier = Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                ImgBbImagePickerField(imageUrl = imageUrl, onImageUploaded = { imageUrl = it }, label = "Optional Image (ImgBB)")
                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Offer Title") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = subtitle, onValueChange = { subtitle = it }, label = { Text("Coverage Details") }, minLines = 2, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = badge, onValueChange = { badge = it }, label = { Text("Badge (e.g. POPULAR)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = duration, onValueChange = { duration = it }, label = { Text("Duration (e.g. 12 Months)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = priceText, onValueChange = { priceText = it.filter(Char::isDigit) }, label = { Text("Price (₹)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.fillMaxWidth())
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                    Text("Visible to Users")
                    Switch(checked = enabled, onCheckedChange = { enabled = it })
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(AdminWarrantyOffer(initial?.id.orEmpty(), title, subtitle, badge, duration, priceText.toIntOrNull() ?: 0, imageUrl, enabled)) },
                enabled = title.isNotBlank(),
                colors = ButtonDefaults.buttonColors(containerColor = ElectricBlue)
            ) { Text("Save") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}
