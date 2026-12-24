package com.nawfumi.tempo.data.repository

import com.nawfumi.tempo.core.common.dispatchers.DispatcherProvider
import com.nawfumi.tempo.core.database.dao.RecurringTaskDao
import com.nawfumi.tempo.core.domain.repository.RecurringTaskRepository
import com.nawfumi.tempo.core.model.recurrence.RecurringTask
import com.nawfumi.tempo.data.mapper.toDomain
import com.nawfumi.tempo.data.mapper.toEntity
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import kotlinx.datetime.Instant

/** Room-backed implementation of [RecurringTaskRepository]. */
class RecurringTaskRepositoryImpl @Inject constructor(
    private val recurringTaskDao: RecurringTaskDao,
    private val dispatcherProvider: DispatcherProvider,
) : RecurringTaskRepository {

    override fun observeDefinitions(): Flow<List<RecurringTask>> =
        recurringTaskDao.observeActive()
            .map { entities -> entities.map { it.toDomain() } }
            .flowOn(dispatcherProvider.io)

    override suspend fun getActiveDefinitions(): List<RecurringTask> =
        withContext(dispatcherProvider.io) {
            recurringTaskDao.getActive().map { it.toDomain() }
        }

    override suspend fun getDefinition(id: String): RecurringTask? =
        withContext(dispatcherProvider.io) {
            recurringTaskDao.getById(id)?.toDomain()
        }

    override suspend fun upsertDefinition(definition: RecurringTask) =
        withContext(dispatcherProvider.io) {
            recurringTaskDao.upsert(definition.toEntity())
        }

    override suspend fun deleteDefinition(id: String, deletedAt: Instant) =
        withContext(dispatcherProvider.io) {
            recurringTaskDao.tombstone(id, deletedAt)
        }
}
