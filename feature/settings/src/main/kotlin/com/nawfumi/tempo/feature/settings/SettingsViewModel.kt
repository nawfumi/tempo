package com.nawfumi.tempo.feature.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nawfumi.tempo.core.common.result.TempoResult
import com.nawfumi.tempo.core.domain.usecase.app.GetAppInfoUseCase
import com.nawfumi.tempo.core.domain.usecase.preferences.ObserveUserPreferencesUseCase
import com.nawfumi.tempo.core.domain.usecase.preferences.SetAccentColorUseCase
import com.nawfumi.tempo.core.domain.usecase.preferences.SetDynamicColorUseCase
import com.nawfumi.tempo.core.domain.usecase.preferences.SetNotificationsEnabledUseCase
import com.nawfumi.tempo.core.domain.usecase.preferences.SetPrayerCalculationMethodUseCase
import com.nawfumi.tempo.core.domain.usecase.preferences.SetPrayerTimesEnabledUseCase
import com.nawfumi.tempo.core.domain.usecase.preferences.SetPriorityColorUseCase
import com.nawfumi.tempo.core.domain.usecase.preferences.SetScheduleRangeUseCase
import com.nawfumi.tempo.core.domain.usecase.preferences.SetThemeModeUseCase
import com.nawfumi.tempo.core.domain.usecase.preferences.SetThemePresetUseCase
import com.nawfumi.tempo.core.domain.usecase.prayer.GetPrayerTimesUseCase
import com.nawfumi.tempo.core.domain.usecase.prayer.RefreshPrayerLocationUseCase
import com.nawfumi.tempo.core.model.preferences.ColorChoice
import com.nawfumi.tempo.core.model.preferences.ThemeMode
import com.nawfumi.tempo.core.model.preferences.ThemePreset
import com.nawfumi.tempo.core.model.preferences.UserPreferences
import com.nawfumi.tempo.core.model.prayer.PrayerCalculationMethod
import com.nawfumi.tempo.core.model.task.TaskPriority
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/**
 * Owns settings mutations and exposes the persisted preferences plus the
 * optional, locally calculated prayer times.
 */
@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class SettingsViewModel @Inject constructor(
    observeUserPreferences: ObserveUserPreferencesUseCase,
    getAppInfo: GetAppInfoUseCase,
    private val getPrayerTimes: GetPrayerTimesUseCase,
    private val refreshPrayerLocation: RefreshPrayerLocationUseCase,
    private val setThemeMode: SetThemeModeUseCase,
    private val setThemePreset: SetThemePresetUseCase,
    private val setAccentColor: SetAccentColorUseCase,
    private val setDynamicColor: SetDynamicColorUseCase,
    private val setPriorityColor: SetPriorityColorUseCase,
    private val setScheduleRange: SetScheduleRangeUseCase,
    private val setNotificationsEnabled: SetNotificationsEnabledUseCase,
    private val setPrayerTimesEnabled: SetPrayerTimesEnabledUseCase,
    private val setPrayerCalculationMethod: SetPrayerCalculationMethodUseCase,
) : ViewModel() {

    private val refreshingLocation = MutableStateFlow(false)

    private val preferencesFlow = observeUserPreferences()

    private val prayerTimesFlow = preferencesFlow
        .distinctUntilChanged { old, new ->
            old.prayerTimesEnabled == new.prayerTimesEnabled &&
                old.prayerLatitude == new.prayerLatitude &&
                old.prayerLongitude == new.prayerLongitude &&
                old.prayerCalculationMethod == new.prayerCalculationMethod
        }
        .flatMapLatest { preferences ->
            flow {
                val times = try {
                    getPrayerTimes(preferences)
                } catch (e: CancellationException) {
                    throw e
                } catch (_: Exception) {
                    null
                }
                emit(times)
            }
        }

    private val appInfoFlow = flow {
        val info = try {
            getAppInfo()
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            null
        }
        emit(info)
    }

    val uiState: StateFlow<SettingsUiState> = combine(
        preferencesFlow,
        prayerTimesFlow,
        refreshingLocation,
        appInfoFlow,
    ) { preferences, times, refreshing, appInfo ->
        SettingsUiState(
            preferences = preferences,
            prayerTimes = times,
            appInfo = appInfo,
            isRefreshingLocation = refreshing,
            isLoading = false,
        )
    }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = SettingsUiState(),
        )

    private val _effects = Channel<SettingsUiEffect>(Channel.BUFFERED)
    val effects = _effects.receiveAsFlow()

    fun onThemeModeChanged(mode: ThemeMode) {
        persist { setThemeMode(mode) }
    }

    fun onThemePresetChanged(preset: ThemePreset) {
        persist { setThemePreset(preset) }
    }

    fun onAccentColorChanged(color: ColorChoice) {
        persist { setAccentColor(color) }
    }

    fun onDynamicColorChanged(enabled: Boolean) {
        persist { setDynamicColor(enabled) }
    }

    fun onPriorityColorChanged(priority: TaskPriority, color: ColorChoice) {
        persist { setPriorityColor(priority, color) }
    }

    fun onScheduleRangeChanged(startHour: Int, endHour: Int) {
        persist { setScheduleRange(startHour, endHour) }
    }

    fun onNotificationsEnabledChanged(enabled: Boolean) {
        persist { setNotificationsEnabled(enabled) }
    }

    fun onPrayerTimesEnabledChanged(enabled: Boolean) {
        persist { setPrayerTimesEnabled(enabled) }
    }

    fun onPrayerCalculationMethodChanged(method: PrayerCalculationMethod) {
        persist { setPrayerCalculationMethod(method) }
    }

    fun onRefreshLocation() {
        if (refreshingLocation.value) return
        viewModelScope.launch {
            refreshingLocation.value = true
            try {
                when (refreshPrayerLocation()) {
                    is TempoResult.Success -> Unit
                    is TempoResult.Failure -> {
                        _effects.send(SettingsUiEffect.LocationUnavailable)
                    }
                }
            } finally {
                refreshingLocation.value = false
            }
        }
    }

    fun onLocationPermissionDenied() {
        viewModelScope.launch { _effects.send(SettingsUiEffect.LocationPermissionDenied) }
    }

    private fun persist(action: suspend () -> TempoResult<Unit>) {
        viewModelScope.launch {
            if (action() is TempoResult.Failure) {
                _effects.send(SettingsUiEffect.SettingsSaveFailed)
            }
        }
    }

    private companion object {
        const val STOP_TIMEOUT_MILLIS = 5_000L
    }
}
