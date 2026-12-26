package com.nawfumi.tempo.feature.settings

import com.nawfumi.tempo.core.model.app.AppInfo
import com.nawfumi.tempo.core.model.preferences.UserPreferences
import com.nawfumi.tempo.core.model.prayer.PrayerTimes

/** Immutable snapshot rendered by the Settings screen. */
data class SettingsUiState(
    val preferences: UserPreferences = UserPreferences(),
    val prayerTimes: PrayerTimes? = null,
    val appInfo: AppInfo? = null,
    val isRefreshingLocation: Boolean = false,
    val isLoading: Boolean = true,
)

/** One-off messages shown by the Settings screen. */
sealed interface SettingsUiEffect {
    data object LocationUnavailable : SettingsUiEffect

    data object LocationPermissionDenied : SettingsUiEffect

    data object SettingsSaveFailed : SettingsUiEffect
}
