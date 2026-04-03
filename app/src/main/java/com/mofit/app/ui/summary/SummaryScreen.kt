package com.mofit.app.ui.summary

import android.widget.Toast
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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mofit.app.ui.theme.Green
import com.mofit.app.ui.theme.OnSurface
import com.mofit.app.ui.theme.OnSurfaceVariant
import com.mofit.app.ui.theme.Surface as SurfaceColor
import com.mofit.app.util.formatSecondsToMmSs

@Composable
fun SummaryScreen(
    viewModel: SummaryViewModel = hiltViewModel(),
    onNavigateHome: () -> Unit,
) {
    val record by viewModel.workout.collectAsStateWithLifecycle()
    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Spacer(modifier = Modifier.height(48.dp))

        Text(
            text = "운동 완료!",
            style = MaterialTheme.typography.headlineLarge,
            color = Green,
        )

        Spacer(modifier = Modifier.height(32.dp))

        if (record != null) {
            val workout = record!!

            // Summary card
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = SurfaceColor,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        SummaryItem(
                            label = "총 세트",
                            value = "${workout.totalSets}세트",
                            modifier = Modifier.weight(1f),
                        )
                        SummaryItem(
                            label = "총 횟수",
                            value = "${workout.totalReps}회",
                            modifier = Modifier.weight(1f),
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        SummaryItem(
                            label = "중량",
                            value = "${workout.weightKg}kg",
                            modifier = Modifier.weight(1f),
                        )
                        SummaryItem(
                            label = "운동 시간",
                            value = formatSecondsToMmSs(workout.durationSec),
                            modifier = Modifier.weight(1f),
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        SummaryItem(
                            label = "휴식 시간",
                            value = formatSecondsToMmSs(workout.restSec),
                            modifier = Modifier.weight(1f),
                        )
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }

            // Set details
            if (workout.sets.isNotEmpty()) {
                Spacer(modifier = Modifier.height(24.dp))

                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = SurfaceColor,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Text(
                            text = "세트별 상세",
                            style = MaterialTheme.typography.titleMedium,
                            color = OnSurface,
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        workout.sets.forEachIndexed { index, set ->
                            Text(
                                text = "세트 ${set.setNumber}: ${set.reps}회 · ${formatSecondsToMmSs(set.durationSec)}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = OnSurfaceVariant,
                            )
                            if (index < workout.sets.lastIndex) {
                                Spacer(modifier = Modifier.height(8.dp))
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.weight(1f))

        OutlinedButton(
            onClick = {
                Toast.makeText(context, "준비 중", Toast.LENGTH_SHORT).show()
            },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
        ) {
            Text("공유하기")
        }

        Spacer(modifier = Modifier.height(12.dp))

        Button(
            onClick = onNavigateHome,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Green),
        ) {
            Text("홈으로", color = OnSurface)
        }

        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Composable
private fun SummaryItem(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = OnSurfaceVariant,
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.headlineSmall,
            color = OnSurface,
        )
    }
}
