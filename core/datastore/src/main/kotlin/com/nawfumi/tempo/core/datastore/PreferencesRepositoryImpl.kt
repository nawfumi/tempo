package com.nawfumi.tempo.core.datastore

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import com.nawfumi.tempo.core.domain.repository.PreferencesRepository
import com.nawfumi.tempo.core.model.preferences.ThemeMode
import com.nawfumi.tempo.core.model.preferences.UserPreferences
import java.io.IOException
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map

/** DataStore-backed implementation of [PreferencesRepository]. */
class PreferencesRepositoryImpl @Inject constructor(
    private val dataStore: DataStore<Preferences>,
) : PreferencesRepository {

    override val preferences: Flow<UserPreferences> = dataStore.data
        .catch { throwable ->
            if (throwable is IOException) {
                emit(emptyPreferences())
            } else {
                throw throwable
            }
        }
        .map(::toUserPreferences)

    override suspend fun setThemeMode(mode: ThemeMode) {
        dataStore.edit { preferences -> preferences[Keys.THEME_MODE] = mode.name }
    }

    override suspend fun setDynamicColor(enabled: Boolean) {
        dataStore.edit { preferences -> preferences[Keys.DYNAMIC_COLOR] = enabled }
    }

    override suspend fun setAutoSync(enabled: Boolean) {
        dataStore.edit { preferences -> preferences[Keys.AUTO_SYNC] = enabled }
    }

    override suspend fun setNotificationsEnabled(enabled: Boolean) {
        dataStore.edit { preferences -> preferences[Keys.NOTIFICATIONS_ENABLED] = enabled }
    }

    override suspend fun setScheduleRange(startHour: Int, endHour: Int) {
        dataStore.edit { preferences ->
            preferences[Keys.SCHEDULE_START_HOUR] = startHour
            preferences[Keys.SCHEDULE_END_HOUR] = endHour
        }
    }

    private fun toUserPreferences(preferences: Preferences): UserPreferences {
        val defaults = UserPreferences()
        return UserPreferences(
            themeMode = preferences[Keys.THEME_MODE]
                ?.let { stored -> ThemeMode.entries.firstOrNull { it.name == stored } }
                ?: defaults.themeMode,
            dynamicColor = preferences[Keys.DYNAMIC_COLOR] ?: defaults.dynamicColor,
            autoSync = preferences[Keys.AUTO_SYNC] ?: defaults.autoSync,
            notificationsEnabled = preferences[Keys.NOTIFICATIONS_ENABLED]
                ?: defaults.notificationsEnabled,
            scheduleStartHour = preferences[Keys.SCHEDULE_START_HOUR]
                ?: defaults.scheduleStartHour,
            scheduleEndHour = preferences[Keys.SCHEDULE_END_HOUR] ?: defaults.scheduleEndHour,
        )
    }

    private object Keys {
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val DYNAMIC_COLOR = booleanPreferencesKey("dynamic_color")
        val AUTO_SYNC = booleanPreferencesKey("auto_sync")
        val NOTIFICATIONS_ENABLED = booleanPreferencesKey("notifications_enabled")
        val SCHEDULE_START_HOUR = intPreferencesKey("schedule_start_hour")
        val SCHEDULE_END_HOUR = intPreferencesKey("schedule_end_hour")
    }
}
