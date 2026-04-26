package com.yuzubaby.app.ui.screen.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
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
import com.yuzubaby.app.ui.component.TypeSelectorGrid
import com.yuzubaby.app.ui.component.composeColor
import kotlinx.coroutines.launch

// Types that support inline quick-add (no navigation to RecordScreen)
private val quickAddTypes = listOf(
    RecordType.FEED, RecordType.DIAPER,
    RecordType.BOTTLE, RecordType.SLEEP,
    RecordType.BATH, RecordType.NOTE
)

// Types that navigate to RecordScreen for additional input
private val needFormTypes = setOf(
    RecordType.BOTTLE, RecordType.SLEEP,
    RecordType.BATH, RecordType.PUMP,
    RecordType.MEDICINE, RecordType.NOTE
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    navController: NavController,
    viewModel: HomeViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val deleteTarget by viewModel.deleteState.collectAsStateWithLifecycle()
    val fabSheetVisible by viewModel.fabSheetVisible.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    // Collect snackbar events
    LaunchedEffect(Unit) {
        viewModel.snackbarEvent.collect { event ->
            val result = snackbarHostState.showSnackbar(
                message = event.message,
                actionLabel = "撤销"
            )
            if (result == SnackbarResult.ActionPerformed) {
                viewModel.undoQuickAdd(event.recordId)
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
    ) {
        Column(
            modifier = Modifier.fillMaxSize()
        ) {
            // Baby header (compact)
            BabyHeader(
                onSettingsClick = { navController.navigate("settings") },
                name = state.babyName,
                birthDate = state.babyBirthDate,
                todayDate = state.todayDate
            )

            // Last feed status
            state.lastFeedAgoText?.let { text ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = RecordType.FEED.composeColor.copy(alpha = 0.12f)
                    ),
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                ) {
                    Text(
                        text = text,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Medium,
                        color = RecordType.FEED.composeColor,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
            }

            // Quick add horizontal scroll
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(quickAddTypes, key = { it.name }) { type ->
                    QuickAddCard(
                        emoji = type.emoji,
                        label = type.label,
                        containerColor = type.composeColor.copy(alpha = 0.25f),
                        onClick = {
                            if (type in needFormTypes) {
                                navController.navigate(
                                    NavRoute.Record.createRoute(recordId = "__new__${type.name}")
                                )
                            } else {
                                viewModel.onQuickAdd(type)
                            }
                        },
                        modifier = Modifier.width(90.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Daily stats
            val stats = state.stats
            DailyStatsRow(
                stats = listOf(
                    StatItem("喂奶", stats.feedCount.toString(), "🍼", tintColor = RecordType.FEED.composeColor),
                    StatItem("尿布", stats.diaperCount.toString(), "💩", tintColor = RecordType.DIAPER.composeColor),
                    StatItem("睡眠", "${stats.sleepDuration.toInt()}h", "💤", tintColor = RecordType.SLEEP.composeColor),
                    StatItem("奶瓶", "${stats.bottleAmount.toInt()}ml", "🍼", tintColor = RecordType.BOTTLE.composeColor)
                )
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Timeline (main content area)
            if (state.records.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "今天还没有记录\n点击上方按钮快速添加",
                        style = MaterialTheme.typography.bodyMedium,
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
                        val recordType = com.yuzubaby.app.data.model.RecordType.fromName(record.type)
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
                            },
                            onLongClick = { viewModel.showDeleteConfirmation(record) }
                        )
                    }
                }
            }
        }

        // FAB
        FloatingActionButton(
            onClick = { viewModel.showFabSheet() },
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp)
        ) {
            Icon(Icons.Default.Add, contentDescription = "添加记录")
        }

        // Snackbar
        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier.align(Alignment.BottomCenter)
        )

        // FAB bottom sheet
        if (fabSheetVisible) {
            ModalBottomSheet(
                onDismissRequest = { viewModel.hideFabSheet() },
                sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
            ) {
                Column(
                    modifier = Modifier.padding(bottom = 32.dp)
                ) {
                    Text(
                        text = "选择记录类型",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(start = 16.dp, bottom = 12.dp)
                    )
                    TypeSelectorGrid(
                        selectedType = null,
                        onTypeSelected = { type ->
                            viewModel.hideFabSheet()
                            navController.navigate(
                                NavRoute.Record.createRoute(recordId = "__new__${type.name}")
                            )
                        }
                    )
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
