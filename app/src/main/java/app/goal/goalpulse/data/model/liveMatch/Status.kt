package app.goal.goalpulse.data.model.liveMatch

import kotlinx.serialization.Serializable

@Serializable
data class Status(
    val elapsed: Int?,
    val short: String
)