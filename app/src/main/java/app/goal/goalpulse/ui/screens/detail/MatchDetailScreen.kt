package app.goal.goalpulse.ui.screens.detail

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.goal.goalpulse.data.model.matchDetails.MatchEvent
import app.goal.goalpulse.data.model.matchDetails.MatchStatisticsResponse
import app.goal.goalpulse.ui.theme.AlertRed
import app.goal.goalpulse.R
import app.goal.goalpulse.data.model.liveMatch.LiveMatches
import app.goal.goalpulse.ui.screens.common.LiveMatchListItem
import app.goal.goalpulse.ui.theme.ElectricGreen


@Composable
fun MatchDetailScreen(
    fixtureId: Int,
    onBackClick: () -> Unit,
    viewModel: MatchDetailViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    val tabs = listOf("EVENTS", "STATISTICS")
    var selectedTabIndex by remember { mutableIntStateOf(0) }

    LaunchedEffect(selectedTabIndex) {
        when (selectedTabIndex) {
            0 -> viewModel.loadEvents()
            1 -> viewModel.loadStats()
        }
    }


    Column(modifier = Modifier.fillMaxSize()) {

        if (uiState.matches == null) {
            CircularProgressIndicator(
                modifier = Modifier.align(Alignment.CenterHorizontally)
            )
        } else {
            LiveMatchListItem(
                match = uiState.matches!!,
                onClick = {},
                modifier = Modifier.padding(horizontal = 10.dp)
            )
        }


        Spacer(Modifier.height(10.dp))

        PrimaryTabRow(
            selectedTabIndex = selectedTabIndex,
            containerColor = MaterialTheme.colorScheme.background,
            contentColor = MaterialTheme.colorScheme.primary,
            divider = {}
        ) {
            tabs.forEachIndexed { index, title ->
                val isSelected = selectedTabIndex == index
                Tab(
                    selected = isSelected,
                    onClick = { selectedTabIndex = index },
                    text = {
                        Text(
                            text = title,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            style = MaterialTheme.typography.titleSmall
                        )
                    },
                    selectedContentColor = MaterialTheme.colorScheme.primary,
                    unselectedContentColor = Color.Gray
                )
            }
        }

        Box(modifier = Modifier.fillMaxSize()) {
            when (selectedTabIndex) {
                0 -> {
                    when (val state = uiState.eventsState) {
                        is TabState.Loading, TabState.Idle -> CircularProgressIndicator(Modifier.align(Alignment.Center))
                        is TabState.Error -> Text(state.message, color = AlertRed, modifier = Modifier.align(Alignment.Center))
                        is TabState.Success -> {
                            if (state.data.isEmpty()) Text("No events available", color = Color.Gray, modifier = Modifier.align(Alignment.Center))
                            else {
                                val homeTeamId = uiState.matches?.teams?.home?.id ?: 0
                                EventsList(events = state.data, homeTeamId = homeTeamId)
                            }
                        }
                    }
                }

                1 -> {
                    when (val state = uiState.statsState) {
                        is TabState.Loading, TabState.Idle -> CircularProgressIndicator(Modifier.align(Alignment.Center))
                        is TabState.Error -> Text(state.message, color = AlertRed, modifier = Modifier.align(Alignment.Center))
                        is TabState.Success -> {
                            if (state.data.isEmpty()) Text("No statistics available", color = Color.Gray, modifier = Modifier.align(Alignment.Center))
                            else StatisticsList(stats = state.data)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun EventsList(events: List<MatchEvent>, homeTeamId: Int) {
    LazyColumn(contentPadding = PaddingValues(16.dp)) {
        items(events) { event ->
            val isHome = event.team.id == homeTeamId
            Row(
                modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Time
                Text("${event.time.elapsed}'", color = Color.Gray, modifier = Modifier.width(40.dp))

                // Event Content
                Box(modifier = Modifier.weight(1f)) {
                    Row(
                        modifier = Modifier.align(if (isHome) Alignment.CenterStart else Alignment.CenterEnd),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (!isHome) EventIcon(event) // Icon on left for Away

                        Column(horizontalAlignment = if (isHome) Alignment.Start else Alignment.End) {
                            Text(event.player.name ?: "Unknown", fontWeight = FontWeight.Bold, color = Color.White)
                            event.assist?.name?.let {
                                Text("Assist: $it", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                            }
                        }

                        if (isHome) EventIcon(event) // Icon on right for Home
                    }
                }
            }
        }
    }
}

@Composable
fun EventIcon(event: MatchEvent) {
    Box(
        modifier = Modifier.padding(horizontal = 8.dp)
            .size(16.dp),
        contentAlignment = Alignment.Center
    ) {
        when (event.type.lowercase()) {
            "goal" -> {
                when (event.detail.lowercase()) {
                    "missed penalty" -> {
                        Icon(
                            painter = painterResource(R.drawable.missed),
                            contentDescription = "Missed Penalty",
                            tint = AlertRed
                        )
                    }

                    "own goal" -> {
                        Icon(
                            painter = painterResource(R.drawable.goal),
                            contentDescription = "Own Goal",
                            tint = AlertRed
                        )
                    }

                    "penalty" -> {
                        Icon(
                            painter = painterResource(R.drawable.penalty_kick),
                            contentDescription = "Penalty",
                            tint = ElectricGreen
                        )
                    }
                    else -> Icon(
                        painter = painterResource(R.drawable.goal),
                        contentDescription = "Goal",
                        tint = Color.White
                    )

                }
            }

            "card" -> {
                when (event.detail.lowercase()) {
                    "yellow card" -> {
                        Icon(
                            painter = painterResource(R.drawable.yellow_card),
                            contentDescription = "yellow card",
                            tint = Color.Unspecified
                        )
                    }

                    "red card" -> {
                        Icon(
                            painter = painterResource(R.drawable.red),
                            contentDescription = "red card",
                            tint = Color.Unspecified
                        )
                    }

                }
            }

            "subst" -> {
                Icon(painter = painterResource(R.drawable.substitution_board), contentDescription = "Substitution",
                    tint = Color(0xFF03A9F4)) // Light Blue
            }
            "var" -> {
                when (event.detail.lowercase()) {
                    "goal cancelled" -> Icon(painterResource(R.drawable.`var`), contentDescription = "VAR Cancel",
                        tint = AlertRed)
                    "penalty confirmed" -> Icon(painterResource(R.drawable.`var`), contentDescription = "VAR Penalty",
                        tint = ElectricGreen)
                    else -> Text("VAR", color = Color.White, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                }
            }
            else -> {
                // Fallback for unknown events
                Box(modifier = Modifier.fillMaxSize().background(Color.Gray, CircleShape))
            }
        }
    }
}

@Composable
fun StatisticsList(stats: List<MatchStatisticsResponse>) {
    if (stats.size < 2) return

    val homeStats = stats[0].statistics
    val awayStats = stats[1].statistics

    LazyColumn(contentPadding = PaddingValues(16.dp)) {
        items(homeStats.size) { i ->
            val type = homeStats[i].type
            val homeValStr = homeStats[i].value?.replace("%", "") ?:  "0"
            val awayValStr = awayStats[i].value?.replace("%", "") ?:  "0"

            val homeVal = homeValStr.toFloatOrNull() ?: 0f
            val awayVal = awayValStr.toFloatOrNull() ?: 0f
            val total = homeVal + awayVal

            val homeRatio = if (total == 0f) 0.5f else homeVal / total
            val awayRatio = 1f - homeRatio

            Column(modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(homeStats[i].value ?: "0", color = Color.White, fontWeight = FontWeight.Bold)
                    Text(type, color = Color.Gray)
                    Text(awayStats[i].value ?: "0", color = Color.White, fontWeight = FontWeight.Bold)

                }
                Spacer(Modifier.height(8.dp))

                Row(modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(3.dp))) {
                    if (homeRatio > 0f) {
                        Box(modifier = Modifier.weight(homeRatio).fillMaxHeight().background(Color(0xFF00D97E))) // Green
                    }
                    if (awayRatio > 0f) {
                        Box(modifier = Modifier.weight(awayRatio).fillMaxHeight().background(Color(0xFF6B4EE6))) // Purple
                    }
                }
            }
        }
    }
}