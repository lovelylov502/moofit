package com.mofit.app.ui.home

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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.mofit.app.ui.theme.Green
import com.mofit.app.ui.theme.OnSurface
import com.mofit.app.ui.theme.OnSurfaceVariant
import com.mofit.app.util.formatSecondsToMmSs

@Composable
fun HomeScreen(
    onNavigateToTracking: () -> Unit,
    onNavigateToProfile: () -> Unit,
    viewModel: HomeViewModel = hiltViewModel(),
) {
    val todayRecord by viewModel.todayRecord.collectAsState()
    var selectedExercise by remember { mutableStateOf("스쿼트") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 16.dp),
    ) {
        // 상단 타이틀 + 프로필 아이콘
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "모핏",
                style = MaterialTheme.typography.headlineLarge,
                color = OnSurface,
            )
            IconButton(onClick = onNavigateToProfile) {
                Icon(
                    imageVector = Icons.Default.Person,
                    contentDescription = "프로필",
                    tint = OnSurface,
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // 오늘의 기록 카드
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surface,
            modifier = Modifier.fillMaxWidth(),
        ) {
            val record = todayRecord
            if (record != null) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text(
                        text = "오늘의 기록",
                        style = MaterialTheme.typography.titleLarge,
                        color = OnSurface,
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        StatItem(label = "세트", value = "${record.totalSets}")
                        StatItem(label = "총 횟수", value = "${record.totalReps}")
                        StatItem(label = "중량", value = "${record.weightKg}kg")
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        StatItem(label = "운동시간", value = formatSecondsToMmSs(record.durationSec))
                        StatItem(label = "휴식시간", value = formatSecondsToMmSs(record.restSec))
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            } else {
                val motivationalMessages = remember {
                    listOf(
                        "오늘도 한 세트 어때요?",
                        "몸이 기억할 거예요, 시작해볼까요?",
                        "어제보다 나은 오늘을 만들어봐요",
                        "작은 시작이 큰 변화를 만들어요",
                        "지금이 가장 좋은 타이밍이에요",
                        "오늘의 한 세트가 내일의 자신감이 돼요",
                    )
                }
                val message = remember { motivationalMessages.random() }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(40.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = message,
                        style = MaterialTheme.typography.bodyLarge,
                        color = OnSurfaceVariant,
                        textAlign = TextAlign.Center,
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(32.dp))

        // 운동 선택 섹션
        Text(
            text = "운동 선택",
            style = MaterialTheme.typography.titleLarge,
            color = OnSurface,
        )
        Spacer(modifier = Modifier.height(12.dp))

        ExerciseCard(
            name = "스쿼트",
            enabled = true,
            selected = selectedExercise == "스쿼트",
            onClick = { selectedExercise = "스쿼트" },
        )
        Spacer(modifier = Modifier.height(8.dp))
        ExerciseCard(name = "벤치프레스", enabled = false, selected = false, onClick = {})
        Spacer(modifier = Modifier.height(8.dp))
        ExerciseCard(name = "데드리프트", enabled = false, selected = false, onClick = {})

        Spacer(modifier = Modifier.height(32.dp))

        // 운동 시작 버튼
        Button(
            onClick = onNavigateToTracking,
            enabled = selectedExercise == "스쿼트",
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Green),
            shape = RoundedCornerShape(16.dp),
        ) {
            Text(
                text = "운동 시작하기",
                style = MaterialTheme.typography.bodyLarge,
                color = OnSurface,
            )
        }
    }
}

@Composable
private fun StatItem(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = OnSurfaceVariant,
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.titleLarge,
            color = OnSurface,
        )
    }
}

@Composable
private fun ExerciseCard(
    name: String,
    enabled: Boolean,
    selected: Boolean,
    onClick: () -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surface,
        border = if (selected) androidx.compose.foundation.BorderStroke(2.dp, Green) else null,
        modifier = Modifier
            .fillMaxWidth()
            .then(if (enabled) Modifier.clickable(onClick = onClick) else Modifier),
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = name,
                style = MaterialTheme.typography.bodyLarge,
                color = if (enabled) OnSurface else OnSurfaceVariant,
            )
            if (!enabled) {
                Spacer(modifier = Modifier.weight(1f))
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = OnSurfaceVariant.copy(alpha = 0.2f),
                ) {
                    Text(
                        text = "준비 중",
                        style = MaterialTheme.typography.labelMedium,
                        color = OnSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    )
                }
            }
        }
    }
}
