package com.nawfumi.tempo.feature.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nawfumi.tempo.core.common.result.TempoError
import com.nawfumi.tempo.core.common.result.TempoResult
import com.nawfumi.tempo.core.common.time.TimeProvider
import com.nawfumi.tempo.core.domain.usecase.analytics.GetDailyProgressUseCase
import com.nawfumi.tempo.core.domain.usecase.preferences.ObserveUserPreferencesUseCase
import com.nawfumi.tempo.core.domain.usecase.prayer.GetPrayerTimesUseCase
import com.nawfumi.tempo.core.domain.usecase.recurrence.MaterializeRecurringTasksUseCase
import com.nawfumi.tempo.core.domain.usecase.task.CompleteTaskUseCase
import com.nawfumi.tempo.core.domain.usecase.task.DeleteTaskUseCase
import com.nawfumi.tempo.core.domain.usecase.task.MoveTaskUseCase
import com.nawfumi.tempo.core.domain.usecase.task.ObserveDailyTasksUseCase
import com.nawfumi.tempo.core.domain.usecase.task.ObserveUnfinishedTasksUseCase
import com.nawfumi.tempo.core.domain.usecase.task.RestoreTaskUseCase
import com.nawfumi.tempo.core.domain.usecase.task.RolloverTasksUseCase
import com.nawfumi.tempo.core.model.task.Task
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.TimeZone
import kotlinx.datetime.atStartOfDayIn
import kotlinx.datetime.plus
import kotlinx.datetime.toLocalDateTime

/**
 * Owns the Home dashboard state.
 *
 * Today's tasks, unfinished tasks and daily progress are combined into one
 * state so the screen always renders a consistent snapshot. Mutations go
 * through the task use cases; the database flows then push the new state back
 * to the UI automatically.
 *
 * The date is observed instead of captured once, so leaving the app open over
 * midnight switches the dashboard to the new day. Each rollover also extends
 * the recurring-task horizon and rebuilds reminders for the new occurrences.
 */
@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class HomeViewModel @Inject constructor(
    observeDailyTasks: ObserveDailyTasksUseCase,
    observeUnfinishedTasks: ObserveUnfinishedTasksUseCase,
    getDailyProgress: GetDailyProgressUseCase,
    private val materializeRecurringTasks: MaterializeRecurringTasksUseCase,
    private val completeTask: CompleteTaskUseCase,
    private val deleteTask: DeleteTaskUseCase,
    private val restoreTask: RestoreTaskUseCase,
    private val moveTask: MoveTaskUseCase,
    private val rolloverTasks: RolloverTasksUseCase,
    private val timeProvider: TimeProvider,
    observeUserPreferences: ObserveUserPreferencesUseCase,
    private val getPrayerTimes: GetPrayerTimesUseCase,
) : ViewModel() {

    private val today = MutableStateFlow(timeProvider.nowLocal().date)
    private val refreshTrigger = MutableStateFlow(0)

    val uiState: StateFlow<HomeUiState> = combine(today, refreshTrigger) { date, _ -> date }
        .flatMapLatest { date ->
            combine(
                observeDailyTasks(date),
                observeUnfinishedTasks(date),
                getDailyProgress(date),
                prayerTimesFor(date, observeUserPreferences),
            ) { tasks, unfinishedTasks, progress, prayerTimes ->
                HomeUiState(
                    date = date,
                    tasks = tasks,
                    unfinishedTasks = unfinishedTasks,
                    progress = progress,
                    prayerTimes = prayerTimes,
                    isLoading = false,
                )
            }.catch { throwable ->
                emit(
                    HomeUiState(
                        date = date,
                        isLoading = false,
                        error = throwable.toStorageError(),
                    ),
                )
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = HomeUiState(date = today.value),
        )

    private val _effects = Channel<HomeUiEffect>(Channel.BUFFERED)
    val effects = _effects.receiveAsFlow()

    init {
        // Materialize immediately so recurring tasks are visible as soon as
        // the app opens, without waiting for the periodic worker.
        viewModelScope.launch { materializeRecurringTasks() }
        viewModelScope.launch { tickDateChanges() }
    }

    fun onEvent(event: HomeUiEvent) {
        when (event) {
            is HomeUiEvent.ToggleCompletion -> toggleCompletion(event.task)
            is HomeUiEvent.Delete -> delete(event.task)
            is HomeUiEvent.Restore -> restore(event.task)
            is HomeUiEvent.MoveToToday -> moveToToday(event.task)
            is HomeUiEvent.RolloverAll -> rollover(event.tasks)
            HomeUiEvent.Retry -> refreshTrigger.update { it + 1 }
        }
    }

    /**
     * Emits once per local midnight. Delaying until the next start of day keeps
     * the check cheap and respects the current time zone instead of polling.
     */
    private suspend fun tickDateChanges() {
        while (true) {
            val now = timeProvider.now()
            val zone = TimeZone.currentSystemDefault()
            val nextMidnight = now.toLocalDateTime(zone)
                .date
                .plus(1, DateTimeUnit.DAY)
                .atStartOfDayIn(zone)
            delay((nextMidnight - now).inWholeMilliseconds.coerceAtLeast(MIN_TICK_DELAY_MILLIS))

            val newToday = timeProvider.nowLocal(zone).date
            if (newToday != today.value) {
                today.value = newToday
                materializeRecurringTasks()
            }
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
            when (val result = moveTask(task.id, today.value, task.hourSlot)) {
                is TempoResult.Success -> _effects.send(HomeUiEffect.TaskMovedToToday)
                is TempoResult.Failure -> _effects.send(HomeUiEffect.ShowError(result.error))
            }
        }
    }

    private fun rollover(tasks: List<Task>) {
        viewModelScope.launch {
            when (val result = rolloverTasks(tasks, today.value)) {
                is TempoResult.Success -> {
                    if (result.value > 0) {
                        _effects.send(HomeUiEffect.TasksRolledOver(result.value))
                    }
                }

                is TempoResult.Failure -> _effects.send(HomeUiEffect.ShowError(result.error))
            }
        }
    }

    private fun prayerTimesFor(
        date: kotlinx.datetime.LocalDate,
        observeUserPreferences: ObserveUserPreferencesUseCase,
    ) = observeUserPreferences()
        .distinctUntilChanged { old, new ->
            old.prayerTimesEnabled == new.prayerTimesEnabled &&
                old.prayerLatitude == new.prayerLatitude &&
                old.prayerLongitude == new.prayerLongitude &&
                old.prayerCalculationMethod == new.prayerCalculationMethod
        }
        .flatMapLatest { preferences ->
            flow {
                val times = try {
                    getPrayerTimes(preferences, date)
                } catch (e: CancellationException) {
                    throw e
                } catch (_: Exception) {
                    null
                }
                emit(times)
            }
        }

    private fun Throwable.toStorageError(): TempoError =
        TempoError.Storage(message ?: "Unable to load your tasks", this)

    private companion object {
        const val STOP_TIMEOUT_MILLIS = 5_000L
        const val MIN_TICK_DELAY_MILLIS = 1_000L
    }
}
