package com.mofit.app.ui.record

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mofit.app.data.repository.WorkoutRepository
import com.mofit.app.domain.model.SetRecord
import com.mofit.app.domain.model.WorkoutRecord
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ManualInputViewModel @Inject constructor(
    private val workoutRepository: WorkoutRepository,
) : ViewModel() {

    private val _existingRecord = MutableStateFlow<WorkoutRecord?>(null)
    val existingRecord: StateFlow<WorkoutRecord?> = _existingRecord.asStateFlow()

    fun loadRecord(id: Long) {
        viewModelScope.launch {
            _existingRecord.value = workoutRepository.getById(id).first()
        }
    }

    fun saveRecord(
        existingId: Long?,
        date: String,
        totalSets: Int,
        repsPerSet: Int,
        weightKg: Double,
    ) {
        viewModelScope.launch {
            // 수정 시 기존 기록 삭제
            if (existingId != null) {
                workoutRepository.delete(existingId)
            }

            val totalReps = totalSets * repsPerSet
            val sets = (1..totalSets).map { setNum ->
                SetRecord(
                    setNumber = setNum,
                    reps = repsPerSet,
                    durationSec = 0,
                    restSec = 0,
                )
            }

            val record = WorkoutRecord(
                date = date,
                exerciseType = "squat",
                totalSets = totalSets,
                totalReps = totalReps,
                weightKg = weightKg,
                durationSec = 0,
                restSec = 0,
                isManual = true,
                sets = sets,
            )

            workoutRepository.save(record)
        }
    }
}
