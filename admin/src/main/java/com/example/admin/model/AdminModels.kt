package com.example.admin.model

enum class AdminTab(val label: String) {
    DASHBOARD("Overview"),
    ORDERS("Orders"),
    MAP("Live Map"),
    CATALOG("Catalog"),
    TEAM("Team")
}

data class AdminBooking(
    val bookingId: String,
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
    val addressArea: String
)

data class AdminTechnician(
    val id: String,
    val name: String,
    val title: String,
    val rating: Double,
    val completedRepairs: Int,
    val isAvailable: Boolean,
    val distanceText: String,
    val mapX: Float,
    val mapY: Float,
    val lat: Double,
    val lng: Double,
    val areaName: String
)

data class AdminService(
    val id: String,
    val name: String,
    val price: Int,
    val enabled: Boolean
)

data class AdminOffer(
    val id: String,
    val code: String,
    val title: String,
    val enabled: Boolean
)

data class AdminComplaint(
    val id: String,
    val subject: String,
    val status: String,
    val updatedAgo: String
)

data class AdminChatMsg(
    val id: String,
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

data class AdminUiState(
    val tab: AdminTab = AdminTab.DASHBOARD,
    val orderFilter: String = "All",
    val selectedTechId: String? = "tech_rohan",
    val isConnectedToUserApp: Boolean = false,
    val bookings: List<AdminBooking> = AdminSeed.bookings,
    val technicians: List<AdminTechnician> = AdminSeed.technicians,
    val services: List<AdminService> = AdminSeed.services,
    val offers: List<AdminOffer> = AdminSeed.offers,
    val complaints: List<AdminComplaint> = AdminSeed.complaints,
    val chats: List<AdminChatMsg> = AdminSeed.chats,
    val logs: List<AdminLog> = AdminSeed.logs,
    val unreadOrders: Int = 1,
    val snackbarMessage: String? = null
) {
    val todayRevenue: Int
        get() = bookings.filter { it.status == "ACTIVE" || it.status == "COMPLETED" }.sumOf { it.price }
    val pendingCount: Int
        get() = bookings.count { it.status == "PENDING" }
    val activeCount: Int
        get() = bookings.count { it.status == "ACTIVE" }
    val onlineTechsCount: Int
        get() = technicians.count { it.isAvailable }
}

object AdminSeed {
    val weeklyRevenue = listOf(
        "Mon" to 14200, "Tue" to 18900, "Wed" to 16400,
        "Thu" to 22800, "Fri" to 27400, "Sat" to 31600, "Sun" to 24500
    )

    val technicians = listOf(
        AdminTechnician("tech_rohan", "Rohan Deshmukh", "Senior MacBook & BGA Specialist", 4.97, 3420, true, "1.8 km • ETA 18 min", 0.56f, 0.34f, 12.9719, 77.6412, "Indiranagar 100ft Rd"),
        AdminTechnician("tech_ananya", "Ananya Iyer", "Thermal & Gaming Laptop Architect", 4.95, 2180, true, "2.4 km • ETA 28 min", 0.24f, 0.29f, 12.9756, 77.6066, "MG Road Hub"),
        AdminTechnician("tech_kabir", "Kabir Sharma", "Doorstep Upgrades & OS Engineer", 4.92, 1890, true, "3.1 km • ETA 35 min", 0.42f, 0.72f, 12.9116, 77.6389, "HSR Sector 2"),
        AdminTechnician("tech_meera", "Meera Nair", "Chip-Level Diagnostics Lead", 4.96, 2650, false, "Next slot • 3:00 PM", 0.80f, 0.45f, 12.9698, 77.7499, "Whitefield Lab")
    )

    val bookings = listOf(
        AdminBooking("FXL-2026-4918", "Screen Replacement • Retina", "MacBook Air 15\" M3", "tech_rohan", 4499, "ACTIVE", "Calibrating New Panel", "18 min left", 0.72f, 0.70f, 0.25f, 12.9784, 77.6408, "CMH Rd, Indiranagar"),
        AdminBooking("FXL-2026-5012", "SSD Upgrade • 1TB NVMe", "HP Pavilion 15", "tech_kabir", 2499, "PENDING", "Awaiting Confirmation", "Today 4:00 PM", 0.20f, 0.64f, 0.62f, 12.9352, 77.6245, "Koramangala 4th Blk"),
        AdminBooking("FXL-2026-3104", "Thermal Repaste & Cleaning", "ROG Zephyrus G14", "tech_ananya", 899, "COMPLETED", "Completed • Verified", "Delivered", 1f, 0.38f, 0.36f, 12.9610, 77.6387, "Domlur Layout"),
        AdminBooking("FXL-2026-2880", "Keyboard Replacement", "Dell Inspiron 14", "tech_meera", 1499, "CANCELLED", "Cancelled by User", "Refunded", 0f, 0.78f, 0.42f, 12.9698, 77.7499, "Whitefield Main Rd")
    )

    val services = listOf(
        AdminService("srv_screen", "Screen Replacement", 3499, true),
        AdminService("srv_keyboard", "Keyboard Replacement", 1499, true),
        AdminService("srv_battery", "Battery Replacement", 1999, true),
        AdminService("srv_mobo", "Motherboard Repair", 2999, true),
        AdminService("srv_port", "Charging Port Repair", 999, true),
        AdminService("srv_ram", "RAM Upgrade", 1799, true),
        AdminService("srv_ssd", "SSD Upgrade", 2499, true),
        AdminService("srv_win", "Windows Installation", 599, true)
    )

    val offers = listOf(
        AdminOffer("off_1", "FIRST500", "First Repair Discount", true),
        AdminOffer("off_2", "FREEDIAG", "Free Laptop Diagnosis", true),
        AdminOffer("off_3", "STUDENT25", "Special Student Offer", true),
        AdminOffer("off_4", "AMC1999", "Annual Maintenance Plan", true),
        AdminOffer("off_5", "BOOST350", "RAM + SSD Speed Bundle", true)
    )

    val complaints = listOf(
        AdminComplaint("CMP-441", "Hinge tension re-check requested", "In Review • ETA 2 hrs", "3h ago"),
        AdminComplaint("CMP-398", "Invoice GST number update", "Resolved", "2d ago")
    )

    val chats = listOf(
        AdminChatMsg("c1", "Hi! I'm Aria from ARU Tech Care. Need help with a laptop issue, booking, or warranty?", false, "Now")
    )

    val logs = listOf(
        AdminLog("log_1", "New pending order FXL-2026-5012 • HP Pavilion 15 SSD", "12:05 PM", isAlert = true),
        AdminLog("log_2", "Rohan arrived at CMH Rd for MacBook panel swap", "11:25 AM"),
        AdminLog("log_3", "Warranty seal FXW-ROG-411 synced to user vault", "Yesterday")
    )
}
