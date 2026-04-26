package com.yuzubaby.app.ui.screen.stats

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Today
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.yuzubaby.app.data.model.RecordType
import com.yuzubaby.app.ui.component.DailyStatsRow
import com.yuzubaby.app.ui.component.RecordListItem
import com.yuzubaby.app.ui.component.SimpleBarChart
import com.yuzubaby.app.ui.component.StatItem
import com.yuzubaby.app.ui.component.composeColor

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StatsScreen(
    navController: NavController,
    viewModel: StatsViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("统计") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "返回")
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Mode-aware date navigation
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = { viewModel.goToPreviousPeriod() }) {
                    Icon(Icons.Default.ChevronLeft, contentDescription = "前一个时段")
                }

                Text(
                    text = state.chartTitle,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.weight(1f)
                )

                IconButton(onClick = { viewModel.goToNextPeriod() }) {
                    Icon(Icons.Default.ChevronRight, contentDescription = "后一个时段")
                }
            }

            // View mode toggle
            SingleChoiceSegmentedButtonRow(
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .padding(horizontal = 16.dp)
            ) {
                SegmentedButton(
                    onClick = { viewModel.setViewMode(StatsViewMode.DAY) },
                    selected = state.viewMode == StatsViewMode.DAY,
                    shape = SegmentedButtonDefaults.itemShape(index = 0, count = 3)
                ) { Text("日") }
                SegmentedButton(
                    onClick = { viewModel.setViewMode(StatsViewMode.WEEK) },
                    selected = state.viewMode == StatsViewMode.WEEK,
                    shape = SegmentedButtonDefaults.itemShape(index = 1, count = 3)
                ) { Text("周") }
                SegmentedButton(
                    onClick = { viewModel.setViewMode(StatsViewMode.MONTH) },
                    selected = state.viewMode == StatsViewMode.MONTH,
                    shape = SegmentedButtonDefaults.itemShape(index = 2, count = 3)
                ) { Text("月") }
            }

            // Go to today / current period
            if (!state.isToday) {
                TextButton(
                    onClick = { viewModel.goToToday() },
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                ) {
                    Icon(
                        Icons.Default.Today,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("回到今天")
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            // Stats summary row with type colors
            DailyStatsRow(
                stats = listOf(
                    StatItem("喂奶", state.feedCount.toString(), "🍼", tintColor = RecordType.FEED.composeColor),
                    StatItem("尿布", state.diaperCount.toString(), "💩", tintColor = RecordType.DIAPER.composeColor),
                    StatItem("睡眠", "${state.sleepHours.toInt()}h", "💤", tintColor = RecordType.SLEEP.composeColor),
                    StatItem("奶瓶", "${state.bottleAmount.toInt()}ml", "🍼", tintColor = RecordType.BOTTLE.composeColor)
                )
            )

            // Chart for week / month views
            if (state.viewMode == StatsViewMode.WEEK && state.weeklyData.isNotEmpty()) {
                Spacer(modifier = Modifier.height(8.dp))
                SimpleBarChart(
                    data = state.weeklyData,
                    modifier = Modifier.padding(horizontal = 8.dp)
                )
            }

            if (state.viewMode == StatsViewMode.MONTH && state.monthlyData.isNotEmpty()) {
                Spacer(modifier = Modifier.height(8.dp))
                SimpleBarChart(
                    data = state.monthlyData,
                    modifier = Modifier.padding(horizontal = 8.dp)
                )
            }

            HorizontalDivider(modifier = Modifier.padding(top = 8.dp))

            // Records list
            if (state.records.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "该时段还没有记录",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    items(state.records, key = { it.id }) { record ->
                        val recordType = RecordType.fromName(record.type)
                        RecordListItem(
                            type = record.type,
                            startTime = record.startTime,
                            endTime = record.endTime,
                            amount = record.amount,
                            note = record.note,
                            diaperType = record.diaperType,
                            side = record.side,
                            color = recordType?.composeColor ?: MaterialTheme.colorScheme.outline,
                            onClick = {
                                navController.navigate("record?recordId=${record.id}")
                            }
                        )
                    }
                }
            }
        }
    }
}
