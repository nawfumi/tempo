package com.nawfumi.tempo.feature.progress

import com.nawfumi.tempo.core.common.result.TempoError
import com.nawfumi.tempo.core.model.progress.DailyProgress
import com.nawfumi.tempo.core.model.progress.HabitCompletion
import com.nawfumi.tempo.core.model.progress.HourlyProgress
import com.nawfumi.tempo.core.model.progress.MonthlyProgress
import com.nawfumi.tempo.core.model.progress.WeeklySummary
import kotlinx.datetime.LocalDate
import kotlin.math.roundToInt

/**
 * Immutable snapshot rendered by the progress screen.
 *
 * [monthlyProgress] covers the selected month, while [todayProgress] and
 * [weeklySummary] always describe the real current day and week, so they stay
 * meaningful while the user browses older months.
 */
data class ProgressUiState(
    val month: ProgressMonth,
    val today: LocalDate,
    val todayProgress: DailyProgress = DailyProgress(today, 0, 0),
    val weeklySummary: WeeklySummary = WeeklySummary(today, today, emptyList()),
    val monthlyProgress: MonthlyProgress = MonthlyProgress(month.year, month.month, emptyList()),
    val hourlyProgress: List<HourlyProgress> = emptyList(),
    val habitCompletion: HabitCompletion = HabitCompletion(),
    val remainingHoursInDay: Int = 0,
    val isLoading: Boolean = true,
    val error: TempoError? = null,
) {
    /** The month that contains today, used to prevent navigating into the future. */
    val currentMonth: ProgressMonth get() = ProgressMonth.from(today)

    /** Whether any section has data worth showing beyond the empty state. */
    val hasContent: Boolean
        get() = monthlyProgress.totalTasks > 0 ||
            todayProgress.totalTasks > 0 ||
            weeklySummary.totalTasks > 0 ||
            habitCompletion.hasData
}

/** Whole-percent representation of a completion rate, clamped to 0–100. */
internal fun completionPercent(rate: Float): Int =
    (rate * 100).roundToInt().coerceIn(0, 100)
