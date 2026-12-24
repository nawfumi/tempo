package com.nawfumi.tempo.core.domain.prayer

import com.nawfumi.tempo.core.model.prayer.PrayerCalculationMethod
import com.nawfumi.tempo.core.model.prayer.PrayerLocation
import com.nawfumi.tempo.core.model.prayer.PrayerTimes
import javax.inject.Inject
import kotlin.math.abs
import kotlin.math.acos
import kotlin.math.asin
import kotlin.math.atan
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.tan
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.LocalTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.offsetAt
import kotlinx.datetime.toInstant

/**
 * Platform-independent solar prayer-time calculator.
 *
 * Uses solar declination and equation-of-time formulas so times can be
 * calculated offline from coordinates alone. No network or location lookup
 * happens here; the caller supplies a location and time zone.
 */
class PrayerTimeCalculator @Inject constructor() {

    fun calculate(
        date: LocalDate,
        location: PrayerLocation,
        method: PrayerCalculationMethod,
        timeZone: TimeZone,
    ): PrayerTimes {
        val params = method.parameters()
        val latitude = location.latitude
        val longitude = location.longitude
        val julianDay = julianDate(date.year, date.monthNumber, date.dayOfMonth)
        val declination = sunDeclination(julianDay)
        val equationOfTime = equationOfTime(julianDay)
        val noon = fixHour(12.0 - equationOfTime)
        val offsetSeconds = zoneOffsetSeconds(date, timeZone)
        val localOffsetHours = offsetSeconds / SECONDS_PER_HOUR - longitude / 15.0

        fun adjusted(hours: Double): LocalTime {
            val totalMinutes = (hours * 60.0).roundToInt()
            val normalized = ((totalMinutes % MINUTES_PER_DAY) + MINUTES_PER_DAY) % MINUTES_PER_DAY
            return LocalTime(hour = normalized / 60, minute = normalized % 60)
        }

        val sunriseSolar = sunAngleTime(SUN_ANGLE, noon, declination, latitude, ccw = true)
        val sunsetSolar = sunAngleTime(SUN_ANGLE, noon, declination, latitude, ccw = false)
        val nightHours = if (sunriseSolar != null && sunsetSolar != null) {
            fixHour(sunriseSolar + 24.0 - sunsetSolar)
        } else {
            DEFAULT_NIGHT_HOURS
        }

        val fajrSolar = sunAngleTime(params.fajrAngle, noon, declination, latitude, ccw = true)
            ?: ((sunriseSolar ?: noon) - nightHours * params.fajrAngle / 60.0)

        val ishaSolar = when {
            params.ishaIntervalMinutes != null -> {
                (sunsetSolar ?: noon) + params.ishaIntervalMinutes / 60.0
            }

            else -> {
                val ishaAngle = params.ishaAngle ?: DEFAULT_ISHA_ANGLE
                sunAngleTime(ishaAngle, noon, declination, latitude, ccw = false)
                    ?: ((sunsetSolar ?: noon) + nightHours * ishaAngle / 60.0)
            }
        }

        val asrAngle = -radToDeg(
            atan(
                1.0 / (
                    params.asrFactor +
                        tan(degToRad(abs(latitude - declination)))
                    ),
            ),
        )
        val asrSolar = sunAngleTime(asrAngle, noon, declination, latitude, ccw = false) ?: noon

        return PrayerTimes(
            date = date,
            method = method,
            location = location,
            utcOffsetSeconds = offsetSeconds,
            fajr = adjusted(fajrSolar + localOffsetHours),
            sunrise = adjusted((sunriseSolar ?: noon) + localOffsetHours),
            dhuhr = adjusted(noon + localOffsetHours),
            asr = adjusted(asrSolar + localOffsetHours),
            maghrib = adjusted((sunsetSolar ?: noon) + localOffsetHours),
            isha = adjusted(ishaSolar + localOffsetHours),
        )
    }

    private fun sunAngleTime(
        angleDegrees: Double,
        noon: Double,
        declination: Double,
        latitude: Double,
        ccw: Boolean,
    ): Double? {
        val denominator = cosDeg(declination) * cosDeg(latitude)
        if (abs(denominator) < 0.000001) return null
        val cosH = (
            -sinDeg(angleDegrees) -
                sinDeg(declination) * sinDeg(latitude)
            ) / denominator
        if (cosH < -1.0 || cosH > 1.0) return null
        val hours = radToDeg(acos(cosH)) / 15.0
        return noon + if (ccw) -hours else hours
    }

    private fun sunDeclination(julianDay: Double): Double {
        val days = julianDay - J2000
        val meanAnomaly = fixAngle(357.529 + 0.98560028 * days)
        val meanLongitude = fixAngle(280.459 + 0.98564736 * days)
        val eclipticLongitude = fixAngle(
            meanLongitude +
                1.915 * sinDeg(meanAnomaly) +
                0.020 * sinDeg(2.0 * meanAnomaly),
        )
        val obliquity = 23.439 - 0.00000036 * days
        return radToDeg(asin(sinDeg(obliquity) * sinDeg(eclipticLongitude)))
    }

    private fun equationOfTime(julianDay: Double): Double {
        val days = julianDay - J2000
        val meanAnomaly = fixAngle(357.529 + 0.98560028 * days)
        val meanLongitude = fixAngle(280.459 + 0.98564736 * days)
        val eclipticLongitude = fixAngle(
            meanLongitude +
                1.915 * sinDeg(meanAnomaly) +
                0.020 * sinDeg(2.0 * meanAnomaly),
        )
        val obliquity = 23.439 - 0.00000036 * days
        val rightAscension = radToDeg(
            atan2(
                cosDeg(obliquity) * sinDeg(eclipticLongitude),
                cosDeg(eclipticLongitude),
            ),
        ) / 15.0
        return meanLongitude / 15.0 - fixHour(rightAscension)
    }

    private fun zoneOffsetSeconds(date: LocalDate, timeZone: TimeZone): Int {
        val noon = LocalDateTime(date, LocalTime(12, 0)).toInstant(timeZone)
        return timeZone.offsetAt(noon).totalSeconds
    }

    private fun julianDate(year: Int, month: Int, day: Int): Double {
        var adjustedYear = year
        var adjustedMonth = month
        if (adjustedMonth <= 2) {
            adjustedYear -= 1
            adjustedMonth += 12
        }
        val a = floor(adjustedYear / 100.0)
        val b = 2.0 - a + floor(a / 4.0)
        return floor(365.25 * (adjustedYear + 4716)) +
            floor(30.6001 * (adjustedMonth + 1)) +
            day +
            b -
            1524.5
    }

    private fun PrayerCalculationMethod.parameters(): MethodParameters = when (this) {
        PrayerCalculationMethod.MUSLIM_WORLD_LEAGUE ->
            MethodParameters(fajrAngle = 18.0, ishaAngle = 17.0, asrFactor = 1.0)

        PrayerCalculationMethod.ISNA ->
            MethodParameters(fajrAngle = 15.0, ishaAngle = 15.0, asrFactor = 1.0)

        PrayerCalculationMethod.EGYPTIAN ->
            MethodParameters(fajrAngle = 19.5, ishaAngle = 17.5, asrFactor = 1.0)

        PrayerCalculationMethod.KARACHI ->
            MethodParameters(fajrAngle = 18.0, ishaAngle = 18.0, asrFactor = 2.0)

        PrayerCalculationMethod.MAKKAH ->
            MethodParameters(
                fajrAngle = 18.5,
                ishaAngle = null,
                ishaIntervalMinutes = 90,
                asrFactor = 1.0,
            )

        PrayerCalculationMethod.DUBAI ->
            MethodParameters(fajrAngle = 18.2, ishaAngle = 18.2, asrFactor = 1.0)

        PrayerCalculationMethod.SINGAPORE ->
            MethodParameters(fajrAngle = 20.0, ishaAngle = 18.0, asrFactor = 1.0)

        PrayerCalculationMethod.TURKEY ->
            MethodParameters(fajrAngle = 18.0, ishaAngle = 17.0, asrFactor = 1.0)
    }

    private data class MethodParameters(
        val fajrAngle: Double,
        val ishaAngle: Double?,
        val ishaIntervalMinutes: Int? = null,
        val asrFactor: Double,
    )

    private companion object {
        const val J2000 = 2451545.0
        const val SUN_ANGLE = 0.833
        const val DEFAULT_ISHA_ANGLE = 17.0
        const val DEFAULT_NIGHT_HOURS = 12.0
        const val MINUTES_PER_DAY = 24 * 60
        const val SECONDS_PER_HOUR = 3600.0
        const val DEG_TO_RAD = Math.PI / 180.0
        const val RAD_TO_DEG = 180.0 / Math.PI

        fun degToRad(degrees: Double): Double = degrees * DEG_TO_RAD
        fun radToDeg(radians: Double): Double = radians * RAD_TO_DEG
        fun sinDeg(degrees: Double): Double = sin(degToRad(degrees))
        fun cosDeg(degrees: Double): Double = cos(degToRad(degrees))

        fun fixAngle(angle: Double): Double = fix(angle, 360.0)
        fun fixHour(hour: Double): Double = fix(hour, 24.0)
        fun fix(value: Double, range: Double): Double {
            val wrapped = value - range * floor(value / range)
            return if (wrapped < 0.0) wrapped + range else wrapped
        }
    }
}
