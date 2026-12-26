package com.nawfumi.tempo.feature.progress.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import com.nawfumi.tempo.core.designsystem.component.TempoCard
import com.nawfumi.tempo.core.designsystem.component.TempoSectionHeader
import com.nawfumi.tempo.core.designsystem.theme.TempoSpacing
import com.nawfumi.tempo.core.designsystem.theme.tabularNumerals
import com.nawfumi.tempo.core.model.progress.DailyProgress
import com.nawfumi.tempo.core.ui.format.formatLocalizedNumber
import com.nawfumi.tempo.core.ui.format.formatMonthYear
import com.nawfumi.tempo.feature.progress.ProgressMonth
import com.nawfumi.tempo.feature.progress.R
import com.nawfumi.tempo.feature.progress.completionPercent

private val ChartHeight = 140.dp
private val ChartHorizontalInset = 4.dp
private val ChartVerticalInset = 8.dp

/** Daily activity chart with the surrounding card, empty state and semantics. */
@Composable
fun DailyActivityCard(
    month: ProgressMonth,
    days: List<DailyProgress>,
    modifier: Modifier = Modifier,
) {
    val totalTasks = days.sumOf { it.totalTasks }
    val completedTasks = days.sumOf { it.completedTasks }
    val activeDays = days.count { it.totalTasks > 0 }
    val description = stringResource(
        R.string.progress_activity_description,
        formatMonthYear(month.year, month.month),
        completedTasks,
        totalTasks,
        activeDays,
    )

    TempoCard(modifier = modifier.fillMaxWidth()) {
        TempoSectionHeader(
            title = stringResource(R.string.progress_activity_title),
            subtitle = stringResource(R.string.progress_activity_subtitle),
        )
        if (totalTasks == 0) {
            Text(
                text = stringResource(R.string.progress_activity_empty),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        } else {
            Column(
                modifier = Modifier.clearAndSetSemantics {
                    contentDescription = description
                },
            ) {
                DailyBarChart(days = days)
                AxisLabels(days = days)
            }
        }
    }
}

/** Bar chart of completed tasks per day, with the day's total as a track. */
@Composable
private fun DailyBarChart(
    days: List<DailyProgress>,
    modifier: Modifier = Modifier,
) {
    val trackColor = MaterialTheme.colorScheme.surfaceVariant
    val barColor = MaterialTheme.colorScheme.primary
    val maxTotal = remember(days) {
        days.maxOfOrNull { it.totalTasks }?.coerceAtLeast(1) ?: 1
    }
    val barShape = RoundedCornerShape(topStart = 2.dp, topEnd = 2.dp)

    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(ChartHeight),
        horizontalArrangement = Arrangement.spacedBy(2.dp),
        verticalAlignment = Alignment.Bottom,
    ) {
        days.forEach { day ->
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(),
                contentAlignment = Alignment.BottomCenter,
            ) {
                if (day.totalTasks > 0) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(0.7f)
                            .fillMaxHeight(day.totalTasks.toFloat() / maxTotal)
                            .background(trackColor, barShape),
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(0.7f)
                            .fillMaxHeight(day.completedTasks.toFloat() / maxTotal)
                            .background(barColor, barShape),
                    )
                }
            }
        }
    }
}

@Composable
private fun AxisLabels(
    days: List<DailyProgress>,
    modifier: Modifier = Modifier,
) {
    if (days.isEmpty()) return
    val labels = remember(days) {
        listOf(0, days.size / 4, days.size / 2, days.size * 3 / 4, days.lastIndex)
            .distinct()
            .map { formatLocalizedNumber(days[it].date.dayOfMonth) }
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(top = TempoSpacing.xs),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        labels.forEach { label ->
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.tabularNumerals(),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

/** Completion-percentage trend line across the days that have tasks. */
@Composable
fun CompletionTrendCard(
    month: ProgressMonth,
    days: List<DailyProgress>,
    modifier: Modifier = Modifier,
) {
    val recordedDays = remember(days) { days.filter { it.totalTasks > 0 } }
    val averageRate = remember(recordedDays) {
        if (recordedDays.isEmpty()) {
            0f
        } else {
            (recordedDays.map { it.completionRate.toDouble() }.average()).toFloat()
        }
    }
    val description = stringResource(
        R.string.progress_trend_description,
        formatMonthYear(month.year, month.month),
        completionPercent(averageRate),
        recordedDays.size,
    )

    TempoCard(modifier = modifier.fillMaxWidth()) {
        TempoSectionHeader(
            title = stringResource(R.string.progress_trend_title),
            subtitle = stringResource(R.string.progress_trend_subtitle),
            trailing = if (recordedDays.size >= 2) {
                {
                    Text(
                        text = stringResource(
                            R.string.progress_trend_average,
                            completionPercent(averageRate),
                        ),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
            } else {
                null
            },
        )
        if (recordedDays.size < 2) {
            Text(
                text = stringResource(R.string.progress_trend_empty),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        } else {
            Column(
                modifier = Modifier.clearAndSetSemantics {
                    contentDescription = description
                },
            ) {
                Row(modifier = Modifier.fillMaxWidth()) {
                    PercentageAxisLabels(
                        modifier = Modifier.padding(end = TempoSpacing.sm),
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        CompletionTrendChart(
                            days = days,
                            recordedDays = recordedDays,
                        )
                        AxisLabels(days = days)
                    }
                }
            }
        }
    }
}

/**
 * Y-axis labels for the trend chart.
 *
 * The labels are measured and drawn against the same insets as the chart grid,
 * so they stay centred on the 0/50/100% lines at every font scale instead of
 * drifting when the label height changes.
 */
@Composable
private fun PercentageAxisLabels(modifier: Modifier = Modifier) {
    val textMeasurer = rememberTextMeasurer()
    val density = LocalDensity.current
    val style = MaterialTheme.typography.labelSmall.tabularNumerals().copy(
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
    val labels = listOf(100, 50, 0).map { stringResource(R.string.progress_percent, it) }
    val layouts = remember(labels, style, density) {
        labels.map { label -> textMeasurer.measure(AnnotatedString(label), style) }
    }
    val labelWidth = with(density) { layouts.maxOf { it.size.width }.toDp() }

    Canvas(
        modifier = modifier
            .width(labelWidth)
            .height(ChartHeight),
    ) {
        val verticalInset = ChartVerticalInset.toPx()
        val chartHeight = size.height - verticalInset * 2

        layouts.forEachIndexed { index, layout ->
            val fraction = 1f - index / 2f
            val y = verticalInset + chartHeight * (1f - fraction)
            drawText(
                textLayoutResult = layout,
                topLeft = Offset(
                    x = size.width - layout.size.width,
                    y = y - layout.size.height / 2f,
                ),
            )
        }
    }
}

@Composable
private fun CompletionTrendChart(
    days: List<DailyProgress>,
    recordedDays: List<DailyProgress>,
    modifier: Modifier = Modifier,
) {
    val lineColor = MaterialTheme.colorScheme.primary
    val gridColor = MaterialTheme.colorScheme.outlineVariant

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(ChartHeight),
    ) {
        val horizontalInset = ChartHorizontalInset.toPx()
        val verticalInset = ChartVerticalInset.toPx()
        val chartWidth = size.width - horizontalInset * 2
        val chartHeight = size.height - verticalInset * 2
        val daySpan = (days.size - 1).coerceAtLeast(1)

        listOf(0f, 0.5f, 1f).forEach { fraction ->
            val y = verticalInset + chartHeight * (1f - fraction)
            drawLine(
                color = gridColor,
                start = Offset(horizontalInset, y),
                end = Offset(size.width - horizontalInset, y),
                strokeWidth = 1.dp.toPx(),
            )
        }

        fun xFor(day: DailyProgress): Float =
            horizontalInset + chartWidth * ((day.date.dayOfMonth - 1).toFloat() / daySpan)

        fun yFor(day: DailyProgress): Float =
            verticalInset + chartHeight * (1f - day.completionRate)

        val path = Path()
        recordedDays.forEachIndexed { index, day ->
            val x = xFor(day)
            val y = yFor(day)
            if (index == 0) path.moveTo(x, y) else path.lineTo(x, y)
        }

        drawPath(
            path = path,
            color = lineColor,
            style = Stroke(
                width = 2.dp.toPx(),
                cap = StrokeCap.Round,
                join = StrokeJoin.Round,
            ),
        )

        recordedDays.forEach { day ->
            drawCircle(
                color = lineColor,
                radius = 3.dp.toPx(),
                center = Offset(xFor(day), yFor(day)),
            )
        }
    }
}
