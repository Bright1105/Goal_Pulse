package app.goal.goalpulse.data.model

data class HighLight(
    val id: Int,
    val league: String,
    val homeTeamCode: String,
    val awayTeamCode: String,
    val score: String,
    val time: String,
    val duration: String,
    val source: String = "ScoreBat"
)

val sampleHighlights = listOf(
    HighLight(
        id = 1,
        league = "PL",
        homeTeamCode = "LIV",
        awayTeamCode = "MCI",
        score = "2-1",
        time = "Yesterday",
        duration = "4:23",
        source = "ScoreBat"
    ),
    HighLight(
        id = 2,
        league = "BL",
        homeTeamCode = "BAY",
        awayTeamCode = "BVB",
        score = "3-2",
        time = "Yesterday",
        duration = "6:12",
        source = "ScoreBat"
    ),
    HighLight(
        id = 3,
        league = "LaLiga",
        homeTeamCode = "RMA",
        awayTeamCode = "BAR",
        score = "0-4",
        time = "2 days ago",
        duration = "10:05",
        source = "Official"
    )
)
