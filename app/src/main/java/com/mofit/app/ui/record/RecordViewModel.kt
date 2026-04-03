package com.mofit.app.ui.record

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mofit.app.data.repository.WorkoutRepository
import com.mofit.app.domain.model.WorkoutRecord
import com.mofit.app.util.todayDate
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import javax.inject.Inject

enum class ViewMode { CALENDAR, LIST }

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class RecordViewModel @Inject constructor(
    private val workoutRepository: WorkoutRepository,
) : ViewModel() {

    private val _viewMode = MutableStateFlow(ViewMode.CALENDAR)
    val viewMode: StateFlow<ViewMode> = _viewMode.asStateFlow()

    private val _selectedDate = MutableStateFlow(todayDate())
    val selectedDate: StateFlow<String> = _selectedDate.asStateFlow()

    private val _currentMonth = MutableStateFlow(YearMonth.now())
    val currentMonth: StateFlow<YearMonth> = _currentMonth.asStateFlow()

    val records: StateFlow<List<WorkoutRecord>> = _selectedDate
        .flatMapLatest { date -> workoutRepository.getByDate(date) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allRecords: StateFlow<List<WorkoutRecord>> = workoutRepository.getAll()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val yearMonthFormatter = DateTimeFormatter.ofPattern("yyyy-MM")

    val workoutDates: StateFlow<Set<String>> = _currentMonth
        .flatMapLatest { ym ->
            workoutRepository.getWorkoutDatesByMonth(ym.format(yearMonthFormatter))
        }
        .flatMapLatest { dates ->
            kotlinx.coroutines.flow.flowOf(dates.toSet())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptySet())

    fun toggleViewMode() {
        _viewMode.value = if (_viewMode.value == ViewMode.CALENDAR) ViewMode.LIST else ViewMode.CALENDAR
    }

    fun selectDate(date: String) {
        _selectedDate.value = date
    }

    fun loadMonthData(yearMonth: YearMonth) {
        _currentMonth.value = yearMonth
    }

    fun deleteRecord(id: Long) {
        viewModelScope.launch {
            workoutRepository.delete(id)
        }
    }
}
