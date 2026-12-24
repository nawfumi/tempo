package com.nawfumi.tempo.data.repository

import com.nawfumi.tempo.core.common.dispatchers.DispatcherProvider
import com.nawfumi.tempo.core.database.dao.TaskDao
import com.nawfumi.tempo.core.domain.reminder.ReminderSync
import com.nawfumi.tempo.core.domain.repository.TaskRepository
import com.nawfumi.tempo.core.domain.widget.TaskWidgetUpdater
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

/**
 * Room-backed implementation of [TaskRepository].
 *
 * Every write also refreshes the platform reminder for the affected task, so
 * editing, completing, deleting or restoring a task can never leave a stale
 * alarm behind.
 */
class TaskRepositoryImpl @Inject constructor(
    private val taskDao: TaskDao,
    private val reminderSync: ReminderSync,
    private val widgetUpdater: TaskWidgetUpdater,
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

    override suspend fun getUnfinishedTasks(before: LocalDate): List<Task> =
        withContext(dispatcherProvider.io) {
            taskDao.getUnfinishedBefore(before).map { it.toDomain() }
        }

    override suspend fun getTasksWithReminders(): List<Task> =
        withContext(dispatcherProvider.io) {
            taskDao.getTasksWithReminders().map { it.toDomain() }
        }

    override suspend fun upsertTask(task: Task) {
        withContext(dispatcherProvider.io) {
            taskDao.upsert(task.toEntity())
            reminderSync.syncTask(task)
            widgetUpdater.requestUpdate()
        }
    }

    override suspend fun upsertTasks(tasks: List<Task>) {
        if (tasks.isEmpty()) return
        withContext(dispatcherProvider.io) {
            taskDao.upsertAll(tasks.map { it.toEntity() })
            tasks.forEach { reminderSync.syncTask(it) }
            widgetUpdater.requestUpdate()
        }
    }

    override suspend fun insertTaskIfAbsent(task: Task): Boolean =
        withContext(dispatcherProvider.io) {
            val rowId = taskDao.insertIgnore(task.toEntity())
            val inserted = rowId != -1L
            if (inserted) {
                reminderSync.syncTask(task)
                widgetUpdater.requestUpdate()
            }
            inserted
        }

    override suspend fun deleteTask(id: String, deletedAt: Instant) =
        withContext(dispatcherProvider.io) {
            taskDao.tombstone(id, deletedAt)
            reminderSync.cancelTask(id)
            widgetUpdater.requestUpdate()
        }

    override suspend fun deleteRecurrenceOccurrencesAfter(
        recurrenceId: String,
        afterDate: LocalDate,
        deletedAt: Instant,
    ) = withContext(dispatcherProvider.io) {
        val affected = taskDao.getRecurrenceOccurrenceIdsAfter(recurrenceId, afterDate)
        taskDao.tombstoneRecurrenceAfter(recurrenceId, afterDate, deletedAt)
        affected.forEach { reminderSync.cancelTask(it) }
        widgetUpdater.requestUpdate()
    }
}
