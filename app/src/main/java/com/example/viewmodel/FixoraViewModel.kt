package com.example.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.model.AdminActivityLog
import com.example.model.AdminTab
import com.example.model.AppMode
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
import com.example.model.OfferItem
import com.example.model.PaymentOption
import com.example.model.QuickActionItem
import com.example.model.SavedAddress
import com.example.model.SavedLaptop
import com.example.model.ServiceFulfillment
import com.example.model.SupportChatMessage
import com.example.model.SupportComplaint
import com.example.model.SupportFaq
import com.example.model.Technician
import com.example.model.TrackingMilestone
import com.example.model.WarrantyCertificate
import com.example.sync.AruSyncStore
import com.example.sync.SyncSnapshot
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class FixoraUiState(
    val backStack: List<FixoraDestination> = listOf(FixoraDestination.Splash),
    val selectedLocation: String = FixoraSeedData.locations.first(),
    val searchQuery: String = "",
    val selectedServiceCategory: String = "All",
    val selectedBrandId: String = "apple",
    val selectedModelFinishIndex: Int = 0,
    val selectedProblem: LaptopProblemKind = LaptopProblemKind.BROKEN_SCREEN,
    val selectedBookingFilter: BookingStatus = BookingStatus.ACTIVE,
    val bookingDraft: BookingDraft = BookingDraft(),
    val paymentConfirmedBookingId: String? = null,
    val quickActions: List<QuickActionItem> = FixoraSeedData.quickActions,
    val services: List<LaptopService> = FixoraSeedData.services,
    val brands: List<LaptopBrand> = FixoraSeedData.brands,
    val models: List<LaptopModel> = FixoraSeedData.models,
    val problems: List<LaptopProblemInfo> = FixoraSeedData.laptopProblems,
    val technicians: List<Technician> = FixoraSeedData.technicians,
    val bookings: List<LaptopBooking> = FixoraSeedData.initialBookings,
    val offers: List<OfferItem> = FixoraSeedData.offers,
    val paymentOptions: List<PaymentOption> = FixoraSeedData.paymentOptions,
    val savedLaptops: List<SavedLaptop> = FixoraSeedData.savedLaptops,
    val savedAddresses: List<SavedAddress> = FixoraSeedData.savedAddresses,
    val warranties: List<WarrantyCertificate> = FixoraSeedData.warranties,
    val faqs: List<SupportFaq> = FixoraSeedData.faqs,
    val complaints: List<SupportComplaint> = FixoraSeedData.initialComplaints,
    val chatMessages: List<SupportChatMessage> = FixoraSeedData.initialChats,
    val notifications: List<AppNotification> = FixoraSeedData.notifications,
    val loyaltyPoints: Int = 1450,
    val primeActive: Boolean = true,
    val userName: String = "Aarav Sharma",
    val userEmail: String = "aarav.sharma@fixora.in",
    val userPhone: String = "+91 98201 44567",
    val pushNotificationsEnabled: Boolean = true,
    val liveEtaAlertsEnabled: Boolean = true,
    val autoWarrantySyncEnabled: Boolean = true,
    val snackbarMessage: String? = null,
    // Shared User <-> Admin Console Live State
    val appMode: AppMode = AppMode.USER,
    val adminTab: AdminTab = AdminTab.DASHBOARD,
    val adminUnreadOrders: Int = 1,
    val selectedAdminOrderFilter: String = "All",
    val selectedMapTechId: String? = "tech_rohan",
    val disabledServiceIds: Set<String> = emptySet(),
    val disabledOfferIds: Set<String> = emptySet(),
    val activityLogs: List<AdminActivityLog> = FixoraSeedData.initialActivityLogs
) {
    val currentDestination: FixoraDestination
        get() = backStack.lastOrNull() ?: FixoraDestination.MainShell(FixoraTab.HOME)

    val currentTab: FixoraTab
        get() = (currentDestination as? FixoraDestination.MainShell)?.tab ?: FixoraTab.HOME

    val unreadCount: Int
        get() = notifications.count { it.isUnread }

    val hasActiveBooking: Boolean
        get() = bookings.any { it.status == BookingStatus.ACTIVE }

    val activeServices: List<LaptopService>
        get() = services.filterNot { it.id in disabledServiceIds }

    val activeOffers: List<OfferItem>
        get() = offers.filterNot { it.id in disabledOfferIds }

    val todayRevenue: Int
        get() = bookings
            .filter { it.status == BookingStatus.ACTIVE || it.status == BookingStatus.COMPLETED }
            .sumOf { it.price }

    val pendingOrdersCount: Int
        get() = bookings.count { it.status == BookingStatus.PENDING }

    val activeOrdersCount: Int
        get() = bookings.count { it.status == BookingStatus.ACTIVE }

    val onlineTechsCount: Int
        get() = technicians.count { it.isAvailable }
}

class FixoraViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(FixoraUiState())
    val uiState: StateFlow<FixoraUiState> = _uiState.asStateFlow()

    private var syncContext: Context? = null
    private var syncStarted = false

    fun bindSync(context: Context) {
        if (syncStarted) return
        syncStarted = true
        val appCtx = context.applicationContext
        syncContext = appCtx
        val initial = AruSyncStore.ensureInitialized(appCtx)
        applySnapshot(initial)
        viewModelScope.launch {
            AruSyncStore.snapshotFlow.collect { snap ->
                if (snap != null) applySnapshot(snap)
            }
        }
    }

    private fun applySnapshot(snap: SyncSnapshot) {
        _uiState.update { state ->
            state.copy(
                bookings = snap.bookings,
                technicians = snap.technicians,
                services = snap.services,
                disabledServiceIds = snap.disabledServiceIds,
                offers = snap.offers,
                disabledOfferIds = snap.disabledOfferIds,
                complaints = snap.complaints,
                chatMessages = snap.chatMessages,
                notifications = snap.notifications,
                activityLogs = snap.activityLogs,
                adminUnreadOrders = snap.adminUnreadOrders
            )
        }
    }

    private fun publishCurrentStateToSync() {
        val ctx = syncContext ?: return
        val s = _uiState.value
        AruSyncStore.updateFromUser(
            ctx,
            SyncSnapshot(
                bookings = s.bookings,
                technicians = s.technicians,
                services = s.services,
                disabledServiceIds = s.disabledServiceIds,
                offers = s.offers,
                disabledOfferIds = s.disabledOfferIds,
                complaints = s.complaints,
                chatMessages = s.chatMessages,
                notifications = s.notifications,
                activityLogs = s.activityLogs,
                adminUnreadOrders = s.adminUnreadOrders
            )
        )
    }

    fun finishSplash() {
        _uiState.update {
            it.copy(backStack = listOf(FixoraDestination.MainShell(FixoraTab.HOME)))
        }
    }

    fun selectTab(tab: FixoraTab) {
        _uiState.update {
            it.copy(backStack = listOf(FixoraDestination.MainShell(tab)))
        }
    }

    fun navigateTo(destination: FixoraDestination) {
        _uiState.update { state ->
            if (state.backStack.lastOrNull() == destination) state
            else state.copy(backStack = state.backStack + destination)
        }
    }

    fun navigateBack() {
        _uiState.update { state ->
            if (state.backStack.size > 1) {
                state.copy(backStack = state.backStack.dropLast(1))
            } else {
                state
            }
        }
    }

    fun openBrandModels(brandId: String) {
        _uiState.update {
            it.copy(
                selectedBrandId = brandId,
                backStack = it.backStack + FixoraDestination.LaptopModels(brandId)
            )
        }
    }

    fun openModelDetail(modelId: String) {
        _uiState.update {
            it.copy(
                selectedModelFinishIndex = 0,
                backStack = it.backStack + FixoraDestination.LaptopModelDetail(modelId)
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
                backStack = state.backStack + FixoraDestination.Diagnosis(modelId)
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
            val newDraft = state.bookingDraft.copy(
                selectedServiceId = serviceId ?: state.bookingDraft.selectedServiceId,
                selectedModelId = modelId ?: state.bookingDraft.selectedModelId,
                problemDescription = note.ifBlank { state.bookingDraft.problemDescription }
            )
            state.copy(
                bookingDraft = newDraft,
                paymentConfirmedBookingId = null,
                backStack = state.backStack + FixoraDestination.Booking(serviceId, modelId, note)
            )
        }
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

    fun setLocation(location: String) {
        _uiState.update {
            it.copy(selectedLocation = location, snackbarMessage = "Location set to $location")
        }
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
        _uiState.update { state ->
            state.copy(notifications = state.notifications.map { it.copy(isUnread = false) })
        }
    }

    fun updateDraftService(serviceId: String) {
        _uiState.update { it.copy(bookingDraft = it.bookingDraft.copy(selectedServiceId = serviceId)) }
    }

    fun updateDraftModel(modelId: String) {
        _uiState.update { it.copy(bookingDraft = it.bookingDraft.copy(selectedModelId = modelId)) }
    }

    fun updateDraftDescription(text: String) {
        _uiState.update { it.copy(bookingDraft = it.bookingDraft.copy(problemDescription = text)) }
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

    fun updateDraftAddress(index: Int) {
        _uiState.update { it.copy(bookingDraft = it.bookingDraft.copy(addressIndex = index)) }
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
        if (offer != null) {
            _uiState.update {
                it.copy(
                    bookingDraft = it.bookingDraft.copy(appliedCouponCode = offer.code),
                    snackbarMessage = "Applied ${offer.code} • Save ₹${offer.discountAmount}"
                )
            }
        } else if (clean.isBlank()) {
            _uiState.update {
                it.copy(
                    bookingDraft = it.bookingDraft.copy(appliedCouponCode = null),
                    snackbarMessage = "Coupon removed"
                )
            }
        } else {
            _uiState.update { it.copy(snackbarMessage = "Coupon '$clean' not valid. Try FIRST500") }
        }
    }

    fun computeEstimate(): Triple<Int, Int, Int> {
        val state = _uiState.value
        val service = state.services.find { it.id == state.bookingDraft.selectedServiceId } ?: state.services.first()
        val model = state.models.find { it.id == state.bookingDraft.selectedModelId }
        val modelAdder = when {
            model == null -> 0
            model.brandId == "apple" -> 800
            model.name.contains("OLED", ignoreCase = true) -> 400
            else -> 0
        }
        val doorstepFee = if (state.bookingDraft.fulfillment == ServiceFulfillment.DOORSTEP && !state.primeActive) 149 else 0
        val subtotal = service.startingPrice + modelAdder + doorstepFee
        val coupon = state.bookingDraft.appliedCouponCode?.let { code ->
            state.offers.find { it.code.equals(code, ignoreCase = true) }
        }
        val discount = if (coupon != null && subtotal >= coupon.minOrder) coupon.discountAmount else 0
        val total = (subtotal - discount).coerceAtLeast(199)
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
        val draft = state.bookingDraft
        val service = state.services.find { it.id == draft.selectedServiceId } ?: state.services.first()
        val model = state.models.find { it.id == draft.selectedModelId } ?: state.models.first()
        val payment = state.paymentOptions.find { it.id == draft.selectedPaymentId } ?: state.paymentOptions.first()
        val tech = state.technicians.firstOrNull { it.isAvailable } ?: state.technicians.first()
        val (_, discount, total) = computeEstimate()
        val newId = "FXL-2026-${5100 + state.bookings.size}"
        val dateLabel = FixoraSeedData.bookingDates.getOrElse(draft.dateIndex) { FixoraSeedData.bookingDates.first() }.first
        val destPresets = listOf(
            Triple(0.70f, 0.25f, "CMH Rd, Indiranagar"),
            Triple(0.64f, 0.62f, "Koramangala 4th Blk"),
            Triple(0.46f, 0.68f, "HSR Sector 2"),
            Triple(0.28f, 0.34f, "MG Road Metro")
        )
        val (dx, dy, area) = destPresets[state.bookings.size % destPresets.size]
        val newBooking = LaptopBooking(
            bookingId = newId,
            serviceName = service.name,
            serviceKind = service.kind,
            laptopName = model.name,
            brandName = model.brandName,
            technicianId = tech.id,
            price = total,
            discount = discount,
            status = BookingStatus.PENDING,
            statusLabel = "New Request • Sent to Admin",
            etaText = tech.distanceText.substringAfter("• ", "ETA 25 min"),
            progress = 0.20f,
            scheduledLabel = "$dateLabel • ${draft.timeSlot}",
            paymentLabel = if (payment.id == "pay_cash") "Cash After Repair" else "Paid via ${payment.title}",
            milestones = listOf(
                TrackingMilestone("Booking Confirmed", "$newId locked with OEM parts", "Just now", true, false),
                TrackingMilestone("Technician Assigned", "${tech.name} preparing ESD kit", "Live", false, true),
                TrackingMilestone("Doorstep Diagnostics", "36-point thermal & hardware check", "Upcoming", false, false),
                TrackingMilestone("Precision Repair", "${service.name} (${service.duration})", "Upcoming", false, false),
                TrackingMilestone("Quality & Warranty Seal", "${service.warrantyLabel} digital certificate", "Upcoming", false, false)
            ),
            destX = dx,
            destY = dy,
            destLat = 12.93 + (dy * 0.05),
            destLng = 77.59 + (dx * 0.07),
            addressArea = area
        )
        _uiState.update {
            val userNotif = AppNotification(
                id = "nt_${System.currentTimeMillis()}",
                title = "Booking $newId placed!",
                body = "${service.name} for ${model.name} sent to ARU Dispatch.",
                timeAgo = "Just now",
                isUnread = true
            )
            val adminLog = AdminActivityLog(
                id = "log_${System.currentTimeMillis()}",
                message = "New booking $newId • ${model.name} (₹$total)",
                time = "Just now",
                isAlert = true
            )
            it.copy(
                bookings = listOf(newBooking) + it.bookings,
                loyaltyPoints = it.loyaltyPoints + 200,
                paymentConfirmedBookingId = newId,
                selectedBookingFilter = BookingStatus.PENDING,
                bookingDraft = draft.copy(problemDescription = "", photoUris = emptyList()),
                notifications = listOf(userNotif) + it.notifications,
                activityLogs = listOf(adminLog) + it.activityLogs.take(15),
                adminUnreadOrders = it.adminUnreadOrders + 1,
                snackbarMessage = "Booking $newId sent to ARU Admin • +200 pts"
            )
        }
        publishCurrentStateToSync()
    }

    fun finishPaymentAndTrack() {
        val bookingId = _uiState.value.paymentConfirmedBookingId ?: _uiState.value.bookings.first().bookingId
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
        _uiState.update { state ->
            val updated = state.bookings.map { b ->
                if (b.bookingId == bookingId && (b.status == BookingStatus.ACTIVE || b.status == BookingStatus.PENDING)) {
                    b.copy(
                        status = BookingStatus.CANCELLED,
                        statusLabel = "Cancelled by User",
                        etaText = "Refunded",
                        progress = 0f
                    )
                } else b
            }
            state.copy(
                bookings = updated,
                activityLogs = listOf(AdminActivityLog("log_${System.currentTimeMillis()}", "User cancelled $bookingId", "Just now")) + state.activityLogs.take(15),
                snackbarMessage = "Booking $bookingId cancelled"
            )
        }
        publishCurrentStateToSync()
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
    }

    fun togglePrime() {
        _uiState.update {
            val next = !it.primeActive
            it.copy(
                primeActive = next,
                snackbarMessage = if (next) "ARU Care+ Prime activated" else "Prime paused"
            )
        }
    }

    fun togglePushNotifications() {
        _uiState.update { it.copy(pushNotificationsEnabled = !it.pushNotificationsEnabled) }
    }

    fun toggleLiveEtaAlerts() {
        _uiState.update { it.copy(liveEtaAlertsEnabled = !it.liveEtaAlertsEnabled) }
    }

    fun toggleAutoWarrantySync() {
        _uiState.update { it.copy(autoWarrantySyncEnabled = !it.autoWarrantySyncEnabled) }
    }

    fun sendChatMessage(text: String) {
        val clean = text.trim()
        if (clean.isEmpty()) return
        val replyText = when {
            clean.contains("screen", ignoreCase = true) || clean.contains("display", ignoreCase = true) ->
                "Our OEM laptop display swaps take ~60 min with a 12-month warranty. Want to book a doorstep visit?"
            clean.contains("warranty", ignoreCase = true) ->
                "Every ARU repair includes a digital warranty certificate visible under Profile → Warranty."
            clean.contains("track", ignoreCase = true) || clean.contains("booking", ignoreCase = true) ->
                "Your active booking FXL-2026-4918 is currently at 72% completion with Rohan (~18 min left)."
            else ->
                "Got it! I've noted '$clean'. A senior laptop specialist can inspect your device at home in 45 min."
        }
        _uiState.update { state ->
            val userMsg = SupportChatMessage("u_${state.chatMessages.size + 1}", clean, true, "Now")
            val botMsg = SupportChatMessage("b_${state.chatMessages.size + 2}", replyText, false, "Now")
            state.copy(
                chatMessages = state.chatMessages + userMsg + botMsg,
                activityLogs = listOf(AdminActivityLog("log_${System.currentTimeMillis()}", "User chat: \"$clean\"", "Just now", isAlert = true)) + state.activityLogs.take(15)
            )
        }
        publishCurrentStateToSync()
    }

    fun submitComplaint(subject: String) {
        val clean = subject.trim()
        if (clean.isEmpty()) return
        _uiState.update { state ->
            val nextId = "CMP-${450 + state.complaints.size}"
            val item = SupportComplaint(nextId, clean, "Open • Assigned", "Just now")
            state.copy(
                complaints = listOf(item) + state.complaints,
                activityLogs = listOf(AdminActivityLog("log_${System.currentTimeMillis()}", "New ticket $nextId: $clean", "Just now", isAlert = true)) + state.activityLogs.take(15),
                snackbarMessage = "Ticket $nextId created • Sent to Admin"
            )
        }
        publishCurrentStateToSync()
    }

    fun showMessage(message: String) {
        _uiState.update { it.copy(snackbarMessage = message) }
    }

    fun consumeSnackbar() {
        _uiState.update { it.copy(snackbarMessage = null) }
    }

    // ════════════════════════════════════════════════════════════════
    // LIVE ADMIN CONSOLE ACTIONS (Synced instantly with User Panel)
    // ════════════════════════════════════════════════════════════════

    fun switchAppMode(mode: AppMode) {
        _uiState.update {
            it.copy(
                appMode = mode,
                adminUnreadOrders = if (mode == AppMode.ADMIN) 0 else it.adminUnreadOrders,
                snackbarMessage = if (mode == AppMode.ADMIN) "Admin Console • Live Synced" else "Switched to User App"
            )
        }
    }

    fun selectAdminTab(tab: AdminTab) {
        _uiState.update {
            it.copy(
                adminTab = tab,
                adminUnreadOrders = if (tab == AdminTab.ORDERS) 0 else it.adminUnreadOrders
            )
        }
    }

    fun setAdminOrderFilter(filter: String) {
        _uiState.update { it.copy(selectedAdminOrderFilter = filter) }
    }

    fun selectMapTech(techId: String?) {
        _uiState.update { it.copy(selectedMapTechId = techId) }
    }

    fun openOrderOnAdminMap(bookingId: String) {
        val booking = _uiState.value.bookings.find { it.bookingId == bookingId }
        _uiState.update {
            it.copy(
                adminTab = AdminTab.MAP,
                selectedMapTechId = booking?.technicianId ?: it.selectedMapTechId
            )
        }
    }

    fun adminAssignTechnician(bookingId: String, techId: String) {
        _uiState.update { state ->
            val tech = state.technicians.find { it.id == techId } ?: return@update state
            val updated = state.bookings.map { b ->
                if (b.bookingId == bookingId) {
                    val nextStatus = if (b.status == BookingStatus.PENDING) BookingStatus.ACTIVE else b.status
                    val nextProgress = if (b.progress < 0.35f) 0.35f else b.progress
                    b.copy(
                        technicianId = tech.id,
                        status = nextStatus,
                        statusLabel = "${tech.name.substringBefore(" ")} Assigned",
                        etaText = tech.distanceText.substringAfter("• ", "ETA 20 min"),
                        progress = nextProgress,
                        milestones = b.milestones.mapIndexed { idx, ms ->
                            when (idx) {
                                0 -> ms.copy(isDone = true, isCurrent = false)
                                1 -> ms.copy(subtitle = "${tech.name} assigned by Admin", timeText = "Live", isDone = false, isCurrent = true)
                                else -> ms
                            }
                        }
                    )
                } else b
            }
            val notif = AppNotification("nt_${System.currentTimeMillis()}", "Engineer Assigned", "${tech.name} assigned to $bookingId", "Just now", true)
            val log = AdminActivityLog("log_${System.currentTimeMillis()}", "Assigned ${tech.name} → $bookingId", "Just now")
            state.copy(
                bookings = updated,
                selectedMapTechId = tech.id,
                notifications = listOf(notif) + state.notifications,
                activityLogs = listOf(log) + state.activityLogs.take(15),
                snackbarMessage = "Assigned ${tech.name} to $bookingId"
            )
        }
    }

    fun adminAdvanceBookingStatus(bookingId: String) {
        _uiState.update { state ->
            var notifText = ""
            var nextStageLabel = ""
            val updated = state.bookings.map { b ->
                if (b.bookingId != bookingId) return@map b
                val tech = state.technicians.find { it.id == b.technicianId }
                when {
                    b.status == BookingStatus.PENDING -> {
                        nextStageLabel = "Accepted & Dispatched"
                        notifText = "${b.bookingId} accepted • ${tech?.name ?: "Engineer"} is heading over"
                        b.copy(
                            status = BookingStatus.ACTIVE,
                            statusLabel = "Engineer Dispatched",
                            etaText = "22 min left",
                            progress = 0.42f,
                            milestones = b.milestones.mapIndexed { idx, ms ->
                                ms.copy(isDone = idx == 0, isCurrent = idx == 1, timeText = if (idx == 1) "Live" else ms.timeText)
                            }
                        )
                    }
                    b.status == BookingStatus.ACTIVE && b.progress < 0.72f -> {
                        nextStageLabel = "Repairing Device"
                        notifText = "${b.bookingId} diagnostics passed • Repair in progress"
                        b.copy(
                            statusLabel = "Precision Repair Live",
                            etaText = "12 min left",
                            progress = 0.75f,
                            milestones = b.milestones.mapIndexed { idx, ms ->
                                val doneIdx = (b.milestones.size - 2).coerceAtLeast(1)
                                ms.copy(isDone = idx < doneIdx, isCurrent = idx == doneIdx, timeText = if (idx == doneIdx) "Live" else ms.timeText)
                            }
                        )
                    }
                    b.status == BookingStatus.ACTIVE -> {
                        nextStageLabel = "Completed & Sealed"
                        notifText = "${b.bookingId} completed! Digital warranty seal active."
                        b.copy(
                            status = BookingStatus.COMPLETED,
                            statusLabel = "Completed • Verified",
                            etaText = "Delivered",
                            progress = 1f,
                            milestones = b.milestones.map { it.copy(isDone = true, isCurrent = false) }
                        )
                    }
                    else -> b
                }
            }
            if (nextStageLabel.isEmpty()) return@update state
            val notif = AppNotification("nt_${System.currentTimeMillis()}", "Order Update", notifText, "Just now", true)
            val log = AdminActivityLog("log_${System.currentTimeMillis()}", "$bookingId → $nextStageLabel", "Just now")
            state.copy(
                bookings = updated,
                notifications = listOf(notif) + state.notifications,
                activityLogs = listOf(log) + state.activityLogs.take(15),
                snackbarMessage = "Updated $bookingId: $nextStageLabel"
            )
        }
    }

    fun adminCancelBooking(bookingId: String) {
        _uiState.update { state ->
            val updated = state.bookings.map { b ->
                if (b.bookingId == bookingId && b.status != BookingStatus.COMPLETED) {
                    b.copy(
                        status = BookingStatus.CANCELLED,
                        statusLabel = "Cancelled by Admin",
                        etaText = "Refunded",
                        progress = 0f
                    )
                } else b
            }
            val notif = AppNotification("nt_${System.currentTimeMillis()}", "Order Cancelled", "Booking $bookingId was cancelled & refunded by Admin.", "Just now", true)
            val log = AdminActivityLog("log_${System.currentTimeMillis()}", "Cancelled order $bookingId", "Just now")
            state.copy(
                bookings = updated,
                notifications = listOf(notif) + state.notifications,
                activityLogs = listOf(log) + state.activityLogs.take(15),
                snackbarMessage = "Booking $bookingId cancelled"
            )
        }
    }

    fun adminMoveTechnicianNextStop(techId: String) {
        _uiState.update { state ->
            val tech = state.technicians.find { it.id == techId } ?: return@update state
            val assignedBooking = state.bookings.firstOrNull {
                it.technicianId == techId && (it.status == BookingStatus.ACTIVE || it.status == BookingStatus.PENDING)
            }
            val targetX = assignedBooking?.destX ?: ((tech.mapX + 0.14f) % 0.85f).coerceIn(0.15f, 0.88f)
            val targetY = assignedBooking?.destY ?: ((tech.mapY + 0.10f) % 0.80f).coerceIn(0.18f, 0.84f)
            val newX = tech.mapX + (targetX - tech.mapX) * 0.45f
            val newY = tech.mapY + (targetY - tech.mapY) * 0.45f
            val dist = kotlin.math.hypot((targetX - newX).toDouble(), (targetY - newY).toDouble())
            val arrived = dist < 0.045
            val newEta = if (arrived) "Arrived" else "ETA ${(dist * 45).toInt().coerceAtLeast(3)} min"
            val newDistKm = if (arrived) "0.1 km" else String.format("%.1f km", (dist * 8.5).coerceAtLeast(0.3))

            val updatedTechs = state.technicians.map { t ->
                if (t.id == techId) {
                    t.copy(
                        mapX = if (arrived) targetX else newX,
                        mapY = if (arrived) targetY else newY,
                        lat = assignedBooking?.destLat ?: (t.lat + 0.004),
                        lng = assignedBooking?.destLng ?: (t.lng + 0.004),
                        distanceText = "$newDistKm • $newEta",
                        areaName = if (arrived && assignedBooking != null) assignedBooking.addressArea else "En route • Live GPS"
                    )
                } else t
            }
            val updatedBookings = state.bookings.map { b ->
                if (assignedBooking != null && b.bookingId == assignedBooking.bookingId) {
                    val bump = if (arrived) 0.86f else (b.progress + 0.10f).coerceAtMost(0.84f)
                    b.copy(
                        status = BookingStatus.ACTIVE,
                        etaText = newEta,
                        statusLabel = if (arrived) "Engineer Arrived at Door" else "En Route • Live GPS",
                        progress = bump
                    )
                } else b
            }
            val log = AdminActivityLog(
                "log_${System.currentTimeMillis()}",
                "${tech.name.substringBefore(" ")} moved → $newEta${assignedBooking?.let { " (${it.bookingId})" } ?: ""}",
                "Just now"
            )
            val notif = if (assignedBooking != null) {
                AppNotification(
                    "nt_${System.currentTimeMillis()}",
                    "Live Map Update",
                    "${tech.name} is now $newDistKm away ($newEta).",
                    "Just now",
                    true
                )
            } else null

            state.copy(
                technicians = updatedTechs,
                bookings = updatedBookings,
                notifications = if (notif != null) listOf(notif) + state.notifications else state.notifications,
                activityLogs = listOf(log) + state.activityLogs.take(15),
                snackbarMessage = "${tech.name.substringBefore(" ")} GPS updated • $newEta"
            )
        }
    }

    fun adminToggleTechnicianAvailability(techId: String) {
        _uiState.update { state ->
            var label = ""
            val updated = state.technicians.map { t ->
                if (t.id == techId) {
                    val next = !t.isAvailable
                    label = "${t.name.substringBefore(" ")} is now ${if (next) "Online" else "Busy"}"
                    t.copy(isAvailable = next)
                } else t
            }
            val log = AdminActivityLog("log_${System.currentTimeMillis()}", label, "Just now")
            state.copy(
                technicians = updated,
                activityLogs = listOf(log) + state.activityLogs.take(15),
                snackbarMessage = label
            )
        }
    }

    fun adminAdjustServicePrice(serviceId: String, delta: Int) {
        _uiState.update { state ->
            var msg = ""
            val updated = state.services.map { s ->
                if (s.id == serviceId) {
                    val next = (s.startingPrice + delta).coerceIn(299, 19999)
                    msg = "${s.name}: ₹$next"
                    s.copy(startingPrice = next)
                } else s
            }
            val log = AdminActivityLog("log_${System.currentTimeMillis()}", "Price updated • $msg", "Just now")
            state.copy(
                services = updated,
                activityLogs = listOf(log) + state.activityLogs.take(15),
                snackbarMessage = "Live price synced: $msg"
            )
        }
    }

    fun adminToggleServiceEnabled(serviceId: String) {
        _uiState.update { state ->
            val next = if (serviceId in state.disabledServiceIds) {
                state.disabledServiceIds - serviceId
            } else {
                state.disabledServiceIds + serviceId
            }
            val srv = state.services.find { it.id == serviceId }
            val active = serviceId !in next
            state.copy(
                disabledServiceIds = next,
                snackbarMessage = "${srv?.name ?: "Service"} ${if (active) "Live" else "Paused"}"
            )
        }
    }

    fun adminToggleOfferEnabled(offerId: String) {
        _uiState.update { state ->
            val next = if (offerId in state.disabledOfferIds) {
                state.disabledOfferIds - offerId
            } else {
                state.disabledOfferIds + offerId
            }
            val off = state.offers.find { it.id == offerId }
            val active = offerId !in next
            state.copy(
                disabledOfferIds = next,
                snackbarMessage = "Offer ${off?.code ?: ""} ${if (active) "Active" else "Paused"}"
            )
        }
    }

    fun adminReplyToUserChat(text: String) {
        val clean = text.trim()
        if (clean.isEmpty()) return
        _uiState.update { state ->
            val reply = SupportChatMessage("adm_${state.chatMessages.size + 1}", "[Admin] $clean", false, "Now")
            val notif = AppNotification("nt_${System.currentTimeMillis()}", "Support Reply", clean, "Just now", true)
            val log = AdminActivityLog("log_${System.currentTimeMillis()}", "Replied to User Chat: \"$clean\"", "Just now")
            state.copy(
                chatMessages = state.chatMessages + reply,
                notifications = listOf(notif) + state.notifications,
                activityLogs = listOf(log) + state.activityLogs.take(15),
                snackbarMessage = "Reply sent live to User Support Chat"
            )
        }
    }

    fun adminResolveComplaint(complaintId: String) {
        _uiState.update { state ->
            val updated = state.complaints.map { c ->
                if (c.id == complaintId) c.copy(status = "Resolved by Admin", updatedAgo = "Just now") else c
            }
            val notif = AppNotification("nt_${System.currentTimeMillis()}", "Ticket Resolved", "Complaint $complaintId marked Resolved.", "Just now", true)
            val log = AdminActivityLog("log_${System.currentTimeMillis()}", "Resolved ticket $complaintId", "Just now")
            state.copy(
                complaints = updated,
                notifications = listOf(notif) + state.notifications,
                activityLogs = listOf(log) + state.activityLogs.take(15),
                snackbarMessage = "$complaintId resolved!"
            )
        }
    }
}
