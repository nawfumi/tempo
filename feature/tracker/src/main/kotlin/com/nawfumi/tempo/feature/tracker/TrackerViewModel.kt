package com.nawfumi.tempo.feature.tracker

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nawfumi.tempo.core.common.result.TempoError
import com.nawfumi.tempo.core.common.result.TempoResult
import com.nawfumi.tempo.core.common.time.TimeProvider
import com.nawfumi.tempo.core.domain.usecase.habit.AddHabitUseCase
import com.nawfumi.tempo.core.domain.usecase.habit.DeleteHabitUseCase
import com.nawfumi.tempo.core.domain.usecase.habit.ObserveHabitsUseCase
import com.nawfumi.tempo.core.domain.usecase.habit.ObserveMonthlyHabitLogsUseCase
import com.nawfumi.tempo.core.domain.usecase.habit.RenameHabitUseCase
import com.nawfumi.tempo.core.domain.usecase.habit.RestoreHabitUseCase
import com.nawfumi.tempo.core.domain.usecase.habit.SetHabitReminderUseCase
import com.nawfumi.tempo.core.domain.usecase.habit.UpdateHabitStatusUseCase
import com.nawfumi.tempo.core.model.habit.Habit
import com.nawfumi.tempo.core.model.habit.HabitStatus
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
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.datetime.LocalDate

/**
 * Owns the monthly tracker state.
 *
 * The selected month and a retry trigger drive a `flatMapLatest` subscription
 * that observes the habit list together with only the selected month's logs.
 * Changing the month swaps the log query instead of filtering a larger stream,
 * and every mutation is persisted through a use case immediately.
 */
@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class TrackerViewModel @Inject constructor(
    observeHabits: ObserveHabitsUseCase,
    observeMonthlyHabitLogs: ObserveMonthlyHabitLogsUseCase,
    private val addHabit: AddHabitUseCase,
    private val renameHabit: RenameHabitUseCase,
    private val deleteHabit: DeleteHabitUseCase,
    private val restoreHabit: RestoreHabitUseCase,
    private val updateHabitStatus: UpdateHabitStatusUseCase,
    private val setHabitReminder: SetHabitReminderUseCase,
    timeProvider: TimeProvider,
) : ViewModel() {

    // The tracker keeps the date it opened on for its future-day guard.
    // Home and Progress follow a live date; the tracker can adopt the same
    // ticker in a later refinement without changing persistence.
    private val today = timeProvider.today()
    private val currentMonth = TrackerMonth.from(today)
    private val selectedMonth = MutableStateFlow(currentMonth)
    private val refreshTrigger = MutableStateFlow(0)

    // Serializes status writes and remembers the optimistic state so two rapid
    // taps advance two steps instead of both reading the same stale value.
    private val statusUpdatesMutex = Mutex()
    private val optimisticStatuses = mutableMapOf<Pair<String, LocalDate>, HabitStatus>()

    val uiState: StateFlow<TrackerUiState> = combine(selectedMonth, refreshTrigger) { month, _ ->
        month
    }
        .flatMapLatest { month ->
            combine(
                observeHabits(),
                observeMonthlyHabitLogs(month.year, month.month),
            ) { habits, logs ->
                TrackerUiState(
                    month = month,
                    today = today,
                    habits = habits,
                    logsByHabit = logs
                        .groupBy { it.habitId }
                        .mapValues { (_, habitLogs) ->
                            habitLogs.associate { it.date to it.status }
                        },
                    isLoading = false,
                )
            }.catch { throwable ->
                emit(
                    TrackerUiState(
                        month = month,
                        today = today,
                        isLoading = false,
                        error = throwable.toStorageError(),
                    ),
                )
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = TrackerUiState(month = currentMonth, today = today),
        )

    private val _effects = Channel<TrackerUiEffect>(Channel.BUFFERED)
    val effects = _effects.receiveAsFlow()

    fun onEvent(event: TrackerUiEvent) {
        when (event) {
            TrackerUiEvent.PreviousMonth -> selectedMonth.update { it.previous() }
            TrackerUiEvent.NextMonth -> selectedMonth.update { month ->
                if (month < currentMonth) month.next() else month
            }

            is TrackerUiEvent.AddHabit -> add(event.name)
            is TrackerUiEvent.RenameHabit -> rename(event.habit, event.name)
            is TrackerUiEvent.DeleteHabit -> delete(event.habit)
            is TrackerUiEvent.RestoreHabit -> restore(event.habit)
            is TrackerUiEvent.SetReminder -> setReminder(event.habit, event.hour, event.minute)
            is TrackerUiEvent.CycleStatus -> cycleStatus(event.habit, event.date)
            TrackerUiEvent.Retry -> refreshTrigger.update { it + 1 }
        }
    }

    private fun add(name: String) {
        viewModelScope.launch {
            when (val result = addHabit(name)) {
                is TempoResult.Success -> _effects.send(TrackerUiEffect.HabitAdded)
                is TempoResult.Failure -> _effects.send(TrackerUiEffect.ShowError(result.error))
            }
        }
    }

    private fun rename(habit: Habit, name: String) {
        val trimmedName = name.trim()
        // Avoid a redundant write and a misleading confirmation when the name
        // did not actually change.
        if (trimmedName == habit.name) return

        viewModelScope.launch {
            when (val result = renameHabit(habit.id, trimmedName)) {
                is TempoResult.Success -> _effects.send(TrackerUiEffect.HabitRenamed)
                is TempoResult.Failure -> _effects.send(TrackerUiEffect.ShowError(result.error))
            }
        }
    }

    private fun delete(habit: Habit) {
        viewModelScope.launch {
            when (val result = deleteHabit(habit.id)) {
                is TempoResult.Success -> _effects.send(TrackerUiEffect.HabitDeleted(result.value))
                is TempoResult.Failure -> _effects.send(TrackerUiEffect.ShowError(result.error))
            }
        }
    }

    private fun restore(habit: Habit) {
        viewModelScope.launch {
            when (val result = restoreHabit(habit)) {
                is TempoResult.Success -> _effects.send(TrackerUiEffect.HabitRestored)
                is TempoResult.Failure -> _effects.send(TrackerUiEffect.ShowError(result.error))
            }
        }
    }

    private fun setReminder(habit: Habit, hour: Int?, minute: Int) {
        viewModelScope.launch {
            when (val result = setHabitReminder(habit.id, hour, minute)) {
                is TempoResult.Success -> _effects.send(TrackerUiEffect.HabitReminderUpdated)
                is TempoResult.Failure -> _effects.send(TrackerUiEffect.ShowError(result.error))
            }
        }
    }

    private fun cycleStatus(habit: Habit, date: LocalDate) {
        // Future days cannot be marked yet; the grid also disables them.
        if (date > today) return

        viewModelScope.launch {
            statusUpdatesMutex.withLock {
                val key = habit.id to date
                val current = optimisticStatuses[key]
                    ?: uiState.value.statusFor(habit.id, date)
                val nextStatus = when (current) {
                    HabitStatus.NONE -> HabitStatus.COMPLETED
                    HabitStatus.COMPLETED -> HabitStatus.MISSED
                    HabitStatus.MISSED -> HabitStatus.NONE
                }
                optimisticStatuses[key] = nextStatus

                when (val result = updateHabitStatus(habit.id, date, nextStatus)) {
                    is TempoResult.Success -> Unit
                    is TempoResult.Failure -> {
                        // Roll back the optimistic value so the next tap starts
                        // from the persisted state again.
                        optimisticStatuses.remove(key)
                        _effects.send(TrackerUiEffect.ShowError(result.error))
                    }
                }
            }
        }
    }

    private fun Throwable.toStorageError(): TempoError =
        TempoError.Storage(message.orEmpty(), this)

    private companion object {
        const val STOP_TIMEOUT_MILLIS = 5_000L
    }
}
