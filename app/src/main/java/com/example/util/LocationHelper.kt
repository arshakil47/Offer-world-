package com.example.util

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Geocoder
import android.location.Location
import android.os.Build
import androidx.core.content.ContextCompat
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import java.util.Locale
import kotlin.coroutines.resume

data class DetectedLocation(
    val city: String,
    val area: String = "",
    val country: String = ""
)

object LocationHelper {
    val SupportedCities = listOf(
        "Nationwide",
        "Dhaka",
        "Chattogram",
        "Sylhet",
        "Rajshahi",
        "Khulna",
        "Barishal",
        "Cox's Bazar",
        "Online / Worldwide"
    )

    fun hasCoarseLocationPermission(context: Context): Boolean {
        return ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
    }

    @SuppressLint("MissingPermission")
    suspend fun detectLiveLocation(context: Context): DetectedLocation? {
        if (!hasCoarseLocationPermission(context)) return null
        val fused = LocationServices.getFusedLocationProviderClient(context)

        // Try fresh balanced location first (short timeout for poor signal), then fallback to cached lastLocation
        val location: Location? = withTimeoutOrNull(8_000L) {
            suspendCancellableCoroutine<Location?> { cont ->
                val cts = CancellationTokenSource()
                cont.invokeOnCancellation { cts.cancel() }
                fused.getCurrentLocation(Priority.PRIORITY_BALANCED_POWER_ACCURACY, cts.token)
                    .addOnSuccessListener { loc -> cont.resume(loc) }
                    .addOnFailureListener { cont.resume(null) }
            }
        } ?: withTimeoutOrNull(4_000L) {
            suspendCancellableCoroutine<Location?> { cont ->
                fused.lastLocation
                    .addOnSuccessListener { loc -> cont.resume(loc) }
                    .addOnFailureListener { cont.resume(null) }
            }
        }

        if (location == null) return null

        return withContext(Dispatchers.IO) {
            try {
                val geocoder = Geocoder(context, Locale.ENGLISH)
                @Suppress("DEPRECATION")
                val addresses = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    withTimeoutOrNull(5_000L) {
                        suspendCancellableCoroutine { cont ->
                            geocoder.getFromLocation(location.latitude, location.longitude, 1) { list ->
                                cont.resume(list)
                            }
                        }
                    }
                } else {
                    geocoder.getFromLocation(location.latitude, location.longitude, 1)
                }
                val addr = addresses?.firstOrNull() ?: return@withContext null
                val rawCity = addr.locality
                    ?: addr.subAdminArea
                    ?: addr.adminArea
                    ?: return@withContext null

                val normalizedCity = SupportedCities.firstOrNull { city ->
                    city != "Nationwide" && city != "Online / Worldwide" && rawCity.contains(city, ignoreCase = true)
                } ?: rawCity.trim()

                DetectedLocation(
                    city = normalizedCity,
                    area = addr.subLocality.orEmpty().trim(),
                    country = addr.countryName.orEmpty().trim()
                )
            } catch (_: Exception) {
                null
            }
        }
    }
}
