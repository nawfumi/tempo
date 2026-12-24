package com.nawfumi.tempo.core.domain.usecase.prayer

import com.nawfumi.tempo.core.common.result.TempoError
import com.nawfumi.tempo.core.common.result.TempoResult
import com.nawfumi.tempo.core.common.result.tempoCatching
import com.nawfumi.tempo.core.domain.prayer.LocationProvider
import com.nawfumi.tempo.core.domain.repository.PreferencesRepository
import com.nawfumi.tempo.core.model.prayer.PrayerLocation
import javax.inject.Inject
import kotlinx.coroutines.CancellationException

/**
 * Fetches an approximate device location and caches it for prayer-time
 * calculation. Permission checks belong to the platform/UI layer.
 */
class RefreshPrayerLocationUseCase @Inject constructor(
    private val locationProvider: LocationProvider,
    private val preferencesRepository: PreferencesRepository,
) {
    suspend operator fun invoke(): TempoResult<PrayerLocation> {
        val location = try {
            locationProvider.currentLocation()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            return TempoResult.Failure(
                TempoError.Storage(e.message ?: LOCATION_UNAVAILABLE, e),
            )
        }
        if (location == null) {
            return TempoResult.Failure(TempoError.Storage(LOCATION_UNAVAILABLE))
        }
        return tempoCatching {
            preferencesRepository.setPrayerLocation(
                latitude = location.latitude,
                longitude = location.longitude,
            )
            location
        }
    }

    private companion object {
        const val LOCATION_UNAVAILABLE = "Location unavailable"
    }
}
