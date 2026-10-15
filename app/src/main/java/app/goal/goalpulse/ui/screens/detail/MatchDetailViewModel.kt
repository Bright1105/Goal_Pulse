package app.goal.goalpulse.ui.screens.detail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import app.goal.goalpulse.MATCH_DETAIL
import app.goal.goalpulse.NetworkResult
import app.goal.goalpulse.data.model.liveMatch.LiveMatches
import app.goal.goalpulse.data.model.matchDetails.MatchEvent
import app.goal.goalpulse.data.model.matchDetails.MatchStatisticsResponse
import app.goal.goalpulse.data.repository.GoalRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed interface TabState<out T> {
    object Idle: TabState<Nothing>
    object Loading: TabState<Nothing>
    data class Success<T>(val data: T) : TabState<T>
    data class Error(val message: String) : TabState<Nothing>
}
data class MatchDetailsUiState(
    val eventsState: TabState<List<MatchEvent>> = TabState.Idle,
    val statsState: TabState<List<MatchStatisticsResponse>> = TabState.Idle,
    val matches: LiveMatches? = null
)
@HiltViewModel
class MatchDetailViewModel @Inject constructor(
    private val repo: GoalRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val fixtureId: Int = savedStateHandle.toRoute<MATCH_DETAIL>().fixtureId

    private val _uiState = MutableStateFlow(MatchDetailsUiState())
    val uiState = _uiState.asStateFlow()


    init {
        val cachedMatch = repo.getCachedMatchById(fixtureId)
        _uiState.update { it.copy(matches = cachedMatch) }
    }
    fun loadEvents() {
        if (_uiState.value.eventsState is TabState.Success || _uiState.value.eventsState is TabState.Loading) return

        viewModelScope.launch {
            _uiState.update { it.copy(eventsState = TabState.Loading) }
            val result = repo.fetchMatchEvent(fixtureId)
            _uiState.update { currentState ->
                when (result) {
                    is NetworkResult.Success -> currentState.copy(eventsState = TabState.Success(result.data))
                    is NetworkResult.Error -> currentState.copy(eventsState = TabState.Error(result.message))
                    else -> currentState
                }
            }
        }
    }

    fun loadStats() {
        if (_uiState.value.statsState is TabState.Success || _uiState.value.statsState is TabState.Loading) return

        viewModelScope.launch {
            _uiState.update { it.copy(statsState = TabState.Loading) }
            val result = repo.fetchMatchStats(fixtureId)
            _uiState.update { currentState ->
                when (result) {
                    is NetworkResult.Success -> currentState.copy(statsState = TabState.Success(result.data))
                    is NetworkResult.Error -> currentState.copy(statsState = TabState.Error(result.message))
                    else -> currentState
                }
            }
        }
    }
}