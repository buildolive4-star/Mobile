package com.example.admin.data

import com.example.admin.model.AdminBooking
import com.example.admin.model.AdminBrand
import com.example.admin.model.AdminChatMsg
import com.example.admin.model.AdminCoAdminInvite
import com.example.admin.model.AdminComplaint
import com.example.admin.model.AdminMemberRecord
import com.example.admin.model.AdminModel
import com.example.admin.model.AdminOffer
import com.example.admin.model.AdminRole
import com.example.admin.model.AdminService
import com.example.admin.model.AdminStorefrontConfig
import com.example.admin.model.AdminTechnician
import com.example.admin.model.SUPER_ADMIN_EMAIL
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.DocumentSnapshot.ServerTimestampBehavior
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.MetadataChanges
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import org.json.JSONArray
import java.security.MessageDigest
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.hypot

data class AdminStreamResult<T>(
    val items: List<T>,
    val permissionDenied: Boolean = false
)

data class AdminAccessSnapshot(
    val role: AdminRole,
    val displayName: String = ""
)

class AdminFirestoreRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth
) {
    private fun requireAdminAuth(): String =
        auth.currentUser?.uid ?: throw IllegalStateException("Please sign in with Google")

    fun hashCoAdminCredential(name: String, password: String): String {
        val raw = "${name.trim().lowercase(Locale.ROOT)}|${password.trim()}"
        val bytes = MessageDigest.getInstance("SHA-256").digest(raw.toByteArray(Charsets.UTF_8))
        return bytes.joinToString("") { "%02x".format(it) }
    }

    fun observeMyAdminAccess(uid: String, email: String?, emailVerified: Boolean): Flow<AdminAccessSnapshot> {
        if (email.equals(SUPER_ADMIN_EMAIL, ignoreCase = true) && emailVerified) {
            return flowOf(AdminAccessSnapshot(role = AdminRole.SUPER_ADMIN, displayName = "Super Admin"))
        }
        return db.collection("admins").document(uid)
            .snapshots(MetadataChanges.EXCLUDE)
            .map { doc ->
                val active = doc.exists() && doc.getBoolean("active") == true
                if (active) {
                    AdminAccessSnapshot(
                        role = AdminRole.CO_ADMIN,
                        displayName = doc.getString("displayName").orEmpty().ifBlank { "Co-Admin" }
                    )
                } else {
                    AdminAccessSnapshot(role = AdminRole.PENDING_UNLOCK)
                }
            }
            .catch {
                emit(AdminAccessSnapshot(role = AdminRole.PENDING_UNLOCK))
            }
    }

    suspend fun claimCoAdminInvite(name: String, password: String, email: String): Result<String> {
        val uid = runCatching { requireAdminAuth() }.getOrElse { return Result.failure(it) }
        val cleanName = name.trim().take(80)
        val cleanPassword = password.trim()
        if (cleanName.isEmpty() || cleanPassword.length < 4) {
            return Result.failure(IllegalArgumentException("Enter Co-Admin Name and a password (min 4 chars)"))
        }
        val inviteHash = hashCoAdminCredential(cleanName, cleanPassword)
        return try {
            db.collection("admins").document(uid).set(
                mapOf(
                    "uid" to uid,
                    "email" to email.ifBlank { "co-admin@aru.local" }.take(160),
                    "displayName" to cleanName,
                    "role" to "CO_ADMIN",
                    "inviteHash" to inviteHash,
                    "active" to true,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(cleanName)
        } catch (e: Exception) {
            val unwrapped = unwrapAdminFirestoreException(e)
            if (unwrapped?.code == FirebaseFirestoreException.Code.PERMISSION_DENIED) {
                Result.failure(IllegalStateException("Invalid Co-Admin Name/Password, or access was revoked by Super Admin."))
            } else {
                Result.failure(handleAdminFirestoreError(e, AdminOpType.CREATE, "admins/$uid"))
            }
        }
    }

    suspend fun createCoAdminInvite(name: String, password: String): Result<AdminCoAdminInvite> {
        runCatching { requireAdminAuth() }.getOrElse { return Result.failure(it) }
        val cleanName = name.trim().take(80)
        val cleanPassword = password.trim()
        if (cleanName.isEmpty() || cleanPassword.length < 4) {
            return Result.failure(IllegalArgumentException("Name and password (min 4 chars) required"))
        }
        val inviteHash = hashCoAdminCredential(cleanName, cleanPassword)
        val invite = AdminCoAdminInvite(
            inviteHash = inviteHash,
            displayName = cleanName,
            active = true,
            createdByEmail = SUPER_ADMIN_EMAIL
        )
        return try {
            db.collection("co_admin_invites").document(inviteHash).set(
                mapOf(
                    "inviteHash" to inviteHash,
                    "displayName" to cleanName,
                    "active" to true,
                    "createdByEmail" to SUPER_ADMIN_EMAIL,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(invite)
        } catch (e: Exception) {
            Result.failure(handleAdminFirestoreError(e, AdminOpType.CREATE, "co_admin_invites/$inviteHash"))
        }
    }

    fun observeCoAdminInvites(): Flow<List<AdminCoAdminInvite>> =
        db.collection("co_admin_invites")
            .snapshots(MetadataChanges.EXCLUDE)
            .map { snap ->
                snap.documents.mapNotNull { doc ->
                    val name = doc.getString("displayName") ?: return@mapNotNull null
                    AdminCoAdminInvite(
                        inviteHash = doc.id,
                        displayName = name,
                        active = doc.getBoolean("active") ?: true,
                        createdByEmail = doc.getString("createdByEmail") ?: SUPER_ADMIN_EMAIL
                    )
                }.sortedBy { it.displayName.lowercase(Locale.ROOT) }
            }
            .catch { e ->
                handleAdminFirestoreError(e, AdminOpType.LIST, "co_admin_invites")
                emit(emptyList())
            }

    fun observeCoAdmins(): Flow<List<AdminMemberRecord>> =
        db.collection("admins")
            .snapshots(MetadataChanges.EXCLUDE)
            .map { snap ->
                snap.documents.mapNotNull { doc ->
                    val name = doc.getString("displayName") ?: return@mapNotNull null
                    AdminMemberRecord(
                        uid = doc.id,
                        email = doc.getString("email").orEmpty(),
                        displayName = name,
                        role = doc.getString("role") ?: "CO_ADMIN",
                        inviteHash = doc.getString("inviteHash").orEmpty(),
                        active = doc.getBoolean("active") ?: true
                    )
                }.sortedBy { it.displayName.lowercase(Locale.ROOT) }
            }
            .catch { e ->
                handleAdminFirestoreError(e, AdminOpType.LIST, "admins")
                emit(emptyList())
            }

    suspend fun toggleInviteActive(invite: AdminCoAdminInvite): Result<Unit> {
        runCatching { requireAdminAuth() }.getOrElse { return Result.failure(it) }
        return try {
            val docRef = db.collection("co_admin_invites").document(invite.inviteHash)
            val snap = docRef.get().await()
            val createdAt = snap.getTimestamp("createdAt") ?: FieldValue.serverTimestamp()
            docRef.set(
                mapOf(
                    "inviteHash" to invite.inviteHash,
                    "displayName" to invite.displayName,
                    "active" to !invite.active,
                    "createdByEmail" to invite.createdByEmail,
                    "createdAt" to createdAt,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(handleAdminFirestoreError(e, AdminOpType.UPDATE, "co_admin_invites/${invite.inviteHash}"))
        }
    }

    suspend fun deleteInvite(inviteHash: String): Result<Unit> {
        runCatching { requireAdminAuth() }.getOrElse { return Result.failure(it) }
        return try {
            db.collection("co_admin_invites").document(inviteHash).delete().await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(handleAdminFirestoreError(e, AdminOpType.DELETE, "co_admin_invites/$inviteHash"))
        }
    }

    suspend fun setCoAdminActive(member: AdminMemberRecord, active: Boolean): Result<Unit> {
        runCatching { requireAdminAuth() }.getOrElse { return Result.failure(it) }
        return try {
            val docRef = db.collection("admins").document(member.uid)
            val snap = docRef.get().await()
            val createdAt = snap.getTimestamp("createdAt") ?: FieldValue.serverTimestamp()
            docRef.set(
                mapOf(
                    "uid" to member.uid,
                    "email" to member.email,
                    "displayName" to member.displayName,
                    "role" to member.role,
                    "inviteHash" to member.inviteHash,
                    "active" to active,
                    "createdAt" to createdAt,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(handleAdminFirestoreError(e, AdminOpType.UPDATE, "admins/${member.uid}"))
        }
    }

    fun observeAllBookings(): Flow<AdminStreamResult<AdminBooking>> =
        db.collection("bookings")
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .snapshots(MetadataChanges.EXCLUDE)
            .map { snap ->
                val list = snap.documents.mapNotNull { doc ->
                    val serviceName = doc.getString("serviceName") ?: return@mapNotNull null
                    @Suppress("UNCHECKED_CAST")
                    val imgs = (doc.get("issueImageUrls") as? List<*>)
                        ?.mapNotNull { it as? String }
                        ?.filter { it.isNotBlank() }
                        ?: emptyList()
                    AdminBooking(
                        bookingId = doc.id,
                        userId = doc.getString("userId").orEmpty(),
                        serviceName = serviceName,
                        laptopName = doc.getString("laptopName") ?: "Laptop",
                        technicianId = doc.getString("technicianId") ?: "unassigned",
                        price = doc.getLong("price")?.toInt() ?: 0,
                        status = doc.getString("status") ?: "PENDING",
                        statusLabel = doc.getString("statusLabel") ?: "Pending",
                        etaText = doc.getString("etaText") ?: "25 min",
                        progress = doc.getDouble("progress")?.toFloat() ?: 0.2f,
                        destX = doc.getDouble("destX")?.toFloat() ?: 0.68f,
                        destY = doc.getDouble("destY")?.toFloat() ?: 0.36f,
                        destLat = doc.getDouble("destLat") ?: 12.9352,
                        destLng = doc.getDouble("destLng") ?: 77.6245,
                        addressArea = doc.getString("addressArea") ?: "Bengaluru",
                        addressText = doc.getString("addressText").orEmpty(),
                        problemNote = doc.getString("problemNote").orEmpty(),
                        issueImageUrls = imgs,
                        milestonesJson = doc.getString("milestonesJson") ?: "[]"
                    )
                }
                AdminStreamResult(list, permissionDenied = false)
            }
            .catch { e ->
                handleAdminFirestoreError(e, AdminOpType.LIST, "bookings")
                val denied = unwrapAdminFirestoreException(e)?.code == FirebaseFirestoreException.Code.PERMISSION_DENIED
                emit(AdminStreamResult(emptyList(), permissionDenied = denied))
            }

    fun observeTechnicians(): Flow<List<AdminTechnician>> =
        db.collection("technicians")
            .snapshots(MetadataChanges.EXCLUDE)
            .map { snap ->
                snap.documents.mapNotNull { docToTech(it) }
                    .sortedBy { it.name.lowercase(Locale.ROOT) }
            }
            .catch { e ->
                handleAdminFirestoreError(e, AdminOpType.LIST, "technicians")
                emit(emptyList())
            }

    fun observeServices(): Flow<List<AdminService>> =
        db.collection("catalog_services")
            .snapshots(MetadataChanges.EXCLUDE)
            .map { snap ->
                snap.documents.mapNotNull { doc ->
                    val name = doc.getString("name") ?: return@mapNotNull null
                    val price = doc.getLong("price")?.toInt() ?: return@mapNotNull null
                    AdminService(
                        id = doc.id,
                        name = name,
                        category = doc.getString("category") ?: "Hardware",
                        kind = doc.getString("kind") ?: "SCREEN",
                        shortDesc = doc.getString("shortDesc").orEmpty(),
                        price = price,
                        originalPrice = doc.getLong("originalPrice")?.toInt() ?: (price + 600),
                        duration = doc.getString("duration") ?: "45 min",
                        warrantyLabel = doc.getString("warrantyLabel") ?: "12 Mo",
                        imageUrl = doc.getString("imageUrl").orEmpty(),
                        isPopular = doc.getBoolean("isPopular") ?: false,
                        isRecommended = doc.getBoolean("isRecommended") ?: false,
                        enabled = doc.getBoolean("enabled") ?: true
                    )
                }.sortedBy { it.name.lowercase(Locale.ROOT) }
            }
            .catch { e ->
                handleAdminFirestoreError(e, AdminOpType.LIST, "catalog_services")
                emit(emptyList())
            }

    fun observeBrands(): Flow<List<AdminBrand>> =
        db.collection("catalog_brands")
            .snapshots(MetadataChanges.EXCLUDE)
            .map { snap ->
                snap.documents.mapNotNull { doc ->
                    val name = doc.getString("name") ?: return@mapNotNull null
                    AdminBrand(
                        id = doc.id,
                        name = name,
                        monogram = doc.getString("monogram") ?: name.take(2).uppercase(Locale.ROOT),
                        popularModelsText = doc.getString("popularModelsText").orEmpty(),
                        imageUrl = doc.getString("imageUrl").orEmpty(),
                        accentIndex = doc.getLong("accentIndex")?.toInt() ?: 0
                    )
                }.sortedBy { it.name.lowercase(Locale.ROOT) }
            }
            .catch { e ->
                handleAdminFirestoreError(e, AdminOpType.LIST, "catalog_brands")
                emit(emptyList())
            }

    fun observeModels(): Flow<List<AdminModel>> =
        db.collection("catalog_models")
            .snapshots(MetadataChanges.EXCLUDE)
            .map { snap ->
                snap.documents.mapNotNull { doc ->
                    val name = doc.getString("name") ?: return@mapNotNull null
                    AdminModel(
                        id = doc.id,
                        brandId = doc.getString("brandId").orEmpty(),
                        brandName = doc.getString("brandName").orEmpty(),
                        name = name,
                        processor = doc.getString("processor") ?: "Intel / Apple",
                        ram = doc.getString("ram") ?: "16 GB",
                        storage = doc.getString("storage") ?: "512 GB",
                        screenSize = doc.getString("screenSize") ?: "14\"",
                        startingRepairPrice = doc.getLong("startingRepairPrice")?.toInt() ?: 1499,
                        imageUrl = doc.getString("imageUrl").orEmpty(),
                        glbUrl = doc.getString("glbUrl").orEmpty(),
                        isPopular = doc.getBoolean("isPopular") ?: true
                    )
                }.sortedBy { it.name.lowercase(Locale.ROOT) }
            }
            .catch { e ->
                handleAdminFirestoreError(e, AdminOpType.LIST, "catalog_models")
                emit(emptyList())
            }

    fun observeOffers(): Flow<List<AdminOffer>> =
        db.collection("catalog_offers")
            .snapshots(MetadataChanges.EXCLUDE)
            .map { snap ->
                snap.documents.mapNotNull { doc ->
                    val code = doc.getString("code") ?: return@mapNotNull null
                    val title = doc.getString("title") ?: code
                    AdminOffer(
                        id = doc.id,
                        code = code,
                        badge = doc.getString("badge") ?: "DEAL",
                        title = title,
                        subtitle = doc.getString("subtitle").orEmpty(),
                        category = doc.getString("category") ?: "Repair",
                        enabled = doc.getBoolean("enabled") ?: true,
                        discountAmount = doc.getLong("discountAmount")?.toInt() ?: 500,
                        minOrder = doc.getLong("minOrder")?.toInt() ?: 999,
                        imageUrl = doc.getString("imageUrl").orEmpty()
                    )
                }.sortedBy { it.code }
            }
            .catch { e ->
                handleAdminFirestoreError(e, AdminOpType.LIST, "catalog_offers")
                emit(emptyList())
            }

    fun observeSupportChats(): Flow<List<AdminChatMsg>> =
        db.collection("support_messages")
            .orderBy("createdAt", Query.Direction.ASCENDING)
            .snapshots(MetadataChanges.EXCLUDE)
            .map { snap ->
                snap.documents.mapNotNull { doc ->
                    val text = doc.getString("text") ?: return@mapNotNull null
                    val ts = doc.getTimestamp("createdAt", ServerTimestampBehavior.ESTIMATE)?.toDate()
                    AdminChatMsg(
                        id = doc.id,
                        userId = doc.getString("userId").orEmpty(),
                        text = text,
                        isFromUser = doc.getBoolean("fromUser") ?: true,
                        time = doc.getString("timeLabel") ?: formatTime(ts)
                    )
                }
            }
            .catch { e ->
                handleAdminFirestoreError(e, AdminOpType.LIST, "support_messages")
                emit(emptyList())
            }

    fun observeComplaints(): Flow<List<AdminComplaint>> =
        db.collection("support_complaints")
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .snapshots(MetadataChanges.EXCLUDE)
            .map { snap ->
                snap.documents.mapNotNull { doc ->
                    val subject = doc.getString("subject") ?: return@mapNotNull null
                    AdminComplaint(
                        id = doc.id,
                        userId = doc.getString("userId").orEmpty(),
                        subject = subject,
                        status = doc.getString("status") ?: "Open • Assigned",
                        updatedAgo = doc.getString("updatedAgo") ?: "Just now"
                    )
                }
            }
            .catch { e ->
                handleAdminFirestoreError(e, AdminOpType.LIST, "support_complaints")
                emit(emptyList())
            }

    fun observeStorefrontConfig(): Flow<AdminStorefrontConfig> =
        db.collection("app_settings").document("storefront")
            .snapshots(MetadataChanges.EXCLUDE)
            .map { doc ->
                if (!doc.exists()) {
                    AdminStorefrontConfig()
                } else {
                    @Suppress("UNCHECKED_CAST")
                    val areas = (doc.get("serviceAreas") as? List<*>)
                        ?.mapNotNull { (it as? String)?.trim()?.takeIf { s -> s.isNotEmpty() } }
                        ?: emptyList()
                    AdminStorefrontConfig(
                        storeName = doc.getString("storeName")?.ifBlank { null } ?: "ARU",
                        tagline = doc.getString("tagline")?.ifBlank { null } ?: "Doorstep Laptop Care",
                        supportPhone = doc.getString("supportPhone").orEmpty(),
                        whatsappNumber = doc.getString("whatsappNumber").orEmpty(),
                        serviceAreas = areas
                    )
                }
            }
            .catch { e ->
                handleAdminFirestoreError(e, AdminOpType.GET, "app_settings/storefront")
                emit(AdminStorefrontConfig())
            }

    suspend fun saveStorefrontConfig(cfg: AdminStorefrontConfig): Result<Unit> {
        runCatching { requireAdminAuth() }.getOrElse { return Result.failure(it) }
        val cleanName = cfg.storeName.trim().ifBlank { "ARU" }.take(60)
        val cleanTagline = cfg.tagline.trim().take(140)
        val cleanPhone = cfg.supportPhone.trim().take(30)
        val cleanWa = cfg.whatsappNumber.filter { it.isDigit() }.take(30)
        val cleanAreas = cfg.serviceAreas.map { it.trim() }.filter { it.isNotBlank() }.distinct().take(20)
        return try {
            db.collection("app_settings").document("storefront").set(
                mapOf(
                    "storeName" to cleanName,
                    "tagline" to cleanTagline,
                    "supportPhone" to cleanPhone,
                    "whatsappNumber" to cleanWa,
                    "serviceAreas" to cleanAreas,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(handleAdminFirestoreError(e, AdminOpType.WRITE, "app_settings/storefront"))
        }
    }

    suspend fun upsertService(service: AdminService): Result<Unit> {
        runCatching { requireAdminAuth() }.getOrElse { return Result.failure(it) }
        val docId = service.id.ifBlank { "srv_${System.currentTimeMillis()}" }
        return try {
            db.collection("catalog_services").document(docId).set(
                mapOf(
                    "name" to service.name.trim().take(120),
                    "category" to service.category.trim().ifBlank { "Hardware" }.take(60),
                    "kind" to service.kind.trim().ifBlank { "SCREEN" }.take(40),
                    "shortDesc" to service.shortDesc.trim().take(240),
                    "price" to service.price.coerceIn(99, 50000),
                    "originalPrice" to service.originalPrice.coerceIn(service.price.coerceIn(99, 50000), 80000),
                    "duration" to service.duration.trim().ifBlank { "45 min" }.take(40),
                    "warrantyLabel" to service.warrantyLabel.trim().ifBlank { "12 Mo" }.take(60),
                    "imageUrl" to sanitizeUrl(service.imageUrl),
                    "isPopular" to service.isPopular,
                    "isRecommended" to service.isRecommended,
                    "enabled" to service.enabled,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(handleAdminFirestoreError(e, AdminOpType.WRITE, "catalog_services/$docId"))
        }
    }

    suspend fun deleteService(serviceId: String): Result<Unit> {
        runCatching { requireAdminAuth() }.getOrElse { return Result.failure(it) }
        return try {
            db.collection("catalog_services").document(serviceId).delete().await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(handleAdminFirestoreError(e, AdminOpType.DELETE, "catalog_services/$serviceId"))
        }
    }

    suspend fun upsertBrand(brand: AdminBrand): Result<Unit> {
        runCatching { requireAdminAuth() }.getOrElse { return Result.failure(it) }
        val docId = brand.id.ifBlank { "br_${System.currentTimeMillis()}" }
        return try {
            db.collection("catalog_brands").document(docId).set(
                mapOf(
                    "name" to brand.name.trim().take(60),
                    "monogram" to brand.monogram.trim().ifBlank { brand.name.take(2).uppercase(Locale.ROOT) }.take(12),
                    "popularModelsText" to brand.popularModelsText.trim().take(200),
                    "imageUrl" to sanitizeUrl(brand.imageUrl),
                    "accentIndex" to brand.accentIndex.coerceIn(0, 20),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(handleAdminFirestoreError(e, AdminOpType.WRITE, "catalog_brands/$docId"))
        }
    }

    suspend fun deleteBrand(brandId: String): Result<Unit> {
        runCatching { requireAdminAuth() }.getOrElse { return Result.failure(it) }
        return try {
            db.collection("catalog_brands").document(brandId).delete().await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(handleAdminFirestoreError(e, AdminOpType.DELETE, "catalog_brands/$brandId"))
        }
    }

    suspend fun upsertModel(model: AdminModel): Result<Unit> {
        runCatching { requireAdminAuth() }.getOrElse { return Result.failure(it) }
        val docId = model.id.ifBlank { "mod_${System.currentTimeMillis()}" }
        return try {
            db.collection("catalog_models").document(docId).set(
                mapOf(
                    "brandId" to model.brandId.trim().take(80),
                    "brandName" to model.brandName.trim().take(60),
                    "name" to model.name.trim().take(100),
                    "processor" to model.processor.trim().ifBlank { "Intel / Apple Silicon" }.take(100),
                    "ram" to model.ram.trim().ifBlank { "16 GB" }.take(60),
                    "storage" to model.storage.trim().ifBlank { "512 GB NVMe" }.take(60),
                    "screenSize" to model.screenSize.trim().ifBlank { "14\"" }.take(40),
                    "startingRepairPrice" to model.startingRepairPrice.coerceIn(99, 50000),
                    "imageUrl" to sanitizeUrl(model.imageUrl),
                    "glbUrl" to sanitizeUrl(model.glbUrl),
                    "isPopular" to model.isPopular,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(handleAdminFirestoreError(e, AdminOpType.WRITE, "catalog_models/$docId"))
        }
    }

    suspend fun deleteModel(modelId: String): Result<Unit> {
        runCatching { requireAdminAuth() }.getOrElse { return Result.failure(it) }
        return try {
            db.collection("catalog_models").document(modelId).delete().await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(handleAdminFirestoreError(e, AdminOpType.DELETE, "catalog_models/$modelId"))
        }
    }

    suspend fun upsertOffer(offer: AdminOffer): Result<Unit> {
        runCatching { requireAdminAuth() }.getOrElse { return Result.failure(it) }
        val docId = offer.id.ifBlank { "off_${System.currentTimeMillis()}" }
        return try {
            db.collection("catalog_offers").document(docId).set(
                mapOf(
                    "code" to offer.code.trim().uppercase(Locale.ROOT).take(40),
                    "badge" to offer.badge.trim().ifBlank { "DEAL" }.take(40),
                    "title" to offer.title.trim().take(120),
                    "subtitle" to offer.subtitle.trim().take(240),
                    "category" to offer.category.trim().ifBlank { "Repair" }.take(60),
                    "discountAmount" to offer.discountAmount.coerceIn(0, 20000),
                    "minOrder" to offer.minOrder.coerceIn(0, 50000),
                    "imageUrl" to sanitizeUrl(offer.imageUrl),
                    "enabled" to offer.enabled,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(handleAdminFirestoreError(e, AdminOpType.WRITE, "catalog_offers/$docId"))
        }
    }

    suspend fun deleteOffer(offerId: String): Result<Unit> {
        runCatching { requireAdminAuth() }.getOrElse { return Result.failure(it) }
        return try {
            db.collection("catalog_offers").document(offerId).delete().await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(handleAdminFirestoreError(e, AdminOpType.DELETE, "catalog_offers/$offerId"))
        }
    }

    suspend fun upsertTechnician(tech: AdminTechnician): Result<Unit> {
        runCatching { requireAdminAuth() }.getOrElse { return Result.failure(it) }
        val docId = tech.id.ifBlank { "tech_${System.currentTimeMillis()}" }
        return try {
            db.collection("technicians").document(docId).set(
                mapOf(
                    "name" to tech.name.trim().take(80),
                    "title" to tech.title.trim().ifBlank { "Laptop Hardware Engineer" }.take(120),
                    "experienceYears" to tech.experienceYears.coerceIn(0, 60),
                    "rating" to tech.rating.coerceIn(0.0, 5.0),
                    "completedRepairs" to tech.completedRepairs.coerceIn(0, 100000),
                    "available" to tech.isAvailable,
                    "distanceText" to tech.distanceText.trim().ifBlank { "Ready • ETA 20 min" }.take(80),
                    "baseCharge" to tech.baseCharge.coerceIn(0, 10000),
                    "phone" to tech.phone.trim().take(30),
                    "imageUrl" to sanitizeUrl(tech.imageUrl),
                    "skills" to tech.skills.map { it.trim() }.filter { it.isNotBlank() }.take(12),
                    "mapX" to tech.mapX.toDouble().coerceIn(0.0, 1.0),
                    "mapY" to tech.mapY.toDouble().coerceIn(0.0, 1.0),
                    "lat" to tech.lat,
                    "lng" to tech.lng,
                    "areaName" to tech.areaName.trim().ifBlank { "City Hub" }.take(120),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(handleAdminFirestoreError(e, AdminOpType.WRITE, "technicians/$docId"))
        }
    }

    suspend fun deleteTechnician(techId: String): Result<Unit> {
        runCatching { requireAdminAuth() }.getOrElse { return Result.failure(it) }
        return try {
            db.collection("technicians").document(techId).delete().await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(handleAdminFirestoreError(e, AdminOpType.DELETE, "technicians/$techId"))
        }
    }

    suspend fun assignTech(booking: AdminBooking, tech: AdminTechnician): Result<Unit> {
        runCatching { requireAdminAuth() }.getOrElse { return Result.failure(it) }
        return try {
            val nextStatus = if (booking.status == "PENDING") "ACTIVE" else booking.status
            val nextProgress = if (booking.progress < 0.35f) 0.35 else booking.progress.toDouble()
            val updatedMilestones = updateMilestoneStage(booking.milestonesJson, stage = 1, subtitle = "${tech.name} assigned by Admin")
            db.collection("bookings").document(booking.bookingId).update(
                mapOf(
                    "technicianId" to tech.id,
                    "status" to nextStatus,
                    "statusLabel" to "${tech.name.substringBefore(" ")} Assigned",
                    "etaText" to tech.distanceText.substringAfter("• ", "ETA 20 min"),
                    "progress" to nextProgress,
                    "milestonesJson" to updatedMilestones,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(handleAdminFirestoreError(e, AdminOpType.UPDATE, "bookings/${booking.bookingId}"))
        }
    }

    suspend fun advanceOrder(booking: AdminBooking): Result<Unit> {
        runCatching { requireAdminAuth() }.getOrElse { return Result.failure(it) }
        return try {
            val fields: Map<String, Any> = when {
                booking.status == "PENDING" -> mapOf(
                    "status" to "ACTIVE",
                    "statusLabel" to "Engineer Dispatched",
                    "etaText" to "22 min left",
                    "progress" to 0.42,
                    "milestonesJson" to updateMilestoneStage(booking.milestonesJson, stage = 1, subtitle = "Engineer dispatched live"),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                booking.status == "ACTIVE" && booking.progress < 0.72f -> mapOf(
                    "status" to "ACTIVE",
                    "statusLabel" to "Precision Repair Live",
                    "etaText" to "12 min left",
                    "progress" to 0.75,
                    "milestonesJson" to updateMilestoneStage(booking.milestonesJson, stage = 3, subtitle = "Repair in progress"),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                booking.status == "ACTIVE" -> mapOf(
                    "status" to "COMPLETED",
                    "statusLabel" to "Completed • Verified",
                    "etaText" to "Delivered",
                    "progress" to 1.0,
                    "milestonesJson" to updateMilestoneStage(booking.milestonesJson, stage = 4, subtitle = "Digital warranty active"),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                else -> return Result.success(Unit)
            }
            db.collection("bookings").document(booking.bookingId).update(fields).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(handleAdminFirestoreError(e, AdminOpType.UPDATE, "bookings/${booking.bookingId}"))
        }
    }

    suspend fun cancelOrder(bookingId: String): Result<Unit> {
        runCatching { requireAdminAuth() }.getOrElse { return Result.failure(it) }
        return try {
            db.collection("bookings").document(bookingId).update(
                mapOf(
                    "status" to "CANCELLED",
                    "statusLabel" to "Cancelled by Admin",
                    "etaText" to "Refunded",
                    "progress" to 0.0,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(handleAdminFirestoreError(e, AdminOpType.UPDATE, "bookings/$bookingId"))
        }
    }

    suspend fun moveTechNextStop(tech: AdminTechnician, assignedBooking: AdminBooking?): Result<Unit> {
        runCatching { requireAdminAuth() }.getOrElse { return Result.failure(it) }
        return try {
            val targetX = assignedBooking?.destX ?: ((tech.mapX + 0.14f) % 0.85f).coerceIn(0.15f, 0.88f)
            val targetY = assignedBooking?.destY ?: ((tech.mapY + 0.10f) % 0.80f).coerceIn(0.18f, 0.84f)
            val newX = tech.mapX + (targetX - tech.mapX) * 0.45f
            val newY = tech.mapY + (targetY - tech.mapY) * 0.45f
            val dist = hypot((targetX - newX).toDouble(), (targetY - newY).toDouble())
            val arrived = dist < 0.045
            val newEta = if (arrived) "Arrived" else "ETA ${(dist * 45).toInt().coerceAtLeast(3)} min"
            val newDistKm = if (arrived) "0.1 km" else String.format(Locale.US, "%.1f km", (dist * 8.5).coerceAtLeast(0.3))

            val batch = db.batch()
            batch.set(
                db.collection("technicians").document(tech.id),
                mapOf(
                    "name" to tech.name,
                    "title" to tech.title,
                    "experienceYears" to tech.experienceYears,
                    "rating" to tech.rating,
                    "completedRepairs" to tech.completedRepairs,
                    "available" to tech.isAvailable,
                    "distanceText" to "$newDistKm • $newEta",
                    "baseCharge" to tech.baseCharge,
                    "phone" to tech.phone,
                    "imageUrl" to sanitizeUrl(tech.imageUrl),
                    "skills" to tech.skills,
                    "mapX" to (if (arrived) targetX else newX).toDouble().coerceIn(0.0, 1.0),
                    "mapY" to (if (arrived) targetY else newY).toDouble().coerceIn(0.0, 1.0),
                    "lat" to (assignedBooking?.destLat ?: (tech.lat + 0.004)),
                    "lng" to (assignedBooking?.destLng ?: (tech.lng + 0.004)),
                    "areaName" to (if (arrived && assignedBooking != null) assignedBooking.addressArea else "En route • Live GPS"),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            if (assignedBooking != null) {
                val bump = if (arrived) 0.86 else (assignedBooking.progress + 0.10f).coerceAtMost(0.84f).toDouble()
                batch.update(
                    db.collection("bookings").document(assignedBooking.bookingId),
                    mapOf(
                        "status" to "ACTIVE",
                        "etaText" to newEta,
                        "statusLabel" to if (arrived) "Engineer Arrived at Door" else "En Route • Live GPS",
                        "progress" to bump,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }
            batch.commit().await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(handleAdminFirestoreError(e, AdminOpType.WRITE, "technicians/${tech.id}"))
        }
    }

    suspend fun toggleTechAvailability(tech: AdminTechnician): Result<Unit> =
        upsertTechnician(tech.copy(isAvailable = !tech.isAvailable))

    suspend fun adjustServicePrice(service: AdminService, delta: Int): Result<Unit> {
        val next = (service.price + delta).coerceIn(99, 50000)
        return upsertService(service.copy(price = next))
    }

    suspend fun toggleService(service: AdminService): Result<Unit> =
        upsertService(service.copy(enabled = !service.enabled))

    suspend fun toggleOffer(offer: AdminOffer): Result<Unit> =
        upsertOffer(offer.copy(enabled = !offer.enabled))

    suspend fun replyToUserChat(targetUserId: String, text: String): Result<Unit> {
        runCatching { requireAdminAuth() }.getOrElse { return Result.failure(it) }
        val clean = text.trim().take(580)
        if (clean.isEmpty()) return Result.success(Unit)
        if (targetUserId.isBlank()) {
            return Result.failure(IllegalStateException("No active customer chat found yet"))
        }
        val msgId = "adm_${System.currentTimeMillis()}"
        return try {
            db.collection("support_messages").document(msgId).set(
                mapOf(
                    "userId" to targetUserId,
                    "senderRole" to "ADMIN",
                    "text" to "[Admin] $clean",
                    "fromUser" to false,
                    "timeLabel" to formatTime(Date()),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(handleAdminFirestoreError(e, AdminOpType.CREATE, "support_messages/$msgId"))
        }
    }

    suspend fun resolveComplaint(complaintId: String): Result<Unit> {
        runCatching { requireAdminAuth() }.getOrElse { return Result.failure(it) }
        return try {
            db.collection("support_complaints").document(complaintId).update(
                mapOf(
                    "status" to "Resolved by Admin",
                    "updatedAgo" to "Just now",
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(handleAdminFirestoreError(e, AdminOpType.UPDATE, "support_complaints/$complaintId"))
        }
    }

    private fun sanitizeUrl(raw: String): String {
        val clean = raw.trim().take(600)
        return if (clean.startsWith("https://")) clean else ""
    }

    private fun docToTech(doc: DocumentSnapshot): AdminTechnician? {
        val name = doc.getString("name") ?: return null
        @Suppress("UNCHECKED_CAST")
        val skills = (doc.get("skills") as? List<*>)?.mapNotNull { it as? String }?.takeIf { it.isNotEmpty() }
            ?: listOf("Laptop Repair")
        return AdminTechnician(
            id = doc.id,
            name = name,
            title = doc.getString("title") ?: "Laptop Engineer",
            experienceYears = doc.getLong("experienceYears")?.toInt() ?: 3,
            rating = doc.getDouble("rating") ?: 4.9,
            completedRepairs = doc.getLong("completedRepairs")?.toInt() ?: 0,
            isAvailable = doc.getBoolean("available") ?: true,
            distanceText = doc.getString("distanceText") ?: "Ready",
            baseCharge = doc.getLong("baseCharge")?.toInt() ?: 199,
            phone = doc.getString("phone").orEmpty(),
            imageUrl = doc.getString("imageUrl").orEmpty(),
            skills = skills,
            mapX = doc.getDouble("mapX")?.toFloat() ?: 0.50f,
            mapY = doc.getDouble("mapY")?.toFloat() ?: 0.45f,
            lat = doc.getDouble("lat") ?: 12.9716,
            lng = doc.getDouble("lng") ?: 77.5946,
            areaName = doc.getString("areaName") ?: "City Hub"
        )
    }

    private fun updateMilestoneStage(rawJson: String, stage: Int, subtitle: String): String {
        val arr = runCatching { JSONArray(rawJson) }.getOrNull() ?: return rawJson
        for (i in 0 until arr.length()) {
            val obj = arr.optJSONObject(i) ?: continue
            val isDone = stage >= 4 || i < stage
            val isCur = stage < 4 && i == stage
            obj.put("d", isDone)
            obj.put("c", isCur)
            if (isCur) {
                obj.put("s", subtitle)
                obj.put("tm", "Live")
            } else if (isDone) {
                obj.put("tm", "Done")
            }
        }
        return arr.toString().take(3950)
    }

    private fun formatTime(date: Date?): String {
        if (date == null) return "Now"
        return SimpleDateFormat("hh:mm a", Locale.getDefault()).format(date)
    }
}
