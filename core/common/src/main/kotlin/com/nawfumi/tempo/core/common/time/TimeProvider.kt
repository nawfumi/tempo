package com.nawfumi.tempo.core.common.time

import kotlinx.datetime.Clock
import kotlinx.datetime.Instant
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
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

    /**
     * The current local date and time in [zone].
     *
     * The zone defaults to `TimeZone.currentSystemDefault()` and is read on
     * every call, so long-lived callers observe runtime time-zone changes
     * instead of a zone captured at startup.
     */
    fun nowLocal(zone: TimeZone = TimeZone.currentSystemDefault()): LocalDateTime =
        now().toLocalDateTime(zone)
}

/** Production implementation backed by the system clock and time zone. */
class SystemTimeProvider(
    private val clock: Clock = Clock.System,
    private val timeZone: TimeZone? = null,
) : TimeProvider {

    override fun now(): Instant = clock.now()

    override fun today(): LocalDate =
        now().toLocalDateTime(timeZone ?: TimeZone.currentSystemDefault()).date
}
