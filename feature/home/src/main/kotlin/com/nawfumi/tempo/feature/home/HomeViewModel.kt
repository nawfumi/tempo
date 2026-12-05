package com.nawfumi.tempo.feature.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nawfumi.tempo.core.common.result.TempoError
import com.nawfumi.tempo.core.common.result.TempoResult
import com.nawfumi.tempo.core.common.time.TimeProvider
import com.nawfumi.tempo.core.domain.usecase.analytics.GetDailyProgressUseCase
import com.nawfumi.tempo.core.domain.usecase.task.CompleteTaskUseCase
import com.nawfumi.tempo.core.domain.usecase.task.DeleteTaskUseCase
import com.nawfumi.tempo.core.domain.usecase.task.MoveTaskUseCase
import com.nawfumi.tempo.core.domain.usecase.task.ObserveDailyTasksUseCase
import com.nawfumi.tempo.core.domain.usecase.task.ObserveUnfinishedTasksUseCase
import com.nawfumi.tempo.core.domain.usecase.task.RestoreTaskUseCase
import com.nawfumi.tempo.core.model.task.Task
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * Owns the Home dashboard state.
 *
 * Today's tasks, unfinished tasks and daily progress are combined into one
 * state so the screen always renders a consistent snapshot. Mutations go
 * through the task use cases; the database flows then push the new state back
 * to the UI automatically.
 */
@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class HomeViewModel @Inject constructor(
    observeDailyTasks: ObserveDailyTasksUseCase,
    observeUnfinishedTasks: ObserveUnfinishedTasksUseCase,
    getDailyProgress: GetDailyProgressUseCase,
    private val completeTask: CompleteTaskUseCase,
    private val deleteTask: DeleteTaskUseCase,
    private val restoreTask: RestoreTaskUseCase,
    private val moveTask: MoveTaskUseCase,
    timeProvider: TimeProvider,
) : ViewModel() {

    // The screen is scoped to the day it was opened on. A day rollover while
    // the app stays open is handled in a later phase together with reminders.
    private val today = timeProvider.today()
    private val refreshTrigger = MutableStateFlow(0)

    val uiState: StateFlow<HomeUiState> = refreshTrigger
        .flatMapLatest {
            combine(
                observeDailyTasks(today),
                observeUnfinishedTasks(today),
                getDailyProgress(today),
            ) { tasks, unfinishedTasks, progress ->
                HomeUiState(
                    date = today,
                    tasks = tasks,
                    unfinishedTasks = unfinishedTasks,
                    progress = progress,
                    isLoading = false,
                )
            }.catch { throwable ->
                emit(
                    HomeUiState(
                        date = today,
                        isLoading = false,
                        error = throwable.toStorageError(),
                    ),
                )
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = HomeUiState(date = today),
        )

    private val _effects = Channel<HomeUiEffect>(Channel.BUFFERED)
    val effects = _effects.receiveAsFlow()

    fun onEvent(event: HomeUiEvent) {
        when (event) {
            is HomeUiEvent.ToggleCompletion -> toggleCompletion(event.task)
            is HomeUiEvent.Delete -> delete(event.task)
            is HomeUiEvent.Restore -> restore(event.task)
            is HomeUiEvent.MoveToToday -> moveToToday(event.task)
            HomeUiEvent.Retry -> refreshTrigger.update { it + 1 }
        }
    }

    private fun toggleCompletion(task: Task) {
        viewModelScope.launch {
            when (val result = completeTask(task.id, completed = !task.isCompleted)) {
                is TempoResult.Success -> Unit
                is TempoResult.Failure -> _effects.send(HomeUiEffect.ShowError(result.error))
            }
        }
    }

    private fun delete(task: Task) {
        viewModelScope.launch {
            when (val result = deleteTask(task.id)) {
                is TempoResult.Success -> _effects.send(HomeUiEffect.TaskDeleted(result.value))
                is TempoResult.Failure -> _effects.send(HomeUiEffect.ShowError(result.error))
            }
        }
    }

    private fun restore(task: Task) {
        viewModelScope.launch {
            when (val result = restoreTask(task)) {
                is TempoResult.Success -> _effects.send(HomeUiEffect.TaskRestored)
                is TempoResult.Failure -> _effects.send(HomeUiEffect.ShowError(result.error))
            }
        }
    }

    private fun moveToToday(task: Task) {
        viewModelScope.launch {
            // Preserve the original hour slot; the use case clears it by default.
            when (val result = moveTask(task.id, today, task.hourSlot)) {
                is TempoResult.Success -> _effects.send(HomeUiEffect.TaskMovedToToday)
                is TempoResult.Failure -> _effects.send(HomeUiEffect.ShowError(result.error))
            }
        }
    }

    private fun Throwable.toStorageError(): TempoError =
        TempoError.Storage(message ?: "Unable to load your tasks", this)

    private companion object {
        const val STOP_TIMEOUT_MILLIS = 5_000L
    }
}
