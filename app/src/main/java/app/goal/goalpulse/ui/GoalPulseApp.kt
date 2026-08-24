package app.goal.goalpulse.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavDestination
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import app.goal.goalpulse.BottomBarDestinations
import app.goal.goalpulse.CLIPS
import app.goal.goalpulse.EXPLORE
import app.goal.goalpulse.HOME
import app.goal.goalpulse.LIVE
import app.goal.goalpulse.PROFILE
import app.goal.goalpulse.bottomNavigationItems
import app.goal.goalpulse.rememberAppState
import app.goal.goalpulse.ui.screens.clips.ClipsScreen
import app.goal.goalpulse.ui.screens.explore.ExploreScreen
import app.goal.goalpulse.ui.screens.home.HomeScreen
import app.goal.goalpulse.ui.screens.live.LiveScreen
import app.goal.goalpulse.ui.screens.profile.ProfileScreen


@Composable
fun GoalPulseApp() {

    val appState = rememberAppState()
    val navBackStackEntry by appState.navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination
    val startDestination = HOME

    val topBarTitle = remember(currentDestination) {
        bottomNavigationItems.find { item ->
            currentDestination?.hasRoute(item.route::class) == true
        }?.title ?: "GoalPulse"
    }

    Scaffold(
        topBar = {
            MyTopAppbar(title = topBarTitle)
        },
        bottomBar = {
            MyBottomNavigation(
                currentDestination = currentDestination,
                onTabSelected = { appState.navigateToTab(it) },
                bottomBarItems = bottomNavigationItems
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        Box(modifier = Modifier.padding(innerPadding)) {
            NavHost(
                navController = appState.navController,
                startDestination = startDestination
            ) {
                composable<HOME> {
                    HomeScreen()
                }
                composable<LIVE> {
                    LiveScreen()
                }
                composable<CLIPS> {
                    ClipsScreen()
                }
                composable<EXPLORE> {
                    ExploreScreen()
                }
                composable<PROFILE> {
                    ProfileScreen()
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun MyTopAppbar(
    title: String
) {
    TopAppBar(
        title = {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.ExtraBold
            )
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.background
        ),
        modifier = Modifier.windowInsetsPadding(WindowInsets.statusBars)
    )
}

@Composable
private fun MyBottomNavigation(
    currentDestination: NavDestination?,
    onTabSelected: (Any) -> Unit,
    bottomBarItems: List<BottomBarDestinations<out Any>>
) {
    val grey = MaterialTheme.colorScheme.onSurface.copy(0.5f)
    NavigationBar(
        containerColor = MaterialTheme.colorScheme.surface,
        tonalElevation = 0.dp,
        modifier = Modifier.clip(RoundedCornerShape(topStart = 14.dp, topEnd = 14.dp))
            .height(80.dp)
    ) {
        bottomBarItems.forEach { item ->
            val isSelected = currentDestination?.hierarchy?.any { it.hasRoute(item.route::class) } == true

            NavigationBarItem(
                selected = isSelected,
                onClick = { onTabSelected(item.route) },
                alwaysShowLabel = true,
                label = {
                    Text(
                        text = item.label,
                        style = MaterialTheme.typography.labelMedium,
                        color = if (isSelected) MaterialTheme.colorScheme.primary else grey
                    )
                },
                icon = {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        if (isSelected) {
                            Box(modifier = Modifier.width(36.dp).height(3.dp).background(
                                MaterialTheme.colorScheme.primary, RoundedCornerShape(2.dp)))
                        } else {
                            Spacer(Modifier.height(3.dp))
                        }

                        Icon(
                            painter = painterResource(item.icon),
                            contentDescription = item.label,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = MaterialTheme.colorScheme.primary,
                    unselectedIconColor = grey,
                    indicatorColor = Color.Transparent
                )
            )
        }
    }
}