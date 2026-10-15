package app.goal.goalpulse.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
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
import androidx.navigation.toRoute
import app.goal.goalpulse.BottomBarDestinations
import app.goal.goalpulse.HIGHLIGHTS
import app.goal.goalpulse.LIVE
import app.goal.goalpulse.MATCH_DETAIL
import app.goal.goalpulse.RESULT
import app.goal.goalpulse.bottomNavigationItems
import app.goal.goalpulse.rememberAppState
import app.goal.goalpulse.ui.screens.detail.MatchDetailScreen
import app.goal.goalpulse.ui.screens.highlight.HighLightScreen
import app.goal.goalpulse.ui.screens.live.LiveScreen
import app.goal.goalpulse.ui.screens.results.ResultScreen


@Composable
fun GoalPulseApp() {

    val appState = rememberAppState()
    val navBackStackEntry by appState.navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination
    val startDestination = RESULT

    val topBarTitle = remember(currentDestination) {
        bottomNavigationItems.find { item ->
            currentDestination?.hasRoute(item.route::class) == true
        }?.title ?: "GoalPulse"
    }

    val hideBottomBar = currentDestination?.hasRoute(MATCH_DETAIL::class) == true
    val hideTopBar = currentDestination?.hasRoute(MATCH_DETAIL::class) == true


    Scaffold(
        topBar = {
            MyTopAppbar(title = topBarTitle)
        },
        bottomBar = {
            if (!hideBottomBar) {
                MyBottomNavigation(
                    currentDestination = currentDestination,
                    onTabSelected = { appState.navigateToTab(it) },
                    bottomBarItems = bottomNavigationItems
                )
            }

        },
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        Box(modifier = Modifier.padding(innerPadding)) {
            NavHost(
                navController = appState.navController,
                startDestination = startDestination
            ) {
                composable<LIVE> {
                    LiveScreen(
                        navigateToMatchDetails = { id -> appState.navController.navigate(MATCH_DETAIL(fixtureId = id)) }
                    )
                }

                composable<RESULT> {
                    ResultScreen(
                        navigateToMatchDetails = { id -> appState.navController.navigate(MATCH_DETAIL(fixtureId = id)) }
                    )
                }

                composable<MATCH_DETAIL> { backStackEntry ->
                    val detail: MATCH_DETAIL = backStackEntry.toRoute()
                    MatchDetailScreen(fixtureId = detail.fixtureId, onBackClick = {})
                }

                composable<HIGHLIGHTS> {
                    HighLightScreen()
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
            Column {
                Spacer(Modifier.height(20.dp))
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.ExtraBold
                )
            }

        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.background
        ),
       windowInsets = WindowInsets(0,0,0,0)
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