package com.mofit.app.ui.record

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.mofit.app.ui.theme.Green
import com.mofit.app.ui.theme.OnSurface
import com.mofit.app.ui.theme.OnSurfaceVariant
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ManualInputScreen(
    workoutId: Long?,
    onBack: () -> Unit,
    viewModel: ManualInputViewModel = hiltViewModel(),
) {
    val isEdit = workoutId != null && workoutId > 0
    val existingRecord by viewModel.existingRecord.collectAsState()

    var date by remember { mutableStateOf(LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE)) }
    var totalSets by remember { mutableStateOf("3") }
    var repsPerSet by remember { mutableStateOf("10") }
    var weightKg by remember { mutableStateOf("0") }
    var showDatePicker by remember { mutableStateOf(false) }
    var initialized by remember { mutableStateOf(false) }

    LaunchedEffect(workoutId) {
        if (isEdit) {
            viewModel.loadRecord(workoutId!!)
        }
    }

    LaunchedEffect(existingRecord) {
        val record = existingRecord
        if (record != null && !initialized) {
            date = record.date
            totalSets = record.totalSets.toString()
            repsPerSet = if (record.totalSets > 0) (record.totalReps / record.totalSets).toString() else "0"
            weightKg = record.weightKg.toString()
            initialized = true
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (isEdit) "기록 수정" else "기록 추가") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "뒤로")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                ),
            )
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            // 운동 종류
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text("운동 종류", color = OnSurfaceVariant)
                    Text("스쿼트", color = OnSurface)
                }
            }

            // 날짜
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier.fillMaxWidth(),
                onClick = { showDatePicker = true },
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text("날짜", color = OnSurfaceVariant)
                    Text(date, color = OnSurface)
                }
            }

            // 총 세트 수
            OutlinedTextField(
                value = totalSets,
                onValueChange = { value ->
                    val filtered = value.filter { it.isDigit() }
                    val num = filtered.toIntOrNull() ?: 0
                    totalSets = if (num > 20) "20" else filtered
                },
                label = { Text("총 세트 수 (1~20)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
            )

            // 세트당 횟수
            OutlinedTextField(
                value = repsPerSet,
                onValueChange = { value ->
                    val filtered = value.filter { it.isDigit() }
                    val num = filtered.toIntOrNull() ?: 0
                    repsPerSet = if (num > 100) "100" else filtered
                },
                label = { Text("세트당 횟수 (1~100)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
            )

            // 중량
            OutlinedTextField(
                value = weightKg,
                onValueChange = { value ->
                    val filtered = value.filter { it.isDigit() || it == '.' }
                    val num = filtered.toDoubleOrNull() ?: 0.0
                    weightKg = if (num > 300) "300" else filtered
                },
                label = { Text("중량 kg (0=맨몸, 최대 300)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
            )

            Spacer(modifier = Modifier.height(16.dp))

            // 저장 버튼
            Button(
                onClick = {
                    val sets = totalSets.toIntOrNull() ?: 0
                    val reps = repsPerSet.toIntOrNull() ?: 0
                    val weight = weightKg.toDoubleOrNull() ?: 0.0
                    if (sets > 0 && reps > 0) {
                        viewModel.saveRecord(
                            existingId = if (isEdit) workoutId!! else null,
                            date = date,
                            totalSets = sets,
                            repsPerSet = reps,
                            weightKg = weight,
                        )
                        onBack()
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Green),
                shape = RoundedCornerShape(16.dp),
            ) {
                Text(
                    text = if (isEdit) "수정 완료" else "저장",
                    style = MaterialTheme.typography.bodyLarge,
                    color = OnSurface,
                )
            }
        }
    }

    if (showDatePicker) {
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = LocalDate.parse(date).atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()
        )
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    datePickerState.selectedDateMillis?.let { millis ->
                        date = Instant.ofEpochMilli(millis)
                            .atZone(ZoneId.systemDefault())
                            .toLocalDate()
                            .format(DateTimeFormatter.ISO_LOCAL_DATE)
                    }
                    showDatePicker = false
                }) {
                    Text("확인")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text("취소")
                }
            },
        ) {
            DatePicker(state = datePickerState)
        }
    }
}
