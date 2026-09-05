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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.PrimaryScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.LifecycleObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.goal.goalpulse.NetworkResult
import app.goal.goalpulse.R
import app.goal.goalpulse.ui.screens.common.LeagueFilterCard
import app.goal.goalpulse.ui.screens.common.LiveMatchListItem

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
    viewModel: LiveViewModel = hiltViewModel()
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

        currentContextMatches.groupBy { it.league.id }.forEach { (id, matches) ->
            val league = matches.first().league
            list.add(LeagueFilter(
                id = id,
                name = league.name,
                matchCount = matches.size,
                hasLiveMatch = matches.any { it.fixture.status.short in listOf("1H", "2H", "HT") },
                icon = league.logo
            ))
        }

        list
    }

    // API Status Mapping



    Column(modifier = Modifier.fillMaxSize()) {

        Box(modifier = Modifier.fillMaxSize()) {
            if (uiState.isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.align(Alignment.Center),
                    color = MaterialTheme.colorScheme.primary
                )
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(bottom = 32.dp)
                ) {
                    item {
                        Text(
                            text = "SELECT LEAGUE",
                            style = MaterialTheme.typography.labelLarge,
                            color = Color.Gray.copy(0.6f),
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(start = 16.dp, bottom = 8.dp)
                        )

                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp)
                        ) {
                            items(leagueFilters) { filter ->
                                LeagueFilterCard(
                                    filter = filter,
                                    isSelected = selectedLeagueId == filter.id,
                                    onClick = { selectedLeagueId = filter.id }
                                )
                            }
                        }
                    }

                    if (filteredMatches.isEmpty()) {
                        item {
                            Box(Modifier.fillParentMaxHeight(0.7f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                                Text("No matches found", color = Color.Gray)
                            }
                        }
                    } else {
                        items(filteredMatches, key = { it.fixture.id }) { match ->
                            LiveMatchListItem(match = match, modifier = Modifier.padding(horizontal = 16.dp))
                        }
                    }
                }
            }

            // Show errors as a snackbar or small badge instead of replacing the list
            uiState.errorMessage?.let {
                // Optional: Show an error toast or small banner at the top
            }
        }
    }


}



// PrimaryScrollableTabRow(
//            selectedTabIndex = selectedTabIndex,
//            containerColor = MaterialTheme.colorScheme.background,
//            contentColor = MaterialTheme.colorScheme.primary,
//            edgePadding = 16.dp,
//            divider = {},
//            indicator = {
//                TabRowDefaults.PrimaryIndicator(
//                    modifier = Modifier.tabIndicatorOffset(selectedTabIndex),
//                    width = 32.dp,
//                    color = MaterialTheme.colorScheme.primary
//                )
//            }
//        ) {
//            filters.forEachIndexed { index, filter ->
//                val isSelected = selectedTabIndex == index
//                val count = when (filter) {
//                    LiveFilter.ALL -> allMatches.size
//                    LiveFilter.LIVE_NOW -> allMatches.count { it.fixture.status.short in liveCodes }
//                    LiveFilter.STARTING_SOON -> allMatches.count { it.fixture.status.short in upcomingCodes }
//                    LiveFilter.RECENT -> allMatches.count { it.fixture.status.short in endedCodes }
//                }
//
//                Tab(
//                    selected = isSelected,
//                    onClick = { selectedTabIndex = index; selectedLeagueId = null },
//                    selectedContentColor = MaterialTheme.colorScheme.primary,
//                    unselectedContentColor = Color.Gray,
//                    text = {
//                        // REUSING CHIP DESIGN: Label + Count Badge
//                        Row(verticalAlignment = Alignment.CenterVertically) {
//                            Text(
//                                text = filter.title,
//                                style = MaterialTheme.typography.titleSmall,
//                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
//                            )
//                            Spacer(Modifier.width(6.dp))
//                            // The "Count Badge" from your LiveFilterChip
//                            Surface(
//                                color = if (isSelected) MaterialTheme.colorScheme.primary else Color.DarkGray.copy(alpha = 0.4f),
//                                shape = androidx.compose.foundation.shape.RoundedCornerShape(4.dp)
//                            ) {
//                                Text(
//                                    text = count.toString(),
//                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
//                                    style = MaterialTheme.typography.labelSmall,
//                                    color = if (isSelected) Color.Black else Color.White,
//                                    fontWeight = FontWeight.Bold
//                                )
//                            }
//                        }
//                    }
//                )
//            }
//        }