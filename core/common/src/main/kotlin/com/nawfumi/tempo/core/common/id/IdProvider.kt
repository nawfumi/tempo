package com.nawfumi.tempo.core.common.id

import java.util.UUID

/**
 * Generates stable identifiers for new records.
 *
 * Injected instead of calling [UUID] directly so tests can use deterministic
 * identifiers and a future multiplatform target can swap the implementation.
 */
fun interface IdProvider {
    fun newId(): String
}

/** Production implementation backed by random UUIDs. */
class UuidProvider : IdProvider {
    override fun newId(): String = UUID.randomUUID().toString()
}
