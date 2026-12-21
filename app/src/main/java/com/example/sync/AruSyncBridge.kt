package com.example.sync

import android.content.Context
import android.net.Uri
import com.example.model.AdminActivityLog
import com.example.model.AppNotification
import com.example.model.BookingStatus
import com.example.model.FixoraSeedData
import com.example.model.LaptopBooking
import com.example.model.LaptopService
import com.example.model.LaptopServiceKind
import com.example.model.OfferItem
import com.example.model.SupportChatMessage
import com.example.model.SupportComplaint
import com.example.model.Technician
import com.example.model.TrackingMilestone
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import kotlin.math.hypot

object AruSyncContract {
    const val AUTHORITY = "com.aistudio.fixora.vqnxkp.sync"
    const val PERMISSION = "com.aistudio.aru.permission.SYNC"
    const val USER_PACKAGE = "com.aistudio.fixora.vqnxkp"
    const val METHOD_GET_STATE = "get_state"
    const val METHOD_DISPATCH_ACTION = "dispatch_action"
    const val EXTRA_STATE_JSON = "state_json"
    val STATE_URI: Uri = Uri.parse("content://$AUTHORITY/state")
}

data class SyncSnapshot(
    val bookings: List<LaptopBooking>,
    val technicians: List<Technician>,
    val services: List<LaptopService>,
    val disabledServiceIds: Set<String>,
    val offers: List<OfferItem>,
    val disabledOfferIds: Set<String>,
    val complaints: List<SupportComplaint>,
    val chatMessages: List<SupportChatMessage>,
    val notifications: List<AppNotification>,
    val activityLogs: List<AdminActivityLog>,
    val adminUnreadOrders: Int
)

/**
 * Thread-safe persistent JSON store inside ARU User app.
 * Shared securely with the standalone ARU Admin APK via AruSyncProvider.
 */
object AruSyncStore {
    private const val FILE_NAME = "aru_sync_state.json"
    private val lock = Any()
    private var appContext: Context? = null
    private val _snapshotFlow = MutableStateFlow<SyncSnapshot?>(null)
    val snapshotFlow: StateFlow<SyncSnapshot?> = _snapshotFlow.asStateFlow()

    fun ensureInitialized(context: Context): SyncSnapshot = synchronized(lock) {
        val ctx = context.applicationContext
        appContext = ctx
        _snapshotFlow.value?.let { return it }

        val file = File(ctx.filesDir, FILE_NAME)
        val loaded = if (file.exists()) {
            runCatching { fromJson(file.readText()) }.getOrNull()
        } else null

        val resolved = loaded ?: defaultSnapshot().also {
            runCatching { file.writeText(toJson(it)) }
        }
        _snapshotFlow.value = resolved
        resolved
    }

    fun getStateJson(context: Context): String {
        val snap = ensureInitialized(context)
        return toJson(snap)
    }

    fun updateFromUser(context: Context, snap: SyncSnapshot) = synchronized(lock) {
        val ctx = context.applicationContext
        appContext = ctx
        _snapshotFlow.value = snap
        runCatching {
            File(ctx.filesDir, FILE_NAME).writeText(toJson(snap))
            ctx.contentResolver.notifyChange(AruSyncContract.STATE_URI, null)
        }
    }

    fun applyAdminAction(context: Context, actionJson: String): String = synchronized(lock) {
        val ctx = context.applicationContext
        val current = ensureInitialized(ctx)
        val updated = runCatching { reduceAction(current, JSONObject(actionJson)) }.getOrDefault(current)
        _snapshotFlow.value = updated
        runCatching {
            File(ctx.filesDir, FILE_NAME).writeText(toJson(updated))
            ctx.contentResolver.notifyChange(AruSyncContract.STATE_URI, null)
        }
        toJson(updated)
    }

    fun defaultSnapshot() = SyncSnapshot(
        bookings = FixoraSeedData.initialBookings,
        technicians = FixoraSeedData.technicians,
        services = FixoraSeedData.services,
        disabledServiceIds = emptySet(),
        offers = FixoraSeedData.offers,
        disabledOfferIds = emptySet(),
        complaints = FixoraSeedData.initialComplaints,
        chatMessages = FixoraSeedData.initialChats,
        notifications = FixoraSeedData.notifications,
        activityLogs = FixoraSeedData.initialActivityLogs,
        adminUnreadOrders = 1
    )

    private fun reduceAction(state: SyncSnapshot, obj: JSONObject): SyncSnapshot {
        val type = obj.optString("type")
        val now = System.currentTimeMillis()
        return when (type) {
            "clear_unread" -> state.copy(adminUnreadOrders = 0)

            "assign_tech" -> {
                val bookingId = obj.optString("bookingId")
                val techId = obj.optString("techId")
                val tech = state.technicians.find { it.id == techId } ?: return state
                val updated = state.bookings.map { b ->
                    if (b.bookingId == bookingId) {
                        val nextStatus = if (b.status == BookingStatus.PENDING) BookingStatus.ACTIVE else b.status
                        val nextProgress = if (b.progress < 0.35f) 0.35f else b.progress
                        b.copy(
                            technicianId = tech.id,
                            status = nextStatus,
                            statusLabel = "${tech.name.substringBefore(" ")} Assigned",
                            etaText = tech.distanceText.substringAfter("• ", "ETA 20 min"),
                            progress = nextProgress,
                            milestones = b.milestones.mapIndexed { idx, ms ->
                                when (idx) {
                                    0 -> ms.copy(isDone = true, isCurrent = false)
                                    1 -> ms.copy(subtitle = "${tech.name} assigned by Admin", timeText = "Live", isDone = false, isCurrent = true)
                                    else -> ms
                                }
                            }
                        )
                    } else b
                }
                state.copy(
                    bookings = updated,
                    notifications = listOf(AppNotification("nt_$now", "Engineer Assigned", "${tech.name} assigned to $bookingId", "Just now", true)) + state.notifications,
                    activityLogs = listOf(AdminActivityLog("log_$now", "Assigned ${tech.name} → $bookingId", "Just now")) + state.activityLogs.take(15)
                )
            }

            "advance_order" -> {
                val bookingId = obj.optString("bookingId")
                var notifText = ""
                var nextStageLabel = ""
                val updated = state.bookings.map { b ->
                    if (b.bookingId != bookingId) return@map b
                    val tech = state.technicians.find { it.id == b.technicianId }
                    when {
                        b.status == BookingStatus.PENDING -> {
                            nextStageLabel = "Accepted & Dispatched"
                            notifText = "${b.bookingId} accepted • ${tech?.name ?: "Engineer"} is heading over"
                            b.copy(
                                status = BookingStatus.ACTIVE,
                                statusLabel = "Engineer Dispatched",
                                etaText = "22 min left",
                                progress = 0.42f,
                                milestones = b.milestones.mapIndexed { idx, ms ->
                                    ms.copy(isDone = idx == 0, isCurrent = idx == 1, timeText = if (idx == 1) "Live" else ms.timeText)
                                }
                            )
                        }
                        b.status == BookingStatus.ACTIVE && b.progress < 0.72f -> {
                            nextStageLabel = "Repairing Device"
                            notifText = "${b.bookingId} diagnostics passed • Repair in progress"
                            b.copy(
                                statusLabel = "Precision Repair Live",
                                etaText = "12 min left",
                                progress = 0.75f,
                                milestones = b.milestones.mapIndexed { idx, ms ->
                                    val doneIdx = (b.milestones.size - 2).coerceAtLeast(1)
                                    ms.copy(isDone = idx < doneIdx, isCurrent = idx == doneIdx, timeText = if (idx == doneIdx) "Live" else ms.timeText)
                                }
                            )
                        }
                        b.status == BookingStatus.ACTIVE -> {
                            nextStageLabel = "Completed & Sealed"
                            notifText = "${b.bookingId} completed! Digital warranty seal active."
                            b.copy(
                                status = BookingStatus.COMPLETED,
                                statusLabel = "Completed • Verified",
                                etaText = "Delivered",
                                progress = 1f,
                                milestones = b.milestones.map { it.copy(isDone = true, isCurrent = false) }
                            )
                        }
                        else -> b
                    }
                }
                if (nextStageLabel.isEmpty()) return state
                state.copy(
                    bookings = updated,
                    notifications = listOf(AppNotification("nt_$now", "Order Update", notifText, "Just now", true)) + state.notifications,
                    activityLogs = listOf(AdminActivityLog("log_$now", "$bookingId → $nextStageLabel", "Just now")) + state.activityLogs.take(15)
                )
            }

            "cancel_order" -> {
                val bookingId = obj.optString("bookingId")
                val updated = state.bookings.map { b ->
                    if (b.bookingId == bookingId && b.status != BookingStatus.COMPLETED) {
                        b.copy(
                            status = BookingStatus.CANCELLED,
                            statusLabel = "Cancelled by Admin",
                            etaText = "Refunded",
                            progress = 0f
                        )
                    } else b
                }
                state.copy(
                    bookings = updated,
                    notifications = listOf(AppNotification("nt_$now", "Order Cancelled", "Booking $bookingId was cancelled & refunded by Admin.", "Just now", true)) + state.notifications,
                    activityLogs = listOf(AdminActivityLog("log_$now", "Cancelled order $bookingId", "Just now")) + state.activityLogs.take(15)
                )
            }

            "move_tech" -> {
                val techId = obj.optString("techId")
                val tech = state.technicians.find { it.id == techId } ?: return state
                val assignedBooking = state.bookings.firstOrNull {
                    it.technicianId == techId && (it.status == BookingStatus.ACTIVE || it.status == BookingStatus.PENDING)
                }
                val targetX = assignedBooking?.destX ?: ((tech.mapX + 0.14f) % 0.85f).coerceIn(0.15f, 0.88f)
                val targetY = assignedBooking?.destY ?: ((tech.mapY + 0.10f) % 0.80f).coerceIn(0.18f, 0.84f)
                val newX = tech.mapX + (targetX - tech.mapX) * 0.45f
                val newY = tech.mapY + (targetY - tech.mapY) * 0.45f
                val dist = hypot((targetX - newX).toDouble(), (targetY - newY).toDouble())
                val arrived = dist < 0.045
                val newEta = if (arrived) "Arrived" else "ETA ${(dist * 45).toInt().coerceAtLeast(3)} min"
                val newDistKm = if (arrived) "0.1 km" else String.format("%.1f km", (dist * 8.5).coerceAtLeast(0.3))

                val updatedTechs = state.technicians.map { t ->
                    if (t.id == techId) {
                        t.copy(
                            mapX = if (arrived) targetX else newX,
                            mapY = if (arrived) targetY else newY,
                            lat = assignedBooking?.destLat ?: (t.lat + 0.004),
                            lng = assignedBooking?.destLng ?: (t.lng + 0.004),
                            distanceText = "$newDistKm • $newEta",
                            areaName = if (arrived && assignedBooking != null) assignedBooking.addressArea else "En route • Live GPS"
                        )
                    } else t
                }
                val updatedBookings = state.bookings.map { b ->
                    if (assignedBooking != null && b.bookingId == assignedBooking.bookingId) {
                        b.copy(
                            status = BookingStatus.ACTIVE,
                            etaText = newEta,
                            statusLabel = if (arrived) "Engineer Arrived at Door" else "En Route • Live GPS",
                            progress = if (arrived) 0.86f else (b.progress + 0.10f).coerceAtMost(0.84f)
                        )
                    } else b
                }
                val notifs = if (assignedBooking != null) {
                    listOf(AppNotification("nt_$now", "Live Map Update", "${tech.name} is now $newDistKm away ($newEta).", "Just now", true)) + state.notifications
                } else state.notifications
                state.copy(
                    technicians = updatedTechs,
                    bookings = updatedBookings,
                    notifications = notifs,
                    activityLogs = listOf(AdminActivityLog("log_$now", "${tech.name.substringBefore(" ")} moved → $newEta", "Just now")) + state.activityLogs.take(15)
                )
            }

            "toggle_tech" -> {
                val techId = obj.optString("techId")
                var label = ""
                val updated = state.technicians.map { t ->
                    if (t.id == techId) {
                        val next = !t.isAvailable
                        label = "${t.name.substringBefore(" ")} is now ${if (next) "Online" else "Busy"}"
                        t.copy(isAvailable = next)
                    } else t
                }
                state.copy(
                    technicians = updated,
                    activityLogs = if (label.isNotEmpty()) listOf(AdminActivityLog("log_$now", label, "Just now")) + state.activityLogs.take(15) else state.activityLogs
                )
            }

            "adjust_price" -> {
                val serviceId = obj.optString("serviceId")
                val delta = obj.optInt("delta", 0).coerceIn(-1000, 1000)
                var msg = ""
                val updated = state.services.map { s ->
                    if (s.id == serviceId) {
                        val next = (s.startingPrice + delta).coerceIn(299, 19999)
                        msg = "${s.name}: ₹$next"
                        s.copy(startingPrice = next)
                    } else s
                }
                state.copy(
                    services = updated,
                    activityLogs = if (msg.isNotEmpty()) listOf(AdminActivityLog("log_$now", "Price updated • $msg", "Just now")) + state.activityLogs.take(15) else state.activityLogs
                )
            }

            "toggle_service" -> {
                val serviceId = obj.optString("serviceId")
                val next = if (serviceId in state.disabledServiceIds) state.disabledServiceIds - serviceId else state.disabledServiceIds + serviceId
                state.copy(disabledServiceIds = next)
            }

            "toggle_offer" -> {
                val offerId = obj.optString("offerId")
                val next = if (offerId in state.disabledOfferIds) state.disabledOfferIds - offerId else state.disabledOfferIds + offerId
                state.copy(disabledOfferIds = next)
            }

            "reply_chat" -> {
                val text = obj.optString("text").trim()
                if (text.isEmpty()) return state
                val reply = SupportChatMessage("adm_${state.chatMessages.size + 1}", "[Admin] $text", false, "Now")
                state.copy(
                    chatMessages = state.chatMessages + reply,
                    notifications = listOf(AppNotification("nt_$now", "Support Reply", text, "Just now", true)) + state.notifications,
                    activityLogs = listOf(AdminActivityLog("log_$now", "Replied to User Chat: \"$text\"", "Just now")) + state.activityLogs.take(15)
                )
            }

            "resolve_complaint" -> {
                val complaintId = obj.optString("complaintId")
                val updated = state.complaints.map { c ->
                    if (c.id == complaintId) c.copy(status = "Resolved by Admin", updatedAgo = "Just now") else c
                }
                state.copy(
                    complaints = updated,
                    notifications = listOf(AppNotification("nt_$now", "Ticket Resolved", "Complaint $complaintId marked Resolved.", "Just now", true)) + state.notifications,
                    activityLogs = listOf(AdminActivityLog("log_$now", "Resolved ticket $complaintId", "Just now")) + state.activityLogs.take(15)
                )
            }

            else -> state
        }
    }

    fun toJson(snap: SyncSnapshot): String {
        val root = JSONObject()
        root.put("adminUnreadOrders", snap.adminUnreadOrders)

        root.put("bookings", JSONArray().apply {
            snap.bookings.forEach { b ->
                put(JSONObject().apply {
                    put("bookingId", b.bookingId)
                    put("serviceName", b.serviceName)
                    put("serviceKind", b.serviceKind.name)
                    put("laptopName", b.laptopName)
                    put("brandName", b.brandName)
                    put("technicianId", b.technicianId)
                    put("price", b.price)
                    put("discount", b.discount)
                    put("status", b.status.name)
                    put("statusLabel", b.statusLabel)
                    put("etaText", b.etaText)
                    put("progress", b.progress.toDouble())
                    put("scheduledLabel", b.scheduledLabel)
                    put("paymentLabel", b.paymentLabel)
                    put("destX", b.destX.toDouble())
                    put("destY", b.destY.toDouble())
                    put("destLat", b.destLat)
                    put("destLng", b.destLng)
                    put("addressArea", b.addressArea)
                    put("milestones", JSONArray().apply {
                        b.milestones.forEach { m ->
                            put(JSONObject().apply {
                                put("title", m.title)
                                put("subtitle", m.subtitle)
                                put("timeText", m.timeText)
                                put("isDone", m.isDone)
                                put("isCurrent", m.isCurrent)
                            })
                        }
                    })
                })
            }
        })

        root.put("technicians", JSONArray().apply {
            snap.technicians.forEach { t ->
                put(JSONObject().apply {
                    put("id", t.id)
                    put("name", t.name)
                    put("title", t.title)
                    put("experienceYears", t.experienceYears)
                    put("rating", t.rating)
                    put("completedRepairs", t.completedRepairs)
                    put("isAvailable", t.isAvailable)
                    put("distanceText", t.distanceText)
                    put("baseCharge", t.baseCharge)
                    put("phone", t.phone)
                    put("mapX", t.mapX.toDouble())
                    put("mapY", t.mapY.toDouble())
                    put("lat", t.lat)
                    put("lng", t.lng)
                    put("areaName", t.areaName)
                })
            }
        })

        root.put("servicePrices", JSONObject().apply {
            snap.services.forEach { put(it.id, it.startingPrice) }
        })
        root.put("disabledServiceIds", JSONArray(snap.disabledServiceIds.toList()))
        root.put("disabledOfferIds", JSONArray(snap.disabledOfferIds.toList()))

        root.put("complaints", JSONArray().apply {
            snap.complaints.forEach { c ->
                put(JSONObject().apply {
                    put("id", c.id)
                    put("subject", c.subject)
                    put("status", c.status)
                    put("updatedAgo", c.updatedAgo)
                })
            }
        })

        root.put("chats", JSONArray().apply {
            snap.chatMessages.forEach { m ->
                put(JSONObject().apply {
                    put("id", m.id)
                    put("text", m.text)
                    put("isFromUser", m.isFromUser)
                    put("time", m.time)
                })
            }
        })

        root.put("notifications", JSONArray().apply {
            snap.notifications.forEach { n ->
                put(JSONObject().apply {
                    put("id", n.id)
                    put("title", n.title)
                    put("body", n.body)
                    put("timeAgo", n.timeAgo)
                    put("isUnread", n.isUnread)
                })
            }
        })

        root.put("logs", JSONArray().apply {
            snap.activityLogs.forEach { l ->
                put(JSONObject().apply {
                    put("id", l.id)
                    put("message", l.message)
                    put("time", l.time)
                    put("isAlert", l.isAlert)
                })
            }
        })

        return root.toString()
    }

    private fun fromJson(raw: String): SyncSnapshot {
        val root = JSONObject(raw)
        val baseTechs = FixoraSeedData.technicians.associateBy { it.id }

        val bookings = buildList {
            val arr = root.optJSONArray("bookings") ?: JSONArray()
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                val msArr = o.optJSONArray("milestones") ?: JSONArray()
                val milestones = buildList {
                    for (j in 0 until msArr.length()) {
                        val mo = msArr.getJSONObject(j)
                        add(
                            TrackingMilestone(
                                title = mo.optString("title"),
                                subtitle = mo.optString("subtitle"),
                                timeText = mo.optString("timeText"),
                                isDone = mo.optBoolean("isDone"),
                                isCurrent = mo.optBoolean("isCurrent")
                            )
                        )
                    }
                }
                val kind = runCatching { LaptopServiceKind.valueOf(o.optString("serviceKind")) }.getOrDefault(LaptopServiceKind.SCREEN)
                val status = runCatching { BookingStatus.valueOf(o.optString("status")) }.getOrDefault(BookingStatus.PENDING)
                add(
                    LaptopBooking(
                        bookingId = o.optString("bookingId"),
                        serviceName = o.optString("serviceName"),
                        serviceKind = kind,
                        laptopName = o.optString("laptopName"),
                        brandName = o.optString("brandName"),
                        technicianId = o.optString("technicianId"),
                        price = o.optInt("price"),
                        discount = o.optInt("discount"),
                        status = status,
                        statusLabel = o.optString("statusLabel"),
                        etaText = o.optString("etaText"),
                        progress = o.optDouble("progress", 0.2).toFloat(),
                        scheduledLabel = o.optString("scheduledLabel"),
                        paymentLabel = o.optString("paymentLabel"),
                        milestones = milestones,
                        destX = o.optDouble("destX", 0.68).toFloat(),
                        destY = o.optDouble("destY", 0.36).toFloat(),
                        destLat = o.optDouble("destLat", 12.9352),
                        destLng = o.optDouble("destLng", 77.6245),
                        addressArea = o.optString("addressArea", "Koramangala")
                    )
                )
            }
        }.ifEmpty { FixoraSeedData.initialBookings }

        val technicians = buildList {
            val arr = root.optJSONArray("technicians") ?: JSONArray()
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                val id = o.optString("id")
                val seed = baseTechs[id] ?: FixoraSeedData.technicians.first()
                add(
                    seed.copy(
                        id = id,
                        name = o.optString("name", seed.name),
                        title = o.optString("title", seed.title),
                        experienceYears = o.optInt("experienceYears", seed.experienceYears),
                        rating = o.optDouble("rating", seed.rating),
                        completedRepairs = o.optInt("completedRepairs", seed.completedRepairs),
                        isAvailable = o.optBoolean("isAvailable", seed.isAvailable),
                        distanceText = o.optString("distanceText", seed.distanceText),
                        baseCharge = o.optInt("baseCharge", seed.baseCharge),
                        phone = o.optString("phone", seed.phone),
                        mapX = o.optDouble("mapX", seed.mapX.toDouble()).toFloat(),
                        mapY = o.optDouble("mapY", seed.mapY.toDouble()).toFloat(),
                        lat = o.optDouble("lat", seed.lat),
                        lng = o.optDouble("lng", seed.lng),
                        areaName = o.optString("areaName", seed.areaName)
                    )
                )
            }
        }.ifEmpty { FixoraSeedData.technicians }

        val priceObj = root.optJSONObject("servicePrices") ?: JSONObject()
        val services = FixoraSeedData.services.map { s ->
            if (priceObj.has(s.id)) s.copy(startingPrice = priceObj.optInt(s.id, s.startingPrice)) else s
        }

        val disabledServices = buildSet {
            val arr = root.optJSONArray("disabledServiceIds") ?: JSONArray()
            for (i in 0 until arr.length()) add(arr.optString(i))
        }
        val disabledOffers = buildSet {
            val arr = root.optJSONArray("disabledOfferIds") ?: JSONArray()
            for (i in 0 until arr.length()) add(arr.optString(i))
        }

        val complaints = buildList {
            val arr = root.optJSONArray("complaints") ?: JSONArray()
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                add(SupportComplaint(o.optString("id"), o.optString("subject"), o.optString("status"), o.optString("updatedAgo")))
            }
        }.ifEmpty { FixoraSeedData.initialComplaints }

        val chats = buildList {
            val arr = root.optJSONArray("chats") ?: JSONArray()
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                add(SupportChatMessage(o.optString("id"), o.optString("text"), o.optBoolean("isFromUser"), o.optString("time")))
            }
        }.ifEmpty { FixoraSeedData.initialChats }

        val notifications = buildList {
            val arr = root.optJSONArray("notifications") ?: JSONArray()
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                add(AppNotification(o.optString("id"), o.optString("title"), o.optString("body"), o.optString("timeAgo"), o.optBoolean("isUnread")))
            }
        }

        val logs = buildList {
            val arr = root.optJSONArray("logs") ?: JSONArray()
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                add(AdminActivityLog(o.optString("id"), o.optString("message"), o.optString("time"), o.optBoolean("isAlert")))
            }
        }

        return SyncSnapshot(
            bookings = bookings,
            technicians = technicians,
            services = services,
            disabledServiceIds = disabledServices,
            offers = FixoraSeedData.offers,
            disabledOfferIds = disabledOffers,
            complaints = complaints,
            chatMessages = chats,
            notifications = notifications,
            activityLogs = logs,
            adminUnreadOrders = root.optInt("adminUnreadOrders", 0)
        )
    }
}
