package app.goal.goalpulse.data.model

import kotlinx.serialization.Serializable

@Serializable
data class BaseResponse<T>(
    val results: Int,
    val response: T,
    val errors: List<String> = emptyList()
)
