package com.example.admin

import android.content.Context
import android.database.ContentObserver
import android.graphics.Color as AndroidColor
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.admin.model.AdminTab
import com.example.admin.model.AdminUiState
import com.example.admin.sync.AdminSyncClient
import com.example.admin.theme.AruAdminTheme
import com.example.admin.theme.ElectricBlue
import com.example.admin.theme.InkDark
import com.example.admin.theme.PureWhite
import com.example.admin.ui.AdminHomeScreen
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import org.json.JSONObject
import kotlin.math.hypot

class AdminViewModel : ViewModel() {
    private val _state = MutableStateFlow(AdminUiState())
    val state: StateFlow<AdminUiState> = _state.asStateFlow()

    private var appContext: Context? = null
    private var observer: ContentObserver? = null

    fun attach(context: Context) {
        if (appContext != null) return
        val ctx = context.applicationContext
        appContext = ctx
        refreshFromUserApp(silent = true)
        observer = AdminSyncClient.registerObserver(ctx) {
            refreshFromUserApp(silent = true)
        }
    }

    override fun onCleared() {
        val ctx = appContext
        val obs = observer
        if (ctx != null && obs != null) {
            runCatching { ctx.contentResolver.unregisterContentObserver(obs) }
        }
        super.onCleared()
    }

    fun refreshFromUserApp(silent: Boolean = false) {
        val ctx = appContext ?: return
        val json = AdminSyncClient.fetchRemoteState(ctx)
        if (json != null) {
            _state.update { cur ->
                val parsed = runCatching { AdminSyncClient.parseIntoState(json, cur) }.getOrDefault(cur)
                if (!silent) parsed.copy(snackbarMessage = "Synced live with ARU User") else parsed
            }
        } else if (!silent) {
            _state.update { it.copy(isConnectedToUserApp = false, snackbarMessage = "Install ARU User app on this phone to sync live") }
        }
    }

    fun selectTab(tab: AdminTab) {
        _state.update { it.copy(tab = tab, unreadOrders = if (tab == AdminTab.ORDERS) 0 else it.unreadOrders) }
        if (tab == AdminTab.ORDERS) dispatchRemote(JSONObject().put("type", "clear_unread"))
    }

    fun setOrderFilter(filter: String) = _state.update { it.copy(orderFilter = filter) }
    fun selectTech(techId: String) = _state.update { it.copy(selectedTechId = techId) }
    fun consumeSnackbar() = _state.update { it.copy(snackbarMessage = null) }

    private fun dispatchRemote(obj: JSONObject, localFallback: (AdminUiState) -> AdminUiState = { it }, toast: String? = null) {
        val ctx = appContext
        val remoteJson = ctx?.let { AdminSyncClient.sendAction(it, obj) }
        if (remoteJson != null) {
            _state.update { cur ->
                val next = runCatching { AdminSyncClient.parseIntoState(remoteJson, cur) }.getOrDefault(cur)
                next.copy(snackbarMessage = toast ?: next.snackbarMessage)
            }
        } else {
            _state.update { cur -> localFallback(cur).copy(isConnectedToUserApp = false, snackbarMessage = toast) }
        }
    }

    fun assignTech(bookingId: String, techId: String) {
        dispatchRemote(
            JSONObject().put("type", "assign_tech").put("bookingId", bookingId).put("techId", techId),
            localFallback = { s ->
                s.copy(bookings = s.bookings.map { if (it.bookingId == bookingId) it.copy(technicianId = techId, status = "ACTIVE") else it })
            },
            toast = "Assigned engineer to $bookingId"
        )
    }

    fun advanceOrder(bookingId: String) {
        dispatchRemote(
            JSONObject().put("type", "advance_order").put("bookingId", bookingId),
            localFallback = { s ->
                s.copy(bookings = s.bookings.map { b ->
                    if (b.bookingId != bookingId) b
                    else if (b.status == "PENDING") b.copy(status = "ACTIVE", progress = 0.45f, etaText = "22 min left")
                    else b.copy(status = "COMPLETED", progress = 1f, etaText = "Delivered")
                })
            },
            toast = "Updated $bookingId"
        )
    }

    fun cancelOrder(bookingId: String) {
        dispatchRemote(
            JSONObject().put("type", "cancel_order").put("bookingId", bookingId),
            localFallback = { s ->
                s.copy(bookings = s.bookings.map { if (it.bookingId == bookingId) it.copy(status = "CANCELLED", etaText = "Refunded", progress = 0f) else it })
            },
            toast = "Cancelled $bookingId"
        )
    }

    fun moveTech(techId: String) {
        dispatchRemote(
            JSONObject().put("type", "move_tech").put("techId", techId),
            localFallback = { s ->
                val tech = s.technicians.find { it.id == techId } ?: return@dispatchRemote s
                val job = s.bookings.firstOrNull { it.technicianId == techId && (it.status == "ACTIVE" || it.status == "PENDING") }
                val tx = job?.destX ?: 0.72f
                val ty = job?.destY ?: 0.30f
                val nx = tech.mapX + (tx - tech.mapX) * 0.45f
                val ny = tech.mapY + (ty - tech.mapY) * 0.45f
                val dist = hypot((tx - nx).toDouble(), (ty - ny).toDouble())
                val eta = if (dist < 0.045) "Arrived" else "ETA ${(dist * 45).toInt().coerceAtLeast(3)} min"
                s.copy(
                    technicians = s.technicians.map { if (it.id == techId) it.copy(mapX = nx, mapY = ny, distanceText = "Live • $eta") else it },
                    bookings = s.bookings.map { if (job != null && it.bookingId == job.bookingId) it.copy(etaText = eta, status = "ACTIVE") else it }
                )
            },
            toast = "Engineer GPS updated live!"
        )
    }

    fun toggleTech(techId: String) {
        dispatchRemote(
            JSONObject().put("type", "toggle_tech").put("techId", techId),
            localFallback = { s ->
                s.copy(technicians = s.technicians.map { if (it.id == techId) it.copy(isAvailable = !it.isAvailable) else it })
            },
            toast = "Engineer status updated"
        )
    }

    fun adjustPrice(serviceId: String, delta: Int) {
        dispatchRemote(
            JSONObject().put("type", "adjust_price").put("serviceId", serviceId).put("delta", delta),
            localFallback = { s ->
                s.copy(services = s.services.map { if (it.id == serviceId) it.copy(price = (it.price + delta).coerceIn(299, 19999)) else it })
            },
            toast = "Price synced live!"
        )
    }

    fun toggleService(serviceId: String) {
        dispatchRemote(
            JSONObject().put("type", "toggle_service").put("serviceId", serviceId),
            localFallback = { s ->
                s.copy(services = s.services.map { if (it.id == serviceId) it.copy(enabled = !it.enabled) else it })
            },
            toast = "Service availability updated"
        )
    }

    fun toggleOffer(offerId: String) {
        dispatchRemote(
            JSONObject().put("type", "toggle_offer").put("offerId", offerId),
            localFallback = { s ->
                s.copy(offers = s.offers.map { if (it.id == offerId) it.copy(enabled = !it.enabled) else it })
            },
            toast = "Offer status updated"
        )
    }

    fun replyChat(text: String) {
        dispatchRemote(
            JSONObject().put("type", "reply_chat").put("text", text),
            localFallback = { s ->
                s.copy(chats = s.chats + com.example.admin.model.AdminChatMsg("adm_${s.chats.size + 1}", "[Admin] $text", false, "Now"))
            },
            toast = "Reply sent to ARU User chat!"
        )
    }

    fun resolveComplaint(complaintId: String) {
        dispatchRemote(
            JSONObject().put("type", "resolve_complaint").put("complaintId", complaintId),
            localFallback = { s ->
                s.copy(complaints = s.complaints.map { if (it.id == complaintId) it.copy(status = "Resolved by Admin", updatedAgo = "Just now") else it })
            },
            toast = "$complaintId resolved!"
        )
    }
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(AndroidColor.TRANSPARENT, AndroidColor.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.light(AndroidColor.TRANSPARENT, AndroidColor.TRANSPARENT)
        )
        setContent {
            AruAdminTheme {
                val vm: AdminViewModel = viewModel()
                val state by vm.state.collectAsStateWithLifecycle()
                val snackbarHostState = remember { SnackbarHostState() }

                LaunchedEffect(Unit) { vm.attach(this@MainActivity) }
                LaunchedEffect(state.snackbarMessage) {
                    val m = state.snackbarMessage
                    if (m != null) {
                        snackbarHostState.showSnackbar(m)
                        vm.consumeSnackbar()
                    }
                }

                Box(modifier = Modifier.fillMaxSize()) {
                    AdminHomeScreen(
                        state = state,
                        onSelectTab = vm::selectTab,
                        onRefreshSync = { vm.refreshFromUserApp(silent = false) },
                        onOpenUserApp = {
                            val intent = packageManager.getLaunchIntentForPackage(AdminSyncClient.USER_PACKAGE)
                            if (intent != null) startActivity(intent)
                            else vm.refreshFromUserApp(silent = false)
                        },
                        onFilterOrders = vm::setOrderFilter,
                        onAssignTech = vm::assignTech,
                        onAdvanceOrder = vm::advanceOrder,
                        onCancelOrder = vm::cancelOrder,
                        onSelectTech = vm::selectTech,
                        onMoveTech = vm::moveTech,
                        onToggleTech = vm::toggleTech,
                        onAdjustPrice = vm::adjustPrice,
                        onToggleService = vm::toggleService,
                        onToggleOffer = vm::toggleOffer,
                        onReplyChat = vm::replyChat,
                        onResolveComplaint = vm::resolveComplaint
                    )

                    SnackbarHost(
                        hostState = snackbarHostState,
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .windowInsetsPadding(WindowInsets.navigationBars)
                            .padding(bottom = 86.dp, start = 20.dp, end = 20.dp)
                    ) { data ->
                        Surface(
                            color = PureWhite,
                            shape = RoundedCornerShape(16.dp),
                            shadowElevation = 10.dp,
                            border = BorderStroke(1.dp, ElectricBlue.copy(alpha = 0.35f))
                        ) {
                            Text(
                                text = data.visuals.message,
                                style = MaterialTheme.typography.labelLarge.copy(color = InkDark),
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}
