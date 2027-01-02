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
    PAUSED("Paused"),
    PENDING_USER("Awaiting User"),
    COMPLETED("Closed"),
    ALL("All")
}

enum class WorkflowStage(val code: String, val label: String, val subtitle: String) {
    ASSIGNED("ASSIGNED", "Assigned", "Job assigned to partner"),
    ACCEPTED("ACCEPTED", "Accepted", "Partner accepted the repair job"),
    LOCATION_VERIFIED("LOCATION_VERIFIED", "Location Verified", "Within 600m radius of customer"),
    OTP_VERIFIED("OTP_VERIFIED", "Customer OTP Verified", "Doorstep identity confirmed"),
    DIAGNOSIS("DIAGNOSIS", "Appliance Diagnosis", "Fault & inspection report recorded"),
    ESTIMATE_GENERATED("ESTIMATE_GENERATED", "Estimate Generated", "Awaiting customer approval"),
    ESTIMATE_APPROVED("ESTIMATE_APPROVED", "Estimate Approved", "Customer authorized repair"),
    ESTIMATE_REJECTED("ESTIMATE_REJECTED", "Estimate Rejected", "Customer declined quotation"),
    JOB_IN_PROGRESS("JOB_IN_PROGRESS", "Job In Progress", "Repair work underway"),
    JOB_PAUSED("JOB_PAUSED", "Job Paused", "Spare parts unavailable"),
    MATERIAL_AVAILABLE("MATERIAL_AVAILABLE", "Material Available", "Required parts now in stock"),
    LOCATION_VERIFIED_AGAIN("LOCATION_VERIFIED_AGAIN", "Location Re-Verified", "Within 600m radius confirmed"),
    JOB_RESUMED("JOB_RESUMED", "Job Resumed", "Repair continued on site"),
    WORK_COMPLETED("WORK_COMPLETED", "Work Completed", "Repair & replacement finished"),
    PROOF_UPLOADED("PROOF_UPLOADED", "Proof Uploaded", "Part & repair photos uploaded"),
    INVOICE_GENERATED("INVOICE_GENERATED", "Invoice Generated", "Final approved bill & taxes ready"),
    PAYMENT_RECEIVED("PAYMENT_RECEIVED", "Payment Received", "Online / Cash payment recorded"),
    JOB_CLOSED("JOB_CLOSED", "Job Closed", "Successful service completion"),
    JOB_CLOSED_REJECTED("JOB_CLOSED_REJECTED", "Job Closed • Rejected", "No repair authorized");

    companion object {
        fun fromCode(raw: String, status: String = "PENDING", arrivalStatus: String = "NONE"): WorkflowStage {
            val matched = entries.firstOrNull { it.code.equals(raw, ignoreCase = true) }
            if (matched != null) return matched
            return when {
                status == "COMPLETED" -> JOB_CLOSED
                status == "CANCELLED" -> JOB_CLOSED_REJECTED
                arrivalStatus == "VERIFIED" -> OTP_VERIFIED
                else -> ASSIGNED
            }
        }
    }
}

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

data class EngineerPriceCard(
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

object DefaultEngineerPriceCards {
    val list: List<EngineerPriceCard> = listOf(
        EngineerPriceCard(
            id = "pc_screen",
            issueTitle = "Display / FHD Screen Replacement",
            category = "Display",
            serviceKind = "SCREEN",
            partsPrice = 3800,
            labourPrice = 599,
            warrantyLabel = "6 Months",
            details = "Includes eDP flex check, dead-pixel & brightness calibration, bezel refit."
        ),
        EngineerPriceCard(
            id = "pc_battery",
            issueTitle = "OEM Battery Replacement",
            category = "Power",
            serviceKind = "BATTERY",
            partsPrice = 2400,
            labourPrice = 399,
            warrantyLabel = "6 Months",
            details = "Includes battery health calibration, BMS check, and safe old-cell removal."
        ),
        EngineerPriceCard(
            id = "pc_keyboard",
            issueTitle = "Backlit / Internal Keyboard Replacement",
            category = "Input",
            serviceKind = "KEYBOARD",
            partsPrice = 1150,
            labourPrice = 449,
            warrantyLabel = "3 Months",
            details = "Full key-matrix test, ribbon connector cleaning, palmrest assembly check."
        ),
        EngineerPriceCard(
            id = "pc_fan",
            issueTitle = "Cooling Fan & Thermal Paste Service",
            category = "Cooling",
            serviceKind = "FAN",
            partsPrice = 650,
            labourPrice = 499,
            warrantyLabel = "3 Months",
            details = "Heatsink dust cleanout, high-conductivity thermal paste & fan RPM test."
        ),
        EngineerPriceCard(
            id = "pc_charging_port",
            issueTitle = "DC Jack / Type-C Charging Port Repair",
            category = "Power",
            serviceKind = "CHARGING_PORT",
            partsPrice = 750,
            labourPrice = 599,
            warrantyLabel = "3 Months",
            details = "Micro-soldering DC/Type-C port, voltage rail verification & adapter load test."
        ),
        EngineerPriceCard(
            id = "pc_ssd_upgrade",
            issueTitle = "NVMe SSD / RAM Performance Upgrade",
            category = "Storage",
            serviceKind = "SSD_UPGRADE",
            partsPrice = 2800,
            labourPrice = 399,
            warrantyLabel = "12 Months",
            details = "NVMe/RAM installation, OS clone or fresh setup & read/write speed benchmark."
        ),
        EngineerPriceCard(
            id = "pc_motherboard",
            issueTitle = "Motherboard Chip-Level / No-Power Repair",
            category = "Board",
            serviceKind = "MOTHERBOARD",
            partsPrice = 1800,
            labourPrice = 1200,
            warrantyLabel = "3 Months",
            details = "VRM/MOSFET/IC level diagnostics, short-circuit isolation & 30-min stress test."
        ),
        EngineerPriceCard(
            id = "pc_hinge",
            issueTitle = "Broken Hinge & Body Fabrication",
            category = "Body",
            serviceKind = "HINGE",
            partsPrice = 600,
            labourPrice = 699,
            warrantyLabel = "3 Months",
            details = "Brass insert molding, hinge tension tuning & lid alignment check."
        )
    )

    fun bestMatch(
        cards: List<EngineerPriceCard>,
        serviceKind: String,
        selectedProblems: List<String>,
        serviceName: String
    ): EngineerPriceCard? {
        if (cards.isEmpty()) return null
        val kindMatch = cards.firstOrNull { it.serviceKind.equals(serviceKind, ignoreCase = true) }
        if (kindMatch != null) return kindMatch
        val keywords = (selectedProblems + serviceName).joinToString(" ").lowercase()
        return cards.firstOrNull { card ->
            val t = "${card.issueTitle} ${card.category} ${card.serviceKind}".lowercase()
            t.split(" ", "_", "/").any { word -> word.length >= 3 && word in keywords }
        } ?: cards.firstOrNull()
    }
}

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
    val customerLat: Double = 0.0,
    val customerLng: Double = 0.0,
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
    val commissionPercent: Int = 20,
    val commissionAmount: Int = 0,
    val partnerNetEarning: Int = 0,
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
    val paymentMethodCollected: String = "",
    val updatedAtMillis: Long = 0L
) {
    val stageEnum: WorkflowStage
        get() = WorkflowStage.fromCode(workflowStage, status, arrivalStatus)

    val hasRealCustomerGps: Boolean
        get() = customerLat != 0.0 && customerLng != 0.0

    val effectiveDestLat: Double
        get() = if (customerLat != 0.0) customerLat else destLat

    val effectiveDestLng: Double
        get() = if (customerLng != 0.0) customerLng else destLng
}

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
    val commissionPercent: Int = 20,
    val defaultVisitCharge: Int = 199,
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
    val priceCards: List<EngineerPriceCard> = emptyList(),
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

    val effectivePriceCards: List<EngineerPriceCard>
        get() = priceCards.filter { it.enabled }.ifEmpty { DefaultEngineerPriceCards.list }
}
