package app.goal.goalpulse.data.model.matchDetails
import kotlinx.serialization.Serializable

@Serializable
data class MatchEvent(
    val time: EventTime,
    val team: EventTeam,
    val player: EventPlayer,
    val assist: EventPlayer? = null,
    val type: String, // "Goal", "Card", "subst"
    val detail: String // "Normal Goal", "Yellow Card"
)


@Serializable
data class EventTime(val elapsed: Int)

@Serializable
data class EventTeam(val id: Int, val name: String, val logo: String)

@Serializable
data class EventPlayer(val id: Int? = null, val name: String? = null)

@Serializable
data class MatchStatisticsResponse(
    val team: EventTeam,
    val statistics: List<StatisticItem>
)

@Serializable
data class StatisticItem(
    val type: String, // "Ball Possession", "Total Shots"
    val value: String? // "58%", "14", null
)