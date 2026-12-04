package com.nawfumi.tempo.core.common.time

import kotlinx.datetime.Clock
import kotlinx.datetime.Instant
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import org.junit.Assert.assertEquals
import org.junit.Test

class SystemTimeProviderTest {

    private val fixedInstant = Instant.parse("2026-12-05T23:30:00Z")

    private val fixedClock = object : Clock {
        override fun now(): Instant = fixedInstant
    }

    @Test
    fun `now returns the clock instant`() {
        val provider = SystemTimeProvider(fixedClock, TimeZone.UTC)

        assertEquals(fixedInstant, provider.now())
    }

    @Test
    fun `today uses the configured time zone`() {
        val provider = SystemTimeProvider(fixedClock, TimeZone.of("Asia/Dhaka"))

        assertEquals(LocalDate(2026, 12, 6), provider.today())
    }

    @Test
    fun `today in UTC differs from a time zone ahead of UTC`() {
        val provider = SystemTimeProvider(fixedClock, TimeZone.UTC)

        assertEquals(LocalDate(2026, 12, 5), provider.today())
    }
}
