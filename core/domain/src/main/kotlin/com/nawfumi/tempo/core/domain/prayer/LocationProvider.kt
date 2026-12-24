package com.nawfumi.tempo.core.domain.prayer

import com.nawfumi.tempo.core.model.prayer.PrayerLocation

/**
 * Supplies an approximate device location for optional prayer-time
 * calculation. Platforms own permission checks and must return `null` when
 * location is unavailable or not permitted.
 */
interface LocationProvider {
    suspend fun currentLocation(): PrayerLocation?
}
