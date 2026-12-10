package com.nawfumi.tempo.core.model.progress

/** Completion summary for every day of a month. */
data class MonthlyProgress(
    val year: Int,
    val month: Int,
    val days: List<DailyProgress>,
) {
    val totalTasks: Int get() = days.sumOf { it.totalTasks }

    val completedTasks: Int get() = days.sumOf { it.completedTasks }

    val completionRate: Float
        get() = if (totalTasks == 0) 0f else completedTasks.toFloat() / totalTasks

    /** Only days that contained tasks are meaningful for best/worst ranking. */
    val daysWithTasks: List<DailyProgress>
        get() = days.filter { it.totalTasks > 0 }

    /**
     * The day with the highest completion rate.
     *
     * Ties prefer more completed tasks and then the earlier date, so the
     * result is deterministic.
     */
    val bestDay: DailyProgress?
        get() = daysWithTasks.maxWithOrNull(
            compareBy<DailyProgress>(
                { it.completionRate },
                { it.completedTasks },
                { -it.date.dayOfMonth },
            ),
        )

    /**
     * The day with the lowest completion rate.
     *
     * Ties prefer fewer completed tasks and then the earlier date, so the
     * result is deterministic.
     */
    val worstDay: DailyProgress?
        get() = daysWithTasks.minWithOrNull(
            compareBy<DailyProgress>(
                { it.completionRate },
                { it.completedTasks },
                { it.date.dayOfMonth },
            ),
        )
}
