package com.nawfumi.tempo.feature.schedule

import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.nawfumi.tempo.core.common.result.TempoError
import com.nawfumi.tempo.core.designsystem.component.TempoButton
import com.nawfumi.tempo.core.designsystem.component.TempoButtonVariant
import com.nawfumi.tempo.core.designsystem.component.TempoCard
import com.nawfumi.tempo.core.designsystem.component.TempoErrorState
import com.nawfumi.tempo.core.designsystem.component.TempoLoadingIndicator
import com.nawfumi.tempo.core.designsystem.component.TempoSectionHeader
import com.nawfumi.tempo.core.designsystem.theme.TempoSpacing
import com.nawfumi.tempo.core.designsystem.theme.TempoTheme
import com.nawfumi.tempo.core.designsystem.theme.tabularNumerals
import com.nawfumi.tempo.core.designsystem.theme.tempoColors
import com.nawfumi.tempo.core.model.task.Task
import com.nawfumi.tempo.core.model.task.TaskPriority
import com.nawfumi.tempo.core.ui.format.epochMillisToUtcLocalDate
import com.nawfumi.tempo.core.ui.format.formatHourSlot
import com.nawfumi.tempo.core.ui.format.formatMediumDate
import com.nawfumi.tempo.core.ui.format.toUtcEpochMillis
import com.nawfumi.tempo.core.ui.preview.ThemePreviews
import kotlinx.coroutines.launch
import kotlinx.datetime.Instant
import kotlinx.datetime.LocalDate

/** Sentinel that represents the "Anytime" option in the move dialog. */
private const val ANYTIME_HOUR = -1

/**
 * Hourly schedule of one day.
 *
 * The screen renders the timeline and forwards intents; [ScheduleViewModel]
 * owns grouping, the current-hour clock and the business rules.
 */
@Composable
fun ScheduleScreen(
    onAddTask: (LocalDate, Int?) -> Unit,
    onEditTask: (String) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: ScheduleViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val resources = LocalResources.current

    val deletedMessage = stringResource(R.string.schedule_task_deleted)
    val restoredMessage = stringResource(R.string.schedule_task_restored)
    val undoLabel = stringResource(R.string.schedule_undo)

    LaunchedEffect(viewModel) {
        viewModel.effects.collect { effect ->
            // Show each snackbar in a child coroutine so a long "Undo"
            // snackbar does not stall later effects (errors, restores).
            launch {
                when (effect) {
                    is ScheduleUiEffect.ShowError -> {
                        snackbarHostState.showSnackbar(
                            message = resources.getString(effect.error.messageRes()),
                        )
                    }

                    is ScheduleUiEffect.TaskDeleted -> {
                        val result = snackbarHostState.showSnackbar(
                            message = deletedMessage,
                            actionLabel = undoLabel,
                            duration = SnackbarDuration.Long,
                        )
                        if (result == SnackbarResult.ActionPerformed) {
                            viewModel.onEvent(ScheduleUiEvent.Restore(effect.task))
                        }
                    }

                    ScheduleUiEffect.TaskRestored -> {
                        snackbarHostState.showSnackbar(restoredMessage)
                    }
                }
            }
        }
    }

    ScheduleContent(
        uiState = uiState,
        snackbarHostState = snackbarHostState,
        onEvent = viewModel::onEvent,
        onAddTask = onAddTask,
        onEditTask = onEditTask,
        modifier = modifier,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ScheduleContent(
    uiState: ScheduleUiState,
    snackbarHostState: SnackbarHostState,
    onEvent: (ScheduleUiEvent) -> Unit,
    onAddTask: (LocalDate, Int?) -> Unit,
    onEditTask: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    // The id is kept (not the Task) so the dialog always resolves against the
    // latest state after a move.
    var moveTaskId by rememberSaveable { mutableStateOf("") }
    var showDatePicker by rememberSaveable { mutableStateOf(false) }
    val movingTask = moveTaskId
        .takeIf { it.isNotBlank() }
        ?.let(uiState::taskById)

    Scaffold(
        modifier = modifier,
        // The app shell already applies the system bar insets to the NavHost.
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        snackbarHost = { SnackbarHost(snackbarHostState) },
    ) { innerPadding ->
        when {
            uiState.isLoading && !uiState.hasAnyTasks -> {
                TempoLoadingIndicator(
                    message = stringResource(R.string.schedule_loading),
                    modifier = Modifier.padding(innerPadding),
                )
            }

            uiState.error != null -> {
                TempoErrorState(
                    title = stringResource(R.string.schedule_error_title),
                    message = stringResource(uiState.error.messageRes()),
                    retryLabel = stringResource(R.string.schedule_retry),
                    onRetry = { onEvent(ScheduleUiEvent.Retry) },
                    modifier = Modifier.padding(innerPadding),
                )
            }

            else -> {
                ScheduleList(
                    uiState = uiState,
                    onEvent = onEvent,
                    onAddTask = onAddTask,
                    onEditTask = onEditTask,
                    onRequestMove = { moveTaskId = it.id },
                    onDateClick = { showDatePicker = true },
                    modifier = Modifier.padding(innerPadding),
                )
            }
        }
    }

    if (showDatePicker) {
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = uiState.selectedDate.toUtcEpochMillis(),
        )
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        datePickerState.selectedDateMillis?.let { millis ->
                            onEvent(
                                ScheduleUiEvent.SelectDate(epochMillisToUtcLocalDate(millis)),
                            )
                        }
                        showDatePicker = false
                    },
                ) {
                    Text(stringResource(R.string.schedule_date_confirm))
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text(stringResource(R.string.schedule_date_cancel))
                }
            },
        ) {
            DatePicker(state = datePickerState)
        }
    }

    if (movingTask != null) {
        MoveHourDialog(
            task = movingTask,
            hours = uiState.moveTargetHours(movingTask),
            onMove = { hour ->
                onEvent(ScheduleUiEvent.MoveToHour(movingTask.id, hour))
                moveTaskId = ""
            },
            onDismiss = { moveTaskId = "" },
        )
    }
}

@Composable
private fun ScheduleList(
    uiState: ScheduleUiState,
    onEvent: (ScheduleUiEvent) -> Unit,
    onAddTask: (LocalDate, Int?) -> Unit,
    onEditTask: (String) -> Unit,
    onRequestMove: (Task) -> Unit,
    onDateClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val listState = rememberLazyListState()
    val currentHourItemIndex = remember(
        uiState.isToday,
        uiState.currentHour,
        uiState.hourGroups,
        uiState.anytimeTasks,
    ) {
        if (!uiState.isToday) {
            null
        } else {
            val groupIndex = uiState.hourGroups.indexOfFirst { it.hour == uiState.currentHour }
            if (groupIndex < 0) {
                null
            } else {
                val anytimeItems = if (uiState.anytimeTasks.isEmpty()) {
                    1
                } else {
                    uiState.anytimeTasks.size + 1
                }
                // Two header items precede the anytime block, then hour groups.
                2 + anytimeItems + groupIndex
            }
        }
    }
    LaunchedEffect(uiState.selectedDate, currentHourItemIndex) {
        if (currentHourItemIndex != null) {
            listState.scrollToItem(currentHourItemIndex)
        }
    }

    LazyColumn(
        state = listState,
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            start = TempoSpacing.screenHorizontal,
            end = TempoSpacing.screenHorizontal,
            top = TempoSpacing.screenVertical,
            bottom = TempoSpacing.xl,
        ),
        verticalArrangement = Arrangement.spacedBy(TempoSpacing.sm),
    ) {
        item(contentType = "date_header") {
            DateHeader(
                uiState = uiState,
                onPrevious = { onEvent(ScheduleUiEvent.PreviousDay) },
                onNext = { onEvent(ScheduleUiEvent.NextDay) },
                onToday = { onEvent(ScheduleUiEvent.SelectToday) },
                onDateClick = onDateClick,
            )
        }

        item(contentType = "anytime_header") {
            TempoSectionHeader(
                title = stringResource(R.string.schedule_anytime_title),
                subtitle = stringResource(R.string.schedule_anytime_subtitle),
                trailing = {
                    IconButton(onClick = { onAddTask(uiState.selectedDate, null) }) {
                        Icon(
                            imageVector = Icons.Filled.Add,
                            contentDescription = stringResource(R.string.schedule_add_task),
                        )
                    }
                },
            )
        }

        if (uiState.anytimeTasks.isEmpty()) {
            item(key = "anytime-empty", contentType = "anytime_empty") {
                EmptySlotCard(
                    label = stringResource(R.string.schedule_add_task),
                    onClick = { onAddTask(uiState.selectedDate, null) },
                )
            }
        } else {
            items(
                items = uiState.anytimeTasks,
                key = { "anytime-${it.id}" },
                contentType = { "anytime_task" },
            ) { task ->
                ScheduleTaskCard(
                    task = task,
                    onToggleCompletion = { onEvent(ScheduleUiEvent.ToggleCompletion(task)) },
                    onEdit = { onEditTask(task.id) },
                    onMove = { onRequestMove(task) },
                    onDelete = { onEvent(ScheduleUiEvent.Delete(task)) },
                )
            }
            item(key = "anytime-add", contentType = "anytime_add") {
                AddAnotherTaskButton(onClick = { onAddTask(uiState.selectedDate, null) })
            }
        }

        items(
            items = uiState.hourGroups,
            key = { it.hour },
            contentType = { "hour_group" },
        ) { group ->
            HourSlot(
                group = group,
                isCurrentHour = group.hour == uiState.currentHour,
                onAddTask = { onAddTask(uiState.selectedDate, group.hour) },
                onToggleCompletion = { task ->
                    onEvent(ScheduleUiEvent.ToggleCompletion(task))
                },
                onEdit = onEditTask,
                onRequestMove = onRequestMove,
                onDelete = { task -> onEvent(ScheduleUiEvent.Delete(task)) },
            )
        }
    }
}

@Composable
private fun DateHeader(
    uiState: ScheduleUiState,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    onToday: () -> Unit,
    onDateClick: () -> Unit,
) {
    val dayOffset = uiState.selectedDate.toEpochDays() - uiState.today.toEpochDays()
    val relativeLabel = when (dayOffset) {
        0 -> stringResource(R.string.schedule_today)
        1 -> stringResource(R.string.schedule_tomorrow)
        -1 -> stringResource(R.string.schedule_yesterday)
        else -> null
    }

    val changeDateLabel = stringResource(R.string.schedule_change_date)
    Column {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onPrevious) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                    contentDescription = stringResource(R.string.schedule_previous_day),
                )
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .clip(MaterialTheme.shapes.small)
                    .clickable(
                        onClickLabel = changeDateLabel,
                        role = Role.Button,
                        onClick = onDateClick,
                    ),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    text = relativeLabel ?: formatMediumDate(uiState.selectedDate),
                    style = MaterialTheme.typography.headlineSmall,
                )
                if (relativeLabel != null) {
                    Text(
                        text = formatMediumDate(uiState.selectedDate),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            IconButton(onClick = onNext) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = stringResource(R.string.schedule_next_day),
                )
            }
        }

        val minutesRemaining = uiState.minutesRemainingInHour
        if (uiState.isToday && minutesRemaining != null) {
            Text(
                text = pluralStringResource(
                    R.plurals.schedule_time_remaining,
                    minutesRemaining,
                    minutesRemaining,
                ),
                style = MaterialTheme.typography.labelLarge.tabularNumerals(),
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(top = TempoSpacing.xxs),
            )
        }

        if (!uiState.isToday) {
            TempoButton(
                text = stringResource(R.string.schedule_back_to_today),
                onClick = onToday,
                variant = TempoButtonVariant.Text,
            )
        }
    }
}

@Composable
private fun HourSlot(
    group: ScheduleHourGroup,
    isCurrentHour: Boolean,
    onAddTask: () -> Unit,
    onToggleCompletion: (Task) -> Unit,
    onEdit: (String) -> Unit,
    onRequestMove: (Task) -> Unit,
    onDelete: (Task) -> Unit,
) {
    val highlightColor = MaterialTheme.tempoColors.currentHour

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.medium)
            .background(
                if (isCurrentHour) highlightColor.copy(alpha = 0.35f) else Color.Transparent,
            )
            .padding(vertical = TempoSpacing.xs, horizontal = TempoSpacing.sm),
        horizontalArrangement = Arrangement.spacedBy(TempoSpacing.sm),
    ) {
        Column(
            modifier = Modifier
                .widthIn(min = 64.dp)
                .padding(top = TempoSpacing.xs),
        ) {
            Text(
                text = formatHourSlot(group.hour),
                style = MaterialTheme.typography.titleSmall.tabularNumerals(),
                color = if (isCurrentHour) {
                    MaterialTheme.colorScheme.onSurface
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                },
            )
            if (isCurrentHour) {
                Spacer(Modifier.height(TempoSpacing.xxs))
                Surface(
                    color = highlightColor,
                    shape = MaterialTheme.shapes.extraSmall,
                ) {
                    Text(
                        text = stringResource(R.string.schedule_now),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(
                            horizontal = TempoSpacing.sm,
                            vertical = TempoSpacing.xxs,
                        ),
                    )
                }
            }
        }

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(TempoSpacing.xs),
        ) {
            if (group.tasks.isEmpty()) {
                EmptySlotCard(
                    label = stringResource(R.string.schedule_add_task),
                    onClick = onAddTask,
                )
            } else {
                group.tasks.forEach { task ->
                    ScheduleTaskCard(
                        task = task,
                        onToggleCompletion = { onToggleCompletion(task) },
                        onEdit = { onEdit(task.id) },
                        onMove = { onRequestMove(task) },
                        onDelete = { onDelete(task) },
                    )
                }
                AddAnotherTaskButton(onClick = onAddTask)
            }
        }
    }
}

@Composable
private fun EmptySlotCard(
    label: String,
    onClick: () -> Unit,
) {
    TempoCard(
        modifier = Modifier.fillMaxWidth(),
        onClick = onClick,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(TempoSpacing.sm),
        ) {
            Icon(
                imageVector = Icons.Filled.Add,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(TempoSpacing.lg),
            )
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun AddAnotherTaskButton(onClick: () -> Unit) {
    TempoButton(
        text = stringResource(R.string.schedule_add_another_task),
        onClick = onClick,
        variant = TempoButtonVariant.Text,
        leadingIcon = Icons.Filled.Add,
    )
}

@Composable
private fun ScheduleTaskCard(
    task: Task,
    onToggleCompletion: () -> Unit,
    onEdit: () -> Unit,
    onMove: () -> Unit,
    onDelete: () -> Unit,
) {
    var menuExpanded by remember { mutableStateOf(false) }
    val toggleDescription = stringResource(R.string.schedule_toggle_completion, task.title)

    TempoCard(
        modifier = Modifier.fillMaxWidth(),
        onClick = onEdit,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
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
                }
            }

            Box {
                IconButton(onClick = { menuExpanded = true }) {
                    Icon(
                        imageVector = Icons.Filled.MoreVert,
                        contentDescription = stringResource(
                            R.string.schedule_task_actions,
                            task.title,
                        ),
                    )
                }
                DropdownMenu(
                    expanded = menuExpanded,
                    onDismissRequest = { menuExpanded = false },
                ) {
                    DropdownMenuItem(
                        text = { Text(stringResource(R.string.schedule_task_edit)) },
                        onClick = {
                            menuExpanded = false
                            onEdit()
                        },
                    )
                    DropdownMenuItem(
                        text = { Text(stringResource(R.string.schedule_task_move)) },
                        onClick = {
                            menuExpanded = false
                            onMove()
                        },
                    )
                    DropdownMenuItem(
                        text = { Text(stringResource(R.string.schedule_task_delete)) },
                        onClick = {
                            menuExpanded = false
                            onDelete()
                        },
                    )
                }
            }
        }
    }
}

@Composable
private fun MoveHourDialog(
    task: Task,
    hours: List<Int>,
    onMove: (Int?) -> Unit,
    onDismiss: () -> Unit,
) {
    var selected by rememberSaveable(task.id, task.hourSlot) {
        mutableStateOf(task.hourSlot ?: ANYTIME_HOUR)
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.schedule_move_dialog_title)) },
        text = {
            LazyColumn(modifier = Modifier.heightIn(max = 320.dp)) {
                item(key = "anytime", contentType = "move_anytime") {
                    HourOption(
                        label = stringResource(R.string.schedule_move_dialog_anytime),
                        selected = selected == ANYTIME_HOUR,
                        onClick = { selected = ANYTIME_HOUR },
                    )
                }
                items(
                    items = hours,
                    key = { "hour-$it" },
                    contentType = { "move_hour" },
                ) { hour ->
                    HourOption(
                        label = formatHourSlot(hour),
                        selected = selected == hour,
                        onClick = { selected = hour },
                    )
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    onMove(if (selected == ANYTIME_HOUR) null else selected)
                },
            ) {
                Text(stringResource(R.string.schedule_move_dialog_confirm))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.schedule_move_dialog_cancel))
            }
        },
    )
}

@Composable
private fun HourOption(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = TempoSpacing.sm),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        RadioButton(selected = selected, onClick = onClick)
        Spacer(Modifier.width(TempoSpacing.sm))
        Text(
            text = label,
            style = MaterialTheme.typography.bodyLarge,
        )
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
    TaskPriority.HIGH -> stringResource(R.string.schedule_priority_high)
    TaskPriority.MEDIUM -> stringResource(R.string.schedule_priority_medium)
    TaskPriority.LOW -> stringResource(R.string.schedule_priority_low)
}

@StringRes
private fun TempoError.messageRes(): Int = when (this) {
    is TempoError.Validation -> R.string.schedule_error_validation
    is TempoError.NotFound -> R.string.schedule_error_not_found
    is TempoError.Storage -> R.string.schedule_error_storage
}

@ThemePreviews
@Composable
private fun ScheduleContentPreview() {
    val date = LocalDate(2026, 1, 5)
    val now = Instant.fromEpochMilliseconds(0)
    TempoTheme {
        ScheduleContent(
            uiState = ScheduleUiState(
                selectedDate = date,
                today = date,
                anytimeTasks = listOf(
                    Task(
                        id = "anytime",
                        title = "Reply to email",
                        priority = TaskPriority.LOW,
                        scheduledDate = date,
                        createdAt = now,
                        updatedAt = now,
                    ),
                ),
                hourGroups = listOf(
                    ScheduleHourGroup(
                        hour = 9,
                        tasks = listOf(
                            Task(
                                id = "morning",
                                title = "Review the roadmap",
                                priority = TaskPriority.HIGH,
                                scheduledDate = date,
                                hourSlot = 9,
                                createdAt = now,
                                updatedAt = now,
                            ),
                        ),
                    ),
                    ScheduleHourGroup(hour = 10, tasks = emptyList()),
                    ScheduleHourGroup(
                        hour = 11,
                        tasks = listOf(
                            Task(
                                id = "done",
                                title = "Write the weekly plan",
                                priority = TaskPriority.MEDIUM,
                                scheduledDate = date,
                                hourSlot = 11,
                                isCompleted = true,
                                createdAt = now,
                                updatedAt = now,
                            ),
                        ),
                    ),
                ),
                currentHour = 10,
                minutesRemainingInHour = 42,
                isLoading = false,
            ),
            snackbarHostState = remember { SnackbarHostState() },
            onEvent = {},
            onAddTask = { _, _ -> },
            onEditTask = {},
        )
    }
}
