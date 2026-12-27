package com.example.engineer.auth

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.GetCredentialException
import androidx.credentials.exceptions.NoCredentialException
import com.example.engineer.R
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.auth
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

tailrec fun Context?.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

fun engineerAuthUserFlow(auth: FirebaseAuth = Firebase.auth): Flow<FirebaseUser?> = callbackFlow {
    val listener = FirebaseAuth.AuthStateListener { firebaseAuth ->
        trySend(firebaseAuth.currentUser)
    }
    auth.addAuthStateListener(listener)
    trySend(auth.currentUser)
    awaitClose { auth.removeAuthStateListener(listener) }
}

suspend fun attemptEngineerAutoSignIn(context: Context): Result<FirebaseUser?> {
    val activity = context.findActivity() ?: return Result.success(null)
    val webClientId = runCatching { context.getString(R.string.default_web_client_id) }.getOrNull()
        ?: return Result.success(null)
    return try {
        val credentialManager = CredentialManager.create(context)
        val googleIdOption = GetGoogleIdOption.Builder()
            .setFilterByAuthorizedAccounts(true)
            .setServerClientId(webClientId)
            .setAutoSelectEnabled(true)
            .build()
        val request = GetCredentialRequest.Builder()
            .addCredentialOption(googleIdOption)
            .build()
        val result = credentialManager.getCredential(activity, request)
        val cred = result.credential
        if (cred is CustomCredential && cred.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
            val idTokenCred = GoogleIdTokenCredential.createFrom(cred.data)
            val firebaseCred = GoogleAuthProvider.getCredential(idTokenCred.idToken, null)
            val authResult = Firebase.auth.signInWithCredential(firebaseCred).await()
            Result.success(authResult.user)
        } else {
            Result.success(null)
        }
    } catch (e: CancellationException) {
        throw e
    } catch (_: NoCredentialException) {
        Result.success(null)
    } catch (_: GetCredentialException) {
        Result.success(null)
    } catch (e: Exception) {
        Result.failure(e)
    }
}

suspend fun signInEngineerWithGoogle(context: Context): Result<FirebaseUser?> {
    val activity = context.findActivity()
        ?: return Result.failure(IllegalStateException("Activity not available for Google Sign-In"))
    val webClientId = runCatching { context.getString(R.string.default_web_client_id) }.getOrNull()
        ?: return Result.failure(IllegalStateException("Firebase OAuth client ID missing in google-services.json"))
    return try {
        val credentialManager = CredentialManager.create(context)
        val signInOption = GetSignInWithGoogleOption.Builder(webClientId).build()
        val request = GetCredentialRequest.Builder()
            .addCredentialOption(signInOption)
            .build()
        val result = credentialManager.getCredential(activity, request)
        val cred = result.credential
        if (cred is CustomCredential && cred.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
            val idTokenCred = GoogleIdTokenCredential.createFrom(cred.data)
            val firebaseCred = GoogleAuthProvider.getCredential(idTokenCred.idToken, null)
            val authResult = Firebase.auth.signInWithCredential(firebaseCred).await()
            Result.success(authResult.user)
        } else {
            Result.failure(IllegalStateException("Unsupported credential type returned"))
        }
    } catch (e: CancellationException) {
        throw e
    } catch (e: GetCredentialCancellationException) {
        android.util.Log.w("EngineerAuth", "Google Sign-In cancelled: ${e.message}")
        Result.success(null)
    } catch (e: GetCredentialException) {
        android.util.Log.e("EngineerAuth", "Google Sign-In failed: ${e.type} - ${e.message}")
        Result.failure(IllegalStateException(e.localizedMessage ?: "Google Sign-In failed"))
    } catch (e: Exception) {
        android.util.Log.e("EngineerAuth", "Unexpected Sign-In error", e)
        Result.failure(e)
    }
}

suspend fun signOutEngineer(context: Context) {
    withContext(NonCancellable) {
        Firebase.auth.signOut()
        runCatching {
            CredentialManager.create(context).clearCredentialState(ClearCredentialStateRequest())
        }
    }
}
