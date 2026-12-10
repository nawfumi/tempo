package com.nawfumi.tempo.core.domain.usecase.analytics

import com.nawfumi.tempo.core.model.progress.HourlyProgress
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

/**
 * Observes completion counts grouped by scheduled hour for a calendar month.
 *
 * Only hours that actually contain tasks are returned, sorted with the
 * "Anytime" bucket (`null`) last. This keeps the pattern list focused instead
 * of showing 24 mostly empty rows. The underlying query is shared with the
 * monthly completion via [GetMonthlyAnalyticsUseCase].
 */
class GetHourlyProgressUseCase @Inject constructor(
    private val getMonthlyAnalytics: GetMonthlyAnalyticsUseCase,
) {
    operator fun invoke(year: Int, month: Int): Flow<List<HourlyProgress>> =
        getMonthlyAnalytics(year, month).map { it.hourly }
}
