package com.nawfumi.tempo

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nawfumi.tempo.core.domain.usecase.preferences.ObserveUserPreferencesUseCase
import com.nawfumi.tempo.core.model.preferences.UserPreferences
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn

/**
 * Exposes the persisted appearance preferences at the activity level so the
 * theme is applied before the navigation shell renders and survives restarts.
 */
@HiltViewModel
class AppViewModel @Inject constructor(
    observeUserPreferences: ObserveUserPreferencesUseCase,
) : ViewModel() {

    val preferences: StateFlow<UserPreferences> = observeUserPreferences()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.Eagerly,
            initialValue = UserPreferences(),
        )
}
