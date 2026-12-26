package com.nawfumi.tempo.feature.task

import com.nawfumi.tempo.core.common.result.TempoError
import com.nawfumi.tempo.core.model.preferences.UserPreferences
import com.nawfumi.tempo.core.model.task.TaskPriority
import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalDate

/** Recurrence choices offered when creating a new task. */
enum class RepeatOption {
    NONE,
    DAILY,
    WEEKLY,
    SELECTED_DAYS,
}

/**
 * Editable state of the task editor.
 *
 * The same screen handles creation and editing; [taskId] is `null` for a new
 * task. Validation flags are kept separately so the form can highlight the
 * offending field without storing user-facing copy in the ViewModel.
 */
data class TaskEditorUiState(
    val taskId: String? = null,
    val title: String = "",
    val priority: TaskPriority = TaskPriority.MEDIUM,
    val scheduledDate: LocalDate,
    val hourSlot: Int? = null,
    val reminderOffsetMinutes: Int? = null,
    val recurrenceId: String? = null,
    val repeatOption: RepeatOption = RepeatOption.NONE,
    val selectedWeekdays: Set<DayOfWeek> = emptySet(),
    val scheduleHourRange: IntRange =
        UserPreferences.DEFAULT_START_HOUR..UserPreferences.DEFAULT_END_HOUR,
    val isLoading: Boolean = false,
    val isSaving: Boolean = false,
    val isDeleting: Boolean = false,
    val hasUnsavedChanges: Boolean = false,
    val showTitleError: Boolean = false,
    val showHourError: Boolean = false,
    val showReminderError: Boolean = false,
    val loadError: TempoError? = null,
) {
    val isEditing: Boolean get() = taskId != null

    /** True while a save or delete is in flight. */
    val isBusy: Boolean get() = isSaving || isDeleting

    /** Editing a materialized occurrence of a recurrence definition. */
    val isRecurringOccurrence: Boolean get() = recurrenceId != null
}
