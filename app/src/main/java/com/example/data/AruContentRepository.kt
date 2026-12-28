package com.example.data

import com.example.model.AiConfigCloud
import com.example.model.DynamicLaptopProblem
import com.example.model.ExpertProfile
import com.example.model.HomeBanner
import com.example.model.QuickCategoryItem
import com.example.model.SupportFaq
import com.example.model.WarrantyOffer
import com.example.model.WhyChooseItem
import com.example.ui.components.WebRtcCallSession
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
import java.util.Locale

class AruContentRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth
) {
    private fun requireUid(): String =
        auth.currentUser?.uid ?: throw IllegalStateException("Please sign in with Google first")

    fun observeHomeBanners(): Flow<List<HomeBanner>> =
        db.collection("home_banners").snapshots(MetadataChanges.EXCLUDE)
            .map { snap ->
                snap.documents.mapNotNull { d ->
                    val enabled = d.getBoolean("enabled") ?: true
                    val url = d.getString("mediaUrl").orEmpty().ifBlank { return@mapNotNull null }
                    if (!enabled) return@mapNotNull null
                    HomeBanner(
                        id = d.id,
                        title = d.getString("title").orEmpty(),
                        subtitle = d.getString("subtitle").orEmpty(),
                        mediaType = d.getString("mediaType") ?: "IMAGE",
                        mediaUrl = url,
                        bgImageUrl = d.getString("bgImageUrl").orEmpty(),
                        bgColorHex = d.getString("bgColorHex").orEmpty(),
                        ctaLabel = d.getString("ctaLabel").orEmpty(),
                        order = d.getLong("order")?.toInt() ?: 0
                    )
                }.sortedBy { it.order }
            }.catch { emit(emptyList()) }

    fun observeQuickCategories(): Flow<List<QuickCategoryItem>> =
        db.collection("quick_categories").snapshots(MetadataChanges.EXCLUDE)
            .map { snap ->
                snap.documents.mapNotNull { d ->
                    val enabled = d.getBoolean("enabled") ?: true
                    val name = d.getString("name")?.takeIf { it.isNotBlank() } ?: return@mapNotNull null
                    if (!enabled) return@mapNotNull null
                    QuickCategoryItem(
                        id = d.id,
                        name = name,
                        subtitle = d.getString("subtitle").orEmpty(),
                        iconUrl = d.getString("iconUrl").orEmpty(),
                        targetKind = d.getString("targetKind") ?: "SCREEN",
                        order = d.getLong("order")?.toInt() ?: 0
                    )
                }.sortedBy { it.order }
            }.catch { emit(emptyList()) }

    fun observeWhyChooseUs(): Flow<List<WhyChooseItem>> =
        db.collection("why_choose_us").snapshots(MetadataChanges.EXCLUDE)
            .map { snap ->
                snap.documents.mapNotNull { d ->
                    val enabled = d.getBoolean("enabled") ?: true
                    val title = d.getString("title")?.takeIf { it.isNotBlank() } ?: return@mapNotNull null
                    if (!enabled) return@mapNotNull null
                    WhyChooseItem(
                        id = d.id,
                        title = title,
                        subtitle = d.getString("subtitle").orEmpty(),
                        imageUrl = d.getString("imageUrl").orEmpty(),
                        order = d.getLong("order")?.toInt() ?: 0
                    )
                }.sortedBy { it.order }
            }.catch { emit(emptyList()) }

    fun observeLaptopProblems(): Flow<List<DynamicLaptopProblem>> =
        db.collection("laptop_problems").snapshots(MetadataChanges.EXCLUDE)
            .map { snap ->
                snap.documents.mapNotNull { d ->
                    val enabled = d.getBoolean("enabled") ?: true
                    val title = d.getString("title")?.takeIf { it.isNotBlank() } ?: return@mapNotNull null
                    if (!enabled) return@mapNotNull null
                    val pts = (d.get("fixPoints") as? List<*>)?.mapNotNull { it as? String } ?: emptyList()
                    DynamicLaptopProblem(
                        id = d.id,
                        title = title,
                        description = d.getString("description").orEmpty(),
                        severityTag = d.getString("severityTag") ?: "Medium",
                        estimatedTime = d.getString("estimatedTime") ?: "45 min",
                        estimatedCost = d.getLong("estimatedCost")?.toInt() ?: 0,
                        linkedServiceKind = d.getString("linkedServiceKind") ?: "SCREEN",
                        fixPoints = pts,
                        hotspotZone = d.getString("hotspotZone") ?: "screen"
                    )
                }.sortedBy { it.title.lowercase(Locale.ROOT) }
            }.catch { emit(emptyList()) }

    fun observeWarrantyOffers(): Flow<List<WarrantyOffer>> =
        db.collection("warranty_offers").snapshots(MetadataChanges.EXCLUDE)
            .map { snap ->
                snap.documents.mapNotNull { d ->
                    val enabled = d.getBoolean("enabled") ?: true
                    val title = d.getString("title")?.takeIf { it.isNotBlank() } ?: return@mapNotNull null
                    if (!enabled) return@mapNotNull null
                    WarrantyOffer(
                        id = d.id,
                        title = title,
                        subtitle = d.getString("subtitle").orEmpty(),
                        badge = d.getString("badge").orEmpty(),
                        durationLabel = d.getString("durationLabel").orEmpty(),
                        price = d.getLong("price")?.toInt() ?: 0,
                        imageUrl = d.getString("imageUrl").orEmpty()
                    )
                }.sortedBy { it.title.lowercase(Locale.ROOT) }
            }.catch { emit(emptyList()) }

    fun observeFaqs(): Flow<List<SupportFaq>> =
        db.collection("support_faqs").snapshots(MetadataChanges.EXCLUDE)
            .map { snap ->
                snap.documents.mapNotNull { d ->
                    val enabled = d.getBoolean("enabled") ?: true
                    val q = d.getString("question")?.takeIf { it.isNotBlank() } ?: return@mapNotNull null
                    if (!enabled) return@mapNotNull null
                    d.getLong("order")?.toInt() to SupportFaq(
                        id = d.id,
                        question = q,
                        answer = d.getString("answer").orEmpty()
                    )
                }.sortedBy { it.first ?: 0 }.map { it.second }
            }.catch { emit(emptyList()) }

    fun observeAiConfig(): Flow<AiConfigCloud> =
        db.collection("app_settings").document("ai_config").snapshots(MetadataChanges.EXCLUDE)
            .map { d ->
                if (!d.exists()) AiConfigCloud()
                else {
                    val prompts = (d.get("systemPrompts") as? List<*>)
                        ?.mapNotNull { (it as? String)?.trim()?.takeIf { s -> s.isNotEmpty() } }
                        ?: emptyList()
                    AiConfigCloud(
                        enabled = d.getBoolean("enabled") ?: true,
                        welcomeMessage = d.getString("welcomeMessage")?.ifBlank { null }
                            ?: "Namaste! Main ARU AI Support hoon. Apni laptop problem pucho!",
                        systemPrompts = prompts
                    )
                }
            }.catch { emit(AiConfigCloud()) }

    fun observeApprovedExperts(): Flow<List<ExpertProfile>> =
        db.collection("expert_applications")
            .whereEqualTo("status", "APPROVED")
            .snapshots(MetadataChanges.EXCLUDE)
            .map { snap ->
                snap.documents.mapNotNull { docToExpert(it) }
            }.catch { emit(emptyList()) }

    fun observeMyExpertApplication(uid: String): Flow<ExpertProfile?> =
        db.collection("expert_applications").document(uid)
            .snapshots(MetadataChanges.EXCLUDE)
            .map { d -> if (d.exists()) docToExpert(d) else null }
            .catch { emit(null) }

    suspend fun submitExpertApplication(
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
    ): Result<Unit> {
        val uid = runCatching { requireUid() }.getOrElse { return Result.failure(it) }
        return runCatching {
            val safePhoto = photoUrl.trim().take(700).takeIf { it.startsWith("https://") }.orEmpty()
            db.collection("expert_applications").document(uid).set(
                mapOf(
                    "userId" to uid,
                    "displayName" to displayName.trim().ifBlank { "Expert Applicant" }.take(120),
                    "email" to email.trim().take(160),
                    "phone" to phone.trim().take(30),
                    "specialty" to specialty.trim().ifBlank { "Laptop Repair" }.take(120),
                    "experienceYears" to experienceYears.coerceIn(0, 60),
                    "bio" to bio.trim().take(500),
                    "areaName" to areaName.trim().take(120),
                    "lat" to lat,
                    "lng" to lng,
                    "photoUrl" to safePhoto,
                    "status" to "PENDING",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
        }
    }

    fun observeMyActiveCalls(uid: String): Flow<List<WebRtcCallSession>> {
        val asCaller = db.collection("call_sessions")
            .whereEqualTo("callerUid", uid)
            .snapshots(MetadataChanges.EXCLUDE)
            .map { snap -> snap.documents.mapNotNull { docToCall(it) } }
            .catch { emit(emptyList()) }

        val asExpert = db.collection("call_sessions")
            .whereEqualTo("expertUid", uid)
            .snapshots(MetadataChanges.EXCLUDE)
            .map { snap -> snap.documents.mapNotNull { docToCall(it) } }
            .catch { emit(emptyList()) }

        return combine(asCaller, asExpert) { c, e ->
            (c + e).distinctBy { it.callId }
                .filter { it.status == "RINGING" || it.status == "ACCEPTED" }
        }
    }

    suspend fun createCallSession(
        callerName: String,
        expertUid: String,
        expertName: String
    ): Result<String> {
        val uid = runCatching { requireUid() }.getOrElse { return Result.failure(it) }
        val callId = "call_${System.currentTimeMillis()}"
        return runCatching {
            db.collection("call_sessions").document(callId).set(
                mapOf(
                    "callerUid" to uid,
                    "callerName" to callerName.trim().ifBlank { "Customer" }.take(120),
                    "expertUid" to expertUid,
                    "expertName" to expertName.trim().ifBlank { "Expert" }.take(120),
                    "offerSdp" to "",
                    "answerSdp" to "",
                    "callerIce" to emptyList<String>(),
                    "calleeIce" to emptyList<String>(),
                    "status" to "RINGING",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            callId
        }
    }

    suspend fun updateExpertLiveLocation(
        displayName: String,
        areaName: String,
        lat: Double,
        lng: Double,
        isOnTrip: Boolean,
        activeBookingId: String = ""
    ): Result<Unit> {
        val uid = runCatching { requireUid() }.getOrElse { return Result.failure(it) }
        return runCatching {
            db.collection("expert_locations").document(uid).set(
                mapOf(
                    "userId" to uid,
                    "displayName" to displayName.trim().ifBlank { "ARU Expert" }.take(120),
                    "areaName" to areaName.trim().take(140),
                    "lat" to lat,
                    "lng" to lng,
                    "isOnTrip" to isOnTrip,
                    "activeBookingId" to activeBookingId.take(128),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
        }
    }

    suspend fun requestArrivalApproval(bookingId: String): Result<Unit> {
        val uid = runCatching { requireUid() }.getOrElse { return Result.failure(it) }
        return runCatching {
            db.collection("bookings").document(bookingId).update(
                mapOf(
                    "arrivalStatus" to "PENDING_USER",
                    "expertUid" to uid,
                    "statusLabel" to "Expert Arrived • Awaiting User Approval",
                    "etaText" to "At Doorstep",
                    "progress" to 0.65,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
        }
    }

    suspend fun approveExpertArrival(bookingId: String): Result<Unit> {
        runCatching { requireUid() }.getOrElse { return Result.failure(it) }
        return runCatching {
            db.collection("bookings").document(bookingId).update(
                mapOf(
                    "arrivalStatus" to "VERIFIED",
                    "arrivalVerifiedAt" to FieldValue.serverTimestamp(),
                    "workflowStage" to "OTP_VERIFIED",
                    "statusLabel" to "Customer Verified • Ready for Diagnosis",
                    "progress" to 0.42,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
        }
    }

    suspend fun sendOfferSdp(callId: String, sdpJson: String): Result<Unit> = runCatching {
        db.collection("call_sessions").document(callId).update(
            mapOf("offerSdp" to sdpJson, "updatedAt" to FieldValue.serverTimestamp())
        ).await()
    }

    suspend fun sendAnswerSdp(callId: String, sdpJson: String): Result<Unit> = runCatching {
        db.collection("call_sessions").document(callId).update(
            mapOf(
                "answerSdp" to sdpJson,
                "status" to "ACCEPTED",
                "updatedAt" to FieldValue.serverTimestamp()
            )
        ).await()
    }

    suspend fun appendIceCandidate(callId: String, isCaller: Boolean, candidateJson: String): Result<Unit> =
        runCatching {
            val field = if (isCaller) "callerIce" else "calleeIce"
            db.collection("call_sessions").document(callId).update(
                mapOf(
                    field to FieldValue.arrayUnion(candidateJson),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
        }

    suspend fun updateCallStatus(callId: String, status: String): Result<Unit> = runCatching {
        db.collection("call_sessions").document(callId).update(
            mapOf("status" to status, "updatedAt" to FieldValue.serverTimestamp())
        ).await()
    }

    private fun docToExpert(d: DocumentSnapshot): ExpertProfile? {
        val name = d.getString("displayName")?.takeIf { it.isNotBlank() } ?: return null
        return ExpertProfile(
            userId = d.getString("userId") ?: d.id,
            displayName = name,
            email = d.getString("email").orEmpty(),
            phone = d.getString("phone").orEmpty(),
            specialty = d.getString("specialty").orEmpty(),
            experienceYears = d.getLong("experienceYears")?.toInt() ?: 0,
            bio = d.getString("bio").orEmpty(),
            areaName = d.getString("areaName").orEmpty(),
            lat = d.getDouble("lat") ?: 26.9124,
            lng = d.getDouble("lng") ?: 75.7873,
            photoUrl = d.getString("photoUrl").orEmpty(),
            status = d.getString("status") ?: "PENDING"
        )
    }

    private fun docToCall(d: DocumentSnapshot): WebRtcCallSession? {
        val callerUid = d.getString("callerUid") ?: return null
        val expertUid = d.getString("expertUid") ?: return null
        val callerIce = (d.get("callerIce") as? List<*>)?.mapNotNull { it as? String } ?: emptyList()
        val calleeIce = (d.get("calleeIce") as? List<*>)?.mapNotNull { it as? String } ?: emptyList()
        return WebRtcCallSession(
            callId = d.getString("callId") ?: d.id,
            callerUid = callerUid,
            callerName = d.getString("callerName").orEmpty(),
            expertUid = expertUid,
            expertName = d.getString("expertName").orEmpty(),
            offerSdp = d.getString("offerSdp").orEmpty(),
            answerSdp = d.getString("answerSdp").orEmpty(),
            callerIce = callerIce,
            calleeIce = calleeIce,
            status = d.getString("status") ?: "RINGING"
        )
    }
}
