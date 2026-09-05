package app.goal.goalpulse.data.model.liveMatch

import kotlinx.serialization.Serializable


@Serializable

data class Goals(
    val away: Int?,
    val home: Int?
)