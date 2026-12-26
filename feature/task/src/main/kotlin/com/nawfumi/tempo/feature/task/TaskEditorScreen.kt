package com.nawfumi.tempo.feature.task

import androidx.activity.compose.BackHandler
import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.nawfumi.tempo.core.common.result.TempoError
import com.nawfumi.tempo.core.designsystem.component.TempoButton
import com.nawfumi.tempo.core.designsystem.component.TempoButtonVariant
import com.nawfumi.tempo.core.designsystem.component.TempoCard
import com.nawfumi.tempo.core.designsystem.component.TempoDialog
import com.nawfumi.tempo.core.designsystem.component.TempoErrorState
import com.nawfumi.tempo.core.designsystem.component.TempoLoadingIndicator
import com.nawfumi.tempo.core.designsystem.theme.TempoSpacing
import com.nawfumi.tempo.core.designsystem.theme.TempoTheme
import com.nawfumi.tempo.core.model.task.TaskPriority
import com.nawfumi.tempo.core.ui.format.epochMillisToUtcLocalDate
import com.nawfumi.tempo.core.ui.format.formatHourSlot
import com.nawfumi.tempo.core.ui.format.formatMediumDate
import com.nawfumi.tempo.core.ui.format.toUtcEpochMillis
import com.nawfumi.tempo.core.ui.permission.rememberNotificationPermissionRequest
import com.nawfumi.tempo.core.ui.preview.ThemePreviews
import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalDate

private const val DEFAULT_REMINDER_OFFSET = 0
private val REMINDER_OFFSETS = listOf(0, 5, 10, 15, 30, 60)

/**
 * Task create/edit screen.
 *
 * The editor is a full-screen destination outside the top-level shell: the app
 * bar and bottom navigation are hidden while it is open, and this screen owns
 * its own header row.
 */
@Composable
fun TaskEditorScreen(
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: TaskEditorViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val resources = LocalResources.current
    val currentOnNavigateBack by rememberUpdatedState(onNavigateBack)
    val requestNotificationPermission = rememberNotificationPermissionRequest()

    LaunchedEffect(viewModel) {
        viewModel.effects.collect { effect ->
            when (effect) {
                TaskEditorUiEffect.Saved -> currentOnNavigateBack()
                TaskEditorUiEffect.RecurrenceStopped -> snackbarHostState.showSnackbar(
                    message = resources.getString(R.string.task_editor_recurrence_stopped),
                )
                is TaskEditorUiEffect.Deleted -> {
                    val result = snackbarHostState.showSnackbar(
                        message = resources.getString(R.string.task_editor_deleted),
                        actionLabel = resources.getString(R.string.task_editor_undo),
                        duration = SnackbarDuration.Long,
                    )
                    if (result == SnackbarResult.ActionPerformed) {
                        viewModel.onEvent(TaskEditorUiEvent.Restore(effect.task))
                    } else {
                        currentOnNavigateBack()
                    }
                }
                TaskEditorUiEffect.Restored -> currentOnNavigateBack()
                is TaskEditorUiEffect.ShowError -> snackbarHostState.showSnackbar(
                    message = resources.getString(effect.error.messageRes()),
                )
            }
        }
    }

    LaunchedEffect(uiState.reminderOffsetMinutes) {
        if (uiState.reminderOffsetMinutes != null) {
            requestNotificationPermission()
        }
    }

    TaskEditorContent(
        uiState = uiState,
        snackbarHostState = snackbarHostState,
        onEvent = viewModel::onEvent,
        onNavigateBack = onNavigateBack,
        modifier = modifier,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TaskEditorContent(
    uiState: TaskEditorUiState,
    snackbarHostState: SnackbarHostState,
    onEvent: (TaskEditorUiEvent) -> Unit,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var showDatePicker by remember { mutableStateOf(false) }
    var showDeleteDialog by rememberSaveable { mutableStateOf(false) }
    var showDiscardDialog by rememberSaveable { mutableStateOf(false) }
    val loadError = uiState.loadError

    val handleBack = {
        when {
            uiState.isBusy -> Unit
            uiState.hasUnsavedChanges -> showDiscardDialog = true
            else -> onNavigateBack()
        }
    }
    BackHandler {
        handleBack()
    }

    Scaffold(
        modifier = modifier,
        // The app shell already applies the system bar insets to the NavHost.
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        snackbarHost = { SnackbarHost(snackbarHostState) },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .imePadding(),
        ) {
            EditorHeader(
                isEditing = uiState.isEditing,
                enabled = !uiState.isBusy,
                onNavigateBack = handleBack,
            )

            when {
                uiState.isLoading -> {
                    TempoLoadingIndicator(
                        message = stringResource(R.string.task_editor_loading),
                        modifier = Modifier.weight(1f),
                    )
                }

                loadError != null -> {
                    TempoErrorState(
                        title = stringResource(R.string.task_editor_error_title),
                        message = stringResource(loadError.messageRes()),
                        retryLabel = stringResource(R.string.task_editor_retry),
                        onRetry = { onEvent(TaskEditorUiEvent.RetryLoad) },
                        modifier = Modifier.weight(1f),
                    )
                }

                else -> {
                    EditorForm(
                        uiState = uiState,
                        onEvent = onEvent,
                        onOpenDatePicker = { showDatePicker = true },
                        onRequestDelete = { showDeleteDialog = true },
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
    }

    if (showDatePicker) {
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = uiState.scheduledDate.toUtcEpochMillis(),
        )
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        datePickerState.selectedDateMillis?.let { millis ->
                            onEvent(TaskEditorUiEvent.DateChanged(epochMillisToUtcLocalDate(millis)))
                        }
                        showDatePicker = false
                    },
                ) {
                    Text(stringResource(R.string.task_editor_ok))
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text(stringResource(R.string.task_editor_cancel))
                }
            },
        ) {
            DatePicker(state = datePickerState)
        }
    }

    if (showDeleteDialog) {
        TempoDialog(
            title = stringResource(R.string.task_editor_delete_title),
            message = stringResource(R.string.task_editor_delete_message),
            confirmLabel = stringResource(R.string.task_editor_delete_confirm),
            onConfirm = {
                showDeleteDialog = false
                onEvent(TaskEditorUiEvent.Delete)
            },
            onDismiss = { showDeleteDialog = false },
            dismissLabel = stringResource(R.string.task_editor_cancel),
        )
    }

    if (showDiscardDialog) {
        TempoDialog(
            title = stringResource(R.string.task_editor_discard_title),
            message = stringResource(R.string.task_editor_discard_message),
            confirmLabel = stringResource(R.string.task_editor_discard_confirm),
            onConfirm = {
                showDiscardDialog = false
                onNavigateBack()
            },
            onDismiss = { showDiscardDialog = false },
            dismissLabel = stringResource(R.string.task_editor_discard_cancel),
        )
    }
}

@Composable
private fun EditorHeader(
    isEditing: Boolean,
    enabled: Boolean,
    onNavigateBack: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = TempoSpacing.sm, vertical = TempoSpacing.xs),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconButton(onClick = onNavigateBack, enabled = enabled) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = stringResource(R.string.task_editor_back),
            )
        }
        Text(
            text = stringResource(
                if (isEditing) R.string.task_editor_title_edit else R.string.task_editor_title_new,
            ),
            style = MaterialTheme.typography.titleLarge,
            modifier = Modifier.weight(1f),
        )
    }
}

@Composable
private fun EditorForm(
    uiState: TaskEditorUiState,
    onEvent: (TaskEditorUiEvent) -> Unit,
    onOpenDatePicker: () -> Unit,
    onRequestDelete: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(
                start = TempoSpacing.screenHorizontal,
                end = TempoSpacing.screenHorizontal,
                top = TempoSpacing.md,
                bottom = TempoSpacing.xl,
            ),
        verticalArrangement = Arrangement.spacedBy(TempoSpacing.lg),
    ) {
        OutlinedTextField(
            value = uiState.title,
            onValueChange = { onEvent(TaskEditorUiEvent.TitleChanged(it)) },
            modifier = Modifier.fillMaxWidth(),
            label = { Text(stringResource(R.string.task_editor_title_label)) },
            placeholder = { Text(stringResource(R.string.task_editor_title_placeholder)) },
            isError = uiState.showTitleError,
            supportingText = if (uiState.showTitleError) {
                { Text(stringResource(R.string.task_editor_error_title_required)) }
            } else {
                null
            },
            singleLine = true,
            enabled = !uiState.isBusy,
        )

        Column {
            Text(
                text = stringResource(R.string.task_editor_priority_label),
                style = MaterialTheme.typography.titleSmall,
            )
            Spacer(Modifier.height(TempoSpacing.sm))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(TempoSpacing.sm),
                verticalArrangement = Arrangement.spacedBy(TempoSpacing.xs),
            ) {
                TaskPriority.entries.forEach { priority ->
                    FilterChip(
                        selected = uiState.priority == priority,
                        onClick = { onEvent(TaskEditorUiEvent.PriorityChanged(priority)) },
                        label = { Text(priority.label()) },
                        enabled = !uiState.isBusy,
                    )
                }
            }
        }

        TempoCard(modifier = Modifier.fillMaxWidth()) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.task_editor_date_label),
                        style = MaterialTheme.typography.titleSmall,
                    )
                    Spacer(Modifier.height(TempoSpacing.xxs))
                    Text(
                        text = formatMediumDate(uiState.scheduledDate),
                        style = MaterialTheme.typography.bodyLarge,
                    )
                }
                TempoButton(
                    text = stringResource(R.string.task_editor_change_date),
                    onClick = onOpenDatePicker,
                    variant = TempoButtonVariant.Text,
                    enabled = !uiState.isBusy,
                )
            }
        }

        HourSlotSelector(
            hourSlot = uiState.hourSlot,
            hourRange = uiState.scheduleHourRange,
            isError = uiState.showHourError,
            enabled = !uiState.isBusy,
            onHourSlotChanged = { onEvent(TaskEditorUiEvent.HourSlotChanged(it)) },
        )

        ReminderSelector(
            hourSlot = uiState.hourSlot,
            reminderOffsetMinutes = uiState.reminderOffsetMinutes,
            isError = uiState.showReminderError,
            enabled = !uiState.isBusy,
            onReminderChanged = {
                onEvent(TaskEditorUiEvent.ReminderChanged(it))
            },
        )

        if (!uiState.isEditing) {
            RepeatSelector(
                repeatOption = uiState.repeatOption,
                selectedWeekdays = uiState.selectedWeekdays,
                enabled = !uiState.isBusy,
                onRepeatOptionChanged = {
                    onEvent(TaskEditorUiEvent.RepeatOptionChanged(it))
                },
                onWeekdayToggled = {
                    onEvent(TaskEditorUiEvent.WeekdayToggled(it))
                },
            )
        } else if (uiState.isRecurringOccurrence) {
            RecurringTaskCard(
                enabled = !uiState.isBusy,
                onStopRecurrence = { onEvent(TaskEditorUiEvent.StopRecurrence) },
            )
        }

        if (uiState.isBusy) {
            LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
        }

        TempoButton(
            text = stringResource(
                if (uiState.isSaving) R.string.task_editor_saving else R.string.task_editor_save,
            ),
            onClick = { onEvent(TaskEditorUiEvent.Save) },
            modifier = Modifier.fillMaxWidth(),
            enabled = !uiState.isBusy,
        )

        if (uiState.isEditing) {
            TempoButton(
                text = stringResource(R.string.task_editor_delete),
                onClick = onRequestDelete,
                modifier = Modifier.fillMaxWidth(),
                enabled = !uiState.isBusy,
                variant = TempoButtonVariant.Text,
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun HourSlotSelector(
    hourSlot: Int?,
    hourRange: IntRange,
    isError: Boolean,
    enabled: Boolean,
    onHourSlotChanged: (Int?) -> Unit,
) {
    var expanded by remember { mutableStateOf(false) }
    val anyTime = stringResource(R.string.task_editor_any_time)
    val options = remember(hourRange, hourSlot) {
        buildList {
            add(null)
            addAll(hourRange)
            // Keep an existing out-of-range slot visible so editing another
            // field does not silently change it.
            if (hourSlot != null && hourSlot !in hourRange) add(hourSlot)
        }
    }

    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { if (enabled) expanded = it },
    ) {
        OutlinedTextField(
            value = hourSlot?.let { formatHourSlot(it) } ?: anyTime,
            onValueChange = {},
            readOnly = true,
            enabled = enabled,
            label = { Text(stringResource(R.string.task_editor_hour_label)) },
            trailingIcon = {
                Icon(
                    imageVector = Icons.Filled.ArrowDropDown,
                    contentDescription = null,
                )
            },
            isError = isError,
            supportingText = if (isError) {
                {
                    Text(
                        stringResource(
                            R.string.task_editor_error_hour_range,
                            hourRange.first,
                            hourRange.last,
                        ),
                    )
                }
            } else {
                null
            },
            modifier = Modifier
                .fillMaxWidth()
                .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable, enabled = enabled),
        )
        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
        ) {
            options.forEach { option ->
                DropdownMenuItem(
                    text = { Text(option?.let { formatHourSlot(it) } ?: anyTime) },
                    onClick = {
                        onHourSlotChanged(option)
                        expanded = false
                    },
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ReminderSelector(
    hourSlot: Int?,
    reminderOffsetMinutes: Int?,
    isError: Boolean,
    enabled: Boolean,
    onReminderChanged: (Int?) -> Unit,
) {
    var expanded by remember { mutableStateOf(false) }
    val reminderEnabled = reminderOffsetMinutes != null
    val canEnable = hourSlot != null && enabled

    TempoCard(modifier = Modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.task_editor_reminder_label),
                    style = MaterialTheme.typography.titleSmall,
                )
                Spacer(Modifier.height(TempoSpacing.xxs))
                Text(
                    text = stringResource(R.string.task_editor_reminder_description),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Switch(
                checked = reminderEnabled,
                onCheckedChange = { checked ->
                    onReminderChanged(if (checked) DEFAULT_REMINDER_OFFSET else null)
                },
                enabled = canEnable,
            )
        }

        if (hourSlot == null) {
            Spacer(Modifier.height(TempoSpacing.xs))
            Text(
                text = stringResource(R.string.task_editor_reminder_needs_hour),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        } else if (reminderEnabled) {
            Spacer(Modifier.height(TempoSpacing.sm))
            ExposedDropdownMenuBox(
                expanded = expanded,
                onExpandedChange = { if (enabled) expanded = it },
            ) {
                OutlinedTextField(
                    value = reminderOffsetLabel(reminderOffsetMinutes ?: 0),
                    onValueChange = {},
                    readOnly = true,
                    enabled = enabled,
                    label = { Text(stringResource(R.string.task_editor_reminder_when)) },
                    trailingIcon = {
                        Icon(
                            imageVector = Icons.Filled.ArrowDropDown,
                            contentDescription = null,
                        )
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .menuAnchor(
                            ExposedDropdownMenuAnchorType.PrimaryNotEditable,
                            enabled = enabled,
                        ),
                )
                ExposedDropdownMenu(
                    expanded = expanded,
                    onDismissRequest = { expanded = false },
                ) {
                    REMINDER_OFFSETS.forEach { offset ->
                        DropdownMenuItem(
                            text = { Text(reminderOffsetLabel(offset)) },
                            onClick = {
                                onReminderChanged(offset)
                                expanded = false
                            },
                        )
                    }
                }
            }
        }

        if (isError) {
            Spacer(Modifier.height(TempoSpacing.xs))
            Text(
                text = stringResource(R.string.task_editor_error_reminder),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.error,
            )
        }
    }
}

@Composable
private fun reminderOffsetLabel(offsetMinutes: Int): String =
    if (offsetMinutes == 0) {
        stringResource(R.string.task_editor_reminder_at_time)
    } else {
        pluralStringResource(
            R.plurals.task_editor_reminder_minutes_before,
            offsetMinutes,
            offsetMinutes,
        )
    }

@Composable
private fun RepeatSelector(
    repeatOption: RepeatOption,
    selectedWeekdays: Set<DayOfWeek>,
    enabled: Boolean,
    onRepeatOptionChanged: (RepeatOption) -> Unit,
    onWeekdayToggled: (DayOfWeek) -> Unit,
) {
    val weekdayLetters = stringArrayResource(R.array.task_editor_weekday_letters)

    Column {
        Text(
            text = stringResource(R.string.task_editor_repeat_label),
            style = MaterialTheme.typography.titleSmall,
        )
        Spacer(Modifier.height(TempoSpacing.sm))
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(TempoSpacing.sm),
            verticalArrangement = Arrangement.spacedBy(TempoSpacing.xs),
        ) {
            RepeatOption.entries.forEach { option ->
                FilterChip(
                    selected = repeatOption == option,
                    onClick = { onRepeatOptionChanged(option) },
                    label = { Text(option.label()) },
                    enabled = enabled,
                )
            }
        }

        if (repeatOption == RepeatOption.SELECTED_DAYS) {
            Spacer(Modifier.height(TempoSpacing.sm))
            Text(
                text = stringResource(R.string.task_editor_repeat_days_label),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(TempoSpacing.xs))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(TempoSpacing.xs),
                verticalArrangement = Arrangement.spacedBy(TempoSpacing.xs),
            ) {
                DayOfWeek.entries.forEach { day ->
                    FilterChip(
                        selected = day in selectedWeekdays,
                        onClick = { onWeekdayToggled(day) },
                        label = { Text(weekdayLetters[day.ordinal]) },
                        enabled = enabled,
                    )
                }
            }
        }
    }
}

@Composable
private fun RecurringTaskCard(
    enabled: Boolean,
    onStopRecurrence: () -> Unit,
) {
    TempoCard(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = stringResource(R.string.task_editor_recurring_title),
            style = MaterialTheme.typography.titleSmall,
        )
        Spacer(Modifier.height(TempoSpacing.xxs))
        Text(
            text = stringResource(R.string.task_editor_recurring_message),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(TempoSpacing.sm))
        TempoButton(
            text = stringResource(R.string.task_editor_recurring_stop),
            onClick = onStopRecurrence,
            variant = TempoButtonVariant.Text,
            enabled = enabled,
        )
    }
}

@Composable
private fun RepeatOption.label(): String = when (this) {
    RepeatOption.NONE -> stringResource(R.string.task_editor_repeat_none)
    RepeatOption.DAILY -> stringResource(R.string.task_editor_repeat_daily)
    RepeatOption.WEEKLY -> stringResource(R.string.task_editor_repeat_weekly)
    RepeatOption.SELECTED_DAYS -> stringResource(R.string.task_editor_repeat_selected_days)
}

@Composable
private fun TaskPriority.label(): String = when (this) {
    TaskPriority.HIGH -> stringResource(R.string.task_editor_priority_high)
    TaskPriority.MEDIUM -> stringResource(R.string.task_editor_priority_medium)
    TaskPriority.LOW -> stringResource(R.string.task_editor_priority_low)
}

@StringRes
private fun TempoError.messageRes(): Int = when (this) {
    is TempoError.Validation -> R.string.task_editor_error_validation
    is TempoError.NotFound -> R.string.task_editor_error_not_found
    is TempoError.Storage -> R.string.task_editor_error_storage
}

@ThemePreviews
@Composable
private fun TaskEditorContentPreview() {
    TempoTheme {
        TaskEditorContent(
            uiState = TaskEditorUiState(
                taskId = "preview",
                title = "Plan the week",
                priority = TaskPriority.HIGH,
                scheduledDate = LocalDate(2026, 1, 5),
                hourSlot = 9,
                scheduleHourRange = 6..23,
            ),
            snackbarHostState = remember { SnackbarHostState() },
            onEvent = {},
            onNavigateBack = {},
        )
    }
}
