package app.goal.goalpulse.data.model.liveMatch

import kotlinx.serialization.Serializable


@Serializable

data class Home(
    val id: Int,
    val logo: String,
    val name: String
)