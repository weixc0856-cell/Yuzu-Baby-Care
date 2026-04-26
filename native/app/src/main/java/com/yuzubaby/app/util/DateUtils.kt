package com.yuzubaby.app.util

import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.Period
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit

object DateUtils {

    private val zoneId = ZoneId.systemDefault()

    fun startOfDayMillis(millis: Long): Long {
        val localDate = Instant.ofEpochMilli(millis).atZone(zoneId).toLocalDate()
        return localDate.atStartOfDay(zoneId).toInstant().toEpochMilli()
    }

    fun endOfDayMillis(millis: Long): Long {
        val localDate = Instant.ofEpochMilli(millis).atZone(zoneId).toLocalDate()
        return localDate.plusDays(1).atStartOfDay(zoneId).toInstant().toEpochMilli()
    }

    fun startOfMonthMillis(millis: Long): Long {
        val localDate = Instant.ofEpochMilli(millis).atZone(zoneId).toLocalDate()
        return localDate.withDayOfMonth(1).atStartOfDay(zoneId).toInstant().toEpochMilli()
    }

    fun endOfMonthMillis(millis: Long): Long {
        val localDate = Instant.ofEpochMilli(millis).atZone(zoneId).toLocalDate()
        val nextMonth = localDate.plusMonths(1).withDayOfMonth(1)
        return nextMonth.atStartOfDay(zoneId).toInstant().toEpochMilli()
    }

    fun formatTime(millis: Long): String {
        val localTime = Instant.ofEpochMilli(millis).atZone(zoneId).toLocalTime()
        return localTime.format(DateTimeFormatter.ofPattern("HH:mm"))
    }

    fun formatTimeRange(startMillis: Long, endMillis: Long?): String {
        val start = formatTime(startMillis)
        if (endMillis == null) return start
        val end = formatTime(endMillis)
        return if (start == end) start else "$start-$end"
    }

    fun formatDate(millis: Long): String {
        val localDate = Instant.ofEpochMilli(millis).atZone(zoneId).toLocalDate()
        return localDate.format(DateTimeFormatter.ofPattern("M月d日"))
    }

    fun formatFullDate(millis: Long): String {
        val localDate = Instant.ofEpochMilli(millis).atZone(zoneId).toLocalDate()
        return localDate.format(DateTimeFormatter.ofPattern("yyyy年M月d日"))
    }

    fun formatDateShort(millis: Long): String {
        val localDate = Instant.ofEpochMilli(millis).atZone(zoneId).toLocalDate()
        return localDate.format(DateTimeFormatter.ofPattern("MM/dd"))
    }

    fun computeAge(birthDateMillis: Long): String {
        val birthDate = Instant.ofEpochMilli(birthDateMillis).atZone(zoneId).toLocalDate()
        val today = LocalDate.now(zoneId)
        val period = Period.between(birthDate, today)
        val totalDays = ChronoUnit.DAYS.between(birthDate, today).toInt()

        return when {
            totalDays < 30 -> "${totalDays}天"
            totalDays < 365 -> {
                if (period.months > 0 && period.days > 0) "${period.months}个月${period.days}天"
                else if (period.months > 0) "${period.months}个月"
                else "${totalDays}天"
            }
            else -> {
                if (period.years > 0 && period.months > 0) "${period.years}岁${period.months}个月"
                else if (period.years > 0) "${period.years}岁"
                else "${period.months}个月"
            }
        }
    }

    fun isToday(millis: Long): Boolean {
        val today = LocalDate.now(zoneId)
        val date = Instant.ofEpochMilli(millis).atZone(zoneId).toLocalDate()
        return date == today
    }

    fun previousDay(millis: Long): Long {
        val localDate = Instant.ofEpochMilli(millis).atZone(zoneId).toLocalDate()
        return localDate.minusDays(1).atStartOfDay(zoneId).toInstant().toEpochMilli()
    }

    fun nextDay(millis: Long): Long {
        val localDate = Instant.ofEpochMilli(millis).atZone(zoneId).toLocalDate()
        return localDate.plusDays(1).atStartOfDay(zoneId).toInstant().toEpochMilli()
    }
}
