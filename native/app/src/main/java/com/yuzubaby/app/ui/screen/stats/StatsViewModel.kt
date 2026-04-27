package com.yuzubaby.app.ui.screen.stats

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.yuzubaby.app.data.db.entity.BabyCareRecordEntity
import com.yuzubaby.app.data.model.RecordType
import com.yuzubaby.app.data.repository.RecordRepository
import com.yuzubaby.app.util.DateUtils
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import java.time.DayOfWeek
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.temporal.TemporalAdjusters
import javax.inject.Inject

enum class StatsViewMode {
    DAY, WEEK, MONTH
}

data class DailyAggregate(
    val dateMillis: Long,
    val label: String,
    val feedCount: Int = 0,
    val bottleCount: Int = 0,
    val bottleAmount: Double = 0.0,
    val diaperCount: Int = 0,
    val sleepHours: Double = 0.0,
    val bathCount: Int = 0,
    val pumpCount: Int = 0,
    val medicineCount: Int = 0
)

data class StatsUiState(
    val selectedDate: Long = DateUtils.startOfDayMillis(System.currentTimeMillis()),
    val records: List<BabyCareRecordEntity> = emptyList(),
    val isToday: Boolean = true,
    val feedCount: Int = 0,
    val diaperCount: Int = 0,
    val sleepHours: Double = 0.0,
    val bottleAmount: Double = 0.0,
    val viewMode: StatsViewMode = StatsViewMode.DAY,
    val weeklyData: List<DailyAggregate> = emptyList(),
    val monthlyData: List<DailyAggregate> = emptyList(),
    val chartTitle: String = ""
)

@HiltViewModel
class StatsViewModel @Inject constructor(
    private val recordRepository: RecordRepository
) : ViewModel() {

    private val _state = MutableStateFlow(StatsUiState())
    val state: StateFlow<StatsUiState> = _state
    private var recordsJob: Job? = null

    init {
        loadRecordsForDate(_state.value.selectedDate)
    }

    fun setViewMode(mode: StatsViewMode) {
        if (_state.value.viewMode == mode) return
        _state.value = _state.value.copy(viewMode = mode)
        loadRecordsForDate(_state.value.selectedDate)
    }

    fun goToPreviousPeriod() {
        val current = _state.value
        val newDate = when (current.viewMode) {
            StatsViewMode.DAY -> DateUtils.previousDay(current.selectedDate)
            StatsViewMode.WEEK -> current.selectedDate - 7 * 86400000L
            StatsViewMode.MONTH -> {
                val localDate = Instant.ofEpochMilli(current.selectedDate)
                    .atZone(ZoneId.systemDefault()).toLocalDate()
                localDate.minusMonths(1).withDayOfMonth(1)
                    .atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()
            }
        }
        loadRecordsForDate(newDate)
    }

    fun goToNextPeriod() {
        val current = _state.value
        val newDate = when (current.viewMode) {
            StatsViewMode.DAY -> DateUtils.nextDay(current.selectedDate)
            StatsViewMode.WEEK -> current.selectedDate + 7 * 86400000L
            StatsViewMode.MONTH -> {
                val localDate = Instant.ofEpochMilli(current.selectedDate)
                    .atZone(ZoneId.systemDefault()).toLocalDate()
                localDate.plusMonths(1).withDayOfMonth(1)
                    .atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()
            }
        }
        loadRecordsForDate(newDate)
    }

    fun goToToday() {
        loadRecordsForDate(DateUtils.startOfDayMillis(System.currentTimeMillis()))
    }

    private fun loadRecordsForDate(dateMillis: Long) {
        recordsJob?.cancel()
        recordsJob = viewModelScope.launch {
            val zoneId = ZoneId.systemDefault()
            val viewMode = _state.value.viewMode

            when (viewMode) {
                StatsViewMode.DAY -> loadDayView(dateMillis)
                StatsViewMode.WEEK -> loadWeekView(dateMillis, zoneId)
                StatsViewMode.MONTH -> loadMonthView(dateMillis, zoneId)
            }
        }
    }

    private suspend fun loadDayView(dateMillis: Long) {
        val dayStart = DateUtils.startOfDayMillis(dateMillis)
        val dayEnd = DateUtils.endOfDayMillis(dateMillis)
        recordRepository.getRecordsByDayFlow(dayStart, dayEnd).collectLatest { records ->
            var feed = 0
            var diaper = 0
            var sleep = 0.0
            var bottle = 0.0

            for (r in records) {
                when (r.type) {
                    "FEED" -> feed++
                    "DIAPER" -> diaper++
                    "SLEEP" -> r.amount?.let { sleep += it }
                    "BOTTLE" -> r.amount?.let { bottle += it }
                }
            }

            _state.value = StatsUiState(
                selectedDate = dateMillis,
                records = records,
                isToday = DateUtils.isToday(dateMillis),
                feedCount = feed,
                diaperCount = diaper,
                sleepHours = sleep,
                bottleAmount = bottle,
                viewMode = StatsViewMode.DAY,
                chartTitle = DateUtils.formatFullDate(dateMillis)
            )
        }
    }

    private suspend fun loadWeekView(dateMillis: Long, zoneId: ZoneId) {
        val localDate = Instant.ofEpochMilli(dateMillis).atZone(zoneId).toLocalDate()
        val weekStart = localDate.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
        val weekEnd = weekStart.plusDays(7)

        val weekStartMillis = weekStart.atStartOfDay(zoneId).toInstant().toEpochMilli()
        val weekEndMillis = weekEnd.atStartOfDay(zoneId).toInstant().toEpochMilli()

        val allRecords = recordRepository.getRecordsByTimeRange(weekStartMillis, weekEndMillis)

        // Aggregate by day
        val dailyMap = mutableMapOf<LocalDate, MutableList<BabyCareRecordEntity>>()
        for (r in allRecords) {
            val date = Instant.ofEpochMilli(r.startTime).atZone(zoneId).toLocalDate()
            dailyMap.getOrPut(date) { mutableListOf() }.add(r)
        }

        val weeklyData = (0..6).map { dayOffset ->
            val date = weekStart.plusDays(dayOffset.toLong())
            val dayRecords = dailyMap[date] ?: emptyList()
            aggregateDay(date, dayRecords, zoneId)
        }

        _state.value = StatsUiState(
            selectedDate = weekStartMillis,
            records = allRecords,
            isToday = weekStart <= LocalDate.now(zoneId) && LocalDate.now(zoneId) < weekEnd,
            feedCount = weeklyData.sumOf { it.feedCount },
            diaperCount = weeklyData.sumOf { it.diaperCount },
            sleepHours = weeklyData.sumOf { it.sleepHours },
            bottleAmount = weeklyData.sumOf { it.bottleAmount },
            viewMode = StatsViewMode.WEEK,
            weeklyData = weeklyData,
            chartTitle = "${weekStart.monthValue}月${weekStart.dayOfMonth}日 - ${weekEnd.minusDays(1).monthValue}月${weekEnd.minusDays(1).dayOfMonth}日"
        )
    }

    private suspend fun loadMonthView(dateMillis: Long, zoneId: ZoneId) {
        val localDate = Instant.ofEpochMilli(dateMillis).atZone(zoneId).toLocalDate()
        val monthStart = localDate.withDayOfMonth(1)
        val monthEnd = monthStart.plusMonths(1)

        val monthStartMillis = monthStart.atStartOfDay(zoneId).toInstant().toEpochMilli()
        val monthEndMillis = monthEnd.atStartOfDay(zoneId).toInstant().toEpochMilli()

        val allRecords = recordRepository.getRecordsByTimeRange(monthStartMillis, monthEndMillis)

        // Aggregate by week
        val monthlyData = mutableListOf<DailyAggregate>()
        var weekPtr = monthStart
        while (weekPtr < monthEnd) {
            val weekEndPtr = weekPtr.plusDays(7).coerceAtMost(monthEnd)
            val weekRecords = allRecords.filter {
                val date = Instant.ofEpochMilli(it.startTime).atZone(zoneId).toLocalDate()
                date >= weekPtr && date < weekEndPtr
            }
            val agg = aggregateDay(weekPtr, weekRecords, zoneId).copy(
                label = "${weekPtr.monthValue}/${weekPtr.dayOfMonth}"
            )
            monthlyData.add(agg)
            weekPtr = weekEndPtr
        }

        _state.value = StatsUiState(
            selectedDate = monthStartMillis,
            records = allRecords,
            isToday = monthStart <= LocalDate.now(zoneId) && LocalDate.now(zoneId) < monthEnd,
            viewMode = StatsViewMode.MONTH,
            monthlyData = monthlyData,
            chartTitle = "${monthStart.year}年${monthStart.monthValue}月"
        ).let { state ->
            // compute totals from the data
            state.copy(
                feedCount = monthlyData.sumOf { it.feedCount },
                diaperCount = monthlyData.sumOf { it.diaperCount },
                sleepHours = monthlyData.sumOf { it.sleepHours },
                bottleAmount = monthlyData.sumOf { it.bottleAmount }
            )
        }
    }

    private fun aggregateDay(date: LocalDate, records: List<BabyCareRecordEntity>, zoneId: ZoneId): DailyAggregate {
        var feed = 0
        var bottle = 0
        var bottleAmt = 0.0
        var diaper = 0
        var sleep = 0.0
        var bath = 0
        var pump = 0
        var medicine = 0

        for (r in records) {
            when (r.type) {
                RecordType.FEED.name -> feed++
                RecordType.BOTTLE.name -> { bottle++; r.amount?.let { bottleAmt += it } }
                RecordType.DIAPER.name -> diaper++
                RecordType.SLEEP.name -> r.amount?.let { sleep += it }
                RecordType.BATH.name -> bath++
                RecordType.PUMP.name -> pump++
                RecordType.MEDICINE.name -> medicine++
                RecordType.NOTE.name -> { /* no stat to aggregate */ }
            }
        }

        return DailyAggregate(
            dateMillis = date.atStartOfDay(zoneId).toInstant().toEpochMilli(),
            label = "${date.monthValue}/${date.dayOfMonth}",
            feedCount = feed,
            bottleCount = bottle,
            bottleAmount = bottleAmt,
            diaperCount = diaper,
            sleepHours = sleep,
            bathCount = bath,
            pumpCount = pump,
            medicineCount = medicine
        )
    }
}
