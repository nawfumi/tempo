package com.nawfumi.tempo.feature.progress.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.nawfumi.tempo.core.designsystem.component.TempoCard
import com.nawfumi.tempo.core.designsystem.component.TempoSectionHeader
import com.nawfumi.tempo.core.designsystem.theme.TempoSpacing
import com.nawfumi.tempo.core.designsystem.theme.tabularNumerals
import com.nawfumi.tempo.core.model.progress.DailyProgress
import com.nawfumi.tempo.core.model.progress.HabitCompletion
import com.nawfumi.tempo.core.model.progress.HourlyProgress
import com.nawfumi.tempo.core.model.progress.MonthlyProgress
import com.nawfumi.tempo.core.model.progress.WeeklySummary
import com.nawfumi.tempo.core.ui.format.formatHourSlot
import com.nawfumi.tempo.core.ui.format.formatLocalizedFraction
import com.nawfumi.tempo.core.ui.format.formatMonthYear
import com.nawfumi.tempo.core.ui.format.formatShortDate
import com.nawfumi.tempo.feature.progress.ProgressMonth
import com.nawfumi.tempo.feature.progress.R
import com.nawfumi.tempo.feature.progress.completionPercent
import kotlinx.datetime.LocalDate

/** Today's completion plus the hours left before midnight. */
@Composable
fun TodayProgressCard(
    progress: DailyProgress,
    remainingHours: Int,
    modifier: Modifier = Modifier,
) {
    TempoCard(modifier = modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = stringResource(R.string.progress_today_title),
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.weight(1f),
            )
            Text(
                text = stringResource(R.string.progress_remaining_hours, remainingHours),
                style = MaterialTheme.typography.labelLarge.tabularNumerals(),
                color = MaterialTheme.colorScheme.primary,
            )
        }

        Spacer(Modifier.height(TempoSpacing.sm))

        if (progress.totalTasks == 0) {
            Text(
                text = stringResource(R.string.progress_today_empty),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        } else {
            Text(
                text = pluralStringResource(
                    R.plurals.progress_tasks_completed,
                    progress.completedTasks,
                    progress.completedTasks,
                    progress.totalTasks,
                ),
                style = MaterialTheme.typography.bodyMedium.tabularNumerals(),
            )
            Spacer(Modifier.height(TempoSpacing.xs))
            LinearProgressIndicator(
                progress = { progress.completionRate },
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(Modifier.height(TempoSpacing.xxs))
            Text(
                text = stringResource(
                    R.string.progress_percent,
                    completionPercent(progress.completionRate),
                ),
                style = MaterialTheme.typography.labelLarge.tabularNumerals(),
                color = MaterialTheme.colorScheme.primary,
            )
        }
    }
}

/** Aggregate completion for the selected month with best/worst days. */
@Composable
fun MonthSummaryCard(
    month: ProgressMonth,
    progress: MonthlyProgress,
    modifier: Modifier = Modifier,
) {
    TempoCard(modifier = modifier.fillMaxWidth()) {
        TempoSectionHeader(
            title = stringResource(R.string.progress_month_title),
            subtitle = formatMonthYear(month.year, month.month),
        )

        if (progress.totalTasks == 0) {
            Text(
                text = stringResource(R.string.progress_month_empty),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            return@TempoCard
        }

        Text(
            text = pluralStringResource(
                R.plurals.progress_tasks_completed,
                progress.completedTasks,
                progress.completedTasks,
                progress.totalTasks,
            ),
            style = MaterialTheme.typography.bodyMedium.tabularNumerals(),
        )
        Spacer(Modifier.height(TempoSpacing.xs))
        LinearProgressIndicator(
            progress = { progress.completionRate },
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(TempoSpacing.xxs))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = pluralStringResource(
                    R.plurals.progress_days_with_tasks,
                    progress.daysWithTasks.size,
                    progress.daysWithTasks.size,
                ),
                style = MaterialTheme.typography.labelSmall.tabularNumerals(),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.weight(1f),
            )
            Text(
                text = stringResource(
                    R.string.progress_percent,
                    completionPercent(progress.completionRate),
                ),
                style = MaterialTheme.typography.labelLarge.tabularNumerals(),
                color = MaterialTheme.colorScheme.primary,
            )
        }

        val bestDay = progress.bestDay
        if (bestDay != null) {
            Spacer(Modifier.height(TempoSpacing.sm))
            HorizontalDivider()
            Spacer(Modifier.height(TempoSpacing.sm))
            SummaryRow(
                label = stringResource(R.string.progress_best_day),
                value = daySummary(bestDay),
            )
            val worstDay = progress.worstDay
            if (worstDay != null && worstDay != bestDay) {
                Spacer(Modifier.height(TempoSpacing.xs))
                SummaryRow(
                    label = stringResource(R.string.progress_least_productive_day),
                    value = daySummary(worstDay),
                )
            }
        }
    }
}

/** Completion for the current week, with a compact per-day breakdown. */
@Composable
fun WeeklySummaryCard(
    weekly: WeeklySummary,
    today: LocalDate,
    modifier: Modifier = Modifier,
) {
    // ISO weekday order: Monday first, matching kotlinx-datetime's DayOfWeek.
    val weekdayLetters = stringArrayResource(R.array.progress_weekday_letters)
    val weekdayNames = stringArrayResource(R.array.progress_weekday_names)

    TempoCard(modifier = modifier.fillMaxWidth()) {
        TempoSectionHeader(
            title = stringResource(R.string.progress_week_title),
            subtitle = stringResource(
                R.string.progress_week_range,
                formatShortDate(weekly.startDate),
                formatShortDate(weekly.endDate),
            ),
        )

        if (weekly.totalTasks == 0) {
            Text(
                text = stringResource(R.string.progress_week_empty),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            return@TempoCard
        }

        Text(
            text = pluralStringResource(
                R.plurals.progress_tasks_completed,
                weekly.completedTasks,
                weekly.completedTasks,
                weekly.totalTasks,
            ),
            style = MaterialTheme.typography.bodyMedium.tabularNumerals(),
        )
        Spacer(Modifier.height(TempoSpacing.xs))
        LinearProgressIndicator(
            progress = { weekly.completionRate },
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(TempoSpacing.xs))
        Text(
            text = stringResource(
                R.string.progress_percent,
                completionPercent(weekly.completionRate),
            ),
            style = MaterialTheme.typography.labelLarge.tabularNumerals(),
            color = MaterialTheme.colorScheme.primary,
        )

        Spacer(Modifier.height(TempoSpacing.md))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(TempoSpacing.xs),
        ) {
            weekly.days.forEach { day ->
                val isToday = day.date == today
                val weekdayIndex = day.date.dayOfWeek.ordinal
                val description = stringResource(
                    R.string.progress_week_day_description,
                    weekdayNames[weekdayIndex],
                    day.completedTasks,
                    day.totalTasks,
                )
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clearAndSetSemantics { contentDescription = description },
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(
                        text = weekdayLetters[weekdayIndex],
                        style = MaterialTheme.typography.labelSmall,
                        maxLines = 1,
                        softWrap = false,
                        color = if (isToday) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        },
                    )
                    Spacer(Modifier.height(TempoSpacing.xxs))
                    Text(
                        text = formatLocalizedFraction(day.completedTasks, day.totalTasks),
                        style = MaterialTheme.typography.labelSmall.tabularNumerals(),
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

/** Completion pattern grouped by the scheduled hour, including Anytime. */
@Composable
fun HourlyPatternsCard(
    hours: List<HourlyProgress>,
    modifier: Modifier = Modifier,
) {
    TempoCard(modifier = modifier.fillMaxWidth()) {
        TempoSectionHeader(
            title = stringResource(R.string.progress_hourly_title),
            subtitle = stringResource(R.string.progress_hourly_subtitle),
        )

        if (hours.isEmpty()) {
            Text(
                text = stringResource(R.string.progress_hourly_empty),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            return@TempoCard
        }

        hours.forEach { hour ->
            val label = hour.hour?.let { formatHourSlot(it) }
                ?: stringResource(R.string.progress_hourly_anytime)
            val description = stringResource(
                R.string.progress_hourly_row_description,
                label,
                hour.completedTasks,
                hour.totalTasks,
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = TempoSpacing.xs)
                    .clearAndSetSemantics { contentDescription = description },
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelLarge.tabularNumerals(),
                    modifier = Modifier.widthIn(min = 64.dp),
                )
                Spacer(Modifier.width(TempoSpacing.sm))
                LinearProgressIndicator(
                    progress = { hour.completionRate },
                    modifier = Modifier.weight(1f),
                )
                Spacer(Modifier.width(TempoSpacing.sm))
                Text(
                    text = formatLocalizedFraction(hour.completedTasks, hour.totalTasks),
                    style = MaterialTheme.typography.labelSmall.tabularNumerals(),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

/** Habit completion for the selected month, measured over recorded entries. */
@Composable
fun HabitCompletionCard(
    completion: HabitCompletion,
    modifier: Modifier = Modifier,
) {
    TempoCard(modifier = modifier.fillMaxWidth()) {
        TempoSectionHeader(
            title = stringResource(R.string.progress_habits_title),
            subtitle = stringResource(R.string.progress_habits_subtitle),
        )

        if (!completion.hasData) {
            Text(
                text = stringResource(R.string.progress_habits_empty),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            return@TempoCard
        }

        Text(
            text = stringResource(
                R.string.progress_habits_summary,
                completion.completedEntries,
                completion.missedEntries,
            ),
            style = MaterialTheme.typography.bodyMedium.tabularNumerals(),
        )
        Spacer(Modifier.height(TempoSpacing.xs))
        LinearProgressIndicator(
            progress = { completion.completionRate },
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(TempoSpacing.xxs))
        Text(
            text = stringResource(
                R.string.progress_habits_rate,
                completionPercent(completion.completionRate),
            ),
            style = MaterialTheme.typography.labelLarge.tabularNumerals(),
            color = MaterialTheme.colorScheme.primary,
        )
    }
}

@Composable
private fun SummaryRow(
    label: String,
    value: String,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(1f),
        )
        Text(
            text = value,
            style = MaterialTheme.typography.labelLarge.tabularNumerals(),
        )
    }
}

@Composable
private fun daySummary(day: DailyProgress): String = stringResource(
    R.string.progress_day_detail,
    formatShortDate(day.date),
    completionPercent(day.completionRate),
)
