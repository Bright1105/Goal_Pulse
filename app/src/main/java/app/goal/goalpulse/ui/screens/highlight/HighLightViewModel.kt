package app.goal.goalpulse.ui.screens.highlight

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import app.goal.goalpulse.NetworkResult
import app.goal.goalpulse.data.model.highlight.HighlightMatch
import app.goal.goalpulse.data.repository.GoalRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import jakarta.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch


data class HighLightsUiState(
    val isLoading: Boolean = false,
    val highLights: List<HighlightMatch> = emptyList(),
    val errorMessage: String? = null
)

@HiltViewModel
class HighLightViewModel @Inject constructor(
    private val repository: GoalRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(HighLightsUiState())
    val uiState = _uiState.asStateFlow()

    init {
        loadHighLights()
    }

    fun loadHighLights() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }

            when (val result = repository.fetchHighLights()) {
                is NetworkResult.Success -> {
                    _uiState.update {
                        it.copy(highLights = result.data.matches, isLoading = false)
                    }
                }
                is NetworkResult.Error -> {
                    _uiState.update { it.copy(isLoading = false, errorMessage = result.message) }
                }
                else -> {}
            }
        }
    }
}