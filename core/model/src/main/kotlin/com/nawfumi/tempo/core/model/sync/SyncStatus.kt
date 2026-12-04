package com.nawfumi.tempo.core.model.sync

/** Synchronization state of a locally stored record. */
enum class SyncStatus {
    /** Changed locally and not uploaded yet. */
    PENDING,

    /** Matches the last uploaded version. */
    SYNCED,

    /** A remote edit conflicts with a local edit. */
    CONFLICT,
}
