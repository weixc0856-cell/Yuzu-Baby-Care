package com.yuzubaby.app.ui.component

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.yuzubaby.app.data.model.DiaperType
import com.yuzubaby.app.data.model.FeedSide
import com.yuzubaby.app.data.model.RecordType
import com.yuzubaby.app.util.DateUtils

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun RecordListItem(
    type: String,
    startTime: Long,
    endTime: Long?,
    amount: Double?,
    note: String?,
    diaperType: String?,
    side: String?,
    onClick: () -> Unit,
    onLongClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val recordType = try { RecordType.fromName(type) } catch (_: Exception) { null }
    val emoji = recordType?.emoji ?: "📝"
    val label = recordType?.label ?: type

    val detail = buildString {
        if (amount != null && recordType != null && recordType.unit.isNotEmpty()) {
            append("${formatAmount(amount)}${recordType.unit}")
        }
        if (diaperType != null) {
            val dt = try { DiaperType.valueOf(diaperType) } catch (_: Exception) { null }
            if (dt != null) {
                if (isNotEmpty()) append(" · ")
                append(dt.label)
            }
        }
        if (side != null) {
            val fs = try { FeedSide.valueOf(side) } catch (_: Exception) { null }
            if (fs != null) {
                if (isNotEmpty()) append(" · ")
                append(fs.label)
            }
        }
        if (note != null && note.isNotBlank()) {
            if (isNotEmpty()) append(" · ")
            append(note)
        }
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .combinedClickable(
                onClick = onClick,
                onLongClick = onLongClick
            ),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = emoji,
                fontSize = 24.sp,
                modifier = Modifier.size(40.dp)
            )

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold
                )
                if (detail.isNotEmpty()) {
                    Text(
                        text = detail,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Text(
                text = DateUtils.formatTime(startTime),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

private fun formatAmount(amount: Double): String {
    return if (amount == amount.toLong().toDouble()) {
        amount.toLong().toString()
    } else {
        String.format("%.1f", amount)
    }
}
