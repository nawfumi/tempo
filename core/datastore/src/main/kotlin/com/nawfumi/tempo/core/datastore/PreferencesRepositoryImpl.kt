package com.nawfumi.tempo.core.datastore

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import com.nawfumi.tempo.core.domain.repository.PreferencesRepository
import com.nawfumi.tempo.core.model.preferences.ColorChoice
import com.nawfumi.tempo.core.model.preferences.ThemeMode
import com.nawfumi.tempo.core.model.preferences.ThemePreset
import com.nawfumi.tempo.core.model.preferences.UserPreferences
import com.nawfumi.tempo.core.model.prayer.PrayerCalculationMethod
import com.nawfumi.tempo.core.model.prayer.PrayerLocation
import com.nawfumi.tempo.core.model.prayer.PrayerTimes
import com.nawfumi.tempo.core.model.task.TaskPriority
import java.io.IOException
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime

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

    override suspend fun setThemePreset(preset: ThemePreset) {
        dataStore.edit { preferences -> preferences[Keys.THEME_PRESET] = preset.name }
    }

    override suspend fun setAccentColor(color: ColorChoice) {
        dataStore.edit { preferences -> preferences[Keys.ACCENT_COLOR] = color.name }
    }

    override suspend fun setDynamicColor(enabled: Boolean) {
        dataStore.edit { preferences -> preferences[Keys.DYNAMIC_COLOR] = enabled }
    }

    override suspend fun setPriorityColor(priority: TaskPriority, color: ColorChoice) {
        val key = when (priority) {
            TaskPriority.HIGH -> Keys.PRIORITY_HIGH_COLOR
            TaskPriority.MEDIUM -> Keys.PRIORITY_MEDIUM_COLOR
            TaskPriority.LOW -> Keys.PRIORITY_LOW_COLOR
        }
        dataStore.edit { preferences -> preferences[key] = color.name }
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

    override suspend fun setPrayerTimesEnabled(enabled: Boolean) {
        dataStore.edit { preferences -> preferences[Keys.PRAYER_TIMES_ENABLED] = enabled }
    }

    override suspend fun setPrayerCalculationMethod(method: PrayerCalculationMethod) {
        dataStore.edit { preferences ->
            preferences[Keys.PRAYER_CALCULATION_METHOD] = method.name
            preferences.remove(Keys.CACHED_PRAYER_TIMES)
        }
    }

    override suspend fun setPrayerLocation(latitude: Double, longitude: Double) {
        dataStore.edit { preferences ->
            preferences[Keys.PRAYER_LATITUDE] = latitude
            preferences[Keys.PRAYER_LONGITUDE] = longitude
            preferences.remove(Keys.CACHED_PRAYER_TIMES)
        }
    }

    override suspend fun saveCachedPrayerTimes(times: PrayerTimes) {
        dataStore.edit { preferences ->
            preferences[Keys.CACHED_PRAYER_TIMES] = encodePrayerTimes(times)
        }
    }

    private fun toUserPreferences(preferences: Preferences): UserPreferences {
        val defaults = UserPreferences()
        return UserPreferences(
            themeMode = preferences[Keys.THEME_MODE].toEnum(defaults.themeMode),
            themePreset = preferences[Keys.THEME_PRESET].toEnum(defaults.themePreset),
            accentColor = preferences[Keys.ACCENT_COLOR].toEnum(defaults.accentColor),
            dynamicColor = preferences[Keys.DYNAMIC_COLOR] ?: defaults.dynamicColor,
            priorityHighColor = preferences[Keys.PRIORITY_HIGH_COLOR]
                .toEnum(defaults.priorityHighColor),
            priorityMediumColor = preferences[Keys.PRIORITY_MEDIUM_COLOR]
                .toEnum(defaults.priorityMediumColor),
            priorityLowColor = preferences[Keys.PRIORITY_LOW_COLOR]
                .toEnum(defaults.priorityLowColor),
            autoSync = preferences[Keys.AUTO_SYNC] ?: defaults.autoSync,
            notificationsEnabled = preferences[Keys.NOTIFICATIONS_ENABLED]
                ?: defaults.notificationsEnabled,
            scheduleStartHour = preferences[Keys.SCHEDULE_START_HOUR]
                ?: defaults.scheduleStartHour,
            scheduleEndHour = preferences[Keys.SCHEDULE_END_HOUR] ?: defaults.scheduleEndHour,
            prayerTimesEnabled = preferences[Keys.PRAYER_TIMES_ENABLED]
                ?: defaults.prayerTimesEnabled,
            prayerCalculationMethod = preferences[Keys.PRAYER_CALCULATION_METHOD]
                .toEnum(defaults.prayerCalculationMethod),
            prayerLatitude = preferences[Keys.PRAYER_LATITUDE],
            prayerLongitude = preferences[Keys.PRAYER_LONGITUDE],
            cachedPrayerTimes = preferences[Keys.CACHED_PRAYER_TIMES]?.let(::decodePrayerTimes),
        )
    }

    private inline fun <reified T : Enum<T>> String?.toEnum(default: T): T =
        this?.let { stored -> enumValues<T>().firstOrNull { it.name == stored } } ?: default

    private fun encodePrayerTimes(times: PrayerTimes): String = listOf(
        times.date.toString(),
        times.method.name,
        times.location.latitude.toString(),
        times.location.longitude.toString(),
        times.utcOffsetSeconds.toString(),
        times.fajr.toMinuteOfDay().toString(),
        times.sunrise.toMinuteOfDay().toString(),
        times.dhuhr.toMinuteOfDay().toString(),
        times.asr.toMinuteOfDay().toString(),
        times.maghrib.toMinuteOfDay().toString(),
        times.isha.toMinuteOfDay().toString(),
    ).joinToString(SEPARATOR)

    private fun decodePrayerTimes(raw: String): PrayerTimes? {
        val parts = raw.split(SEPARATOR)
        if (parts.size != 11) return null
        return runCatching {
            PrayerTimes(
                date = LocalDate.parse(parts[0]),
                method = enumValueOf<PrayerCalculationMethod>(parts[1]),
                location = PrayerLocation(
                    latitude = parts[2].toDouble(),
                    longitude = parts[3].toDouble(),
                ),
                utcOffsetSeconds = parts[4].toInt(),
                fajr = parts[5].toLocalTime(),
                sunrise = parts[6].toLocalTime(),
                dhuhr = parts[7].toLocalTime(),
                asr = parts[8].toLocalTime(),
                maghrib = parts[9].toLocalTime(),
                isha = parts[10].toLocalTime(),
            )
        }.getOrNull()
    }

    private fun LocalTime.toMinuteOfDay(): Int = hour * 60 + minute

    private fun String.toLocalTime(): LocalTime {
        val minutes = toInt()
        return LocalTime(hour = minutes / 60, minute = minutes % 60)
    }

    private object Keys {
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val THEME_PRESET = stringPreferencesKey("theme_preset")
        val ACCENT_COLOR = stringPreferencesKey("accent_color")
        val DYNAMIC_COLOR = booleanPreferencesKey("dynamic_color")
        val PRIORITY_HIGH_COLOR = stringPreferencesKey("priority_high_color")
        val PRIORITY_MEDIUM_COLOR = stringPreferencesKey("priority_medium_color")
        val PRIORITY_LOW_COLOR = stringPreferencesKey("priority_low_color")
        val AUTO_SYNC = booleanPreferencesKey("auto_sync")
        val NOTIFICATIONS_ENABLED = booleanPreferencesKey("notifications_enabled")
        val SCHEDULE_START_HOUR = intPreferencesKey("schedule_start_hour")
        val SCHEDULE_END_HOUR = intPreferencesKey("schedule_end_hour")
        val PRAYER_TIMES_ENABLED = booleanPreferencesKey("prayer_times_enabled")
        val PRAYER_CALCULATION_METHOD = stringPreferencesKey("prayer_calculation_method")
        val PRAYER_LATITUDE = doublePreferencesKey("prayer_latitude")
        val PRAYER_LONGITUDE = doublePreferencesKey("prayer_longitude")
        val CACHED_PRAYER_TIMES = stringPreferencesKey("cached_prayer_times")
    }

    private companion object {
        const val SEPARATOR = "|"
    }
}
