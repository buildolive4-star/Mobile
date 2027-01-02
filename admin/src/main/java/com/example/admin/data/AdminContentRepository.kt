package com.example.admin.data

import com.example.admin.model.AdminAiConfig
import com.example.admin.model.AdminCallSession
import com.example.admin.model.AdminCustomerProfile
import com.example.admin.model.AdminExpertApplication
import com.example.admin.model.AdminExpertLocation
import com.example.admin.model.AdminFaq
import com.example.admin.model.AdminHomeBanner
import com.example.admin.model.AdminLaptopProblem
import com.example.admin.model.AdminPriceCard
import com.example.admin.model.AdminQuickCategory
import com.example.admin.model.AdminWarrantyOffer
import com.example.admin.model.AdminWhyChooseUs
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

class AdminContentRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth
) {
    private fun requireAuth() {
        auth.currentUser?.uid ?: throw IllegalStateException("Please sign in with Google")
    }

    private fun sanitizeUrl(raw: String): String {
        val clean = raw.trim().take(700)
        return if (clean.startsWith("https://")) clean else ""
    }

    fun observeHomeBanners(): Flow<List<AdminHomeBanner>> =
        db.collection("home_banners").snapshots(MetadataChanges.EXCLUDE)
            .map { snap ->
                snap.documents.mapNotNull { d ->
                    val url = d.getString("mediaUrl").orEmpty().ifBlank { return@mapNotNull null }
                    AdminHomeBanner(
                        id = d.id,
                        title = d.getString("title").orEmpty(),
                        subtitle = d.getString("subtitle").orEmpty(),
                        mediaType = d.getString("mediaType") ?: "IMAGE",
                        mediaUrl = url,
                        bgImageUrl = d.getString("bgImageUrl").orEmpty(),
                        bgColorHex = d.getString("bgColorHex").orEmpty(),
                        ctaLabel = d.getString("ctaLabel").orEmpty(),
                        order = d.getLong("order")?.toInt() ?: 0,
                        enabled = d.getBoolean("enabled") ?: true
                    )
                }.sortedBy { it.order }
            }.catch { emit(emptyList()) }

    suspend fun upsertHomeBanner(item: AdminHomeBanner): Result<Unit> {
        runCatching { requireAuth() }.getOrElse { return Result.failure(it) }
        val id = item.id.ifBlank { "ban_${System.currentTimeMillis()}" }
        val cleanUrl = sanitizeUrl(item.mediaUrl)
        if (cleanUrl.isBlank()) return Result.failure(IllegalArgumentException("Provide a valid HTTPS ImgBB or Cloudinary URL"))
        val cleanBgImage = sanitizeUrl(item.bgImageUrl)
        val cleanBgHex = item.bgColorHex.trim().take(12).let { hex ->
            if (Regex("^#[0-9A-Fa-f]{6}([0-9A-Fa-f]{2})?$").matches(hex)) hex else ""
        }
        return runCatching {
            db.collection("home_banners").document(id).set(
                mapOf(
                    "title" to item.title.trim().take(100),
                    "subtitle" to item.subtitle.trim().take(180),
                    "mediaType" to if (item.mediaType == "GLB_3D") "GLB_3D" else "IMAGE",
                    "mediaUrl" to cleanUrl,
                    "bgImageUrl" to cleanBgImage,
                    "bgColorHex" to cleanBgHex,
                    "ctaLabel" to item.ctaLabel.trim().take(40),
                    "order" to item.order.coerceIn(0, 500),
                    "enabled" to item.enabled,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
        }
    }

    suspend fun deleteHomeBanner(id: String): Result<Unit> = runCatching {
        requireAuth()
        db.collection("home_banners").document(id).delete().await()
    }

    fun observeQuickCategories(): Flow<List<AdminQuickCategory>> =
        db.collection("quick_categories").snapshots(MetadataChanges.EXCLUDE)
            .map { snap ->
                snap.documents.mapNotNull { d ->
                    val name = d.getString("name")?.takeIf { it.isNotBlank() } ?: return@mapNotNull null
                    AdminQuickCategory(
                        id = d.id,
                        name = name,
                        subtitle = d.getString("subtitle").orEmpty(),
                        iconUrl = d.getString("iconUrl").orEmpty(),
                        targetKind = d.getString("targetKind") ?: "SCREEN",
                        order = d.getLong("order")?.toInt() ?: 0,
                        enabled = d.getBoolean("enabled") ?: true
                    )
                }.sortedBy { it.order }
            }.catch { emit(emptyList()) }

    suspend fun upsertQuickCategory(item: AdminQuickCategory): Result<Unit> = runCatching {
        requireAuth()
        val id = item.id.ifBlank { "cat_${System.currentTimeMillis()}" }
        db.collection("quick_categories").document(id).set(
            mapOf(
                "name" to item.name.trim().take(60),
                "subtitle" to item.subtitle.trim().take(100),
                "iconUrl" to sanitizeUrl(item.iconUrl),
                "targetKind" to item.targetKind.trim().ifBlank { "SCREEN" }.take(40),
                "order" to item.order.coerceIn(0, 500),
                "enabled" to item.enabled,
                "updatedAt" to FieldValue.serverTimestamp()
            )
        ).await()
    }

    suspend fun deleteQuickCategory(id: String): Result<Unit> = runCatching {
        requireAuth()
        db.collection("quick_categories").document(id).delete().await()
    }

    fun observeWhyChooseUs(): Flow<List<AdminWhyChooseUs>> =
        db.collection("why_choose_us").snapshots(MetadataChanges.EXCLUDE)
            .map { snap ->
                snap.documents.mapNotNull { d ->
                    val title = d.getString("title")?.takeIf { it.isNotBlank() } ?: return@mapNotNull null
                    AdminWhyChooseUs(
                        id = d.id,
                        title = title,
                        subtitle = d.getString("subtitle").orEmpty(),
                        imageUrl = d.getString("imageUrl").orEmpty(),
                        order = d.getLong("order")?.toInt() ?: 0,
                        enabled = d.getBoolean("enabled") ?: true
                    )
                }.sortedBy { it.order }
            }.catch { emit(emptyList()) }

    suspend fun upsertWhyChooseUs(item: AdminWhyChooseUs): Result<Unit> = runCatching {
        requireAuth()
        val id = item.id.ifBlank { "why_${System.currentTimeMillis()}" }
        db.collection("why_choose_us").document(id).set(
            mapOf(
                "title" to item.title.trim().take(80),
                "subtitle" to item.subtitle.trim().take(180),
                "imageUrl" to sanitizeUrl(item.imageUrl),
                "order" to item.order.coerceIn(0, 500),
                "enabled" to item.enabled,
                "updatedAt" to FieldValue.serverTimestamp()
            )
        ).await()
    }

    suspend fun deleteWhyChooseUs(id: String): Result<Unit> = runCatching {
        requireAuth()
        db.collection("why_choose_us").document(id).delete().await()
    }

    fun observeLaptopProblems(): Flow<List<AdminLaptopProblem>> =
        db.collection("laptop_problems").snapshots(MetadataChanges.EXCLUDE)
            .map { snap ->
                snap.documents.mapNotNull { d ->
                    val title = d.getString("title")?.takeIf { it.isNotBlank() } ?: return@mapNotNull null
                    val pts = (d.get("fixPoints") as? List<*>)?.mapNotNull { it as? String } ?: emptyList()
                    AdminLaptopProblem(
                        id = d.id,
                        title = title,
                        description = d.getString("description").orEmpty(),
                        severityTag = d.getString("severityTag") ?: "Medium",
                        estimatedTime = d.getString("estimatedTime") ?: "45 min",
                        estimatedCost = d.getLong("estimatedCost")?.toInt() ?: 0,
                        linkedServiceKind = d.getString("linkedServiceKind") ?: "SCREEN",
                        fixPoints = pts,
                        hotspotZone = d.getString("hotspotZone") ?: "screen",
                        enabled = d.getBoolean("enabled") ?: true
                    )
                }.sortedBy { it.title.lowercase(Locale.ROOT) }
            }.catch { emit(emptyList()) }

    suspend fun upsertLaptopProblem(item: AdminLaptopProblem): Result<Unit> = runCatching {
        requireAuth()
        val id = item.id.ifBlank { "prob_${System.currentTimeMillis()}" }
        db.collection("laptop_problems").document(id).set(
            mapOf(
                "title" to item.title.trim().take(80),
                "description" to item.description.trim().take(280),
                "severityTag" to item.severityTag.trim().ifBlank { "Medium" }.take(40),
                "estimatedTime" to item.estimatedTime.trim().ifBlank { "45 min" }.take(40),
                "estimatedCost" to item.estimatedCost.coerceIn(0, 100000),
                "linkedServiceKind" to item.linkedServiceKind.trim().ifBlank { "SCREEN" }.take(40),
                "fixPoints" to item.fixPoints.map { it.trim() }.filter { it.isNotBlank() }.take(10),
                "hotspotZone" to item.hotspotZone.trim().ifBlank { "screen" }.take(40),
                "enabled" to item.enabled,
                "updatedAt" to FieldValue.serverTimestamp()
            )
        ).await()
    }

    suspend fun deleteLaptopProblem(id: String): Result<Unit> = runCatching {
        requireAuth()
        db.collection("laptop_problems").document(id).delete().await()
    }

    fun observeWarrantyOffers(): Flow<List<AdminWarrantyOffer>> =
        db.collection("warranty_offers").snapshots(MetadataChanges.EXCLUDE)
            .map { snap ->
                snap.documents.mapNotNull { d ->
                    val title = d.getString("title")?.takeIf { it.isNotBlank() } ?: return@mapNotNull null
                    AdminWarrantyOffer(
                        id = d.id,
                        title = title,
                        subtitle = d.getString("subtitle").orEmpty(),
                        badge = d.getString("badge").orEmpty(),
                        durationLabel = d.getString("durationLabel").orEmpty(),
                        price = d.getLong("price")?.toInt() ?: 0,
                        imageUrl = d.getString("imageUrl").orEmpty(),
                        enabled = d.getBoolean("enabled") ?: true
                    )
                }.sortedBy { it.title.lowercase(Locale.ROOT) }
            }.catch { emit(emptyList()) }

    suspend fun upsertWarrantyOffer(item: AdminWarrantyOffer): Result<Unit> = runCatching {
        requireAuth()
        val id = item.id.ifBlank { "war_${System.currentTimeMillis()}" }
        db.collection("warranty_offers").document(id).set(
            mapOf(
                "title" to item.title.trim().take(100),
                "subtitle" to item.subtitle.trim().take(240),
                "badge" to item.badge.trim().take(40),
                "durationLabel" to item.durationLabel.trim().take(60),
                "price" to item.price.coerceIn(0, 100000),
                "imageUrl" to sanitizeUrl(item.imageUrl),
                "enabled" to item.enabled,
                "updatedAt" to FieldValue.serverTimestamp()
            )
        ).await()
    }

    suspend fun deleteWarrantyOffer(id: String): Result<Unit> = runCatching {
        requireAuth()
        db.collection("warranty_offers").document(id).delete().await()
    }

    fun observePriceCards(): Flow<List<AdminPriceCard>> =
        db.collection("price_cards").snapshots(MetadataChanges.EXCLUDE)
            .map { snap ->
                snap.documents.mapNotNull { d ->
                    val title = d.getString("issueTitle")?.takeIf { it.isNotBlank() } ?: return@mapNotNull null
                    AdminPriceCard(
                        id = d.id,
                        issueTitle = title,
                        category = d.getString("category") ?: "Hardware",
                        serviceKind = d.getString("serviceKind") ?: "SCREEN",
                        partsPrice = d.getLong("partsPrice")?.toInt() ?: 0,
                        labourPrice = d.getLong("labourPrice")?.toInt() ?: 0,
                        warrantyLabel = d.getString("warrantyLabel").orEmpty(),
                        details = d.getString("details").orEmpty(),
                        enabled = d.getBoolean("enabled") ?: true
                    )
                }.sortedBy { it.issueTitle.lowercase(Locale.ROOT) }
            }.catch { emit(emptyList()) }

    suspend fun upsertPriceCard(item: AdminPriceCard): Result<Unit> = runCatching {
        requireAuth()
        val id = item.id.ifBlank { "pc_${System.currentTimeMillis()}" }
        db.collection("price_cards").document(id).set(
            mapOf(
                "issueTitle" to item.issueTitle.trim().take(120),
                "category" to item.category.trim().ifBlank { "Hardware" }.take(60),
                "serviceKind" to item.serviceKind.trim().ifBlank { "SCREEN" }.take(40),
                "partsPrice" to item.partsPrice.coerceIn(0, 100000),
                "labourPrice" to item.labourPrice.coerceIn(0, 50000),
                "warrantyLabel" to item.warrantyLabel.trim().take(60),
                "details" to item.details.trim().take(500),
                "enabled" to item.enabled,
                "updatedAt" to FieldValue.serverTimestamp()
            )
        ).await()
    }

    suspend fun deletePriceCard(id: String): Result<Unit> = runCatching {
        requireAuth()
        db.collection("price_cards").document(id).delete().await()
    }

    fun observeFaqs(): Flow<List<AdminFaq>> =
        db.collection("support_faqs").snapshots(MetadataChanges.EXCLUDE)
            .map { snap ->
                snap.documents.mapNotNull { d ->
                    val q = d.getString("question")?.takeIf { it.isNotBlank() } ?: return@mapNotNull null
                    AdminFaq(
                        id = d.id,
                        question = q,
                        answer = d.getString("answer").orEmpty(),
                        order = d.getLong("order")?.toInt() ?: 0,
                        enabled = d.getBoolean("enabled") ?: true
                    )
                }.sortedBy { it.order }
            }.catch { emit(emptyList()) }

    suspend fun upsertFaq(item: AdminFaq): Result<Unit> = runCatching {
        requireAuth()
        val id = item.id.ifBlank { "faq_${System.currentTimeMillis()}" }
        db.collection("support_faqs").document(id).set(
            mapOf(
                "question" to item.question.trim().take(220),
                "answer" to item.answer.trim().take(800),
                "order" to item.order.coerceIn(0, 500),
                "enabled" to item.enabled,
                "updatedAt" to FieldValue.serverTimestamp()
            )
        ).await()
    }

    suspend fun deleteFaq(id: String): Result<Unit> = runCatching {
        requireAuth()
        db.collection("support_faqs").document(id).delete().await()
    }

    fun observeAiConfig(): Flow<AdminAiConfig> =
        db.collection("app_settings").document("ai_config").snapshots(MetadataChanges.EXCLUDE)
            .map { d ->
                if (!d.exists()) AdminAiConfig()
                else {
                    val prompts = (d.get("systemPrompts") as? List<*>)
                        ?.mapNotNull { (it as? String)?.trim()?.takeIf { s -> s.isNotEmpty() } }
                        ?: emptyList()
                    AdminAiConfig(
                        enabled = d.getBoolean("enabled") ?: true,
                        welcomeMessage = d.getString("welcomeMessage")?.ifBlank { null }
                            ?: "Namaste! Main ARU AI Support hoon. Apni laptop problem pucho!",
                        systemPrompts = prompts
                    )
                }
            }.catch { emit(AdminAiConfig()) }

    suspend fun saveAiConfig(cfg: AdminAiConfig): Result<Unit> = runCatching {
        requireAuth()
        db.collection("app_settings").document("ai_config").set(
            mapOf(
                "enabled" to cfg.enabled,
                "welcomeMessage" to cfg.welcomeMessage.trim().take(240),
                "systemPrompts" to cfg.systemPrompts.map { it.trim() }.filter { it.isNotEmpty() }.take(25),
                "updatedAt" to FieldValue.serverTimestamp()
            )
        ).await()
    }

    fun observeExpertApplications(): Flow<List<AdminExpertApplication>> =
        db.collection("expert_applications").snapshots(MetadataChanges.EXCLUDE)
            .map { snap ->
                snap.documents.mapNotNull { d ->
                    val name = d.getString("displayName")?.takeIf { it.isNotBlank() } ?: return@mapNotNull null
                    AdminExpertApplication(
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
                }.sortedBy { if (it.status == "PENDING") 0 else if (it.status == "APPROVED") 1 else 2 }
            }.catch { emit(emptyList()) }

    suspend fun setExpertStatus(userId: String, status: String): Result<Unit> = runCatching {
        requireAuth()
        db.collection("expert_applications").document(userId).update(
            mapOf(
                "status" to status,
                "updatedAt" to FieldValue.serverTimestamp()
            )
        ).await()
    }

    fun observeCustomers(): Flow<List<AdminCustomerProfile>> =
        db.collection("users").snapshots(MetadataChanges.EXCLUDE)
            .map { snap ->
                snap.documents.mapNotNull { d ->
                    val name = d.getString("displayName")?.takeIf { it.isNotBlank() } ?: return@mapNotNull null
                    AdminCustomerProfile(
                        userId = d.getString("userId") ?: d.id,
                        displayName = name,
                        email = d.getString("email").orEmpty(),
                        phone = d.getString("phone").orEmpty(),
                        savedAddress = d.getString("savedAddress").orEmpty(),
                        cityName = d.getString("cityName").orEmpty(),
                        photoUrl = d.getString("photoUrl").orEmpty()
                    )
                }.sortedBy { it.displayName.lowercase(Locale.ROOT) }
            }.catch { emit(emptyList()) }

    fun observeExpertLocations(): Flow<List<AdminExpertLocation>> =
        db.collection("expert_locations").snapshots(MetadataChanges.EXCLUDE)
            .map { snap ->
                snap.documents.mapNotNull { d ->
                    val uid = d.getString("userId") ?: d.id
                    if (uid.isBlank()) return@mapNotNull null
                    AdminExpertLocation(
                        userId = uid,
                        displayName = d.getString("displayName").orEmpty().ifBlank { "Field Expert" },
                        areaName = d.getString("areaName").orEmpty(),
                        lat = d.getDouble("lat") ?: 26.9124,
                        lng = d.getDouble("lng") ?: 75.7873,
                        isOnTrip = d.getBoolean("isOnTrip") ?: false,
                        activeBookingId = d.getString("activeBookingId").orEmpty(),
                        updatedAtMillis = d.getTimestamp("updatedAt")?.toDate()?.time ?: 0L
                    )
                }.sortedWith(compareByDescending<AdminExpertLocation> { it.isOnTrip }.thenByDescending { it.updatedAtMillis })
            }.catch { emit(emptyList()) }

    private fun DocumentSnapshot.toCallSession(): AdminCallSession? {
        val status = getString("status") ?: return null
        return AdminCallSession(
            callId = id,
            callerUid = getString("callerUid").orEmpty(),
            callerName = getString("callerName").orEmpty().ifBlank { "ARU Admin" },
            expertUid = getString("expertUid").orEmpty(),
            expertName = getString("expertName").orEmpty().ifBlank { "Field Expert" },
            offerSdp = getString("offerSdp").orEmpty(),
            answerSdp = getString("answerSdp").orEmpty(),
            callerIce = (get("callerIce") as? List<*>)?.mapNotNull { it as? String } ?: emptyList(),
            calleeIce = (get("calleeIce") as? List<*>)?.mapNotNull { it as? String } ?: emptyList(),
            status = status
        )
    }

    fun observeActiveAdminCalls(adminUid: String): Flow<List<AdminCallSession>> {
        val asCaller = db.collection("call_sessions")
            .whereEqualTo("callerUid", adminUid)
            .snapshots(MetadataChanges.EXCLUDE)
            .map { snap -> snap.documents.mapNotNull { it.toCallSession() } }
            .catch { emit(emptyList()) }
        val asCallee = db.collection("call_sessions")
            .whereEqualTo("expertUid", adminUid)
            .snapshots(MetadataChanges.EXCLUDE)
            .map { snap -> snap.documents.mapNotNull { it.toCallSession() } }
            .catch { emit(emptyList()) }
        return combine(asCaller, asCallee) { a, b ->
            (a + b)
                .distinctBy { it.callId }
                .filter { it.status == "RINGING" || it.status == "ACCEPTED" }
        }
    }

    suspend fun createCheckInCall(
        callerName: String,
        expertUid: String,
        expertName: String
    ): Result<String> = runCatching {
        val uid = auth.currentUser?.uid ?: throw IllegalStateException("Sign in first")
        val callId = "call_${System.currentTimeMillis()}"
        db.collection("call_sessions").document(callId).set(
            mapOf(
                "callerUid" to uid,
                "callerName" to callerName.trim().ifBlank { "ARU Admin" }.take(100),
                "expertUid" to expertUid,
                "expertName" to expertName.trim().ifBlank { "Field Expert" }.take(100),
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

    suspend fun sendOfferSdp(callId: String, sdp: String): Result<Unit> = runCatching {
        requireAuth()
        db.collection("call_sessions").document(callId).update(
            mapOf("offerSdp" to sdp.take(20000), "updatedAt" to FieldValue.serverTimestamp())
        ).await()
    }

    suspend fun sendAnswerSdp(callId: String, sdp: String): Result<Unit> = runCatching {
        requireAuth()
        db.collection("call_sessions").document(callId).update(
            mapOf("answerSdp" to sdp.take(20000), "status" to "ACCEPTED", "updatedAt" to FieldValue.serverTimestamp())
        ).await()
    }

    suspend fun appendIceCandidate(callId: String, isCaller: Boolean, candidateJson: String): Result<Unit> = runCatching {
        requireAuth()
        val field = if (isCaller) "callerIce" else "calleeIce"
        db.collection("call_sessions").document(callId).update(
            mapOf(field to FieldValue.arrayUnion(candidateJson), "updatedAt" to FieldValue.serverTimestamp())
        ).await()
    }

    suspend fun updateCallStatus(callId: String, status: String): Result<Unit> = runCatching {
        requireAuth()
        db.collection("call_sessions").document(callId).update(
            mapOf("status" to status, "updatedAt" to FieldValue.serverTimestamp())
        ).await()
    }
}
