package com.mofit.app.ui.onboarding

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mofit.app.ui.theme.Green
import com.mofit.app.ui.theme.OnSurfaceVariant
import com.mofit.app.ui.theme.Surface

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OnboardingScreen(
    viewModel: OnboardingViewModel,
    onComplete: () -> Unit,
) {
    val state by viewModel.uiState.collectAsState()

    if (state.isComplete) {
        onComplete()
        return
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp),
    ) {
        Spacer(Modifier.height(16.dp))

        // Top bar: back + progress
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (state.currentStep > 0) {
                IconButton(onClick = { viewModel.prevStep() }) {
                    Icon(
                        Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "뒤로",
                        tint = Color.White,
                    )
                }
            } else {
                Spacer(Modifier.size(48.dp))
            }

            LinearProgressIndicator(
                progress = { (state.currentStep + 1) / 4f },
                modifier = Modifier
                    .weight(1f)
                    .height(4.dp)
                    .padding(horizontal = 8.dp),
                color = Green,
                trackColor = Surface,
            )

            Spacer(Modifier.size(48.dp))
        }

        Spacer(Modifier.height(32.dp))

        // Step content
        Box(modifier = Modifier.weight(1f)) {
            when (state.currentStep) {
                0 -> GenderStep(
                    selected = state.gender,
                    onSelect = viewModel::selectGender,
                )
                1 -> BodyInfoStep(
                    height = state.height,
                    weight = state.weight,
                    onHeightChange = viewModel::setHeight,
                    onWeightChange = viewModel::setWeight,
                )
                2 -> BodyTypeStep(
                    selected = state.bodyType,
                    onSelect = viewModel::selectBodyType,
                )
                3 -> GoalStep(
                    selected = state.goal,
                    onSelect = viewModel::selectGoal,
                )
            }
        }

        // Bottom button
        Button(
            onClick = {
                if (state.currentStep < 3) {
                    viewModel.nextStep()
                } else {
                    viewModel.saveProfile()
                }
            },
            enabled = viewModel.isNextEnabled,
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Green,
                disabledContainerColor = Surface,
            ),
            shape = RoundedCornerShape(12.dp),
        ) {
            Text(
                text = if (state.currentStep < 3) "다음" else "시작하기",
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold,
            )
        }

        Spacer(Modifier.height(32.dp))
    }
}

@Composable
private fun GenderStep(selected: String, onSelect: (String) -> Unit) {
    Column {
        Text(
            "성별을 선택해주세요",
            style = MaterialTheme.typography.titleLarge,
            color = Color.White,
        )
        Spacer(Modifier.height(32.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            listOf("남성", "여성").forEach { gender ->
                SelectionCard(
                    text = gender,
                    isSelected = selected == gender,
                    onClick = { onSelect(gender) },
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

@Composable
private fun BodyInfoStep(
    height: Int,
    weight: Int,
    onHeightChange: (Int) -> Unit,
    onWeightChange: (Int) -> Unit,
) {
    Column {
        Text(
            "신체 정보를 입력해주세요",
            style = MaterialTheme.typography.titleLarge,
            color = Color.White,
        )
        Spacer(Modifier.height(40.dp))

        // Height
        Text("키", color = OnSurfaceVariant, style = MaterialTheme.typography.bodyMedium)
        Spacer(Modifier.height(8.dp))
        Text(
            "${height}cm",
            style = MaterialTheme.typography.headlineLarge,
            color = Green,
            modifier = Modifier.fillMaxWidth(),
            textAlign = TextAlign.Center,
        )
        Slider(
            value = height.toFloat(),
            onValueChange = { onHeightChange(it.toInt()) },
            valueRange = 100f..250f,
            modifier = Modifier.fillMaxWidth(),
            colors = SliderDefaults.colors(
                thumbColor = Green,
                activeTrackColor = Green,
                inactiveTrackColor = Surface,
            ),
        )

        Spacer(Modifier.height(32.dp))

        // Weight
        Text("몸무게", color = OnSurfaceVariant, style = MaterialTheme.typography.bodyMedium)
        Spacer(Modifier.height(8.dp))
        Text(
            "${weight}kg",
            style = MaterialTheme.typography.headlineLarge,
            color = Green,
            modifier = Modifier.fillMaxWidth(),
            textAlign = TextAlign.Center,
        )
        Slider(
            value = weight.toFloat(),
            onValueChange = { onWeightChange(it.toInt()) },
            valueRange = 30f..200f,
            modifier = Modifier.fillMaxWidth(),
            colors = SliderDefaults.colors(
                thumbColor = Green,
                activeTrackColor = Green,
                inactiveTrackColor = Surface,
            ),
        )
    }
}

@Composable
private fun BodyTypeStep(selected: String, onSelect: (String) -> Unit) {
    Column {
        Text(
            "체형을 선택해주세요",
            style = MaterialTheme.typography.titleLarge,
            color = Color.White,
        )
        Spacer(Modifier.height(32.dp))
        val types = listOf("마른 체형", "보통", "근육질", "과체중")
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            types.chunked(2).forEach { row ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    row.forEach { type ->
                        SelectionCard(
                            text = type,
                            isSelected = selected == type,
                            onClick = { onSelect(type) },
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun GoalStep(selected: String, onSelect: (String) -> Unit) {
    Column {
        Text(
            "운동 목표를 선택해주세요",
            style = MaterialTheme.typography.titleLarge,
            color = Color.White,
        )
        Spacer(Modifier.height(32.dp))
        val goals = listOf("체중 감량", "근력 증가", "체력 향상", "바디라인 개선")
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            goals.chunked(2).forEach { row ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    row.forEach { goal ->
                        SelectionCard(
                            text = goal,
                            isSelected = selected == goal,
                            onClick = { onSelect(goal) },
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SelectionCard(
    text: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Card(
        onClick = onClick,
        modifier = modifier.height(80.dp),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Surface),
        border = if (isSelected) BorderStroke(2.dp, Green) else null,
    ) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = text,
                color = if (isSelected) Green else Color.White,
                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                fontSize = 16.sp,
            )
        }
    }
}
