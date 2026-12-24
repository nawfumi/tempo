package com.nawfumi.tempo.core.model.preferences

import com.nawfumi.tempo.core.model.prayer.PrayerCalculationMethod
import com.nawfumi.tempo.core.model.prayer.PrayerTimes

/**
 * Lightweight user settings stored in DataStore.
 *
 * Schedule hours use 24-hour notation and bound the optional hour slot of a
 * task. Prayer-time settings are optional and disabled by default; when
 * enabled, the calculated times and last coordinates are cached locally.
 */
data class UserPreferences(
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val themePreset: ThemePreset = ThemePreset.TEMPO,
    val accentColor: ColorChoice = ColorChoice.DEFAULT,
    val dynamicColor: Boolean = false,
    val priorityHighColor: ColorChoice = ColorChoice.DEFAULT,
    val priorityMediumColor: ColorChoice = ColorChoice.DEFAULT,
    val priorityLowColor: ColorChoice = ColorChoice.DEFAULT,
    val autoSync: Boolean = true,
    val notificationsEnabled: Boolean = true,
    val scheduleStartHour: Int = DEFAULT_START_HOUR,
    val scheduleEndHour: Int = DEFAULT_END_HOUR,
    val prayerTimesEnabled: Boolean = false,
    val prayerCalculationMethod: PrayerCalculationMethod =
        PrayerCalculationMethod.MUSLIM_WORLD_LEAGUE,
    val prayerLatitude: Double? = null,
    val prayerLongitude: Double? = null,
    val cachedPrayerTimes: PrayerTimes? = null,
) {
    val scheduleHourRange: IntRange get() = scheduleStartHour..scheduleEndHour

    companion object {
        const val DEFAULT_START_HOUR = 6
        const val DEFAULT_END_HOUR = 23

        const val MIN_HOUR = 0
        const val MAX_HOUR = 23
    }
}
