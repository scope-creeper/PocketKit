package com.pocketkit.app.logic

import java.time.DayOfWeek
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.Period
import java.time.ZoneId
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit

data class DateDiffResult(
    val totalDays: Long,
    val weeks: Long,
    val remainingDays: Long,
    val years: Int,
    val months: Int,
    val days: Int,
    val weekdays: Long,
    val weekends: Long
)

object DateTimeEngine {
    val popularZones = listOf(
        "Pacific/Auckland",
        "Australia/Sydney",
        "Asia/Tokyo",
        "Asia/Singapore",
        "Asia/Kolkata",
        "Asia/Dubai",
        "Europe/London",
        "Europe/Paris",
        "Europe/Berlin",
        "UTC",
        "America/New_York",
        "America/Chicago",
        "America/Denver",
        "America/Los_Angeles",
        "America/Sao_Paulo"
    )

    fun calculateDateDiff(start: LocalDate, end: LocalDate, includeEndDate: Boolean = false): DateDiffResult {
        val (earlier, later) = if (start <= end) start to end else end to start
        val rawDays = ChronoUnit.DAYS.between(earlier, later)
        val totalDays = if (includeEndDate) rawDays + 1 else rawDays
        val period = Period.between(earlier, if (includeEndDate) later.plusDays(1) else later)

        var weekdays = 0L
        var weekends = 0L
        val limit = if (includeEndDate) later else later.minusDays(1)
        var cursor = earlier
        while (!cursor.isAfter(limit)) {
            when (cursor.dayOfWeek) {
                DayOfWeek.SATURDAY, DayOfWeek.SUNDAY -> weekends++
                else -> weekdays++
            }
            cursor = cursor.plusDays(1)
        }

        return DateDiffResult(
            totalDays = totalDays,
            weeks = totalDays / 7,
            remainingDays = totalDays % 7,
            years = period.years,
            months = period.months,
            days = period.days,
            weekdays = weekdays,
            weekends = weekends
        )
    }

    fun convertTimeZone(
        dateTime: LocalDateTime,
        fromZoneId: String,
        toZoneId: String
    ): ZonedDateTime {
        val source = dateTime.atZone(ZoneId.of(fromZoneId))
        return source.withZoneSameInstant(ZoneId.of(toZoneId))
    }

    fun epochSecondsToFormatted(epochSeconds: Long, zoneId: String): String {
        val zdt = Instant.ofEpochSecond(epochSeconds).atZone(ZoneId.of(zoneId))
        return zdt.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss z"))
    }
}
