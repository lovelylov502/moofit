package com.mofit.app.ui.tracking

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mofit.app.data.repository.WorkoutRepository
import com.mofit.app.domain.model.SetRecord
import com.mofit.app.domain.model.WorkoutRecord
import com.mofit.app.tracking.pose.GestureDetector
import com.mofit.app.tracking.pose.SquatCounter
import com.mofit.app.util.todayDate
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

enum class TrackingState {
    WEIGHT_INPUT,
    WAITING,
    DETECTING,
    COUNTDOWN,
    COUNTING,
    RESTING,
    PAUSED,
}

data class SetData(val setNumber: Int, val reps: Int, val durationSec: Int, val restSec: Int)

data class TrackingUiState(
    val trackingState: TrackingState = TrackingState.WEIGHT_INPUT,
    val weightKg: Double = 0.0,
    val currentSet: Int = 1,
    val currentReps: Int = 0,
    val totalReps: Int = 0,
    val elapsedSeconds: Int = 0,
    val restSeconds: Int = 0,
    val countdownValue: Int = 3,
    val gestureProgress: Float = 0f,
    val sets: List<SetData> = emptyList(),
)

@HiltViewModel
class TrackingViewModel @Inject constructor(
    private val workoutRepository: WorkoutRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(TrackingUiState())
    val uiState: StateFlow<TrackingUiState> = _uiState.asStateFlow()

    private var timerJob: Job? = null
    private var countdownJob: Job? = null
    private var setStartSeconds: Int = 0

    val squatCounter = SquatCounter(
        onRepCount = { count ->
            _uiState.update { it.copy(currentReps = count) }
        }
    )

    val gestureDetector = GestureDetector(
        onGestureDetected = {
            if (_uiState.value.trackingState == TrackingState.WAITING ||
                _uiState.value.trackingState == TrackingState.RESTING
            ) {
                // Gesture completed → start countdown
                startCountdown()
            }
        }
    )

    fun confirmWeight(kg: Double) {
        _uiState.update {
            it.copy(weightKg = kg, trackingState = TrackingState.WAITING)
        }
    }

    fun onGestureProgress(progress: Float) {
        val state = _uiState.value.trackingState
        if (state == TrackingState.WAITING || state == TrackingState.RESTING) {
            if (progress > 0f && state != TrackingState.DETECTING) {
                _uiState.update { it.copy(trackingState = TrackingState.DETECTING, gestureProgress = progress) }
            } else {
                _uiState.update { it.copy(gestureProgress = progress) }
            }
        }
        if (_uiState.value.trackingState == TrackingState.DETECTING) {
            _uiState.update { it.copy(gestureProgress = progress) }
            if (progress == 0f) {
                // Hands lowered — go back
                val prev = if (_uiState.value.sets.isEmpty()) TrackingState.WAITING else TrackingState.RESTING
                _uiState.update { it.copy(trackingState = prev, gestureProgress = 0f) }
            }
        }
    }

    private fun startCountdown() {
        _uiState.update { it.copy(trackingState = TrackingState.COUNTDOWN, countdownValue = 3) }
        stopRestTimer()
        countdownJob?.cancel()
        countdownJob = viewModelScope.launch {
            for (i in 3 downTo 1) {
                _uiState.update { it.copy(countdownValue = i) }
                delay(1000)
            }
            startCounting()
        }
    }

    private fun startCounting() {
        squatCounter.reset()
        setStartSeconds = _uiState.value.elapsedSeconds
        _uiState.update { it.copy(trackingState = TrackingState.COUNTING, currentReps = 0) }
        startElapsedTimer()
    }

    private fun startElapsedTimer() {
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            while (true) {
                delay(1000)
                val state = _uiState.value.trackingState
                if (state == TrackingState.COUNTING) {
                    _uiState.update { it.copy(elapsedSeconds = it.elapsedSeconds + 1) }
                } else if (state == TrackingState.RESTING) {
                    _uiState.update { it.copy(restSeconds = it.restSeconds + 1) }
                }
            }
        }
    }

    fun endSet() {
        val state = _uiState.value
        if (state.trackingState != TrackingState.COUNTING) return

        val setDuration = state.elapsedSeconds - setStartSeconds
        val setData = SetData(
            setNumber = state.currentSet,
            reps = state.currentReps,
            durationSec = setDuration,
            restSec = 0,
        )

        _uiState.update {
            it.copy(
                trackingState = TrackingState.RESTING,
                sets = it.sets + setData,
                totalReps = it.totalReps + it.currentReps,
                currentSet = it.currentSet + 1,
                currentReps = 0,
                restSeconds = 0,
            )
        }
        gestureDetector.reset()
    }

    fun togglePause() {
        val current = _uiState.value.trackingState
        if (current == TrackingState.COUNTING) {
            _uiState.update { it.copy(trackingState = TrackingState.PAUSED) }
            timerJob?.cancel()
        } else if (current == TrackingState.PAUSED) {
            _uiState.update { it.copy(trackingState = TrackingState.COUNTING) }
            startElapsedTimer()
        }
    }

    fun endWorkout(onNavigateToSummary: (Long) -> Unit) {
        val state = _uiState.value

        // If currently counting, auto-end the set
        val finalSets = if (state.trackingState == TrackingState.COUNTING && state.currentReps > 0) {
            val setDuration = state.elapsedSeconds - setStartSeconds
            val lastSet = SetData(
                setNumber = state.currentSet,
                reps = state.currentReps,
                durationSec = setDuration,
                restSec = 0,
            )
            state.sets + lastSet
        } else {
            state.sets
        }

        val finalTotalReps = if (state.trackingState == TrackingState.COUNTING) {
            state.totalReps + state.currentReps
        } else {
            state.totalReps
        }

        timerJob?.cancel()
        countdownJob?.cancel()

        // Update rest durations for sets (rest = time between end of set and start of next)
        val totalRestSec = state.restSeconds

        val record = WorkoutRecord(
            date = todayDate(),
            exerciseType = "스쿼트",
            totalSets = finalSets.size,
            totalReps = finalTotalReps,
            weightKg = state.weightKg,
            durationSec = state.elapsedSeconds,
            restSec = totalRestSec,
            isManual = false,
            sets = finalSets.map { s ->
                SetRecord(
                    setNumber = s.setNumber,
                    reps = s.reps,
                    durationSec = s.durationSec,
                    restSec = s.restSec,
                )
            },
        )

        viewModelScope.launch {
            val workoutId = workoutRepository.save(record)
            onNavigateToSummary(workoutId)
        }
    }

    private fun stopRestTimer() {
        // Update the last set's rest time
        val state = _uiState.value
        if (state.sets.isNotEmpty() && state.trackingState == TrackingState.COUNTDOWN) {
            val updatedSets = state.sets.toMutableList()
            val lastIdx = updatedSets.lastIndex
            updatedSets[lastIdx] = updatedSets[lastIdx].copy(restSec = state.restSeconds)
            _uiState.update { it.copy(sets = updatedSets) }
        }
    }

    override fun onCleared() {
        super.onCleared()
        timerJob?.cancel()
        countdownJob?.cancel()
    }
}
