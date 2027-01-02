package com.example.admin.model

const val SUPER_ADMIN_EMAIL = "buildolive4@gmail.com"
val SUPER_ADMIN_EMAILS = setOf(
    "buildolive4@gmail.com",
    "aruitsolutions@gmail.com"
)
fun isSuperAdminEmail(email: String?): Boolean =
    email != null && SUPER_ADMIN_EMAILS.any { it.equals(email.trim(), ignoreCase = true) }

enum class AdminTab(val label: String) {
    DASHBOARD("Overview"),
    ORDERS("Orders"),
    MAP("Live Map"),
    CATALOG("Control"),
    TEAM("Team")
}

enum class AdminRole {
    CHECKING,
    SUPER_ADMIN,
    CO_ADMIN,
    PENDING_UNLOCK
}

enum class CatalogSection(val label: String) {
    HOME("Home"),
    SERVICES("Services"),
    PRICE_CARDS("Price Card"),
    BRANDS("Brands"),
    MODELS("Models"),
    OFFERS("Deals"),
    WARRANTY("Warranty"),
    PROBLEMS("Problems"),
    SUPPORT("Support & AI"),
    EXPERTS("Experts")
}

data class AdminPermissions(
    val canOrders: Boolean = true,
    val canCatalog: Boolean = true,
    val canSupport: Boolean = true,
    val canExperts: Boolean = true,
    val canMap: Boolean = true,
    val canHome: Boolean = true
)

data class CityHubPreset(
    val name: String,
    val mapX: Float,
    val mapY: Float,
    val lat: Double,
    val lng: Double
)

object AdminHubPresets {
    val hubs = listOf(
        CityHubPreset("Jaipur Hub", 0.50f, 0.45f, 26.9124, 75.7873),
        CityHubPreset("Delhi Central", 0.44f, 0.28f, 28.6139, 77.2090),
        CityHubPreset("Mumbai West", 0.26f, 0.62f, 19.0760, 72.8777),
        CityHubPreset("Bengaluru Hub", 0.52f, 0.72f, 12.9716, 77.5946),
        CityHubPreset("Hyderabad Hub", 0.56f, 0.60f, 17.3850, 78.4867),
        CityHubPreset("Pune Hub", 0.34f, 0.64f, 18.5204, 73.8567)
    )
}

data class AdminBooking(
    val bookingId: String,
    val userId: String = "",
    val customerName: String = "",
    val customerPhone: String = "",
    val customerLat: Double = 0.0,
    val customerLng: Double = 0.0,
    val serviceName: String,
    val laptopName: String,
    val technicianId: String,
    val price: Int,
    val status: String,
    val statusLabel: String,
    val etaText: String,
    val progress: Float,
    val destX: Float,
    val destY: Float,
    val destLat: Double,
    val destLng: Double,
    val addressArea: String,
    val addressText: String = "",
    val problemNote: String = "",
    val issueImageUrls: List<String> = emptyList(),
    val isCustomProblem: Boolean = false,
    val selectedProblems: List<String> = emptyList(),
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
    val commissionPercent: Int = 0,
    val commissionAmount: Int = 0,
    val partnerNetEarning: Int = 0,
    val estimateDecision: String = "NONE",
    val rejectionReason: String = "",
    val rejectionRemarks: String = "",
    val materialPausedReason: String = "",
    val materialExpectedDays: Int = 0,
    val proofImageUrls: List<String> = emptyList(),
    val invoiceNumber: String = "",
    val invoiceTotal: Int = 0,
    val paymentMethodCollected: String = "",
    val milestonesJson: String = "[]"
)

data class AdminPriceCard(
    val id: String = "",
    val issueTitle: String,
    val category: String = "Display",
    val serviceKind: String = "SCREEN",
    val partsPrice: Int = 1800,
    val labourPrice: Int = 499,
    val warrantyLabel: String = "6 Months Warranty",
    val details: String = "",
    val enabled: Boolean = true
)

data class AdminTechnician(
    val id: String,
    val name: String,
    val title: String,
    val experienceYears: Int = 5,
    val rating: Double = 4.9,
    val completedRepairs: Int = 0,
    val isAvailable: Boolean = true,
    val distanceText: String = "Ready • ETA 20 min",
    val baseCharge: Int = 199,
    val phone: String = "",
    val imageUrl: String = "",
    val skills: List<String> = listOf("Laptop", "Diagnostics"),
    val mapX: Float = 0.50f,
    val mapY: Float = 0.45f,
    val lat: Double = 26.9124,
    val lng: Double = 75.7873,
    val areaName: String = "Central Hub"
)

data class AdminService(
    val id: String,
    val name: String,
    val category: String = "Hardware",
    val kind: String = "SCREEN",
    val shortDesc: String = "",
    val price: Int,
    val originalPrice: Int = price + 600,
    val duration: String = "45 min",
    val warrantyLabel: String = "12 Mo",
    val imageUrl: String = "",
    val isPopular: Boolean = false,
    val isRecommended: Boolean = false,
    val enabled: Boolean = true
)

data class AdminBrand(
    val id: String,
    val name: String,
    val monogram: String,
    val popularModelsText: String = "",
    val imageUrl: String = "",
    val accentIndex: Int = 0
)

data class AdminModel(
    val id: String,
    val brandId: String,
    val brandName: String,
    val name: String,
    val processor: String = "Intel / Apple Silicon",
    val ram: String = "16 GB",
    val storage: String = "512 GB NVMe",
    val screenSize: String = "14\"",
    val startingRepairPrice: Int = 1499,
    val imageUrl: String = "",
    val glbUrl: String = "",
    val finishes: List<String> = emptyList(),
    val isPopular: Boolean = true
)

data class AdminOffer(
    val id: String,
    val code: String,
    val badge: String = "DEAL",
    val title: String,
    val subtitle: String = "",
    val category: String = "Repair",
    val enabled: Boolean = true,
    val discountAmount: Int = 500,
    val minOrder: Int = 999,
    val imageUrl: String = ""
)

data class AdminHomeBanner(
    val id: String,
    val title: String = "",
    val subtitle: String = "",
    val mediaType: String = "IMAGE", // IMAGE or GLB_3D
    val mediaUrl: String,
    val bgImageUrl: String = "",
    val bgColorHex: String = "",
    val ctaLabel: String = "Book Now",
    val order: Int = 0,
    val enabled: Boolean = true
)

data class AdminQuickCategory(
    val id: String,
    val name: String,
    val subtitle: String = "",
    val iconUrl: String = "",
    val targetKind: String = "SCREEN",
    val order: Int = 0,
    val enabled: Boolean = true
)

data class AdminWhyChooseUs(
    val id: String,
    val title: String,
    val subtitle: String = "",
    val imageUrl: String = "",
    val order: Int = 0,
    val enabled: Boolean = true
)

data class AdminLaptopProblem(
    val id: String,
    val title: String,
    val description: String = "",
    val severityTag: String = "Medium",
    val estimatedTime: String = "45 min",
    val estimatedCost: Int = 499,
    val linkedServiceKind: String = "SCREEN",
    val fixPoints: List<String> = emptyList(),
    val hotspotZone: String = "screen",
    val enabled: Boolean = true
)

data class AdminWarrantyOffer(
    val id: String,
    val title: String,
    val subtitle: String = "",
    val badge: String = "WARRANTY",
    val durationLabel: String = "6 Months",
    val price: Int = 0,
    val imageUrl: String = "",
    val enabled: Boolean = true
)

data class AdminFaq(
    val id: String,
    val question: String,
    val answer: String,
    val order: Int = 0,
    val enabled: Boolean = true
)

data class AdminAiConfig(
    val enabled: Boolean = true,
    val welcomeMessage: String = "Namaste! Main ARU AI Support hoon. Apni laptop problem pucho!",
    val systemPrompts: List<String> = emptyList()
)

data class AdminExpertApplication(
    val userId: String,
    val displayName: String,
    val email: String = "",
    val phone: String = "",
    val specialty: String = "",
    val experienceYears: Int = 1,
    val bio: String = "",
    val areaName: String = "",
    val lat: Double = 26.9124,
    val lng: Double = 75.7873,
    val photoUrl: String = "",
    val status: String = "PENDING"
)

data class AdminExpertLocation(
    val userId: String,
    val displayName: String,
    val areaName: String = "",
    val lat: Double = 26.9124,
    val lng: Double = 75.7873,
    val isOnTrip: Boolean = false,
    val activeBookingId: String = "",
    val updatedAtMillis: Long = 0L
)

data class AdminCallSession(
    val callId: String,
    val callerUid: String,
    val callerName: String,
    val expertUid: String,
    val expertName: String,
    val offerSdp: String,
    val answerSdp: String,
    val callerIce: List<String>,
    val calleeIce: List<String>,
    val status: String
)

data class AdminCustomerProfile(
    val userId: String,
    val displayName: String,
    val email: String = "",
    val phone: String = "",
    val savedAddress: String = "",
    val cityName: String = "",
    val photoUrl: String = ""
)

data class AdminCoAdminInvite(
    val inviteHash: String,
    val displayName: String,
    val active: Boolean,
    val createdByEmail: String,
    val perms: AdminPermissions = AdminPermissions(),
    val areaName: String = "",
    val serviceLat: Double = 26.9124,
    val serviceLng: Double = 75.7873,
    val serviceRadiusKm: Double = 10.0
)

data class AdminMemberRecord(
    val uid: String,
    val email: String,
    val displayName: String,
    val role: String,
    val inviteHash: String,
    val active: Boolean,
    val perms: AdminPermissions = AdminPermissions(),
    val areaName: String = "",
    val serviceLat: Double = 26.9124,
    val serviceLng: Double = 75.7873,
    val serviceRadiusKm: Double = 10.0
)

data class AdminComplaint(
    val id: String,
    val userId: String = "",
    val subject: String,
    val status: String,
    val adminLocation: String = "",
    val adminNote: String = "",
    val approved: Boolean = false,
    val updatedAgo: String
)

data class AdminChatMsg(
    val id: String,
    val userId: String = "",
    val text: String,
    val isFromUser: Boolean,
    val time: String
)

data class AdminLog(
    val id: String,
    val message: String,
    val time: String,
    val isAlert: Boolean = false
)

data class AdminStorefrontConfig(
    val storeName: String = "ARU",
    val tagline: String = "Doorstep Laptop Care",
    val supportPhone: String = "",
    val whatsappNumber: String = "",
    val whatsappNumbers: List<String> = emptyList(), // "Label|Number"
    val gstImageUrl: String = "",
    val customProblemFee: Int = 199,
    val commissionPercent: Int = 20,
    val defaultVisitCharge: Int = 199,
    val serviceAreas: List<String> = emptyList()
)

data class AdminUiState(
    val tab: AdminTab = AdminTab.DASHBOARD,
    val catalogSection: CatalogSection = CatalogSection.HOME,
    val orderFilter: String = "All",
    val selectedTechId: String? = null,
    val activeChatUserId: String? = null,
    val isConnectedToUserApp: Boolean = false,
    val connectionError: String? = null,
    val adminUid: String = "",
    val adminEmail: String = "",
    val adminDisplayName: String = "",
    val adminRole: AdminRole = AdminRole.CHECKING,
    val myPermissions: AdminPermissions = AdminPermissions(),
    val isUnlockingCoAdmin: Boolean = false,
    val coAdminUnlockError: String? = null,
    val storefront: AdminStorefrontConfig = AdminStorefrontConfig(),
    val aiConfig: AdminAiConfig = AdminAiConfig(),
    val bookings: List<AdminBooking> = emptyList(),
    val technicians: List<AdminTechnician> = emptyList(),
    val services: List<AdminService> = emptyList(),
    val priceCards: List<AdminPriceCard> = emptyList(),
    val brands: List<AdminBrand> = emptyList(),
    val models: List<AdminModel> = emptyList(),
    val offers: List<AdminOffer> = emptyList(),
    val homeBanners: List<AdminHomeBanner> = emptyList(),
    val quickCategories: List<AdminQuickCategory> = emptyList(),
    val whyChooseUs: List<AdminWhyChooseUs> = emptyList(),
    val laptopProblems: List<AdminLaptopProblem> = emptyList(),
    val warrantyOffers: List<AdminWarrantyOffer> = emptyList(),
    val faqs: List<AdminFaq> = emptyList(),
    val expertApplications: List<AdminExpertApplication> = emptyList(),
    val expertLocations: List<AdminExpertLocation> = emptyList(),
    val activeCall: AdminCallSession? = null,
    val customers: List<AdminCustomerProfile> = emptyList(),
    val coAdminInvites: List<AdminCoAdminInvite> = emptyList(),
    val coAdmins: List<AdminMemberRecord> = emptyList(),
    val complaints: List<AdminComplaint> = emptyList(),
    val chats: List<AdminChatMsg> = emptyList(),
    val logs: List<AdminLog> = emptyList(),
    val unreadOrders: Int = 0,
    val snackbarMessage: String? = null
) {
    val isSuperAdmin: Boolean
        get() = adminRole == AdminRole.SUPER_ADMIN

    val isAdminAuthorized: Boolean
        get() = adminRole == AdminRole.SUPER_ADMIN || adminRole == AdminRole.CO_ADMIN

    fun can(check: (AdminPermissions) -> Boolean): Boolean =
        isSuperAdmin || check(myPermissions)

    val todayRevenue: Int
        get() = bookings.filter { it.status == "ACTIVE" || it.status == "COMPLETED" }.sumOf { it.price }

    val pendingCount: Int
        get() = bookings.count { it.status == "PENDING" }

    val activeCount: Int
        get() = bookings.count { it.status == "ACTIVE" }

    val completedCount: Int
        get() = bookings.count { it.status == "COMPLETED" }

    val cancelledCount: Int
        get() = bookings.count { it.status == "CANCELLED" }

    val onlineTechsCount: Int
        get() = technicians.count { it.isAvailable }
}
