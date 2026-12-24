package com.nawfumi.tempo.data.repository

import com.nawfumi.tempo.core.common.dispatchers.DispatcherProvider
import com.nawfumi.tempo.core.database.dao.HabitDao
import com.nawfumi.tempo.core.domain.reminder.ReminderSync
import com.nawfumi.tempo.core.domain.repository.HabitRepository
import com.nawfumi.tempo.core.model.habit.Habit
import com.nawfumi.tempo.data.mapper.toDomain
import com.nawfumi.tempo.data.mapper.toEntity
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import kotlinx.datetime.Instant

/** Room-backed implementation of [HabitRepository]. */
class HabitRepositoryImpl @Inject constructor(
    private val habitDao: HabitDao,
    private val reminderSync: ReminderSync,
    private val dispatcherProvider: DispatcherProvider,
) : HabitRepository {

    override fun observeHabits(): Flow<List<Habit>> =
        habitDao.observeHabits()
            .map { entities -> entities.map { it.toDomain() } }
            .flowOn(dispatcherProvider.io)

    override suspend fun getHabit(id: String): Habit? = withContext(dispatcherProvider.io) {
        habitDao.getById(id)?.toDomain()
    }

    override suspend fun getHabitsWithReminders(): List<Habit> =
        withContext(dispatcherProvider.io) {
            habitDao.getHabitsWithReminders().map { it.toDomain() }
        }

    override suspend fun upsertHabit(habit: Habit) {
        withContext(dispatcherProvider.io) {
            habitDao.upsert(habit.toEntity())
            reminderSync.syncHabit(habit)
        }
    }

    override suspend fun deleteHabit(id: String, deletedAt: Instant) =
        withContext(dispatcherProvider.io) {
            habitDao.tombstone(id, deletedAt)
            reminderSync.cancelHabit(id)
        }
}
