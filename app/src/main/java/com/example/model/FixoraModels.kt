package com.example.model

import androidx.compose.ui.graphics.Color

enum class FixoraTab(val label: String) {
    HOME("Home"),
    SERVICES("Services"),
    BOOKINGS("Bookings"),
    OFFERS("Offers"),
    EXPERT_PORTAL("Expert"),
    PROFILE("Profile")
}

enum class AppMode {
    USER,
    ADMIN
}

enum class AdminTab(val label: String) {
    DASHBOARD("Overview"),
    ORDERS("Orders"),
    MAP("Live Map"),
    CATALOG("Catalog"),
    TEAM("Team")
}

data class AdminActivityLog(
    val id: String,
    val message: String,
    val time: String,
    val isAlert: Boolean = false
)

sealed interface FixoraDestination {
    data object Splash : FixoraDestination
    data class MainShell(val tab: FixoraTab = FixoraTab.HOME) : FixoraDestination
    data object LaptopBrands : FixoraDestination
    data class LaptopModels(val brandId: String) : FixoraDestination
    data class LaptopModelDetail(val modelId: String) : FixoraDestination
    data class Diagnosis(val modelId: String? = null) : FixoraDestination
    data class Booking(
        val preselectedServiceId: String? = null,
        val preselectedModelId: String? = null,
        val initialNote: String = ""
    ) : FixoraDestination
    data object Payment : FixoraDestination
    data class Technicians(val selectedTechId: String? = null) : FixoraDestination
    data class LiveTracking(val bookingId: String) : FixoraDestination
    data object Support : FixoraDestination
    data class SupportChat(val initialTab: String = "AI") : FixoraDestination
    data object CustomProblem : FixoraDestination
    data object ExpertApplication : FixoraDestination
    data object AllCategories : FixoraDestination
    data object Offers : FixoraDestination
}

enum class LaptopServiceKind {
    SCREEN,
    KEYBOARD,
    BATTERY,
    MOTHERBOARD,
    CHARGING_PORT,
    RAM_UPGRADE,
    SSD_UPGRADE,
    WINDOWS_INSTALL,
    CLEANING,
    HINGE,
    FAN,
    OVERHEATING
}

enum class QuickActionKind {
    LAPTOP_REPAIR,
    COMPUTER_REPAIR,
    SOFTWARE_INSTALL,
    DATA_RECOVERY,
    VIRUS_REMOVAL,
    PERFORMANCE_BOOST
}

data class QuickActionItem(
    val id: String,
    val kind: QuickActionKind,
    val title: String,
    val subtitle: String,
    val startColor: Color,
    val endColor: Color,
    val targetCategoryOrKind: String
)

data class LaptopService(
    val id: String,
    val kind: LaptopServiceKind,
    val name: String,
    val category: String,
    val shortDesc: String,
    val startingPrice: Int,
    val originalPrice: Int,
    val duration: String,
    val warrantyLabel: String,
    val accentColor: Color,
    val secondaryColor: Color,
    val imageUrl: String = "",
    val isPopular: Boolean = false,
    val isRecommended: Boolean = false
)

data class LaptopBrand(
    val id: String,
    val name: String,
    val monogram: String,
    val popularModelsText: String,
    val accentStart: Color,
    val accentEnd: Color,
    val modelCount: Int = 0,
    val imageUrl: String = ""
)

data class LaptopFinish(
    val name: String,
    val lidColor: Color,
    val deckColor: Color,
    val accentColor: Color
)

data class LaptopModel(
    val id: String,
    val brandId: String,
    val brandName: String,
    val name: String,
    val processor: String,
    val ram: String,
    val storage: String,
    val screenSize: String,
    val startingRepairPrice: Int,
    val finishes: List<LaptopFinish>,
    val imageUrl: String = "",
    val glbUrl: String = "",
    val isPopular: Boolean = false
)

enum class LaptopProblemKind(val label: String, val hotspotZone: String) {
    BROKEN_SCREEN("Broken Screen", "screen"),
    KEYBOARD("Keyboard Issue", "keyboard"),
    BATTERY("Battery Not Charging", "battery"),
    NOT_STARTING("Laptop Not Starting", "power"),
    HEATING("Heating Problem", "fan"),
    SLOW("Slow Performance", "ram"),
    BLUE_SCREEN("Blue Screen Error", "os"),
    WIFI("Wi-Fi Problem", "wifi"),
    SOUND("Sound Problem", "speaker"),
    MOTHERBOARD("Motherboard Failure", "board")
}

data class LaptopProblemInfo(
    val kind: LaptopProblemKind,
    val title: String,
    val description: String,
    val estimatedCost: Int,
    val estimatedTime: String,
    val severityTag: String,
    val accent: Color,
    val fixPoints: List<String>,
    val linkedServiceKind: LaptopServiceKind
)

enum class ServiceFulfillment(val title: String, val subtitle: String) {
    DOORSTEP("Doorstep Repair", "Engineer visits home or office"),
    WORKSHOP("Workshop Lab", "Cleanroom ESD bench for complex board work")
}

data class BookingDraft(
    val selectedServiceId: String = "",
    val selectedModelId: String = "",
    val customLaptopName: String = "",
    val problemDescription: String = "",
    val photoUris: List<String> = emptyList(),
    val fulfillment: ServiceFulfillment = ServiceFulfillment.DOORSTEP,
    val customerName: String = "",
    val customerPhone: String = "",
    val customerLat: Double = 0.0,
    val customerLng: Double = 0.0,
    val customAddress: String = "",
    val isCustomProblem: Boolean = false,
    val selectedProblems: List<String> = emptyList(),
    val dateIndex: Int = 0,
    val timeSlot: String = "11:30 AM",
    val appliedCouponCode: String? = null,
    val selectedPaymentId: String = "pay_upi"
)

enum class BookingStatus(val label: String) {
    ACTIVE("Active"),
    PENDING("Pending"),
    COMPLETED("Completed"),
    CANCELLED("Cancelled")
}

data class TrackingMilestone(
    val title: String,
    val subtitle: String,
    val timeText: String,
    val isDone: Boolean,
    val isCurrent: Boolean
)

data class LaptopBooking(
    val bookingId: String,
    val serviceName: String,
    val serviceKind: LaptopServiceKind,
    val laptopName: String,
    val brandName: String,
    val technicianId: String,
    val price: Int,
    val discount: Int,
    val status: BookingStatus,
    val statusLabel: String,
    val etaText: String,
    val progress: Float,
    val scheduledLabel: String,
    val paymentLabel: String,
    val milestones: List<TrackingMilestone>,
    val destX: Float = 0.68f,
    val destY: Float = 0.36f,
    val destLat: Double = 12.9352,
    val destLng: Double = 77.6245,
    val addressArea: String = "",
    val addressText: String = "",
    val customerName: String = "",
    val customerPhone: String = "",
    val customerLat: Double = 0.0,
    val customerLng: Double = 0.0,
    val isCustomProblem: Boolean = false,
    val selectedProblems: List<String> = emptyList(),
    val problemNote: String = "",
    val issueImageUrls: List<String> = emptyList(),
    val arrivalStatus: String = "NONE",
    val arrivalOtp: String = "",
    val expertUid: String = "",
    val workflowStage: String = "",
    val locationVerifiedDistanceM: Double = 0.0,
    val diagnosisNote: String = "",
    val estimatePriceCardId: String = "",
    val estimateIssueTitle: String = "",
    val estimatePartsCost: Int = 0,
    val estimateLabourCost: Int = 0,
    val visitChargeAdjusted: Int = 0,
    val estimateTax: Int = 0,
    val estimateTotal: Int = 0,
    val estimateNote: String = "",
    val estimateDecision: String = "NONE",
    val rejectionReason: String = "",
    val rejectionRemarks: String = "",
    val materialPausedReason: String = "",
    val materialExpectedDays: Int = 0,
    val proofImageUrls: List<String> = emptyList(),
    val proofNote: String = "",
    val invoiceNumber: String = "",
    val invoiceSubtotal: Int = 0,
    val invoiceTax: Int = 0,
    val invoiceTotal: Int = 0,
    val paymentMethodCollected: String = ""
)

data class UserPriceCard(
    val id: String,
    val issueTitle: String,
    val category: String = "Laptop Repair",
    val serviceKind: String = "SCREEN",
    val partsPrice: Int = 0,
    val labourPrice: Int = 0,
    val warrantyLabel: String = "3 Months",
    val details: String = "",
    val enabled: Boolean = true
)

object EstimateRejectionReasons {
    val options: List<Pair<String, String>> = listOf(
        "PRICE_TOO_HIGH" to "Price is too high",
        "UNDER_WARRANTY" to "Appliance is under warranty",
        "DECISION_PENDING" to "Will decide later",
        "OTHER" to "Other — enter own reason"
    )

    fun labelFor(code: String): String =
        options.firstOrNull { it.first == code }?.second ?: code
}

data class Technician(
    val id: String,
    val name: String,
    val title: String,
    val experienceYears: Int,
    val rating: Double,
    val completedRepairs: Int,
    val isAvailable: Boolean,
    val distanceText: String,
    val baseCharge: Int,
    val phone: String,
    val skills: List<String>,
    val accentStart: Color,
    val accentEnd: Color,
    val imageUrl: String = "",
    val mapX: Float = 0.32f,
    val mapY: Float = 0.42f,
    val lat: Double = 12.9716,
    val lng: Double = 77.5946,
    val areaName: String = "City Center"
)

data class OfferItem(
    val id: String,
    val code: String,
    val badge: String,
    val title: String,
    val subtitle: String,
    val discountAmount: Int,
    val minOrder: Int,
    val category: String,
    val startColor: Color,
    val endColor: Color,
    val imageUrl: String = ""
)

data class PaymentOption(
    val id: String,
    val title: String,
    val subtitle: String,
    val badge: String?,
    val accent: Color
)

data class SavedLaptop(
    val id: String,
    val modelId: String,
    val name: String,
    val specs: String,
    val warrantyText: String,
    val healthPct: Int
)

data class SavedAddress(
    val id: String,
    val label: String,
    val fullAddress: String
)

data class WarrantyCertificate(
    val id: String,
    val laptopName: String,
    val coveredService: String,
    val certNumber: String,
    val validTill: String,
    val remainingFraction: Float
)

data class SupportFaq(
    val id: String,
    val question: String,
    val answer: String
)

data class SupportComplaint(
    val id: String,
    val subject: String,
    val status: String,
    val adminLocation: String = "",
    val adminNote: String = "",
    val approved: Boolean = false,
    val updatedAgo: String
)

data class SupportChatMessage(
    val id: String,
    val text: String,
    val isFromUser: Boolean,
    val time: String
)

data class AppNotification(
    val id: String,
    val title: String,
    val body: String,
    val timeAgo: String,
    val isUnread: Boolean
)

data class HomeBanner(
    val id: String,
    val title: String = "",
    val subtitle: String = "",
    val mediaType: String = "IMAGE",
    val mediaUrl: String,
    val bgImageUrl: String = "",
    val bgColorHex: String = "",
    val ctaLabel: String = "",
    val order: Int = 0
)

data class QuickCategoryItem(
    val id: String,
    val name: String,
    val subtitle: String = "",
    val iconUrl: String = "",
    val targetKind: String = "SCREEN",
    val order: Int = 0
)

data class WhyChooseItem(
    val id: String,
    val title: String,
    val subtitle: String = "",
    val imageUrl: String = "",
    val order: Int = 0
)

data class DynamicLaptopProblem(
    val id: String,
    val title: String,
    val description: String = "",
    val severityTag: String = "Medium",
    val estimatedTime: String = "45 min",
    val estimatedCost: Int = 0,
    val linkedServiceKind: String = "SCREEN",
    val fixPoints: List<String> = emptyList(),
    val hotspotZone: String = "screen"
)

data class WarrantyOffer(
    val id: String,
    val title: String,
    val subtitle: String = "",
    val badge: String = "WARRANTY",
    val durationLabel: String = "",
    val price: Int = 0,
    val imageUrl: String = ""
)

data class AiConfigCloud(
    val enabled: Boolean = true,
    val welcomeMessage: String = "Namaste! Main ARU AI Support hoon. Apni laptop problem pucho!",
    val systemPrompts: List<String> = emptyList()
)

data class ExpertProfile(
    val userId: String,
    val displayName: String,
    val email: String = "",
    val phone: String = "",
    val specialty: String = "",
    val experienceYears: Int = 0,
    val bio: String = "",
    val areaName: String = "",
    val lat: Double = 26.9124,
    val lng: Double = 75.7873,
    val photoUrl: String = "",
    val status: String = "PENDING"
)
