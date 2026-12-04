package com.nawfumi.tempo.data.repository

import com.nawfumi.tempo.core.common.dispatchers.DispatcherProvider
import com.nawfumi.tempo.core.database.dao.TaskDao
import com.nawfumi.tempo.core.domain.repository.TaskRepository
import com.nawfumi.tempo.core.model.task.Task
import com.nawfumi.tempo.data.mapper.toDomain
import com.nawfumi.tempo.data.mapper.toEntity
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import kotlinx.datetime.Instant
import kotlinx.datetime.LocalDate

/** Room-backed implementation of [TaskRepository]. */
class TaskRepositoryImpl @Inject constructor(
    private val taskDao: TaskDao,
    private val dispatcherProvider: DispatcherProvider,
) : TaskRepository {

    override fun observeTasks(date: LocalDate): Flow<List<Task>> =
        taskDao.observeTasksForDate(date)
            .map { entities -> entities.map { it.toDomain() } }
            .flowOn(dispatcherProvider.io)

    override fun observeUnfinishedTasks(before: LocalDate): Flow<List<Task>> =
        taskDao.observeUnfinishedBefore(before)
            .map { entities -> entities.map { it.toDomain() } }
            .flowOn(dispatcherProvider.io)

    override fun observeTasksBetween(
        start: LocalDate,
        endInclusive: LocalDate,
    ): Flow<List<Task>> =
        taskDao.observeBetween(start, endInclusive)
            .map { entities -> entities.map { it.toDomain() } }
            .flowOn(dispatcherProvider.io)

    override suspend fun getTask(id: String): Task? = withContext(dispatcherProvider.io) {
        taskDao.getById(id)?.toDomain()
    }

    override suspend fun upsertTask(task: Task) = withContext(dispatcherProvider.io) {
        taskDao.upsert(task.toEntity())
    }

    override suspend fun deleteTask(id: String, deletedAt: Instant) =
        withContext(dispatcherProvider.io) {
            taskDao.tombstone(id, deletedAt)
        }
}
