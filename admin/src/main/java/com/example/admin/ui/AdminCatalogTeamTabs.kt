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
import com.example.admin.model.AdminPriceCard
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
    onOpenCustomerChat: (String) -> Unit,
    onUpdateComplaint: (String, String, String, String, Boolean) -> Unit,
    onSaveStorefront: (AdminStorefrontConfig) -> Unit,
    onSaveBanner: (com.example.admin.model.AdminHomeBanner) -> Unit,
    onDeleteBanner: (String) -> Unit,
    onSaveCategory: (com.example.admin.model.AdminQuickCategory) -> Unit,
    onDeleteCategory: (String) -> Unit,
    onSaveWhy: (com.example.admin.model.AdminWhyChooseUs) -> Unit,
    onDeleteWhy: (String) -> Unit,
    onSaveProblem: (com.example.admin.model.AdminLaptopProblem) -> Unit,
    onDeleteProblem: (String) -> Unit,
    onSaveWarranty: (com.example.admin.model.AdminWarrantyOffer) -> Unit,
    onDeleteWarranty: (String) -> Unit,
    onSavePriceCard: (AdminPriceCard) -> Unit,
    onDeletePriceCard: (String) -> Unit,
    onTogglePriceCard: (String) -> Unit,
    onSaveFaq: (com.example.admin.model.AdminFaq) -> Unit,
    onDeleteFaq: (String) -> Unit,
    onSaveAiConfig: (com.example.admin.model.AdminAiConfig) -> Unit,
    onSetExpertStatus: (String, String) -> Unit
) {
    var editingService by remember { mutableStateOf<AdminService?>(null) }
    var showNewService by remember { mutableStateOf(false) }
    var editingPriceCard by remember { mutableStateOf<AdminPriceCard?>(null) }
    var showNewPriceCard by remember { mutableStateOf(false) }
    var editingBrand by remember { mutableStateOf<AdminBrand?>(null) }
    var showNewBrand by remember { mutableStateOf(false) }
    var editingModel by remember { mutableStateOf<AdminModel?>(null) }
    var showNewModel by remember { mutableStateOf(false) }
    var editingOffer by remember { mutableStateOf<AdminOffer?>(null) }
    var showNewOffer by remember { mutableStateOf(false) }

    val allowedSections = remember(state.adminRole, state.myPermissions) {
        CatalogSection.entries.filter { sec ->
            when (sec) {
                CatalogSection.HOME -> state.can { it.canHome }
                CatalogSection.SERVICES,
                CatalogSection.PRICE_CARDS,
                CatalogSection.BRANDS,
                CatalogSection.MODELS,
                CatalogSection.OFFERS,
                CatalogSection.WARRANTY,
                CatalogSection.PROBLEMS -> state.can { it.canCatalog }
                CatalogSection.SUPPORT -> state.can { it.canSupport }
                CatalogSection.EXPERTS -> state.can { it.canExperts }
            }
        }
    }
    val activeSection = if (state.catalogSection in allowedSections) state.catalogSection
        else allowedSections.firstOrNull() ?: CatalogSection.SERVICES

    if (showNewService || editingService != null) {
        ServiceEditorDialog(
            initial = editingService,
            onDismiss = { showNewService = false; editingService = null },
            onSave = { onSaveService(it); showNewService = false; editingService = null }
        )
    }
    if (showNewPriceCard || editingPriceCard != null) {
        PriceCardEditorDialog(
            initial = editingPriceCard,
            onDismiss = { showNewPriceCard = false; editingPriceCard = null },
            onSave = { onSavePriceCard(it); showNewPriceCard = false; editingPriceCard = null }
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
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(allowedSections) { sec ->
                    val sel = sec == activeSection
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

        when (activeSection) {
            CatalogSection.HOME -> {
                item {
                    HomeControlCards(
                        banners = state.homeBanners,
                        categories = state.quickCategories,
                        whyItems = state.whyChooseUs,
                        onSaveBanner = onSaveBanner,
                        onDeleteBanner = onDeleteBanner,
                        onSaveCategory = onSaveCategory,
                        onDeleteCategory = onDeleteCategory,
                        onSaveWhy = onSaveWhy,
                        onDeleteWhy = onDeleteWhy
                    )
                }
            }
            CatalogSection.WARRANTY -> {
                item {
                    WarrantyControlCards(
                        offers = state.warrantyOffers,
                        onSave = onSaveWarranty,
                        onDelete = onDeleteWarranty
                    )
                }
            }
            CatalogSection.PROBLEMS -> {
                item {
                    ProblemsControlCards(
                        problems = state.laptopProblems,
                        onSaveProblem = onSaveProblem,
                        onDeleteProblem = onDeleteProblem
                    )
                }
            }
            CatalogSection.EXPERTS -> {
                item {
                    ExpertsAndCustomersCards(
                        experts = state.expertApplications,
                        customers = state.customers,
                        onSetExpertStatus = onSetExpertStatus
                    )
                }
            }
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
                                Surface(color = Color(0xFFF1F1F3), shape = CircleShape, modifier = Modifier.minimumInteractiveComponentSize().size(34.dp), onClick = { onAdjustPrice(s.id, 100) }) {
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

            CatalogSection.PRICE_CARDS -> {
                item {
                    CommissionStructureCard(
                        storefront = state.storefront,
                        onSaveStorefront = onSaveStorefront
                    )
                }
                item {
                    SectionAddHeader(
                        title = "Issue Price Cards (${state.priceCards.size})",
                        buttonLabel = "+ Add Price Card",
                        tag = "add_price_card_button",
                        onAdd = { showNewPriceCard = true }
                    )
                }
                if (state.priceCards.isEmpty()) {
                    item {
                        EmptyCatalogHint("No custom Price Cards yet. Add issue rate cards so Engineers see exact parts, labour, and issue scope inside Estimate.")
                    }
                } else {
                    items(state.priceCards, key = { it.id }) { card ->
                        AdminCard(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp)) {
                            Column(
                                modifier = Modifier.fillMaxWidth().padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            card.issueTitle,
                                            style = MaterialTheme.typography.labelLarge.copy(color = if (card.enabled) InkDark else SlateMuted),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            "${card.category} • ${card.serviceKind} • ${card.warrantyLabel}",
                                            style = MaterialTheme.typography.labelSmall.copy(color = SlateMuted),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    IconButton(onClick = { editingPriceCard = card }) {
                                        Icon(Icons.Rounded.Edit, contentDescription = "Edit price card", tint = ElectricBlue)
                                    }
                                    IconButton(onClick = { onDeletePriceCard(card.id) }) {
                                        Icon(Icons.Rounded.Delete, contentDescription = "Delete price card", tint = CoralAlert)
                                    }
                                    Switch(checked = card.enabled, onCheckedChange = { onTogglePriceCard(card.id) })
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        "Parts ₹${card.partsPrice} + Labour ₹${card.labourPrice}",
                                        style = MaterialTheme.typography.labelSmall.copy(color = ElectricBlue, fontWeight = FontWeight.Bold)
                                    )
                                    Text(
                                        "Total ₹${card.partsPrice + card.labourPrice}",
                                        style = MaterialTheme.typography.labelSmall.copy(color = EmeraldSuccess, fontWeight = FontWeight.Bold)
                                    )
                                }
                                if (card.details.isNotBlank()) {
                                    Text(
                                        card.details,
                                        style = MaterialTheme.typography.bodySmall.copy(color = SlateMuted),
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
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
                                    Surface(color = Color(0xFFF1F1F3), shape = RoundedCornerShape(10.dp), modifier = Modifier.size(44.dp)) {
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
                        title = "Laptop Models (${state.models.size})",
                        buttonLabel = "+ Add Model",
                        tag = "add_model_button",
                        onAdd = { showNewModel = true }
                    )
                }
                if (state.brands.isEmpty()) {
                    item { EmptyCatalogHint("Add at least one Brand first, then add laptop models under it.") }
                } else if (state.models.isEmpty()) {
                    item { EmptyCatalogHint("No laptop models added yet. Tap '+ Add Model' to upload a laptop with specs and ImgBB photo.") }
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
                                    Surface(color = Color(0xFFF1F1F3), shape = RoundedCornerShape(10.dp), modifier = Modifier.size(48.dp)) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(Icons.Rounded.LaptopMac, contentDescription = null, tint = ElectricBlue)
                                        }
                                    }
                                }
                                Spacer(Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("${m.brandName} • ${m.name}", style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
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
                    SupportAndAiCards(
                        chats = state.chats,
                        customers = state.customers,
                        bookings = state.bookings,
                        complaints = state.complaints,
                        faqs = state.faqs,
                        aiConfig = state.aiConfig,
                        storefront = state.storefront,
                        onOpenCustomerChat = onOpenCustomerChat,
                        onUpdateComplaint = onUpdateComplaint,
                        onSaveFaq = onSaveFaq,
                        onDeleteFaq = onDeleteFaq,
                        onSaveAiConfig = onSaveAiConfig,
                        onSaveStorefront = onSaveStorefront
                    )
                }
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
    onCreateCoAdminInvite: (
        String,
        String,
        com.example.admin.model.AdminPermissions,
        String,
        Double,
        Double,
        Double
    ) -> Unit,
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
            onCreate = { name, pass, perms, area, lat, lng, radius ->
                onCreateCoAdminInvite(name, pass, perms, area, lat, lng, radius)
                createdPreview = name to pass
                showNewInvite = false
            }
        )
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 24.dp),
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
                            Surface(color = Color(0xFFF1F1F3), shape = RoundedCornerShape(10.dp), modifier = Modifier.minimumInteractiveComponentSize(), onClick = { onLocateTech(tech.id) }) {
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
                                val permSummary = buildList {
                                    if (inv.perms.canOrders) add("Orders")
                                    if (inv.perms.canCatalog) add("Catalog")
                                    if (inv.perms.canHome) add("Home")
                                    if (inv.perms.canSupport) add("Support")
                                    if (inv.perms.canExperts) add("Experts")
                                    if (inv.perms.canMap) add("Map")
                                }.joinToString(" • ").ifBlank { "Limited" }
                                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(inv.displayName, style = MaterialTheme.typography.labelLarge)
                                        Text("Zone: ${inv.areaName.ifBlank { "Assigned" }} (${inv.serviceRadiusKm.toInt()} km)", style = MaterialTheme.typography.labelSmall.copy(color = PurpleAccent))
                                        Text(permSummary, style = MaterialTheme.typography.labelSmall.copy(color = SlateMuted), maxLines = 1, overflow = TextOverflow.Ellipsis)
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
                                        Text("${member.email} • ${member.areaName.ifBlank { "Zone" }} (${member.serviceRadiusKm.toInt()} km)", style = MaterialTheme.typography.labelSmall.copy(color = SlateMuted), maxLines = 1, overflow = TextOverflow.Ellipsis)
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
private fun CommissionStructureCard(
    storefront: AdminStorefrontConfig,
    onSaveStorefront: (AdminStorefrontConfig) -> Unit
) {
    var commissionText by remember(storefront.commissionPercent) { mutableStateOf(storefront.commissionPercent.toString()) }
    var visitChargeText by remember(storefront.defaultVisitCharge) { mutableStateOf(storefront.defaultVisitCharge.toString()) }
    val commPct = (commissionText.toIntOrNull() ?: storefront.commissionPercent).coerceIn(0, 60)
    val partnerPct = 100 - commPct
    val visitCharge = (visitChargeText.toIntOrNull() ?: storefront.defaultVisitCharge).coerceIn(0, 5000)

    AdminCard(modifier = Modifier.fillMaxWidth(), borderAccent = PurpleAccent) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Commission Structure & Visit Charge", style = MaterialTheme.typography.titleSmall)
                    Text("Visit fee adjusts automatically when repair proceeds", style = MaterialTheme.typography.labelSmall.copy(color = SlateMuted))
                }
                Surface(color = PurpleAccent.copy(alpha = 0.12f), shape = RoundedCornerShape(8.dp)) {
                    Text("$commPct% / $partnerPct%", style = MaterialTheme.typography.labelSmall.copy(color = PurpleAccent, fontWeight = FontWeight.Bold), modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp))
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = commissionText,
                    onValueChange = { commissionText = it.filter(Char::isDigit).take(2) },
                    label = { Text("Platform Commission %") },
                    keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = androidx.compose.ui.text.input.KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.weight(1f).testTag("commission_percent_input")
                )
                OutlinedTextField(
                    value = visitChargeText,
                    onValueChange = { visitChargeText = it.filter(Char::isDigit).take(4) },
                    label = { Text("Visit Charge ₹") },
                    keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = androidx.compose.ui.text.input.KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.weight(1f).testTag("visit_charge_input")
                )
            }
            Text(
                "Split: Platform $commPct% • Partner Net $partnerPct% • Visit Adjustment up to ₹$visitCharge",
                style = MaterialTheme.typography.labelSmall.copy(color = InkDark, fontWeight = FontWeight.Medium)
            )
            Button(
                onClick = {
                    onSaveStorefront(
                        storefront.copy(
                            commissionPercent = commPct,
                            defaultVisitCharge = visitCharge
                        )
                    )
                },
                colors = ButtonDefaults.buttonColors(containerColor = PurpleAccent),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth().height(48.dp).testTag("save_commission_button")
            ) {
                Text("Save Commission & Visit Rule", color = PureWhite, fontWeight = FontWeight.Bold)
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
