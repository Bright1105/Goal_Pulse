package app.goal.goalpulse.data.model



data class Competition(val id: Int, val name: String, val code: String, val country: String, val isFavorite: Boolean = false)


val sampleCompetitions = listOf(
    Competition(1, "PL", "PL", "England"),
    Competition(2, "LaLiga", "ES", "Spain"),
    Competition(3, "Serie A", "IT", "Italy")
)
