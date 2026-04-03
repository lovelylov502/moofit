package com.mofit.app.ui.record

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.mofit.app.domain.model.WorkoutRecord
import com.mofit.app.ui.theme.Green
import com.mofit.app.ui.theme.OnSurface
import com.mofit.app.ui.theme.OnSurfaceVariant
import com.mofit.app.util.formatSecondsToMmSs
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale

@Composable
fun RecordScreen(
    onNavigateToManualInput: (workoutId: Long?) -> Unit,
    viewModel: RecordViewModel = hiltViewModel(),
) {
    val viewMode by viewModel.viewMode.collectAsState()
    val selectedDate by viewModel.selectedDate.collectAsState()
    val records by viewModel.records.collectAsState()
    val allRecords by viewModel.allRecords.collectAsState()
    val currentMonth by viewModel.currentMonth.collectAsState()
    val workoutDates by viewModel.workoutDates.collectAsState()

    var showDeleteDialog by remember { mutableStateOf(false) }
    var deleteTargetId by remember { mutableLongStateOf(0L) }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(
                onClick = { onNavigateToManualInput(null) },
                containerColor = Green,
                contentColor = OnSurface,
            ) {
                Icon(Icons.Default.Add, contentDescription = "수동 입력")
            }
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp, vertical = 16.dp),
        ) {
            // 상단: 제목 + 뷰모드 토글
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "기록",
                    style = MaterialTheme.typography.headlineLarge,
                    color = OnSurface,
                )
                IconButton(onClick = { viewModel.toggleViewMode() }) {
                    Icon(
                        imageVector = if (viewMode == ViewMode.CALENDAR)
                            Icons.AutoMirrored.Filled.List else Icons.Default.DateRange,
                        contentDescription = "뷰 전환",
                        tint = OnSurface,
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            when (viewMode) {
                ViewMode.CALENDAR -> {
                    CalendarView(
                        currentMonth = currentMonth,
                        selectedDate = selectedDate,
                        workoutDates = workoutDates,
                        onDateSelected = { viewModel.selectDate(it) },
                        onMonthChanged = { viewModel.loadMonthData(it) },
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    if (records.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(40.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = "이 날은 쉬었어요",
                                style = MaterialTheme.typography.bodyLarge,
                                color = OnSurfaceVariant,
                            )
                        }
                    } else {
                        LazyColumn {
                            items(records, key = { it.id }) { record ->
                                RecordCard(
                                    record = record,
                                    onEdit = { onNavigateToManualInput(record.id) },
                                    onDelete = {
                                        deleteTargetId = record.id
                                        showDeleteDialog = true
                                    },
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                            }
                        }
                    }
                }

                ViewMode.LIST -> {
                    if (allRecords.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(40.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = "아직 운동 기록이 없어요\n첫 운동을 시작해보세요!",
                                style = MaterialTheme.typography.bodyLarge,
                                color = OnSurfaceVariant,
                                textAlign = TextAlign.Center,
                            )
                        }
                    } else {
                        LazyColumn {
                            items(allRecords, key = { it.id }) { record ->
                                RecordCard(
                                    record = record,
                                    showDate = true,
                                    onEdit = { onNavigateToManualInput(record.id) },
                                    onDelete = {
                                        deleteTargetId = record.id
                                        showDeleteDialog = true
                                    },
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                            }
                        }
                    }
                }
            }
        }
    }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("기록 삭제") },
            text = { Text("이 운동 기록을 삭제할까요?") },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.deleteRecord(deleteTargetId)
                    showDeleteDialog = false
                }) {
                    Text("삭제", color = com.mofit.app.ui.theme.Red)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) {
                    Text("취소")
                }
            },
        )
    }
}

@Composable
private fun CalendarView(
    currentMonth: YearMonth,
    selectedDate: String,
    workoutDates: Set<String>,
    onDateSelected: (String) -> Unit,
    onMonthChanged: (YearMonth) -> Unit,
) {
    val formatter = DateTimeFormatter.ISO_LOCAL_DATE
    val dayHeaders = listOf("일", "월", "화", "수", "목", "금", "토")

    Column {
        // 월 네비게이션
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = { onMonthChanged(currentMonth.minusMonths(1)) }) {
                Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = "이전 달", tint = OnSurface)
            }
            Text(
                text = "${currentMonth.year}년 ${currentMonth.monthValue}월",
                style = MaterialTheme.typography.titleMedium,
                color = OnSurface,
            )
            IconButton(onClick = { onMonthChanged(currentMonth.plusMonths(1)) }) {
                Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = "다음 달", tint = OnSurface)
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // 요일 헤더
        Row(modifier = Modifier.fillMaxWidth()) {
            dayHeaders.forEach { day ->
                Text(
                    text = day,
                    modifier = Modifier.weight(1f),
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.labelMedium,
                    color = OnSurfaceVariant,
                )
            }
        }

        Spacer(modifier = Modifier.height(4.dp))

        // 캘린더 그리드
        val firstDay = currentMonth.atDay(1)
        val firstDayOfWeek = firstDay.dayOfWeek.value % 7 // 일=0
        val daysInMonth = currentMonth.lengthOfMonth()
        val totalCells = firstDayOfWeek + daysInMonth

        LazyVerticalGrid(
            columns = GridCells.Fixed(7),
            modifier = Modifier.height(((((totalCells + 6) / 7) * 48) + 8).dp),
            userScrollEnabled = false,
        ) {
            // 빈 셀 (이전 달)
            items(firstDayOfWeek) {
                Box(modifier = Modifier.size(48.dp))
            }
            // 날짜 셀
            items(daysInMonth) { index ->
                val day = index + 1
                val date = currentMonth.atDay(day)
                val dateStr = date.format(formatter)
                val isSelected = dateStr == selectedDate
                val hasWorkout = dateStr in workoutDates

                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .then(
                            if (isSelected) Modifier.background(Green, CircleShape)
                            else Modifier
                        )
                        .clickable { onDateSelected(dateStr) },
                    contentAlignment = Alignment.Center,
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "$day",
                            style = MaterialTheme.typography.bodyMedium,
                            color = if (isSelected) OnSurface else OnSurface.copy(alpha = 0.87f),
                        )
                        if (hasWorkout && !isSelected) {
                            Box(
                                modifier = Modifier
                                    .size(4.dp)
                                    .background(Green, CircleShape),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun RecordCard(
    record: WorkoutRecord,
    showDate: Boolean = false,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
) {
    var expanded by remember { mutableStateOf(false) }

    Surface(
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surface,
        modifier = Modifier
            .fillMaxWidth()
            .clickable { expanded = !expanded },
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            if (showDate) {
                Text(
                    text = record.date,
                    style = MaterialTheme.typography.labelMedium,
                    color = OnSurfaceVariant,
                )
                Spacer(modifier = Modifier.height(4.dp))
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = if (record.exerciseType == "squat") "스쿼트" else record.exerciseType,
                    style = MaterialTheme.typography.titleMedium,
                    color = OnSurface,
                )
                if (record.isManual) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = OnSurfaceVariant.copy(alpha = 0.2f),
                    ) {
                        Text(
                            text = "수동",
                            style = MaterialTheme.typography.labelSmall,
                            color = OnSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                Text(
                    text = "${record.totalSets}세트",
                    style = MaterialTheme.typography.bodyMedium,
                    color = OnSurfaceVariant,
                )
                Text(
                    text = "${record.totalReps}회",
                    style = MaterialTheme.typography.bodyMedium,
                    color = OnSurfaceVariant,
                )
                Text(
                    text = if (record.weightKg == 0.0) "맨몸" else "${record.weightKg}kg",
                    style = MaterialTheme.typography.bodyMedium,
                    color = OnSurfaceVariant,
                )
                if (record.durationSec > 0) {
                    Text(
                        text = formatSecondsToMmSs(record.durationSec),
                        style = MaterialTheme.typography.bodyMedium,
                        color = OnSurfaceVariant,
                    )
                }
            }

            AnimatedVisibility(visible = expanded) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 12.dp),
                    horizontalArrangement = Arrangement.End,
                ) {
                    IconButton(onClick = onEdit) {
                        Icon(
                            Icons.Default.Edit,
                            contentDescription = "수정",
                            tint = OnSurfaceVariant,
                        )
                    }
                    IconButton(onClick = onDelete) {
                        Icon(
                            Icons.Default.Delete,
                            contentDescription = "삭제",
                            tint = com.mofit.app.ui.theme.Red,
                        )
                    }
                }
            }
        }
    }
}
