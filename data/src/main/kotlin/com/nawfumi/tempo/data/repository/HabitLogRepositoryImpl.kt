package com.nawfumi.tempo.data.repository

import com.nawfumi.tempo.core.common.dispatchers.DispatcherProvider
import com.nawfumi.tempo.core.database.dao.HabitLogDao
import com.nawfumi.tempo.core.domain.repository.HabitLogRepository
import com.nawfumi.tempo.core.model.habit.HabitLog
import com.nawfumi.tempo.data.mapper.toDomain
import com.nawfumi.tempo.data.mapper.toEntity
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import kotlinx.datetime.LocalDate

/** Room-backed implementation of [HabitLogRepository]. */
class HabitLogRepositoryImpl @Inject constructor(
    private val habitLogDao: HabitLogDao,
    private val dispatcherProvider: DispatcherProvider,
) : HabitLogRepository {

    override fun observeLogsBetween(
        start: LocalDate,
        endInclusive: LocalDate,
    ): Flow<List<HabitLog>> =
        habitLogDao.observeBetween(start, endInclusive)
            .map { entities -> entities.map { it.toDomain() } }
            .flowOn(dispatcherProvider.io)

    override fun observeLogsForHabit(habitId: String): Flow<List<HabitLog>> =
        habitLogDao.observeForHabit(habitId)
            .map { entities -> entities.map { it.toDomain() } }
            .flowOn(dispatcherProvider.io)

    override suspend fun getLog(habitId: String, date: LocalDate): HabitLog? =
        withContext(dispatcherProvider.io) {
            habitLogDao.getForDate(habitId, date)?.toDomain()
        }

    override suspend fun upsertLog(log: HabitLog): HabitLog =
        withContext(dispatcherProvider.io) {
            habitLogDao.upsertByHabitAndDate(log.toEntity()).toDomain()
        }
}
