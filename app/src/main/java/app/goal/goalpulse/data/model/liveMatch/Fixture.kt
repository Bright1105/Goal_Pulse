package app.goal.goalpulse.data.model.liveMatch

import kotlinx.serialization.Serializable


@Serializable
data class Fixture(
    val id: Int,
    val status: Status
)