package com.yuzubaby.app.ui.component

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material3.Button
import androidx.compose.material3.DatePicker
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TimeInput
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.yuzubaby.app.util.DateUtils
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZoneOffset

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DateTimePickerButton(
    label: String,
    millis: Long,
    onDateTimeSelected: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    var showSheet by remember { mutableStateOf(false) }
    val zoneId = ZoneId.systemDefault()

    // ---- Display: Clean tappable surface ----
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clickable { showSheet = true },
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.DateRange,
                contentDescription = null,
                modifier = Modifier.size(18.dp),
                tint = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.width(8.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = DateUtils.formatFullDate(millis),
                    style = MaterialTheme.typography.bodyMedium
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Icon(
                imageVector = Icons.Default.AccessTime,
                contentDescription = null,
                modifier = Modifier.size(18.dp),
                tint = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = DateUtils.formatTime(millis),
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }

    // ---- Bottom Sheet ----
    if (showSheet) {
        // Key to force fresh state on "现在" quick-select
        var sheetKey by remember { mutableIntStateOf(0) }
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

        ModalBottomSheet(
            onDismissRequest = { showSheet = false },
            sheetState = sheetState,
            shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp)
        ) {
            key(sheetKey) {
                val initialDate = remember(sheetKey) {
                    if (sheetKey > 0) LocalDate.now(zoneId)
                    else Instant.ofEpochMilli(millis).atZone(zoneId).toLocalDate()
                }
                val initialTime = remember(sheetKey) {
                    if (sheetKey > 0) LocalTime.now(zoneId)
                    else Instant.ofEpochMilli(millis).atZone(zoneId).toLocalTime()
                }

                val datePickerState = rememberDatePickerState(
                    initialSelectedDateMillis = initialDate
                        .atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
                )
                val timePickerState = rememberTimePickerState(
                    initialHour = initialTime.hour,
                    initialMinute = initialTime.minute,
                    is24Hour = true
                )

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .padding(bottom = 32.dp)
                ) {
                    // ---- Header with live preview ----
                    val previewDate = (datePickerState.selectedDateMillis
                        ?: initialDate.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli())
                        .let { Instant.ofEpochMilli(it).atZone(zoneId).toLocalDate() }
                    val previewMillis = previewDate
                        .atTime(timePickerState.hour, timePickerState.minute)
                        .atZone(zoneId).toInstant().toEpochMilli()

                    Column(modifier = Modifier.padding(horizontal = 24.dp)) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "${DateUtils.formatFullDate(previewMillis)} ${DateUtils.formatTime(previewMillis)}",
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // ---- Quick-select chips ----
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 24.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        SuggestionChip(
                            onClick = {
                                val today = LocalDate.now(zoneId)
                                datePickerState.selectedDateMillis = today
                                    .atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
                            },
                            label = { Text("今天") },
                            shape = RoundedCornerShape(8.dp)
                        )
                        SuggestionChip(
                            onClick = {
                                val yesterday = LocalDate.now(zoneId).minusDays(1)
                                datePickerState.selectedDateMillis = yesterday
                                    .atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
                            },
                            label = { Text("昨天") },
                            shape = RoundedCornerShape(8.dp)
                        )
                        SuggestionChip(
                            onClick = { sheetKey++ },
                            label = { Text("现在") },
                            shape = RoundedCornerShape(8.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // ---- Date Picker ----
                    DatePicker(
                        state = datePickerState,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp),
                        title = null,
                        headline = null,
                        showModeToggle = false
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    // ---- Time Picker ----
                    Text(
                        text = "时间",
                        style = MaterialTheme.typography.titleSmall,
                        modifier = Modifier.padding(start = 24.dp, bottom = 4.dp)
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        TimeInput(state = timePickerState)
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    // ---- Confirm button ----
                    Button(
                        onClick = {
                            val dateMillis = datePickerState.selectedDateMillis
                                ?: initialDate.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
                            val date = Instant.ofEpochMilli(dateMillis)
                                .atZone(zoneId).toLocalDate()
                            val result = date
                                .atTime(timePickerState.hour, timePickerState.minute)
                                .atZone(zoneId).toInstant().toEpochMilli()
                            onDateTimeSelected(result)
                            showSheet = false
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 24.dp)
                            .height(52.dp),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("确定", style = MaterialTheme.typography.titleMedium)
                    }
                }
            }
        }
    }
}
