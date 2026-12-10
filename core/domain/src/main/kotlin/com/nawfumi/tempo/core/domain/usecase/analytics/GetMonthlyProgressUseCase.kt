package com.nawfumi.tempo.core.domain.usecase.analytics

import com.nawfumi.tempo.core.model.progress.MonthlyProgress
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

/**
 * Observes completion counts for every day of a month.
 *
 * Days without tasks are included with zero counts so charts and calendars have
 * a stable shape. The underlying query is shared with the hourly breakdown via
 * [GetMonthlyAnalyticsUseCase], so observing both never queries the month twice.
 */
class GetMonthlyProgressUseCase @Inject constructor(
    private val getMonthlyAnalytics: GetMonthlyAnalyticsUseCase,
) {
    operator fun invoke(year: Int, month: Int): Flow<MonthlyProgress> =
        getMonthlyAnalytics(year, month).map { it.progress }
}
