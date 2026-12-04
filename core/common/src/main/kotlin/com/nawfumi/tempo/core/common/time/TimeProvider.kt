package com.nawfumi.tempo.core.common.time

import kotlinx.datetime.Clock
import kotlinx.datetime.Instant
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime

/**
 * Supplies the current time to business logic.
 *
 * Business rules must never read the system clock directly so that date and
 * time dependent behaviour stays deterministic in tests.
 *
 * The model intentionally uses `kotlinx-datetime` types (which are
 * multiplatform) instead of `java.time`, keeping the domain ready for a future
 * KMP migration.
 */
interface TimeProvider {
    /** The current instant. */
    fun now(): Instant

    /** The current calendar date in the user's time zone. */
    fun today(): LocalDate
}

/** Production implementation backed by the system clock and time zone. */
class SystemTimeProvider(
    private val clock: Clock = Clock.System,
    private val timeZone: TimeZone = TimeZone.currentSystemDefault(),
) : TimeProvider {

    override fun now(): Instant = clock.now()

    override fun today(): LocalDate = now().toLocalDateTime(timeZone).date
}
