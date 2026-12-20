package com.example.viewmodel

import androidx.lifecycle.ViewModel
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
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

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
    val snackbarMessage: String? = null
) {
    val currentDestination: FixoraDestination
        get() = backStack.lastOrNull() ?: FixoraDestination.MainShell(FixoraTab.HOME)

    val currentTab: FixoraTab
        get() = (currentDestination as? FixoraDestination.MainShell)?.tab ?: FixoraTab.HOME

    val unreadCount: Int
        get() = notifications.count { it.isUnread }

    val hasActiveBooking: Boolean
        get() = bookings.any { it.status == BookingStatus.ACTIVE }
}

class FixoraViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(FixoraUiState())
    val uiState: StateFlow<FixoraUiState> = _uiState.asStateFlow()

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
        val newBooking = LaptopBooking(
            bookingId = newId,
            serviceName = service.name,
            serviceKind = service.kind,
            laptopName = model.name,
            brandName = model.brandName,
            technicianId = tech.id,
            price = total,
            discount = discount,
            status = BookingStatus.ACTIVE,
            statusLabel = "Confirmed • Tech Assigned",
            etaText = tech.distanceText.substringAfter("• ", "ETA 25 min"),
            progress = 0.25f,
            scheduledLabel = "$dateLabel • ${draft.timeSlot}",
            paymentLabel = if (payment.id == "pay_cash") "Cash After Repair" else "Paid via ${payment.title}",
            milestones = listOf(
                TrackingMilestone("Booking Confirmed", "$newId locked with OEM parts", "Just now", true, false),
                TrackingMilestone("Technician Assigned", "${tech.name} preparing ESD kit", "Live", false, true),
                TrackingMilestone("Doorstep Diagnostics", "36-point thermal & hardware check", "Upcoming", false, false),
                TrackingMilestone("Precision Repair", "${service.name} (${service.duration})", "Upcoming", false, false),
                TrackingMilestone("Quality & Warranty Seal", "${service.warrantyLabel} digital certificate", "Upcoming", false, false)
            )
        )
        _uiState.update {
            it.copy(
                bookings = listOf(newBooking) + it.bookings,
                loyaltyPoints = it.loyaltyPoints + 200,
                paymentConfirmedBookingId = newId,
                selectedBookingFilter = BookingStatus.ACTIVE,
                bookingDraft = draft.copy(problemDescription = "", photoUris = emptyList()),
                snackbarMessage = "Booking $newId confirmed • +200 pts earned"
            )
        }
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
            state.copy(bookings = updated, snackbarMessage = "Booking $bookingId cancelled")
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
    }

    fun togglePrime() {
        _uiState.update {
            val next = !it.primeActive
            it.copy(
                primeActive = next,
                snackbarMessage = if (next) "FIXORA Care+ Prime activated" else "Prime paused"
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
                "Every FIXORA repair includes a digital warranty certificate visible under Profile → Warranty."
            clean.contains("track", ignoreCase = true) || clean.contains("booking", ignoreCase = true) ->
                "Your active booking FXL-2026-4918 is currently at 72% completion with Rohan (~18 min left)."
            else ->
                "Got it! I've noted '$clean'. A senior laptop specialist can inspect your device at home in 45 min."
        }
        _uiState.update { state ->
            val userMsg = SupportChatMessage("u_${state.chatMessages.size + 1}", clean, true, "Now")
            val botMsg = SupportChatMessage("b_${state.chatMessages.size + 2}", replyText, false, "Now")
            state.copy(chatMessages = state.chatMessages + userMsg + botMsg)
        }
    }

    fun submitComplaint(subject: String) {
        val clean = subject.trim()
        if (clean.isEmpty()) return
        _uiState.update { state ->
            val nextId = "CMP-${450 + state.complaints.size}"
            val item = SupportComplaint(nextId, clean, "Open • Assigned", "Just now")
            state.copy(
                complaints = listOf(item) + state.complaints,
                snackbarMessage = "Ticket $nextId created • We'll respond shortly"
            )
        }
    }

    fun showMessage(message: String) {
        _uiState.update { it.copy(snackbarMessage = message) }
    }

    fun consumeSnackbar() {
        _uiState.update { it.copy(snackbarMessage = null) }
    }
}
