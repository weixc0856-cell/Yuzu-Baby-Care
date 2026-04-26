package com.yuzubaby.app.ui.screen.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.yuzubaby.app.data.db.entity.BabyCareRecordEntity
import com.yuzubaby.app.data.model.RecordType
import com.yuzubaby.app.data.repository.RecordRepository
import com.yuzubaby.app.data.repository.SettingsRepository
import com.yuzubaby.app.util.DateUtils
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.Duration
import java.time.Instant
import java.time.ZoneId
import javax.inject.Inject

data class DailyStats(
    val feedCount: Int = 0,
    val bottleCount: Int = 0,
    val bottleAmount: Double = 0.0,
    val diaperCount: Int = 0,
    val sleepCount: Int = 0,
    val sleepDuration: Double = 0.0,
    val bathCount: Int = 0,
    val pumpCount: Int = 0,
    val medicineCount: Int = 0
)

data class HomeUiState(
    val babyName: String = "宝宝",
    val babyBirthDate: Long? = null,
    val todayDate: String = "",
    val records: List<BabyCareRecordEntity> = emptyList(),
    val stats: DailyStats = DailyStats(),
    val showDeleteDialog: Boolean = false,
    val recordToDelete: BabyCareRecordEntity? = null,
    val lastFeedAgoText: String? = null
)

data class SnackbarEvent(
    val message: String,
    val recordId: String
)

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val recordRepository: RecordRepository,
    private val settingsRepository: SettingsRepository
) : ViewModel() {

    private val timeTick: Flow<Unit> = flow {
        while (true) {
            emit(Unit)
            delay(60_000L)
        }
    }

    private val _snackbarEvent = MutableSharedFlow<SnackbarEvent>(extraBufferCapacity = 1)
    val snackbarEvent: Flow<SnackbarEvent> = _snackbarEvent.asSharedFlow()

    private val _fabSheetVisible = MutableStateFlow(false)
    val fabSheetVisible: StateFlow<Boolean> = _fabSheetVisible

    @OptIn(ExperimentalCoroutinesApi::class)
    val uiState: StateFlow<HomeUiState> = combine(
        settingsRepository.babyName,
        settingsRepository.birthDate,
        timeTick
    ) { name, birthDate, _ ->
        Pair(name, birthDate)
    }.flatMapLatest { (name, birthDate) ->
        val todayStart = DateUtils.startOfDayMillis(System.currentTimeMillis())
        val todayEnd = DateUtils.endOfDayMillis(System.currentTimeMillis())
        recordRepository.getRecordsByDayFlow(todayStart, todayEnd)
            .let { recordsFlow ->
                combine(recordsFlow, settingsRepository.babyName, settingsRepository.birthDate) { records, _, _ ->
                    val stats = computeDailyStats(records)
                    HomeUiState(
                        babyName = name,
                        babyBirthDate = birthDate,
                        todayDate = DateUtils.formatFullDate(System.currentTimeMillis()),
                        records = records,
                        stats = stats,
                        lastFeedAgoText = computeLastFeedAgoText(records)
                    )
                }
            }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = HomeUiState()
    )

    fun onQuickAdd(type: RecordType) {
        viewModelScope.launch {
            val now = System.currentTimeMillis()
            val record = BabyCareRecordEntity(
                id = java.util.UUID.randomUUID().toString(),
                type = type.name,
                startTime = now,
                createdAt = now,
                updatedAt = now
            )
            recordRepository.insert(record)
            _snackbarEvent.tryEmit(
                SnackbarEvent(
                    message = "${type.label} 已记录",
                    recordId = record.id
                )
            )
        }
    }

    fun undoQuickAdd(recordId: String) {
        viewModelScope.launch {
            val record = recordRepository.getById(recordId)
            if (record != null) {
                recordRepository.delete(record)
            }
        }
    }

    fun showFabSheet() {
        _fabSheetVisible.value = true
    }

    fun hideFabSheet() {
        _fabSheetVisible.value = false
    }

    fun showDeleteConfirmation(record: BabyCareRecordEntity) {
        _deleteState.value = record
    }

    fun dismissDeleteDialog() {
        _deleteState.value = null
    }

    fun confirmDelete() {
        val record = _deleteState.value ?: return
        viewModelScope.launch {
            recordRepository.delete(record)
            _deleteState.value = null
        }
    }

    private val _deleteState = MutableStateFlow<BabyCareRecordEntity?>(null)
    val deleteState: StateFlow<BabyCareRecordEntity?> = _deleteState

    companion object {
        fun computeDailyStats(records: List<BabyCareRecordEntity>): DailyStats {
            var feed = 0
            var bottle = 0
            var bottleAmount = 0.0
            var diaper = 0
            var sleep = 0
            var sleepDuration = 0.0
            var bath = 0
            var pump = 0
            var medicine = 0

            for (r in records) {
                when (r.type) {
                    RecordType.FEED.name -> feed++
                    RecordType.BOTTLE.name -> {
                        bottle++
                        r.amount?.let { bottleAmount += it }
                    }
                    RecordType.DIAPER.name -> diaper++
                    RecordType.SLEEP.name -> {
                        sleep++
                        r.amount?.let { sleepDuration += it }
                    }
                    RecordType.BATH.name -> bath++
                    RecordType.PUMP.name -> pump++
                    RecordType.MEDICINE.name -> medicine++
                }
            }

            return DailyStats(
                feedCount = feed,
                bottleCount = bottle,
                bottleAmount = bottleAmount,
                diaperCount = diaper,
                sleepCount = sleep,
                sleepDuration = sleepDuration,
                bathCount = bath,
                pumpCount = pump,
                medicineCount = medicine
            )
        }

        fun computeLastFeedAgoText(records: List<BabyCareRecordEntity>): String? {
            val feeds = records.filter { it.type == RecordType.FEED.name }
                .sortedByDescending { it.startTime }
            val lastFeed = feeds.firstOrNull() ?: return null

            val now = Instant.now()
            val feedTime = Instant.ofEpochMilli(lastFeed.startTime)
                .atZone(ZoneId.systemDefault()).toLocalDateTime()
            val duration = Duration.between(feedTime, now.atZone(ZoneId.systemDefault()).toLocalDateTime())

            val hours = duration.toHours()
            val minutes = duration.toMinutes() % 60

            return when {
                hours >= 2 -> "距离上次喂奶 ${hours}h"
                hours >= 1 -> "距离上次喂奶 ${hours}h${minutes}min"
                else -> "距离上次喂奶 ${minutes}min"
            }
        }
    }
}
