package app.goal.goalpulse.ui.screens.live

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import app.goal.goalpulse.NetworkResult
import app.goal.goalpulse.Utils
import app.goal.goalpulse.data.model.liveMatch.LiveMatches
import app.goal.goalpulse.data.repository.GoalRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import javax.inject.Inject
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.minutes

data class LiveUiState(
    val isLoading: Boolean = false,
    val matches: List<LiveMatches> = emptyList(),
    val errorMessage: String? = null
)

private const val TAG = "LiveViewModel"

@HiltViewModel
class LiveViewModel @Inject constructor(
    private val repository: GoalRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(LiveUiState())
    val uiState = _uiState.asStateFlow()

    private var pollingJob: Job? = null

    fun startPolling() {
        if (pollingJob?.isActive == true) return

        _uiState.update { it.copy(isLoading = true) }

        pollingJob = viewModelScope.launch {
            while (isActive) {
                val result = repository.fetchLiveMatches()
                _uiState.update { state ->
                    when (result) {
                        is NetworkResult.Success -> {
                            val sortedMatches = Utils.sortMatchesByLeague(result.data)
                            if (state.matches != sortedMatches) {
                                state.copy(matches = sortedMatches, isLoading = false, errorMessage = null)
                            } else {
                                state.copy(isLoading = false, errorMessage = null)
                            }
                        }
                        is NetworkResult.Error -> state.copy(errorMessage = result.message, isLoading = false)
                        is NetworkResult.Loading -> state.copy(isLoading = true)
                    }
                }
                delay(60_000L.milliseconds)
            }
        }
    }


    fun stopPolling() {
        pollingJob?.cancel()
        pollingJob = null
    }

    override fun onCleared() {
        pollingJob?.cancel()
    }

}
