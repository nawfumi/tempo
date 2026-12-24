package com.nawfumi.tempo.core.domain.repository

import com.nawfumi.tempo.core.model.preferences.ColorChoice
import com.nawfumi.tempo.core.model.preferences.ThemeMode
import com.nawfumi.tempo.core.model.preferences.ThemePreset
import com.nawfumi.tempo.core.model.preferences.UserPreferences
import com.nawfumi.tempo.core.model.prayer.PrayerCalculationMethod
import com.nawfumi.tempo.core.model.prayer.PrayerTimes
import com.nawfumi.tempo.core.model.task.TaskPriority
import kotlinx.coroutines.flow.Flow

/** User settings backed by DataStore. */
interface PreferencesRepository {
    /** Current preferences, emitting again after every change. */
    val preferences: Flow<UserPreferences>

    suspend fun setThemeMode(mode: ThemeMode)

    suspend fun setThemePreset(preset: ThemePreset)

    suspend fun setAccentColor(color: ColorChoice)

    suspend fun setDynamicColor(enabled: Boolean)

    suspend fun setPriorityColor(priority: TaskPriority, color: ColorChoice)

    suspend fun setAutoSync(enabled: Boolean)

    suspend fun setNotificationsEnabled(enabled: Boolean)

    /** Sets the inclusive schedule hour range. Callers validate the values. */
    suspend fun setScheduleRange(startHour: Int, endHour: Int)

    suspend fun setPrayerTimesEnabled(enabled: Boolean)

    suspend fun setPrayerCalculationMethod(method: PrayerCalculationMethod)

    /** Stores the cached location and clears the previous calculated times. */
    suspend fun setPrayerLocation(latitude: Double, longitude: Double)

    /** Caches the latest calculated times for offline display. */
    suspend fun saveCachedPrayerTimes(times: PrayerTimes)
}
