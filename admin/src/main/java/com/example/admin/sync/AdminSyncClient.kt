package com.example.admin.sync

import android.content.Context
import android.database.ContentObserver
import android.net.Uri
import android.os.Handler
import android.os.Looper
import com.example.admin.model.AdminBooking
import com.example.admin.model.AdminChatMsg
import com.example.admin.model.AdminComplaint
import com.example.admin.model.AdminLog
import com.example.admin.model.AdminOffer
import com.example.admin.model.AdminSeed
import com.example.admin.model.AdminService
import com.example.admin.model.AdminTechnician
import com.example.admin.model.AdminUiState
import org.json.JSONArray
import org.json.JSONObject

object AdminSyncClient {
    const val USER_PACKAGE = "com.aistudio.fixora.vqnxkp"
    private const val AUTHORITY = "com.aistudio.fixora.vqnxkp.sync"
    private const val METHOD_GET_STATE = "get_state"
    private const val METHOD_DISPATCH_ACTION = "dispatch_action"
    private const val EXTRA_STATE_JSON = "state_json"
    val STATE_URI: Uri = Uri.parse("content://$AUTHORITY/state")

    fun fetchRemoteState(context: Context): String? = runCatching {
        context.contentResolver
            .call(STATE_URI, METHOD_GET_STATE, null, null)
            ?.getString(EXTRA_STATE_JSON)
    }.getOrNull()

    fun sendAction(context: Context, actionJson: JSONObject): String? = runCatching {
        context.contentResolver
            .call(STATE_URI, METHOD_DISPATCH_ACTION, actionJson.toString(), null)
            ?.getString(EXTRA_STATE_JSON)
    }.getOrNull()

    fun registerObserver(context: Context, onChanged: () -> Unit): ContentObserver? {
        val observer = object : ContentObserver(Handler(Looper.getMainLooper())) {
            override fun onChange(selfChange: Boolean) {
                onChanged()
            }
        }
        return runCatching {
            context.contentResolver.registerContentObserver(STATE_URI, true, observer)
            observer
        }.getOrNull()
    }

    fun parseIntoState(raw: String, current: AdminUiState): AdminUiState {
        val root = JSONObject(raw)

        val bookings = buildList {
            val arr = root.optJSONArray("bookings") ?: JSONArray()
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                add(
                    AdminBooking(
                        bookingId = o.optString("bookingId"),
                        serviceName = o.optString("serviceName"),
                        laptopName = o.optString("laptopName"),
                        technicianId = o.optString("technicianId"),
                        price = o.optInt("price"),
                        status = o.optString("status"),
                        statusLabel = o.optString("statusLabel"),
                        etaText = o.optString("etaText"),
                        progress = o.optDouble("progress", 0.2).toFloat(),
                        destX = o.optDouble("destX", 0.68).toFloat(),
                        destY = o.optDouble("destY", 0.36).toFloat(),
                        destLat = o.optDouble("destLat", 12.9352),
                        destLng = o.optDouble("destLng", 77.6245),
                        addressArea = o.optString("addressArea", "Koramangala")
                    )
                )
            }
        }

        val technicians = buildList {
            val arr = root.optJSONArray("technicians") ?: JSONArray()
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                add(
                    AdminTechnician(
                        id = o.optString("id"),
                        name = o.optString("name"),
                        title = o.optString("title"),
                        rating = o.optDouble("rating", 4.9),
                        completedRepairs = o.optInt("completedRepairs", 0),
                        isAvailable = o.optBoolean("isAvailable", true),
                        distanceText = o.optString("distanceText"),
                        mapX = o.optDouble("mapX", 0.5).toFloat(),
                        mapY = o.optDouble("mapY", 0.5).toFloat(),
                        lat = o.optDouble("lat", 12.9716),
                        lng = o.optDouble("lng", 77.5946),
                        areaName = o.optString("areaName", "Bengaluru")
                    )
                )
            }
        }

        val priceObj = root.optJSONObject("servicePrices") ?: JSONObject()
        val disabledServices = buildSet {
            val arr = root.optJSONArray("disabledServiceIds") ?: JSONArray()
            for (i in 0 until arr.length()) add(arr.optString(i))
        }
        val services = AdminSeed.services.map { s ->
            val p = if (priceObj.has(s.id)) priceObj.optInt(s.id, s.price) else s.price
            s.copy(price = p, enabled = s.id !in disabledServices)
        }

        val disabledOffers = buildSet {
            val arr = root.optJSONArray("disabledOfferIds") ?: JSONArray()
            for (i in 0 until arr.length()) add(arr.optString(i))
        }
        val offers = AdminSeed.offers.map { o ->
            o.copy(enabled = o.id !in disabledOffers)
        }

        val complaints = buildList {
            val arr = root.optJSONArray("complaints") ?: JSONArray()
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                add(AdminComplaint(o.optString("id"), o.optString("subject"), o.optString("status"), o.optString("updatedAgo")))
            }
        }

        val chats = buildList {
            val arr = root.optJSONArray("chats") ?: JSONArray()
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                add(AdminChatMsg(o.optString("id"), o.optString("text"), o.optBoolean("isFromUser"), o.optString("time")))
            }
        }

        val logs = buildList {
            val arr = root.optJSONArray("logs") ?: JSONArray()
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                add(AdminLog(o.optString("id"), o.optString("message"), o.optString("time"), o.optBoolean("isAlert")))
            }
        }

        return current.copy(
            isConnectedToUserApp = true,
            bookings = bookings.ifEmpty { current.bookings },
            technicians = technicians.ifEmpty { current.technicians },
            services = services,
            offers = offers,
            complaints = complaints.ifEmpty { current.complaints },
            chats = chats.ifEmpty { current.chats },
            logs = logs.ifEmpty { current.logs },
            unreadOrders = root.optInt("adminUnreadOrders", 0)
        )
    }
}
