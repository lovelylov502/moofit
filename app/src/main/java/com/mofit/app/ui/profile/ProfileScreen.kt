package com.mofit.app.ui.profile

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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.mofit.app.ui.onboarding.SelectionCard
import com.mofit.app.ui.theme.Green
import com.mofit.app.ui.theme.OnSurfaceVariant
import com.mofit.app.ui.theme.Surface

@Composable
fun ProfileScreen(
    onBack: () -> Unit,
    viewModel: ProfileViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsState()

    LaunchedEffect(state.isSaved) {
        if (state.isSaved) {
            onBack()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp),
    ) {
        Spacer(Modifier.height(16.dp))

        // Top bar
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = onBack) {
                Icon(
                    Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "뒤로",
                    tint = Color.White,
                )
            }
            Text(
                text = "프로필 수정",
                style = MaterialTheme.typography.titleLarge,
                color = Color.White,
                modifier = Modifier.weight(1f),
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.padding(24.dp))
        }

        Spacer(Modifier.height(32.dp))

        // Gender
        SectionTitle("성별")
        Spacer(Modifier.height(12.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            listOf("남성", "여성").forEach { gender ->
                SelectionCard(
                    text = gender,
                    isSelected = state.gender == gender,
                    onClick = { viewModel.selectGender(gender) },
                    modifier = Modifier.weight(1f),
                )
            }
        }

        Spacer(Modifier.height(32.dp))

        // Height
        SectionTitle("키")
        Spacer(Modifier.height(8.dp))
        Text(
            "${state.height}cm",
            style = MaterialTheme.typography.headlineLarge,
            color = Green,
            modifier = Modifier.fillMaxWidth(),
            textAlign = TextAlign.Center,
        )
        Slider(
            value = state.height.toFloat(),
            onValueChange = { viewModel.setHeight(it.toInt()) },
            valueRange = 100f..250f,
            modifier = Modifier.fillMaxWidth(),
            colors = SliderDefaults.colors(
                thumbColor = Green,
                activeTrackColor = Green,
                inactiveTrackColor = Surface,
            ),
        )

        Spacer(Modifier.height(24.dp))

        // Weight
        SectionTitle("몸무게")
        Spacer(Modifier.height(8.dp))
        Text(
            "${state.weight}kg",
            style = MaterialTheme.typography.headlineLarge,
            color = Green,
            modifier = Modifier.fillMaxWidth(),
            textAlign = TextAlign.Center,
        )
        Slider(
            value = state.weight.toFloat(),
            onValueChange = { viewModel.setWeight(it.toInt()) },
            valueRange = 30f..200f,
            modifier = Modifier.fillMaxWidth(),
            colors = SliderDefaults.colors(
                thumbColor = Green,
                activeTrackColor = Green,
                inactiveTrackColor = Surface,
            ),
        )

        Spacer(Modifier.height(32.dp))

        // Body type
        SectionTitle("체형")
        Spacer(Modifier.height(12.dp))
        val bodyTypes = listOf("마른 체형", "보통", "근육질", "과체중")
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            bodyTypes.chunked(2).forEach { row ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    row.forEach { type ->
                        SelectionCard(
                            text = type,
                            isSelected = state.bodyType == type,
                            onClick = { viewModel.selectBodyType(type) },
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(32.dp))

        // Goal
        SectionTitle("운동 목표")
        Spacer(Modifier.height(12.dp))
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
                            isSelected = state.goal == goal,
                            onClick = { viewModel.selectGoal(goal) },
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(32.dp))

        // Save button
        Button(
            onClick = { viewModel.saveProfile() },
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Green),
            shape = RoundedCornerShape(12.dp),
        ) {
            Text(
                text = "저장",
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold,
            )
        }

        Spacer(Modifier.height(32.dp))
    }
}

@Composable
private fun SectionTitle(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.bodyMedium,
        color = OnSurfaceVariant,
    )
}
