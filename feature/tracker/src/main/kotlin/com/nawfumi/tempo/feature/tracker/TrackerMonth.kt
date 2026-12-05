package com.nawfumi.tempo.feature.tracker

import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.minus
import kotlinx.datetime.plus

/**
 * A calendar month shown by the tracker.
 *
 * Month lengths and leap years are derived from the calendar itself, so the
 * tracker never hard-codes 28/29/30/31-day assumptions.
 */
data class TrackerMonth(
    val year: Int,
    val month: Int,
) : Comparable<TrackerMonth> {

    init {
        require(month in 1..12) { "month must be in 1..12, was $month" }
    }

    /** First day of the month. */
    val start: LocalDate get() = LocalDate(year, month, 1)

    /** Last day of the month, inclusive. */
    val endInclusive: LocalDate
        get() = start.plus(1, DateTimeUnit.MONTH).minus(1, DateTimeUnit.DAY)

    /** Number of days in the month (28–31, leap years included). */
    val dayCount: Int get() = endInclusive.dayOfMonth

    /** Every day in the month, in order. */
    val days: List<LocalDate>
        get() = (1..dayCount).map { day -> LocalDate(year, month, day) }

    /** The month before this one, rolling over into the previous year. */
    fun previous(): TrackerMonth =
        if (month == 1) TrackerMonth(year - 1, 12) else TrackerMonth(year, month - 1)

    /** The month after this one, rolling over into the next year. */
    fun next(): TrackerMonth =
        if (month == 12) TrackerMonth(year + 1, 1) else TrackerMonth(year, month + 1)

    override fun compareTo(other: TrackerMonth): Int =
        compareValuesBy(this, other, { it.year }, { it.month })

    companion object {
        /** The month that contains [date]. */
        fun from(date: LocalDate): TrackerMonth = TrackerMonth(date.year, date.monthNumber)
    }
}
