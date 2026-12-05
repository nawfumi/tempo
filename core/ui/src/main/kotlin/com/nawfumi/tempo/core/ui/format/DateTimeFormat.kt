package com.nawfumi.tempo.core.ui.format

import kotlinx.datetime.Instant
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.atStartOfDayIn
import kotlinx.datetime.toLocalDateTime

// Localization is deferred to Phase 9; these helpers keep a single, consistent
// presentation format in the meantime and avoid each feature inventing its own.

private val monthAbbreviations = listOf(
    "Jan", "Feb", "Mar", "Apr", "May", "Jun",
    "Jul", "Aug", "Sep", "Oct", "Nov", "Dec",
)

private val monthNames = listOf(
    "January", "February", "March", "April", "May", "June",
    "July", "August", "September", "October", "November", "December",
)

/** Formats a year and 1-based month as `January 2026`. */
fun formatMonthYear(year: Int, month: Int): String = "${monthNames[month - 1]} $year"

/** Formats a date as `Jan 5, 2026`. */
fun formatMediumDate(date: LocalDate): String =
    "${monthAbbreviations[date.monthNumber - 1]} ${date.dayOfMonth}, ${date.year}"

/** Formats a date as `Jan 5`. */
fun formatShortDate(date: LocalDate): String =
    "${monthAbbreviations[date.monthNumber - 1]} ${date.dayOfMonth}"

/** Formats an hour slot in 24-hour notation, for example `14:00`. */
fun formatHourSlot(hour: Int): String = hour.toString().padStart(2, '0') + ":00"

/**
 * Converts a calendar date to the UTC-midnight epoch milliseconds expected by
 * the Material 3 date picker.
 */
fun LocalDate.toUtcEpochMillis(): Long =
    atStartOfDayIn(TimeZone.UTC).toEpochMilliseconds()

/** Converts date-picker epoch milliseconds back to a UTC calendar date. */
fun epochMillisToUtcLocalDate(epochMillis: Long): LocalDate =
    Instant.fromEpochMilliseconds(epochMillis).toLocalDateTime(TimeZone.UTC).date
