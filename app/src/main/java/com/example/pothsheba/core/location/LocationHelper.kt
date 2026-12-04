package com.example.pothsheba.core.location

import android.annotation.SuppressLint
import android.content.Context
import android.location.Location
import com.example.pothsheba.core.config.ApiConfig
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withTimeoutOrNull

data class LatLngPoint(
    val latitude: Double,
    val longitude: Double,
    val isFallback: Boolean = false
)

object LocationHelper {

    val DHAKA_FALLBACK = LatLngPoint(
        latitude = ApiConfig.DHAKA_DEFAULT_LAT,
        longitude = ApiConfig.DHAKA_DEFAULT_LNG,
        isFallback = true
    )

    @SuppressLint("MissingPermission")
    suspend fun getCurrentOrFallbackLocation(
        context: Context,
        hasLocationPermission: Boolean
    ): LatLngPoint {
        if (!hasLocationPermission) return DHAKA_FALLBACK

        return try {
            val client = LocationServices.getFusedLocationProviderClient(context)
            val cts = CancellationTokenSource()
            val fresh: Location? = withTimeoutOrNull(4500L) {
                client.getCurrentLocation(Priority.PRIORITY_BALANCED_POWER_ACCURACY, cts.token).await()
            }
            if (fresh != null) {
                return LatLngPoint(fresh.latitude, fresh.longitude, isFallback = false)
            }
            val last: Location? = withTimeoutOrNull(1500L) {
                client.lastLocation.await()
            }
            if (last != null) {
                LatLngPoint(last.latitude, last.longitude, isFallback = false)
            } else {
                DHAKA_FALLBACK
            }
        } catch (_: Exception) {
            DHAKA_FALLBACK
        }
    }
}
