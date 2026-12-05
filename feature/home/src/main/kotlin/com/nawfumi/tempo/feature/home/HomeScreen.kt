package com.nawfumi.tempo.feature.home

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Home
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.nawfumi.tempo.core.common.result.TempoError
import com.nawfumi.tempo.core.designsystem.component.TempoCard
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
        modifier = modifier,
    )
}

@Composable
private fun HomeContent(
    uiState: HomeUiState,
    snackbarHostState: SnackbarHostState,
    onEvent: (HomeUiEvent) -> Unit,
    onAddTask: () -> Unit,
    onEditTask: (String) -> Unit,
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
        item {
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
            item {
                DailyProgressCard(progress = progress)
            }
        }

        item {
            TempoSectionHeader(title = stringResource(R.string.home_section_today))
        }

        if (uiState.tasks.isEmpty()) {
            item {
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
            items(items = uiState.tasks, key = { it.id }) { task ->
                TaskItem(
                    task = task,
                    onToggleCompletion = { onEvent(HomeUiEvent.ToggleCompletion(task)) },
                    onEdit = { onEditTask(task.id) },
                    onDelete = { onEvent(HomeUiEvent.Delete(task)) },
                )
            }
        }

        if (uiState.unfinishedTasks.isNotEmpty()) {
            item {
                TempoSectionHeader(
                    title = stringResource(R.string.home_section_unfinished),
                    subtitle = stringResource(R.string.home_section_unfinished_subtitle),
                )
            }
            items(items = uiState.unfinishedTasks, key = { "unfinished-${it.id}" }) { task ->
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
        )
    }
}
