package com.yuzubaby.app.ui.screen.record

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.yuzubaby.app.data.db.entity.BabyCareRecordEntity
import com.yuzubaby.app.data.model.DiaperType
import com.yuzubaby.app.data.model.FeedSide
import com.yuzubaby.app.data.model.RecordType
import com.yuzubaby.app.data.repository.RecordRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

private const val MILLIS_PER_HOUR = 3_600_000L

data class RecordUiState(
    val recordType: RecordType? = null,
    val startTime: Long = System.currentTimeMillis(),
    val endTime: Long? = null,
    val note: String = "",
    val amount: String = "",
    val diaperType: DiaperType? = null,
    val side: FeedSide? = null,
    val isEditing: Boolean = false,
    val existingRecordId: String? = null,
    val isSaving: Boolean = false,
    val saved: Boolean = false,
    val deleted: Boolean = false,
    val showDeleteDialog: Boolean = false,
    val saveError: String? = null
)

@HiltViewModel
class RecordViewModel @Inject constructor(
    private val recordRepository: RecordRepository
) : ViewModel() {

    private val _state = MutableStateFlow(RecordUiState())
    val state: StateFlow<RecordUiState> = _state

    private var loadJob: Job? = null

    fun loadRecord(recordId: String?) {
        loadJob?.cancel()
        if (recordId == null) return
        loadJob = viewModelScope.launch {
            val record = recordRepository.getById(recordId) ?: return@launch
            _state.value = RecordUiState(
                recordType = RecordType.fromName(record.type),
                startTime = record.startTime,
                endTime = record.endTime,
                note = record.note ?: "",
                amount = record.amount?.let {
                    if (it == it.toLong().toDouble()) it.toLong().toString() else it.toString()
                } ?: "",
                diaperType = record.diaperType?.let {
                    try { DiaperType.valueOf(it) } catch (_: Exception) { null }
                },
                side = record.side?.let {
                    try { FeedSide.valueOf(it) } catch (_: Exception) { null }
                },
                isEditing = true,
                existingRecordId = record.id
            )
        }
    }

    fun setType(type: RecordType) {
        _state.value = _state.value.copy(recordType = type)
    }

    // Format sleep hours, showing whole number for exact hours or 1 decimal otherwise
    private fun formatSleepHours(hours: Double): String {
        val rounded = Math.round(hours * 10) / 10.0
        return if (rounded == rounded.toLong().toDouble())
            rounded.toLong().toString()
        else
            String.format("%.1f", rounded)
    }

    fun setStartTime(millis: Long) {
        val current = _state.value
        val updated = current.copy(startTime = millis)
        _state.value = if (current.recordType == RecordType.SLEEP) {
            val hours = current.amount.toDoubleOrNull()
            if (hours != null && hours > 0) {
                updated.copy(endTime = millis + (hours * MILLIS_PER_HOUR).toLong())
            } else if (current.endTime != null && current.endTime > millis) {
                val diffHours = (current.endTime - millis) / MILLIS_PER_HOUR.toDouble()
                updated.copy(amount = formatSleepHours(diffHours))
            } else updated
        } else updated
    }

    fun setEndTime(millis: Long) {
        val current = _state.value
        val updated = current.copy(endTime = millis)
        _state.value = if (current.recordType == RecordType.SLEEP && millis > current.startTime) {
            val diffHours = (millis - current.startTime) / MILLIS_PER_HOUR.toDouble()
            updated.copy(amount = formatSleepHours(diffHours))
        } else updated
    }

    fun setNote(text: String) {
        _state.value = _state.value.copy(note = text)
    }

    fun setAmount(text: String) {
        val current = _state.value
        val updated = current.copy(amount = text)
        _state.value = if (current.recordType == RecordType.SLEEP) {
            val hours = text.toDoubleOrNull()
            if (hours != null && hours > 0) {
                updated.copy(endTime = current.startTime + (hours * MILLIS_PER_HOUR).toLong())
            } else updated
        } else updated
    }

    fun setDiaperType(type: DiaperType?) {
        _state.value = _state.value.copy(diaperType = type)
    }

    fun setSide(side: FeedSide?) {
        _state.value = _state.value.copy(side = side)
    }

    fun save() {
        val s = _state.value
        val type = s.recordType ?: return

        viewModelScope.launch {
            _state.value = s.copy(isSaving = true, saveError = null)
            try {
                val now = System.currentTimeMillis()
                val amount = s.amount.toDoubleOrNull()

                // Validate end time > start time
                if (s.endTime != null && s.endTime <= s.startTime) {
                    _state.value = _state.value.copy(isSaving = false, saveError = "结束时间必须晚于开始时间")
                    return@launch
                }

                if (s.isEditing && s.existingRecordId != null) {
                    val existing = recordRepository.getById(s.existingRecordId)
                    if (existing == null) {
                        _state.value = _state.value.copy(isSaving = false, saveError = "记录已被删除，无法更新")
                        return@launch
                    }
                    val updated = existing.copy(
                        type = type.name,
                        startTime = s.startTime,
                        endTime = s.endTime,
                        note = s.note.ifBlank { null },
                        amount = amount,
                        diaperType = s.diaperType?.name,
                        side = s.side?.name,
                        updatedAt = now
                    )
                    recordRepository.update(updated)
                } else {
                    val record = BabyCareRecordEntity(
                        id = java.util.UUID.randomUUID().toString(),
                        type = type.name,
                        startTime = s.startTime,
                        endTime = s.endTime,
                        note = s.note.ifBlank { null },
                        amount = amount,
                        diaperType = s.diaperType?.name,
                        side = s.side?.name,
                        createdAt = now,
                        updatedAt = now
                    )
                    recordRepository.insert(record)
                }

                _state.value = _state.value.copy(isSaving = false, saved = true)
            } catch (e: Throwable) {
                _state.value = _state.value.copy(isSaving = false, saveError = "${e::class.simpleName}: ${e.message}")
            }
        }
    }

    fun clearSaveError() {
        _state.value = _state.value.copy(saveError = null)
    }

    fun showDeleteConfirmation() {
        _state.value = _state.value.copy(showDeleteDialog = true)
    }

    fun dismissDeleteDialog() {
        _state.value = _state.value.copy(showDeleteDialog = false)
    }

    fun delete() {
        val id = _state.value.existingRecordId ?: return
        viewModelScope.launch {
            try {
                val record = recordRepository.getById(id) ?: return@launch
                recordRepository.delete(record)
                _state.value = _state.value.copy(showDeleteDialog = false, deleted = true)
            } catch (e: Exception) {
                _state.value = _state.value.copy(showDeleteDialog = false, saveError = "删除失败: ${e.message}")
            }
        }
    }

    fun reset() {
        loadJob?.cancel()
        _state.value = RecordUiState()
    }
}
