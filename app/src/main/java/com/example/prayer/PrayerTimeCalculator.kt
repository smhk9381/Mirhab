package com.example.prayer

import com.example.data.model.AsrMadhab
import com.example.data.model.CalculationMethod
import com.example.data.model.DailyPrayerTimes
import java.util.Calendar
import java.util.TimeZone
import kotlin.math.PI
import kotlin.math.acos
import kotlin.math.asin
import kotlin.math.atan
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.sin
import kotlin.math.tan

object PrayerTimeCalculator {

    private const val KAABA_LAT = 21.422487
    private const val KAABA_LON = 39.826206

    fun epochDayFor(calendar: Calendar = Calendar.getInstance()): Long {
        val local = Calendar.getInstance(calendar.timeZone).apply {
            timeInMillis = calendar.timeInMillis
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val offsetMillis = local.timeZone.getOffset(local.timeInMillis)
        return floor((local.timeInMillis + offsetMillis) / 86_400_000.0).toLong()
    }

    fun calculateForDate(
        year: Int,
        monthZeroBased: Int,
        dayOfMonth: Int,
        latitude: Double,
        longitude: Double,
        method: CalculationMethod,
        madhab: AsrMadhab,
        timeZone: TimeZone = TimeZone.getDefault()
    ): DailyPrayerTimes {
        val midnight = Calendar.getInstance(timeZone).apply {
            set(Calendar.YEAR, year)
            set(Calendar.MONTH, monthZeroBased)
            set(Calendar.DAY_OF_MONTH, dayOfMonth)
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val tzHours = timeZone.getOffset(midnight.timeInMillis) / 3_600_000.0
        val jd = julianDate(year, monthZeroBased + 1, dayOfMonth) - longitude / (15.0 * 24.0)

        val d = jd - 2451545.0
        val g = fixAngle(357.529 + 0.98560028 * d)
        val q = fixAngle(280.459 + 0.98564736 * d)
        val l = fixAngle(q + 1.915 * sinDeg(g) + 0.020 * sinDeg(2.0 * g))
        val e = 23.439 - 0.00000036 * d
        val ra = radToDeg(atan2(cosDeg(e) * sinDeg(l), cosDeg(l))) / 15.0
        val eqT = q / 15.0 - fixHour(ra)
        val decl = radToDeg(asin(sinDeg(e) * sinDeg(l)))

        val dhuhrHours = fixHour(12.0 + tzHours - longitude / 15.0 - eqT)

        val sunriseDiff = hourAngleDiff(latitude, decl, 0.8333)
        val sunriseHours = dhuhrHours - sunriseDiff
        val sunsetHours = dhuhrHours + sunriseDiff

        val fajrHours = dhuhrHours - hourAngleDiff(latitude, decl, method.fajrAngle)
        val asrAngle = -radToDeg(atan(1.0 / (madhab.shadowFactor + tanDeg(kotlin.math.abs(latitude - decl)))))
        val asrHours = dhuhrHours + hourAngleDiff(latitude, decl, asrAngle)

        val ishaHours = if (method.ishaFixedMinutesAfterMaghrib != null) {
            sunsetHours + method.ishaFixedMinutesAfterMaghrib / 60.0
        } else {
            dhuhrHours + hourAngleDiff(latitude, decl, method.ishaAngle)
        }

        val baseMillis = midnight.timeInMillis
        val epochDay = epochDayFor(midnight)

        return DailyPrayerTimes(
            dateEpochDay = epochDay,
            fajrMillis = baseMillis + (fajrHours * 3_600_000.0).toLong(),
            sunriseMillis = baseMillis + (sunriseHours * 3_600_000.0).toLong(),
            dhuhrMillis = baseMillis + (dhuhrHours * 3_600_000.0).toLong(),
            asrMillis = baseMillis + (asrHours * 3_600_000.0).toLong(),
            maghribMillis = baseMillis + (sunsetHours * 3_600_000.0).toLong(),
            ishaMillis = baseMillis + (ishaHours * 3_600_000.0).toLong(),
            hijriDateFormatted = hijriDateString(year, monthZeroBased + 1, dayOfMonth)
        )
    }

    fun calculateQiblaBearingDegrees(latitude: Double, longitude: Double): Float {
        val lat1 = degToRad(latitude)
        val lon1 = degToRad(longitude)
        val lat2 = degToRad(KAABA_LAT)
        val lon2 = degToRad(KAABA_LON)
        val dLon = lon2 - lon1
        val y = sin(dLon) * cos(lat2)
        val x = cos(lat1) * sin(lat2) - sin(lat1) * cos(lat2) * cos(dLon)
        val bearing = (radToDeg(atan2(y, x)) + 360.0) % 360.0
        return bearing.toFloat()
    }

    fun hijriDateString(year: Int, month1To12: Int, day: Int): String {
        val jd = julianDayInt(year, month1To12, day)
        var l = jd - 1948440 + 10632
        val n = (l - 1) / 10631
        l = l - 10631 * n + 354
        val j = ((10985 - l) / 5316) * ((50 * l) / 17719) + (l / 5670) * ((43 * l) / 15238)
        l = l - ((30 - j) / 15) * ((17719 * j) / 50) - (j / 16) * ((15238 * j) / 43) + 29
        val m = (24 * l) / 709
        val d = l - (709 * m) / 24
        val y = 30 * n + j - 30
        val months = arrayOf(
            "Muharram", "Safar", "Rabi' al-Awwal", "Rabi' al-Thani",
            "Jumada al-Ula", "Jumada al-Akhirah", "Rajab", "Sha'ban",
            "Ramadan", "Shawwal", "Dhu al-Qi'dah", "Dhu al-Hijjah"
        )
        val monthName = months.getOrElse(m - 1) { "Muharram" }
        return "$d $monthName $y AH"
    }

    private fun julianDayInt(y: Int, m: Int, d: Int): Int {
        var year = y
        var month = m
        if (month <= 2) {
            year -= 1
            month += 12
        }
        val a = year / 100
        val b = 2 - a + a / 4
        return (365.25 * (year + 4716)).toInt() + (30.6001 * (month + 1)).toInt() + d + b - 1524
    }

    private fun julianDate(year: Int, month: Int, day: Int): Double {
        var y = year
        var m = month
        if (m <= 2) {
            y -= 1
            m += 12
        }
        val a = floor(y / 100.0)
        val b = 2 - a + floor(a / 4.0)
        return floor(365.25 * (y + 4716)) + floor(30.6001 * (m + 1)) + day + b - 1524.5
    }

    private fun hourAngleDiff(lat: Double, decl: Double, angle: Double): Double {
        val num = -sinDeg(angle) - sinDeg(lat) * sinDeg(decl)
        val den = cosDeg(lat) * cosDeg(decl)
        val ratio = (num / den).coerceIn(-0.999, 0.999)
        return radToDeg(acos(ratio)) / 15.0
    }

    private fun degToRad(deg: Double) = deg * PI / 180.0
    private fun radToDeg(rad: Double) = rad * 180.0 / PI
    private fun sinDeg(deg: Double) = sin(degToRad(deg))
    private fun cosDeg(deg: Double) = cos(degToRad(deg))
    private fun tanDeg(deg: Double) = tan(degToRad(deg))

    private fun fixAngle(a: Double): Double {
        var res = a - 360.0 * floor(a / 360.0)
        if (res < 0) res += 360.0
        return res
    }

    private fun fixHour(h: Double): Double {
        var res = h - 24.0 * floor(h / 24.0)
        if (res < 0) res += 24.0
        return res
    }
}
