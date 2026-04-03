package com.mofit.app.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mofit.app.data.repository.WorkoutRepository
import com.mofit.app.domain.model.WorkoutRecord
import com.mofit.app.util.todayDate
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    workoutRepository: WorkoutRepository,
) : ViewModel() {

    val todayRecord: StateFlow<WorkoutRecord?> =
        workoutRepository.getByDate(todayDate())
            .map { records -> records.firstOrNull() }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)
}
