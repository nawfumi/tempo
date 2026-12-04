package com.nawfumi.tempo.core.model.preferences

/**
 * Lightweight user settings stored in DataStore.
 *
 * Schedule hours use 24-hour notation and bound the optional hour slot of a
 * task.
 */
data class UserPreferences(
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val dynamicColor: Boolean = false,
    val autoSync: Boolean = true,
    val notificationsEnabled: Boolean = true,
    val scheduleStartHour: Int = DEFAULT_START_HOUR,
    val scheduleEndHour: Int = DEFAULT_END_HOUR,
) {
    val scheduleHourRange: IntRange get() = scheduleStartHour..scheduleEndHour

    companion object {
        const val DEFAULT_START_HOUR = 6
        const val DEFAULT_END_HOUR = 23

        const val MIN_HOUR = 0
        const val MAX_HOUR = 23
    }
}
