package com.example.engineer.model

enum class EngineerTab(val label: String) {
    HOME("Home"),
    JOBS("Jobs"),
    CALENDAR("Calendar"),
    CALLS("Calls"),
    PROFILE("Profile")
}

enum class JobFilter(val label: String) {
    ACTIVE("Active"),
    PENDING_USER("Awaiting User"),
    VERIFIED("Verified"),
    ALL("All")
}

data class EngineerProfile(
    val userId: String = "",
    val displayName: String = "",
    val email: String = "",
    val phone: String = "",
    val specialty: String = "",
    val experienceYears: Int = 1,
    val bio: String = "",
    val areaName: String = "",
    val lat: Double = 26.9124,
    val lng: Double = 75.7873,
    val photoUrl: String = "",
    val status: String = "PENDING",
    val breakDates: List<String> = emptyList()
)

data class EngineerBooking(
    val bookingId: String,
    val userId: String = "",
    val customerName: String = "",
    val customerPhone: String = "",
    val serviceName: String = "",
    val serviceKind: String = "SCREEN",
    val laptopName: String = "",
    val brandName: String = "",
    val price: Int = 0,
    val discount: Int = 0,
    val status: String = "PENDING",
    val statusLabel: String = "Pending",
    val etaText: String = "",
    val progress: Float = 0.2f,
    val scheduledLabel: String = "Today",
    val paymentLabel: String = "UPI",
    val addressArea: String = "",
    val addressText: String = "",
    val problemNote: String = "",
    val issueImageUrls: List<String> = emptyList(),
    val selectedProblems: List<String> = emptyList(),
    val arrivalStatus: String = "NONE",
    val arrivalOtp: String = "",
    val expertUid: String = "",
    val destLat: Double = 0.0,
    val destLng: Double = 0.0,
    val updatedAtMillis: Long = 0L
)

data class EngineerLocationState(
    val isOnTrip: Boolean = false,
    val activeBookingId: String = "",
    val areaName: String = "",
    val lat: Double = 26.9124,
    val lng: Double = 75.7873,
    val updatedAtMillis: Long = 0L
)

data class EngineerCallSession(
    val callId: String,
    val callerUid: String,
    val callerName: String,
    val expertUid: String,
    val expertName: String,
    val offerSdp: String,
    val answerSdp: String,
    val callerIce: List<String>,
    val calleeIce: List<String>,
    val status: String,
    val updatedAtMillis: Long = 0L
)

data class EngineerStorefrontInfo(
    val storeName: String = "ARU Repair",
    val supportPhone: String = "",
    val whatsappNumber: String = "",
    val serviceAreas: List<String> = emptyList()
)

data class EngineerUiState(
    val uid: String = "",
    val email: String = "",
    val displayName: String = "",
    val photoUrl: String = "",
    val isLoadingProfile: Boolean = true,
    val profile: EngineerProfile? = null,
    val bookings: List<EngineerBooking> = emptyList(),
    val liveLocation: EngineerLocationState = EngineerLocationState(),
    val activeCalls: List<EngineerCallSession> = emptyList(),
    val recentCalls: List<EngineerCallSession> = emptyList(),
    val storefront: EngineerStorefrontInfo = EngineerStorefrontInfo(),
    val currentTab: EngineerTab = EngineerTab.HOME,
    val jobFilter: JobFilter = JobFilter.ACTIVE,
    val selectedBookingId: String? = null,
    val isBusy: Boolean = false,
    val snackbarMessage: String? = null
) {
    val isApproved: Boolean
        get() = profile?.status.equals("APPROVED", ignoreCase = true)

    val activeCall: EngineerCallSession?
        get() = activeCalls.firstOrNull { it.status == "RINGING" || it.status == "ACCEPTED" }
}
