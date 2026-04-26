package com.yuzubaby.app.ui.screen.home

import com.yuzubaby.app.data.db.entity.BabyCareRecordEntity
import org.junit.Assert.assertEquals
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
            amount: Double? = null
        ): BabyCareRecordEntity {
            val now = System.currentTimeMillis()
            return BabyCareRecordEntity(
                id = id,
                type = type,
                startTime = now,
                createdAt = now,
                updatedAt = now,
                amount = amount
            )
        }
    }
}
