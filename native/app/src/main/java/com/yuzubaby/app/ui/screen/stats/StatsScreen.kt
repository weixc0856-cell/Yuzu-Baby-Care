package com.yuzubaby.app.ui.screen.stats

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Today
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.yuzubaby.app.ui.component.DailyStatsRow
import com.yuzubaby.app.ui.component.RecordListItem
import com.yuzubaby.app.ui.component.StatItem
import com.yuzubaby.app.util.DateUtils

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
                title = { Text("历史记录") },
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
            // Date navigation
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = { viewModel.goToPreviousDay() }) {
                    Icon(Icons.Default.ChevronLeft, contentDescription = "前一天")
                }

                Text(
                    text = DateUtils.formatFullDate(state.selectedDate),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    textAlign = TextAlign.Center
                )

                IconButton(onClick = { viewModel.goToNextDay() }) {
                    Icon(Icons.Default.ChevronRight, contentDescription = "后一天")
                }
            }

            // Go to today button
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

            Spacer(modifier = Modifier.height(8.dp))

            // Mini stats
            DailyStatsRow(
                stats = listOf(
                    StatItem("喂奶", state.feedCount.toString(), "🍼"),
                    StatItem("尿布", state.diaperCount.toString(), "💩"),
                    StatItem("睡眠", "${state.sleepHours.toInt()}h", "💤"),
                    StatItem("奶瓶", "${state.bottleAmount.toInt()}ml", "🍼")
                )
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Records list
            if (state.records.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "这一天还没有记录",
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
                        RecordListItem(
                            type = record.type,
                            startTime = record.startTime,
                            endTime = record.endTime,
                            amount = record.amount,
                            note = record.note,
                            diaperType = record.diaperType,
                            side = record.side,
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
