package app.goal.goalpulse.data.model.liveMatch

import kotlinx.serialization.Serializable


@Serializable

data class Teams(
    val away: Away,
    val home: Home
)