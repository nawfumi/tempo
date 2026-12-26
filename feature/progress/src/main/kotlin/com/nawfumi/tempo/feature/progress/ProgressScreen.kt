package com.nawfumi.tempo.feature.progress

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.nawfumi.tempo.core.common.result.TempoError
import com.nawfumi.tempo.core.designsystem.component.TempoEmptyState
import com.nawfumi.tempo.core.designsystem.component.TempoErrorState
import com.nawfumi.tempo.core.designsystem.component.TempoLoadingIndicator
import com.nawfumi.tempo.core.designsystem.theme.TempoSpacing
import com.nawfumi.tempo.core.designsystem.theme.TempoTheme
import com.nawfumi.tempo.core.model.progress.DailyProgress
import com.nawfumi.tempo.core.model.progress.HabitCompletion
import com.nawfumi.tempo.core.model.progress.HourlyProgress
import com.nawfumi.tempo.core.model.progress.MonthlyProgress
import com.nawfumi.tempo.core.model.progress.WeeklySummary
import com.nawfumi.tempo.core.ui.format.formatMonthYear
import com.nawfumi.tempo.core.ui.preview.ThemePreviews
import com.nawfumi.tempo.feature.progress.components.CompletionTrendCard
import com.nawfumi.tempo.feature.progress.components.DailyActivityCard
import com.nawfumi.tempo.feature.progress.components.HabitCompletionCard
import com.nawfumi.tempo.feature.progress.components.HourlyPatternsCard
import com.nawfumi.tempo.feature.progress.components.MonthSummaryCard
import com.nawfumi.tempo.feature.progress.components.TodayProgressCard
import com.nawfumi.tempo.feature.progress.components.WeeklySummaryCard
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.plus

/**
 * Productivity analytics.
 *
 * The selected month drives the month charts, while today's progress and the
 * weekly summary always describe the real current day and week. Every value is
 * derived from the shared task and habit repositories.
 */
@Composable
fun ProgressScreen(
    modifier: Modifier = Modifier,
    viewModel: ProgressViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    ProgressContent(
        uiState = uiState,
        onEvent = viewModel::onEvent,
        modifier = modifier,
    )
}

@Composable
private fun ProgressContent(
    uiState: ProgressUiState,
    onEvent: (ProgressUiEvent) -> Unit,
    modifier: Modifier = Modifier,
) {
    val error = uiState.error

    Scaffold(
        modifier = modifier,
        // The app shell already applies the system bar insets to the NavHost.
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            MonthNavigation(
                month = uiState.month,
                canGoNext = uiState.month < uiState.currentMonth,
                onPrevious = { onEvent(ProgressUiEvent.PreviousMonth) },
                onNext = { onEvent(ProgressUiEvent.NextMonth) },
            )

            Box(modifier = Modifier.weight(1f)) {
                when {
                    uiState.isLoading && !uiState.hasContent -> {
                        TempoLoadingIndicator(
                            message = stringResource(R.string.progress_loading),
                        )
                    }

                    error != null && !uiState.hasContent -> {
                        TempoErrorState(
                            title = stringResource(R.string.progress_error_title),
                            message = stringResource(error.messageRes()),
                            retryLabel = stringResource(R.string.progress_retry),
                            onRetry = { onEvent(ProgressUiEvent.Retry) },
                        )
                    }

                    !uiState.hasContent -> {
                        TempoEmptyState(
                            icon = Icons.Filled.Star,
                            title = stringResource(R.string.progress_empty_title),
                            message = stringResource(R.string.progress_empty_message),
                        )
                    }

                    else -> ProgressList(uiState = uiState)
                }
            }
        }
    }
}

@Composable
private fun ProgressList(uiState: ProgressUiState) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            start = TempoSpacing.screenHorizontal,
            end = TempoSpacing.screenHorizontal,
            top = TempoSpacing.xs,
            bottom = TempoSpacing.xl,
        ),
        verticalArrangement = Arrangement.spacedBy(TempoSpacing.md),
    ) {
        item(key = "today", contentType = "today_progress") {
            TodayProgressCard(
                progress = uiState.todayProgress,
                remainingHours = uiState.remainingHoursInDay,
            )
        }
        item(key = "month", contentType = "month_summary") {
            MonthSummaryCard(
                month = uiState.month,
                progress = uiState.monthlyProgress,
            )
        }
        item(key = "activity", contentType = "daily_activity") {
            DailyActivityCard(
                month = uiState.month,
                days = uiState.monthlyProgress.days,
            )
        }
        item(key = "trend", contentType = "completion_trend") {
            CompletionTrendCard(
                month = uiState.month,
                days = uiState.monthlyProgress.days,
            )
        }
        item(key = "week", contentType = "weekly_summary") {
            WeeklySummaryCard(
                weekly = uiState.weeklySummary,
                today = uiState.today,
            )
        }
        item(key = "hourly", contentType = "hourly_patterns") {
            HourlyPatternsCard(hours = uiState.hourlyProgress)
        }
        item(key = "habits", contentType = "habit_completion") {
            HabitCompletionCard(completion = uiState.habitCompletion)
        }
    }
}

@Composable
private fun MonthNavigation(
    month: ProgressMonth,
    canGoNext: Boolean,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = TempoSpacing.sm, vertical = TempoSpacing.xs),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconButton(onClick = onPrevious) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                contentDescription = stringResource(R.string.progress_previous_month),
            )
        }
        Text(
            text = formatMonthYear(month.year, month.month),
            style = MaterialTheme.typography.titleLarge,
            textAlign = TextAlign.Center,
            modifier = Modifier.weight(1f),
        )
        IconButton(onClick = onNext, enabled = canGoNext) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = stringResource(R.string.progress_next_month),
            )
        }
    }
}

@StringRes
private fun TempoError.messageRes(): Int = when (this) {
    is TempoError.Validation -> R.string.progress_error_validation
    is TempoError.NotFound -> R.string.progress_error_not_found
    is TempoError.Storage -> R.string.progress_error_storage
}

@ThemePreviews
@Composable
private fun ProgressContentPreview() {
    TempoTheme {
        ProgressContent(
            uiState = previewState(),
            onEvent = {},
        )
    }
}

private fun previewState(): ProgressUiState {
    val month = ProgressMonth(2026, 1)
    val days = (1..31).map { day ->
        val total = day % 5
        val completed = if (total == 0) 0 else day % (total + 1)
        DailyProgress(LocalDate(2026, 1, day), total, completed)
    }
    val weekStart = LocalDate(2026, 1, 5)
    val weekDays = (0..6).map { offset ->
        val total = offset % 4
        val completed = if (total == 0) 0 else offset % (total + 1)
        DailyProgress(weekStart.plus(offset, DateTimeUnit.DAY), total, completed)
    }

    return ProgressUiState(
        month = month,
        today = LocalDate(2026, 1, 8),
        todayProgress = DailyProgress(LocalDate(2026, 1, 8), totalTasks = 5, completedTasks = 3),
        weeklySummary = WeeklySummary(
            startDate = weekStart,
            endDate = weekStart.plus(6, DateTimeUnit.DAY),
            days = weekDays,
        ),
        monthlyProgress = MonthlyProgress(year = 2026, month = 1, days = days),
        hourlyProgress = listOf(
            HourlyProgress(hour = 9, totalTasks = 4, completedTasks = 3),
            HourlyProgress(hour = 14, totalTasks = 6, completedTasks = 2),
            HourlyProgress(hour = null, totalTasks = 5, completedTasks = 5),
        ),
        habitCompletion = HabitCompletion(completedEntries = 18, missedEntries = 6),
        remainingHoursInDay = 9,
        isLoading = false,
    )
}
