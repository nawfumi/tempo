package com.nawfumi.tempo.feature.progress

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nawfumi.tempo.core.common.result.TempoError
import com.nawfumi.tempo.core.common.time.TimeProvider
import com.nawfumi.tempo.core.domain.usecase.analytics.GetDailyProgressUseCase
import com.nawfumi.tempo.core.domain.usecase.analytics.GetHabitCompletionUseCase
import com.nawfumi.tempo.core.domain.usecase.analytics.GetMonthlyAnalyticsUseCase
import com.nawfumi.tempo.core.domain.usecase.analytics.GetWeeklySummaryUseCase
import com.nawfumi.tempo.core.model.progress.DailyProgress
import com.nawfumi.tempo.core.model.progress.HabitCompletion
import com.nawfumi.tempo.core.model.progress.MonthlyAnalytics
import com.nawfumi.tempo.core.model.progress.WeeklySummary
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.minus

/**
 * Owns the productivity analytics shown on the progress screen.
 *
 * The selected month drives the month-scoped analytics (daily progress, hourly
 * patterns and habit completion), while the "today" and "this week" sections
 * follow the real calendar independently. All values are derived from the same
 * task and habit repositories, so analytics always match the underlying
 * records without separate counters.
 *
 * A one-minute ticker keeps the remaining-hours figure current only while the
 * screen is subscribed.
 */
@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class ProgressViewModel @Inject constructor(
    getMonthlyAnalytics: GetMonthlyAnalyticsUseCase,
    getDailyProgress: GetDailyProgressUseCase,
    getWeeklySummary: GetWeeklySummaryUseCase,
    getHabitCompletion: GetHabitCompletionUseCase,
    timeProvider: TimeProvider,
) : ViewModel() {

    private val initialNow = timeProvider.nowLocal()
    private val initialMonth = ProgressMonth.from(initialNow.date)
    private val selectedMonth = MutableStateFlow(initialMonth)
    private val refreshTrigger = MutableStateFlow(0)

    private val nowLocal: StateFlow<LocalDateTime> = flow {
        while (true) {
            emit(timeProvider.nowLocal())
            delay(TICK_INTERVAL_MILLIS)
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(0),
        initialValue = initialNow,
    )

    // Today's card and the weekly summary track the real date, even while an
    // older month is selected, and re-subscribe when the day rolls over.
    private val todayFlow: Flow<TodaySnapshot> = nowLocal
        .map { it.date }
        .distinctUntilChanged()
        .flatMapLatest { date ->
            combine(
                getDailyProgress(date),
                getWeeklySummary(startOfWeek(date)),
            ) { daily, weekly -> TodaySnapshot(date, daily, weekly) }
        }

    // The ticker still wakes every minute to catch the hour boundary, but the
    // UI state only emits when the remaining whole hours actually change.
    private val remainingHoursFlow: Flow<Int> = nowLocal
        .map { remainingHours(it) }
        .distinctUntilChanged()

    val uiState: StateFlow<ProgressUiState> = combine(selectedMonth, refreshTrigger) { month, _ ->
        month
    }
        .flatMapLatest { month ->
            val monthFlow = combine(
                getMonthlyAnalytics(month.year, month.month),
                getHabitCompletion(month.year, month.month),
            ) { analytics, habits -> MonthSnapshot(analytics, habits) }

            combine(
                monthFlow,
                todayFlow,
                remainingHoursFlow,
            ) { monthData, todayData, remainingHoursInDay ->
                ProgressUiState(
                    month = month,
                    today = todayData.date,
                    todayProgress = todayData.daily,
                    weeklySummary = todayData.weekly,
                    monthlyProgress = monthData.analytics.progress,
                    hourlyProgress = monthData.analytics.hourly,
                    habitCompletion = monthData.habits,
                    remainingHoursInDay = remainingHoursInDay,
                    isLoading = false,
                )
            }.catch { throwable ->
                emit(
                    ProgressUiState(
                        month = month,
                        today = timeProvider.nowLocal().date,
                        isLoading = false,
                        error = throwable.toStorageError(),
                    ),
                )
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = ProgressUiState(month = initialMonth, today = initialNow.date),
        )

    fun onEvent(event: ProgressUiEvent) {
        when (event) {
            ProgressUiEvent.PreviousMonth -> selectedMonth.update { it.previous() }
            ProgressUiEvent.NextMonth -> selectedMonth.update { month ->
                if (month < ProgressMonth.from(nowLocal.value.date)) month.next() else month
            }

            ProgressUiEvent.Retry -> refreshTrigger.update { it + 1 }
        }
    }

    private fun Throwable.toStorageError(): TempoError =
        TempoError.Storage(message ?: "Unable to load your insights", this)

    private data class TodaySnapshot(
        val date: LocalDate,
        val daily: DailyProgress,
        val weekly: WeeklySummary,
    )

    private data class MonthSnapshot(
        val analytics: MonthlyAnalytics,
        val habits: HabitCompletion,
    )

    private companion object {
        const val TICK_INTERVAL_MILLIS = 60_000L
        const val STOP_TIMEOUT_MILLIS = 5_000L
        const val HOURS_PER_DAY = 24

        /**
         * Full hours left before midnight. At 00:15 this is 23 and at 23:30 it
         * is 0, which matches "hours left today" rather than a partial hour.
         */
        fun remainingHours(now: LocalDateTime): Int =
            (HOURS_PER_DAY - 1 - now.hour).coerceIn(0, HOURS_PER_DAY - 1)

        /** Monday-based start of the week containing [date]. */
        fun startOfWeek(date: LocalDate): LocalDate =
            date.minus(date.dayOfWeek.ordinal, DateTimeUnit.DAY)
    }
}
