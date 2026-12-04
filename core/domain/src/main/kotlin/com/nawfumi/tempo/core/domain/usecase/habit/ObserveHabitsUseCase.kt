package com.nawfumi.tempo.core.domain.usecase.habit

import com.nawfumi.tempo.core.domain.repository.HabitRepository
import com.nawfumi.tempo.core.model.habit.Habit
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

/** Observes active habits. */
class ObserveHabitsUseCase @Inject constructor(
    private val habitRepository: HabitRepository,
) {
    operator fun invoke(): Flow<List<Habit>> = habitRepository.observeHabits()
}
