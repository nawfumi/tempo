package com.nawfumi.tempo.core.ui.format

import android.text.format.DateFormat
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import kotlinx.datetime.Instant
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.atStartOfDayIn
import kotlinx.datetime.toLocalDateTime

// Formatting uses the platform's locale-aware patterns and the user's 12/24
// hour setting so dates and times read naturally in English and Bangla.

private fun dateCalendar(date: LocalDate, locale: Locale): Calendar =
    Calendar.getInstance(locale).apply {
        clear()
        set(date.year, date.monthNumber - 1, date.dayOfMonth, 12, 0, 0)
    }

private fun timeCalendar(hour: Int, minute: Int, locale: Locale): Calendar =
    Calendar.getInstance(locale).apply {
        clear()
        set(2000, Calendar.JANUARY, 1, hour, minute, 0)
    }

/** Formats an integer using the locale's digits, for example `৫` or `5`. */
fun formatLocalizedNumber(
    value: Int,
    locale: Locale = Locale.getDefault(),
): String = NumberFormat.getIntegerInstance(locale).format(value)

/**
 * Formats a completed/total pair using locale-aware digits, for example
 * `৩/৫` or `3/5`.
 */
fun formatLocalizedFraction(
    completed: Int,
    total: Int,
    locale: Locale = Locale.getDefault(),
): String = "${formatLocalizedNumber(completed, locale)}/${
    formatLocalizedNumber(total, locale)
}"

/** Formats a year and 1-based month using locale-aware month names. */
fun formatMonthYear(
    year: Int,
    month: Int,
    locale: Locale = Locale.getDefault(),
): String {
    val calendar = Calendar.getInstance(locale).apply {
        clear()
        set(year, month - 1, 1, 12, 0, 0)
    }
    val pattern = DateFormat.getBestDateTimePattern(locale, "yMMMM")
    return SimpleDateFormat(pattern, locale).format(calendar.time)
}

/** Formats a date using the locale's medium date pattern, for example `Jan 5, 2026`. */
fun formatMediumDate(
    date: LocalDate,
    locale: Locale = Locale.getDefault(),
): String {
    val pattern = DateFormat.getBestDateTimePattern(locale, "yMMMd")
    return SimpleDateFormat(pattern, locale).format(dateCalendar(date, locale).time)
}

/** Formats a date using the locale's short month-day pattern, for example `Jan 5`. */
fun formatShortDate(
    date: LocalDate,
    locale: Locale = Locale.getDefault(),
): String {
    val pattern = DateFormat.getBestDateTimePattern(locale, "MMMd")
    return SimpleDateFormat(pattern, locale).format(dateCalendar(date, locale).time)
}

/**
 * Formats an hour slot using the locale-aware clock style and the user's
 * 12/24 hour setting, for example `14:00` or `2:00 PM`.
 */
fun formatHourSlot(
    hour: Int,
    is24Hour: Boolean,
    locale: Locale = Locale.getDefault(),
): String {
    val skeleton = if (is24Hour) "Hm" else "hm"
    val pattern = DateFormat.getBestDateTimePattern(locale, skeleton)
    return SimpleDateFormat(pattern, locale).format(timeCalendar(hour, 0, locale).time)
}

/** Composable overload that respects the device's 12/24 hour setting. */
@Composable
fun formatHourSlot(hour: Int): String {
    val context = LocalContext.current
    return formatHourSlot(hour, DateFormat.is24HourFormat(context))
}

/** Formats a time of day using the locale-aware clock style and 12/24 hour setting. */
fun formatTimeOfDay(
    hour: Int,
    minute: Int,
    is24Hour: Boolean,
    locale: Locale = Locale.getDefault(),
): String {
    val skeleton = if (is24Hour) "Hm" else "hm"
    val pattern = DateFormat.getBestDateTimePattern(locale, skeleton)
    return SimpleDateFormat(pattern, locale).format(timeCalendar(hour, minute, locale).time)
}

/** Composable overload that respects the device's 12/24 hour setting. */
@Composable
fun formatTimeOfDay(hour: Int, minute: Int): String {
    val context = LocalContext.current
    return formatTimeOfDay(hour, minute, DateFormat.is24HourFormat(context))
}

/**
 * Converts a calendar date to the UTC-midnight epoch milliseconds expected by
 * the Material 3 date picker.
 */
fun LocalDate.toUtcEpochMillis(): Long =
    atStartOfDayIn(TimeZone.UTC).toEpochMilliseconds()

/** Converts date-picker epoch milliseconds back to a UTC calendar date. */
fun epochMillisToUtcLocalDate(epochMillis: Long): LocalDate =
    Instant.fromEpochMilliseconds(epochMillis).toLocalDateTime(TimeZone.UTC).date
