package com.example.admin.model

const val SUPER_ADMIN_EMAIL = "buildolive4@gmail.com"

enum class AdminTab(val label: String) {
    DASHBOARD("Overview"),
    ORDERS("Orders"),
    MAP("Live Map"),
    CATALOG("Catalog"),
    TEAM("Team")
}

enum class AdminRole {
    CHECKING,
    SUPER_ADMIN,
    CO_ADMIN,
    PENDING_UNLOCK
}

enum class CatalogSection(val label: String) {
    SERVICES("Services"),
    BRANDS("Brands"),
    MODELS("Models"),
    OFFERS("Offers"),
    SUPPORT("Support")
}

data class CityHubPreset(
    val name: String,
    val mapX: Float,
    val mapY: Float,
    val lat: Double,
    val lng: Double
)

object AdminHubPresets {
    val hubs = listOf(
        CityHubPreset("Indiranagar Hub", 0.56f, 0.34f, 12.9719, 77.6412),
        CityHubPreset("MG Road Hub", 0.24f, 0.29f, 12.9756, 77.6066),
        CityHubPreset("Koramangala Hub", 0.62f, 0.66f, 12.9352, 77.6245),
        CityHubPreset("HSR Sector 2", 0.42f, 0.72f, 12.9116, 77.6389),
        CityHubPreset("Whitefield Lab", 0.80f, 0.45f, 12.9698, 77.7499),
        CityHubPreset("Domlur Central", 0.44f, 0.44f, 12.9610, 77.6387)
    )
}

data class AdminBooking(
    val bookingId: String,
    val userId: String = "",
    val serviceName: String,
    val laptopName: String,
    val technicianId: String,
    val price: Int,
    val status: String, // PENDING, ACTIVE, COMPLETED, CANCELLED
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
    val milestonesJson: String = "[]"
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
    val lat: Double = 12.9716,
    val lng: Double = 77.5946,
    val areaName: String = "Indiranagar Hub"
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

data class AdminCoAdminInvite(
    val inviteHash: String,
    val displayName: String,
    val active: Boolean,
    val createdByEmail: String
)

data class AdminMemberRecord(
    val uid: String,
    val email: String,
    val displayName: String,
    val role: String,
    val inviteHash: String,
    val active: Boolean
)

data class AdminComplaint(
    val id: String,
    val userId: String = "",
    val subject: String,
    val status: String,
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
    val serviceAreas: List<String> = emptyList()
)

data class AdminUiState(
    val tab: AdminTab = AdminTab.DASHBOARD,
    val catalogSection: CatalogSection = CatalogSection.SERVICES,
    val orderFilter: String = "All",
    val selectedTechId: String? = null,
    val isConnectedToUserApp: Boolean = false,
    val connectionError: String? = null,
    val adminUid: String = "",
    val adminEmail: String = "",
    val adminDisplayName: String = "",
    val adminRole: AdminRole = AdminRole.CHECKING,
    val isUnlockingCoAdmin: Boolean = false,
    val coAdminUnlockError: String? = null,
    val storefront: AdminStorefrontConfig = AdminStorefrontConfig(),
    val bookings: List<AdminBooking> = emptyList(),
    val technicians: List<AdminTechnician> = emptyList(),
    val services: List<AdminService> = emptyList(),
    val brands: List<AdminBrand> = emptyList(),
    val models: List<AdminModel> = emptyList(),
    val offers: List<AdminOffer> = emptyList(),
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
