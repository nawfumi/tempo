package com.nawfumi.tempo.core.model.prayer

import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime

/**
 * One day's calculated prayer times for a location and calculation method.
 *
 * The values are also persisted locally so the last result stays available
 * offline and across restarts.
 */
data class PrayerTimes(
    val date: LocalDate,
    val method: PrayerCalculationMethod,
    val location: PrayerLocation,
    /** UTC offset in seconds used when the times were calculated. */
    val utcOffsetSeconds: Int,
    val fajr: LocalTime,
    val sunrise: LocalTime,
    val dhuhr: LocalTime,
    val asr: LocalTime,
    val maghrib: LocalTime,
    val isha: LocalTime,
)

/** The daily prayers and the sunrise boundary, in display order. */
enum class PrayerName {
    FAJR,
    SUNRISE,
    DHUHR,
    ASR,
    MAGHRIB,
    ISHA,
}

/** Returns the calculated time for [name]. */
fun PrayerTimes.timeFor(name: PrayerName): LocalTime = when (name) {
    PrayerName.FAJR -> fajr
    PrayerName.SUNRISE -> sunrise
    PrayerName.DHUHR -> dhuhr
    PrayerName.ASR -> asr
    PrayerName.MAGHRIB -> maghrib
    PrayerName.ISHA -> isha
}
