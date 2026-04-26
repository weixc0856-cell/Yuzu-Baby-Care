package com.yuzubaby.app.ui.screen.home

import com.yuzubaby.app.data.db.entity.BabyCareRecordEntity
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class HomeViewModelTest {

    @Test
    fun computeDailyStats_empty_records() {
        val stats = HomeViewModel.computeDailyStats(emptyList())
        assertEquals(DailyStats(), stats)
    }

    @Test
    fun computeDailyStats_counts_feed() {
        val records = listOf(
            record("1", "FEED"),
            record("2", "FEED"),
            record("3", "DIAPER")
        )
        val stats = HomeViewModel.computeDailyStats(records)
        assertEquals(2, stats.feedCount)
        assertEquals(1, stats.diaperCount)
    }

    @Test
    fun computeDailyStats_accumulates_bottle_amount() {
        val records = listOf(
            record("1", "BOTTLE", amount = 120.0),
            record("2", "BOTTLE", amount = 80.0)
        )
        val stats = HomeViewModel.computeDailyStats(records)
        assertEquals(2, stats.bottleCount)
        assertEquals(200.0, stats.bottleAmount, 0.001)
    }

    @Test
    fun computeDailyStats_accumulates_sleep_duration() {
        val records = listOf(
            record("1", "SLEEP", amount = 1.5),
            record("2", "SLEEP", amount = 2.0)
        )
        val stats = HomeViewModel.computeDailyStats(records)
        assertEquals(2, stats.sleepCount)
        assertEquals(3.5, stats.sleepDuration, 0.001)
    }

    @Test
    fun computeDailyStats_counts_all_types() {
        val records = listOf(
            record("1", "FEED"),
            record("2", "BOTTLE", amount = 90.0),
            record("3", "DIAPER"),
            record("4", "SLEEP", amount = 1.0),
            record("5", "BATH"),
            record("6", "PUMP"),
            record("7", "MEDICINE")
        )
        val stats = HomeViewModel.computeDailyStats(records)
        assertEquals(1, stats.feedCount)
        assertEquals(1, stats.bottleCount)
        assertEquals(90.0, stats.bottleAmount, 0.001)
        assertEquals(1, stats.diaperCount)
        assertEquals(1, stats.sleepCount)
        assertEquals(1.0, stats.sleepDuration, 0.001)
        assertEquals(1, stats.bathCount)
        assertEquals(1, stats.pumpCount)
        assertEquals(1, stats.medicineCount)
    }

    @Test
    fun computeLastFeedAgoText_no_feed_returns_null() {
        val records = listOf(record("1", "DIAPER"), record("2", "BATH"))
        assertNull(HomeViewModel.computeLastFeedAgoText(records))
    }

    @Test
    fun computeLastFeedAgoText_recent_feed_shows_minutes() {
        val feedTime = System.currentTimeMillis() - 5 * 60 * 1000 // 5 min ago
        val records = listOf(record("1", "FEED", startTime = feedTime))
        val result = HomeViewModel.computeLastFeedAgoText(records)
        assertTrue(result != null && result.contains("min"))
    }

    @Test
    fun computeLastFeedAgoText_older_feed_shows_hours() {
        val feedTime = System.currentTimeMillis() - 3 * 60 * 60 * 1000L // 3h ago
        val records = listOf(record("1", "FEED", startTime = feedTime))
        val result = HomeViewModel.computeLastFeedAgoText(records)
        assertTrue(result != null && result.contains("3h"))
    }

    @Test
    fun computeLastFeedAgoText_includes_bottle() {
        val bottleTime = System.currentTimeMillis() - 10 * 60 * 1000 // 10 min ago
        val records = listOf(record("1", "BOTTLE", startTime = bottleTime))
        val result = HomeViewModel.computeLastFeedAgoText(records)
        assertTrue(result != null && result.contains("min"))
    }

    @Test
    fun computeLastFeedAgoText_uses_latest_record() {
        val oldFeed = System.currentTimeMillis() - 60 * 60 * 1000 // 1h ago
        val recentBottle = System.currentTimeMillis() - 5 * 60 * 1000 // 5 min ago
        val records = listOf(
            record("1", "FEED", startTime = oldFeed),
            record("2", "BOTTLE", startTime = recentBottle)
        )
        val result = HomeViewModel.computeLastFeedAgoText(records)
        assertTrue(result != null && result.contains("min"))
    }

    @Test
    fun computeDailyStats_bottle_without_amount_still_counts() {
        val records = listOf(
            record("1", "BOTTLE") // amount is null
        )
        val stats = HomeViewModel.computeDailyStats(records)
        assertEquals(1, stats.bottleCount)
        assertEquals(0.0, stats.bottleAmount, 0.001)
    }

    companion object {
        private fun record(
            id: String,
            type: String,
            amount: Double? = null,
            startTime: Long = System.currentTimeMillis()
        ): BabyCareRecordEntity {
            val now = System.currentTimeMillis()
            return BabyCareRecordEntity(
                id = id,
                type = type,
                startTime = startTime,
                createdAt = now,
                updatedAt = now,
                amount = amount
            )
        }
    }
}
