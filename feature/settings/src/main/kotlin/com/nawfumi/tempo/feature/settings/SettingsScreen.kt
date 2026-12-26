package com.nawfumi.tempo.feature.settings

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.nawfumi.tempo.core.designsystem.component.TempoCard
import com.nawfumi.tempo.core.designsystem.component.TempoSectionHeader
import com.nawfumi.tempo.core.designsystem.theme.TempoPaletteColor
import com.nawfumi.tempo.core.designsystem.theme.TempoSpacing
import com.nawfumi.tempo.core.designsystem.theme.tempoPalettePreviewColor
import com.nawfumi.tempo.core.model.app.AppInfo
import com.nawfumi.tempo.core.model.preferences.ColorChoice
import com.nawfumi.tempo.core.model.preferences.ThemeMode
import com.nawfumi.tempo.core.model.preferences.ThemePreset
import com.nawfumi.tempo.core.model.preferences.UserPreferences
import com.nawfumi.tempo.core.model.prayer.PrayerCalculationMethod
import com.nawfumi.tempo.core.model.prayer.PrayerName
import com.nawfumi.tempo.core.model.prayer.PrayerTimes
import com.nawfumi.tempo.core.model.prayer.timeFor
import com.nawfumi.tempo.core.model.task.TaskPriority
import com.nawfumi.tempo.core.ui.format.formatHourSlot
import com.nawfumi.tempo.core.ui.format.formatTimeOfDay
import com.nawfumi.tempo.core.ui.permission.rememberNotificationPermissionRequest
import kotlinx.coroutines.launch
import kotlinx.datetime.LocalTime

/** Settings screen covering appearance, schedule, notifications and prayer times. */
@Composable
fun SettingsScreen(
    modifier: Modifier = Modifier,
    viewModel: SettingsViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current
    val locationUnavailableMessage = stringResource(R.string.settings_prayer_location_unavailable)
    val locationPermissionDeniedMessage = stringResource(
        R.string.settings_prayer_location_permission_denied,
    )
    val saveFailedMessage = stringResource(R.string.settings_save_failed)
    val currentMessages = rememberUpdatedState(
        SnackbarMessages(
            locationUnavailable = locationUnavailableMessage,
            locationPermissionDenied = locationPermissionDeniedMessage,
            saveFailed = saveFailedMessage,
        ),
    )

    LaunchedEffect(Unit) {
        viewModel.effects.collect { effect ->
            launch {
                val messages = currentMessages.value
                val message = when (effect) {
                    SettingsUiEffect.LocationUnavailable -> messages.locationUnavailable
                    SettingsUiEffect.LocationPermissionDenied -> messages.locationPermissionDenied
                    SettingsUiEffect.SettingsSaveFailed -> messages.saveFailed
                }
                snackbarHostState.showSnackbar(message)
            }
        }
    }

    val requestNotificationPermission = rememberNotificationPermissionRequest()
    val locationLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { granted ->
        if (granted) {
            viewModel.onRefreshLocation()
        } else {
            viewModel.onLocationPermissionDenied()
        }
    }
    val requestLocation = {
        val granted = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_COARSE_LOCATION,
        ) == PackageManager.PERMISSION_GRANTED
        if (granted) {
            viewModel.onRefreshLocation()
        } else {
            locationLauncher.launch(Manifest.permission.ACCESS_COARSE_LOCATION)
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        SettingsContent(
            state = state,
            onThemeModeChanged = viewModel::onThemeModeChanged,
            onThemePresetChanged = viewModel::onThemePresetChanged,
            onDynamicColorChanged = viewModel::onDynamicColorChanged,
            onAccentColorChanged = viewModel::onAccentColorChanged,
            onPriorityColorChanged = viewModel::onPriorityColorChanged,
            onScheduleRangeChanged = viewModel::onScheduleRangeChanged,
            onNotificationsChanged = { enabled ->
                if (enabled) requestNotificationPermission()
                viewModel.onNotificationsEnabledChanged(enabled)
            },
            onPrayerTimesChanged = viewModel::onPrayerTimesEnabledChanged,
            onPrayerMethodChanged = viewModel::onPrayerCalculationMethodChanged,
            onRefreshLocation = { requestLocation() },
        )
        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(TempoSpacing.md),
        )
    }
}

@Composable
private fun SettingsContent(
    state: SettingsUiState,
    onThemeModeChanged: (ThemeMode) -> Unit,
    onThemePresetChanged: (ThemePreset) -> Unit,
    onDynamicColorChanged: (Boolean) -> Unit,
    onAccentColorChanged: (ColorChoice) -> Unit,
    onPriorityColorChanged: (TaskPriority, ColorChoice) -> Unit,
    onScheduleRangeChanged: (Int, Int) -> Unit,
    onNotificationsChanged: (Boolean) -> Unit,
    onPrayerTimesChanged: (Boolean) -> Unit,
    onPrayerMethodChanged: (PrayerCalculationMethod) -> Unit,
    onRefreshLocation: () -> Unit,
) {
    if (state.isLoading) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center,
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                CircularProgressIndicator()
                Spacer(modifier = Modifier.height(TempoSpacing.sm))
                Text(
                    text = stringResource(R.string.settings_loading),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        return
    }

    val preferences = state.preferences
    val darkTheme = when (preferences.themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = TempoSpacing.md, vertical = TempoSpacing.md),
        verticalArrangement = Arrangement.spacedBy(TempoSpacing.md),
    ) {
        AppearanceSection(
            preferences = preferences,
            darkTheme = darkTheme,
            onThemeModeChanged = onThemeModeChanged,
            onThemePresetChanged = onThemePresetChanged,
            onDynamicColorChanged = onDynamicColorChanged,
            onAccentColorChanged = onAccentColorChanged,
            onPriorityColorChanged = onPriorityColorChanged,
        )
        ScheduleSection(
            preferences = preferences,
            onScheduleRangeChanged = onScheduleRangeChanged,
        )
        NotificationsSection(
            enabled = preferences.notificationsEnabled,
            onEnabledChanged = onNotificationsChanged,
        )
        PrayerSection(
            preferences = preferences,
            prayerTimes = state.prayerTimes,
            isRefreshingLocation = state.isRefreshingLocation,
            onPrayerTimesChanged = onPrayerTimesChanged,
            onPrayerMethodChanged = onPrayerMethodChanged,
            onRefreshLocation = onRefreshLocation,
        )
        AboutSection(appInfo = state.appInfo)
    }
}

@Composable
private fun AboutSection(appInfo: AppInfo?) {
    SettingsCard(title = stringResource(R.string.settings_section_about)) {
        Text(
            text = stringResource(R.string.settings_about_app_name),
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
        )
        if (appInfo != null) {
            Text(
                text = stringResource(
                    R.string.settings_about_version,
                    appInfo.versionName,
                    appInfo.versionCode,
                ),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
        }
        Text(
            text = stringResource(R.string.settings_about_description),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            text = stringResource(R.string.settings_about_privacy),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun AppearanceSection(
    preferences: UserPreferences,
    darkTheme: Boolean,
    onThemeModeChanged: (ThemeMode) -> Unit,
    onThemePresetChanged: (ThemePreset) -> Unit,
    onDynamicColorChanged: (Boolean) -> Unit,
    onAccentColorChanged: (ColorChoice) -> Unit,
    onPriorityColorChanged: (TaskPriority, ColorChoice) -> Unit,
) {
    val dynamicColorActive =
        preferences.dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
    SettingsCard(
        title = stringResource(R.string.settings_section_appearance),
    ) {
        SettingsLabel(stringResource(R.string.settings_theme_mode))
        ChoiceRow(
            options = ThemeMode.entries,
            selected = preferences.themeMode,
            label = { mode ->
                when (mode) {
                    ThemeMode.SYSTEM -> stringResource(R.string.settings_theme_system)
                    ThemeMode.LIGHT -> stringResource(R.string.settings_theme_light)
                    ThemeMode.DARK -> stringResource(R.string.settings_theme_dark)
                }
            },
            onSelect = onThemeModeChanged,
        )

        SettingsLabel(stringResource(R.string.settings_theme_preset))
        ChoiceRow(
            options = ThemePreset.entries,
            selected = preferences.themePreset,
            enabled = !dynamicColorActive,
            label = { preset ->
                when (preset) {
                    ThemePreset.TEMPO -> stringResource(R.string.settings_preset_tempo)
                    ThemePreset.OCEAN -> stringResource(R.string.settings_preset_ocean)
                    ThemePreset.FOREST -> stringResource(R.string.settings_preset_forest)
                    ThemePreset.SUNSET -> stringResource(R.string.settings_preset_sunset)
                    ThemePreset.VIOLET -> stringResource(R.string.settings_preset_violet)
                }
            },
            onSelect = onThemePresetChanged,
        )

        SwitchRow(
            title = stringResource(R.string.settings_dynamic_color),
            description = stringResource(R.string.settings_dynamic_color_description),
            checked = preferences.dynamicColor,
            onCheckedChange = onDynamicColorChanged,
        )
        if (dynamicColorActive) {
            Text(
                text = stringResource(R.string.settings_dynamic_color_overrides),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        SettingsLabel(stringResource(R.string.settings_accent_color))
        ColorChoiceRow(
            selected = preferences.accentColor,
            darkTheme = darkTheme,
            enabled = !dynamicColorActive,
            onSelect = onAccentColorChanged,
        )

        SettingsLabel(stringResource(R.string.settings_priority_colors))
        Text(
            text = stringResource(R.string.settings_priority_colors_description),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        PriorityColorRow(
            label = stringResource(R.string.settings_priority_high),
            selected = preferences.priorityHighColor,
            darkTheme = darkTheme,
            onSelect = { onPriorityColorChanged(TaskPriority.HIGH, it) },
        )
        PriorityColorRow(
            label = stringResource(R.string.settings_priority_medium),
            selected = preferences.priorityMediumColor,
            darkTheme = darkTheme,
            onSelect = { onPriorityColorChanged(TaskPriority.MEDIUM, it) },
        )
        PriorityColorRow(
            label = stringResource(R.string.settings_priority_low),
            selected = preferences.priorityLowColor,
            darkTheme = darkTheme,
            onSelect = { onPriorityColorChanged(TaskPriority.LOW, it) },
        )
    }
}

@Composable
private fun ScheduleSection(
    preferences: UserPreferences,
    onScheduleRangeChanged: (Int, Int) -> Unit,
) {
    SettingsCard(title = stringResource(R.string.settings_section_schedule)) {
        Text(
            text = stringResource(R.string.settings_schedule_subtitle),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        val start = preferences.scheduleStartHour
        val end = preferences.scheduleEndHour
        val hours = (UserPreferences.MIN_HOUR..UserPreferences.MAX_HOUR).toList()
        HourDropdown(
            label = stringResource(R.string.settings_schedule_start),
            selectedHour = start,
            options = hours.filter { it <= end },
            onSelect = { onScheduleRangeChanged(it, end) },
        )
        HourDropdown(
            label = stringResource(R.string.settings_schedule_end),
            selectedHour = end,
            options = hours.filter { it >= start },
            onSelect = { onScheduleRangeChanged(start, it) },
        )
    }
}

@Composable
private fun NotificationsSection(
    enabled: Boolean,
    onEnabledChanged: (Boolean) -> Unit,
) {
    SettingsCard(title = stringResource(R.string.settings_section_notifications)) {
        SwitchRow(
            title = stringResource(R.string.settings_notifications_toggle),
            description = stringResource(R.string.settings_notifications_description),
            checked = enabled,
            onCheckedChange = onEnabledChanged,
        )
    }
}

@Composable
private fun PrayerSection(
    preferences: UserPreferences,
    prayerTimes: PrayerTimes?,
    isRefreshingLocation: Boolean,
    onPrayerTimesChanged: (Boolean) -> Unit,
    onPrayerMethodChanged: (PrayerCalculationMethod) -> Unit,
    onRefreshLocation: () -> Unit,
) {
    SettingsCard(title = stringResource(R.string.settings_section_prayer_times)) {
        SwitchRow(
            title = stringResource(R.string.settings_prayer_times_toggle),
            description = stringResource(R.string.settings_prayer_times_description),
            checked = preferences.prayerTimesEnabled,
            onCheckedChange = onPrayerTimesChanged,
        )

        if (!preferences.prayerTimesEnabled) return@SettingsCard

        Text(
            text = stringResource(R.string.settings_prayer_location_explanation),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        val hasLocation =
            preferences.prayerLatitude != null && preferences.prayerLongitude != null
        if (!hasLocation) {
            Text(
                text = stringResource(R.string.settings_prayer_location_missing),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.error,
            )
        }

        OutlinedButton(
            onClick = onRefreshLocation,
            enabled = !isRefreshingLocation,
        ) {
            Text(
                text = if (isRefreshingLocation) {
                    stringResource(R.string.settings_loading)
                } else if (hasLocation) {
                    stringResource(R.string.settings_prayer_location_refresh)
                } else {
                    stringResource(R.string.settings_prayer_location_action)
                },
            )
        }

        ChoiceDropdown(
            label = stringResource(R.string.settings_prayer_method),
            selected = preferences.prayerCalculationMethod,
            options = PrayerCalculationMethod.entries,
            optionLabel = { method ->
                when (method) {
                    PrayerCalculationMethod.MUSLIM_WORLD_LEAGUE ->
                        stringResource(R.string.settings_method_mwl)

                    PrayerCalculationMethod.ISNA -> stringResource(R.string.settings_method_isna)
                    PrayerCalculationMethod.EGYPTIAN ->
                        stringResource(R.string.settings_method_egyptian)

                    PrayerCalculationMethod.KARACHI ->
                        stringResource(R.string.settings_method_karachi)

                    PrayerCalculationMethod.MAKKAH -> stringResource(R.string.settings_method_makkah)
                    PrayerCalculationMethod.DUBAI -> stringResource(R.string.settings_method_dubai)
                    PrayerCalculationMethod.SINGAPORE ->
                        stringResource(R.string.settings_method_singapore)

                    PrayerCalculationMethod.TURKEY -> stringResource(R.string.settings_method_turkey)
                }
            },
            onSelect = onPrayerMethodChanged,
        )

        if (prayerTimes != null) {
            SettingsLabel(stringResource(R.string.settings_prayer_times_today))
            PrayerName.entries.forEach { name ->
                PrayerTimeRow(name = name, time = prayerTimes.timeFor(name))
            }
            Text(
                text = stringResource(R.string.settings_prayer_offline_note),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        } else if (hasLocation) {
            Text(
                text = stringResource(R.string.settings_prayer_no_times),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun PrayerTimeRow(name: PrayerName, time: LocalTime) {
    val label = when (name) {
        PrayerName.FAJR -> stringResource(R.string.settings_prayer_fajr)
        PrayerName.SUNRISE -> stringResource(R.string.settings_prayer_sunrise)
        PrayerName.DHUHR -> stringResource(R.string.settings_prayer_dhuhr)
        PrayerName.ASR -> stringResource(R.string.settings_prayer_asr)
        PrayerName.MAGHRIB -> stringResource(R.string.settings_prayer_maghrib)
        PrayerName.ISHA -> stringResource(R.string.settings_prayer_isha)
    }
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
        )
        Text(
            text = formatTimeOfDay(time.hour, time.minute),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun SettingsCard(
    title: String,
    content: @Composable () -> Unit,
) {
    TempoCard(modifier = Modifier.fillMaxWidth()) {
        TempoSectionHeader(title = title)
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(TempoSpacing.sm),
        ) {
            content()
        }
    }
}

@Composable
private fun SettingsLabel(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleSmall,
        color = MaterialTheme.colorScheme.onSurface,
    )
}

@Composable
private fun SwitchRow(
    title: String,
    description: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(role = Role.Switch) { onCheckedChange(!checked) }
            .padding(vertical = TempoSpacing.xs),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
        )
    }
}

@Composable
private fun <T> ChoiceRow(
    options: List<T>,
    selected: T,
    enabled: Boolean = true,
    label: @Composable (T) -> String,
    onSelect: (T) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(TempoSpacing.xs),
    ) {
        options.forEach { option ->
            FilterChip(
                selected = option == selected,
                onClick = { onSelect(option) },
                enabled = enabled,
                label = { Text(text = label(option)) },
            )
        }
    }
}

@Composable
private fun ColorChoiceRow(
    selected: ColorChoice,
    darkTheme: Boolean,
    enabled: Boolean = true,
    onSelect: (ColorChoice) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(TempoSpacing.sm),
    ) {
        ColorChoice.entries.forEach { color ->
            ColorSwatch(
                color = color,
                selected = color == selected,
                darkTheme = darkTheme,
                enabled = enabled,
                onClick = { onSelect(color) },
            )
        }
    }
}

@Composable
private fun PriorityColorRow(
    label: String,
    selected: ColorChoice,
    darkTheme: Boolean,
    onSelect: (ColorChoice) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(TempoSpacing.xs)) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface,
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(TempoSpacing.sm),
        ) {
            ColorChoice.entries.forEach { color ->
                ColorSwatch(
                    color = color,
                    selected = color == selected,
                    darkTheme = darkTheme,
                    onClick = { onSelect(color) },
                )
            }
        }
    }
}

@Composable
private fun ColorSwatch(
    color: ColorChoice,
    selected: Boolean,
    darkTheme: Boolean,
    enabled: Boolean = true,
    onClick: () -> Unit,
) {
    val label = when (color) {
        ColorChoice.DEFAULT -> stringResource(R.string.settings_color_default)
        ColorChoice.GREEN -> stringResource(R.string.settings_color_green)
        ColorChoice.BLUE -> stringResource(R.string.settings_color_blue)
        ColorChoice.PURPLE -> stringResource(R.string.settings_color_purple)
        ColorChoice.ORANGE -> stringResource(R.string.settings_color_orange)
        ColorChoice.RED -> stringResource(R.string.settings_color_red)
        ColorChoice.TEAL -> stringResource(R.string.settings_color_teal)
        ColorChoice.PINK -> stringResource(R.string.settings_color_pink)
    }
    val swatchColor = if (color == ColorChoice.DEFAULT) {
        MaterialTheme.colorScheme.surfaceVariant
    } else {
        tempoPalettePreviewColor(color.toDesign(), darkTheme)
    }
    val borderColor = if (selected) {
        MaterialTheme.colorScheme.primary
    } else {
        MaterialTheme.colorScheme.outlineVariant
    }
    Box(
        modifier = Modifier
            .size(48.dp)
            .clip(CircleShape)
            .clickable(
                enabled = enabled,
                role = Role.RadioButton,
                onClick = onClick,
            )
            .semantics {
                contentDescription = label
                this.selected = selected
            },
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .alpha(if (enabled) 1f else DISABLED_ALPHA)
                .clip(CircleShape)
                .background(swatchColor)
                .border(
                    width = if (selected) 3.dp else 1.dp,
                    color = borderColor,
                    shape = CircleShape,
                ),
            contentAlignment = Alignment.Center,
        ) {
            if (selected) {
                val checkTint = if (swatchColor.luminance() > 0.5f) {
                    Color.Black
                } else {
                    Color.White
                }
                Icon(
                    imageVector = Icons.Filled.Check,
                    contentDescription = null,
                    tint = checkTint,
                    modifier = Modifier.size(20.dp),
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun HourDropdown(
    label: String,
    selectedHour: Int,
    options: List<Int>,
    onSelect: (Int) -> Unit,
) {
    var expanded by remember { mutableStateOf(false) }
    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = it },
    ) {
        OutlinedTextField(
            value = formatHourSlot(selectedHour),
            onValueChange = {},
            readOnly = true,
            label = { Text(text = label) },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
            modifier = Modifier
                .fillMaxWidth()
                .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable),
        )
        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
        ) {
            options.forEach { hour ->
                DropdownMenuItem(
                    text = { Text(text = formatHourSlot(hour)) },
                    onClick = {
                        onSelect(hour)
                        expanded = false
                    },
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun <T> ChoiceDropdown(
    label: String,
    selected: T,
    options: List<T>,
    optionLabel: @Composable (T) -> String,
    onSelect: (T) -> Unit,
) {
    var expanded by remember { mutableStateOf(false) }
    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = it },
    ) {
        OutlinedTextField(
            value = optionLabel(selected),
            onValueChange = {},
            readOnly = true,
            label = { Text(text = label) },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
            modifier = Modifier
                .fillMaxWidth()
                .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable),
        )
        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
        ) {
            options.forEach { option ->
                DropdownMenuItem(
                    text = { Text(text = optionLabel(option)) },
                    onClick = {
                        onSelect(option)
                        expanded = false
                    },
                )
            }
        }
    }
}

private const val DISABLED_ALPHA = 0.38f

private data class SnackbarMessages(
    val locationUnavailable: String,
    val locationPermissionDenied: String,
    val saveFailed: String,
)

private fun ColorChoice.toDesign(): TempoPaletteColor = when (this) {
    ColorChoice.DEFAULT -> TempoPaletteColor.DEFAULT
    ColorChoice.GREEN -> TempoPaletteColor.GREEN
    ColorChoice.BLUE -> TempoPaletteColor.BLUE
    ColorChoice.PURPLE -> TempoPaletteColor.PURPLE
    ColorChoice.ORANGE -> TempoPaletteColor.ORANGE
    ColorChoice.RED -> TempoPaletteColor.RED
    ColorChoice.TEAL -> TempoPaletteColor.TEAL
    ColorChoice.PINK -> TempoPaletteColor.PINK
}
