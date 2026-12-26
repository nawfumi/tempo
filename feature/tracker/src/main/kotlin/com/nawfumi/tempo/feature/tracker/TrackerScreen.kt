package com.nawfumi.tempo.feature.tracker

import android.text.format.DateFormat
import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.nawfumi.tempo.core.common.result.TempoError
import com.nawfumi.tempo.core.designsystem.component.TempoDialog
import com.nawfumi.tempo.core.designsystem.component.TempoEmptyState
import com.nawfumi.tempo.core.designsystem.component.TempoErrorState
import com.nawfumi.tempo.core.designsystem.component.TempoLoadingIndicator
import com.nawfumi.tempo.core.designsystem.theme.TempoSpacing
import com.nawfumi.tempo.core.designsystem.theme.TempoTheme
import com.nawfumi.tempo.core.model.habit.Habit
import com.nawfumi.tempo.core.model.habit.HabitStatus
import com.nawfumi.tempo.core.ui.format.formatMonthYear
import com.nawfumi.tempo.core.ui.permission.rememberNotificationPermissionRequest
import com.nawfumi.tempo.core.ui.preview.ThemePreviews
import com.nawfumi.tempo.feature.tracker.components.TrackerGrid
import kotlinx.coroutines.launch
import kotlinx.datetime.Instant
import kotlinx.datetime.LocalDate

private const val DEFAULT_REMINDER_HOUR = 9

/**
 * Monthly habit tracker.
 *
 * The screen renders the selected month as a scrollable grid and forwards
 * intents to [TrackerViewModel]. Habit management and status changes are
 * persisted by the use cases; the observed database flows push the new state
 * back into the grid.
 */
@Composable
fun TrackerScreen(
    modifier: Modifier = Modifier,
    viewModel: TrackerViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val resources = LocalResources.current
    val requestNotificationPermission = rememberNotificationPermissionRequest()

    var showAddDialog by rememberSaveable { mutableStateOf(false) }
    var habitToRenameId by rememberSaveable { mutableStateOf<String?>(null) }
    var habitToDeleteId by rememberSaveable { mutableStateOf<String?>(null) }
    var habitToRemindId by rememberSaveable { mutableStateOf<String?>(null) }

    // Resolve the ids against the current list so rotation restores the dialog
    // without holding a non-saveable Habit instance.
    val habitToRename = habitToRenameId?.let { id ->
        uiState.habits.firstOrNull { it.id == id }
    }
    val habitToDelete = habitToDeleteId?.let { id ->
        uiState.habits.firstOrNull { it.id == id }
    }
    val habitToRemind = habitToRemindId?.let { id ->
        uiState.habits.firstOrNull { it.id == id }
    }

    val addedMessage = stringResource(R.string.tracker_habit_added)
    val renamedMessage = stringResource(R.string.tracker_habit_renamed)
    val deletedMessage = stringResource(R.string.tracker_habit_deleted)
    val restoredMessage = stringResource(R.string.tracker_habit_restored)
    val undoLabel = stringResource(R.string.tracker_undo)
    val reminderMessage = stringResource(R.string.tracker_reminder_updated)

    LaunchedEffect(viewModel) {
        viewModel.effects.collect { effect ->
            // Show each snackbar in a child coroutine so one message never
            // blocks the next effect from being handled.
            launch {
                when (effect) {
                    is TrackerUiEffect.ShowError -> snackbarHostState.showSnackbar(
                        message = resources.getString(effect.error.messageRes()),
                    )

                    TrackerUiEffect.HabitAdded -> snackbarHostState.showSnackbar(addedMessage)
                    TrackerUiEffect.HabitRenamed -> snackbarHostState.showSnackbar(renamedMessage)
                    is TrackerUiEffect.HabitDeleted -> {
                        val result = snackbarHostState.showSnackbar(
                            message = deletedMessage,
                            actionLabel = undoLabel,
                            duration = SnackbarDuration.Long,
                        )
                        if (result == SnackbarResult.ActionPerformed) {
                            viewModel.onEvent(TrackerUiEvent.RestoreHabit(effect.habit))
                        }
                    }
                    TrackerUiEffect.HabitRestored ->
                        snackbarHostState.showSnackbar(restoredMessage)
                    TrackerUiEffect.HabitReminderUpdated ->
                        snackbarHostState.showSnackbar(reminderMessage)
                }
            }
        }
    }

    TrackerContent(
        uiState = uiState,
        snackbarHostState = snackbarHostState,
        onEvent = viewModel::onEvent,
        onAddHabit = { showAddDialog = true },
        onRenameHabit = { habitToRenameId = it.id },
        onDeleteHabit = { habitToDeleteId = it.id },
        onEditReminder = { habitToRemindId = it.id },
        modifier = modifier,
    )

    if (showAddDialog) {
        HabitNameDialog(
            title = stringResource(R.string.tracker_add_dialog_title),
            initialName = "",
            confirmLabel = stringResource(R.string.tracker_save),
            onConfirm = { name ->
                viewModel.onEvent(TrackerUiEvent.AddHabit(name))
                showAddDialog = false
            },
            onDismiss = { showAddDialog = false },
        )
    }

    habitToRename?.let { habit ->
        HabitNameDialog(
            title = stringResource(R.string.tracker_rename_dialog_title),
            initialName = habit.name,
            confirmLabel = stringResource(R.string.tracker_save),
            onConfirm = { name ->
                viewModel.onEvent(TrackerUiEvent.RenameHabit(habit, name))
                habitToRenameId = null
            },
            onDismiss = { habitToRenameId = null },
        )
    }

    habitToDelete?.let { habit ->
        TempoDialog(
            title = stringResource(R.string.tracker_delete_title),
            message = stringResource(R.string.tracker_delete_message, habit.name),
            confirmLabel = stringResource(R.string.tracker_delete),
            onConfirm = {
                viewModel.onEvent(TrackerUiEvent.DeleteHabit(habit))
                habitToDeleteId = null
            },
            onDismiss = { habitToDeleteId = null },
            dismissLabel = stringResource(R.string.tracker_cancel),
        )
    }

    habitToRemind?.let { habit ->
        HabitReminderDialog(
            habit = habit,
            onConfirm = { hour, minute ->
                viewModel.onEvent(TrackerUiEvent.SetReminder(habit, hour, minute))
                // Ask only after the user opts into a reminder, not at launch.
                requestNotificationPermission()
                habitToRemindId = null
            },
            onRemove = {
                viewModel.onEvent(TrackerUiEvent.SetReminder(habit, hour = null))
                habitToRemindId = null
            },
            onDismiss = { habitToRemindId = null },
        )
    }
}

@Composable
private fun TrackerContent(
    uiState: TrackerUiState,
    snackbarHostState: SnackbarHostState,
    onEvent: (TrackerUiEvent) -> Unit,
    onAddHabit: () -> Unit,
    onRenameHabit: (Habit) -> Unit,
    onDeleteHabit: (Habit) -> Unit,
    onEditReminder: (Habit) -> Unit,
    modifier: Modifier = Modifier,
) {
    val error = uiState.error

    Scaffold(
        modifier = modifier,
        // The app shell already applies the system bar insets to the NavHost.
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        snackbarHost = { SnackbarHost(snackbarHostState) },
        floatingActionButton = {
            FloatingActionButton(onClick = onAddHabit) {
                Icon(
                    imageVector = Icons.Filled.Add,
                    contentDescription = stringResource(R.string.tracker_add_habit),
                )
            }
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            MonthNavigation(
                month = uiState.month,
                canGoNext = uiState.month < uiState.currentMonth,
                onPrevious = { onEvent(TrackerUiEvent.PreviousMonth) },
                onNext = { onEvent(TrackerUiEvent.NextMonth) },
            )

            Box(modifier = Modifier.weight(1f)) {
                when {
                    uiState.isLoading && !uiState.hasContent -> {
                        TempoLoadingIndicator(
                            message = stringResource(R.string.tracker_loading),
                        )
                    }

                    error != null && !uiState.hasContent -> {
                        TempoErrorState(
                            title = stringResource(R.string.tracker_error_title),
                            message = stringResource(error.messageRes()),
                            retryLabel = stringResource(R.string.tracker_retry),
                            onRetry = { onEvent(TrackerUiEvent.Retry) },
                        )
                    }

                    !uiState.hasContent -> {
                        TempoEmptyState(
                            icon = Icons.AutoMirrored.Filled.List,
                            title = stringResource(R.string.tracker_empty_title),
                            message = stringResource(R.string.tracker_empty_message),
                            actionLabel = stringResource(R.string.tracker_empty_action),
                            onAction = onAddHabit,
                        )
                    }

                    else -> {
                        TrackerGrid(
                            month = uiState.month,
                            today = uiState.today,
                            habits = uiState.habits,
                            logsByHabit = uiState.logsByHabit,
                            onCycleStatus = { habit, date ->
                                onEvent(TrackerUiEvent.CycleStatus(habit, date))
                            },
                            onRenameHabit = onRenameHabit,
                            onDeleteHabit = onDeleteHabit,
                            onEditReminder = onEditReminder,
                            modifier = Modifier.fillMaxSize(),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MonthNavigation(
    month: TrackerMonth,
    canGoNext: Boolean,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = TempoSpacing.sm, vertical = TempoSpacing.xs),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconButton(onClick = onPrevious) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                contentDescription = stringResource(R.string.tracker_previous_month),
            )
        }
        Text(
            text = formatMonthYear(month.year, month.month),
            style = MaterialTheme.typography.titleLarge,
            textAlign = TextAlign.Center,
            modifier = Modifier.weight(1f),
        )
        IconButton(onClick = onNext, enabled = canGoNext) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = stringResource(R.string.tracker_next_month),
            )
        }
    }
}

@Composable
private fun HabitNameDialog(
    title: String,
    initialName: String,
    confirmLabel: String,
    onConfirm: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    var name by rememberSaveable(initialName) { mutableStateOf(initialName) }
    val trimmedName = name.trim()

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(text = title) },
        text = {
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                modifier = Modifier.fillMaxWidth(),
                label = { Text(stringResource(R.string.tracker_habit_name_label)) },
                placeholder = { Text(stringResource(R.string.tracker_habit_name_placeholder)) },
                singleLine = true,
            )
        },
        confirmButton = {
            TextButton(
                onClick = { onConfirm(trimmedName) },
                enabled = trimmedName.isNotEmpty(),
            ) {
                Text(text = confirmLabel)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(text = stringResource(R.string.tracker_cancel))
            }
        },
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun HabitReminderDialog(
    habit: Habit,
    onConfirm: (hour: Int, minute: Int) -> Unit,
    onRemove: () -> Unit,
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    val timeState = rememberTimePickerState(
        initialHour = habit.reminderHour ?: DEFAULT_REMINDER_HOUR,
        initialMinute = habit.reminderMinute,
        is24Hour = DateFormat.is24HourFormat(context),
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.tracker_reminder_title)) },
        text = {
            Column {
                Text(
                    text = habit.name,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(TempoSpacing.sm))
                TimePicker(state = timeState)
                Spacer(Modifier.height(TempoSpacing.xs))
                Text(
                    text = stringResource(R.string.tracker_reminder_description),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        },
        confirmButton = {
            TextButton(onClick = { onConfirm(timeState.hour, timeState.minute) }) {
                Text(stringResource(R.string.tracker_save))
            }
        },
        dismissButton = {
            Row {
                if (habit.hasReminder) {
                    TextButton(onClick = onRemove) {
                        Text(stringResource(R.string.tracker_reminder_remove))
                    }
                }
                TextButton(onClick = onDismiss) {
                    Text(stringResource(R.string.tracker_cancel))
                }
            }
        },
    )
}

@StringRes
private fun TempoError.messageRes(): Int = when (this) {
    is TempoError.Validation -> R.string.tracker_error_validation
    is TempoError.NotFound -> R.string.tracker_error_not_found
    is TempoError.Storage -> R.string.tracker_error_storage
}

@ThemePreviews
@Composable
private fun TrackerContentPreview() {
    val today = LocalDate(2026, 1, 15)
    val now = Instant.fromEpochMilliseconds(0)
    val habits = listOf(
        Habit(
            id = "1",
            name = "Read 20 pages",
            createdAt = now,
            updatedAt = now,
        ),
        Habit(
            id = "2",
            name = "Walk 30 minutes",
            createdAt = now,
            updatedAt = now,
        ),
    )

    TempoTheme {
        TrackerContent(
            uiState = TrackerUiState(
                month = TrackerMonth.from(today),
                today = today,
                habits = habits,
                logsByHabit = mapOf(
                    "1" to mapOf(
                        LocalDate(2026, 1, 13) to HabitStatus.COMPLETED,
                        LocalDate(2026, 1, 14) to HabitStatus.COMPLETED,
                    ),
                    "2" to mapOf(
                        LocalDate(2026, 1, 12) to HabitStatus.MISSED,
                    ),
                ),
                isLoading = false,
            ),
            snackbarHostState = remember { SnackbarHostState() },
            onEvent = {},
            onAddHabit = {},
            onRenameHabit = {},
            onDeleteHabit = {},
            onEditReminder = {},
        )
    }
}

@Preview(name = "Empty", showBackground = true)
@Composable
private fun TrackerContentEmptyPreview() {
    val today = LocalDate(2026, 1, 15)

    TempoTheme {
        TrackerContent(
            uiState = TrackerUiState(
                month = TrackerMonth.from(today),
                today = today,
                isLoading = false,
            ),
            snackbarHostState = remember { SnackbarHostState() },
            onEvent = {},
            onAddHabit = {},
            onRenameHabit = {},
            onDeleteHabit = {},
            onEditReminder = {},
        )
    }
}
