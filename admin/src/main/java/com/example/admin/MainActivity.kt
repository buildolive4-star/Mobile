package com.example.admin

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color as AndroidColor
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.admin.auth.AdminGoogleAuthScreen
import com.example.admin.auth.CoAdminUnlockScreen
import com.example.admin.auth.adminAuthUserFlow
import com.example.admin.auth.signOutAdmin
import com.example.admin.data.AdminContentRepository
import com.example.admin.data.AdminFirestoreRepository
import com.example.admin.model.AdminAiConfig
import com.example.admin.model.AdminBrand
import com.example.admin.model.AdminCoAdminInvite
import com.example.admin.model.AdminFaq
import com.example.admin.model.AdminHomeBanner
import com.example.admin.model.AdminLaptopProblem
import com.example.admin.model.AdminLog
import com.example.admin.model.AdminMemberRecord
import com.example.admin.model.AdminModel
import com.example.admin.model.AdminOffer
import com.example.admin.model.AdminPermissions
import com.example.admin.model.AdminPriceCard
import com.example.admin.model.AdminQuickCategory
import com.example.admin.model.AdminWarrantyOffer
import com.example.admin.model.AdminWhyChooseUs
import com.example.admin.model.AdminRole
import com.example.admin.model.AdminService
import com.example.admin.model.AdminStorefrontConfig
import com.example.admin.model.AdminTab
import com.example.admin.model.AdminTechnician
import com.example.admin.model.AdminUiState
import com.example.admin.model.CatalogSection
import com.example.admin.notifications.AdminNotificationHelper
import com.example.admin.sync.AdminSyncClient
import com.example.admin.theme.AruAdminTheme
import com.example.admin.theme.ElectricBlue
import com.example.admin.theme.InkDark
import com.example.admin.theme.PureWhite
import com.example.admin.ui.AdminHomeScreen
import com.example.admin.ui.AdminWebRtcCallDialog
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class AdminViewModel(
    private val repo: AdminFirestoreRepository,
    private val contentRepo: AdminContentRepository,
    private val adminUid: String,
    private val initialDisplayName: String?,
    private val initialEmail: String?,
    private val emailVerified: Boolean
) : ViewModel() {
    private val _state = MutableStateFlow(
        AdminUiState(
            adminUid = adminUid,
            adminEmail = initialEmail.orEmpty(),
            adminDisplayName = initialDisplayName.orEmpty(),
            adminRole = AdminRole.CHECKING,
            isConnectedToUserApp = false
        )
    )
    val state: StateFlow<AdminUiState> = _state.asStateFlow()

    private val operationalJobs = mutableListOf<Job>()
    private val superJobs = mutableListOf<Job>()

    init {
        observeAccessRole()
    }

    private fun observeAccessRole() {
        viewModelScope.launch {
            repo.observeMyAdminAccess(adminUid, initialEmail, emailVerified).collect { snapshot ->
                _state.update {
                    it.copy(
                        adminRole = snapshot.role,
                        adminDisplayName = snapshot.displayName.ifBlank { initialDisplayName.orEmpty() },
                        myPermissions = snapshot.perms,
                        coAdminUnlockError = if (snapshot.role == AdminRole.PENDING_UNLOCK) it.coAdminUnlockError else null
                    )
                }
                when (snapshot.role) {
                    AdminRole.SUPER_ADMIN -> {
                        ensureOperationalListeners()
                        ensureSuperListeners()
                    }
                    AdminRole.CO_ADMIN -> {
                        ensureOperationalListeners()
                        stopSuperListeners()
                    }
                    AdminRole.PENDING_UNLOCK, AdminRole.CHECKING -> {
                        stopAllListeners()
                    }
                }
            }
        }
    }

    private fun ensureOperationalListeners() {
        if (operationalJobs.isNotEmpty()) return
        operationalJobs += viewModelScope.launch {
            repo.observeAllBookings().collect { res ->
                _state.update { cur ->
                    val newPending = res.items.count { it.status == "PENDING" }
                    val logs = buildList {
                        add(
                            AdminLog(
                                "sync_live",
                                if (res.permissionDenied) "Access awaiting approval" else "Firebase Cloud Live • ${res.items.size} bookings synced",
                                "Live",
                                isAlert = res.permissionDenied
                            )
                        )
                        res.items.take(4).forEach { b ->
                            add(AdminLog("b_${b.bookingId}", "${b.bookingId} • ${b.laptopName} (${b.status})", b.etaText, isAlert = b.status == "PENDING"))
                        }
                    }
                    cur.copy(
                        bookings = res.items,
                        isConnectedToUserApp = !res.permissionDenied,
                        connectionError = if (res.permissionDenied) "Firestore denied access. Ensure you are signed in with buildolive4@gmail.com, aruitsolutions@gmail.com, or an active Co-Admin invite." else null,
                        unreadOrders = if (cur.tab == AdminTab.ORDERS) 0 else newPending,
                        logs = logs
                    )
                }
            }
        }
        operationalJobs += viewModelScope.launch {
            repo.observeTechnicians().collect { techs ->
                _state.update { cur ->
                    val validSel = techs.find { it.id == cur.selectedTechId }?.id ?: techs.firstOrNull()?.id
                    cur.copy(technicians = techs, selectedTechId = validSel)
                }
            }
        }
        operationalJobs += viewModelScope.launch {
            repo.observeServices().collect { svcs -> _state.update { it.copy(services = svcs) } }
        }
        operationalJobs += viewModelScope.launch {
            repo.observeBrands().collect { brs -> _state.update { it.copy(brands = brs) } }
        }
        operationalJobs += viewModelScope.launch {
            repo.observeModels().collect { mods -> _state.update { it.copy(models = mods) } }
        }
        operationalJobs += viewModelScope.launch {
            repo.observeOffers().collect { offs -> _state.update { it.copy(offers = offs) } }
        }
        operationalJobs += viewModelScope.launch {
            repo.observeSupportChats().collect { msgs -> _state.update { it.copy(chats = msgs) } }
        }
        operationalJobs += viewModelScope.launch {
            repo.observeComplaints().collect { items -> _state.update { it.copy(complaints = items) } }
        }
        operationalJobs += viewModelScope.launch {
            repo.observeStorefrontConfig().collect { cfg -> _state.update { it.copy(storefront = cfg) } }
        }
        operationalJobs += viewModelScope.launch {
            contentRepo.observeHomeBanners().collect { items -> _state.update { it.copy(homeBanners = items) } }
        }
        operationalJobs += viewModelScope.launch {
            contentRepo.observeQuickCategories().collect { items -> _state.update { it.copy(quickCategories = items) } }
        }
        operationalJobs += viewModelScope.launch {
            contentRepo.observeWhyChooseUs().collect { items -> _state.update { it.copy(whyChooseUs = items) } }
        }
        operationalJobs += viewModelScope.launch {
            contentRepo.observeLaptopProblems().collect { items -> _state.update { it.copy(laptopProblems = items) } }
        }
        operationalJobs += viewModelScope.launch {
            contentRepo.observeWarrantyOffers().collect { items -> _state.update { it.copy(warrantyOffers = items) } }
        }
        operationalJobs += viewModelScope.launch {
            contentRepo.observePriceCards().collect { items -> _state.update { it.copy(priceCards = items) } }
        }
        operationalJobs += viewModelScope.launch {
            contentRepo.observeFaqs().collect { items -> _state.update { it.copy(faqs = items) } }
        }
        operationalJobs += viewModelScope.launch {
            contentRepo.observeAiConfig().collect { cfg -> _state.update { it.copy(aiConfig = cfg) } }
        }
        operationalJobs += viewModelScope.launch {
            contentRepo.observeExpertApplications().collect { items -> _state.update { it.copy(expertApplications = items) } }
        }
        operationalJobs += viewModelScope.launch {
            contentRepo.observeCustomers().collect { items -> _state.update { it.copy(customers = items) } }
        }
        operationalJobs += viewModelScope.launch {
            contentRepo.observeExpertLocations().collect { locs -> _state.update { it.copy(expertLocations = locs) } }
        }
        operationalJobs += viewModelScope.launch {
            contentRepo.observeActiveAdminCalls(adminUid).collect { calls ->
                _state.update { it.copy(activeCall = calls.firstOrNull()) }
            }
        }
    }

    private fun ensureSuperListeners() {
        if (superJobs.isNotEmpty()) return
        superJobs += viewModelScope.launch {
            repo.observeCoAdminInvites().collect { invites ->
                _state.update { it.copy(coAdminInvites = invites) }
            }
        }
        superJobs += viewModelScope.launch {
            repo.observeCoAdmins().collect { members ->
                _state.update { it.copy(coAdmins = members) }
            }
        }
    }

    private fun stopSuperListeners() {
        superJobs.forEach { it.cancel() }
        superJobs.clear()
        _state.update { it.copy(coAdminInvites = emptyList(), coAdmins = emptyList()) }
    }

    private fun stopAllListeners() {
        operationalJobs.forEach { it.cancel() }
        operationalJobs.clear()
        stopSuperListeners()
        _state.update { it.copy(isConnectedToUserApp = false) }
    }

    fun unlockCoAdmin(name: String, password: String) {
        viewModelScope.launch {
            _state.update { it.copy(isUnlockingCoAdmin = true, coAdminUnlockError = null) }
            val res = repo.claimCoAdminInvite(name, password, initialEmail.orEmpty())
            _state.update { cur ->
                cur.copy(
                    isUnlockingCoAdmin = false,
                    coAdminUnlockError = res.exceptionOrNull()?.localizedMessage,
                    snackbarMessage = res.getOrNull()?.let { "Welcome Co-Admin $it!" } ?: cur.snackbarMessage
                )
            }
        }
    }

    fun refreshSync() {
        _state.update {
            it.copy(
                snackbarMessage = if (it.isConnectedToUserApp) "Synced live with Firebase Cloud"
                else "Connecting to Firebase Cloud..."
            )
        }
    }

    fun selectTab(tab: AdminTab) {
        _state.update { it.copy(tab = tab, unreadOrders = if (tab == AdminTab.ORDERS) 0 else it.unreadOrders) }
    }

    fun selectCatalogSection(section: CatalogSection) = _state.update { it.copy(catalogSection = section) }
    fun setOrderFilter(filter: String) = _state.update { it.copy(orderFilter = filter) }
    fun selectTech(techId: String) = _state.update { it.copy(selectedTechId = techId) }
    fun consumeSnackbar() = _state.update { it.copy(snackbarMessage = null) }

    fun assignTech(bookingId: String, techId: String) {
        val booking = _state.value.bookings.find { it.bookingId == bookingId } ?: return
        val tech = _state.value.technicians.find { it.id == techId } ?: return
        viewModelScope.launch {
            val res = repo.assignTech(booking, tech)
            _state.update {
                it.copy(
                    selectedTechId = techId,
                    snackbarMessage = if (res.isSuccess) "Assigned ${tech.name} to $bookingId"
                    else "Failed: ${res.exceptionOrNull()?.localizedMessage ?: "error"}"
                )
            }
        }
    }

    fun advanceOrder(bookingId: String) {
        val booking = _state.value.bookings.find { it.bookingId == bookingId } ?: return
        viewModelScope.launch {
            val res = repo.advanceOrder(booking)
            _state.update {
                it.copy(
                    snackbarMessage = if (res.isSuccess) "Updated $bookingId live in Firebase"
                    else "Failed: ${res.exceptionOrNull()?.localizedMessage ?: "error"}"
                )
            }
        }
    }

    fun cancelOrder(bookingId: String) {
        viewModelScope.launch {
            val res = repo.cancelOrder(bookingId)
            _state.update {
                it.copy(
                    snackbarMessage = if (res.isSuccess) "Cancelled $bookingId"
                    else "Failed: ${res.exceptionOrNull()?.localizedMessage ?: "error"}"
                )
            }
        }
    }

    fun moveTech(techId: String) {
        val tech = _state.value.technicians.find { it.id == techId } ?: return
        val job = _state.value.bookings.firstOrNull {
            it.technicianId == techId && (it.status == "ACTIVE" || it.status == "PENDING")
        }
        viewModelScope.launch {
            val res = repo.moveTechNextStop(tech, job)
            _state.update {
                it.copy(
                    snackbarMessage = if (res.isSuccess) "${tech.name.substringBefore(" ")} GPS updated live!"
                    else "Failed: ${res.exceptionOrNull()?.localizedMessage ?: "error"}"
                )
            }
        }
    }

    fun saveTech(tech: AdminTechnician) {
        viewModelScope.launch {
            val res = repo.upsertTechnician(tech)
            _state.update {
                it.copy(
                    snackbarMessage = if (res.isSuccess) "${tech.name} saved live!"
                    else "Failed: ${res.exceptionOrNull()?.localizedMessage ?: "error"}"
                )
            }
        }
    }

    fun deleteTech(techId: String) {
        viewModelScope.launch {
            val res = repo.deleteTechnician(techId)
            _state.update {
                it.copy(
                    snackbarMessage = if (res.isSuccess) "Engineer removed"
                    else "Failed: ${res.exceptionOrNull()?.localizedMessage ?: "error"}"
                )
            }
        }
    }

    fun toggleTech(techId: String) {
        val tech = _state.value.technicians.find { it.id == techId } ?: return
        viewModelScope.launch {
            val res = repo.toggleTechAvailability(tech)
            _state.update {
                it.copy(
                    snackbarMessage = if (res.isSuccess) "${tech.name.substringBefore(" ")} availability updated"
                    else "Failed: ${res.exceptionOrNull()?.localizedMessage ?: "error"}"
                )
            }
        }
    }

    fun saveService(service: AdminService) {
        viewModelScope.launch {
            val res = repo.upsertService(service)
            _state.update {
                it.copy(
                    snackbarMessage = if (res.isSuccess) "Service '${service.name}' synced live!"
                    else "Failed: ${res.exceptionOrNull()?.localizedMessage ?: "error"}"
                )
            }
        }
    }

    fun deleteService(serviceId: String) {
        viewModelScope.launch {
            val res = repo.deleteService(serviceId)
            _state.update {
                it.copy(
                    snackbarMessage = if (res.isSuccess) "Service removed"
                    else "Failed: ${res.exceptionOrNull()?.localizedMessage ?: "error"}"
                )
            }
        }
    }

    fun adjustPrice(serviceId: String, delta: Int) {
        val srv = _state.value.services.find { it.id == serviceId } ?: return
        viewModelScope.launch {
            val res = repo.adjustServicePrice(srv, delta)
            _state.update {
                it.copy(
                    snackbarMessage = if (res.isSuccess) "Price synced live to ARU User!"
                    else "Failed: ${res.exceptionOrNull()?.localizedMessage ?: "error"}"
                )
            }
        }
    }

    fun toggleService(serviceId: String) {
        val srv = _state.value.services.find { it.id == serviceId } ?: return
        viewModelScope.launch {
            val res = repo.toggleService(srv)
            _state.update {
                it.copy(
                    snackbarMessage = if (res.isSuccess) "Service status synced live"
                    else "Failed: ${res.exceptionOrNull()?.localizedMessage ?: "error"}"
                )
            }
        }
    }

    fun saveBrand(brand: AdminBrand) {
        viewModelScope.launch {
            val res = repo.upsertBrand(brand)
            _state.update {
                it.copy(
                    snackbarMessage = if (res.isSuccess) "Brand '${brand.name}' synced live!"
                    else "Failed: ${res.exceptionOrNull()?.localizedMessage ?: "error"}"
                )
            }
        }
    }

    fun deleteBrand(brandId: String) {
        viewModelScope.launch {
            val res = repo.deleteBrand(brandId)
            _state.update {
                it.copy(
                    snackbarMessage = if (res.isSuccess) "Brand removed"
                    else "Failed: ${res.exceptionOrNull()?.localizedMessage ?: "error"}"
                )
            }
        }
    }

    fun saveModel(model: AdminModel) {
        viewModelScope.launch {
            val res = repo.upsertModel(model)
            _state.update {
                it.copy(
                    snackbarMessage = if (res.isSuccess) "Model '${model.name}' synced live!"
                    else "Failed: ${res.exceptionOrNull()?.localizedMessage ?: "error"}"
                )
            }
        }
    }

    fun deleteModel(modelId: String) {
        viewModelScope.launch {
            val res = repo.deleteModel(modelId)
            _state.update {
                it.copy(
                    snackbarMessage = if (res.isSuccess) "Model removed"
                    else "Failed: ${res.exceptionOrNull()?.localizedMessage ?: "error"}"
                )
            }
        }
    }

    fun saveOffer(offer: AdminOffer) {
        viewModelScope.launch {
            val res = repo.upsertOffer(offer)
            _state.update {
                it.copy(
                    snackbarMessage = if (res.isSuccess) "Offer '${offer.code}' synced live!"
                    else "Failed: ${res.exceptionOrNull()?.localizedMessage ?: "error"}"
                )
            }
        }
    }

    fun deleteOffer(offerId: String) {
        viewModelScope.launch {
            val res = repo.deleteOffer(offerId)
            _state.update {
                it.copy(
                    snackbarMessage = if (res.isSuccess) "Offer removed"
                    else "Failed: ${res.exceptionOrNull()?.localizedMessage ?: "error"}"
                )
            }
        }
    }

    fun toggleOffer(offerId: String) {
        val off = _state.value.offers.find { it.id == offerId } ?: return
        viewModelScope.launch {
            val res = repo.toggleOffer(off)
            _state.update {
                it.copy(
                    snackbarMessage = if (res.isSuccess) "Offer ${off.code} updated live"
                    else "Failed: ${res.exceptionOrNull()?.localizedMessage ?: "error"}"
                )
            }
        }
    }

    fun createCoAdminInvite(
        name: String,
        password: String,
        perms: AdminPermissions,
        areaName: String,
        serviceLat: Double,
        serviceLng: Double,
        serviceRadiusKm: Double
    ) {
        viewModelScope.launch {
            val res = repo.createCoAdminInvite(name, password, perms, areaName, serviceLat, serviceLng, serviceRadiusKm)
            _state.update {
                it.copy(
                    snackbarMessage = if (res.isSuccess) "Co-Admin login & zone for '$name' created!"
                    else "Failed: ${res.exceptionOrNull()?.localizedMessage ?: "error"}"
                )
            }
        }
    }

    fun toggleInviteActive(invite: AdminCoAdminInvite) {
        viewModelScope.launch {
            val res = repo.toggleInviteActive(invite)
            _state.update {
                it.copy(
                    snackbarMessage = if (res.isSuccess) "${invite.displayName} invite updated"
                    else "Failed: ${res.exceptionOrNull()?.localizedMessage ?: "error"}"
                )
            }
        }
    }

    fun deleteInvite(inviteHash: String) {
        viewModelScope.launch {
            val res = repo.deleteInvite(inviteHash)
            _state.update {
                it.copy(
                    snackbarMessage = if (res.isSuccess) "Co-Admin invite deleted"
                    else "Failed: ${res.exceptionOrNull()?.localizedMessage ?: "error"}"
                )
            }
        }
    }

    fun setCoAdminActive(member: AdminMemberRecord, active: Boolean) {
        viewModelScope.launch {
            val res = repo.setCoAdminActive(member, active)
            _state.update {
                it.copy(
                    snackbarMessage = if (res.isSuccess) "${member.displayName} ${if (active) "activated" else "paused"}"
                    else "Failed: ${res.exceptionOrNull()?.localizedMessage ?: "error"}"
                )
            }
        }
    }

    fun openCustomerChat(userId: String) {
        if (userId.isBlank()) return
        _state.update { it.copy(activeChatUserId = userId) }
    }

    fun closeCustomerChat() {
        _state.update { it.copy(activeChatUserId = null) }
    }

    fun replyChat(targetUserId: String, text: String) {
        val clean = text.trim()
        if (targetUserId.isBlank() || clean.isEmpty()) return
        viewModelScope.launch {
            val res = repo.replyToUserChat(targetUserId, clean)
            _state.update {
                it.copy(
                    snackbarMessage = if (res.isSuccess) "Reply sent live to customer!"
                    else res.exceptionOrNull()?.localizedMessage ?: "Could not send reply"
                )
            }
        }
    }

    fun updateComplaint(id: String, status: String, location: String, note: String, approved: Boolean) {
        viewModelScope.launch {
            val res = repo.updateComplaint(id, status, location, note, approved)
            _state.update {
                it.copy(
                    snackbarMessage = if (res.isSuccess) "$id updated live!"
                    else "Failed: ${res.exceptionOrNull()?.localizedMessage ?: "error"}"
                )
            }
        }
    }

    fun saveBanner(item: AdminHomeBanner) = runContentAction("Banner saved live!") { contentRepo.upsertHomeBanner(item) }
    fun deleteBanner(id: String) = runContentAction("Banner removed") { contentRepo.deleteHomeBanner(id) }
    fun saveCategory(item: AdminQuickCategory) = runContentAction("Category saved live!") { contentRepo.upsertQuickCategory(item) }
    fun deleteCategory(id: String) = runContentAction("Category removed") { contentRepo.deleteQuickCategory(id) }
    fun saveWhy(item: AdminWhyChooseUs) = runContentAction("Highlight saved live!") { contentRepo.upsertWhyChooseUs(item) }
    fun deleteWhy(id: String) = runContentAction("Highlight removed") { contentRepo.deleteWhyChooseUs(id) }
    fun saveProblem(item: AdminLaptopProblem) = runContentAction("Problem saved live!") { contentRepo.upsertLaptopProblem(item) }
    fun deleteProblem(id: String) = runContentAction("Problem removed") { contentRepo.deleteLaptopProblem(id) }
    fun saveWarranty(item: AdminWarrantyOffer) = runContentAction("Warranty offer saved live!") { contentRepo.upsertWarrantyOffer(item) }
    fun deleteWarranty(id: String) = runContentAction("Warranty offer removed") { contentRepo.deleteWarrantyOffer(id) }
    fun savePriceCard(item: AdminPriceCard) = runContentAction("Price card '${item.issueTitle}' synced live!") { contentRepo.upsertPriceCard(item) }
    fun deletePriceCard(id: String) = runContentAction("Price card removed") { contentRepo.deletePriceCard(id) }
    fun togglePriceCard(id: String) {
        val item = _state.value.priceCards.find { it.id == id } ?: return
        runContentAction("Price card ${if (!item.enabled) "enabled" else "paused"}") {
            contentRepo.upsertPriceCard(item.copy(enabled = !item.enabled))
        }
    }
    fun saveFaq(item: AdminFaq) = runContentAction("FAQ saved live!") { contentRepo.upsertFaq(item) }
    fun deleteFaq(id: String) = runContentAction("FAQ removed") { contentRepo.deleteFaq(id) }
    fun saveAiConfig(cfg: AdminAiConfig) = runContentAction("AI prompts updated live!") { contentRepo.saveAiConfig(cfg) }
    fun setExpertStatus(userId: String, status: String) = runContentAction("Expert marked $status") { contentRepo.setExpertStatus(userId, status) }

    private fun runContentAction(successMsg: String, block: suspend () -> Result<Unit>) {
        viewModelScope.launch {
            val res = block()
            _state.update {
                it.copy(
                    snackbarMessage = if (res.isSuccess) successMsg
                    else "Failed: ${res.exceptionOrNull()?.localizedMessage ?: "error"}"
                )
            }
        }
    }

    fun saveStorefrontConfig(cfg: AdminStorefrontConfig) {
        viewModelScope.launch {
            val res = repo.saveStorefrontConfig(cfg)
            _state.update {
                it.copy(
                    snackbarMessage = if (res.isSuccess) "Storefront settings synced live to ARU User!"
                    else "Failed: ${res.exceptionOrNull()?.localizedMessage ?: "error"}"
                )
            }
        }
    }

    fun callExpert(expertUid: String, expertName: String) {
        val callerName = _state.value.adminDisplayName.ifBlank { "ARU Admin" }
        viewModelScope.launch {
            val res = contentRepo.createCheckInCall(callerName, expertUid, expertName)
            if (res.isFailure) {
                _state.update {
                    it.copy(snackbarMessage = "Call failed: ${res.exceptionOrNull()?.localizedMessage ?: "error"}")
                }
            }
        }
    }

    fun sendCallOffer(callId: String, sdp: String) {
        viewModelScope.launch { contentRepo.sendOfferSdp(callId, sdp) }
    }

    fun sendCallAnswer(callId: String, sdp: String) {
        viewModelScope.launch { contentRepo.sendAnswerSdp(callId, sdp) }
    }

    fun sendCallIce(callId: String, isCaller: Boolean, candidateJson: String) {
        viewModelScope.launch { contentRepo.appendIceCandidate(callId, isCaller, candidateJson) }
    }

    fun acceptCall(callId: String) {
        viewModelScope.launch { contentRepo.updateCallStatus(callId, "ACCEPTED") }
    }

    fun endCall(callId: String) {
        viewModelScope.launch {
            contentRepo.updateCallStatus(callId, "ENDED")
            _state.update { it.copy(activeCall = null) }
        }
    }
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(AndroidColor.TRANSPARENT, AndroidColor.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.light(AndroidColor.TRANSPARENT, AndroidColor.TRANSPARENT)
        )
        setContent {
            AruAdminTheme {
                val authUser by remember { adminAuthUserFlow() }
                    .collectAsStateWithLifecycle(initialValue = Firebase.auth.currentUser)

                if (authUser == null) {
                    AdminGoogleAuthScreen()
                } else {
                    val signedIn = authUser!!
                    key(signedIn.uid) {
                        AdminAuthenticatedShell(
                            user = signedIn,
                            onOpenUserApp = {
                                val launched = runCatching {
                                    val launchIntent = packageManager.getLaunchIntentForPackage(AdminSyncClient.USER_PACKAGE)
                                        ?: Intent(Intent.ACTION_MAIN).apply {
                                            addCategory(Intent.CATEGORY_LAUNCHER)
                                            setPackage(AdminSyncClient.USER_PACKAGE)
                                        }
                                    launchIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                    startActivity(launchIntent)
                                    true
                                }.getOrDefault(false)
                                if (!launched) {
                                    Toast.makeText(
                                        this,
                                        "ARU User app not found on this device. Please install ARU User first.",
                                        Toast.LENGTH_LONG
                                    ).show()
                                }
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun AdminAuthenticatedShell(
    user: FirebaseUser,
    onOpenUserApp: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val db = remember(user.uid) {
        FirebaseFirestore.getInstance(context.getString(R.string.firestore_database_id))
    }
    val repo = remember(user.uid) { AdminFirestoreRepository(db, Firebase.auth) }
    val contentRepo = remember(user.uid) { AdminContentRepository(db, Firebase.auth) }
    val vm: AdminViewModel = viewModel(
        key = user.uid,
        factory = viewModelFactory {
            initializer {
                AdminViewModel(
                    repo = repo,
                    contentRepo = contentRepo,
                    adminUid = user.uid,
                    initialDisplayName = user.displayName,
                    initialEmail = user.email,
                    emailVerified = user.isEmailVerified
                )
            }
        }
    )
    val state by vm.state.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(state.snackbarMessage) {
        val m = state.snackbarMessage
        if (m != null) {
            snackbarHostState.showSnackbar(m)
            vm.consumeSnackbar()
        }
    }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { /* Permission result handled gracefully by helper */ }

    LaunchedEffect(state.adminRole) {
        if (state.isAdminAuthorized) {
            AdminNotificationHelper.ensureChannels(context)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                val granted = ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.POST_NOTIFICATIONS
                ) == PackageManager.PERMISSION_GRANTED
                if (!granted) {
                    notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                }
            }
        }
    }

    var bookingsSeeded by remember { mutableStateOf(false) }
    var prevBookingIds by remember { mutableStateOf<Set<String>>(emptySet()) }
    var prevArrivalById by remember { mutableStateOf<Map<String, String>>(emptyMap()) }
    LaunchedEffect(state.bookings, state.isAdminAuthorized) {
        if (!state.isAdminAuthorized) return@LaunchedEffect
        val currentIds = state.bookings.map { it.bookingId }.toSet()
        val currentArrivals = state.bookings.associate { it.bookingId to it.arrivalStatus }
        if (!bookingsSeeded) {
            if (state.bookings.isNotEmpty() || state.isConnectedToUserApp) {
                bookingsSeeded = true
                prevBookingIds = currentIds
                prevArrivalById = currentArrivals
            }
        } else {
            state.bookings.forEach { b ->
                if (b.bookingId !in prevBookingIds) {
                    AdminNotificationHelper.show(
                        context = context,
                        id = 2000 + b.bookingId.hashCode().and(0x0FFF),
                        title = "New Repair Booking",
                        message = "${b.laptopName} • ₹${b.price} (${b.addressArea.ifBlank { "Doorstep" }})"
                    )
                } else if (prevArrivalById[b.bookingId] != "VERIFIED" && b.arrivalStatus == "VERIFIED") {
                    AdminNotificationHelper.show(
                        context = context,
                        id = 2400 + b.bookingId.hashCode().and(0x0FFF),
                        title = "Arrival Verified",
                        message = "${b.bookingId} verified at doorstep via OTP/Approval."
                    )
                }
            }
            prevBookingIds = currentIds
            prevArrivalById = currentArrivals
        }
    }

    var chatsSeeded by remember { mutableStateOf(false) }
    var prevChatIds by remember { mutableStateOf<Set<String>>(emptySet()) }
    LaunchedEffect(state.chats, state.isAdminAuthorized) {
        if (!state.isAdminAuthorized) return@LaunchedEffect
        val currentChatIds = state.chats.map { it.id }.toSet()
        if (!chatsSeeded) {
            if (state.chats.isNotEmpty() || state.isConnectedToUserApp) {
                chatsSeeded = true
                prevChatIds = currentChatIds
            }
        } else {
            state.chats.filter { it.isFromUser && it.id !in prevChatIds }.takeLast(2).forEach { msg ->
                AdminNotificationHelper.show(
                    context = context,
                    id = 2600 + msg.id.hashCode().and(0x0FFF),
                    title = "Customer Message",
                    message = msg.text.ifBlank { "New support message received" }
                )
            }
            prevChatIds = currentChatIds
        }
    }

    var expertsSeeded by remember { mutableStateOf(false) }
    var prevExpertIds by remember { mutableStateOf<Set<String>>(emptySet()) }
    LaunchedEffect(state.expertApplications, state.isAdminAuthorized) {
        if (!state.isAdminAuthorized) return@LaunchedEffect
        val pendingApps = state.expertApplications.filter { it.status == "PENDING" }
        val currentIds = pendingApps.map { it.userId }.toSet()
        if (!expertsSeeded) {
            if (state.expertApplications.isNotEmpty() || state.isConnectedToUserApp) {
                expertsSeeded = true
                prevExpertIds = currentIds
            }
        } else {
            pendingApps.filter { it.userId !in prevExpertIds }.forEach { app ->
                AdminNotificationHelper.show(
                    context = context,
                    id = 2800 + app.userId.hashCode().and(0x0FFF),
                    title = "New Engineer Application",
                    message = "${app.displayName.ifBlank { "Applicant" }} applied to join ARU."
                )
            }
            prevExpertIds = currentIds
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        when (state.adminRole) {
            AdminRole.CHECKING -> {
                Box(
                    modifier = Modifier.fillMaxSize().background(Color(0xFFF5F5F5)),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = ElectricBlue)
                }
            }
            AdminRole.PENDING_UNLOCK -> {
                CoAdminUnlockScreen(
                    signedInEmail = state.adminEmail,
                    isBusy = state.isUnlockingCoAdmin,
                    errorMessage = state.coAdminUnlockError,
                    onUnlock = vm::unlockCoAdmin,
                    onSignOut = { scope.launch { signOutAdmin(context) } }
                )
            }
            AdminRole.SUPER_ADMIN, AdminRole.CO_ADMIN -> {
                AnimatedContent(
                    targetState = state.activeChatUserId,
                    transitionSpec = {
                        if (targetState != null) {
                            (slideInHorizontally(tween(260)) { (it * 0.35f).toInt() } +
                                fadeIn(tween(220))) togetherWith
                                (slideOutHorizontally(tween(220)) { -(it * 0.16f).toInt() } +
                                    fadeOut(tween(180)))
                        } else {
                            (slideInHorizontally(tween(240)) { -(it * 0.20f).toInt() } +
                                fadeIn(tween(200))) togetherWith
                                (slideOutHorizontally(tween(240)) { (it * 0.35f).toInt() } +
                                    fadeOut(tween(180)))
                        }
                    },
                    label = "admin_customer_chat_nav"
                ) { activeChatUserId ->
                    if (activeChatUserId != null) {
                        com.example.admin.ui.AdminCustomerChatScreen(
                            state = state,
                            userId = activeChatUserId,
                            onBack = vm::closeCustomerChat,
                            onSendReply = vm::replyChat
                        )
                    } else {
                        AdminHomeScreen(
                            state = state,
                            onSelectTab = vm::selectTab,
                            onSelectCatalogSection = vm::selectCatalogSection,
                            onRefreshSync = vm::refreshSync,
                            onOpenUserApp = onOpenUserApp,
                            onSignOut = { scope.launch { signOutAdmin(context) } },
                            onFilterOrders = vm::setOrderFilter,
                            onAssignTech = vm::assignTech,
                            onAdvanceOrder = vm::advanceOrder,
                            onCancelOrder = vm::cancelOrder,
                            onSelectTech = vm::selectTech,
                            onMoveTech = vm::moveTech,
                            onSaveTech = vm::saveTech,
                            onDeleteTech = vm::deleteTech,
                            onToggleTech = vm::toggleTech,
                            onSaveService = vm::saveService,
                            onDeleteService = vm::deleteService,
                            onAdjustPrice = vm::adjustPrice,
                            onToggleService = vm::toggleService,
                            onSaveBrand = vm::saveBrand,
                            onDeleteBrand = vm::deleteBrand,
                            onSaveModel = vm::saveModel,
                            onDeleteModel = vm::deleteModel,
                            onSaveOffer = vm::saveOffer,
                            onDeleteOffer = vm::deleteOffer,
                            onToggleOffer = vm::toggleOffer,
                            onOpenCustomerChat = vm::openCustomerChat,
                            onUpdateComplaint = vm::updateComplaint,
                            onSaveStorefront = vm::saveStorefrontConfig,
                            onSaveBanner = vm::saveBanner,
                            onDeleteBanner = vm::deleteBanner,
                            onSaveCategory = vm::saveCategory,
                            onDeleteCategory = vm::deleteCategory,
                            onSaveWhy = vm::saveWhy,
                            onDeleteWhy = vm::deleteWhy,
                            onSaveProblem = vm::saveProblem,
                            onDeleteProblem = vm::deleteProblem,
                            onSaveWarranty = vm::saveWarranty,
                            onDeleteWarranty = vm::deleteWarranty,
                            onSavePriceCard = vm::savePriceCard,
                            onDeletePriceCard = vm::deletePriceCard,
                            onTogglePriceCard = vm::togglePriceCard,
                            onSaveFaq = vm::saveFaq,
                            onDeleteFaq = vm::deleteFaq,
                            onSaveAiConfig = vm::saveAiConfig,
                            onSetExpertStatus = vm::setExpertStatus,
                            onCreateCoAdminInvite = vm::createCoAdminInvite,
                            onToggleInviteActive = vm::toggleInviteActive,
                            onDeleteInvite = vm::deleteInvite,
                            onSetCoAdminActive = vm::setCoAdminActive,
                            onCallExpert = vm::callExpert
                        )
                    }
                }
                state.activeCall?.let { session ->
                    val isCaller = session.callerUid == state.adminUid
                    AdminWebRtcCallDialog(
                        session = session,
                        isCaller = isCaller,
                        onSendOffer = { sdp -> vm.sendCallOffer(session.callId, sdp) },
                        onSendAnswer = { sdp -> vm.sendCallAnswer(session.callId, sdp) },
                        onSendIce = { cand -> vm.sendCallIce(session.callId, isCaller, cand) },
                        onAcceptCall = { vm.acceptCall(session.callId) },
                        onEndCall = { vm.endCall(session.callId) }
                    )
                }
            }
        }

        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .windowInsetsPadding(WindowInsets.navigationBars)
                .padding(bottom = 86.dp, start = 20.dp, end = 20.dp)
        ) { data ->
            Surface(
                color = PureWhite,
                shape = RoundedCornerShape(16.dp),
                shadowElevation = 10.dp,
                border = BorderStroke(1.dp, ElectricBlue.copy(alpha = 0.35f))
            ) {
                Text(
                    text = data.visuals.message,
                    style = MaterialTheme.typography.labelLarge.copy(color = InkDark),
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
                )
            }
        }
    }
}
