package com.example.viewmodel

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AiChatUiState
import com.example.data.AiSupportTurn
import com.example.data.AruAiSupportRepository
import com.example.data.AruContentRepository
import com.example.data.AruFirestoreRepository
import com.example.data.ImgBbUploader
import com.example.data.LocationAutofetchHelper
import com.example.data.UserProfileCloud
import com.example.model.AiConfigCloud
import com.example.model.AppNotification
import com.example.model.BookingDraft
import com.example.model.BookingStatus
import com.example.model.FixoraDestination
import com.example.model.FixoraSeedData
import com.example.model.FixoraTab
import com.example.model.LaptopBooking
import com.example.model.LaptopBrand
import com.example.model.LaptopModel
import com.example.model.LaptopProblemInfo
import com.example.model.LaptopProblemKind
import com.example.model.LaptopService
import com.example.model.LaptopServiceKind
import com.example.model.OfferItem
import com.example.model.PaymentOption
import com.example.model.QuickActionItem
import com.example.model.SavedAddress
import com.example.model.SavedLaptop
import com.example.model.ServiceFulfillment
import com.example.model.SupportChatMessage
import com.example.model.SupportComplaint
import com.example.model.DynamicLaptopProblem
import com.example.model.ExpertProfile
import com.example.model.HomeBanner
import com.example.model.QuickCategoryItem
import com.example.model.SupportFaq
import com.example.model.Technician
import com.example.model.TrackingMilestone
import com.example.model.UserPriceCard
import com.example.model.WarrantyCertificate
import com.example.model.WarrantyOffer
import com.example.model.WhyChooseItem
import com.example.ui.components.WebRtcCallSession
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class FixoraUiState(
    val backStack: List<FixoraDestination> = listOf(FixoraDestination.MainShell(FixoraTab.HOME)),
    val isNavigatingBack: Boolean = false,
    val storeName: String = "ARU",
    val storeTagline: String = "Doorstep Laptop Care",
    val supportPhone: String = "",
    val whatsappNumber: String = "",
    val whatsappNumbers: List<String> = emptyList(),
    val gstImageUrl: String = "",
    val customProblemFee: Int = 199,
    val serviceAreas: List<String> = emptyList(),
    val selectedLocation: String = "",
    val savedAddressText: String = "",
    val savedLat: Double = 0.0,
    val savedLng: Double = 0.0,
    val isFetchingLocation: Boolean = false,
    val searchQuery: String = "",
    val selectedServiceCategory: String = "All",
    val selectedBrandId: String = "",
    val selectedModelFinishIndex: Int = 0,
    val selectedProblem: LaptopProblemKind = LaptopProblemKind.BROKEN_SCREEN,
    val selectedBookingFilter: BookingStatus = BookingStatus.PENDING,
    val bookingDraft: BookingDraft = BookingDraft(),
    val paymentConfirmedBookingId: String? = null,
    val isSubmittingBooking: Boolean = false,
    val quickActions: List<QuickActionItem> = FixoraSeedData.quickActions,
    val homeBanners: List<HomeBanner> = emptyList(),
    val quickCategories: List<QuickCategoryItem> = emptyList(),
    val whyChooseUs: List<WhyChooseItem> = emptyList(),
    val dynamicProblems: List<DynamicLaptopProblem> = emptyList(),
    val warrantyOffers: List<WarrantyOffer> = emptyList(),
    val services: List<LaptopService> = emptyList(),
    val brands: List<LaptopBrand> = emptyList(),
    val models: List<LaptopModel> = emptyList(),
    val problems: List<LaptopProblemInfo> = FixoraSeedData.laptopProblems,
    val technicians: List<Technician> = emptyList(),
    val approvedExperts: List<ExpertProfile> = emptyList(),
    val myExpertApp: ExpertProfile? = null,
    val activeCall: WebRtcCallSession? = null,
    val aiConfig: AiConfigCloud = AiConfigCloud(),
    val aiTurns: List<AiSupportTurn> = emptyList(),
    val aiChatState: AiChatUiState = AiChatUiState.Idle,
    val bookings: List<LaptopBooking> = emptyList(),
    val priceCards: List<UserPriceCard> = emptyList(),
    val offers: List<OfferItem> = emptyList(),
    val paymentOptions: List<PaymentOption> = FixoraSeedData.paymentOptions,
    val faqs: List<SupportFaq> = emptyList(),
    val complaints: List<SupportComplaint> = emptyList(),
    val chatMessages: List<SupportChatMessage> = emptyList(),
    val notificationsReadAt: Long = 0L,
    val loyaltyPoints: Int = 0,
    val primeActive: Boolean = false,
    val userName: String = "ARU Customer",
    val userEmail: String = "",
    val userPhotoUrl: String? = null,
    val userPhone: String = "",
    val pushNotificationsEnabled: Boolean = true,
    val liveEtaAlertsEnabled: Boolean = true,
    val autoWarrantySyncEnabled: Boolean = true,
    val snackbarMessage: String? = null
) {
    val currentDestination: FixoraDestination
        get() = backStack.lastOrNull() ?: FixoraDestination.MainShell(FixoraTab.HOME)

    val currentTab: FixoraTab
        get() = (currentDestination as? FixoraDestination.MainShell)?.tab ?: FixoraTab.HOME

    val activeServices: List<LaptopService>
        get() = services

    val activeOffers: List<OfferItem>
        get() = offers

    val isApprovedExpert: Boolean
        get() = myExpertApp?.status?.equals("APPROVED", ignoreCase = true) == true

    val hasActiveBooking: Boolean
        get() = bookings.any { it.status == BookingStatus.ACTIVE }

    val savedAddresses: List<SavedAddress>
        get() = buildList {
            if (savedAddressText.isNotBlank()) {
                add(SavedAddress("ad_saved", "Saved Address", "$savedAddressText • $selectedLocation"))
            }
            add(SavedAddress("ad_city", "Service City Hub", selectedLocation))
        }

    val savedLaptops: List<SavedLaptop>
        get() = bookings.distinctBy { it.laptopName }.take(4).mapIndexed { idx, b ->
            val matchedModel = models.find { it.name.equals(b.laptopName, ignoreCase = true) }
            SavedLaptop(
                id = "sl_$idx",
                modelId = matchedModel?.id ?: "",
                name = b.laptopName,
                specs = matchedModel?.let { "${it.ram} • ${it.storage} • ${it.screenSize}" } ?: b.brandName,
                warrantyText = if (b.status == BookingStatus.COMPLETED) "Warranty Active" else b.status.label,
                healthPct = if (b.status == BookingStatus.COMPLETED) 98 else 86
            )
        }

    val warranties: List<WarrantyCertificate>
        get() = bookings.filter { it.status == BookingStatus.COMPLETED }.mapIndexed { idx, b ->
            WarrantyCertificate(
                id = "wc_$idx",
                laptopName = b.laptopName,
                coveredService = b.serviceName,
                certNumber = "ARU-${b.bookingId.takeLast(6)}",
                validTill = "Active Coverage",
                remainingFraction = 0.92f
            )
        }

    val notifications: List<AppNotification>
        get() = buildList {
            bookings.take(4).forEach { b ->
                add(
                    AppNotification(
                        id = "nt_b_${b.bookingId}",
                        title = "${b.laptopName} • ${b.statusLabel}",
                        body = "${b.serviceName} (${b.bookingId}) • ${b.etaText}",
                        timeAgo = "Live",
                        isUnread = notificationsReadAt == 0L && (b.status == BookingStatus.ACTIVE || b.status == BookingStatus.PENDING)
                    )
                )
            }
            offers.take(2).forEach { off ->
                add(
                    AppNotification(
                        id = "nt_o_${off.id}",
                        title = "${off.title} (${off.code})",
                        body = off.subtitle,
                        timeAgo = "Offer",
                        isUnread = false
                    )
                )
            }
        }

    val unreadCount: Int
        get() = notifications.count { it.isUnread }
}

class FixoraViewModel(
    private val appContext: Context,
    private val repo: AruFirestoreRepository,
    private val contentRepo: AruContentRepository,
    val uid: String,
    initialDisplayName: String?,
    initialEmail: String?,
    initialPhotoUrl: String? = null
) : ViewModel() {

    private val aiRepo = AruAiSupportRepository()
    private val resolvedName = initialDisplayName?.trim()?.ifBlank { null } ?: "ARU Customer"
    private val resolvedEmail = initialEmail.orEmpty()
    private val resolvedPhotoUrl = initialPhotoUrl.orEmpty()
    private val _uiState = MutableStateFlow(
        FixoraUiState(
            userName = resolvedName,
            userEmail = resolvedEmail,
            userPhotoUrl = initialPhotoUrl,
            bookingDraft = BookingDraft(customerName = resolvedName)
        )
    )
    val uiState: StateFlow<FixoraUiState> = _uiState.asStateFlow()

    init {
        startCloudObservers()
    }

    private fun startCloudObservers() {
        viewModelScope.launch {
            repo.ensureUserProfile(resolvedName, resolvedEmail, resolvedPhotoUrl)
        }
        viewModelScope.launch {
            repo.observeUserBookings(uid).collect { cloudBookings ->
                _uiState.update { state ->
                    val hasActive = cloudBookings.any { it.status == BookingStatus.ACTIVE }
                    val nextFilter = if (!hasActive && cloudBookings.any { it.status == BookingStatus.PENDING } && state.bookings.isEmpty()) {
                        BookingStatus.PENDING
                    } else state.selectedBookingFilter
                    state.copy(bookings = cloudBookings, selectedBookingFilter = nextFilter)
                }
            }
        }
        viewModelScope.launch {
            repo.observeTechnicians().collect { techs ->
                _uiState.update { it.copy(technicians = techs) }
            }
        }
        viewModelScope.launch {
            repo.observeServiceCatalog().collect { services ->
                _uiState.update { state ->
                    val draftServiceId = state.bookingDraft.selectedServiceId
                        .takeIf { id -> services.any { it.id == id } }
                        ?: services.firstOrNull()?.id.orEmpty()
                    state.copy(
                        services = services,
                        bookingDraft = state.bookingDraft.copy(selectedServiceId = draftServiceId)
                    )
                }
            }
        }
        viewModelScope.launch {
            repo.observeBrandCatalog().collect { brands ->
                _uiState.update { state ->
                    val enriched = brands.map { b ->
                        b.copy(modelCount = state.models.count { it.brandId == b.id })
                    }
                    val selBrand = state.selectedBrandId.takeIf { id -> enriched.any { it.id == id } }
                        ?: enriched.firstOrNull()?.id.orEmpty()
                    state.copy(brands = enriched, selectedBrandId = selBrand)
                }
            }
        }
        viewModelScope.launch {
            repo.observeModelCatalog().collect { models ->
                _uiState.update { state ->
                    val enrichedBrands = state.brands.map { b ->
                        b.copy(modelCount = models.count { it.brandId == b.id })
                    }
                    val draftModelId = state.bookingDraft.selectedModelId
                        .takeIf { id -> models.any { it.id == id } }
                        ?: models.firstOrNull()?.id.orEmpty()
                    state.copy(
                        models = models,
                        brands = enrichedBrands,
                        bookingDraft = state.bookingDraft.copy(selectedModelId = draftModelId)
                    )
                }
            }
        }
        viewModelScope.launch {
            repo.observeOfferCatalog().collect { offers ->
                _uiState.update { it.copy(offers = offers) }
            }
        }
        viewModelScope.launch {
            repo.observeSupportMessages(uid).collect { msgs ->
                _uiState.update { it.copy(chatMessages = msgs) }
            }
        }
        viewModelScope.launch {
            repo.observeComplaints(uid).collect { items ->
                _uiState.update { it.copy(complaints = items) }
            }
        }
        viewModelScope.launch {
            repo.observeStorefrontConfig().collect { cfg ->
                _uiState.update { cur ->
                    val nextLocation = cur.selectedLocation.ifBlank { cfg.serviceAreas.firstOrNull().orEmpty() }
                    cur.copy(
                        storeName = cfg.storeName,
                        storeTagline = cfg.tagline,
                        supportPhone = cfg.supportPhone,
                        whatsappNumber = cfg.whatsappNumber,
                        whatsappNumbers = cfg.whatsappNumbers,
                        gstImageUrl = cfg.gstImageUrl,
                        customProblemFee = cfg.customProblemFee,
                        serviceAreas = cfg.serviceAreas,
                        selectedLocation = nextLocation
                    )
                }
            }
        }
        viewModelScope.launch {
            repo.observePriceCards().collect { cards -> _uiState.update { it.copy(priceCards = cards) } }
        }
        viewModelScope.launch {
            contentRepo.observeHomeBanners().collect { list -> _uiState.update { it.copy(homeBanners = list) } }
        }
        viewModelScope.launch {
            contentRepo.observeQuickCategories().collect { list -> _uiState.update { it.copy(quickCategories = list) } }
        }
        viewModelScope.launch {
            contentRepo.observeWhyChooseUs().collect { list -> _uiState.update { it.copy(whyChooseUs = list) } }
        }
        viewModelScope.launch {
            contentRepo.observeLaptopProblems().collect { list -> _uiState.update { it.copy(dynamicProblems = list) } }
        }
        viewModelScope.launch {
            contentRepo.observeWarrantyOffers().collect { list -> _uiState.update { it.copy(warrantyOffers = list) } }
        }
        viewModelScope.launch {
            contentRepo.observeFaqs().collect { list -> _uiState.update { it.copy(faqs = list) } }
        }
        viewModelScope.launch {
            contentRepo.observeAiConfig().collect { cfg -> _uiState.update { it.copy(aiConfig = cfg) } }
        }
        viewModelScope.launch {
            contentRepo.observeApprovedExperts().collect { list -> _uiState.update { it.copy(approvedExperts = list) } }
        }
        viewModelScope.launch {
            contentRepo.observeMyExpertApplication(uid).collect { app -> _uiState.update { it.copy(myExpertApp = app) } }
        }
        viewModelScope.launch {
            contentRepo.observeMyActiveCalls(uid).collect { calls ->
                _uiState.update { it.copy(activeCall = calls.firstOrNull()) }
            }
        }
        viewModelScope.launch {
            repo.observeUserProfile(uid).collect { profile ->
                if (profile != null) {
                    _uiState.update {
                        it.copy(
                            userName = profile.displayName,
                            userEmail = profile.email.ifBlank { it.userEmail },
                            userPhone = profile.phone.ifBlank { it.userPhone },
                            userPhotoUrl = profile.photoUrl.ifBlank { it.userPhotoUrl },
                            loyaltyPoints = profile.loyaltyPoints,
                            primeActive = profile.primeActive,
                            pushNotificationsEnabled = profile.pushNotificationsEnabled,
                            liveEtaAlertsEnabled = profile.liveEtaAlertsEnabled,
                            autoWarrantySyncEnabled = profile.autoWarrantySyncEnabled,
                            savedAddressText = profile.savedAddress,
                            savedLat = profile.lat,
                            savedLng = profile.lng,
                            selectedLocation = profile.cityName.ifBlank { it.selectedLocation },
                            bookingDraft = it.bookingDraft.copy(
                                customerName = it.bookingDraft.customerName.ifBlank { profile.displayName },
                                customerPhone = it.bookingDraft.customerPhone.ifBlank { profile.phone },
                                customAddress = it.bookingDraft.customAddress.ifBlank { profile.savedAddress },
                                customerLat = if (it.bookingDraft.customerLat != 0.0) it.bookingDraft.customerLat else profile.lat,
                                customerLng = if (it.bookingDraft.customerLng != 0.0) it.bookingDraft.customerLng else profile.lng
                            )
                        )
                    }
                }
            }
        }
    }

    private fun pushProfileToCloud(state: FixoraUiState = _uiState.value) {
        viewModelScope.launch {
            repo.updateUserProfileFields(
                UserProfileCloud(
                    userId = uid,
                    displayName = state.userName,
                    email = state.userEmail,
                    phone = state.userPhone,
                    photoUrl = state.userPhotoUrl.orEmpty(),
                    loyaltyPoints = state.loyaltyPoints,
                    primeActive = state.primeActive,
                    pushNotificationsEnabled = state.pushNotificationsEnabled,
                    liveEtaAlertsEnabled = state.liveEtaAlertsEnabled,
                    autoWarrantySyncEnabled = state.autoWarrantySyncEnabled,
                    savedAddress = state.savedAddressText,
                    cityName = state.selectedLocation,
                    lat = state.savedLat,
                    lng = state.savedLng
                )
            )
        }
    }

    fun finishSplash() {
        _uiState.update {
            it.copy(
                backStack = listOf(FixoraDestination.MainShell(FixoraTab.HOME)),
                isNavigatingBack = false
            )
        }
    }

    fun selectTab(tab: FixoraTab) {
        _uiState.update {
            it.copy(
                backStack = listOf(FixoraDestination.MainShell(tab)),
                isNavigatingBack = false
            )
        }
    }

    fun navigateTo(destination: FixoraDestination) {
        _uiState.update { state ->
            if (state.backStack.lastOrNull() == destination) state
            else state.copy(
                backStack = state.backStack + destination,
                isNavigatingBack = false
            )
        }
    }

    fun navigateBack() {
        _uiState.update { state ->
            if (state.backStack.size > 1) {
                state.copy(
                    backStack = state.backStack.dropLast(1),
                    isNavigatingBack = true
                )
            } else state
        }
    }

    fun openBrandModels(brandId: String) {
        _uiState.update {
            it.copy(
                selectedBrandId = brandId,
                backStack = it.backStack + FixoraDestination.LaptopModels(brandId),
                isNavigatingBack = false
            )
        }
    }

    fun openModelDetail(modelId: String) {
        if (modelId.isBlank()) return
        _uiState.update {
            it.copy(
                selectedModelFinishIndex = 0,
                backStack = it.backStack + FixoraDestination.LaptopModelDetail(modelId),
                isNavigatingBack = false
            )
        }
    }

    fun selectModelFinish(index: Int) {
        _uiState.update { it.copy(selectedModelFinishIndex = index) }
    }

    fun openDiagnosis(modelId: String? = null) {
        _uiState.update { state ->
            val updatedDraft = if (modelId != null) {
                state.bookingDraft.copy(selectedModelId = modelId)
            } else state.bookingDraft
            state.copy(
                bookingDraft = updatedDraft,
                backStack = state.backStack + FixoraDestination.Diagnosis(modelId),
                isNavigatingBack = false
            )
        }
    }

    fun selectProblem(kind: LaptopProblemKind) {
        _uiState.update { it.copy(selectedProblem = kind) }
    }

    fun openBooking(
        serviceId: String? = null,
        modelId: String? = null,
        note: String = ""
    ) {
        _uiState.update { state ->
            val resolvedServiceId = serviceId?.takeIf { id -> state.services.any { it.id == id } }
                ?: state.bookingDraft.selectedServiceId.takeIf { id -> state.services.any { it.id == id } }
                ?: state.services.firstOrNull()?.id.orEmpty()
            val resolvedModelId = modelId?.takeIf { id -> state.models.any { it.id == id } }
                ?: state.bookingDraft.selectedModelId.takeIf { id -> state.models.any { it.id == id } }
                ?: state.models.firstOrNull()?.id.orEmpty()
            val newDraft = state.bookingDraft.copy(
                selectedServiceId = resolvedServiceId,
                selectedModelId = resolvedModelId,
                problemDescription = note.ifBlank { state.bookingDraft.problemDescription }
            )
            state.copy(
                bookingDraft = newDraft,
                paymentConfirmedBookingId = null,
                backStack = state.backStack + FixoraDestination.Booking(serviceId, modelId, note),
                isNavigatingBack = false
            )
        }
    }

    fun openBookingForServiceKind(kind: LaptopServiceKind, note: String = "") {
        val state = _uiState.value
        val matched = state.services.firstOrNull { it.kind == kind }
            ?: state.services.firstOrNull()
        openBooking(serviceId = matched?.id, note = note)
    }

    fun openBookingForQuickAction(action: QuickActionItem) {
        val state = _uiState.value
        val matched = state.services.firstOrNull { it.kind.name == action.targetCategoryOrKind }
            ?: state.services.firstOrNull()
        openBooking(serviceId = matched?.id)
    }

    fun openTechnicians(techId: String? = null) {
        navigateTo(FixoraDestination.Technicians(techId))
    }

    fun openLiveTracking(bookingId: String) {
        navigateTo(FixoraDestination.LiveTracking(bookingId))
    }

    fun openSupport() {
        navigateTo(FixoraDestination.Support)
    }

    fun openSupportChat(initialTab: String = "AI") {
        navigateTo(FixoraDestination.SupportChat(initialTab))
    }

    fun setLocation(location: String) {
        _uiState.update {
            it.copy(selectedLocation = location, snackbarMessage = "Location set to $location")
        }
        pushProfileToCloud()
    }

    fun saveUserAddress(address: String) {
        val clean = address.trim().take(220)
        _uiState.update {
            it.copy(
                savedAddressText = clean,
                bookingDraft = it.bookingDraft.copy(customAddress = clean),
                snackbarMessage = if (clean.isNotBlank()) "Address saved to cloud" else "Address cleared"
            )
        }
        pushProfileToCloud()
    }

    fun setSearchQuery(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
    }

    fun setServiceCategory(category: String) {
        _uiState.update { it.copy(selectedServiceCategory = category) }
    }

    fun setBookingFilter(status: BookingStatus) {
        _uiState.update { it.copy(selectedBookingFilter = status) }
    }

    fun markAllNotificationsRead() {
        _uiState.update { it.copy(notificationsReadAt = System.currentTimeMillis()) }
    }

    fun updateDraftService(serviceId: String) {
        _uiState.update { it.copy(bookingDraft = it.bookingDraft.copy(selectedServiceId = serviceId)) }
    }

    fun updateDraftModel(modelId: String) {
        _uiState.update { it.copy(bookingDraft = it.bookingDraft.copy(selectedModelId = modelId)) }
    }

    fun updateDraftCustomLaptopName(name: String) {
        _uiState.update { it.copy(bookingDraft = it.bookingDraft.copy(customLaptopName = name)) }
    }

    fun updateDraftDescription(text: String) {
        _uiState.update { it.copy(bookingDraft = it.bookingDraft.copy(problemDescription = text)) }
    }

    fun updateDraftAddressText(address: String) {
        _uiState.update { it.copy(bookingDraft = it.bookingDraft.copy(customAddress = address)) }
    }

    fun updateDraftCustomerName(name: String) {
        _uiState.update { it.copy(bookingDraft = it.bookingDraft.copy(customerName = name)) }
    }

    fun updateDraftCustomerPhone(phone: String) {
        _uiState.update { it.copy(bookingDraft = it.bookingDraft.copy(customerPhone = phone)) }
    }

    fun updateProfileInfo(name: String, phone: String, address: String) {
        _uiState.update {
            it.copy(
                userName = name.trim().ifBlank { it.userName },
                userPhone = phone.trim().take(30),
                savedAddressText = address.trim().take(260),
                bookingDraft = it.bookingDraft.copy(
                    customerName = name.trim().ifBlank { it.userName },
                    customerPhone = phone.trim().take(30),
                    customAddress = address.trim().take(260)
                ),
                snackbarMessage = "Profile synced to cloud"
            )
        }
        pushProfileToCloud()
    }

    fun autofetchCurrentLocation() {
        viewModelScope.launch {
            _uiState.update { it.copy(isFetchingLocation = true) }
            val res = LocationAutofetchHelper.fetchCurrentAddress(appContext)
            res.onSuccess { fetched ->
                _uiState.update {
                    it.copy(
                        isFetchingLocation = false,
                        savedAddressText = fetched.addressLine,
                        selectedLocation = fetched.areaName,
                        savedLat = fetched.lat,
                        savedLng = fetched.lng,
                        bookingDraft = it.bookingDraft.copy(
                            customAddress = fetched.addressLine,
                            customerLat = fetched.lat,
                            customerLng = fetched.lng
                        ),
                        snackbarMessage = "Location detected: ${fetched.areaName}"
                    )
                }
                pushProfileToCloud()
            }.onFailure { err ->
                _uiState.update {
                    it.copy(
                        isFetchingLocation = false,
                        snackbarMessage = err.localizedMessage ?: "Enable GPS to autofetch location"
                    )
                }
            }
        }
    }

    fun addDraftPhotos(uris: List<String>) {
        if (uris.isEmpty()) return
        _uiState.update { state ->
            val merged = (state.bookingDraft.photoUris + uris).distinct().take(4)
            state.copy(
                bookingDraft = state.bookingDraft.copy(photoUris = merged),
                snackbarMessage = "${merged.size} photo${if (merged.size == 1) "" else "s"} attached"
            )
        }
    }

    fun removeDraftPhoto(uri: String) {
        _uiState.update { state ->
            state.copy(
                bookingDraft = state.bookingDraft.copy(
                    photoUris = state.bookingDraft.photoUris.filterNot { it == uri }
                )
            )
        }
    }

    fun updateDraftFulfillment(fulfillment: ServiceFulfillment) {
        _uiState.update { it.copy(bookingDraft = it.bookingDraft.copy(fulfillment = fulfillment)) }
    }

    fun updateDraftDate(index: Int) {
        _uiState.update { it.copy(bookingDraft = it.bookingDraft.copy(dateIndex = index)) }
    }

    fun updateDraftSlot(slot: String) {
        _uiState.update { it.copy(bookingDraft = it.bookingDraft.copy(timeSlot = slot)) }
    }

    fun selectPaymentMethod(paymentId: String) {
        _uiState.update { it.copy(bookingDraft = it.bookingDraft.copy(selectedPaymentId = paymentId)) }
    }

    fun applyCoupon(code: String) {
        val clean = code.trim().uppercase()
        val offer = _uiState.value.offers.find { it.code.equals(clean, ignoreCase = true) }
        val (subtotal, _, _) = computeEstimate()
        if (offer != null) {
            if (subtotal < offer.minOrder) {
                _uiState.update {
                    it.copy(snackbarMessage = "${offer.code} requires minimum order ₹${offer.minOrder}")
                }
            } else {
                _uiState.update {
                    it.copy(
                        bookingDraft = it.bookingDraft.copy(appliedCouponCode = offer.code),
                        snackbarMessage = "Applied ${offer.code} • Save ₹${offer.discountAmount}"
                    )
                }
            }
        } else if (clean.isBlank()) {
            _uiState.update {
                it.copy(
                    bookingDraft = it.bookingDraft.copy(appliedCouponCode = null),
                    snackbarMessage = "Coupon removed"
                )
            }
        } else {
            _uiState.update { it.copy(snackbarMessage = "Coupon '$clean' is not active") }
        }
    }

    fun computeEstimate(): Triple<Int, Int, Int> {
        val state = _uiState.value
        val service = state.services.find { it.id == state.bookingDraft.selectedServiceId }
            ?: state.services.firstOrNull()
        val model = state.models.find { it.id == state.bookingDraft.selectedModelId }
        val basePrice = service?.startingPrice ?: model?.startingRepairPrice ?: 499
        val doorstepFee = if (state.bookingDraft.fulfillment == ServiceFulfillment.DOORSTEP && !state.primeActive) 149 else 0
        val subtotal = basePrice + doorstepFee
        val coupon = state.bookingDraft.appliedCouponCode?.let { code ->
            state.offers.find { it.code.equals(code, ignoreCase = true) }
        }
        val discount = if (coupon != null && subtotal >= coupon.minOrder) coupon.discountAmount else 0
        val total = (subtotal - discount).coerceAtLeast(99)
        return Triple(subtotal, discount, total)
    }

    fun proceedToPayment() {
        _uiState.update {
            it.copy(
                paymentConfirmedBookingId = null,
                backStack = it.backStack + FixoraDestination.Payment
            )
        }
    }

    fun confirmPayment() {
        val state = _uiState.value
        if (state.isSubmittingBooking) return
        val draft = state.bookingDraft
        val service = state.services.find { it.id == draft.selectedServiceId } ?: state.services.firstOrNull()
        val model = state.models.find { it.id == draft.selectedModelId } ?: state.models.firstOrNull()
        val payment = state.paymentOptions.find { it.id == draft.selectedPaymentId } ?: state.paymentOptions.first()

        val (_, discount, total) = computeEstimate()
        val suffix = (System.currentTimeMillis() % 90000L + 10000L).toInt()
        val newId = "FXL-2026-$suffix"
        val dateLabel = FixoraSeedData.formatBookingDateLabel(draft.dateIndex)
        val destPresets = listOf(
            0.70f to 0.25f,
            0.64f to 0.62f,
            0.46f to 0.68f,
            0.28f to 0.34f
        )
        val (dx, dy) = destPresets[state.bookings.size % destPresets.size]
        val finalAddress = draft.customAddress.trim().ifBlank { state.savedAddressText }
        val laptopName = draft.customLaptopName.trim().ifBlank { model?.name ?: "Customer Laptop" }
        val brandName = model?.brandName ?: "Laptop"
        val serviceName = service?.name ?: "Custom Laptop Repair"
        val serviceKind = service?.kind ?: LaptopServiceKind.SCREEN
        val durationLabel = service?.duration ?: "45 min"
        val warrantyLabel = service?.warrantyLabel ?: "6 Mo"

        _uiState.update {
            it.copy(
                isSubmittingBooking = true,
                snackbarMessage = if (draft.photoUris.isNotEmpty()) {
                    "Uploading ${draft.photoUris.size} issue photo(s)..."
                } else {
                    "Sending booking $newId to ARU Admin..."
                }
            )
        }

        viewModelScope.launch {
            val uploadedUrls = mutableListOf<String>()
            for (rawUri in draft.photoUris) {
                if (rawUri.startsWith("https://")) {
                    uploadedUrls.add(rawUri)
                } else {
                    val res = ImgBbUploader.uploadImage(appContext, Uri.parse(rawUri))
                    if (res.isFailure) {
                        _uiState.update {
                            it.copy(
                                isSubmittingBooking = false,
                                snackbarMessage = res.exceptionOrNull()?.localizedMessage ?: "Photo upload failed"
                            )
                        }
                        return@launch
                    }
                    uploadedUrls.add(res.getOrThrow())
                }
            }

            val newBooking = LaptopBooking(
                bookingId = newId,
                serviceName = serviceName,
                serviceKind = serviceKind,
                laptopName = laptopName,
                brandName = brandName,
                technicianId = "unassigned",
                price = total,
                discount = discount,
                status = BookingStatus.PENDING,
                statusLabel = "Sent to Admin • Pending",
                etaText = "Awaiting dispatch",
                progress = 0.20f,
                scheduledLabel = "$dateLabel • ${draft.timeSlot}",
                paymentLabel = if (payment.id == "pay_cash") "Cash After Repair" else "Pay via ${payment.title} (On Service)",
                milestones = listOf(
                    TrackingMilestone("Booking Confirmed", "$newId received by ARU Admin", "Just now", true, false),
                    TrackingMilestone("Technician Assignment", "Awaiting Admin dispatch", "Pending", false, true),
                    TrackingMilestone("Doorstep Diagnostics", "Thermal & hardware inspection", "Upcoming", false, false),
                    TrackingMilestone("Precision Repair", "$serviceName ($durationLabel)", "Upcoming", false, false),
                    TrackingMilestone("Quality & Warranty Seal", "$warrantyLabel digital certificate", "Upcoming", false, false)
                ),
                destX = dx,
                destY = dy,
                destLat = if (draft.customerLat != 0.0) draft.customerLat else 26.9124,
                destLng = if (draft.customerLng != 0.0) draft.customerLng else 75.7873,
                addressArea = state.selectedLocation.ifBlank { "Service Area" },
                addressText = finalAddress,
                customerName = draft.customerName.trim().ifBlank { state.userName },
                customerPhone = draft.customerPhone.trim().ifBlank { state.userPhone },
                customerLat = draft.customerLat,
                customerLng = draft.customerLng,
                isCustomProblem = draft.isCustomProblem,
                selectedProblems = draft.selectedProblems,
                problemNote = draft.problemDescription.trim(),
                issueImageUrls = uploadedUrls
            )

            val res = repo.createBooking(newBooking, service?.id ?: "custom")
            if (res.isSuccess) {
                if (finalAddress.isNotBlank() && finalAddress != state.savedAddressText) {
                    _uiState.update { it.copy(savedAddressText = finalAddress) }
                }
                _uiState.update {
                    it.copy(
                        isSubmittingBooking = false,
                        paymentConfirmedBookingId = newId,
                        selectedBookingFilter = BookingStatus.PENDING,
                        bookingDraft = draft.copy(problemDescription = "", photoUris = emptyList(), customLaptopName = ""),
                        snackbarMessage = "Booking $newId sent live to ARU Admin"
                    )
                }
                pushProfileToCloud()
            } else {
                _uiState.update {
                    it.copy(
                        isSubmittingBooking = false,
                        snackbarMessage = "Could not place booking: ${res.exceptionOrNull()?.localizedMessage ?: "error"}"
                    )
                }
            }
        }
    }

    fun finishPaymentAndTrack() {
        val bookingId = _uiState.value.paymentConfirmedBookingId ?: _uiState.value.bookings.firstOrNull()?.bookingId
        if (bookingId == null) {
            selectTab(FixoraTab.BOOKINGS)
            return
        }
        _uiState.update {
            it.copy(
                paymentConfirmedBookingId = null,
                backStack = listOf(
                    FixoraDestination.MainShell(FixoraTab.BOOKINGS),
                    FixoraDestination.LiveTracking(bookingId)
                )
            )
        }
    }

    fun cancelBooking(bookingId: String) {
        viewModelScope.launch {
            val res = repo.cancelBooking(bookingId)
            _uiState.update {
                it.copy(
                    snackbarMessage = if (res.isSuccess) "Booking $bookingId cancelled"
                    else "Cancel failed: ${res.exceptionOrNull()?.localizedMessage ?: "error"}"
                )
            }
        }
    }

    fun redeemPoints(cost: Int, rewardName: String) {
        _uiState.update { state ->
            if (state.loyaltyPoints >= cost) {
                state.copy(
                    loyaltyPoints = state.loyaltyPoints - cost,
                    snackbarMessage = "Unlocked $rewardName!"
                )
            } else {
                state.copy(snackbarMessage = "Need ${cost - state.loyaltyPoints} more points")
            }
        }
        pushProfileToCloud()
    }

    fun togglePrime() {
        _uiState.update {
            val next = !it.primeActive
            it.copy(
                primeActive = next,
                snackbarMessage = if (next) "ARU Care+ Prime activated" else "Prime paused"
            )
        }
        pushProfileToCloud()
    }

    fun togglePushNotifications() {
        _uiState.update { it.copy(pushNotificationsEnabled = !it.pushNotificationsEnabled) }
        pushProfileToCloud()
    }

    fun toggleLiveEtaAlerts() {
        _uiState.update { it.copy(liveEtaAlertsEnabled = !it.liveEtaAlertsEnabled) }
        pushProfileToCloud()
    }

    fun toggleAutoWarrantySync() {
        _uiState.update { it.copy(autoWarrantySyncEnabled = !it.autoWarrantySyncEnabled) }
        pushProfileToCloud()
    }

    fun sendChatMessage(text: String) {
        val clean = text.trim()
        if (clean.isEmpty()) return
        viewModelScope.launch {
            val res = repo.sendSupportMessage(clean)
            if (res.isFailure) {
                _uiState.update {
                    it.copy(snackbarMessage = "Message failed: ${res.exceptionOrNull()?.localizedMessage ?: "error"}")
                }
            }
        }
    }

    fun submitComplaint(subject: String) {
        val clean = subject.trim()
        if (clean.isEmpty()) return
        val nextId = "CMP-${(System.currentTimeMillis() % 9000L + 1000L)}"
        viewModelScope.launch {
            val res = repo.submitComplaint(nextId, clean)
            _uiState.update {
                it.copy(
                    snackbarMessage = if (res.isSuccess) "Ticket $nextId sent to ARU Admin"
                    else "Ticket failed: ${res.exceptionOrNull()?.localizedMessage ?: "error"}"
                )
            }
        }
    }

    fun submitCustomProblemBooking(
        selectedProblems: List<String>,
        description: String,
        photoUris: List<String>,
        laptopName: String
    ) {
        val state = _uiState.value
        if (state.isSubmittingBooking) return
        val fee = state.customProblemFee.coerceAtLeast(0)
        val suffix = (System.currentTimeMillis() % 90000L + 10000L).toInt()
        val newId = "CUS-2026-$suffix"
        _uiState.update {
            it.copy(
                isSubmittingBooking = true,
                snackbarMessage = if (photoUris.isNotEmpty()) "Uploading ${photoUris.size} photo(s)..." else "Submitting custom problem..."
            )
        }
        viewModelScope.launch {
            val uploaded = mutableListOf<String>()
            for (raw in photoUris.take(4)) {
                if (raw.startsWith("https://")) {
                    uploaded.add(raw)
                } else {
                    val res = ImgBbUploader.uploadImage(appContext, Uri.parse(raw))
                    if (res.isFailure) {
                        _uiState.update {
                            it.copy(
                                isSubmittingBooking = false,
                                snackbarMessage = res.exceptionOrNull()?.localizedMessage ?: "Photo upload failed"
                            )
                        }
                        return@launch
                    }
                    uploaded.add(res.getOrThrow())
                }
            }
            val booking = LaptopBooking(
                bookingId = newId,
                serviceName = "Custom Problem Assessment",
                serviceKind = LaptopServiceKind.SCREEN,
                laptopName = laptopName.trim().ifBlank { "Custom Laptop" },
                brandName = "Custom",
                technicianId = "unassigned",
                price = fee,
                discount = 0,
                status = BookingStatus.PENDING,
                statusLabel = "Custom Issue • Razorpay Ready",
                etaText = "Admin reviewing",
                progress = 0.15f,
                scheduledLabel = "Flexible / Call first",
                paymentLabel = "Pending Verification (₹$fee • Razorpay Ready)",
                milestones = listOf(
                    TrackingMilestone("Custom Problem Sent", "Photos & details sent to ARU Admin", "Just now", true, false),
                    TrackingMilestone("Quote & Verification", "Admin confirms repair cost", "Pending", false, true),
                    TrackingMilestone("Engineer Assignment", "Technician assigned to your area", "Upcoming", false, false)
                ),
                destLat = state.savedLat.takeIf { it != 0.0 } ?: 26.9124,
                destLng = state.savedLng.takeIf { it != 0.0 } ?: 75.7873,
                addressArea = state.selectedLocation.ifBlank { "Service Area" },
                addressText = state.savedAddressText,
                customerName = state.userName,
                customerPhone = state.userPhone,
                customerLat = state.savedLat,
                customerLng = state.savedLng,
                isCustomProblem = true,
                selectedProblems = selectedProblems,
                problemNote = description.trim(),
                issueImageUrls = uploaded
            )
            val res = repo.createBooking(booking, "custom_problem")
            _uiState.update {
                it.copy(
                    isSubmittingBooking = false,
                    snackbarMessage = if (res.isSuccess) "Custom problem $newId sent to Admin!"
                    else "Submit failed: ${res.exceptionOrNull()?.localizedMessage ?: "error"}"
                )
            }
        }
    }

    private fun buildAiStoreContext(state: FixoraUiState): String = buildString {
        if (state.storeTagline.isNotBlank()) appendLine("- Tagline: ${state.storeTagline}")
        if (state.serviceAreas.isNotEmpty()) appendLine("- Service Areas: ${state.serviceAreas.joinToString(", ")}")
        if (state.supportPhone.isNotBlank()) appendLine("- Support Phone: ${state.supportPhone}")
        appendLine("- Custom Problem Visit/Check Fee: ₹${state.customProblemFee}")
        appendLine("- Approved Experts Online: ${state.approvedExperts.size}")
        if (state.services.isNotEmpty()) {
            appendLine("- Repair Services:")
            state.services.take(15).forEach { s ->
                appendLine("  * ${s.name} (${s.category}): from ₹${s.startingPrice}, ${s.duration}, ${s.warrantyLabel}")
            }
        }
        if (state.offers.isNotEmpty()) {
            appendLine("- Active Coupon Offers:")
            state.offers.take(8).forEach { o ->
                val minTxt = if (o.minOrder > 0) ", min order ₹${o.minOrder}" else ""
                appendLine("  * Code ${o.code}: ${o.title} (₹${o.discountAmount} off$minTxt)")
            }
        }
        if (state.brands.isNotEmpty()) {
            appendLine("- Supported Brands: ${state.brands.joinToString(", ") { it.name }}")
        }
        if (state.faqs.isNotEmpty()) {
            appendLine("- Official FAQs:")
            state.faqs.take(8).forEach { f ->
                appendLine("  Q: ${f.question} | A: ${f.answer}")
            }
        }
    }

    fun sendAiMessage(userText: String) {
        val clean = userText.trim()
        if (clean.isEmpty()) return
        val currentState = _uiState.value
        if (!currentState.aiConfig.enabled) {
            _uiState.update {
                it.copy(
                    aiChatState = AiChatUiState.Error(
                        "AI Assistant is currently paused by ARU Admin. Please switch to Admin Chat or WhatsApp."
                    )
                )
            }
            return
        }
        val historyBefore = currentState.aiTurns
        _uiState.update {
            it.copy(
                aiTurns = it.aiTurns + AiSupportTurn(true, clean),
                aiChatState = AiChatUiState.Loading
            )
        }
        launchAiReply(historyBefore, clean)
    }

    fun retryLastAiMessage() {
        val currentState = _uiState.value
        val lastTurn = currentState.aiTurns.lastOrNull() ?: return
        if (!lastTurn.isFromUser) return
        val historyBefore = currentState.aiTurns.dropLast(1)
        _uiState.update { it.copy(aiChatState = AiChatUiState.Loading) }
        launchAiReply(historyBefore, lastTurn.text)
    }

    fun clearAiChat() {
        _uiState.update {
            it.copy(aiTurns = emptyList(), aiChatState = AiChatUiState.Idle)
        }
    }

    private fun launchAiReply(historyBefore: List<AiSupportTurn>, promptText: String) {
        viewModelScope.launch {
            val state = _uiState.value
            val result = aiRepo.streamReply(
                storeName = state.storeName,
                storeContext = buildAiStoreContext(state),
                adminPrompts = state.aiConfig.systemPrompts,
                history = historyBefore,
                userMessage = promptText,
                onPartial = { partial ->
                    _uiState.update { it.copy(aiChatState = AiChatUiState.Streaming(partial)) }
                }
            )
            result.onSuccess { reply ->
                _uiState.update {
                    it.copy(
                        aiTurns = it.aiTurns + AiSupportTurn(false, reply),
                        aiChatState = AiChatUiState.Idle
                    )
                }
            }.onFailure { err ->
                _uiState.update {
                    it.copy(
                        aiChatState = AiChatUiState.Error(
                            err.localizedMessage ?: "AI support is temporarily unavailable. Try again."
                        )
                    )
                }
            }
        }
    }

    fun submitExpertApplication(
        phone: String,
        specialty: String,
        experienceYears: Int,
        bio: String,
        areaName: String
    ) {
        val state = _uiState.value
        viewModelScope.launch {
            val res = contentRepo.submitExpertApplication(
                displayName = state.userName,
                email = state.userEmail,
                phone = phone,
                specialty = specialty,
                experienceYears = experienceYears,
                bio = bio,
                areaName = areaName.ifBlank { state.selectedLocation },
                lat = state.savedLat.takeIf { it != 0.0 } ?: 26.9124,
                lng = state.savedLng.takeIf { it != 0.0 } ?: 75.7873,
                photoUrl = state.userPhotoUrl.orEmpty()
            )
            _uiState.update {
                it.copy(
                    snackbarMessage = if (res.isSuccess) "Expert application submitted! Awaiting Admin approval."
                    else "Failed: ${res.exceptionOrNull()?.localizedMessage ?: "error"}"
                )
            }
        }
    }

    fun startExpertCall(expert: ExpertProfile) {
        val state = _uiState.value
        viewModelScope.launch {
            val res = contentRepo.createCallSession(state.userName, expert.userId, expert.displayName)
            res.onFailure { err ->
                _uiState.update {
                    it.copy(snackbarMessage = err.localizedMessage ?: "Could not start WebRTC call")
                }
            }
        }
    }

    fun sendCallOffer(callId: String, sdpJson: String) {
        viewModelScope.launch { contentRepo.sendOfferSdp(callId, sdpJson) }
    }

    fun sendCallAnswer(callId: String, sdpJson: String) {
        viewModelScope.launch { contentRepo.sendAnswerSdp(callId, sdpJson) }
    }

    fun sendCallIce(callId: String, isCaller: Boolean, candidateJson: String) {
        viewModelScope.launch { contentRepo.appendIceCandidate(callId, isCaller, candidateJson) }
    }

    fun acceptActiveCall(callId: String) {
        viewModelScope.launch { contentRepo.updateCallStatus(callId, "ACCEPTED") }
    }

    fun endActiveCall(callId: String) {
        viewModelScope.launch { contentRepo.updateCallStatus(callId, "ENDED") }
    }

    fun updateExpertLiveLocation(
        lat: Double,
        lng: Double,
        areaName: String,
        isOnTrip: Boolean,
        activeBookingId: String = ""
    ) {
        val state = _uiState.value
        viewModelScope.launch {
            val res = contentRepo.updateExpertLiveLocation(
                displayName = state.myExpertApp?.displayName?.ifBlank { state.userName } ?: state.userName,
                areaName = areaName.ifBlank { state.selectedLocation },
                lat = lat,
                lng = lng,
                isOnTrip = isOnTrip,
                activeBookingId = activeBookingId
            )
            if (res.isFailure) {
                _uiState.update {
                    it.copy(snackbarMessage = "GPS sync failed: ${res.exceptionOrNull()?.localizedMessage ?: "error"}")
                }
            }
        }
    }

    fun requestArrivalApproval(bookingId: String) {
        viewModelScope.launch {
            val res = contentRepo.requestArrivalApproval(bookingId)
            _uiState.update {
                it.copy(
                    snackbarMessage = if (res.isSuccess) "Arrival sent! Waiting for user approval."
                    else "Failed: ${res.exceptionOrNull()?.localizedMessage ?: "error"}"
                )
            }
        }
    }

    fun approveExpertArrival(bookingId: String) {
        viewModelScope.launch {
            val res = contentRepo.approveExpertArrival(bookingId)
            _uiState.update {
                it.copy(
                    snackbarMessage = if (res.isSuccess) "Arrival verified! Admin has been notified."
                    else "Failed: ${res.exceptionOrNull()?.localizedMessage ?: "error"}"
                )
            }
        }
    }

    fun approveEstimate(bookingId: String) {
        viewModelScope.launch {
            val res = repo.approveEstimate(bookingId)
            _uiState.update {
                it.copy(
                    snackbarMessage = if (res.isSuccess) "Estimate approved! Engineer authorized to start repair."
                    else "Approval failed: ${res.exceptionOrNull()?.localizedMessage ?: "error"}"
                )
            }
        }
    }

    fun rejectEstimate(bookingId: String, reasonCode: String, remarks: String) {
        viewModelScope.launch {
            val res = repo.rejectEstimate(bookingId, reasonCode, remarks)
            _uiState.update {
                it.copy(
                    snackbarMessage = if (res.isSuccess) "Estimate rejected. Job closed without repair."
                    else (res.exceptionOrNull()?.localizedMessage ?: "Could not reject estimate")
                )
            }
        }
    }

    fun showMessage(message: String) {
        _uiState.update { it.copy(snackbarMessage = message) }
    }

    fun consumeSnackbar() {
        _uiState.update { it.copy(snackbarMessage = null) }
    }
}
