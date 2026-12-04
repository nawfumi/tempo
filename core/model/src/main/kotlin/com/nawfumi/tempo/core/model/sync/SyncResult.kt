package com.nawfumi.tempo.core.model.sync

/** Result of a synchronization attempt. */
sealed interface SyncResult {
    data object Success : SyncResult

    data object NoChanges : SyncResult

    data class Failure(
        val message: String,
        val cause: Throwable? = null,
    ) : SyncResult
}
