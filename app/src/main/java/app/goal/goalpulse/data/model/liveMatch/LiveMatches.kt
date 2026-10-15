package app.goal.goalpulse.data.model.liveMatch

import app.goal.goalpulse.data.model.matchDetails.MatchEvent
import app.goal.goalpulse.data.model.matchDetails.MatchStatisticsResponse
import kotlinx.serialization.Serializable


@Serializable
data class LiveMatches(
    val fixture: Fixture,
    val goals: Goals,
    val league: League,
    val teams: Teams,
    val events: List<MatchEvent>? = null, // NEW
    val statistics: List<MatchStatisticsResponse>? = null
)