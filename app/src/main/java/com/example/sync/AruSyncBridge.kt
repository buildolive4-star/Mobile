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
 * Legacy same-device provider kept signature-safe with empty defaults;
 * Cloud Firestore is the live source of truth across ARU User & ARU Admin.
 */
object AruSyncStore {
    private const val FILE_NAME = "aru_sync_state.json"
    private val lock = Any()
    private val _snapshotFlow = MutableStateFlow<SyncSnapshot?>(null)
    val snapshotFlow: StateFlow<SyncSnapshot?> = _snapshotFlow.asStateFlow()

    fun ensureInitialized(context: Context): SyncSnapshot = synchronized(lock) {
        _snapshotFlow.value?.let { return it }
        val resolved = defaultSnapshot()
        _snapshotFlow.value = resolved
        resolved
    }

    fun getStateJson(context: Context): String = toJson(ensureInitialized(context))

    fun applyAdminAction(context: Context, actionJson: String): String =
        toJson(ensureInitialized(context))

    fun defaultSnapshot() = SyncSnapshot(
        bookings = emptyList(),
        technicians = emptyList(),
        services = emptyList(),
        disabledServiceIds = emptySet(),
        offers = emptyList(),
        disabledOfferIds = emptySet(),
        complaints = emptyList(),
        chatMessages = emptyList(),
        notifications = emptyList(),
        activityLogs = emptyList(),
        adminUnreadOrders = 0
    )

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
        root.put("technicians", JSONArray())
        root.put("servicePrices", JSONObject())
        root.put("disabledServiceIds", JSONArray())
        root.put("disabledOfferIds", JSONArray())
        root.put("complaints", JSONArray())
        root.put("chats", JSONArray())
        root.put("notifications", JSONArray())
        root.put("logs", JSONArray())
        return root.toString()
    }
}
