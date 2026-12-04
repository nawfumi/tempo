package com.nawfumi.tempo.core.domain.repository

import com.nawfumi.tempo.core.model.sync.SyncResult
import com.nawfumi.tempo.core.model.sync.SyncStatus

/**
 * Synchronization boundary.
 *
 * The implementation (Google Drive) arrives in Phase 8; only the contract is
 * defined here so the domain stays independent of platform APIs.
 */
interface SyncRepository {
    suspend fun sync(): SyncResult

    suspend fun getSyncStatus(): SyncStatus
}
