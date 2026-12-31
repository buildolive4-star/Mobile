package com.example.data

import android.annotation.SuppressLint
import android.content.Context
import android.location.Geocoder
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Build
import android.os.Looper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import java.util.Locale
import kotlin.coroutines.resume

data class FetchedLocationAddress(
    val addressLine: String,
    val areaName: String,
    val lat: Double,
    val lng: Double
)

/**
 * Fetches device's current GPS/Network coordinates via Android LocationManager
 * and reverse-geocodes a readable street address using Geocoder.
 * Caller MUST request ACCESS_COARSE_LOCATION / ACCESS_FINE_LOCATION at runtime first.
 */
object LocationAutofetchHelper {
    @SuppressLint("MissingPermission")
    suspend fun fetchCurrentAddress(context: Context): Result<FetchedLocationAddress> =
        withContext(Dispatchers.IO) {
            try {
                val lm = context.getSystemService(Context.LOCATION_SERVICE) as LocationManager
                val providers = listOf(
                    LocationManager.GPS_PROVIDER,
                    LocationManager.NETWORK_PROVIDER,
                    LocationManager.PASSIVE_PROVIDER
                )
                var best: Location? = null
                for (p in providers) {
                    if (!runCatching { lm.isProviderEnabled(p) }.getOrDefault(false)) continue
                    val loc = runCatching { lm.getLastKnownLocation(p) }.getOrNull() ?: continue
                    if (best == null || loc.accuracy < best.accuracy) {
                        best = loc
                    }
                }
                if (best == null) {
                    val activeProvider = listOf(
                        LocationManager.GPS_PROVIDER,
                        LocationManager.NETWORK_PROVIDER
                    ).firstOrNull { runCatching { lm.isProviderEnabled(it) }.getOrDefault(false) }
                    if (activeProvider != null) {
                        best = withTimeoutOrNull(6_000L) {
                            suspendCancellableCoroutine { cont ->
                                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                                    runCatching {
                                        lm.getCurrentLocation(
                                            activeProvider,
                                            null,
                                            context.mainExecutor
                                        ) { loc ->
                                            if (cont.isActive) cont.resume(loc)
                                        }
                                    }.onFailure {
                                        if (cont.isActive) cont.resume(null)
                                    }
                                } else {
                                    val listener = object : LocationListener {
                                        override fun onLocationChanged(location: Location) {
                                            runCatching { lm.removeUpdates(this) }
                                            if (cont.isActive) cont.resume(location)
                                        }
                                    }
                                    cont.invokeOnCancellation { runCatching { lm.removeUpdates(listener) } }
                                    runCatching {
                                        lm.requestLocationUpdates(activeProvider, 0L, 0f, listener, Looper.getMainLooper())
                                    }.onFailure {
                                        if (cont.isActive) cont.resume(null)
                                    }
                                }
                            }
                        }
                    }
                }
                if (best == null) {
                    return@withContext Result.failure(
                        IllegalStateException("GPS location not available yet. Enable Location/GPS and try again.")
                    )
                }

                val geocoder = Geocoder(context, Locale.getDefault())
                @Suppress("DEPRECATION")
                val addresses = runCatching {
                    geocoder.getFromLocation(best.latitude, best.longitude, 1)
                }.getOrNull()
                val first = addresses?.firstOrNull()
                val fullLine = first?.getAddressLine(0)?.take(220)
                    ?: String.format(Locale.US, "%.5f, %.5f", best.latitude, best.longitude)
                val area = first?.subLocality?.takeIf { it.isNotBlank() }
                    ?: first?.locality?.takeIf { it.isNotBlank() }
                    ?: first?.adminArea?.takeIf { it.isNotBlank() }
                    ?: "Detected Location"

                Result.success(
                    FetchedLocationAddress(
                        addressLine = fullLine,
                        areaName = area,
                        lat = best.latitude,
                        lng = best.longitude
                    )
                )
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
}
