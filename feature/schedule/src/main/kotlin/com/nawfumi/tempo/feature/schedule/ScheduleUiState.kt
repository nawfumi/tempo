package com.nawfumi.tempo.feature.schedule

import com.nawfumi.tempo.core.common.result.TempoError
import com.nawfumi.tempo.core.model.preferences.UserPreferences
import com.nawfumi.tempo.core.model.task.Task
import kotlinx.datetime.LocalDate

/**
 * Immutable snapshot rendered by the hourly schedule.
 *
 * Tasks live in [hourGroups] when they carry an hour slot and in
 * [anytimeTasks] otherwise. Hour slots are the configured schedule range
 * unioned with hours that still hold a task, so narrowing the range in
 * Settings never hides scheduled work.
 */
data class ScheduleUiState(
    val selectedDate: LocalDate,
    val today: LocalDate,
    val hourRange: IntRange =
        UserPreferences.DEFAULT_START_HOUR..UserPreferences.DEFAULT_END_HOUR,
    val anytimeTasks: List<Task> = emptyList(),
    val hourGroups: List<ScheduleHourGroup> = emptyList(),
    val currentHour: Int? = null,
    val minutesRemainingInHour: Int? = null,
    val isLoading: Boolean = true,
    val error: TempoError? = null,
) {
    /** Whether the displayed day is the real current day. */
    val isToday: Boolean get() = selectedDate == today

    /** Whether any task is shown for the selected day. */
    val hasAnyTasks: Boolean
        get() = anytimeTasks.isNotEmpty() || hourGroups.any { it.tasks.isNotEmpty() }

    /** Looks up a task by id across the anytime and hourly groups. */
    fun taskById(taskId: String): Task? =
        anytimeTasks.firstOrNull { it.id == taskId }
            ?: hourGroups.firstNotNullOfOrNull { group ->
                group.tasks.firstOrNull { it.id == taskId }
            }

    /**
     * Hours offered when moving [task].
     *
     * Only the configured range is valid on save; the task's own slot is added
     * when it already sits outside a narrowed range so it stays visible.
     */
    fun moveTargetHours(task: Task): List<Int> {
        val current = task.hourSlot
        return if (current != null && current !in hourRange) {
            (hourRange.toList() + current).sorted()
        } else {
            hourRange.toList()
        }
    }
}

/** Tasks assigned to one hour of the day. */
data class ScheduleHourGroup(
    val hour: Int,
    val tasks: List<Task>,
)
