package app.goal.goalpulse

import androidx.annotation.DrawableRes
import app.goal.goalpulse.data.model.liveMatch.LiveMatches
import kotlinx.serialization.Serializable


@Serializable object LIVE
@Serializable data class MATCH_DETAIL(val fixtureId: Int)
@Serializable object RESULT
@Serializable object  HIGHLIGHTS

sealed class BottomBarDestinations<T : Any>(
    val route: T,
    @param:DrawableRes val icon: Int,
    val label: String,
    val title: String = label
) {
    object LiveTab : BottomBarDestinations<LIVE>(LIVE, R.drawable.stream, "LIVE")
    object ResultTab : BottomBarDestinations<RESULT>(RESULT, R.drawable.results, "RESULTS", "Previous Results")
    object HighlightsTab : BottomBarDestinations<HIGHLIGHTS>(HIGHLIGHTS, R.drawable.video, "CLIPS")
}

val bottomNavigationItems = listOf(
    BottomBarDestinations.ResultTab,
    BottomBarDestinations.LiveTab,
    BottomBarDestinations.HighlightsTab
)