package com.nawfumi.tempo.feature.progress

import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.minus
import kotlinx.datetime.plus

/**
 * A calendar month shown by the progress screen.
 *
 * Month lengths and leap years are derived from the calendar rather than
 * hard-coded, mirroring the tracker so both screens agree on month boundaries.
 */
data class ProgressMonth(
    val year: Int,
    val month: Int,
) : Comparable<ProgressMonth> {

    init {
        require(month in 1..12) { "month must be in 1..12, was $month" }
    }

    /** First day of the month. */
    val start: LocalDate get() = LocalDate(year, month, 1)

    /** Last day of the month, inclusive. */
    val endInclusive: LocalDate
        get() = start.plus(1, DateTimeUnit.MONTH).minus(1, DateTimeUnit.DAY)

    /** The month before this one, rolling over into the previous year. */
    fun previous(): ProgressMonth =
        if (month == 1) ProgressMonth(year - 1, 12) else ProgressMonth(year, month - 1)

    /** The month after this one, rolling over into the next year. */
    fun next(): ProgressMonth =
        if (month == 12) ProgressMonth(year + 1, 1) else ProgressMonth(year, month + 1)

    override fun compareTo(other: ProgressMonth): Int =
        compareValuesBy(this, other, { it.year }, { it.month })

    companion object {
        /** The month that contains [date]. */
        fun from(date: LocalDate): ProgressMonth = ProgressMonth(date.year, date.monthNumber)
    }
}
