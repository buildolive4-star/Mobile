package com.example.data

import com.example.model.BookingStatus
import com.example.model.FixoraSeedData
import com.example.model.LaptopBooking
import com.example.model.LaptopBrand
import com.example.model.LaptopModel
import com.example.model.LaptopService
import com.example.model.LaptopServiceKind
import com.example.model.OfferItem
import com.example.model.SupportChatMessage
import com.example.model.SupportComplaint
import com.example.model.Technician
import com.example.model.TrackingMilestone
import com.example.model.UserPriceCard
import com.example.ui.components.quickAccentForService
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.DocumentSnapshot.ServerTimestampBehavior
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.MetadataChanges
import com.google.firebase.firestore.SetOptions
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class UserProfileCloud(
    val userId: String,
    val displayName: String,
    val email: String = "",
    val phone: String = "",
    val photoUrl: String = "",
    val loyaltyPoints: Int,
    val primeActive: Boolean,
    val pushNotificationsEnabled: Boolean,
    val liveEtaAlertsEnabled: Boolean,
    val autoWarrantySyncEnabled: Boolean,
    val savedAddress: String = "",
    val cityName: String = "",
    val lat: Double = 0.0,
    val lng: Double = 0.0
)

data class StorefrontConfigCloud(
    val storeName: String = "ARU",
    val tagline: String = "Doorstep Laptop Care",
    val supportPhone: String = "",
    val whatsappNumber: String = "",
    val whatsappNumbers: List<String> = emptyList(),
    val gstImageUrl: String = "",
    val customProblemFee: Int = 199,
    val serviceAreas: List<String> = emptyList()
)

class AruFirestoreRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth
) {
    private fun requireUid(): String =
        auth.currentUser?.uid ?: throw IllegalStateException("Please sign in with Google first")

    fun observeUserBookings(uid: String): Flow<List<LaptopBooking>> =
        db.collection("bookings")
            .whereEqualTo("userId", uid)
            .snapshots(MetadataChanges.EXCLUDE)
            .map { snap ->
                snap.documents
                    .sortedByDescending { doc ->
                        doc.getTimestamp("createdAt", ServerTimestampBehavior.ESTIMATE)?.toDate()?.time ?: 0L
                    }
                    .mapNotNull { docToBooking(it) }
            }
            .catch { e ->
                handleFirestoreError(e, OperationType.LIST, "bookings")
                emit(emptyList())
            }

    fun observeStorefrontConfig(): Flow<StorefrontConfigCloud> =
        db.collection("app_settings").document("storefront")
            .snapshots(MetadataChanges.EXCLUDE)
            .map { doc ->
                if (!doc.exists()) {
                    StorefrontConfigCloud()
                } else {
                    @Suppress("UNCHECKED_CAST")
                    val areas = (doc.get("serviceAreas") as? List<*>)
                        ?.mapNotNull { (it as? String)?.trim()?.takeIf { s -> s.isNotEmpty() } }
                        ?: emptyList()
                    val waList = (doc.get("whatsappNumbers") as? List<*>)
                        ?.mapNotNull { (it as? String)?.trim()?.takeIf { s -> s.isNotEmpty() } }
                        ?: emptyList()
                    StorefrontConfigCloud(
                        storeName = doc.getString("storeName")?.ifBlank { null } ?: "ARU",
                        tagline = doc.getString("tagline")?.ifBlank { null } ?: "Doorstep Laptop Care",
                        supportPhone = doc.getString("supportPhone").orEmpty(),
                        whatsappNumber = doc.getString("whatsappNumber").orEmpty(),
                        whatsappNumbers = waList,
                        gstImageUrl = doc.getString("gstImageUrl").orEmpty(),
                        customProblemFee = doc.getLong("defaultVisitCharge")?.toInt()
                            ?: doc.getLong("customProblemFee")?.toInt()
                            ?: 199,
                        serviceAreas = areas
                    )
                }
            }
            .catch { e ->
                handleFirestoreError(e, OperationType.GET, "app_settings/storefront")
                emit(StorefrontConfigCloud())
            }

    fun observePriceCards(): Flow<List<UserPriceCard>> =
        db.collection("price_cards")
            .snapshots(MetadataChanges.EXCLUDE)
            .map { snap ->
                snap.documents.mapNotNull { doc ->
                    val enabled = doc.getBoolean("enabled") ?: true
                    if (!enabled) return@mapNotNull null
                    val issueTitle = doc.getString("issueTitle")?.takeIf { it.isNotBlank() } ?: return@mapNotNull null
                    UserPriceCard(
                        id = doc.id,
                        issueTitle = issueTitle,
                        category = doc.getString("category").orEmpty().ifBlank { "Laptop Repair" },
                        serviceKind = doc.getString("serviceKind").orEmpty().ifBlank { "SCREEN" },
                        partsPrice = doc.getLong("partsPrice")?.toInt() ?: 0,
                        labourPrice = doc.getLong("labourPrice")?.toInt() ?: 0,
                        warrantyLabel = doc.getString("warrantyLabel").orEmpty().ifBlank { "3 Months" },
                        details = doc.getString("details").orEmpty(),
                        enabled = true
                    )
                }.sortedBy { it.issueTitle.lowercase() }
            }
            .catch { emit(emptyList()) }

    fun observeTechnicians(): Flow<List<Technician>> =
        db.collection("technicians")
            .snapshots(MetadataChanges.EXCLUDE)
            .map { snap ->
                snap.documents.mapIndexedNotNull { idx, doc -> docToTechnician(idx, doc) }
            }
            .catch { e ->
                handleFirestoreError(e, OperationType.LIST, "technicians")
                emit(emptyList())
            }

    fun observeServiceCatalog(): Flow<List<LaptopService>> =
        db.collection("catalog_services")
            .snapshots(MetadataChanges.EXCLUDE)
            .map { snap ->
                snap.documents.mapNotNull { doc ->
                    val enabled = doc.getBoolean("enabled") ?: true
                    if (!enabled) return@mapNotNull null
                    val name = doc.getString("name")?.trim()?.takeIf { it.isNotEmpty() } ?: return@mapNotNull null
                    val kindStr = doc.getString("kind") ?: inferKindFromName(name).name
                    val kind = runCatching { LaptopServiceKind.valueOf(kindStr) }
                        .getOrDefault(inferKindFromName(name))
                    val (accent, secondary) = quickAccentForService(kind)
                    val price = doc.getLong("price")?.toInt() ?: 0
                    val originalPrice = doc.getLong("originalPrice")?.toInt()?.takeIf { it >= price }
                        ?: (price + 400)
                    LaptopService(
                        id = doc.id,
                        kind = kind,
                        name = name,
                        category = doc.getString("category")?.ifBlank { null } ?: "Repair",
                        shortDesc = doc.getString("shortDesc")?.ifBlank { null } ?: "Certified laptop repair by ARU engineer",
                        startingPrice = price,
                        originalPrice = originalPrice,
                        duration = doc.getString("duration")?.ifBlank { null } ?: "45 min",
                        warrantyLabel = doc.getString("warrantyLabel")?.ifBlank { null } ?: "6 Mo",
                        accentColor = accent,
                        secondaryColor = secondary,
                        imageUrl = doc.getString("imageUrl") ?: "",
                        isPopular = doc.getBoolean("isPopular") ?: false,
                        isRecommended = doc.getBoolean("isRecommended") ?: false
                    )
                }.sortedBy { it.name.lowercase() }
            }
            .catch { e ->
                handleFirestoreError(e, OperationType.LIST, "catalog_services")
                emit(emptyList())
            }

    fun observeBrandCatalog(): Flow<List<LaptopBrand>> =
        db.collection("catalog_brands")
            .snapshots(MetadataChanges.EXCLUDE)
            .map { snap ->
                snap.documents.mapIndexedNotNull { idx, doc ->
                    val name = doc.getString("name")?.trim()?.takeIf { it.isNotEmpty() } ?: return@mapIndexedNotNull null
                    val accentIndex = doc.getLong("accentIndex")?.toInt() ?: idx
                    val (accentStart, accentEnd) = FixoraSeedData.paletteForIndex(accentIndex)
                    LaptopBrand(
                        id = doc.id,
                        name = name,
                        monogram = doc.getString("monogram")?.ifBlank { null } ?: name.take(2).uppercase(),
                        popularModelsText = doc.getString("popularModelsText") ?: "",
                        accentStart = accentStart,
                        accentEnd = accentEnd,
                        modelCount = 0,
                        imageUrl = doc.getString("imageUrl") ?: ""
                    )
                }.sortedBy { it.name.lowercase() }
            }
            .catch { e ->
                handleFirestoreError(e, OperationType.LIST, "catalog_brands")
                emit(emptyList())
            }

    fun observeModelCatalog(): Flow<List<LaptopModel>> =
        db.collection("catalog_models")
            .snapshots(MetadataChanges.EXCLUDE)
            .map { snap ->
                snap.documents.mapNotNull { doc ->
                    val name = doc.getString("name")?.trim()?.takeIf { it.isNotEmpty() } ?: return@mapNotNull null
                    val rawFinishes = (doc.get("finishes") as? List<*>)
                        ?.mapNotNull { (it as? String)?.trim()?.takeIf { s -> s.isNotEmpty() } }
                        ?: emptyList()
                    LaptopModel(
                        id = doc.id,
                        brandId = doc.getString("brandId") ?: "",
                        brandName = doc.getString("brandName") ?: "",
                        name = name,
                        processor = doc.getString("processor") ?: "Standard CPU",
                        ram = doc.getString("ram") ?: "16 GB",
                        storage = doc.getString("storage") ?: "512 GB SSD",
                        screenSize = doc.getString("screenSize") ?: "14\" / 15.6\"",
                        startingRepairPrice = doc.getLong("startingRepairPrice")?.toInt() ?: 999,
                        finishes = rawFinishes.map { mapAdminFinish(it) },
                        imageUrl = doc.getString("imageUrl") ?: "",
                        glbUrl = doc.getString("glbUrl") ?: "",
                        isPopular = doc.getBoolean("isPopular") ?: false
                    )
                }.sortedBy { it.name.lowercase() }
            }
            .catch { e ->
                handleFirestoreError(e, OperationType.LIST, "catalog_models")
                emit(emptyList())
            }

    fun observeOfferCatalog(): Flow<List<OfferItem>> =
        db.collection("catalog_offers")
            .snapshots(MetadataChanges.EXCLUDE)
            .map { snap ->
                snap.documents.mapIndexedNotNull { idx, doc ->
                    val enabled = doc.getBoolean("enabled") ?: true
                    if (!enabled) return@mapIndexedNotNull null
                    val code = doc.getString("code")?.trim()?.takeIf { it.isNotEmpty() } ?: return@mapIndexedNotNull null
                    val title = doc.getString("title")?.trim()?.takeIf { it.isNotEmpty() } ?: return@mapIndexedNotNull null
                    val (startCol, endCol) = FixoraSeedData.paletteForIndex(idx + 1)
                    val discount = doc.getLong("discountAmount")?.toInt() ?: 0
                    OfferItem(
                        id = doc.id,
                        code = code,
                        badge = doc.getString("badge")?.ifBlank { null } ?: "SAVE ₹$discount",
                        title = title,
                        subtitle = doc.getString("subtitle")?.ifBlank { null } ?: "Valid on orders ₹${doc.getLong("minOrder")?.toInt() ?: 0}+",
                        discountAmount = discount,
                        minOrder = doc.getLong("minOrder")?.toInt() ?: 0,
                        category = doc.getString("category")?.ifBlank { null } ?: "Promo",
                        startColor = startCol,
                        endColor = endCol,
                        imageUrl = doc.getString("imageUrl") ?: ""
                    )
                }
            }
            .catch { e ->
                handleFirestoreError(e, OperationType.LIST, "catalog_offers")
                emit(emptyList())
            }

    fun observeSupportMessages(uid: String): Flow<List<SupportChatMessage>> =
        db.collection("support_messages")
            .whereEqualTo("userId", uid)
            .snapshots(MetadataChanges.EXCLUDE)
            .map { snap ->
                snap.documents
                    .sortedBy { doc ->
                        doc.getTimestamp("createdAt", ServerTimestampBehavior.ESTIMATE)?.toDate()?.time ?: 0L
                    }
                    .mapNotNull { doc ->
                        val text = doc.getString("text") ?: return@mapNotNull null
                        val ts = doc.getTimestamp("createdAt", ServerTimestampBehavior.ESTIMATE)?.toDate()
                        val label = doc.getString("timeLabel") ?: formatTime(ts)
                        SupportChatMessage(
                            id = doc.id,
                            text = text,
                            isFromUser = doc.getBoolean("fromUser") ?: true,
                            time = label
                        )
                    }
            }
            .catch { e ->
                handleFirestoreError(e, OperationType.LIST, "support_messages")
                emit(emptyList())
            }

    fun observeComplaints(uid: String): Flow<List<SupportComplaint>> =
        db.collection("support_complaints")
            .whereEqualTo("userId", uid)
            .snapshots(MetadataChanges.EXCLUDE)
            .map { snap ->
                snap.documents
                    .sortedByDescending { doc ->
                        doc.getTimestamp("createdAt", ServerTimestampBehavior.ESTIMATE)?.toDate()?.time ?: 0L
                    }
                    .mapNotNull { doc ->
                        val subject = doc.getString("subject") ?: return@mapNotNull null
                        SupportComplaint(
                            id = doc.id,
                            subject = subject,
                            status = doc.getString("status") ?: "Open • Assigned",
                            adminLocation = doc.getString("adminLocation").orEmpty(),
                            adminNote = doc.getString("adminNote").orEmpty(),
                            approved = doc.getBoolean("approved") ?: false,
                            updatedAgo = doc.getString("updatedAgo") ?: "Just now"
                        )
                    }
            }
            .catch { e ->
                handleFirestoreError(e, OperationType.LIST, "support_complaints")
                emit(emptyList())
            }

    fun observeUserProfile(uid: String): Flow<UserProfileCloud?> =
        db.collection("users").document(uid)
            .snapshots(MetadataChanges.EXCLUDE)
            .map { doc ->
                if (!doc.exists()) null
                else UserProfileCloud(
                    userId = doc.getString("userId") ?: uid,
                    displayName = doc.getString("displayName") ?: "ARU Customer",
                    email = doc.getString("email").orEmpty(),
                    phone = doc.getString("phone").orEmpty(),
                    photoUrl = doc.getString("photoUrl").orEmpty(),
                    loyaltyPoints = doc.getLong("loyaltyPoints")?.toInt() ?: 0,
                    primeActive = doc.getBoolean("primeActive") ?: false,
                    pushNotificationsEnabled = doc.getBoolean("pushNotificationsEnabled") ?: true,
                    liveEtaAlertsEnabled = doc.getBoolean("liveEtaAlertsEnabled") ?: true,
                    autoWarrantySyncEnabled = doc.getBoolean("autoWarrantySyncEnabled") ?: true,
                    savedAddress = doc.getString("savedAddress") ?: "",
                    cityName = doc.getString("cityName") ?: "",
                    lat = doc.getDouble("lat") ?: 0.0,
                    lng = doc.getDouble("lng") ?: 0.0
                )
            }
            .catch { e ->
                handleFirestoreError(e, OperationType.GET, "users/$uid")
                emit(null)
            }

    suspend fun ensureUserProfile(
        displayName: String,
        email: String = "",
        photoUrl: String = ""
    ): Result<Unit> {
        val uid = runCatching { requireUid() }.getOrElse { return Result.failure(it) }
        val ref = db.collection("users").document(uid)
        return try {
            val snap = ref.get().await()
            val safePhoto = photoUrl.trim().take(700).takeIf { it.startsWith("https://") }.orEmpty()
            if (!snap.exists()) {
                val safeName = displayName.trim().ifBlank { "ARU Customer" }.take(120)
                ref.set(
                    mapOf(
                        "userId" to uid,
                        "displayName" to safeName,
                        "email" to email.trim().take(160),
                        "phone" to "",
                        "photoUrl" to safePhoto,
                        "loyaltyPoints" to 0,
                        "primeActive" to false,
                        "pushNotificationsEnabled" to true,
                        "liveEtaAlertsEnabled" to true,
                        "autoWarrantySyncEnabled" to true,
                        "savedAddress" to "",
                        "cityName" to (FixoraSeedData.locations.firstOrNull() ?: ""),
                        "lat" to 0.0,
                        "lng" to 0.0,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else if (email.isNotBlank() || safePhoto.isNotBlank()) {
                ref.set(
                    mapOf(
                        "email" to email.trim().take(160),
                        "photoUrl" to safePhoto,
                        "updatedAt" to FieldValue.serverTimestamp()
                    ),
                    SetOptions.merge()
                ).await()
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(handleFirestoreError(e, OperationType.WRITE, "users/$uid"))
        }
    }

    suspend fun updateUserProfileFields(profile: UserProfileCloud): Result<Unit> {
        val uid = runCatching { requireUid() }.getOrElse { return Result.failure(it) }
        return try {
            val safePhoto = profile.photoUrl.trim().take(700).takeIf { it.startsWith("https://") }.orEmpty()
            db.collection("users").document(uid).set(
                mapOf(
                    "userId" to uid,
                    "displayName" to profile.displayName.trim().ifBlank { "ARU Customer" }.take(120),
                    "email" to profile.email.trim().take(160),
                    "phone" to profile.phone.trim().take(30),
                    "photoUrl" to safePhoto,
                    "loyaltyPoints" to profile.loyaltyPoints.coerceIn(0, 1_000_000),
                    "primeActive" to profile.primeActive,
                    "pushNotificationsEnabled" to profile.pushNotificationsEnabled,
                    "liveEtaAlertsEnabled" to profile.liveEtaAlertsEnabled,
                    "autoWarrantySyncEnabled" to profile.autoWarrantySyncEnabled,
                    "savedAddress" to profile.savedAddress.trim().take(260),
                    "cityName" to profile.cityName.trim().take(80),
                    "lat" to profile.lat,
                    "lng" to profile.lng,
                    "updatedAt" to FieldValue.serverTimestamp()
                ),
                SetOptions.merge()
            ).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(handleFirestoreError(e, OperationType.UPDATE, "users/$uid"))
        }
    }

    suspend fun createBooking(booking: LaptopBooking, serviceId: String): Result<Unit> {
        val uid = runCatching { requireUid() }.getOrElse { return Result.failure(it) }
        return try {
            val payload = mapOf(
                "userId" to uid,
                "customerName" to booking.customerName.trim().take(120),
                "customerPhone" to booking.customerPhone.trim().take(30),
                "customerLat" to booking.customerLat,
                "customerLng" to booking.customerLng,
                "serviceId" to serviceId.ifBlank { "custom" }.take(80),
                "serviceName" to booking.serviceName.ifBlank { "Laptop Repair" }.take(120),
                "serviceKind" to booking.serviceKind.name.take(40),
                "laptopName" to booking.laptopName.ifBlank { "Laptop" }.take(120),
                "brandName" to booking.brandName.ifBlank { "ARU" }.take(64),
                "technicianId" to booking.technicianId.ifBlank { "unassigned" }.take(80),
                "price" to booking.price.coerceIn(0, 200_000),
                "discount" to booking.discount.coerceIn(0, 50_000),
                "status" to BookingStatus.PENDING.name,
                "statusLabel" to booking.statusLabel.take(100),
                "etaText" to booking.etaText.take(64),
                "progress" to booking.progress.coerceIn(0f, 1f).toDouble(),
                "scheduledLabel" to booking.scheduledLabel.take(100),
                "paymentLabel" to booking.paymentLabel.take(80),
                "destX" to booking.destX.coerceIn(0f, 1f).toDouble(),
                "destY" to booking.destY.coerceIn(0f, 1f).toDouble(),
                "destLat" to booking.destLat,
                "destLng" to booking.destLng,
                "addressArea" to booking.addressArea.ifBlank { "City Center" }.take(120),
                "addressText" to booking.addressText.take(260),
                "problemNote" to booking.problemNote.take(500),
                "issueImageUrls" to booking.issueImageUrls.take(5),
                "isCustomProblem" to booking.isCustomProblem,
                "selectedProblems" to booking.selectedProblems.take(15),
                "arrivalStatus" to "NONE",
                "arrivalOtp" to (booking.arrivalOtp.ifBlank { (1000..9999).random().toString() }).take(6),
                "workflowStage" to "ASSIGNED",
                "milestonesJson" to serializeMilestones(booking.milestones),
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            db.collection("bookings").document(booking.bookingId).set(payload).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(handleFirestoreError(e, OperationType.CREATE, "bookings/${booking.bookingId}"))
        }
    }

    suspend fun cancelBooking(bookingId: String): Result<Unit> {
        runCatching { requireUid() }.getOrElse { return Result.failure(it) }
        return try {
            db.collection("bookings").document(bookingId).update(
                mapOf(
                    "status" to BookingStatus.CANCELLED.name,
                    "statusLabel" to "Cancelled by User",
                    "etaText" to "Refunded",
                    "progress" to 0.0,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(handleFirestoreError(e, OperationType.UPDATE, "bookings/$bookingId"))
        }
    }

    suspend fun approveEstimate(bookingId: String): Result<Unit> {
        runCatching { requireUid() }.getOrElse { return Result.failure(it) }
        return try {
            db.collection("bookings").document(bookingId).update(
                mapOf(
                    "estimateDecision" to "APPROVED",
                    "workflowStage" to "ESTIMATE_APPROVED",
                    "statusLabel" to "Estimate Approved • Repair Authorized",
                    "etaText" to "Starting repair",
                    "progress" to 0.60,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(handleFirestoreError(e, OperationType.UPDATE, "bookings/$bookingId"))
        }
    }

    suspend fun rejectEstimate(
        bookingId: String,
        reasonCode: String,
        remarks: String
    ): Result<Unit> {
        runCatching { requireUid() }.getOrElse { return Result.failure(it) }
        val allowed = setOf("PRICE_TOO_HIGH", "UNDER_WARRANTY", "DECISION_PENDING", "OTHER")
        if (reasonCode !in allowed) {
            return Result.failure(IllegalArgumentException("Select a valid rejection reason"))
        }
        val cleanRemarks = remarks.trim().take(400)
        if (reasonCode == "OTHER" && cleanRemarks.isEmpty()) {
            return Result.failure(IllegalArgumentException("Remarks are mandatory when selecting Other"))
        }
        return try {
            db.collection("bookings").document(bookingId).update(
                mapOf(
                    "estimateDecision" to "REJECTED",
                    "workflowStage" to "JOB_CLOSED_REJECTED",
                    "rejectionReason" to reasonCode,
                    "rejectionRemarks" to cleanRemarks,
                    "status" to BookingStatus.CANCELLED.name,
                    "statusLabel" to "Closed • Estimate Rejected",
                    "etaText" to "No repair",
                    "progress" to 0.0,
                    "closedAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(handleFirestoreError(e, OperationType.UPDATE, "bookings/$bookingId"))
        }
    }

    suspend fun sendSupportMessage(text: String): Result<Unit> {
        val uid = runCatching { requireUid() }.getOrElse { return Result.failure(it) }
        val clean = text.trim().take(600)
        if (clean.isEmpty()) return Result.success(Unit)
        val msgId = "msg_${System.currentTimeMillis()}"
        return try {
            db.collection("support_messages").document(msgId).set(
                mapOf(
                    "userId" to uid,
                    "senderRole" to "USER",
                    "text" to clean,
                    "fromUser" to true,
                    "timeLabel" to formatTime(Date()),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(handleFirestoreError(e, OperationType.CREATE, "support_messages/$msgId"))
        }
    }

    suspend fun submitComplaint(complaintId: String, subject: String): Result<Unit> {
        val uid = runCatching { requireUid() }.getOrElse { return Result.failure(it) }
        val clean = subject.trim().take(300)
        if (clean.isEmpty()) return Result.success(Unit)
        return try {
            db.collection("support_complaints").document(complaintId).set(
                mapOf(
                    "userId" to uid,
                    "subject" to clean,
                    "status" to "Open • Assigned",
                    "updatedAgo" to "Just now",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(handleFirestoreError(e, OperationType.CREATE, "support_complaints/$complaintId"))
        }
    }

    private fun docToBooking(doc: DocumentSnapshot): LaptopBooking? {
        val serviceName = doc.getString("serviceName") ?: return null
        val kindStr = doc.getString("serviceKind") ?: LaptopServiceKind.SCREEN.name
        val statusStr = doc.getString("status") ?: BookingStatus.PENDING.name
        val kind = runCatching { LaptopServiceKind.valueOf(kindStr) }.getOrDefault(LaptopServiceKind.SCREEN)
        val status = runCatching { BookingStatus.valueOf(statusStr) }.getOrDefault(BookingStatus.PENDING)
        val milestonesJson = doc.getString("milestonesJson") ?: "[]"
        @Suppress("UNCHECKED_CAST")
        val issueImages = (doc.get("issueImageUrls") as? List<*>)?.mapNotNull { it as? String } ?: emptyList()
        return LaptopBooking(
            bookingId = doc.id,
            serviceName = serviceName,
            serviceKind = kind,
            laptopName = doc.getString("laptopName") ?: "Laptop",
            brandName = doc.getString("brandName") ?: "ARU",
            technicianId = doc.getString("technicianId") ?: "unassigned",
            price = doc.getLong("price")?.toInt() ?: 0,
            discount = doc.getLong("discount")?.toInt() ?: 0,
            status = status,
            statusLabel = doc.getString("statusLabel") ?: status.label,
            etaText = doc.getString("etaText") ?: "Assigning",
            progress = doc.getDouble("progress")?.toFloat() ?: 0.2f,
            scheduledLabel = doc.getString("scheduledLabel") ?: "Today",
            paymentLabel = doc.getString("paymentLabel") ?: "UPI",
            milestones = deserializeMilestones(milestonesJson),
            destX = doc.getDouble("destX")?.toFloat() ?: 0.68f,
            destY = doc.getDouble("destY")?.toFloat() ?: 0.36f,
            destLat = doc.getDouble("destLat") ?: 12.9352,
            destLng = doc.getDouble("destLng") ?: 77.6245,
            addressArea = doc.getString("addressArea") ?: "City Center",
            addressText = doc.getString("addressText") ?: "",
            customerName = doc.getString("customerName").orEmpty(),
            customerPhone = doc.getString("customerPhone").orEmpty(),
            customerLat = doc.getDouble("customerLat") ?: 0.0,
            customerLng = doc.getDouble("customerLng") ?: 0.0,
            isCustomProblem = doc.getBoolean("isCustomProblem") ?: false,
            selectedProblems = (doc.get("selectedProblems") as? List<*>)?.mapNotNull { it as? String } ?: emptyList(),
            problemNote = doc.getString("problemNote") ?: "",
            issueImageUrls = issueImages,
            arrivalStatus = doc.getString("arrivalStatus") ?: "NONE",
            arrivalOtp = doc.getString("arrivalOtp").orEmpty(),
            expertUid = doc.getString("expertUid").orEmpty(),
            workflowStage = doc.getString("workflowStage").orEmpty(),
            locationVerifiedDistanceM = doc.getDouble("locationVerifiedDistanceM") ?: 0.0,
            diagnosisNote = doc.getString("diagnosisNote").orEmpty(),
            estimatePriceCardId = doc.getString("estimatePriceCardId").orEmpty(),
            estimateIssueTitle = doc.getString("estimateIssueTitle").orEmpty(),
            estimatePartsCost = doc.getLong("estimatePartsCost")?.toInt() ?: 0,
            estimateLabourCost = doc.getLong("estimateLabourCost")?.toInt() ?: 0,
            visitChargeAdjusted = doc.getLong("visitChargeAdjusted")?.toInt() ?: 0,
            estimateTax = doc.getLong("estimateTax")?.toInt() ?: 0,
            estimateTotal = doc.getLong("estimateTotal")?.toInt() ?: 0,
            estimateNote = doc.getString("estimateNote").orEmpty(),
            estimateDecision = doc.getString("estimateDecision") ?: "NONE",
            rejectionReason = doc.getString("rejectionReason").orEmpty(),
            rejectionRemarks = doc.getString("rejectionRemarks").orEmpty(),
            materialPausedReason = doc.getString("materialPausedReason").orEmpty(),
            materialExpectedDays = doc.getLong("materialExpectedDays")?.toInt() ?: 0,
            proofImageUrls = (doc.get("proofImageUrls") as? List<*>)?.mapNotNull { it as? String }.orEmpty(),
            proofNote = doc.getString("proofNote").orEmpty(),
            invoiceNumber = doc.getString("invoiceNumber").orEmpty(),
            invoiceSubtotal = doc.getLong("invoiceSubtotal")?.toInt() ?: 0,
            invoiceTax = doc.getLong("invoiceTax")?.toInt() ?: 0,
            invoiceTotal = doc.getLong("invoiceTotal")?.toInt() ?: 0,
            paymentMethodCollected = doc.getString("paymentMethodCollected").orEmpty()
        )
    }

    private fun mapAdminFinish(name: String): com.example.model.LaptopFinish {
        val key = name.lowercase(Locale.ROOT)
        return when {
            "silver" in key -> com.example.model.LaptopFinish(
                name,
                androidx.compose.ui.graphics.Color(0xFFCBD5E1),
                androidx.compose.ui.graphics.Color(0xFF94A3B8),
                androidx.compose.ui.graphics.Color(0xFF6366F1)
            )
            "midnight" in key || "slate" in key -> com.example.model.LaptopFinish(
                name,
                androidx.compose.ui.graphics.Color(0xFF334155),
                androidx.compose.ui.graphics.Color(0xFF1E293B),
                androidx.compose.ui.graphics.Color(0xFF38BDF8)
            )
            "ocean" in key || "blue" in key -> com.example.model.LaptopFinish(
                name,
                androidx.compose.ui.graphics.Color(0xFF1D4ED8),
                androidx.compose.ui.graphics.Color(0xFF1E3A8A),
                androidx.compose.ui.graphics.Color(0xFF06B6D4)
            )
            "rose" in key || "pink" in key -> com.example.model.LaptopFinish(
                name,
                androidx.compose.ui.graphics.Color(0xFFBE185D),
                androidx.compose.ui.graphics.Color(0xFF831843),
                androidx.compose.ui.graphics.Color(0xFFF472B6)
            )
            "gold" in key -> com.example.model.LaptopFinish(
                name,
                androidx.compose.ui.graphics.Color(0xFFD97706),
                androidx.compose.ui.graphics.Color(0xFF92400E),
                androidx.compose.ui.graphics.Color(0xFFFBBF24)
            )
            else -> com.example.model.LaptopFinish(
                name,
                androidx.compose.ui.graphics.Color(0xFF64748B),
                androidx.compose.ui.graphics.Color(0xFF475569),
                androidx.compose.ui.graphics.Color(0xFF7C3AED)
            )
        }
    }

    private fun docToTechnician(idx: Int, doc: DocumentSnapshot): Technician? {
        val name = doc.getString("name")?.trim()?.takeIf { it.isNotEmpty() } ?: return null
        @Suppress("UNCHECKED_CAST")
        val skills = (doc.get("skills") as? List<*>)?.mapNotNull { it as? String } ?: emptyList()
        val (accentStart, accentEnd) = FixoraSeedData.paletteForIndex(idx)
        return Technician(
            id = doc.id,
            name = name,
            title = doc.getString("title") ?: "Certified Laptop Engineer",
            experienceYears = doc.getLong("experienceYears")?.toInt() ?: 3,
            rating = doc.getDouble("rating") ?: 4.9,
            completedRepairs = doc.getLong("completedRepairs")?.toInt() ?: 0,
            isAvailable = doc.getBoolean("available") ?: true,
            distanceText = doc.getString("distanceText") ?: "Nearby • Live GPS",
            baseCharge = doc.getLong("baseCharge")?.toInt() ?: 199,
            phone = doc.getString("phone") ?: "",
            skills = skills,
            accentStart = accentStart,
            accentEnd = accentEnd,
            imageUrl = doc.getString("imageUrl") ?: "",
            mapX = doc.getDouble("mapX")?.toFloat() ?: 0.45f,
            mapY = doc.getDouble("mapY")?.toFloat() ?: 0.45f,
            lat = doc.getDouble("lat") ?: 12.9716,
            lng = doc.getDouble("lng") ?: 77.5946,
            areaName = doc.getString("areaName") ?: "City Hub"
        )
    }

    private fun inferKindFromName(name: String): LaptopServiceKind {
        val lower = name.lowercase()
        return when {
            "screen" in lower || "display" in lower -> LaptopServiceKind.SCREEN
            "keyboard" in lower || "key" in lower -> LaptopServiceKind.KEYBOARD
            "battery" in lower -> LaptopServiceKind.BATTERY
            "board" in lower || "ic" in lower || "mother" in lower -> LaptopServiceKind.MOTHERBOARD
            "port" in lower || "charg" in lower -> LaptopServiceKind.CHARGING_PORT
            "ram" in lower -> LaptopServiceKind.RAM_UPGRADE
            "ssd" in lower || "storage" in lower || "data" in lower -> LaptopServiceKind.SSD_UPGRADE
            "win" in lower || "os" in lower || "soft" in lower -> LaptopServiceKind.WINDOWS_INSTALL
            "clean" in lower -> LaptopServiceKind.CLEANING
            "hinge" in lower || "body" in lower -> LaptopServiceKind.HINGE
            "fan" in lower -> LaptopServiceKind.FAN
            "heat" in lower || "thermal" in lower -> LaptopServiceKind.OVERHEATING
            else -> LaptopServiceKind.SCREEN
        }
    }

    private fun serializeMilestones(list: List<TrackingMilestone>): String {
        val arr = JSONArray()
        list.forEach { m ->
            arr.put(
                JSONObject().apply {
                    put("t", m.title)
                    put("s", m.subtitle)
                    put("tm", m.timeText)
                    put("d", m.isDone)
                    put("c", m.isCurrent)
                }
            )
        }
        return arr.toString().take(3950)
    }

    private fun deserializeMilestones(raw: String): List<TrackingMilestone> {
        val arr = runCatching { JSONArray(raw) }.getOrNull() ?: return emptyList()
        return buildList {
            for (i in 0 until arr.length()) {
                val o = arr.optJSONObject(i) ?: continue
                add(
                    TrackingMilestone(
                        title = o.optString("t"),
                        subtitle = o.optString("s"),
                        timeText = o.optString("tm"),
                        isDone = o.optBoolean("d"),
                        isCurrent = o.optBoolean("c")
                    )
                )
            }
        }
    }

    private fun formatTime(date: Date?): String {
        if (date == null) return "Now"
        return SimpleDateFormat("hh:mm a", Locale.getDefault()).format(date)
    }
}
