package com.yuzubaby.app.ui.component

import android.graphics.Paint
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.yuzubaby.app.data.model.RecordType
import com.yuzubaby.app.ui.component.composeColor
import com.yuzubaby.app.ui.screen.stats.DailyAggregate
import kotlin.math.ceil
import kotlin.math.max
import kotlin.math.roundToInt

data class ChartMetric(
    val label: String,
    val color: Color,
    val getValue: (DailyAggregate) -> Double
)

private val defaultMetrics = listOf(
    ChartMetric("喂奶", RecordType.FEED.composeColor, { it.feedCount.toDouble() }),
    ChartMetric("尿布", RecordType.DIAPER.composeColor, { it.diaperCount.toDouble() }),
    ChartMetric("睡眠", RecordType.SLEEP.composeColor, { it.sleepHours })
)

@Composable
fun SimpleBarChart(
    data: List<DailyAggregate>,
    modifier: Modifier = Modifier,
    metrics: List<ChartMetric> = defaultMetrics
) {
    if (data.isEmpty()) return

    val textColor = MaterialTheme.colorScheme.onSurfaceVariant
    val gridColor = MaterialTheme.colorScheme.outlineVariant
    val density = LocalDensity.current

    val labelPaint = remember(textColor, density) {
        Paint().apply {
            color = textColor.toArgb()
            textSize = 10f * density.density
            textAlign = Paint.Align.RIGHT
            isAntiAlias = true
        }
    }

    Column(modifier = modifier.fillMaxWidth()) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(180.dp)
        ) {
            val leftPad = 36f * density.density
            val bottomPad = 24f * density.density
            val topPad = 4f * density.density
            val chartW = size.width - leftPad
            val chartH = size.height - bottomPad - topPad

            if (chartH <= 0f || chartW <= 0f) return@Canvas

            // Compute max value across all metrics
            var maxVal = 1.0
            for (d in data) {
                for (m in metrics) {
                    maxVal = max(maxVal, m.getValue(d))
                }
            }
            val gridMax = ceil(maxVal * 1.15).coerceAtLeast(1.0).toFloat()
            val gridStep = when {
                gridMax <= 2f -> 1f
                gridMax <= 5f -> 2f
                gridMax <= 10f -> 5f
                else -> (gridMax / 4f).let { ceil(it / 5f) * 5f }
            }

            // Grid lines and Y-axis labels
            var y = 0f
            while (y <= gridMax + 0.01f) {
                val yPos = topPad + chartH * (1f - y / gridMax)
                drawLine(
                    gridColor,
                    Offset(leftPad, yPos),
                    Offset(size.width, yPos),
                    strokeWidth = 0.5f * density.density
                )
                val label = if (y == y.roundToInt().toFloat()) {
                    y.roundToInt().toString()
                } else {
                    "%.1f".format(y)
                }
                drawContext.canvas.nativeCanvas.drawText(
                    label,
                    leftPad - 4f * density.density,
                    yPos + 4f * density.density,
                    labelPaint
                )
                y += gridStep
            }

            // Grouped bars
            val groupW = chartW / data.size
            val n = metrics.size
            val gap = 2f * density.density
            val barW = (groupW - gap * 2) / n

            for ((di, agg) in data.withIndex()) {
                val gx = leftPad + di * groupW
                for ((mi, m) in metrics.withIndex()) {
                    val v = m.getValue(agg).toFloat()
                    if (v <= 0f) continue
                    val barH = (v / gridMax) * chartH
                    val bx = gx + gap + mi * barW
                    val by = topPad + chartH - barH
                    drawRoundRect(
                        color = m.color,
                        topLeft = Offset(bx, by),
                        size = Size(barW.coerceAtLeast(1f), barH),
                        cornerRadius = CornerRadius(3f * density.density)
                    )
                }
            }
        }

        // X-axis labels
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 36.dp, end = 4.dp),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            data.forEach { agg ->
                Text(
                    text = agg.label,
                    style = MaterialTheme.typography.labelSmall,
                    color = textColor,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.weight(1f),
                    maxLines = 1
                )
            }
        }

        // Legend
        Spacer(modifier = Modifier.height(6.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center
        ) {
            metrics.forEach { m ->
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .background(m.color, RoundedCornerShape(2.dp))
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(m.label, style = MaterialTheme.typography.labelSmall, color = textColor)
                }
            }
        }
    }
}
