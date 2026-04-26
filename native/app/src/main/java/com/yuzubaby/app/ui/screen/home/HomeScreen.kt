package com.yuzubaby.app.ui.screen.home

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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.yuzubaby.app.data.model.RecordType
import com.yuzubaby.app.ui.NavRoute
import com.yuzubaby.app.ui.component.BabyHeader
import com.yuzubaby.app.ui.component.ConfirmDeleteDialog
import com.yuzubaby.app.ui.component.DailyStatsRow
import com.yuzubaby.app.ui.component.QuickAddCard
import com.yuzubaby.app.ui.component.RecordListItem
import com.yuzubaby.app.ui.component.StatItem
import com.yuzubaby.app.ui.screen.home.HomeViewModel.Companion.computeDailyStats
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun HomeScreen(
    navController: NavController,
    viewModel: HomeViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val deleteTarget by viewModel.deleteState.collectAsStateWithLifecycle()

    val tabs = listOf("时间线", "统计")
    val pagerState = rememberPagerState(pageCount = { tabs.size })
    val scope = rememberCoroutineScope()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
    ) {
        // Compact header: title + settings
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "柚子宝宝",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.weight(1f))
            IconButton(
                onClick = { navController.navigate("settings") },
                modifier = Modifier.size(36.dp)
            ) {
                Icon(
                    Icons.Filled.Settings,
                    contentDescription = "设置",
                    modifier = Modifier.size(20.dp)
                )
            }
        }

        // Baby header
            BabyHeader(
                name = state.babyName,
                birthDate = state.babyBirthDate,
                todayDate = state.todayDate
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Quick add grid (3 columns, 2 rows)
            val quickTypes = listOf(
                RecordType.FEED, RecordType.BOTTLE, RecordType.DIAPER,
                RecordType.SLEEP, RecordType.BATH, RecordType.NOTE
            )
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                for (rowIndex in 0..1) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        for (colIndex in 0..2) {
                            val type = quickTypes[rowIndex * 3 + colIndex]
                            QuickAddCard(
                                emoji = type.emoji,
                                label = type.label,
                                onClick = {
                                    navController.navigate(
                                        NavRoute.Record.createRoute(recordId = "__new__${type.name}")
                                    )
                                },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Daily stats
            val stats = state.stats
            DailyStatsRow(
                stats = listOf(
                    StatItem("喂奶", stats.feedCount.toString(), "🍼"),
                    StatItem("尿布", stats.diaperCount.toString(), "💩"),
                    StatItem("睡眠", "${stats.sleepDuration.toInt()}h", "💤"),
                    StatItem("奶瓶", "${stats.bottleAmount.toInt()}ml", "🍼")
                )
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Tab row
            TabRow(
                selectedTabIndex = pagerState.currentPage
            ) {
                tabs.forEachIndexed { index, title ->
                    Tab(
                        selected = pagerState.currentPage == index,
                        onClick = {
                            scope.launch { pagerState.animateScrollToPage(index) }
                        },
                        text = {
                            Text(
                                text = title,
                                fontWeight = if (pagerState.currentPage == index)
                                    FontWeight.Bold else FontWeight.Normal
                            )
                        }
                    )
                }
            }

            // Content
            HorizontalPager(
                state = pagerState,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            ) { page ->
                when (page) {
                    0 -> {
                        // Timeline
                        if (state.records.isEmpty()) {
                            Box(
                                modifier = Modifier.fillMaxSize(),
                                contentAlignment = androidx.compose.ui.Alignment.Center
                            ) {
                                Text(
                                    text = "今天还没有记录\n点击上方按钮快速添加",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        } else {
                            LazyColumn(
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
                                        },
                                        onLongClick = { viewModel.showDeleteConfirmation(record) }
                                    )
                                }
                            }
                        }
                    }
                    1 -> {
                        // Stats summary for today
                        Column(
                            modifier = Modifier.fillMaxSize(),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            val s = stats
                            StatCard("母乳", s.feedCount.toString(), "次")
                            StatCard("奶瓶", "${s.bottleAmount.toInt()}ml", "${s.bottleCount}次")
                            StatCard("尿布", s.diaperCount.toString(), "次")
                            StatCard("睡觉", "${s.sleepDuration.toInt()}h", "${s.sleepCount}次")
                            StatCard("洗澡", s.bathCount.toString(), "次")
                            StatCard("吸奶", s.pumpCount.toString(), "次")
                            StatCard("喂药", s.medicineCount.toString(), "次")
                        }
                    }
                }
            }
    }

    // Delete confirmation dialog
    if (deleteTarget != null) {
        ConfirmDeleteDialog(
            onConfirm = { viewModel.confirmDelete() },
            onDismiss = { viewModel.dismissDeleteDialog() }
        )
    }
}

@Composable
private fun StatCard(label: String, value: String, unit: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(text = label, style = MaterialTheme.typography.bodyLarge)
            Text(
                text = "$value $unit",
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}
