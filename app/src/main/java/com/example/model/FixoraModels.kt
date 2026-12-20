package com.example.model

import androidx.compose.ui.graphics.Color

enum class FixoraTab(val label: String) {
    HOME("Home"),
    SERVICES("Services"),
    BOOKINGS("Bookings"),
    OFFERS("Offers"),
    PROFILE("Profile")
}

sealed interface FixoraDestination {
    data object Splash : FixoraDestination
    data object Onboarding : FixoraDestination
    data class MainShell(val tab: FixoraTab = FixoraTab.HOME) : FixoraDestination
    data class BrandModels(val brandId: String) : FixoraDestination
    data class ModelDetail(val modelId: String) : FixoraDestination
    data class Diagnosis(val modelId: String? = null) : FixoraDestination
    data class BookingFlow(
        val preselectedServiceId: String? = null,
        val preselectedModelId: String? = null,
        val initialNote: String = ""
    ) : FixoraDestination
    data class TechnicianDetail(val technicianId: String) : FixoraDestination
}

enum class ServiceKind {
    DISPLAY,
    BATTERY,
    CHARGING,
    CAMERA,
    SPEAKER,
    WATER_DAMAGE,
    MOTHERBOARD,
    SOFTWARE
}

data class ServiceCategory(
    val id: String,
    val kind: ServiceKind,
    val name: String,
    val shortTag: String,
    val description: String,
    val startingPrice: Int,
    val turnaroundMinutes: String,
    val warrantyMonths: Int,
    val accentHex: Color,
    val secondaryHex: Color,
    val highlights: List<String>
)

data class PhoneBrand(
    val id: String,
    val name: String,
    val monogram: String,
    val tagline: String,
    val accentColor: Color,
    val modelCount: Int
)

data class DeviceColorOption(
    val name: String,
    val chassisHex: Color,
    val edgeHighlight: Color
)

data class PhoneModel(
    val id: String,
    val brandId: String,
    val brandName: String,
    val name: String,
    val releaseYear: String,
    val displaySpec: String,
    val chipset: String,
    val batterySpec: String,
    val cameraSpec: String,
    val startingRepairPrice: Int,
    val colors: List<DeviceColorOption>,
    val storageVariants: List<String>,
    val isPopular: Boolean = false
)

enum class DiagnosisArea(val label: String) {
    DISPLAY("Display"),
    CAMERA("Camera"),
    BATTERY("Battery"),
    CHARGING_PORT("Charging Port"),
    SPEAKER("Speaker"),
    BACK_PANEL("Back Panel")
}

data class DiagnosisPart(
    val area: DiagnosisArea,
    val title: String,
    val problemDescription: String,
    val estimatedCost: Int,
    val estimatedTime: String,
    val severityLabel: String,
    val recommendations: List<String>,
    val linkedServiceId: String
)

enum class RepairFulfillment(val title: String, val subtitle: String, val fee: Int) {
    DOORSTEP(
        "Doorstep Express",
        "Certified van arrives at your location in 45 min",
        0
    ),
    SERVICE_CENTRE(
        "FIXORA Flagship Lab",
        "Zero-dust micro-soldering cleanroom nearby",
        0
    )
}

data class BookingDraft(
    val step: Int = 1,
    val selectedServiceId: String = "srv_display",
    val selectedModelId: String = "mdl_ip16pm",
    val selectedColorName: String = "Desert Titanium",
    val selectedStorage: String = "256 GB",
    val issueDescription: String = "",
    val issueTags: Set<String> = emptySet(),
    val photoUris: List<String> = emptyList(),
    val fulfillment: RepairFulfillment = RepairFulfillment.DOORSTEP,
    val selectedDateIndex: Int = 0,
    val selectedTimeSlot: String = "11:30 AM",
    val appliedCouponCode: String? = null
)

data class BookingTimelineStep(
    val title: String,
    val subtitle: String,
    val timestamp: String,
    val isDone: Boolean,
    val isCurrent: Boolean
)

data class RepairBooking(
    val bookingId: String,
    val serviceName: String,
    val serviceKind: ServiceKind,
    val modelName: String,
    val brandName: String,
    val fulfillment: RepairFulfillment,
    val statusLabel: String,
    val progressFraction: Float,
    val etaText: String,
    val technicianId: String,
    val totalAmount: Int,
    val discountAmount: Int,
    val paymentStatus: String,
    val paymentMethod: String,
    val scheduledLabel: String,
    val timeline: List<BookingTimelineStep>,
    val isActive: Boolean = true
)

data class Technician(
    val id: String,
    val name: String,
    val role: String,
    val experienceYears: Int,
    val rating: Double,
    val completedRepairs: Int,
    val isAvailableNow: Boolean,
    val distanceText: String,
    val phoneNumber: String,
    val bio: String,
    val skills: List<String>,
    val badgeColor: Color
)

data class OfferCoupon(
    val id: String,
    val code: String,
    val badge: String,
    val title: String,
    val subtitle: String,
    val discountAmount: Int,
    val minSpend: Int,
    val validUntil: String,
    val accentStart: Color,
    val accentEnd: Color
)

data class SavedDevice(
    val id: String,
    val modelId: String,
    val modelName: String,
    val brandName: String,
    val storage: String,
    val colorName: String,
    val healthPercent: Int,
    val warrantyStatus: String
)

data class SavedAddress(
    val id: String,
    val label: String,
    val addressLine: String,
    val isDefault: Boolean
)

data class PaymentMethodItem(
    val id: String,
    val label: String,
    val maskedDetail: String,
    val isDefault: Boolean
)

data class WarrantyCard(
    val id: String,
    val deviceName: String,
    val serviceCovered: String,
    val certificateId: String,
    val expiresOn: String,
    val remainingFraction: Float
)

data class AppNotification(
    val id: String,
    val title: String,
    val body: String,
    val timeAgo: String,
    val isUnread: Boolean
)
