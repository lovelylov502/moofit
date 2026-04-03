package com.mofit.app.ui.profile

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

data class ProfileUiState(
    val gender: String = "",
    val height: Int = 170,
    val weight: Int = 70,
    val bodyType: String = "",
    val goal: String = "",
    val createdAt: Long = 0L,
    val isSaved: Boolean = false,
)

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val userRepository: UserRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProfileUiState())
    val uiState: StateFlow<ProfileUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            userRepository.getProfile().collect { profile ->
                if (profile != null) {
                    _uiState.update {
                        it.copy(
                            gender = profile.gender,
                            height = profile.height,
                            weight = profile.weight,
                            bodyType = profile.bodyType,
                            goal = profile.goal,
                            createdAt = profile.createdAt,
                        )
                    }
                }
            }
        }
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
                    createdAt = state.createdAt,
                    updatedAt = System.currentTimeMillis(),
                )
            )
            _uiState.update { it.copy(isSaved = true) }
        }
    }
}
