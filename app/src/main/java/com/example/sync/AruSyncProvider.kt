package com.example.sync

import android.content.ContentProvider
import android.content.ContentValues
import android.database.Cursor
import android.net.Uri
import android.os.Bundle

/**
 * Secure exported ContentProvider (protected by signature-level permission) that allows
 * the standalone ARU Admin APK on the same phone to read & mutate live ARU User data.
 */
class AruSyncProvider : ContentProvider() {

    override fun onCreate(): Boolean {
        context?.let { AruSyncStore.ensureInitialized(it) }
        return true
    }

    override fun call(method: String, arg: String?, extras: Bundle?): Bundle? {
        val ctx = context ?: return null
        return when (method) {
            AruSyncContract.METHOD_GET_STATE -> Bundle().apply {
                putString(AruSyncContract.EXTRA_STATE_JSON, AruSyncStore.getStateJson(ctx))
            }
            AruSyncContract.METHOD_DISPATCH_ACTION -> {
                val json = if (!arg.isNullOrBlank()) {
                    AruSyncStore.applyAdminAction(ctx, arg)
                } else {
                    AruSyncStore.getStateJson(ctx)
                }
                Bundle().apply {
                    putString(AruSyncContract.EXTRA_STATE_JSON, json)
                }
            }
            else -> null
        }
    }

    override fun query(
        uri: Uri,
        projection: Array<out String>?,
        selection: String?,
        selectionArgs: Array<out String>?,
        sortOrder: String?
    ): Cursor? = null

    override fun getType(uri: Uri): String = "application/json"

    override fun insert(uri: Uri, values: ContentValues?): Uri? = null

    override fun delete(uri: Uri, selection: String?, selectionArgs: Array<out String>?): Int = 0

    override fun update(
        uri: Uri,
        values: ContentValues?,
        selection: String?,
        selectionArgs: Array<out String>?
    ): Int = 0
}
