package com.nawfumi.tempo.core.domain.usecase.prayer

import com.nawfumi.tempo.core.common.time.TimeProvider
import com.nawfumi.tempo.core.domain.prayer.PrayerTimeCalculator
import com.nawfumi.tempo.core.domain.repository.PreferencesRepository
import com.nawfumi.tempo.core.model.preferences.UserPreferences
import com.nawfumi.tempo.core.model.prayer.PrayerLocation
import com.nawfumi.tempo.core.model.prayer.PrayerTimes
import javax.inject.Inject
import kotlinx.coroutines.CancellationException
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.LocalTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.offsetAt
import kotlinx.datetime.toInstant

/**
 * Returns today's prayer times when the optional feature is enabled and a
 * location has been cached.
 *
 * A cached result for the same day, method, location and UTC offset is reused,
 * so the app keeps working offline and across restarts while still updating
 * after a time-zone or daylight-saving change. Otherwise the times are computed
 * on-device and cached best-effort.
 */
class GetPrayerTimesUseCase @Inject constructor(
    private val preferencesRepository: PreferencesRepository,
    private val calculator: PrayerTimeCalculator,
    private val timeProvider: TimeProvider,
) {
    suspend operator fun invoke(
        preferences: UserPreferences,
        date: LocalDate = timeProvider.today(),
    ): PrayerTimes? {
        if (!preferences.prayerTimesEnabled) return null
        val latitude = preferences.prayerLatitude ?: return null
        val longitude = preferences.prayerLongitude ?: return null
        val location = PrayerLocation(latitude = latitude, longitude = longitude)
        val method = preferences.prayerCalculationMethod
        val timeZone = TimeZone.currentSystemDefault()
        val utcOffsetSeconds = zoneOffsetSeconds(date, timeZone)

        val cached = preferences.cachedPrayerTimes
        if (
            cached != null &&
            cached.date == date &&
            cached.method == method &&
            cached.location == location &&
            cached.utcOffsetSeconds == utcOffsetSeconds
        ) {
            return cached
        }

        val times = calculator.calculate(
            date = date,
            location = location,
            method = method,
            timeZone = timeZone,
        )
        try {
            preferencesRepository.saveCachedPrayerTimes(times)
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            // The calculation still succeeds if caching fails.
        }
        return times
    }

    private fun zoneOffsetSeconds(date: LocalDate, timeZone: TimeZone): Int {
        val noon = LocalDateTime(date, LocalTime(12, 0)).toInstant(timeZone)
        return timeZone.offsetAt(noon).totalSeconds
    }
}
