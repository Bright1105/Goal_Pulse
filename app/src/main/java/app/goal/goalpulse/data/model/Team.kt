package app.goal.goalpulse.data.model


import androidx.compose.ui.graphics.Color

data class Team(
    val id: Int, val name: String, val code: String, val color: Color, val isFavorite: Boolean = false)


val sampleTeams = listOf(
    Team(1, "Arsenal", "AFC", Color.Red),
    Team(2, "Chelsea", "CFC", Color(0xFF003399)),
    Team(3, "Liverpool", "LFC", Color(0xFFC8102E))
)