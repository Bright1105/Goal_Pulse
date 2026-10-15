package app.goal.goalpulse.ui.screens.live

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.PrimaryScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.LifecycleObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.goal.goalpulse.NetworkResult
import app.goal.goalpulse.R
import app.goal.goalpulse.data.model.liveMatch.LiveMatches
import app.goal.goalpulse.ui.screens.common.ColumnListAndGroupByLeague


enum class LiveFilter(val title: String) {
    ALL("All"),
    LIVE_NOW("Live Now"),
    STARTING_SOON("Starting Soon"),
    RECENT("Recent")
}

data class LeagueFilter(
    val id: Int?, // null for "All Leagues"
    val name: String,
    val matchCount: Int,
    val hasLiveMatch: Boolean,
    val icon: Any // Can be a URL (String) or Resource ID
)
@Composable
fun LiveScreen(
    viewModel: LiveViewModel = hiltViewModel(),
    navigateToMatchDetails: (Int) -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    val lifecycleOwner = LocalLifecycleOwner.current

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {

                Lifecycle.Event.ON_RESUME -> {
                    viewModel.startPolling()
                }

                Lifecycle.Event.ON_PAUSE -> {
                    viewModel.stopPolling()
                }

                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)

        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            viewModel.stopPolling()
        }
    }



    var selectedLeagueId by rememberSaveable { mutableStateOf<Int?>(null)}
    val allMatches = uiState.matches
    val filters = LiveFilter.entries
    var selectedTabIndex by rememberSaveable { mutableIntStateOf(0) }
    val selectedFilter = filters[selectedTabIndex]

    val liveCodes = listOf("1H", "2H", "HT", "ET", "P", "BT")
    val endedCodes = listOf("FT", "AET", "PEN")
    val upcomingCodes = listOf("NS", "TBD")

    val filteredMatches = remember(allMatches, selectedFilter, selectedLeagueId) {
        val statusFiltered = when (selectedFilter) {
            LiveFilter.LIVE_NOW -> allMatches.filter { it.fixture.status.short in liveCodes }
            LiveFilter.STARTING_SOON -> allMatches.filter { it.fixture.status.short in upcomingCodes }
            LiveFilter.RECENT -> allMatches.filter { it.fixture.status.short in endedCodes }
            LiveFilter.ALL -> allMatches
        }

        if (selectedLeagueId == null) statusFiltered
        else statusFiltered.filter { it.league.id == selectedLeagueId }
    }


    val leagueFilters = remember(allMatches, selectedFilter) {
        val currentContextMatches = when (selectedFilter) {
            LiveFilter.LIVE_NOW -> allMatches.filter { it.fixture.status.short in liveCodes }
            LiveFilter.STARTING_SOON -> allMatches.filter { it.fixture.status.short in upcomingCodes }
            LiveFilter.RECENT -> allMatches.filter { it.fixture.status.short in endedCodes }
            LiveFilter.ALL -> allMatches
        }
        val list = mutableListOf<LeagueFilter>()

        list.add(LeagueFilter(
            id = null,
            name = "All Leagues",
            matchCount = currentContextMatches.size,
            hasLiveMatch = currentContextMatches.any { it.fixture.status.short in listOf("1H", "2H", "HT")},
            icon = R.drawable.globe
        ))

        val topLeagueIds = listOf(2, 3, 39, 140, 78, 135, 61)

        val sortedLeagues = currentContextMatches
            .groupBy { it.league.id }
            .map { (id, matches) ->
                val league = matches.first().league
                LeagueFilter(
                    id = id,
                    name = league.name,
                    matchCount = matches.size,
                    hasLiveMatch = matches.any { it.fixture.status.short in liveCodes },
                    icon = league.logo
                )
            }
            .sortedWith(
                compareBy<LeagueFilter> { filter ->
                    // Sort by our priority list
                    val priority = topLeagueIds.indexOf(filter.id)
                    if (priority == -1) Int.MAX_VALUE else priority
                }.thenBy { it.name } // Then alphabetically
            )

        list.addAll(sortedLeagues)
        list

    }

    // API Status Mapping



    Column(modifier = Modifier.fillMaxSize()) {

        Box(modifier = Modifier.fillMaxSize()) {

            ColumnListAndGroupByLeague(
                isLiveMatch = true,
                leagueFilters = leagueFilters,
                selectedLeagueId = selectedLeagueId,
                onSelectedLeagueId = { selectedLeagueId = it },
                filteredMatches = filteredMatches,
                onClick = navigateToMatchDetails
            )

            if (uiState.isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.align(Alignment.Center),
                    color = MaterialTheme.colorScheme.primary
                )
            }

            uiState.errorMessage?.let { error ->
                Surface(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(16.dp)
                        .fillMaxWidth(),
                    color = MaterialTheme.colorScheme.errorContainer,
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = error,
                            color = MaterialTheme.colorScheme.onErrorContainer,
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }
    }


}


