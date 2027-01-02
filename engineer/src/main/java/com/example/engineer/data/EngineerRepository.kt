package com.example.engineer.data

import com.example.engineer.model.EngineerBooking
import com.example.engineer.model.EngineerCallSession
import com.example.engineer.model.EngineerLocationState
import com.example.engineer.model.EngineerPriceCard
import com.example.engineer.model.EngineerProfile
import com.example.engineer.model.EngineerStorefrontInfo
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.MetadataChanges
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class EngineerRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth
) {
    private fun requireUid(): String =
        auth.currentUser?.uid ?: throw IllegalStateException("Please sign in with Google")

    fun observeMyProfile(uid: String): Flow<EngineerProfile?> =
        db.collection("expert_applications").document(uid)
            .snapshots(MetadataChanges.EXCLUDE)
            .map { doc -> if (doc.exists()) doc.toProfile() else null }
            .catch { emit(null) }

    fun observeMyLocation(uid: String): Flow<EngineerLocationState> =
        db.collection("expert_locations").document(uid)
            .snapshots(MetadataChanges.EXCLUDE)
            .map { doc ->
                if (!doc.exists()) {
                    EngineerLocationState()
                } else {
                    EngineerLocationState(
                        isOnTrip = doc.getBoolean("isOnTrip") ?: false,
                        activeBookingId = doc.getString("activeBookingId").orEmpty(),
                        areaName = doc.getString("areaName").orEmpty(),
                        lat = doc.getDouble("lat") ?: 26.9124,
                        lng = doc.getDouble("lng") ?: 75.7873,
                        updatedAtMillis = doc.getTimestamp("updatedAt")?.toDate()?.time ?: 0L
                    )
                }
            }
            .catch { emit(EngineerLocationState()) }

    fun observeStorefront(): Flow<EngineerStorefrontInfo> =
        db.collection("app_settings").document("storefront")
            .snapshots(MetadataChanges.EXCLUDE)
            .map { doc ->
                if (!doc.exists()) EngineerStorefrontInfo()
                else {
                    val areas = (doc.get("serviceAreas") as? List<*>)
                        ?.mapNotNull { it as? String }
                        ?.filter { it.isNotBlank() }
                        ?: emptyList()
                    val whatsappList = (doc.get("whatsappNumbers") as? List<*>)
                        ?.mapNotNull { it as? String }
                        ?.firstOrNull { it.isNotBlank() }
                        .orEmpty()
                    EngineerStorefrontInfo(
                        storeName = doc.getString("storeName").orEmpty().ifBlank { "ARU Repair" },
                        supportPhone = doc.getString("supportPhone").orEmpty(),
                        whatsappNumber = doc.getString("whatsappNumber").orEmpty().ifBlank { whatsappList },
                        commissionPercent = doc.getLong("commissionPercent")?.toInt()?.coerceIn(0, 60) ?: 20,
                        defaultVisitCharge = doc.getLong("defaultVisitCharge")?.toInt()?.coerceIn(0, 5000) ?: 199,
                        serviceAreas = areas
                    )
                }
            }
            .catch { emit(EngineerStorefrontInfo()) }

    fun observePriceCards(): Flow<List<EngineerPriceCard>> =
        db.collection("price_cards")
            .snapshots(MetadataChanges.EXCLUDE)
            .map { snap ->
                snap.documents.mapNotNull { doc ->
                    val issueTitle = doc.getString("issueTitle")?.takeIf { it.isNotBlank() } ?: return@mapNotNull null
                    EngineerPriceCard(
                        id = doc.id,
                        issueTitle = issueTitle,
                        category = doc.getString("category").orEmpty().ifBlank { "Laptop Repair" },
                        serviceKind = doc.getString("serviceKind").orEmpty().ifBlank { "SCREEN" },
                        partsPrice = doc.getLong("partsPrice")?.toInt() ?: 0,
                        labourPrice = doc.getLong("labourPrice")?.toInt() ?: 0,
                        warrantyLabel = doc.getString("warrantyLabel").orEmpty().ifBlank { "3 Months" },
                        details = doc.getString("details").orEmpty(),
                        enabled = doc.getBoolean("enabled") ?: true
                    )
                }.sortedBy { it.issueTitle.lowercase() }
            }
            .catch { emit(emptyList()) }

    fun observeBookings(): Flow<List<EngineerBooking>> =
        db.collection("bookings")
            .snapshots(MetadataChanges.EXCLUDE)
            .map { snap ->
                snap.documents.mapNotNull { it.toBooking() }
                    .sortedByDescending { it.updatedAtMillis }
            }
            .catch { emit(emptyList()) }

    fun observeCalls(uid: String): Flow<List<EngineerCallSession>> {
        val asExpert = db.collection("call_sessions")
            .whereEqualTo("expertUid", uid)
            .snapshots(MetadataChanges.EXCLUDE)
            .map { snap -> snap.documents.mapNotNull { it.toCallSession() } }
            .catch { emit(emptyList()) }

        val asCaller = db.collection("call_sessions")
            .whereEqualTo("callerUid", uid)
            .snapshots(MetadataChanges.EXCLUDE)
            .map { snap -> snap.documents.mapNotNull { it.toCallSession() } }
            .catch { emit(emptyList()) }

        return combine(asExpert, asCaller) { e, c ->
            (e + c).distinctBy { it.callId }
                .sortedByDescending { it.updatedAtMillis }
        }
    }

    suspend fun submitApplication(
        displayName: String,
        email: String,
        phone: String,
        specialty: String,
        experienceYears: Int,
        bio: String,
        areaName: String,
        lat: Double,
        lng: Double,
        photoUrl: String
    ): Result<Unit> = runCatching {
        val uid = requireUid()
        val safePhoto = photoUrl.trim().take(700).takeIf { it.startsWith("https://") }.orEmpty()
        val docRef = db.collection("expert_applications").document(uid)
        val existingSnap = docRef.get().await()
        if (existingSnap.exists()) {
            docRef.update(
                mapOf(
                    "displayName" to displayName.trim().ifBlank { "ARU Engineer" }.take(100),
                    "email" to email.trim().take(160),
                    "phone" to phone.trim().take(30),
                    "specialty" to specialty.trim().ifBlank { "Laptop Repair" }.take(120),
                    "experienceYears" to experienceYears.coerceIn(0, 60),
                    "bio" to bio.trim().take(400),
                    "areaName" to areaName.trim().take(120),
                    "lat" to lat,
                    "lng" to lng,
                    "photoUrl" to safePhoto,
                    "status" to "PENDING",
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
        } else {
            val data = mapOf(
                "userId" to uid,
                "displayName" to displayName.trim().ifBlank { "ARU Engineer" }.take(100),
                "email" to email.trim().take(160),
                "phone" to phone.trim().take(30),
                "specialty" to specialty.trim().ifBlank { "Laptop Repair" }.take(120),
                "experienceYears" to experienceYears.coerceIn(0, 60),
                "bio" to bio.trim().take(400),
                "areaName" to areaName.trim().take(120),
                "lat" to lat,
                "lng" to lng,
                "photoUrl" to safePhoto,
                "status" to "PENDING",
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.set(data).await()
        }
    }

    suspend fun updateProfileDetails(
        displayName: String,
        phone: String,
        specialty: String,
        experienceYears: Int,
        bio: String,
        areaName: String
    ): Result<Unit> = runCatching {
        val uid = requireUid()
        // Strictly omits status, userId, and createdAt so firestore.rules owner-update passes.
        db.collection("expert_applications").document(uid).update(
            mapOf(
                "displayName" to displayName.trim().ifBlank { "ARU Engineer" }.take(100),
                "phone" to phone.trim().take(30),
                "specialty" to specialty.trim().ifBlank { "Laptop Repair" }.take(120),
                "experienceYears" to experienceYears.coerceIn(0, 60),
                "bio" to bio.trim().take(400),
                "areaName" to areaName.trim().take(120),
                "updatedAt" to FieldValue.serverTimestamp()
            )
        ).await()
    }

    suspend fun updateBreakDates(breakDates: List<String>): Result<Unit> = runCatching {
        val uid = requireUid()
        db.collection("expert_applications").document(uid).update(
            mapOf(
                "breakDates" to breakDates.distinct().sorted().take(120),
                "updatedAt" to FieldValue.serverTimestamp()
            )
        ).await()
    }

    suspend fun updateLiveLocation(
        displayName: String,
        areaName: String,
        lat: Double,
        lng: Double,
        isOnTrip: Boolean,
        activeBookingId: String
    ): Result<Unit> = runCatching {
        val uid = requireUid()
        db.collection("expert_locations").document(uid).set(
            mapOf(
                "userId" to uid,
                "displayName" to displayName.trim().ifBlank { "ARU Engineer" }.take(120),
                "areaName" to areaName.trim().take(140),
                "lat" to lat,
                "lng" to lng,
                "isOnTrip" to isOnTrip,
                "activeBookingId" to activeBookingId.take(128),
                "updatedAt" to FieldValue.serverTimestamp()
            )
        ).await()
    }

    suspend fun acceptJob(bookingId: String): Result<Unit> = runCatching {
        val uid = requireUid()
        db.collection("bookings").document(bookingId).update(
            mapOf(
                "status" to "ACTIVE",
                "workflowStage" to "ACCEPTED",
                "expertUid" to uid,
                "statusLabel" to "Job Accepted by Partner",
                "etaText" to "On the way",
                "progress" to 0.25,
                "updatedAt" to FieldValue.serverTimestamp()
            )
        ).await()
    }

    suspend fun verifyLocation(
        bookingId: String,
        distanceMeters: Double,
        isReverify: Boolean,
        enforce600m: Boolean = true
    ): Result<Unit> = runCatching {
        val uid = requireUid()
        val cleanDist = distanceMeters.coerceIn(0.0, 100000.0)
        if (enforce600m && cleanDist > 600.0) {
            throw IllegalStateException("You are ${cleanDist.toInt()}m away. Move within 600m radius of customer location to verify.")
        }
        val fields = mutableMapOf<String, Any>(
            "expertUid" to uid,
            "locationVerifiedDistanceM" to cleanDist,
            "status" to "ACTIVE",
            "updatedAt" to FieldValue.serverTimestamp()
        )
        val distLabel = if (enforce600m) "${cleanDist.toInt()}m" else "Doorstep GPS"
        if (isReverify) {
            fields["workflowStage"] = "LOCATION_VERIFIED_AGAIN"
            fields["locationReverifiedAt"] = FieldValue.serverTimestamp()
            fields["statusLabel"] = "Location Re-Verified ($distLabel)"
            fields["etaText"] = "At Doorstep"
            fields["progress"] = 0.68
        } else {
            fields["workflowStage"] = "LOCATION_VERIFIED"
            fields["locationVerifiedAt"] = FieldValue.serverTimestamp()
            fields["arrivalStatus"] = "PENDING_USER"
            fields["statusLabel"] = "Arrived ($distLabel) • Verify Customer OTP"
            fields["etaText"] = "At Doorstep"
            fields["progress"] = 0.35
        }
        db.collection("bookings").document(bookingId).update(fields).await()
    }

    suspend fun requestArrivalApproval(bookingId: String): Result<Unit> = runCatching {
        val uid = requireUid()
        db.collection("bookings").document(bookingId).update(
            mapOf(
                "arrivalStatus" to "PENDING_USER",
                "expertUid" to uid,
                "statusLabel" to "Expert Arrived • Share OTP or Approve",
                "etaText" to "At Doorstep",
                "progress" to 0.38,
                "updatedAt" to FieldValue.serverTimestamp()
            )
        ).await()
    }

    suspend fun verifyArrivalOtp(
        bookingId: String,
        enteredOtp: String,
        expectedOtp: String
    ): Result<Unit> = runCatching {
        val uid = requireUid()
        val cleanEntered = enteredOtp.trim()
        val cleanExpected = expectedOtp.trim()
        if (cleanEntered.length != 4) {
            throw IllegalArgumentException("Enter the 4-digit OTP shared by the customer")
        }
        if (cleanExpected.isEmpty()) {
            throw IllegalStateException("No OTP found on this booking. Ask the customer to tap Approve in ARU app.")
        }
        if (cleanEntered != cleanExpected) {
            throw IllegalArgumentException("Wrong OTP! Please confirm the 4-digit code with the customer.")
        }
        db.collection("bookings").document(bookingId).update(
            mapOf(
                "arrivalStatus" to "VERIFIED",
                "arrivalVerifiedAt" to FieldValue.serverTimestamp(),
                "workflowStage" to "OTP_VERIFIED",
                "statusLabel" to "Customer OTP Verified • Ready for Diagnosis",
                "progress" to 0.42,
                "expertUid" to uid,
                "updatedAt" to FieldValue.serverTimestamp()
            )
        ).await()
    }

    suspend fun saveDiagnosis(bookingId: String, diagnosisNote: String): Result<Unit> = runCatching {
        val uid = requireUid()
        val clean = diagnosisNote.trim().take(600)
        if (clean.isEmpty()) throw IllegalArgumentException("Enter appliance/laptop diagnosis summary")
        db.collection("bookings").document(bookingId).update(
            mapOf(
                "expertUid" to uid,
                "workflowStage" to "DIAGNOSIS",
                "diagnosisNote" to clean,
                "statusLabel" to "Diagnosis Completed • Preparing Estimate",
                "progress" to 0.50,
                "updatedAt" to FieldValue.serverTimestamp()
            )
        ).await()
    }

    suspend fun generateEstimate(
        bookingId: String,
        diagnosisNote: String,
        priceCardId: String,
        issueTitle: String,
        partsCost: Int,
        labourCost: Int,
        visitChargeAdjusted: Int,
        taxAmount: Int,
        commissionPercent: Int,
        estimateNote: String
    ): Result<Unit> = runCatching {
        val uid = requireUid()
        val cleanDiag = diagnosisNote.trim().take(600)
        if (cleanDiag.isEmpty()) throw IllegalArgumentException("Enter appliance diagnosis summary first")
        val parts = partsCost.coerceIn(0, 200_000)
        val labour = labourCost.coerceIn(0, 100_000)
        val gross = parts + labour
        val visitAdj = visitChargeAdjusted.coerceIn(0, gross.coerceAtMost(50_000))
        val tax = taxAmount.coerceIn(0, 100_000)
        val subtotal = (gross - visitAdj).coerceAtLeast(0)
        val total = (subtotal + tax).coerceIn(0, 400_000)
        if (total <= 0) throw IllegalArgumentException("Estimate payable total must be greater than ₹0")
        val commPct = commissionPercent.coerceIn(0, 60)
        val commAmt = ((total * commPct) / 100).coerceIn(0, 250_000)
        val partnerNet = (total - commAmt).coerceIn(0, 500_000)
        db.collection("bookings").document(bookingId).update(
            mapOf(
                "expertUid" to uid,
                "workflowStage" to "ESTIMATE_GENERATED",
                "diagnosisNote" to cleanDiag,
                "estimatePriceCardId" to priceCardId.trim().take(80),
                "estimateIssueTitle" to issueTitle.trim().take(120),
                "estimatePartsCost" to parts,
                "estimateLabourCost" to labour,
                "visitChargeAdjusted" to visitAdj,
                "estimateTax" to tax,
                "estimateTotal" to total,
                "commissionPercent" to commPct,
                "commissionAmount" to commAmt,
                "partnerNetEarning" to partnerNet,
                "estimateNote" to estimateNote.trim().take(400),
                "estimateDecision" to "PENDING",
                "statusLabel" to "Estimate Sent (₹$total) • Awaiting Approval",
                "etaText" to "Review pending",
                "progress" to 0.55,
                "updatedAt" to FieldValue.serverTimestamp()
            )
        ).await()
    }

    suspend fun startRepair(bookingId: String): Result<Unit> = runCatching {
        val uid = requireUid()
        db.collection("bookings").document(bookingId).update(
            mapOf(
                "expertUid" to uid,
                "workflowStage" to "JOB_IN_PROGRESS",
                "status" to "ACTIVE",
                "statusLabel" to "Repair In Progress",
                "etaText" to "Working on site",
                "progress" to 0.65,
                "updatedAt" to FieldValue.serverTimestamp()
            )
        ).await()
    }

    suspend fun pauseForMaterial(
        bookingId: String,
        reason: String,
        expectedDays: Int
    ): Result<Unit> = runCatching {
        val uid = requireUid()
        val clean = reason.trim().take(300)
        if (clean.isEmpty()) throw IllegalArgumentException("Enter missing part / pause reason")
        val days = expectedDays.coerceIn(1, 90)
        db.collection("bookings").document(bookingId).update(
            mapOf(
                "expertUid" to uid,
                "workflowStage" to "JOB_PAUSED",
                "materialPausedReason" to clean,
                "materialExpectedDays" to days,
                "status" to "ACTIVE",
                "statusLabel" to "Paused • Material Unavailable ($days d)",
                "etaText" to "Parts in ~$days day${if (days == 1) "" else "s"}",
                "progress" to 0.62,
                "updatedAt" to FieldValue.serverTimestamp()
            )
        ).await()
    }

    suspend fun markMaterialAvailable(bookingId: String): Result<Unit> = runCatching {
        val uid = requireUid()
        db.collection("bookings").document(bookingId).update(
            mapOf(
                "expertUid" to uid,
                "workflowStage" to "MATERIAL_AVAILABLE",
                "statusLabel" to "Material Available • Re-Verify Location",
                "etaText" to "Ready to revisit",
                "progress" to 0.66,
                "updatedAt" to FieldValue.serverTimestamp()
            )
        ).await()
    }

    suspend fun resumeJob(bookingId: String): Result<Unit> = runCatching {
        val uid = requireUid()
        db.collection("bookings").document(bookingId).update(
            mapOf(
                "expertUid" to uid,
                "workflowStage" to "JOB_RESUMED",
                "status" to "ACTIVE",
                "statusLabel" to "Job Resumed • Repair Continuing",
                "etaText" to "Repairing now",
                "progress" to 0.72,
                "updatedAt" to FieldValue.serverTimestamp()
            )
        ).await()
    }

    suspend fun markWorkCompleted(bookingId: String): Result<Unit> = runCatching {
        val uid = requireUid()
        db.collection("bookings").document(bookingId).update(
            mapOf(
                "expertUid" to uid,
                "workflowStage" to "WORK_COMPLETED",
                "statusLabel" to "Work Completed • Upload Proof Photos",
                "etaText" to "Testing done",
                "progress" to 0.80,
                "updatedAt" to FieldValue.serverTimestamp()
            )
        ).await()
    }

    suspend fun uploadWorkProof(
        bookingId: String,
        proofImageUrls: List<String>,
        proofNote: String
    ): Result<Unit> = runCatching {
        val uid = requireUid()
        val safeUrls = proofImageUrls.map { it.trim() }.filter { it.startsWith("https://") }.take(10)
        if (safeUrls.isEmpty()) throw IllegalArgumentException("Upload at least 1 work proof photo")
        db.collection("bookings").document(bookingId).update(
            mapOf(
                "expertUid" to uid,
                "workflowStage" to "PROOF_UPLOADED",
                "proofImageUrls" to safeUrls,
                "proofNote" to proofNote.trim().take(400),
                "statusLabel" to "Work Proof Uploaded • Ready for Invoice",
                "progress" to 0.86,
                "updatedAt" to FieldValue.serverTimestamp()
            )
        ).await()
    }

    suspend fun generateInvoice(
        bookingId: String,
        subtotal: Int,
        taxAmount: Int,
        total: Int,
        visitChargeAdjusted: Int,
        commissionPercent: Int
    ): Result<Unit> = runCatching {
        val uid = requireUid()
        val cleanSub = subtotal.coerceIn(0, 400_000)
        val cleanTax = taxAmount.coerceIn(0, 100_000)
        val cleanTotal = total.coerceIn(0, 500_000)
        val cleanVisitAdj = visitChargeAdjusted.coerceIn(0, 50_000)
        val commPct = commissionPercent.coerceIn(0, 60)
        val commAmt = ((cleanTotal * commPct) / 100).coerceIn(0, 250_000)
        val partnerNet = (cleanTotal - commAmt).coerceIn(0, 500_000)
        val invNo = "INV-${bookingId.takeLast(6).uppercase()}-${(System.currentTimeMillis() % 900 + 100)}"
        db.collection("bookings").document(bookingId).update(
            mapOf(
                "expertUid" to uid,
                "workflowStage" to "INVOICE_GENERATED",
                "invoiceNumber" to invNo,
                "invoiceSubtotal" to cleanSub,
                "invoiceTax" to cleanTax,
                "invoiceTotal" to cleanTotal,
                "visitChargeAdjusted" to cleanVisitAdj,
                "commissionPercent" to commPct,
                "commissionAmount" to commAmt,
                "partnerNetEarning" to partnerNet,
                "statusLabel" to "Invoice $invNo Generated (₹$cleanTotal)",
                "etaText" to "Payment due",
                "progress" to 0.92,
                "updatedAt" to FieldValue.serverTimestamp()
            )
        ).await()
    }

    suspend fun confirmPaymentReceived(bookingId: String, method: String): Result<Unit> = runCatching {
        val uid = requireUid()
        val normalized = if (method.equals("CASH", ignoreCase = true)) "CASH" else "ONLINE"
        db.collection("bookings").document(bookingId).update(
            mapOf(
                "expertUid" to uid,
                "workflowStage" to "PAYMENT_RECEIVED",
                "paymentMethodCollected" to normalized,
                "paymentReceivedAt" to FieldValue.serverTimestamp(),
                "statusLabel" to "Payment Received ($normalized)",
                "etaText" to "Paid",
                "progress" to 0.96,
                "updatedAt" to FieldValue.serverTimestamp()
            )
        ).await()
    }

    suspend fun closeJob(bookingId: String, paymentMethod: String): Result<Unit> = runCatching {
        val uid = requireUid()
        val normalized = if (paymentMethod.equals("CASH", ignoreCase = true)) "CASH" else "ONLINE"
        db.collection("bookings").document(bookingId).update(
            mapOf(
                "expertUid" to uid,
                "workflowStage" to "JOB_CLOSED",
                "paymentMethodCollected" to normalized,
                "status" to "COMPLETED",
                "statusLabel" to "Job Closed • Completed",
                "etaText" to "Completed",
                "progress" to 1.0,
                "closedAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
        ).await()
    }

    suspend fun sendOfferSdp(callId: String, sdp: String): Result<Unit> = runCatching {
        requireUid()
        db.collection("call_sessions").document(callId).update(
            mapOf("offerSdp" to sdp.take(20000), "updatedAt" to FieldValue.serverTimestamp())
        ).await()
    }

    suspend fun sendAnswerSdp(callId: String, sdp: String): Result<Unit> = runCatching {
        requireUid()
        db.collection("call_sessions").document(callId).update(
            mapOf(
                "answerSdp" to sdp.take(20000),
                "status" to "ACCEPTED",
                "updatedAt" to FieldValue.serverTimestamp()
            )
        ).await()
    }

    suspend fun appendIceCandidate(callId: String, isCaller: Boolean, candidateJson: String): Result<Unit> =
        runCatching {
            requireUid()
            val field = if (isCaller) "callerIce" else "calleeIce"
            db.collection("call_sessions").document(callId).update(
                mapOf(
                    field to FieldValue.arrayUnion(candidateJson),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
        }

    suspend fun updateCallStatus(callId: String, status: String): Result<Unit> = runCatching {
        requireUid()
        db.collection("call_sessions").document(callId).update(
            mapOf("status" to status, "updatedAt" to FieldValue.serverTimestamp())
        ).await()
    }

    private fun DocumentSnapshot.toProfile(): EngineerProfile? {
        val name = getString("displayName")?.takeIf { it.isNotBlank() } ?: return null
        return EngineerProfile(
            userId = getString("userId") ?: id,
            displayName = name,
            email = getString("email").orEmpty(),
            phone = getString("phone").orEmpty(),
            specialty = getString("specialty").orEmpty(),
            experienceYears = getLong("experienceYears")?.toInt() ?: 1,
            bio = getString("bio").orEmpty(),
            areaName = getString("areaName").orEmpty(),
            lat = getDouble("lat") ?: 26.9124,
            lng = getDouble("lng") ?: 75.7873,
            photoUrl = getString("photoUrl").orEmpty(),
            status = getString("status") ?: "PENDING",
            breakDates = (get("breakDates") as? List<*>)?.mapNotNull { it as? String }.orEmpty()
        )
    }

    private fun DocumentSnapshot.toBooking(): EngineerBooking? {
        val serviceName = getString("serviceName")?.takeIf { it.isNotBlank() } ?: return null
        return EngineerBooking(
            bookingId = id,
            userId = getString("userId").orEmpty(),
            customerName = getString("customerName").orEmpty(),
            customerPhone = getString("customerPhone").orEmpty(),
            serviceName = serviceName,
            serviceKind = getString("serviceKind") ?: "SCREEN",
            laptopName = getString("laptopName").orEmpty().ifBlank { "Laptop" },
            brandName = getString("brandName").orEmpty().ifBlank { "ARU" },
            price = getLong("price")?.toInt() ?: 0,
            discount = getLong("discount")?.toInt() ?: 0,
            status = getString("status") ?: "PENDING",
            statusLabel = getString("statusLabel").orEmpty().ifBlank { "Pending" },
            etaText = getString("etaText").orEmpty(),
            progress = getDouble("progress")?.toFloat() ?: 0.2f,
            scheduledLabel = getString("scheduledLabel").orEmpty().ifBlank { "Today" },
            paymentLabel = getString("paymentLabel").orEmpty().ifBlank { "UPI" },
            addressArea = getString("addressArea").orEmpty().ifBlank { "Doorstep" },
            addressText = getString("addressText").orEmpty(),
            problemNote = getString("problemNote").orEmpty(),
            issueImageUrls = (get("issueImageUrls") as? List<*>)?.mapNotNull { it as? String }.orEmpty(),
            selectedProblems = (get("selectedProblems") as? List<*>)?.mapNotNull { it as? String }.orEmpty(),
            arrivalStatus = getString("arrivalStatus") ?: "NONE",
            arrivalOtp = getString("arrivalOtp").orEmpty(),
            expertUid = getString("expertUid").orEmpty(),
            destLat = getDouble("destLat") ?: 0.0,
            destLng = getDouble("destLng") ?: 0.0,
            customerLat = getDouble("customerLat") ?: 0.0,
            customerLng = getDouble("customerLng") ?: 0.0,
            workflowStage = getString("workflowStage").orEmpty(),
            locationVerifiedDistanceM = getDouble("locationVerifiedDistanceM") ?: 0.0,
            diagnosisNote = getString("diagnosisNote").orEmpty(),
            estimatePriceCardId = getString("estimatePriceCardId").orEmpty(),
            estimateIssueTitle = getString("estimateIssueTitle").orEmpty(),
            estimatePartsCost = getLong("estimatePartsCost")?.toInt() ?: 0,
            estimateLabourCost = getLong("estimateLabourCost")?.toInt() ?: 0,
            visitChargeAdjusted = getLong("visitChargeAdjusted")?.toInt() ?: 0,
            estimateTax = getLong("estimateTax")?.toInt() ?: 0,
            estimateTotal = getLong("estimateTotal")?.toInt() ?: 0,
            commissionPercent = getLong("commissionPercent")?.toInt() ?: 20,
            commissionAmount = getLong("commissionAmount")?.toInt() ?: 0,
            partnerNetEarning = getLong("partnerNetEarning")?.toInt() ?: 0,
            estimateNote = getString("estimateNote").orEmpty(),
            estimateDecision = getString("estimateDecision") ?: "NONE",
            rejectionReason = getString("rejectionReason").orEmpty(),
            rejectionRemarks = getString("rejectionRemarks").orEmpty(),
            materialPausedReason = getString("materialPausedReason").orEmpty(),
            materialExpectedDays = getLong("materialExpectedDays")?.toInt() ?: 0,
            proofImageUrls = (get("proofImageUrls") as? List<*>)?.mapNotNull { it as? String }.orEmpty(),
            proofNote = getString("proofNote").orEmpty(),
            invoiceNumber = getString("invoiceNumber").orEmpty(),
            invoiceSubtotal = getLong("invoiceSubtotal")?.toInt() ?: 0,
            invoiceTax = getLong("invoiceTax")?.toInt() ?: 0,
            invoiceTotal = getLong("invoiceTotal")?.toInt() ?: 0,
            paymentMethodCollected = getString("paymentMethodCollected").orEmpty(),
            updatedAtMillis = getTimestamp("updatedAt")?.toDate()?.time
                ?: getTimestamp("createdAt")?.toDate()?.time
                ?: 0L
        )
    }

    private fun DocumentSnapshot.toCallSession(): EngineerCallSession? {
        val status = getString("status") ?: return null
        return EngineerCallSession(
            callId = id,
            callerUid = getString("callerUid").orEmpty(),
            callerName = getString("callerName").orEmpty().ifBlank { "Caller" },
            expertUid = getString("expertUid").orEmpty(),
            expertName = getString("expertName").orEmpty().ifBlank { "Engineer" },
            offerSdp = getString("offerSdp").orEmpty(),
            answerSdp = getString("answerSdp").orEmpty(),
            callerIce = (get("callerIce") as? List<*>)?.mapNotNull { it as? String }.orEmpty(),
            calleeIce = (get("calleeIce") as? List<*>)?.mapNotNull { it as? String }.orEmpty(),
            status = status,
            updatedAtMillis = getTimestamp("updatedAt")?.toDate()?.time
                ?: getTimestamp("createdAt")?.toDate()?.time
                ?: 0L
        )
    }
}
