package com.nawfumi.tempo.core.domain.repository

import com.nawfumi.tempo.core.model.preferences.ThemeMode
import com.nawfumi.tempo.core.model.preferences.UserPreferences
import kotlinx.coroutines.flow.Flow

/** User settings backed by DataStore. */
interface PreferencesRepository {
    /** Current preferences, emitting again after every change. */
    val preferences: Flow<UserPreferences>

    suspend fun setThemeMode(mode: ThemeMode)

    suspend fun setDynamicColor(enabled: Boolean)

    suspend fun setAutoSync(enabled: Boolean)

    suspend fun setNotificationsEnabled(enabled: Boolean)

    /** Sets the inclusive schedule hour range. Callers validate the values. */
    suspend fun setScheduleRange(startHour: Int, endHour: Int)
}
