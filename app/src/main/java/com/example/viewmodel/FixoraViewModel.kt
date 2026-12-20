package com.example.viewmodel

import androidx.lifecycle.ViewModel
import com.example.model.AppNotification
import com.example.model.BookingDraft
import com.example.model.BookingTimelineStep
import com.example.model.DiagnosisArea
import com.example.model.FixoraDestination
import com.example.model.FixoraSeedData
import com.example.model.FixoraTab
import com.example.model.OfferCoupon
import com.example.model.RepairBooking
import com.example.model.ServiceCategory
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlin.random.Random

data class FixoraUiState(
    val destinationStack: List<FixoraDestination> = listOf(FixoraDestination.Splash),
    val selectedTab: FixoraTab = FixoraTab.HOME,
    val selectedLocation: String = FixoraSeedData.availableLocations.first(),
    val searchQuery: String = "",
    val selectedServiceFilter: String = "All",
    val selectedDiagnosisArea: DiagnosisArea = DiagnosisArea.DISPLAY,
    val bookingDraft: BookingDraft = BookingDraft(),
    val bookingConfirmedId: String? = null,
    val bookings: List<RepairBooking> = FixoraSeedData.initialBookings,
    val notifications: List<AppNotification> = FixoraSeedData.notifications,
    val loyaltyPoints: Int = 2480,
    val isPrimeMember: Boolean = false,
    val copiedCouponCode: String? = null,
    val toastMessage: String? = null,
    val doorstepAlertsEnabled: Boolean = true,
    val hapticsEnabled: Boolean = true,
    val ambientGlowEnabled: Boolean = true,
    val userName: String = "Aarav Kapoor",
    val userEmail: String = "aarav.kapoor@fixora.tech",
    val userPhone: String = "+1 (415) 555-0198"
) {
    val currentDestination: FixoraDestination
        get() = destinationStack.lastOrNull() ?: FixoraDestination.MainShell(FixoraTab.HOME)

    val unreadNotificationCount: Int
        get() = notifications.count { it.isUnread }

    val activeBooking: RepairBooking?
        get() = bookings.firstOrNull { it.isActive }
}

class FixoraViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(FixoraUiState())
    val uiState: StateFlow<FixoraUiState> = _uiState.asStateFlow()

    val services = FixoraSeedData.services
    val brands = FixoraSeedData.brands
    val models = FixoraSeedData.models
    val diagnosisParts = FixoraSeedData.diagnosisParts
    val technicians = FixoraSeedData.technicians
    val coupons = FixoraSeedData.coupons
    val savedDevices = FixoraSeedData.savedDevices
    val savedAddresses = FixoraSeedData.savedAddresses
    val paymentMethods = FixoraSeedData.paymentMethods
    val warranties = FixoraSeedData.warranties

    fun finishSplash() {
        _uiState.update {
            it.copy(destinationStack = listOf(FixoraDestination.Onboarding))
        }
    }

    fun completeOnboarding() {
        _uiState.update {
            it.copy(
                destinationStack = listOf(FixoraDestination.MainShell(FixoraTab.HOME)),
                selectedTab = FixoraTab.HOME
            )
        }
    }

    fun selectTab(tab: FixoraTab) {
        _uiState.update {
            it.copy(
                selectedTab = tab,
                destinationStack = listOf(FixoraDestination.MainShell(tab))
            )
        }
    }

    fun navigateTo(destination: FixoraDestination) {
        _uiState.update { state ->
            when (destination) {
                is FixoraDestination.BookingFlow -> {
                    val model = models.find { it.id == destination.preselectedModelId } ?: models.first()
                    state.copy(
                        destinationStack = state.destinationStack + destination,
                        bookingConfirmedId = null,
                        bookingDraft = state.bookingDraft.copy(
                            step = 1,
                            selectedServiceId = destination.preselectedServiceId ?: state.bookingDraft.selectedServiceId,
                            selectedModelId = model.id,
                            selectedColorName = model.colors.firstOrNull()?.name ?: "Obsidian Black",
                            selectedStorage = model.storageVariants.firstOrNull() ?: "256 GB",
                            issueDescription = destination.initialNote.ifBlank { state.bookingDraft.issueDescription }
                        )
                    )
                }
                is FixoraDestination.Diagnosis -> {
                    state.copy(
                        destinationStack = state.destinationStack + destination
                    )
                }
                else -> state.copy(destinationStack = state.destinationStack + destination)
            }
        }
    }

    fun popBack() {
        _uiState.update { state ->
            if (state.destinationStack.size > 1) {
                state.copy(
                    destinationStack = state.destinationStack.dropLast(1),
                    bookingConfirmedId = null
                )
            } else {
                state
            }
        }
    }

    fun updateLocation(location: String) {
        _uiState.update {
            it.copy(selectedLocation = location, toastMessage = "Location set to $location")
        }
    }

    fun updateSearchQuery(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
    }

    fun updateServiceFilter(filter: String) {
        _uiState.update { it.copy(selectedServiceFilter = filter) }
    }

    fun selectDiagnosisArea(area: DiagnosisArea) {
        _uiState.update { it.copy(selectedDiagnosisArea = area) }
    }

    fun markNotificationsRead() {
        _uiState.update { state ->
            state.copy(notifications = state.notifications.map { it.copy(isUnread = false) })
        }
    }

    fun clearToast() {
        _uiState.update { it.copy(toastMessage = null) }
    }

    fun showToast(message: String) {
        _uiState.update { it.copy(toastMessage = message) }
    }

    // --- Booking flow actions ---
    fun setBookingStep(step: Int) {
        val clamped = step.coerceIn(1, 7)
        _uiState.update { it.copy(bookingDraft = it.bookingDraft.copy(step = clamped)) }
    }

    fun updateBookingDraft(transform: (BookingDraft) -> BookingDraft) {
        _uiState.update { it.copy(bookingDraft = transform(it.bookingDraft)) }
    }

    fun toggleIssueTag(tag: String) {
        _uiState.update { state ->
            val current = state.bookingDraft.issueTags
            val next = if (tag in current) current - tag else current + tag
            state.copy(bookingDraft = state.bookingDraft.copy(issueTags = next))
        }
    }

    fun addBookingPhotos(uris: List<String>) {
        if (uris.isEmpty()) return
        _uiState.update { state ->
            val merged = (state.bookingDraft.photoUris + uris).distinct().take(4)
            state.copy(bookingDraft = state.bookingDraft.copy(photoUris = merged))
        }
    }

    fun removeBookingPhoto(uri: String) {
        _uiState.update { state ->
            state.copy(
                bookingDraft = state.bookingDraft.copy(
                    photoUris = state.bookingDraft.photoUris.filterNot { it == uri }
                )
            )
        }
    }

    fun applyCoupon(code: String) {
        val match = coupons.find { it.code.equals(code.trim(), ignoreCase = true) }
        if (match != null) {
            _uiState.update {
                it.copy(
                    bookingDraft = it.bookingDraft.copy(appliedCouponCode = match.code),
                    copiedCouponCode = match.code,
                    toastMessage = "Coupon ${match.code} applied (-$${match.discountAmount})"
                )
            }
        } else {
            _uiState.update {
                it.copy(toastMessage = "Code not recognized. Try FIXORA30 or CYBER20.")
            }
        }
    }

    fun computeBookingEstimate(draft: BookingDraft): Triple<Int, Int, Int> {
        val service: ServiceCategory = services.find { it.id == draft.selectedServiceId } ?: services.first()
        val model = models.find { it.id == draft.selectedModelId } ?: models.first()
        val subtotal = maxOf(service.startingPrice, (service.startingPrice * 0.6f + model.startingRepairPrice * 0.4f).toInt())
        val coupon = coupons.find { it.code == draft.appliedCouponCode }
        val discount = if (coupon != null && subtotal >= coupon.minSpend) coupon.discountAmount else 0
        return Triple(subtotal, discount, (subtotal - discount).coerceAtLeast(19))
    }

    fun confirmBooking() {
        val state = _uiState.value
        val draft = state.bookingDraft
        val service = services.find { it.id == draft.selectedServiceId } ?: services.first()
        val model = models.find { it.id == draft.selectedModelId } ?: models.first()
        val (subtotal, discount, finalTotal) = computeBookingEstimate(draft)
        val newId = "FXR-2026-${Random.nextInt(1000, 9999)}"
        val datePair = FixoraSeedData.bookingDates.getOrNull(draft.selectedDateIndex) ?: FixoraSeedData.bookingDates.first()
        val assignedTech = technicians.first()
        val newBooking = RepairBooking(
            bookingId = newId,
            serviceName = "${service.name} • ${service.shortTag}",
            serviceKind = service.kind,
            modelName = model.name,
            brandName = model.brandName,
            fulfillment = draft.fulfillment,
            statusLabel = "Technician Dispatching",
            progressFraction = 0.25f,
            etaText = "ETA 35 min",
            technicianId = assignedTech.id,
            totalAmount = subtotal,
            discountAmount = discount,
            paymentStatus = "Authorized • $$finalTotal",
            paymentMethod = "Apple Pay / Card",
            scheduledLabel = "${datePair.first}, ${datePair.second} • ${draft.selectedTimeSlot}",
            isActive = true,
            timeline = listOf(
                BookingTimelineStep("Booking Confirmed", "OEM module locked at hub", "Just now", true, false),
                BookingTimelineStep("Technician Assigned", "${assignedTech.name} reviewing diagnostics", "In progress", false, true),
                BookingTimelineStep("36-Point Diagnostics", "Automated sensor & board check", "Upcoming", false, false),
                BookingTimelineStep("Precision Repair", "${service.turnaroundMinutes} cleanroom service", "Upcoming", false, false),
                BookingTimelineStep("Quality & Warranty Seal", "${service.warrantyMonths}-month digital certificate", "Upcoming", false, false)
            )
        )

        _uiState.update {
            it.copy(
                bookings = listOf(newBooking) + it.bookings,
                bookingConfirmedId = newId,
                loyaltyPoints = it.loyaltyPoints + 150,
                toastMessage = "Booking $newId confirmed! +150 pts earned."
            )
        }
    }

    fun openBookingInTracker() {
        _uiState.update {
            it.copy(
                selectedTab = FixoraTab.BOOKINGS,
                destinationStack = listOf(FixoraDestination.MainShell(FixoraTab.BOOKINGS)),
                bookingConfirmedId = null
            )
        }
    }

    // --- Offers & Profile ---
    fun redeemPointsForCoupon(cost: Int, coupon: OfferCoupon) {
        _uiState.update { state ->
            if (state.loyaltyPoints < cost) {
                state.copy(toastMessage = "Need ${cost - state.loyaltyPoints} more points to unlock.")
            } else {
                state.copy(
                    loyaltyPoints = state.loyaltyPoints - cost,
                    copiedCouponCode = coupon.code,
                    bookingDraft = state.bookingDraft.copy(appliedCouponCode = coupon.code),
                    toastMessage = "${coupon.code} unlocked & ready for booking!"
                )
            }
        }
    }

    fun togglePrimeMembership() {
        _uiState.update { state ->
            val next = !state.isPrimeMember
            state.copy(
                isPrimeMember = next,
                toastMessage = if (next) "FIXORA Prime activated (Prototype Preview)" else "Prime preview disabled"
            )
        }
    }

    fun toggleDoorstepAlerts(enabled: Boolean) {
        _uiState.update { it.copy(doorstepAlertsEnabled = enabled) }
    }

    fun toggleHaptics(enabled: Boolean) {
        _uiState.update { it.copy(hapticsEnabled = enabled) }
    }

    fun toggleAmbientGlow(enabled: Boolean) {
        _uiState.update { it.copy(ambientGlowEnabled = enabled) }
    }
}
