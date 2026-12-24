package com.nawfumi.tempo.feature.task

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nawfumi.tempo.core.common.result.TempoError
import com.nawfumi.tempo.core.common.result.TempoResult
import com.nawfumi.tempo.core.common.time.TimeProvider
import com.nawfumi.tempo.core.domain.usecase.preferences.ObserveUserPreferencesUseCase
import com.nawfumi.tempo.core.domain.usecase.recurrence.AddRecurringTaskUseCase
import com.nawfumi.tempo.core.domain.usecase.recurrence.StopRecurringTaskUseCase
import com.nawfumi.tempo.core.domain.usecase.task.AddTaskUseCase
import com.nawfumi.tempo.core.domain.usecase.task.GetTaskUseCase
import com.nawfumi.tempo.core.domain.usecase.task.UpdateTaskUseCase
import com.nawfumi.tempo.core.domain.validation.TaskValidator
import com.nawfumi.tempo.core.model.recurrence.RecurrenceKind
import com.nawfumi.tempo.core.model.task.Task
import com.nawfumi.tempo.core.navigation.TaskEditorDestination
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.datetime.LocalDate

/**
 * Owns the task create/edit form.
 *
 * Creation goes through [AddTaskUseCase] or [AddRecurringTaskUseCase] when a
 * repeat option is selected. Editing loads the persisted task and passes a copy
 * to [UpdateTaskUseCase] so creation timestamps, completion metadata and the
 * recurrence identity are preserved. The schedule range always comes from
 * preferences so the hour picker matches the rest of the app.
 */
@HiltViewModel
class TaskEditorViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val getTask: GetTaskUseCase,
    private val addTask: AddTaskUseCase,
    private val addRecurringTask: AddRecurringTaskUseCase,
    private val stopRecurringTask: StopRecurringTaskUseCase,
    private val updateTask: UpdateTaskUseCase,
    observeUserPreferences: ObserveUserPreferencesUseCase,
    private val timeProvider: TimeProvider,
) : ViewModel() {

    private val taskId: String? = savedStateHandle
        .get<String>(TaskEditorDestination.TASK_ID_ARG)
        ?.takeIf { it.isNotBlank() }

    // Creation can be opened on a specific day and hour (for example from a
    // schedule slot). Both arguments are ignored when editing an existing task.
    private val initialDate: LocalDate? = savedStateHandle
        .get<String>(TaskEditorDestination.DATE_ARG)
        ?.takeIf { it.isNotBlank() }
        ?.let { runCatching { LocalDate.parse(it) }.getOrNull() }

    private val initialHour: Int? = savedStateHandle
        .get<Int>(TaskEditorDestination.HOUR_ARG)
        ?.takeIf { it != TaskEditorDestination.NO_HOUR }

    private val _uiState = MutableStateFlow(
        TaskEditorUiState(
            taskId = taskId,
            scheduledDate = initialDate ?: timeProvider.today(),
            hourSlot = if (taskId == null) initialHour else null,
            isLoading = taskId != null,
        ),
    )
    val uiState: StateFlow<TaskEditorUiState> = _uiState.asStateFlow()

    private val _effects = Channel<TaskEditorUiEffect>(Channel.BUFFERED)
    val effects = _effects.receiveAsFlow()

    /** Snapshot used to preserve metadata that is not editable on this screen. */
    private var loadedTask: Task? = null

    init {
        viewModelScope.launch {
            observeUserPreferences()
                .catch { /* Keep the defaults if preferences are unavailable. */ }
                .collect { preferences ->
                    _uiState.update { it.copy(scheduleHourRange = preferences.scheduleHourRange) }
                }
        }

        if (taskId != null) {
            loadTask(taskId)
        }
    }

    fun onEvent(event: TaskEditorUiEvent) {
        when (event) {
            is TaskEditorUiEvent.TitleChanged -> {
                _uiState.update { it.copy(title = event.title, showTitleError = false) }
            }

            is TaskEditorUiEvent.PriorityChanged -> {
                _uiState.update { it.copy(priority = event.priority) }
            }

            is TaskEditorUiEvent.DateChanged -> {
                _uiState.update { it.copy(scheduledDate = event.date) }
            }

            is TaskEditorUiEvent.HourSlotChanged -> {
                _uiState.update {
                    it.copy(
                        hourSlot = event.hourSlot,
                        // An Anytime task has no trigger time, so a reminder
                        // cannot stay enabled.
                        reminderOffsetMinutes = if (event.hourSlot == null) {
                            null
                        } else {
                            it.reminderOffsetMinutes
                        },
                        showHourError = false,
                    )
                }
            }

            is TaskEditorUiEvent.ReminderChanged -> {
                _uiState.update { it.copy(reminderOffsetMinutes = event.reminderOffsetMinutes) }
            }

            is TaskEditorUiEvent.RepeatOptionChanged -> {
                _uiState.update {
                    it.copy(
                        repeatOption = event.option,
                        selectedWeekdays = if (event.option == RepeatOption.SELECTED_DAYS) {
                            it.selectedWeekdays
                        } else {
                            emptySet()
                        },
                    )
                }
            }

            is TaskEditorUiEvent.WeekdayToggled -> {
                _uiState.update { state ->
                    val updated = if (event.day in state.selectedWeekdays) {
                        state.selectedWeekdays - event.day
                    } else {
                        state.selectedWeekdays + event.day
                    }
                    state.copy(selectedWeekdays = updated)
                }
            }

            TaskEditorUiEvent.StopRecurrence -> stopRecurrence()

            TaskEditorUiEvent.Save -> save()

            TaskEditorUiEvent.RetryLoad -> taskId?.let(::loadTask)
        }
    }

    private fun loadTask(id: String) {
        _uiState.update { it.copy(isLoading = true, loadError = null) }
        viewModelScope.launch {
            try {
                val task = getTask(id)
                if (task == null) {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            loadError = TempoError.NotFound("Task $id was not found"),
                        )
                    }
                } else {
                    loadedTask = task
                    _uiState.update {
                        it.copy(
                            title = task.title,
                            priority = task.priority,
                            scheduledDate = task.scheduledDate,
                            hourSlot = task.hourSlot,
                            reminderOffsetMinutes = task.reminderOffsetMinutes,
                            recurrenceId = task.recurrenceId,
                            isLoading = false,
                            loadError = null,
                        )
                    }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        loadError = TempoError.Storage(
                            message = e.message ?: "Unable to load the task",
                            cause = e,
                        ),
                    )
                }
            }
        }
    }

    private fun stopRecurrence() {
        val recurrenceId = _uiState.value.recurrenceId ?: return
        val existingDate = loadedTask?.scheduledDate
        // Preserve the occurrence being edited even when it lies in the future:
        // StopRecurringTaskUseCase tombstones occurrences after `fromDate`, so a
        // plain `today` floor would delete this very task and make Save fail.
        val fromDate = maxOf(timeProvider.today(), existingDate ?: timeProvider.today())
        viewModelScope.launch {
            when (val result = stopRecurringTask(recurrenceId, fromDate = fromDate)) {
                is TempoResult.Success -> {
                    _uiState.update { it.copy(recurrenceId = null) }
                    loadedTask = loadedTask?.copy(recurrenceId = null)
                    _effects.send(TaskEditorUiEffect.RecurrenceStopped)
                }

                is TempoResult.Failure -> _effects.send(
                    TaskEditorUiEffect.ShowError(result.error),
                )
            }
        }
    }

    private fun save() {
        val state = _uiState.value
        if (state.isSaving || state.isLoading || state.loadError != null) return

        val title = state.title.trim()
        if (title.isBlank()) {
            _uiState.update { it.copy(showTitleError = true) }
            return
        }

        val hourSlot = state.hourSlot
        val reminderOffsetMinutes = if (hourSlot == null) null else state.reminderOffsetMinutes
        // Only validate the hour when it actually changed. An older task may
        // sit outside the current schedule range after the range is narrowed
        // in Settings; editing its title or priority must not be blocked by
        // that. This mirrors UpdateTaskUseCase.
        val hourSlotChanged = taskId == null || hourSlot != loadedTask?.hourSlot
        if (hourSlotChanged && hourSlot != null && hourSlot !in state.scheduleHourRange) {
            _uiState.update { it.copy(showHourError = true) }
            return
        }
        TaskValidator.validateReminder(hourSlot, reminderOffsetMinutes)?.let {
            _uiState.update { it.copy(showReminderError = true) }
            return
        }

        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isSaving = true,
                    showTitleError = false,
                    showHourError = false,
                    showReminderError = false,
                    loadError = null,
                )
            }

            val result = if (taskId == null) {
                if (state.repeatOption == RepeatOption.NONE) {
                    addTask(
                        title = title,
                        priority = state.priority,
                        scheduledDate = state.scheduledDate,
                        hourSlot = hourSlot,
                        reminderOffsetMinutes = reminderOffsetMinutes,
                    )
                } else {
                    val kind = when (state.repeatOption) {
                        RepeatOption.DAILY -> RecurrenceKind.DAILY
                        RepeatOption.WEEKLY,
                        RepeatOption.SELECTED_DAYS,
                        -> RecurrenceKind.WEEKLY

                        RepeatOption.NONE -> error("Handled above")
                    }
                    val weekdays = when (state.repeatOption) {
                        RepeatOption.WEEKLY -> setOf(state.scheduledDate.dayOfWeek)
                        RepeatOption.SELECTED_DAYS -> state.selectedWeekdays.ifEmpty {
                            setOf(state.scheduledDate.dayOfWeek)
                        }

                        else -> emptySet()
                    }
                    addRecurringTask(
                        title = title,
                        priority = state.priority,
                        startDate = state.scheduledDate,
                        hourSlot = hourSlot,
                        recurrenceKind = kind,
                        weekdays = weekdays,
                        reminderOffsetMinutes = reminderOffsetMinutes,
                    )
                }
            } else {
                val existing = loadedTask
                if (existing == null) {
                    TempoResult.Failure(TempoError.NotFound("Task $taskId was not found"))
                } else {
                    updateTask(
                        existing.copy(
                            title = title,
                            priority = state.priority,
                            scheduledDate = state.scheduledDate,
                            hourSlot = hourSlot,
                            reminderOffsetMinutes = reminderOffsetMinutes,
                        ),
                    )
                }
            }

            when (result) {
                is TempoResult.Success -> {
                    _uiState.update { it.copy(isSaving = false) }
                    _effects.send(TaskEditorUiEffect.Saved)
                }

                is TempoResult.Failure -> {
                    val error = result.error
                    _uiState.update {
                        it.copy(
                            isSaving = false,
                            showTitleError = error is TempoError.Validation &&
                                error.field == TaskValidator.TITLE_FIELD,
                            showHourError = error is TempoError.Validation &&
                                error.field == TaskValidator.HOUR_SLOT_FIELD,
                            showReminderError = error is TempoError.Validation &&
                                error.field == TaskValidator.REMINDER_FIELD,
                        )
                    }
                    // Field-level validation is rendered inline; everything
                    // else needs a snackbar.
                    if (error !is TempoError.Validation) {
                        _effects.send(TaskEditorUiEffect.ShowError(error))
                    }
                }
            }
        }
    }
}
