package com.mofit.app.ui.summary

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mofit.app.data.repository.WorkoutRepository
import com.mofit.app.domain.model.WorkoutRecord
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

@HiltViewModel
class SummaryViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    workoutRepository: WorkoutRepository,
) : ViewModel() {

    private val workoutId: Long = savedStateHandle["workoutId"]!!

    val workout: StateFlow<WorkoutRecord?> =
        workoutRepository.getById(workoutId)
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)
}
