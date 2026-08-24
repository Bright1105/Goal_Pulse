package app.goal.goalpulse

import androidx.annotation.DrawableRes
import kotlinx.serialization.Serializable


@Serializable object HOME
@Serializable object LIVE
@Serializable object CLIPS
@Serializable object EXPLORE
@Serializable object PROFILE


sealed class BottomBarDestinations<T : Any>(
    val route: T,
    @param:DrawableRes val icon: Int,
    val label: String,
    val title: String = label
) {
    object HomeTab : BottomBarDestinations<HOME>(HOME, R.drawable.home, "Home", "GoalPulse")
    object LiveTab : BottomBarDestinations<LIVE>(LIVE, R.drawable.stream, "Live")
    object ClipsTab : BottomBarDestinations<CLIPS>(CLIPS, R.drawable.video, "Clips", "HighLights")
    object ExploreTab : BottomBarDestinations<EXPLORE>(EXPLORE, R.drawable.search, "Explore")
    object ProfileTab : BottomBarDestinations<PROFILE>(PROFILE, R.drawable.user, "Profile")
}

val bottomNavigationItems = listOf(
    BottomBarDestinations.HomeTab,
    BottomBarDestinations.LiveTab,
    BottomBarDestinations.ClipsTab,
    BottomBarDestinations.ExploreTab,
    BottomBarDestinations.ProfileTab
)