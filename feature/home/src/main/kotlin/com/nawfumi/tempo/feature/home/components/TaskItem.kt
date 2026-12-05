package com.nawfumi.tempo.feature.home.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.Checkbox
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.nawfumi.tempo.core.designsystem.component.TempoButton
import com.nawfumi.tempo.core.designsystem.component.TempoButtonVariant
import com.nawfumi.tempo.core.designsystem.component.TempoCard
import com.nawfumi.tempo.core.designsystem.theme.TempoSpacing
import com.nawfumi.tempo.core.designsystem.theme.tempoColors
import com.nawfumi.tempo.core.model.task.Task
import com.nawfumi.tempo.core.model.task.TaskPriority
import com.nawfumi.tempo.core.ui.format.formatHourSlot
import com.nawfumi.tempo.core.ui.format.formatMediumDate
import com.nawfumi.tempo.core.ui.preview.ThemePreviews
import com.nawfumi.tempo.feature.home.R
import kotlinx.datetime.Instant
import kotlinx.datetime.LocalDate

/**
 * One task row.
 *
 * The whole card opens the editor; the checkbox and overflow menu handle the
 * remaining actions. Unfinished tasks additionally expose a "move to today"
 * action.
 */
@Composable
fun TaskItem(
    task: Task,
    onToggleCompletion: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier,
    onMoveToToday: (() -> Unit)? = null,
) {
    var menuExpanded by remember { mutableStateOf(false) }
    val toggleDescription = stringResource(R.string.home_task_toggle_completion, task.title)

    TempoCard(
        modifier = modifier.fillMaxWidth(),
        onClick = onEdit,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Checkbox(
                checked = task.isCompleted,
                onCheckedChange = { onToggleCompletion() },
                modifier = Modifier.semantics {
                    contentDescription = toggleDescription
                },
            )

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = task.title,
                    style = MaterialTheme.typography.bodyLarge,
                    color = if (task.isCompleted) {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    } else {
                        MaterialTheme.colorScheme.onSurface
                    },
                    textDecoration = if (task.isCompleted) TextDecoration.LineThrough else null,
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(TempoSpacing.xs),
                ) {
                    PriorityDot(priority = task.priority)
                    Text(
                        text = task.priority.label(),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    task.hourSlot?.let { hour ->
                        Text(
                            text = "· ${formatHourSlot(hour)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }

                if (onMoveToToday != null) {
                    Text(
                        text = stringResource(
                            R.string.home_task_original_date,
                            formatMediumDate(task.scheduledDate),
                        ),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.tempoColors.overdue,
                    )
                }
            }

            Box {
                IconButton(onClick = { menuExpanded = true }) {
                    Icon(
                        imageVector = Icons.Filled.MoreVert,
                        contentDescription = stringResource(R.string.home_task_actions),
                    )
                }
                DropdownMenu(
                    expanded = menuExpanded,
                    onDismissRequest = { menuExpanded = false },
                ) {
                    DropdownMenuItem(
                        text = { Text(stringResource(R.string.home_task_edit)) },
                        onClick = {
                            menuExpanded = false
                            onEdit()
                        },
                    )
                    if (onMoveToToday != null) {
                        DropdownMenuItem(
                            text = { Text(stringResource(R.string.home_task_move_to_today)) },
                            onClick = {
                                menuExpanded = false
                                onMoveToToday()
                            },
                        )
                    }
                    DropdownMenuItem(
                        text = { Text(stringResource(R.string.home_task_delete)) },
                        onClick = {
                            menuExpanded = false
                            onDelete()
                        },
                    )
                }
            }
        }

        if (onMoveToToday != null) {
            Spacer(Modifier.size(TempoSpacing.xs))
            TempoButton(
                text = stringResource(R.string.home_task_move_to_today),
                onClick = onMoveToToday,
                variant = TempoButtonVariant.Text,
            )
        }
    }
}

@Composable
private fun PriorityDot(priority: TaskPriority) {
    val color = when (priority) {
        TaskPriority.HIGH -> MaterialTheme.tempoColors.priorityHigh
        TaskPriority.MEDIUM -> MaterialTheme.tempoColors.priorityMedium
        TaskPriority.LOW -> MaterialTheme.tempoColors.priorityLow
    }
    Box(
        modifier = Modifier
            .size(8.dp)
            .background(color = color, shape = CircleShape),
    )
}

@Composable
private fun TaskPriority.label(): String = when (this) {
    TaskPriority.HIGH -> stringResource(R.string.home_priority_high)
    TaskPriority.MEDIUM -> stringResource(R.string.home_priority_medium)
    TaskPriority.LOW -> stringResource(R.string.home_priority_low)
}

@ThemePreviews
@Composable
private fun TaskItemPreview() {
    com.nawfumi.tempo.core.designsystem.theme.TempoTheme {
        TaskItem(
            task = Task(
                id = "preview",
                title = "Plan the week",
                priority = TaskPriority.HIGH,
                scheduledDate = LocalDate(2026, 1, 5),
                hourSlot = 9,
                createdAt = Instant.fromEpochMilliseconds(0),
                updatedAt = Instant.fromEpochMilliseconds(0),
            ),
            onToggleCompletion = {},
            onEdit = {},
            onDelete = {},
            modifier = Modifier.width(360.dp),
        )
    }
}
