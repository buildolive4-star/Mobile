package com.example.engineer.data

import com.example.engineer.model.EngineerBooking
import com.example.engineer.model.EngineerCallSession
import com.example.engineer.model.EngineerLocationState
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
                        serviceAreas = areas
                    )
                }
            }
            .catch { emit(EngineerStorefrontInfo()) }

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

    suspend fun requestArrivalApproval(bookingId: String): Result<Unit> = runCatching {
        val uid = requireUid()
        // Matches firestore.rules affectedKeys exactly.
        db.collection("bookings").document(bookingId).update(
            mapOf(
                "arrivalStatus" to "PENDING_USER",
                "expertUid" to uid,
                "statusLabel" to "Expert Arrived • Share OTP or Approve",
                "etaText" to "At Doorstep",
                "progress" to 0.65,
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
                "statusLabel" to "OTP Verified • Expert On Site",
                "expertUid" to uid,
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
