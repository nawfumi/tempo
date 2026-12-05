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
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.nawfumi.tempo.core.designsystem.theme.TempoSpacing
import com.nawfumi.tempo.core.designsystem.theme.tempoColors
import com.nawfumi.tempo.core.model.habit.Habit
import com.nawfumi.tempo.core.model.habit.HabitStatus
import com.nawfumi.tempo.core.ui.format.formatMediumDate
import com.nawfumi.tempo.feature.tracker.R
import com.nawfumi.tempo.feature.tracker.TrackerMonth
import kotlinx.datetime.LocalDate

private val NameColumnWidth = 140.dp
private val HeaderHeight = 48.dp
private val RowHeight = 48.dp
private val CellSize = 40.dp
private val CellSpacing = 2.dp

// ISO weekday order: Monday first, matching kotlinx-datetime's DayOfWeek.
private val weekdayLetters = listOf("M", "T", "W", "T", "F", "S", "S")

/**
 * Monthly habit grid.
 *
 * The name column stays fixed while the date columns scroll horizontally. The
 * header and every row share one [ScrollState], so a horizontal drag on any row
 * keeps the whole grid aligned. Rows are keyed by habit id and the list is lazy,
 * so large habit lists stay responsive.
 */
@Composable
fun TrackerGrid(
    month: TrackerMonth,
    today: LocalDate,
    habits: List<Habit>,
    statusFor: (String, LocalDate) -> HabitStatus,
    onCycleStatus: (Habit, LocalDate) -> Unit,
    onRenameHabit: (Habit) -> Unit,
    onDeleteHabit: (Habit) -> Unit,
    modifier: Modifier = Modifier,
) {
    val days = month.days
    val horizontalScroll = rememberScrollState()

    Column(modifier = modifier.fillMaxSize()) {
        TrackerHeader(
            days = days,
            today = today,
            horizontalScroll = horizontalScroll,
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            // Leave room for the floating action button above the bottom bar.
            contentPadding = PaddingValues(
                bottom = TempoSpacing.xxxl + TempoSpacing.xl,
            ),
        ) {
            items(items = habits, key = { it.id }) { habit ->
                HabitRow(
                    habit = habit,
                    days = days,
                    today = today,
                    statusFor = statusFor,
                    onCycleStatus = onCycleStatus,
                    onRenameHabit = onRenameHabit,
                    onDeleteHabit = onDeleteHabit,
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
    horizontalScroll: ScrollState,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(HeaderHeight),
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
                DayHeaderCell(date = date, isToday = date == today)
            }
        }
    }
}

@Composable
private fun DayHeaderCell(date: LocalDate, isToday: Boolean) {
    val accent = if (isToday) {
        MaterialTheme.colorScheme.primary
    } else {
        MaterialTheme.colorScheme.onSurfaceVariant
    }

    Column(
        modifier = Modifier
            .width(CellSize + CellSpacing * 2)
            .padding(vertical = TempoSpacing.xxs),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = weekdayLetters[date.dayOfWeek.ordinal],
            style = MaterialTheme.typography.labelSmall,
            color = accent,
        )
        Text(
            text = date.dayOfMonth.toString(),
            style = MaterialTheme.typography.labelLarge,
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
    statusFor: (String, LocalDate) -> HabitStatus,
    onCycleStatus: (Habit, LocalDate) -> Unit,
    onRenameHabit: (Habit) -> Unit,
    onDeleteHabit: (Habit) -> Unit,
    horizontalScroll: ScrollState,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(RowHeight),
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
                    status = statusFor(habit.id, date),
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
) {
    var expanded by remember { mutableStateOf(false) }

    Box {
        IconButton(
            onClick = { expanded = true },
            modifier = Modifier.size(TempoSpacing.xxl + TempoSpacing.sm),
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
            .padding(CellSpacing)
            .size(CellSize)
            .alpha(if (isFuture) 0.38f else 1f)
            .clip(MaterialTheme.shapes.small)
            .background(background)
            .border(
                width = borderWidth,
                color = borderColor,
                shape = MaterialTheme.shapes.small,
            )
            .clickable(
                enabled = !isFuture,
                onClickLabel = actionLabel,
                onClick = onClick,
            )
            .semantics { contentDescription = description },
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

@StringRes
private fun HabitStatus.labelRes(): Int = when (this) {
    HabitStatus.NONE -> R.string.tracker_status_none
    HabitStatus.COMPLETED -> R.string.tracker_status_completed
    HabitStatus.MISSED -> R.string.tracker_status_missed
}
