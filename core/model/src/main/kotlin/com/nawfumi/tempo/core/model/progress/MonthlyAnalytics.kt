package com.nawfumi.tempo.core.model.progress

/**
 * Monthly task analytics derived from one task query.
 *
 * Monthly completion and the hourly breakdown answer different questions but
 * come from the same month of tasks, so they are exposed together to keep the
 * screen from running the identical query twice.
 */
data class MonthlyAnalytics(
    val progress: MonthlyProgress,
    val hourly: List<HourlyProgress>,
)
