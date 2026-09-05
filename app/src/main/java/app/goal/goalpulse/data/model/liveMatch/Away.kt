package app.goal.goalpulse.data.model.liveMatch

import kotlinx.serialization.Serializable

@Serializable

data class Away(
    val id: Int,
    val logo: String,
    val name: String
)