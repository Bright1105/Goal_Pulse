package app.goal.goalpulse

import androidx.annotation.DrawableRes
import kotlinx.serialization.Serializable


@Serializable object LIVE

@Serializable object RESULT


sealed class BottomBarDestinations<T : Any>(
    val route: T,
    @param:DrawableRes val icon: Int,
    val label: String,
    val title: String = label
) {
    object LiveTab : BottomBarDestinations<LIVE>(LIVE, R.drawable.stream, "LIVE")
    object ResultTab : BottomBarDestinations<RESULT>(RESULT, R.drawable.results, "RESULTS", "Previous Results")

}

val bottomNavigationItems = listOf(
    BottomBarDestinations.LiveTab,
    BottomBarDestinations.ResultTab
)