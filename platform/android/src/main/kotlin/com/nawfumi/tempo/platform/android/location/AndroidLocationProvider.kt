package com.nawfumi.tempo.platform.android.location

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Build
import android.os.Bundle
import android.os.CancellationSignal
import android.os.Looper
import androidx.annotation.RequiresApi
import androidx.core.content.ContextCompat
import com.nawfumi.tempo.core.domain.prayer.LocationProvider
import com.nawfumi.tempo.core.model.prayer.PrayerLocation
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.coroutines.resume
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withTimeoutOrNull

/**
 * Android implementation of [LocationProvider] backed by [LocationManager].
 *
 * Requests only an approximate, single location and returns `null` when the
 * permission is missing, location services are disabled or no fix arrives in
 * time. It never blocks the caller or throws for normal unavailability.
 */
@Singleton
class AndroidLocationProvider @Inject constructor(
    @ApplicationContext private val context: Context,
) : LocationProvider {

    override suspend fun currentLocation(): PrayerLocation? {
        if (!hasLocationPermission()) return null
        val manager = context.getSystemService(LocationManager::class.java) ?: return null

        val provider = chooseProvider(manager)
        val fresh = provider?.let { selected ->
            withTimeoutOrNull(LOCATION_TIMEOUT_MILLIS) {
                requestSingleLocation(manager, selected)
            }
        }
        val location = fresh ?: lastKnownLocation(manager)
        return location?.toPrayerLocation()
    }

    private fun hasLocationPermission(): Boolean =
        ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) ==
            PackageManager.PERMISSION_GRANTED ||
            ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) ==
            PackageManager.PERMISSION_GRANTED

    @SuppressLint("MissingPermission")
    private fun lastKnownLocation(manager: LocationManager): Location? {
        val candidates = listOf(
            LocationManager.GPS_PROVIDER,
            LocationManager.NETWORK_PROVIDER,
            LocationManager.PASSIVE_PROVIDER,
        )
        return candidates.mapNotNull { provider ->
            runCatching {
                if (manager.getProviders(true).contains(provider)) {
                    manager.getLastKnownLocation(provider)
                } else {
                    null
                }
            }.getOrNull()
        }.maxByOrNull { it.time }
    }

    private fun chooseProvider(manager: LocationManager): String? {
        val candidates = listOf(LocationManager.NETWORK_PROVIDER, LocationManager.GPS_PROVIDER)
        val enabled = runCatching { manager.getProviders(true) }.getOrDefault(emptyList())
        return candidates.firstOrNull { provider ->
            enabled.contains(provider) &&
                runCatching { manager.isProviderEnabled(provider) }.getOrDefault(false)
        }
    }

    @SuppressLint("MissingPermission")
    private suspend fun requestSingleLocation(
        manager: LocationManager,
        provider: String,
    ): Location? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
        requestCurrentLocation(manager, provider)
    } else {
        requestSingleUpdate(manager, provider)
    }

    @RequiresApi(Build.VERSION_CODES.R)
    @SuppressLint("MissingPermission")
    private suspend fun requestCurrentLocation(
        manager: LocationManager,
        provider: String,
    ): Location? = suspendCancellableCoroutine { continuation ->
        val cancellationSignal = CancellationSignal()
        continuation.invokeOnCancellation { cancellationSignal.cancel() }
        try {
            manager.getCurrentLocation(
                provider,
                cancellationSignal,
                ContextCompat.getMainExecutor(context),
            ) { location ->
                if (continuation.isActive) continuation.resume(location)
            }
        } catch (_: SecurityException) {
            if (continuation.isActive) continuation.resume(null)
        } catch (_: IllegalArgumentException) {
            if (continuation.isActive) continuation.resume(null)
        }
    }

    @Suppress("DEPRECATION")
    @SuppressLint("MissingPermission")
    private suspend fun requestSingleUpdate(
        manager: LocationManager,
        provider: String,
    ): Location? = suspendCancellableCoroutine { continuation ->
        val listener = object : LocationListener {
            override fun onLocationChanged(location: Location) {
                manager.removeUpdates(this)
                if (continuation.isActive) continuation.resume(location)
            }

            override fun onStatusChanged(provider: String?, status: Int, extras: Bundle?) = Unit

            override fun onProviderEnabled(provider: String) = Unit

            override fun onProviderDisabled(provider: String) = Unit
        }
        continuation.invokeOnCancellation { manager.removeUpdates(listener) }
        try {
            manager.requestSingleUpdate(provider, listener, Looper.getMainLooper())
        } catch (_: SecurityException) {
            if (continuation.isActive) continuation.resume(null)
        } catch (_: IllegalArgumentException) {
            if (continuation.isActive) continuation.resume(null)
        }
    }

    private fun Location.toPrayerLocation(): PrayerLocation = PrayerLocation(
        latitude = this.latitude,
        longitude = this.longitude,
    )

    private companion object {
        const val LOCATION_TIMEOUT_MILLIS = 10_000L
    }
}
