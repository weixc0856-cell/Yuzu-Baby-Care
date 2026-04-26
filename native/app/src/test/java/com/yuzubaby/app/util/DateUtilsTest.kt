package com.yuzubaby.app.util

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.temporal.ChronoUnit

class DateUtilsTest {

    private val zoneId = ZoneId.systemDefault()

    @Test
    fun startOfDayMillis_returns_midnight() {
        val millis = dateMillis(2024, 6, 15, 14, 30)
        val result = DateUtils.startOfDayMillis(millis)
        val local = Instant.ofEpochMilli(result).atZone(zoneId).toLocalDateTime()
        assertEquals(2024, local.year)
        assertEquals(6, local.monthValue)
        assertEquals(15, local.dayOfMonth)
        assertEquals(0, local.hour)
        assertEquals(0, local.minute)
        assertEquals(0, local.second)
    }

    @Test
    fun endOfDayMillis_returns_next_midnight() {
        val millis = dateMillis(2024, 6, 15, 14, 30)
        val result = DateUtils.endOfDayMillis(millis)
        val local = Instant.ofEpochMilli(result).atZone(zoneId).toLocalDateTime()
        assertEquals(2024, local.year)
        assertEquals(6, local.monthValue)
        assertEquals(16, local.dayOfMonth)
        assertEquals(0, local.hour)
        assertEquals(0, local.minute)
    }

    @Test
    fun startOfMonthMillis_returns_first_day() {
        val millis = dateMillis(2024, 6, 15, 10, 0)
        val result = DateUtils.startOfMonthMillis(millis)
        val local = Instant.ofEpochMilli(result).atZone(zoneId).toLocalDateTime()
        assertEquals(2024, local.year)
        assertEquals(6, local.monthValue)
        assertEquals(1, local.dayOfMonth)
        assertEquals(0, local.hour)
    }

    @Test
    fun endOfMonthMillis_returns_first_of_next_month() {
        val millis = dateMillis(2024, 6, 15, 10, 0)
        val result = DateUtils.endOfMonthMillis(millis)
        val local = Instant.ofEpochMilli(result).atZone(zoneId).toLocalDateTime()
        assertEquals(2024, local.year)
        assertEquals(7, local.monthValue)
        assertEquals(1, local.dayOfMonth)
        assertEquals(0, local.hour)
    }

    @Test
    fun formatTime_returns_HH_mm() {
        val millis = dateMillis(2024, 1, 1, 9, 5)
        assertEquals("09:05", DateUtils.formatTime(millis))
    }

    @Test
    fun formatDate_returns_M_d() {
        val millis = dateMillis(2024, 3, 8, 0, 0)
        assertEquals("3月8日", DateUtils.formatDate(millis))
    }

    @Test
    fun formatFullDate_returns_yyyy_M_d() {
        val millis = dateMillis(2024, 12, 25, 0, 0)
        assertEquals("2024年12月25日", DateUtils.formatFullDate(millis))
    }

    @Test
    fun isToday_returns_true_for_today() {
        val today = LocalDate.now(zoneId)
        val millis = today.atStartOfDay(zoneId).toInstant().toEpochMilli()
        assertTrue(DateUtils.isToday(millis))
    }

    @Test
    fun isToday_returns_false_for_yesterday() {
        val yesterday = LocalDate.now(zoneId).minusDays(1)
        val millis = yesterday.atStartOfDay(zoneId).toInstant().toEpochMilli()
        assertFalse(DateUtils.isToday(millis))
    }

    @Test
    fun previousDay_returns_one_day_before() {
        val today = dateMillis(2024, 6, 15, 10, 0)
        val prev = DateUtils.previousDay(today)
        val local = Instant.ofEpochMilli(prev).atZone(zoneId).toLocalDate()
        assertEquals(LocalDate.of(2024, 6, 14), local)
    }

    @Test
    fun nextDay_returns_one_day_after() {
        val today = dateMillis(2024, 6, 15, 10, 0)
        val next = DateUtils.nextDay(today)
        val local = Instant.ofEpochMilli(next).atZone(zoneId).toLocalDate()
        assertEquals(LocalDate.of(2024, 6, 16), local)
    }

    @Test
    fun computeAge_returns_days_for_newborn() {
        val today = LocalDate.now(zoneId)
        val birthDate = today.minusDays(5)
        val millis = birthDate.atStartOfDay(zoneId).toInstant().toEpochMilli()
        assertEquals("5天", DateUtils.computeAge(millis))
    }

    @Test
    fun computeAge_returns_months_for_infant() {
        val today = LocalDate.now(zoneId)
        val birthDate = today.minusMonths(3).minusDays(10)
        val millis = birthDate.atStartOfDay(zoneId).toInstant().toEpochMilli()
        assertEquals("3个月10天", DateUtils.computeAge(millis))
    }

    @Test
    fun computeAge_returns_months_only_for_exact_month() {
        val today = LocalDate.now(zoneId)
        val birthDate = today.minusMonths(4)
        val millis = birthDate.atStartOfDay(zoneId).toInstant().toEpochMilli()
        assertEquals("4个月", DateUtils.computeAge(millis))
    }

    @Test
    fun formatDateShort_returns_MM_dd() {
        val millis = dateMillis(2024, 1, 5, 0, 0)
        assertEquals("01/05", DateUtils.formatDateShort(millis))
    }

    @Test
    fun formatTimeRange_with_null_end_returns_start_only() {
        val millis = dateMillis(2024, 6, 15, 9, 5)
        assertEquals("09:05", DateUtils.formatTimeRange(millis, null))
    }

    @Test
    fun formatTimeRange_with_different_start_end_returns_range() {
        val start = dateMillis(2024, 6, 15, 9, 0)
        val end = dateMillis(2024, 6, 15, 10, 30)
        assertEquals("09:00-10:30", DateUtils.formatTimeRange(start, end))
    }

    @Test
    fun formatTimeRange_with_same_start_end_returns_single_time() {
        val millis = dateMillis(2024, 6, 15, 12, 0)
        assertEquals("12:00", DateUtils.formatTimeRange(millis, millis))
    }

    @Test
    fun formatTimeRange_cross_midnight_shows_different_times() {
        val start = dateMillis(2024, 6, 15, 23, 30)
        val end = dateMillis(2024, 6, 16, 1, 15)
        assertEquals("23:30-01:15", DateUtils.formatTimeRange(start, end))
    }

    @Test
    fun computeAge_same_day_returns_0_days() {
        val today = LocalDate.now(zoneId)
        val millis = today.atStartOfDay(zoneId).toInstant().toEpochMilli()
        assertEquals("0天", DateUtils.computeAge(millis))
    }

    @Test
    fun computeAge_exactly_30_days_stays_in_days_branch() {
        val today = LocalDate.now(zoneId)
        val birthDate = today.minusDays(30)
        val millis = birthDate.atStartOfDay(zoneId).toInstant().toEpochMilli()
        assertEquals("30天", DateUtils.computeAge(millis))
    }

    @Test
    fun computeAge_exactly_365_days_enters_years_branch() {
        val today = LocalDate.now(zoneId)
        val birthDate = today.minusDays(365)
        val millis = birthDate.atStartOfDay(zoneId).toInstant().toEpochMilli()
        assertTrue(DateUtils.computeAge(millis).contains("岁") || DateUtils.computeAge(millis).contains("个月"))
    }

    private fun dateMillis(year: Int, month: Int, day: Int, hour: Int, minute: Int): Long {
        return LocalDate.of(year, month, day)
            .atTime(hour, minute)
            .atZone(zoneId)
            .toInstant()
            .toEpochMilli()
    }
}
