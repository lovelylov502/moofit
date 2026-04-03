package com.mofit.app.ui.onboarding

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mofit.app.data.repository.UserRepository
import com.mofit.app.domain.model.UserProfile
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class OnboardingUiState(
    val currentStep: Int = 0,
    val gender: String = "",
    val height: Int = 170,
    val weight: Int = 70,
    val bodyType: String = "",
    val goal: String = "",
    val isComplete: Boolean = false,
)

@HiltViewModel
class OnboardingViewModel @Inject constructor(
    private val userRepository: UserRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(OnboardingUiState())
    val uiState: StateFlow<OnboardingUiState> = _uiState.asStateFlow()

    val isNextEnabled: Boolean
        get() = when (_uiState.value.currentStep) {
            0 -> _uiState.value.gender.isNotEmpty()
            1 -> true // height/weight always have defaults
            2 -> _uiState.value.bodyType.isNotEmpty()
            3 -> _uiState.value.goal.isNotEmpty()
            else -> false
        }

    fun selectGender(gender: String) {
        _uiState.update { it.copy(gender = gender) }
    }

    fun setHeight(height: Int) {
        _uiState.update { it.copy(height = height) }
    }

    fun setWeight(weight: Int) {
        _uiState.update { it.copy(weight = weight) }
    }

    fun selectBodyType(type: String) {
        _uiState.update { it.copy(bodyType = type) }
    }

    fun selectGoal(goal: String) {
        _uiState.update { it.copy(goal = goal) }
    }

    fun nextStep() {
        val current = _uiState.value.currentStep
        if (current < 3) {
            _uiState.update { it.copy(currentStep = current + 1) }
        }
    }

    fun prevStep() {
        val current = _uiState.value.currentStep
        if (current > 0) {
            _uiState.update { it.copy(currentStep = current - 1) }
        }
    }

    fun saveProfile() {
        val state = _uiState.value
        viewModelScope.launch {
            userRepository.saveProfile(
                UserProfile(
                    gender = state.gender,
                    height = state.height,
                    weight = state.weight,
                    bodyType = state.bodyType,
                    goal = state.goal,
                )
            )
            _uiState.update { it.copy(isComplete = true) }
        }
    }
}
