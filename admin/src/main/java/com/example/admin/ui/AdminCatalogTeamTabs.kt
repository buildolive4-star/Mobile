package com.example.admin.ui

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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.LaptopMac
import androidx.compose.material.icons.rounded.LocalOffer
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material.icons.rounded.SupportAgent
import androidx.compose.material.icons.rounded.ViewInAr
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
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
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.admin.R
import com.example.admin.model.AdminBrand
import com.example.admin.model.AdminCoAdminInvite
import com.example.admin.model.AdminMemberRecord
import com.example.admin.model.AdminModel
import com.example.admin.model.AdminOffer
import com.example.admin.model.AdminService
import com.example.admin.model.AdminStorefrontConfig
import com.example.admin.model.AdminTechnician
import com.example.admin.model.AdminUiState
import com.example.admin.model.CatalogSection
import com.example.admin.theme.AdminCard
import com.example.admin.theme.CoralAlert
import com.example.admin.theme.ElectricBlue
import com.example.admin.theme.EmeraldSuccess
import com.example.admin.theme.InkDark
import com.example.admin.theme.MistText
import com.example.admin.theme.PureWhite
import com.example.admin.theme.PurpleAccent
import com.example.admin.theme.SlateMuted
import com.example.admin.theme.VibrantOrange

@Composable
fun CatalogTab(
    state: AdminUiState,
    onSelectSection: (CatalogSection) -> Unit,
    onSaveService: (AdminService) -> Unit,
    onDeleteService: (String) -> Unit,
    onAdjustPrice: (String, Int) -> Unit,
    onToggleService: (String) -> Unit,
    onSaveBrand: (AdminBrand) -> Unit,
    onDeleteBrand: (String) -> Unit,
    onSaveModel: (AdminModel) -> Unit,
    onDeleteModel: (String) -> Unit,
    onSaveOffer: (AdminOffer) -> Unit,
    onDeleteOffer: (String) -> Unit,
    onToggleOffer: (String) -> Unit,
    onReplyChat: (String) -> Unit,
    onResolveComplaint: (String) -> Unit,
    onSaveStorefront: (AdminStorefrontConfig) -> Unit
) {
    var replyText by remember { mutableStateOf("") }
    var editingService by remember { mutableStateOf<AdminService?>(null) }
    var showNewService by remember { mutableStateOf(false) }
    var editingBrand by remember { mutableStateOf<AdminBrand?>(null) }
    var showNewBrand by remember { mutableStateOf(false) }
    var editingModel by remember { mutableStateOf<AdminModel?>(null) }
    var showNewModel by remember { mutableStateOf(false) }
    var editingOffer by remember { mutableStateOf<AdminOffer?>(null) }
    var showNewOffer by remember { mutableStateOf(false) }

    if (showNewService || editingService != null) {
        ServiceEditorDialog(
            initial = editingService,
            onDismiss = { showNewService = false; editingService = null },
            onSave = { onSaveService(it); showNewService = false; editingService = null }
        )
    }
    if (showNewBrand || editingBrand != null) {
        BrandEditorDialog(
            initial = editingBrand,
            onDismiss = { showNewBrand = false; editingBrand = null },
            onSave = { onSaveBrand(it); showNewBrand = false; editingBrand = null }
        )
    }
    if (showNewModel || editingModel != null) {
        ModelEditorDialog(
            initial = editingModel,
            brands = state.brands,
            onDismiss = { showNewModel = false; editingModel = null },
            onSave = { onSaveModel(it); showNewModel = false; editingModel = null }
        )
    }
    if (showNewOffer || editingOffer != null) {
        OfferEditorDialog(
            initial = editingOffer,
            onDismiss = { showNewOffer = false; editingOffer = null },
            onSave = { onSaveOffer(it); showNewOffer = false; editingOffer = null }
        )
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 104.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(CatalogSection.entries) { sec ->
                    val sel = sec == state.catalogSection
                    Surface(
                        color = if (sel) ElectricBlue else PureWhite,
                        shape = RoundedCornerShape(50),
                        border = BorderStroke(1.dp, if (sel) ElectricBlue else Color(0xFFE2E8F0)),
                        modifier = Modifier.height(48.dp),
                        onClick = { onSelectSection(sec) }
                    ) {
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 16.dp)) {
                            Text(
                                sec.label,
                                style = MaterialTheme.typography.labelMedium.copy(
                                    color = if (sel) PureWhite else InkDark,
                                    fontWeight = if (sel) FontWeight.Bold else FontWeight.Medium
                                )
                            )
                        }
                    }
                }
            }
        }

        when (state.catalogSection) {
            CatalogSection.SERVICES -> {
                item {
                    SectionAddHeader(
                        title = "Repair Services (${state.services.size})",
                        buttonLabel = "+ Add Service",
                        tag = "add_service_button",
                        onAdd = { showNewService = true }
                    )
                }
                if (state.services.isEmpty()) {
                    item { EmptyCatalogHint("No repair services added yet. Tap '+ Add Service' to publish services live to ARU User.") }
                } else {
                    items(state.services, key = { it.id }) { s ->
                        AdminCard(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                if (s.imageUrl.isNotBlank()) {
                                    AsyncImage(
                                        model = s.imageUrl,
                                        contentDescription = s.name,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.size(44.dp).clip(RoundedCornerShape(10.dp))
                                    )
                                    Spacer(Modifier.width(10.dp))
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(s.name, style = MaterialTheme.typography.labelLarge.copy(color = if (s.enabled) InkDark else SlateMuted), maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text("₹${s.price} • ${s.kind} • ${if (s.enabled) "Live" else "Paused"}", style = MaterialTheme.typography.labelSmall.copy(color = if (s.enabled) ElectricBlue else SlateMuted))
                                }
                                Surface(color = Color(0xFFF1F5F9), shape = CircleShape, modifier = Modifier.minimumInteractiveComponentSize().size(34.dp), onClick = { onAdjustPrice(s.id, -100) }) {
                                    Box(contentAlignment = Alignment.Center) { Icon(Icons.Rounded.Remove, contentDescription = "Decrease price", tint = InkDark, modifier = Modifier.size(16.dp)) }
                                }
                                Spacer(Modifier.width(4.dp))
                                Surface(color = Color(0xFFEEF2FF), shape = CircleShape, modifier = Modifier.minimumInteractiveComponentSize().size(34.dp), onClick = { onAdjustPrice(s.id, 100) }) {
                                    Box(contentAlignment = Alignment.Center) { Icon(Icons.Rounded.Add, contentDescription = "Increase price", tint = ElectricBlue, modifier = Modifier.size(16.dp)) }
                                }
                                IconButton(onClick = { editingService = s }) {
                                    Icon(Icons.Rounded.Edit, contentDescription = "Edit service", tint = ElectricBlue)
                                }
                                IconButton(onClick = { onDeleteService(s.id) }) {
                                    Icon(Icons.Rounded.Delete, contentDescription = "Delete service", tint = CoralAlert)
                                }
                                Switch(checked = s.enabled, onCheckedChange = { onToggleService(s.id) })
                            }
                        }
                    }
                }
            }

            CatalogSection.BRANDS -> {
                item {
                    SectionAddHeader(
                        title = "Laptop Brands (${state.brands.size})",
                        buttonLabel = "+ Add Brand",
                        tag = "add_brand_button",
                        onAdd = { showNewBrand = true }
                    )
                }
                if (state.brands.isEmpty()) {
                    item { EmptyCatalogHint("No laptop brands added yet. Add Apple, ASUS, Dell, HP, Lenovo, etc.") }
                } else {
                    items(state.brands, key = { it.id }) { b ->
                        AdminCard(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                if (b.imageUrl.isNotBlank()) {
                                    AsyncImage(
                                        model = b.imageUrl,
                                        contentDescription = b.name,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.size(44.dp).clip(RoundedCornerShape(10.dp))
                                    )
                                } else {
                                    Surface(color = Color(0xFFEEF2FF), shape = RoundedCornerShape(10.dp), modifier = Modifier.size(44.dp)) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Text(b.monogram, style = MaterialTheme.typography.titleSmall.copy(color = ElectricBlue, fontWeight = FontWeight.Bold))
                                        }
                                    }
                                }
                                Spacer(Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(b.name, style = MaterialTheme.typography.titleSmall, maxLines = 1)
                                    Text(b.popularModelsText.ifBlank { "Monogram: ${b.monogram}" }, style = MaterialTheme.typography.labelSmall.copy(color = SlateMuted), maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                                IconButton(onClick = { editingBrand = b }) {
                                    Icon(Icons.Rounded.Edit, contentDescription = "Edit brand", tint = ElectricBlue)
                                }
                                IconButton(onClick = { onDeleteBrand(b.id) }) {
                                    Icon(Icons.Rounded.Delete, contentDescription = "Delete brand", tint = CoralAlert)
                                }
                            }
                        }
                    }
                }
            }

            CatalogSection.MODELS -> {
                item {
                    SectionAddHeader(
                        title = "Laptop Models & 3D (${state.models.size})",
                        buttonLabel = "+ Add Model",
                        tag = "add_model_button",
                        onAdd = { showNewModel = true }
                    )
                }
                if (state.brands.isEmpty()) {
                    item { EmptyCatalogHint("Add at least one Brand first, then add laptop models under it.") }
                } else if (state.models.isEmpty()) {
                    item { EmptyCatalogHint("No laptop models added yet. Tap '+ Add Model' to upload a laptop with specs, ImgBB photo, and optional .glb 3D model.") }
                } else {
                    items(state.models, key = { it.id }) { m ->
                        AdminCard(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                if (m.imageUrl.isNotBlank()) {
                                    AsyncImage(
                                        model = m.imageUrl,
                                        contentDescription = m.name,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.size(48.dp).clip(RoundedCornerShape(10.dp))
                                    )
                                } else {
                                    Surface(color = Color(0xFFEEF2FF), shape = RoundedCornerShape(10.dp), modifier = Modifier.size(48.dp)) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(Icons.Rounded.LaptopMac, contentDescription = null, tint = ElectricBlue)
                                        }
                                    }
                                }
                                Spacer(Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Text("${m.brandName} • ${m.name}", style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f, fill = false))
                                        if (m.glbUrl.isNotBlank()) {
                                            Icon(Icons.Rounded.ViewInAr, contentDescription = "3D GLB linked", tint = PurpleAccent, modifier = Modifier.size(16.dp))
                                        }
                                    }
                                    Text("${m.processor} • ${m.ram} • From ₹${m.startingRepairPrice}", style = MaterialTheme.typography.labelSmall.copy(color = SlateMuted), maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                                IconButton(onClick = { editingModel = m }) {
                                    Icon(Icons.Rounded.Edit, contentDescription = "Edit model", tint = ElectricBlue)
                                }
                                IconButton(onClick = { onDeleteModel(m.id) }) {
                                    Icon(Icons.Rounded.Delete, contentDescription = "Delete model", tint = CoralAlert)
                                }
                            }
                        }
                    }
                }
            }

            CatalogSection.OFFERS -> {
                item {
                    SectionAddHeader(
                        title = "Promo Offers (${state.offers.size})",
                        buttonLabel = "+ Add Offer",
                        tag = "add_offer_button",
                        onAdd = { showNewOffer = true }
                    )
                }
                if (state.offers.isEmpty()) {
                    item { EmptyCatalogHint("No promo offers added yet. Tap '+ Add Offer' to publish live coupons.") }
                } else {
                    items(state.offers, key = { it.id }) { o ->
                        AdminCard(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp)) {
                            Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                                if (o.imageUrl.isNotBlank()) {
                                    AsyncImage(model = o.imageUrl, contentDescription = o.title, contentScale = ContentScale.Crop, modifier = Modifier.size(40.dp).clip(RoundedCornerShape(10.dp)))
                                } else {
                                    Icon(Icons.Rounded.LocalOffer, contentDescription = null, tint = if (o.enabled) VibrantOrange else SlateMuted, modifier = Modifier.size(22.dp))
                                }
                                Spacer(Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("${o.code} • ${o.title}", style = MaterialTheme.typography.labelLarge, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text("₹${o.discountAmount} off (Min ₹${o.minOrder}) • ${if (o.enabled) "Active" else "Paused"}", style = MaterialTheme.typography.labelSmall.copy(color = if (o.enabled) EmeraldSuccess else SlateMuted))
                                }
                                IconButton(onClick = { editingOffer = o }) {
                                    Icon(Icons.Rounded.Edit, contentDescription = "Edit offer", tint = ElectricBlue)
                                }
                                IconButton(onClick = { onDeleteOffer(o.id) }) {
                                    Icon(Icons.Rounded.Delete, contentDescription = "Delete offer", tint = CoralAlert)
                                }
                                Switch(checked = o.enabled, onCheckedChange = { onToggleOffer(o.id) })
                            }
                        }
                    }
                }
            }

            CatalogSection.SUPPORT -> {
                item {
                    AdminCard(modifier = Modifier.fillMaxWidth(), borderAccent = PurpleAccent) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Rounded.SupportAgent, contentDescription = null, tint = PurpleAccent)
                                Spacer(Modifier.width(8.dp))
                                Text("Live Reply to User Chat", style = MaterialTheme.typography.titleSmall)
                            }
                            if (state.chats.isEmpty()) {
                                Text("No customer chat messages yet.", style = MaterialTheme.typography.labelSmall.copy(color = SlateMuted))
                            } else {
                                state.chats.takeLast(3).forEach { msg ->
                                    Text("${if (msg.isFromUser) "Customer" else "Admin"}: ${msg.text}", style = MaterialTheme.typography.labelSmall.copy(color = if (msg.isFromUser) ElectricBlue else MistText), maxLines = 2, overflow = TextOverflow.Ellipsis)
                                }
                            }
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedTextField(
                                    value = replyText,
                                    onValueChange = { replyText = it },
                                    placeholder = { Text("Type live reply...") },
                                    singleLine = true,
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier.weight(1f),
                                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = PurpleAccent, unfocusedBorderColor = Color(0xFFE2E8F0), focusedContainerColor = PureWhite, unfocusedContainerColor = PureWhite)
                                )
                                Surface(
                                    color = PurpleAccent,
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier.size(48.dp),
                                    onClick = { if (replyText.isNotBlank()) { onReplyChat(replyText); replyText = "" } }
                                ) {
                                    Box(contentAlignment = Alignment.Center) { Icon(Icons.AutoMirrored.Rounded.Send, contentDescription = "Send reply", tint = PureWhite, modifier = Modifier.size(20.dp)) }
                                }
                            }
                        }
                    }
                }
                item {
                    AdminCard(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("Complaint Tickets (${state.complaints.size})", style = MaterialTheme.typography.titleSmall)
                            if (state.complaints.isEmpty()) {
                                Text("No support complaints raised.", style = MaterialTheme.typography.labelSmall.copy(color = SlateMuted))
                            } else {
                                state.complaints.forEach { c ->
                                    val resolved = c.status.contains("Resolved", ignoreCase = true)
                                    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text("${c.id} • ${c.subject}", style = MaterialTheme.typography.labelMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                            Text(c.status, style = MaterialTheme.typography.labelSmall.copy(color = if (resolved) EmeraldSuccess else VibrantOrange))
                                        }
                                        if (!resolved) {
                                            Surface(color = EmeraldSuccess.copy(alpha = 0.14f), shape = RoundedCornerShape(10.dp), modifier = Modifier.minimumInteractiveComponentSize(), onClick = { onResolveComplaint(c.id) }) {
                                                Text("Resolve", style = MaterialTheme.typography.labelSmall.copy(color = EmeraldSuccess, fontWeight = FontWeight.Bold), modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp))
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
                item {
                    StorefrontSettingsCard(
                        config = state.storefront,
                        onSave = onSaveStorefront
                    )
                }
            }
        }
    }
}

@Composable
private fun StorefrontSettingsCard(
    config: AdminStorefrontConfig,
    onSave: (AdminStorefrontConfig) -> Unit
) {
    var storeName by remember(config.storeName) { mutableStateOf(config.storeName) }
    var tagline by remember(config.tagline) { mutableStateOf(config.tagline) }
    var supportPhone by remember(config.supportPhone) { mutableStateOf(config.supportPhone) }
    var whatsapp by remember(config.whatsappNumber) { mutableStateOf(config.whatsappNumber) }
    var areasText by remember(config.serviceAreas) { mutableStateOf(config.serviceAreas.joinToString(", ")) }

    AdminCard(modifier = Modifier.fillMaxWidth(), borderAccent = ElectricBlue) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.Storefront, contentDescription = null, tint = ElectricBlue)
                Spacer(Modifier.width(8.dp))
                Column {
                    Text("Live Storefront & Contact Settings", style = MaterialTheme.typography.titleSmall)
                    Text("Updates ARU User header, Call/WhatsApp & service areas live", style = MaterialTheme.typography.labelSmall.copy(color = SlateMuted))
                }
            }
            OutlinedTextField(
                value = storeName,
                onValueChange = { storeName = it },
                label = { Text("Store Brand Name") },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth().testTag("storefront_name_input")
            )
            OutlinedTextField(
                value = tagline,
                onValueChange = { tagline = it },
                label = { Text("Banner Tagline") },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = supportPhone,
                onValueChange = { supportPhone = it },
                label = { Text("Support Phone (e.g. +919876543210)") },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth().testTag("storefront_phone_input")
            )
            OutlinedTextField(
                value = whatsapp,
                onValueChange = { whatsapp = it },
                label = { Text("WhatsApp Number with country code (e.g. 919876543210)") },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth().testTag("storefront_whatsapp_input")
            )
            OutlinedTextField(
                value = areasText,
                onValueChange = { areasText = it },
                label = { Text("Service Areas (comma separated cities/hubs)") },
                minLines = 2,
                maxLines = 3,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth().testTag("storefront_areas_input")
            )
            Button(
                onClick = {
                    val areas = areasText.split(",").map { it.trim() }.filter { it.isNotBlank() }
                    onSave(
                        AdminStorefrontConfig(
                            storeName = storeName,
                            tagline = tagline,
                            supportPhone = supportPhone,
                            whatsappNumber = whatsapp,
                            serviceAreas = areas
                        )
                    )
                },
                colors = ButtonDefaults.buttonColors(containerColor = ElectricBlue),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth().height(48.dp).testTag("storefront_save_button")
            ) {
                Text("Save & Sync Live to ARU User", color = PureWhite, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun TeamTab(
    state: AdminUiState,
    onSaveTech: (AdminTechnician) -> Unit,
    onDeleteTech: (String) -> Unit,
    onToggleTech: (String) -> Unit,
    onLocateTech: (String) -> Unit,
    onCreateCoAdminInvite: (String, String) -> Unit,
    onToggleInviteActive: (AdminCoAdminInvite) -> Unit,
    onDeleteInvite: (String) -> Unit,
    onSetCoAdminActive: (AdminMemberRecord, Boolean) -> Unit,
    onSignOut: () -> Unit
) {
    var showNewTech by remember { mutableStateOf(false) }
    var editingTech by remember { mutableStateOf<AdminTechnician?>(null) }
    var showNewInvite by remember { mutableStateOf(false) }
    var createdPreview by remember { mutableStateOf<Pair<String, String>?>(null) }

    if (showNewTech || editingTech != null) {
        TechnicianEditorDialog(
            initial = editingTech,
            onDismiss = { showNewTech = false; editingTech = null },
            onSave = { onSaveTech(it); showNewTech = false; editingTech = null }
        )
    }

    if (showNewInvite) {
        CoAdminInviteDialog(
            onDismiss = { showNewInvite = false },
            onCreate = { name, pass ->
                onCreateCoAdminInvite(name, pass)
                createdPreview = name to pass
                showNewInvite = false
            }
        )
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 104.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            SectionAddHeader(
                title = "Field Engineers (${state.onlineTechsCount}/${state.technicians.size})",
                buttonLabel = "+ Add Engineer",
                tag = "add_engineer_button",
                onAdd = { showNewTech = true }
            )
        }
        if (state.technicians.isEmpty()) {
            item { EmptyCatalogHint("No engineers added yet. Add engineers here so orders can be assigned and tracked live on map.") }
        } else {
            items(state.technicians, key = { it.id }) { tech ->
                val jobs = state.bookings.count { it.technicianId == tech.id && (it.status == "ACTIVE" || it.status == "PENDING") }
                AdminCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            if (tech.imageUrl.isNotBlank()) {
                                AsyncImage(
                                    model = tech.imageUrl,
                                    contentDescription = tech.name,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.size(48.dp).clip(RoundedCornerShape(14.dp))
                                )
                            } else {
                                Image(
                                    painterResource(R.drawable.img_laptop_tech_1797751494247),
                                    contentDescription = tech.name,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.size(48.dp).clip(RoundedCornerShape(14.dp))
                                )
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(tech.name, style = MaterialTheme.typography.titleSmall)
                                Text(tech.title, style = MaterialTheme.typography.labelSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text("${tech.areaName} • $jobs active", style = MaterialTheme.typography.labelSmall.copy(color = SlateMuted))
                            }
                            Switch(checked = tech.isAvailable, onCheckedChange = { onToggleTech(tech.id) })
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
                                Surface(color = Color(0xFFFEF3C7), shape = RoundedCornerShape(50)) {
                                    Text("★ ${tech.rating}", style = MaterialTheme.typography.labelSmall.copy(color = Color(0xFF92400E), fontWeight = FontWeight.Bold), modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp))
                                }
                                IconButton(onClick = { editingTech = tech }) {
                                    Icon(Icons.Rounded.Edit, contentDescription = "Edit engineer", tint = ElectricBlue)
                                }
                                IconButton(onClick = { onDeleteTech(tech.id) }) {
                                    Icon(Icons.Rounded.Delete, contentDescription = "Delete engineer", tint = CoralAlert)
                                }
                            }
                            Surface(color = Color(0xFFEEF2FF), shape = RoundedCornerShape(10.dp), modifier = Modifier.minimumInteractiveComponentSize(), onClick = { onLocateTech(tech.id) }) {
                                Row(modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Rounded.Map, contentDescription = null, tint = ElectricBlue, modifier = Modifier.size(14.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("Locate on Map", style = MaterialTheme.typography.labelSmall.copy(color = ElectricBlue, fontWeight = FontWeight.Bold))
                                }
                            }
                        }
                    }
                }
            }
        }

        if (state.isSuperAdmin) {
            item {
                AdminCard(modifier = Modifier.fillMaxWidth(), borderAccent = PurpleAccent) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                Icon(Icons.Rounded.AdminPanelSettings, contentDescription = null, tint = PurpleAccent)
                                Spacer(Modifier.width(8.dp))
                                Column {
                                    Text("Co-Admin Access Control", style = MaterialTheme.typography.titleSmall)
                                    Text("Only you (${state.adminEmail}) can create or revoke Co-Admin logins", style = MaterialTheme.typography.labelSmall.copy(color = SlateMuted))
                                }
                            }
                        }
                        Button(
                            onClick = { showNewInvite = true },
                            colors = ButtonDefaults.buttonColors(containerColor = PurpleAccent),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth().height(48.dp).testTag("create_coadmin_button")
                        ) {
                            Text("+ Create Co-Admin Name & Password", color = PureWhite, fontWeight = FontWeight.Bold)
                        }
                        createdPreview?.let { (cName, cPass) ->
                            Surface(color = EmeraldSuccess.copy(alpha = 0.1f), shape = RoundedCornerShape(12.dp), border = BorderStroke(1.dp, EmeraldSuccess.copy(alpha = 0.35f)), modifier = Modifier.fillMaxWidth()) {
                                Column(modifier = Modifier.padding(10.dp)) {
                                    Text("Share these credentials with your Co-Admin:", style = MaterialTheme.typography.labelSmall.copy(color = EmeraldSuccess, fontWeight = FontWeight.Bold))
                                    Text("Name: $cName\nPassword: $cPass", style = MaterialTheme.typography.bodySmall.copy(color = InkDark, fontWeight = FontWeight.SemiBold))
                                }
                            }
                        }
                        if (state.coAdminInvites.isNotEmpty()) {
                            Text("Issued Co-Admin Logins", style = MaterialTheme.typography.labelMedium.copy(color = InkDark, fontWeight = FontWeight.Bold))
                            state.coAdminInvites.forEach { inv ->
                                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(inv.displayName, style = MaterialTheme.typography.labelLarge)
                                        Text(if (inv.active) "Active invite" else "Paused", style = MaterialTheme.typography.labelSmall.copy(color = if (inv.active) EmeraldSuccess else SlateMuted))
                                    }
                                    Switch(checked = inv.active, onCheckedChange = { onToggleInviteActive(inv) })
                                    IconButton(onClick = { onDeleteInvite(inv.inviteHash) }) {
                                        Icon(Icons.Rounded.Delete, contentDescription = "Delete invite", tint = CoralAlert)
                                    }
                                }
                            }
                        }
                        if (state.coAdmins.isNotEmpty()) {
                            Text("Active Co-Admin Accounts", style = MaterialTheme.typography.labelMedium.copy(color = InkDark, fontWeight = FontWeight.Bold))
                            state.coAdmins.forEach { member ->
                                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(member.displayName, style = MaterialTheme.typography.labelLarge)
                                        Text(member.email, style = MaterialTheme.typography.labelSmall.copy(color = SlateMuted), maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    }
                                    Switch(checked = member.active, onCheckedChange = { onSetCoAdminActive(member, !member.active) })
                                }
                            }
                        }
                    }
                }
            }
        }

        item {
            AdminCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            if (state.isSuperAdmin) "SUPER ADMIN" else "CO-ADMIN (${state.adminDisplayName})",
                            style = MaterialTheme.typography.labelSmall.copy(color = if (state.isSuperAdmin) ElectricBlue else PurpleAccent, fontWeight = FontWeight.Bold)
                        )
                        Text(state.adminEmail.ifBlank { "Google Account" }, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                    Surface(
                        color = Color(0xFFFEF2F2),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, Color(0xFFFCA5A5)),
                        modifier = Modifier.minimumInteractiveComponentSize(),
                        onClick = onSignOut
                    ) {
                        Text(
                            "Sign Out",
                            style = MaterialTheme.typography.labelMedium.copy(color = Color(0xFFB91C1C), fontWeight = FontWeight.Bold),
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SectionAddHeader(
    title: String,
    buttonLabel: String,
    tag: String,
    onAdd: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(title, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
        Surface(
            color = ElectricBlue,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.height(48.dp).testTag(tag),
            onClick = onAdd
        ) {
            Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 14.dp)) {
                Text(buttonLabel, style = MaterialTheme.typography.labelMedium.copy(color = PureWhite, fontWeight = FontWeight.Bold, fontSize = 12.sp))
            }
        }
    }
}

@Composable
private fun EmptyCatalogHint(text: String) {
    AdminCard(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = text,
            style = MaterialTheme.typography.bodySmall.copy(color = SlateMuted),
            modifier = Modifier.padding(16.dp)
        )
    }
}
