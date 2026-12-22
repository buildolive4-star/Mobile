package com.example.admin.sync

import android.content.Context
import android.database.ContentObserver
import android.net.Uri
import android.os.Handler
import android.os.Looper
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
}
