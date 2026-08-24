package app.goal.goalpulse.data.model


enum class MatchStatus { LIVE, UPCOMING, ENDED }


data class Match(
    val league: String,
    val homeTeam: String,
    val homeTeamCode: String,
    val awayTeam: String,
    val awayTeamCode: String,
    val homeScore: Int? = null,
    val awayScore: Int? = null,
    val time: String,
    val status: MatchStatus
)

val sampleMatches = listOf(
    Match(
        league = "PL",
        homeTeam = "Arsenal",
        homeTeamCode = "ARS",
        awayTeam = "Chelsea",
        awayTeamCode = "CHE",
        homeScore = 2,
        awayScore = 1,
        time = "67'",
        status = MatchStatus.LIVE
    ),
    Match(
        league = "LaLiga",
        homeTeam = "Real Madrid",
        homeTeamCode = "RMA",
        awayTeam = "Barcelona",
        awayTeamCode = "BAR",
        time = "20:00",
        status = MatchStatus.UPCOMING
    ),
    Match(
        league = "L1",
        homeTeam = "PSG",
        homeTeamCode = "PSG",
        awayTeam = "Marseille",
        awayTeamCode = "OM",
        time = "20:45",
        status = MatchStatus.UPCOMING
    ),
    Match(
        league = "PL",
        homeTeam = "Man City",
        homeTeamCode = "MCI",
        awayTeam = "Liverpool",
        awayTeamCode = "LIV",
        homeScore = 3,
        awayScore = 3,
        time = "FT",
        status = MatchStatus.ENDED
    ),
    Match(
        league = "Bundesliga",
        homeTeam = "Bayern",
        homeTeamCode = "BAY",
        awayTeam = "Dortmund",
        awayTeamCode = "BVB",
        homeScore = 0,
        awayScore = 0,
        time = "12'",
        status = MatchStatus.LIVE
    ),
    Match(
        league = "Serie A",
        homeTeam = "Juventus",
        homeTeamCode = "JUV",
        awayTeam = "Inter",
        awayTeamCode = "INT",
        time = "18:00",
        status = MatchStatus.UPCOMING
    ),
    Match(
        league = "LaLiga",
        homeTeam = "Atlético",
        homeTeamCode = "ATM",
        awayTeam = "Sevilla",
        awayTeamCode = "SEV",
        homeScore = 1,
        awayScore = 0,
        time = "FT",
        status = MatchStatus.ENDED
    ),
    Match(
        league = "PL",
        homeTeam = "Tottenham",
        homeTeamCode = "TOT",
        awayTeam = "Man Utd",
        awayTeamCode = "MUN",
        time = "15:00",
        status = MatchStatus.UPCOMING
    ),
    Match(
        league = "Serie A",
        homeTeam = "AC Milan",
        homeTeamCode = "MIL",
        awayTeam = "Napoli",
        awayTeamCode = "NAP",
        homeScore = 1,
        awayScore = 2,
        time = "88'",
        status = MatchStatus.LIVE
    ),
    Match(
        league = "LaLiga",
        homeTeam = "Villarreal",
        homeTeamCode = "VIL",
        awayTeam = "Valencia",
        awayTeamCode = "VAL",
        time = "21:30",
        status = MatchStatus.UPCOMING
    )
)

