package com.nawfumi.tempo.feature.home

import com.nawfumi.tempo.core.common.result.TempoError
import com.nawfumi.tempo.core.model.progress.DailyProgress
import com.nawfumi.tempo.core.model.prayer.PrayerTimes
import com.nawfumi.tempo.core.model.task.Task
import kotlinx.datetime.LocalDate

/**
 * Immutable snapshot rendered by the Home screen.
 *
 * [tasks] contains today's tasks ordered by priority then hour slot (the
 * repository owns the ordering). [unfinishedTasks] contains incomplete tasks
 * from earlier days, so the user can reschedule them.
 */
data class HomeUiState(
    val date: LocalDate,
    val tasks: List<Task> = emptyList(),
    val unfinishedTasks: List<Task> = emptyList(),
    val progress: DailyProgress? = null,
    val prayerTimes: PrayerTimes? = null,
    val isLoading: Boolean = true,
    val error: TempoError? = null,
) {
    /** Whether there is anything to render beyond a loading or error state. */
    val hasContent: Boolean get() = tasks.isNotEmpty() || unfinishedTasks.isNotEmpty()
}
