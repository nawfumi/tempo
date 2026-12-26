package com.nawfumi.tempo.feature.schedule

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nawfumi.tempo.core.common.result.TempoError
import com.nawfumi.tempo.core.common.result.TempoResult
import com.nawfumi.tempo.core.common.time.TimeProvider
import com.nawfumi.tempo.core.domain.usecase.preferences.ObserveUserPreferencesUseCase
import com.nawfumi.tempo.core.domain.usecase.task.CompleteTaskUseCase
import com.nawfumi.tempo.core.domain.usecase.task.DeleteTaskUseCase
import com.nawfumi.tempo.core.domain.usecase.task.MoveTaskUseCase
import com.nawfumi.tempo.core.domain.usecase.task.ObserveDailyTasksUseCase
import com.nawfumi.tempo.core.domain.usecase.task.RestoreTaskUseCase
import com.nawfumi.tempo.core.model.preferences.UserPreferences
import com.nawfumi.tempo.core.model.task.Task
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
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
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.minus
import kotlinx.datetime.plus

/**
 * Owns the hourly schedule.
 *
 * Tasks come from [ObserveDailyTasksUseCase]; grouping into hour slots happens
 * here so the repository stays a plain task source. A lightweight ticker
 * updates the current hour and the remaining time every 30 seconds, but only
 * while the screen is subscribed. The ticker reads the system time zone on
 * every tick, so a time-zone or midnight change is picked up automatically.
 */
@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class ScheduleViewModel @Inject constructor(
    observeDailyTasks: ObserveDailyTasksUseCase,
    observeUserPreferences: ObserveUserPreferencesUseCase,
    private val completeTask: CompleteTaskUseCase,
    private val moveTask: MoveTaskUseCase,
    private val deleteTask: DeleteTaskUseCase,
    private val restoreTask: RestoreTaskUseCase,
    private val timeProvider: TimeProvider,
) : ViewModel() {

    // `null` means "follow the real today"; a concrete value pins the screen
    // to the day the user navigated to.
    private val viewingDate = MutableStateFlow<LocalDate?>(null)
    private val refreshTrigger = MutableStateFlow(0)

    // Read through nowLocal() so the initial snapshot honours the runtime
    // system zone instead of the zone captured when the app started.
    private val initialDate = timeProvider.nowLocal().date

    private val preferencesFlow: Flow<UserPreferences> = observeUserPreferences()
        .catch { /* Keep the defaults if preferences are unavailable. */ emit(UserPreferences()) }

    private val nowLocal: StateFlow<LocalDateTime> = flow {
        while (true) {
            emit(timeProvider.nowLocal())
            delay(TICK_INTERVAL_MILLIS)
        }
    }.stateIn(
        scope = viewModelScope,
        // No extra stop timeout here: `uiState` already owns the 5s timeout,
        // and a second stacked timeout would keep the ticker alive for 10s.
        // On re-subscription the upstream restarts and emits the current time
        // immediately, so there is no stale replay window.
        started = SharingStarted.WhileSubscribed(0),
        initialValue = timeProvider.nowLocal(),
    )

    val uiState: StateFlow<ScheduleUiState> = combine(
        viewingDate,
        nowLocal,
        refreshTrigger,
    ) { viewing, now, refresh ->
        (viewing ?: now.date) to refresh
    }
        .distinctUntilChanged()
        .flatMapLatest { (date, _) ->
            combine(
                nowLocal,
                preferencesFlow,
                observeDailyTasks(date),
            ) { now, preferences, tasks ->
                buildState(date, now, preferences, tasks)
            }.catch { throwable ->
                emit(
                    ScheduleUiState(
                        selectedDate = date,
                        today = timeProvider.nowLocal().date,
                        isLoading = false,
                        error = throwable.toStorageError(),
                    ),
                )
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = ScheduleUiState(
                selectedDate = initialDate,
                today = initialDate,
            ),
        )

    private val _effects = Channel<ScheduleUiEffect>(Channel.BUFFERED)
    val effects = _effects.receiveAsFlow()

    fun onEvent(event: ScheduleUiEvent) {
        when (event) {
            ScheduleUiEvent.PreviousDay -> shiftDay(days = -1)
            ScheduleUiEvent.NextDay -> shiftDay(days = 1)
            ScheduleUiEvent.SelectToday -> viewingDate.value = null
            is ScheduleUiEvent.SelectDate -> {
                // Selecting the real today keeps following the live date.
                val today = timeProvider.nowLocal().date
                viewingDate.value = event.date.takeUnless { it == today }
            }
            is ScheduleUiEvent.ToggleCompletion -> toggleCompletion(event.task)
            is ScheduleUiEvent.MoveToHour -> moveToHour(event.taskId, event.hour)
            is ScheduleUiEvent.Delete -> delete(event.task)
            is ScheduleUiEvent.Restore -> restore(event.task)
            ScheduleUiEvent.Retry -> refreshTrigger.update { it + 1 }
        }
    }

    private fun shiftDay(days: Int) {
        viewingDate.update { current ->
            val base = current ?: timeProvider.nowLocal().date
            if (days < 0) {
                base.minus(-days, DateTimeUnit.DAY)
            } else {
                base.plus(days, DateTimeUnit.DAY)
            }
        }
    }

    private fun toggleCompletion(task: Task) {
        viewModelScope.launch {
            when (val result = completeTask(task.id, completed = !task.isCompleted)) {
                is TempoResult.Success -> Unit
                is TempoResult.Failure -> _effects.send(ScheduleUiEffect.ShowError(result.error))
            }
        }
    }

    private fun moveToHour(taskId: String, hour: Int?) {
        val task = uiState.value.taskById(taskId) ?: return
        // Moving to the same slot is a no-op; avoid a redundant write.
        if (task.hourSlot == hour) return

        viewModelScope.launch {
            when (val result = moveTask(task.id, task.scheduledDate, hour)) {
                is TempoResult.Success -> Unit
                is TempoResult.Failure -> _effects.send(ScheduleUiEffect.ShowError(result.error))
            }
        }
    }

    private fun delete(task: Task) {
        viewModelScope.launch {
            when (val result = deleteTask(task.id)) {
                is TempoResult.Success -> _effects.send(ScheduleUiEffect.TaskDeleted(result.value))
                is TempoResult.Failure -> _effects.send(ScheduleUiEffect.ShowError(result.error))
            }
        }
    }

    private fun restore(task: Task) {
        viewModelScope.launch {
            when (val result = restoreTask(task)) {
                is TempoResult.Success -> _effects.send(ScheduleUiEffect.TaskRestored)
                is TempoResult.Failure -> _effects.send(ScheduleUiEffect.ShowError(result.error))
            }
        }
    }

    private fun buildState(
        date: LocalDate,
        now: LocalDateTime,
        preferences: UserPreferences,
        tasks: List<Task>,
    ): ScheduleUiState {
        val tasksByHour = tasks
            .filter { it.hourSlot != null }
            .groupBy { it.hourSlot as Int }
        val anytimeTasks = tasks.filter { it.hourSlot == null }

        // Configured hours plus any hour that still holds a task, so a
        // narrowed schedule range never hides already-scheduled work.
        val hours = (preferences.scheduleHourRange.toList() + tasksByHour.keys)
            .distinct()
            .sorted()
        val hourGroups = hours.map { hour ->
            ScheduleHourGroup(hour = hour, tasks = tasksByHour[hour].orEmpty())
        }

        val isToday = date == now.date
        return ScheduleUiState(
            selectedDate = date,
            today = now.date,
            hourRange = preferences.scheduleHourRange,
            anytimeTasks = anytimeTasks,
            hourGroups = hourGroups,
            currentHour = if (isToday) now.hour else null,
            minutesRemainingInHour = if (isToday) minutesRemainingInHour(now) else null,
            isLoading = false,
        )
    }

    private fun minutesRemainingInHour(now: LocalDateTime): Int {
        val secondsRemaining = SECONDS_PER_HOUR -
            now.minute * SECONDS_PER_MINUTE -
            now.second
        val minutes = (secondsRemaining + SECONDS_PER_MINUTE - 1) / SECONDS_PER_MINUTE
        return minutes.coerceIn(1, MINUTES_PER_HOUR)
    }

    private fun Throwable.toStorageError(): TempoError =
        TempoError.Storage(message.orEmpty(), this)

    private companion object {
        const val TICK_INTERVAL_MILLIS = 30_000L
        const val STOP_TIMEOUT_MILLIS = 5_000L
        const val SECONDS_PER_MINUTE = 60
        const val SECONDS_PER_HOUR = 3_600
        const val MINUTES_PER_HOUR = 60
    }
}
