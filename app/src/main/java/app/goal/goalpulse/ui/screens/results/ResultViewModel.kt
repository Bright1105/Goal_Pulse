package app.goal.goalpulse.ui.screens.results

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import app.goal.goalpulse.DateItem
import app.goal.goalpulse.NetworkResult
import app.goal.goalpulse.Utils
import app.goal.goalpulse.data.model.liveMatch.LiveMatches
import app.goal.goalpulse.data.repository.GoalRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject


data class ResultUiState(
    val isLoading: Boolean = false,
    val matches: List<LiveMatches> = emptyList(),
    val errorMessage: String? = null,
    val dateOptions: List<DateItem> = emptyList(),
    val selectedDateIndex: Int = 1
)

private const val TAG = "ResultViewModel"

@HiltViewModel
class ResultViewModel @Inject constructor(
    private val repository: GoalRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ResultUiState())
    val uiState: StateFlow<ResultUiState> = _uiState.asStateFlow()

    private var fetchJob: Job? = null

    init {
        val dates = Utils.getDateOptions()
        _uiState.update { it.copy(dateOptions = dates) }

        fetchResults(dates[1].apiDate)
    }

    fun onDateSelected(index: Int) {
        val selectedDate = _uiState.value.dateOptions[index].apiDate
        _uiState.update { it.copy(selectedDateIndex = index) }
        fetchResults(selectedDate)
    }

    fun fetchResults(date: String) {

        if (date.isBlank()) return

        fetchJob?.cancel()

        _uiState.update { it.copy(isLoading = true, errorMessage = null) }

        viewModelScope.launch {
            val result = repository.fetchMatchesByDate(date)
            _uiState.update { currentState ->
                when (result) {
                    is NetworkResult.Success -> {
                        val sortedMatches = Utils.sortMatchesByLeague(result.data)
                        currentState.copy(
                            matches = sortedMatches,
                            isLoading = false,
                            errorMessage = null
                        )
                    }

                    is NetworkResult.Error -> currentState.copy(
                            errorMessage = result.message,
                            isLoading = false
                        )

                    else -> currentState
                }
            }
        }
    }

}

