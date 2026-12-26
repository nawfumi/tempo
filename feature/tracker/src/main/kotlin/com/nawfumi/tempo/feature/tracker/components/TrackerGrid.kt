package com.nawfumi.tempo.feature.tracker.components

import androidx.annotation.StringRes
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.nawfumi.tempo.core.designsystem.theme.TempoSpacing
import com.nawfumi.tempo.core.designsystem.theme.tabularNumerals
import com.nawfumi.tempo.core.designsystem.theme.tempoColors
import com.nawfumi.tempo.core.model.habit.Habit
import com.nawfumi.tempo.core.model.habit.HabitStatus
import com.nawfumi.tempo.core.ui.format.formatLocalizedNumber
import com.nawfumi.tempo.core.ui.format.formatMediumDate
import com.nawfumi.tempo.feature.tracker.R
import com.nawfumi.tempo.feature.tracker.TrackerMonth
import kotlin.math.roundToInt
import kotlinx.coroutines.flow.first
import kotlinx.datetime.LocalDate

private val NameColumnWidth = 140.dp
private val HeaderMinHeight = 48.dp
private val RowMinHeight = 48.dp
private val CellSize = 40.dp

// The visual cell stays compact while the interactive area meets the 48dp
// minimum touch target from the design system.
private val CellTouchTarget = 48.dp

// ISO weekday order: Monday first, matching kotlinx-datetime's DayOfWeek.

/**
 * Monthly habit grid.
 *
 * The name column stays fixed while the date columns scroll horizontally. The
 * header and every row share one [ScrollState], so a horizontal drag on any row
 * keeps the whole grid aligned. Rows are keyed by habit id and the list is lazy,
 * so large habit lists stay responsive.
 *
 * Each row receives only its own logs, so a status change re-evaluates the
 * affected row instead of every visible row. The current month scrolls near
 * today on first display.
 */
@Composable
fun TrackerGrid(
    month: TrackerMonth,
    today: LocalDate,
    habits: List<Habit>,
    logsByHabit: Map<String, Map<LocalDate, HabitStatus>>,
    onCycleStatus: (Habit, LocalDate) -> Unit,
    onRenameHabit: (Habit) -> Unit,
    onDeleteHabit: (Habit) -> Unit,
    onEditReminder: (Habit) -> Unit,
    modifier: Modifier = Modifier,
) {
    val days = remember(month) { month.days }
    val weekdayLetters = stringArrayResource(R.array.tracker_weekday_letters)
    // Format every day label once per month instead of on each recomposition.
    val dayDescriptions = remember(days) {
        days.associateWith { date -> formatMediumDate(date) }
    }
    val horizontalScroll = rememberScrollState()
    val density = LocalDensity.current

    LaunchedEffect(month, today) {
        // Wait until the grid is measured so the scroll range is known.
        snapshotFlow { horizontalScroll.maxValue }.first { it > 0 }
        if (month == TrackerMonth.from(today)) {
            val cellWidthPx = with(density) { CellTouchTarget.toPx() }
            // Leave a little context before today rather than pinning it to
            // the left edge.
            val target = ((today.dayOfMonth - 3).coerceAtLeast(0) * cellWidthPx)
                .roundToInt()
            horizontalScroll.scrollTo(target)
        } else {
            horizontalScroll.scrollTo(0)
        }
    }

    Column(modifier = modifier.fillMaxSize()) {
        TrackerHeader(
            days = days,
            today = today,
            weekdayLetters = weekdayLetters,
            dayDescriptions = dayDescriptions,
            horizontalScroll = horizontalScroll,
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            // Leave room for the floating action button above the bottom bar.
            contentPadding = PaddingValues(
                bottom = TempoSpacing.xxxl + TempoSpacing.xl,
            ),
        ) {
            items(
                items = habits,
                key = { it.id },
                contentType = { "habit_row" },
            ) { habit ->
                HabitRow(
                    habit = habit,
                    days = days,
                    today = today,
                    logs = logsByHabit[habit.id].orEmpty(),
                    onCycleStatus = onCycleStatus,
                    onRenameHabit = onRenameHabit,
                    onDeleteHabit = onDeleteHabit,
                    onEditReminder = onEditReminder,
                    horizontalScroll = horizontalScroll,
                )
            }
        }
    }
}

@Composable
private fun TrackerHeader(
    days: List<LocalDate>,
    today: LocalDate,
    weekdayLetters: Array<String>,
    dayDescriptions: Map<LocalDate, String>,
    horizontalScroll: ScrollState,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = HeaderMinHeight),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Spacer(Modifier.width(NameColumnWidth))

        Row(
            modifier = Modifier
                .weight(1f)
                .horizontalScroll(horizontalScroll),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            days.forEach { date ->
                DayHeaderCell(
                    date = date,
                    isToday = date == today,
                    weekdayLetter = weekdayLetters[date.dayOfWeek.ordinal],
                    dateDescription = dayDescriptions.getValue(date),
                )
            }
        }
    }
}

@Composable
private fun DayHeaderCell(
    date: LocalDate,
    isToday: Boolean,
    weekdayLetter: String,
    dateDescription: String,
) {
    val accent = if (isToday) {
        MaterialTheme.colorScheme.primary
    } else {
        MaterialTheme.colorScheme.onSurfaceVariant
    }
    val description = if (isToday) {
        stringResource(R.string.tracker_day_today, dateDescription)
    } else {
        dateDescription
    }

    Column(
        modifier = Modifier
            .width(CellTouchTarget)
            .padding(vertical = TempoSpacing.xxs)
            .clearAndSetSemantics { contentDescription = description },
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = weekdayLetter,
            style = MaterialTheme.typography.labelSmall,
            color = accent,
        )
        Text(
            text = formatLocalizedNumber(date.dayOfMonth),
            style = MaterialTheme.typography.labelLarge.tabularNumerals(),
            color = if (isToday) accent else MaterialTheme.colorScheme.onSurface,
            fontWeight = if (isToday) FontWeight.Bold else FontWeight.Normal,
        )
    }
}

@Composable
private fun HabitRow(
    habit: Habit,
    days: List<LocalDate>,
    today: LocalDate,
    logs: Map<LocalDate, HabitStatus>,
    onCycleStatus: (Habit, LocalDate) -> Unit,
    onRenameHabit: (Habit) -> Unit,
    onDeleteHabit: (Habit) -> Unit,
    onEditReminder: (Habit) -> Unit,
    horizontalScroll: ScrollState,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = RowMinHeight),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(
            modifier = Modifier
                .width(NameColumnWidth)
                .padding(start = TempoSpacing.sm),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = habit.name,
                style = MaterialTheme.typography.bodyMedium,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            HabitActionsMenu(
                habit = habit,
                onRename = onRenameHabit,
                onDelete = onDeleteHabit,
                onEditReminder = onEditReminder,
            )
        }

        Row(
            modifier = Modifier
                .weight(1f)
                .horizontalScroll(horizontalScroll),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            days.forEach { date ->
                HabitCell(
                    habit = habit,
                    date = date,
                    status = logs[date] ?: HabitStatus.NONE,
                    isToday = date == today,
                    isFuture = date > today,
                    onClick = { onCycleStatus(habit, date) },
                )
            }
        }
    }
}

@Composable
private fun HabitActionsMenu(
    habit: Habit,
    onRename: (Habit) -> Unit,
    onDelete: (Habit) -> Unit,
    onEditReminder: (Habit) -> Unit,
) {
    var expanded by remember { mutableStateOf(false) }

    Box {
        IconButton(
            onClick = { expanded = true },
            modifier = Modifier.sizeIn(minWidth = 48.dp, minHeight = 48.dp),
        ) {
            Icon(
                imageVector = Icons.Filled.MoreVert,
                contentDescription = stringResource(R.string.tracker_habit_actions, habit.name),
                modifier = Modifier.size(TempoSpacing.lg + TempoSpacing.xxs),
            )
        }
        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
        ) {
            DropdownMenuItem(
                text = { Text(stringResource(R.string.tracker_rename)) },
                onClick = {
                    expanded = false
                    onRename(habit)
                },
            )
            DropdownMenuItem(
                text = { Text(stringResource(R.string.tracker_reminder_menu)) },
                onClick = {
                    expanded = false
                    onEditReminder(habit)
                },
            )
            DropdownMenuItem(
                text = { Text(stringResource(R.string.tracker_delete)) },
                onClick = {
                    expanded = false
                    onDelete(habit)
                },
            )
        }
    }
}

@Composable
private fun HabitCell(
    habit: Habit,
    date: LocalDate,
    status: HabitStatus,
    isToday: Boolean,
    isFuture: Boolean,
    onClick: () -> Unit,
) {
    val statusLabel = stringResource(status.labelRes())
    val description = stringResource(
        R.string.tracker_cell_description,
        habit.name,
        formatMediumDate(date),
        statusLabel,
    )
    val actionLabel = stringResource(R.string.tracker_cell_action)

    val background = when (status) {
        HabitStatus.NONE -> Color.Transparent
        HabitStatus.COMPLETED -> MaterialTheme.tempoColors.habitCompleted.copy(alpha = 0.16f)
        HabitStatus.MISSED -> MaterialTheme.tempoColors.habitMissed.copy(alpha = 0.16f)
    }
    val contentColor = when (status) {
        HabitStatus.NONE -> MaterialTheme.colorScheme.onSurfaceVariant
        HabitStatus.COMPLETED -> MaterialTheme.tempoColors.habitCompleted
        HabitStatus.MISSED -> MaterialTheme.tempoColors.habitMissed
    }
    val borderColor = when {
        isToday -> MaterialTheme.colorScheme.primary
        status == HabitStatus.NONE -> MaterialTheme.colorScheme.outlineVariant
        else -> Color.Transparent
    }
    val borderWidth = if (isToday) 2.dp else 1.dp

    Box(
        modifier = Modifier
            .size(CellTouchTarget)
            .clickable(
                enabled = !isFuture,
                onClickLabel = actionLabel,
                onClick = onClick,
            )
            .semantics { contentDescription = description },
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .size(CellSize)
                .alpha(if (isFuture) 0.38f else 1f)
                .clip(MaterialTheme.shapes.small)
                .background(background)
                .border(
                    width = borderWidth,
                    color = borderColor,
                    shape = MaterialTheme.shapes.small,
                ),
            contentAlignment = Alignment.Center,
        ) {
            when (status) {
                HabitStatus.NONE -> {
                    if (!isFuture) {
                        Box(
                            modifier = Modifier
                                .size(4.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.outlineVariant),
                        )
                    }
                }

                HabitStatus.COMPLETED -> Icon(
                    imageVector = Icons.Filled.Check,
                    contentDescription = null,
                    tint = contentColor,
                    modifier = Modifier.size(TempoSpacing.lg + TempoSpacing.xxs),
                )

                HabitStatus.MISSED -> Icon(
                    imageVector = Icons.Filled.Close,
                    contentDescription = null,
                    tint = contentColor,
                    modifier = Modifier.size(TempoSpacing.lg + TempoSpacing.xxs),
                )
            }
        }
    }
}

@StringRes
private fun HabitStatus.labelRes(): Int = when (this) {
    HabitStatus.NONE -> R.string.tracker_status_none
    HabitStatus.COMPLETED -> R.string.tracker_status_completed
    HabitStatus.MISSED -> R.string.tracker_status_missed
}
