package com.nawfumi.tempo.feature.home

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Home
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.nawfumi.tempo.core.common.result.TempoError
import com.nawfumi.tempo.core.designsystem.component.TempoCard
import com.nawfumi.tempo.core.designsystem.component.TempoButton
import com.nawfumi.tempo.core.designsystem.component.TempoButtonVariant
import com.nawfumi.tempo.core.designsystem.component.TempoEmptyState
import com.nawfumi.tempo.core.designsystem.component.TempoErrorState
import com.nawfumi.tempo.core.designsystem.component.TempoLoadingIndicator
import com.nawfumi.tempo.core.designsystem.component.TempoSectionHeader
import com.nawfumi.tempo.core.designsystem.theme.TempoSpacing
import com.nawfumi.tempo.core.designsystem.theme.TempoTheme
import com.nawfumi.tempo.core.model.progress.DailyProgress
import com.nawfumi.tempo.core.model.task.Task
import com.nawfumi.tempo.core.model.task.TaskPriority
import com.nawfumi.tempo.core.ui.format.formatMediumDate
import com.nawfumi.tempo.core.ui.preview.ThemePreviews
import com.nawfumi.tempo.feature.home.components.DailyProgressCard
import com.nawfumi.tempo.feature.home.components.PrayerTimesCard
import com.nawfumi.tempo.feature.home.components.TaskItem
import kotlinx.coroutines.launch
import kotlinx.datetime.Instant
import kotlinx.datetime.LocalDate

/**
 * Home dashboard: today's tasks, daily progress and unfinished tasks from
 * earlier days.
 *
 * The screen only renders state and forwards intents; [HomeViewModel] owns the
 * business rules and talks to the use cases.
 */
@Composable
fun HomeScreen(
    onAddTask: () -> Unit,
    onEditTask: (String) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: HomeViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val resources = LocalResources.current

    var showRolloverPreview by rememberSaveable { mutableStateOf(false) }

    val deletedMessage = stringResource(R.string.home_task_deleted)
    val restoredMessage = stringResource(R.string.home_task_restored)
    val movedMessage = stringResource(R.string.home_task_moved)
    val undoLabel = stringResource(R.string.home_undo)

    LaunchedEffect(viewModel) {
        viewModel.effects.collect { effect ->
            // Show each snackbar in a child coroutine. SnackbarHostState
            // queues concurrent calls, so a long "Undo" snackbar no longer
            // stalls later effects (deletes, moves or errors).
            launch {
                when (effect) {
                    is HomeUiEffect.ShowError -> {
                        snackbarHostState.showSnackbar(
                            message = resources.getString(effect.error.messageRes()),
                        )
                    }

                    is HomeUiEffect.TaskDeleted -> {
                        val result = snackbarHostState.showSnackbar(
                            message = deletedMessage,
                            actionLabel = undoLabel,
                            duration = SnackbarDuration.Long,
                        )
                        if (result == SnackbarResult.ActionPerformed) {
                            viewModel.onEvent(HomeUiEvent.Restore(effect.task))
                        }
                    }

                    HomeUiEffect.TaskRestored -> {
                        snackbarHostState.showSnackbar(restoredMessage)
                    }

                    HomeUiEffect.TaskMovedToToday -> {
                        snackbarHostState.showSnackbar(movedMessage)
                    }

                    is HomeUiEffect.TasksRolledOver -> {
                        snackbarHostState.showSnackbar(
                            message = resources.getQuantityString(
                                R.plurals.home_rollover_completed,
                                effect.count,
                                effect.count,
                            ),
                        )
                    }
                }
            }
        }
    }

    HomeContent(
        uiState = uiState,
        snackbarHostState = snackbarHostState,
        onEvent = viewModel::onEvent,
        onAddTask = onAddTask,
        onEditTask = onEditTask,
        onRolloverRequested = {
            if (uiState.unfinishedTasks.isNotEmpty()) showRolloverPreview = true
        },
        modifier = modifier,
    )

    if (showRolloverPreview) {
        RolloverPreviewDialog(
            tasks = uiState.unfinishedTasks,
            onConfirm = {
                viewModel.onEvent(HomeUiEvent.RolloverAll(uiState.unfinishedTasks))
                showRolloverPreview = false
            },
            onDismiss = { showRolloverPreview = false },
        )
    }
}

@Composable
private fun HomeContent(
    uiState: HomeUiState,
    snackbarHostState: SnackbarHostState,
    onEvent: (HomeUiEvent) -> Unit,
    onAddTask: () -> Unit,
    onEditTask: (String) -> Unit,
    onRolloverRequested: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val error = uiState.error

    Scaffold(
        modifier = modifier,
        // The app shell already applies the system bar insets to the NavHost.
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        snackbarHost = { SnackbarHost(snackbarHostState) },
        floatingActionButton = {
            FloatingActionButton(onClick = onAddTask) {
                Icon(
                    imageVector = Icons.Filled.Add,
                    contentDescription = stringResource(R.string.home_add_task),
                )
            }
        },
    ) { innerPadding ->
        when {
            uiState.isLoading && !uiState.hasContent -> {
                TempoLoadingIndicator(
                    message = stringResource(R.string.home_loading),
                    modifier = Modifier.padding(innerPadding),
                )
            }

            error != null && !uiState.hasContent -> {
                TempoErrorState(
                    title = stringResource(R.string.home_error_title),
                    message = stringResource(error.messageRes()),
                    retryLabel = stringResource(R.string.home_retry),
                    onRetry = { onEvent(HomeUiEvent.Retry) },
                    modifier = Modifier.padding(innerPadding),
                )
            }

            !uiState.hasContent -> {
                TempoEmptyState(
                    icon = Icons.Filled.Home,
                    title = stringResource(R.string.home_empty_all_title),
                    message = stringResource(R.string.home_empty_all_message),
                    modifier = Modifier.padding(innerPadding),
                )
            }

            else -> {
                HomeList(
                    uiState = uiState,
                    onEvent = onEvent,
                    onEditTask = onEditTask,
                    onRolloverRequested = onRolloverRequested,
                    modifier = Modifier.padding(innerPadding),
                )
            }
        }
    }
}

@Composable
private fun HomeList(
    uiState: HomeUiState,
    onEvent: (HomeUiEvent) -> Unit,
    onEditTask: (String) -> Unit,
    onRolloverRequested: () -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            start = TempoSpacing.screenHorizontal,
            end = TempoSpacing.screenHorizontal,
            top = TempoSpacing.screenVertical,
            // Leave room for the floating action button above the bottom bar.
            bottom = TempoSpacing.xxxl + TempoSpacing.xl,
        ),
        verticalArrangement = Arrangement.spacedBy(TempoSpacing.sm),
    ) {
        item(contentType = "date_header") {
            Column {
                Text(
                    text = stringResource(R.string.home_today_label),
                    style = MaterialTheme.typography.headlineSmall,
                )
                Text(
                    text = formatMediumDate(uiState.date),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        uiState.progress?.let { progress ->
            item(contentType = "daily_progress") {
                DailyProgressCard(progress = progress)
            }
        }

        uiState.prayerTimes?.let { prayerTimes ->
            item(contentType = "prayer_times") {
                PrayerTimesCard(prayerTimes = prayerTimes)
            }
        }

        item(contentType = "today_header") {
            TempoSectionHeader(title = stringResource(R.string.home_section_today))
        }

        if (uiState.tasks.isEmpty()) {
            item(contentType = "today_empty") {
                TempoCard {
                    Text(
                        text = stringResource(R.string.home_empty_today_title),
                        style = MaterialTheme.typography.titleSmall,
                    )
                    Spacer(Modifier.height(TempoSpacing.xs))
                    Text(
                        text = stringResource(R.string.home_empty_today_message),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        } else {
            items(
                items = uiState.tasks,
                key = { it.id },
                contentType = { "today_task" },
            ) { task ->
                TaskItem(
                    task = task,
                    onToggleCompletion = { onEvent(HomeUiEvent.ToggleCompletion(task)) },
                    onEdit = { onEditTask(task.id) },
                    onDelete = { onEvent(HomeUiEvent.Delete(task)) },
                )
            }
        }

        if (uiState.unfinishedTasks.isNotEmpty()) {
            item(contentType = "unfinished_header") {
                TempoSectionHeader(
                    title = stringResource(R.string.home_section_unfinished),
                    subtitle = stringResource(R.string.home_section_unfinished_subtitle),
                )
            }
            item(contentType = "rollover_all") {
                TempoButton(
                    text = stringResource(R.string.home_rollover_all),
                    onClick = onRolloverRequested,
                    variant = TempoButtonVariant.Text,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
            items(
                items = uiState.unfinishedTasks,
                key = { "unfinished-${it.id}" },
                contentType = { "unfinished_task" },
            ) { task ->
                TaskItem(
                    task = task,
                    onToggleCompletion = { onEvent(HomeUiEvent.ToggleCompletion(task)) },
                    onEdit = { onEditTask(task.id) },
                    onDelete = { onEvent(HomeUiEvent.Delete(task)) },
                    onMoveToToday = { onEvent(HomeUiEvent.MoveToToday(task)) },
                )
            }
        }
    }
}

@Composable
private fun RolloverPreviewDialog(
    tasks: List<Task>,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.home_rollover_title)) },
        text = {
            Column {
                Text(
                    text = pluralStringResource(
                        R.plurals.home_rollover_message,
                        tasks.size,
                        tasks.size,
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(TempoSpacing.sm))
                Column(
                    modifier = Modifier
                        .heightIn(max = 240.dp)
                        .verticalScroll(rememberScrollState()),
                ) {
                    tasks.forEach { task ->
                        Text(
                            text = "• ${task.title}",
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.padding(vertical = TempoSpacing.xxs),
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onConfirm) {
                Text(stringResource(R.string.home_rollover_confirm))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.home_rollover_cancel))
            }
        },
    )
}

@StringRes
private fun TempoError.messageRes(): Int = when (this) {
    is TempoError.Validation -> R.string.home_error_validation
    is TempoError.NotFound -> R.string.home_error_not_found
    is TempoError.Storage -> R.string.home_error_storage
}

@ThemePreviews
@Composable
private fun HomeContentPreview() {
    val date = LocalDate(2026, 1, 5)
    val now = Instant.fromEpochMilliseconds(0)
    val tasks = listOf(
        Task(
            id = "1",
            title = "Review the roadmap",
            priority = TaskPriority.HIGH,
            scheduledDate = date,
            hourSlot = 9,
            isCompleted = true,
            createdAt = now,
            updatedAt = now,
        ),
        Task(
            id = "2",
            title = "Write the weekly plan",
            priority = TaskPriority.MEDIUM,
            scheduledDate = date,
            createdAt = now,
            updatedAt = now,
        ),
    )
    TempoTheme {
        HomeContent(
            uiState = HomeUiState(
                date = date,
                tasks = tasks,
                unfinishedTasks = listOf(
                    Task(
                        id = "3",
                        title = "Clean up notes",
                        priority = TaskPriority.LOW,
                        scheduledDate = LocalDate(2026, 1, 3),
                        createdAt = now,
                        updatedAt = now,
                    ),
                ),
                progress = DailyProgress(
                    date = date,
                    totalTasks = tasks.size,
                    completedTasks = tasks.count { it.isCompleted },
                ),
                isLoading = false,
            ),
            snackbarHostState = remember { SnackbarHostState() },
            onEvent = {},
            onAddTask = {},
            onEditTask = {},
            onRolloverRequested = {},
        )
    }
}

@Preview(name = "Empty", showBackground = true)
@Composable
private fun HomeContentEmptyPreview() {
    TempoTheme {
        HomeContent(
            uiState = HomeUiState(
                date = LocalDate(2026, 1, 5),
                isLoading = false,
            ),
            snackbarHostState = remember { SnackbarHostState() },
            onEvent = {},
            onAddTask = {},
            onEditTask = {},
            onRolloverRequested = {},
        )
    }
}
