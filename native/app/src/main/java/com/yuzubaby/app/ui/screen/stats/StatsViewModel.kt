package com.yuzubaby.app.ui.screen.stats

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.yuzubaby.app.data.db.entity.BabyCareRecordEntity
import com.yuzubaby.app.data.repository.RecordRepository
import com.yuzubaby.app.util.DateUtils
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.ZoneId
import javax.inject.Inject

data class StatsUiState(
    val selectedDate: Long = DateUtils.startOfDayMillis(System.currentTimeMillis()),
    val records: List<BabyCareRecordEntity> = emptyList(),
    val isToday: Boolean = true,
    val feedCount: Int = 0,
    val diaperCount: Int = 0,
    val sleepHours: Double = 0.0,
    val bottleAmount: Double = 0.0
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

    fun goToPreviousDay() {
        val newDate = DateUtils.previousDay(_state.value.selectedDate)
        loadRecordsForDate(newDate)
    }

    fun goToNextDay() {
        val newDate = DateUtils.nextDay(_state.value.selectedDate)
        loadRecordsForDate(newDate)
    }

    fun goToToday() {
        loadRecordsForDate(DateUtils.startOfDayMillis(System.currentTimeMillis()))
    }

    private fun loadRecordsForDate(dateMillis: Long) {
        recordsJob?.cancel()
        recordsJob = viewModelScope.launch {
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
                    bottleAmount = bottle
                )
            }
        }
    }
}
