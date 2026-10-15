package app.goal.goalpulse.data.model.highlight

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class ScoreBatResponse(
    @SerialName("response")
    val matches: List<HighlightMatch> = emptyList()
)

@Serializable
data class HighlightMatch(
    val title: String = "",
    val competition: String = "",
    val date: String = "",
    val thumbnail: String = "",
    val matchviewUrl: String = "",
    val competitionUrl: String = "",
    val homeTeam: HighlightTeam? = null,
    val awayTeam: HighlightTeam? = null,
    val videos: List<HighlightVideo> = emptyList()
)

@Serializable
data class HighlightTeam(
    val name: String = "",
    val slug: String = "",
    val id: Int? = null
)

@Serializable
data class HighlightVideo(
    val title: String = "",
    val embed: String = "",
    val id: String? = null
)