package com.example.data

import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestoreException
import org.json.JSONArray
import org.json.JSONObject

enum class OperationType(val value: String) {
    CREATE("create"),
    UPDATE("update"),
    DELETE("delete"),
    LIST("list"),
    GET("get"),
    WRITE("write")
}

fun unwrapFirestoreException(e: Throwable): FirebaseFirestoreException? {
    var cur: Throwable? = e
    while (cur != null) {
        if (cur is FirebaseFirestoreException) return cur
        cur = cur.cause
    }
    return null
}

fun handleFirestoreError(
    error: Throwable,
    operationType: OperationType,
    path: String?
): Throwable {
    val auth = Firebase.auth
    val user = auth.currentUser
    val providers = JSONArray().apply {
        user?.providerData?.forEach { p ->
            put(
                JSONObject().apply {
                    put("providerId", p.providerId)
                    put("displayName", p.displayName ?: JSONObject.NULL)
                    put("email", p.email ?: JSONObject.NULL)
                }
            )
        }
    }
    val errInfo = JSONObject().apply {
        put("error", error.message ?: error.toString())
        put("operationType", operationType.value)
        put("path", path ?: JSONObject.NULL)
        put(
            "authInfo",
            JSONObject().apply {
                put("userId", user?.uid ?: JSONObject.NULL)
                put("email", user?.email ?: JSONObject.NULL)
                put("emailVerified", user?.isEmailVerified ?: false)
                put("isAnonymous", user?.isAnonymous ?: false)
                put("providerInfo", providers)
            }
        )
    }
    val msg = "Firestore Error: $errInfo"
    Log.e("AruFirestore", msg, error)
    return error
}
