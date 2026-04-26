package com.yuzubaby.app.ui.screen.record

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.yuzubaby.app.data.model.DiaperType
import com.yuzubaby.app.data.model.FeedSide
import com.yuzubaby.app.data.model.RecordType
import com.yuzubaby.app.ui.NavRoute
import com.yuzubaby.app.ui.component.AmountInputField
import com.yuzubaby.app.ui.component.ConfirmDeleteDialog
import com.yuzubaby.app.ui.component.DateTimePickerButton
import com.yuzubaby.app.ui.component.TypeSelectorGrid

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RecordScreen(
    navController: NavController,
    recordId: String? = null,
    viewModel: RecordViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(recordId) {
        if (recordId != null) {
            if (recordId.startsWith("__new__")) {
                val typeName = recordId.removePrefix("__new__")
                val type = try { RecordType.valueOf(typeName) } catch (_: Exception) { null }
                type?.let { viewModel.setType(it) }
            } else {
                viewModel.loadRecord(recordId)
            }
        }
    }

    // Unified back-navigation trigger (single key to avoid double-pop race)
    val shouldGoBack = state.saved || state.deleted
    LaunchedEffect(shouldGoBack) {
        if (shouldGoBack) {
            try {
                navController.popBackStack(NavRoute.Home.route, inclusive = false)
            } catch (_: Exception) {
                // navigation might fail during rapid state changes
            }
        }
    }

    DisposableEffect(Unit) {
        onDispose { viewModel.reset() }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(if (state.isEditing) "编辑记录" else "新记录")
                },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "返回")
                    }
                },
                actions = {
                    if (state.isEditing) {
                        IconButton(onClick = { viewModel.showDeleteConfirmation() }) {
                            Icon(
                                Icons.Default.Delete,
                                contentDescription = "删除",
                                tint = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
        ) {
            // Type selector (always shown for new, editable for existing)
            Text(
                text = "选择类型",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(start = 16.dp, top = 8.dp, bottom = 8.dp)
            )
            TypeSelectorGrid(
                selectedType = state.recordType,
                onTypeSelected = { viewModel.setType(it) }
            )

            if (state.recordType != null) {
                Spacer(modifier = Modifier.height(16.dp))

                // Contextual fields based on type
                when (state.recordType) {
                    RecordType.DIAPER -> {
                        Text(
                            text = "尿布类型",
                            style = MaterialTheme.typography.titleSmall,
                            modifier = Modifier.padding(start = 16.dp, bottom = 8.dp)
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            DiaperType.entries.forEach { dt ->
                                FilterChip(
                                    selected = state.diaperType == dt,
                                    onClick = { viewModel.setDiaperType(dt) },
                                    label = { Text(dt.label) }
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                    }
                    RecordType.FEED -> {
                        Text(
                            text = "喂养侧",
                            style = MaterialTheme.typography.titleSmall,
                            modifier = Modifier.padding(start = 16.dp, bottom = 8.dp)
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            FeedSide.entries.forEach { fs ->
                                FilterChip(
                                    selected = state.side == fs,
                                    onClick = { viewModel.setSide(fs) },
                                    label = { Text(fs.label) }
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                    }
                    RecordType.BOTTLE, RecordType.PUMP -> {
                        AmountInputField(
                            value = state.amount,
                            onValueChange = { viewModel.setAmount(it) },
                            unit = "ml"
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                    }
                    RecordType.SLEEP -> {
                        AmountInputField(
                            value = state.amount,
                            onValueChange = { viewModel.setAmount(it) },
                            unit = "小时",
                            label = "时长"
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                    }
                    else -> {}
                }

                // Start time
                Text(
                    text = "时间",
                    style = MaterialTheme.typography.titleSmall,
                    modifier = Modifier.padding(start = 16.dp, bottom = 8.dp)
                )
                DateTimePickerButton(
                    label = "开始时间",
                    millis = state.startTime,
                    onDateTimeSelected = { viewModel.setStartTime(it) }
                )

                if (state.recordType in listOf(
                        RecordType.SLEEP, RecordType.FEED,
                        RecordType.BOTTLE, RecordType.BATH
                    )) {
                    Spacer(modifier = Modifier.height(8.dp))
                    DateTimePickerButton(
                        label = "结束时间",
                        millis = state.endTime ?: state.startTime,
                        onDateTimeSelected = { viewModel.setEndTime(it) }
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Note
                OutlinedTextField(
                    value = state.note,
                    onValueChange = { viewModel.setNote(it) },
                    label = { Text("备注") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    minLines = 2,
                    maxLines = 4,
                    shape = MaterialTheme.shapes.medium
                )

                // Save error
                val saveError = state.saveError
                if (saveError != null) {
                    Text(
                        text = saveError,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 8.dp)
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Save button
                Button(
                    onClick = { viewModel.save() },
                    enabled = !state.isSaving,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .height(50.dp),
                    shape = MaterialTheme.shapes.medium
                ) {
                    if (state.isSaving) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            strokeWidth = 2.dp,
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                    } else {
                        Text(
                            text = if (state.isEditing) "更新记录" else "保存记录",
                            style = MaterialTheme.typography.titleSmall
                        )
                    }
                }

                Spacer(modifier = Modifier.height(32.dp))
            }
        }
    }

    // Delete confirmation
    if (state.showDeleteDialog) {
        ConfirmDeleteDialog(
            onConfirm = { viewModel.delete() },
            onDismiss = { viewModel.dismissDeleteDialog() }
        )
    }
}
