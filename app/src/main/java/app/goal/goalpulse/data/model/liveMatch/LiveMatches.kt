package app.goal.goalpulse.data.model.liveMatch

import kotlinx.serialization.Serializable


@Serializable
data class LiveMatches(
    val fixture: Fixture,
    val goals: Goals,
    val league: League,
    val teams: Teams
)