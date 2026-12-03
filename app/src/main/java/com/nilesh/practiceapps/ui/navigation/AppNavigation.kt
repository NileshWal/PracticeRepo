package com.nilesh.practiceapps.ui.navigation

import android.net.Uri
import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import com.nilesh.practiceapps.ui.theme.SystemInsets
import com.nilesh.practiceapps.ui.theme.aboveNavigationBar
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.navigation.NavDestination
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.nilesh.practiceapps.R
import com.nilesh.practiceapps.network.ResponseClass
import com.nilesh.practiceapps.ui.screens.PeopleScreen
import com.nilesh.practiceapps.ui.screens.PersonMapScreen
import androidx.fragment.compose.AndroidFragment
import com.nilesh.practiceapps.ui.fragment.PhotosFragment
import com.nilesh.practiceapps.ui.screens.PostDetailScreen
import com.nilesh.practiceapps.ui.screens.PostsScreen

private enum class Tab(val route: String, @StringRes val label: Int, @DrawableRes val icon: Int) {
    Photos("photos", R.string.tab_photos, R.drawable.ic_photos),
    People("people", R.string.tab_people, R.drawable.ic_people),
    Posts("posts", R.string.tab_posts, R.drawable.ic_article),
}

private const val ROUTE_MAP = "map/{lat}/{lng}?name={name}&address={address}"
private const val ROUTE_POST = "post"
private const val KEY_POST = "post"
private const val WIDE_LAYOUT_DP = 600

@Composable
fun PracticeApp() {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val destination = backStackEntry?.destination
    val showTabs = Tab.entries.any { destination.isIn(it.route) }
    val wide = LocalConfiguration.current.screenWidthDp >= WIDE_LAYOUT_DP

    Scaffold(
        contentWindowInsets = SystemInsets.scaffold,
        bottomBar = {
            if (!wide) {
                AnimatedVisibility(
                    visible = showTabs,
                    enter = slideInVertically(tween(250)) { it } + fadeIn(),
                    exit = slideOutVertically(tween(200)) { it } + fadeOut(),
                ) {
                    NavigationBar {
                        Tab.entries.forEach { tab ->
                            NavigationBarItem(
                                selected = destination.isIn(tab.route),
                                onClick = { navController.switchTab(tab) },
                                icon = { Icon(painterResource(tab.icon), contentDescription = null) },
                                label = { Text(stringResource(tab.label)) },
                            )
                        }
                    }
                }
            }
        },
    ) { padding ->
        Row(
            Modifier
                .padding(padding)
                .fillMaxSize(),
        ) {
            if (wide && showTabs) {
                NavigationRail(windowInsets = SystemInsets.rail) {
                    Tab.entries.forEach { tab ->
                        NavigationRailItem(
                            selected = destination.isIn(tab.route),
                            onClick = { navController.switchTab(tab) },
                            icon = { Icon(painterResource(tab.icon), contentDescription = null) },
                            label = { Text(stringResource(tab.label)) },
                        )
                    }
                }
            }
            AppNavHost(
                navController,
                Modifier
                    .weight(1f)
                    // Rail layout has no bottom bar, so clear the gesture bar here.
                    .then(if (wide) Modifier.aboveNavigationBar() else Modifier),
            )
        }
    }
}

@Composable
private fun AppNavHost(navController: NavHostController, modifier: Modifier) {
    NavHost(
        navController = navController,
        startDestination = Tab.Photos.route,
        modifier = modifier,
        enterTransition = { fadeIn(tween(280, delayMillis = 80)) + slideInVertically(tween(280, delayMillis = 80)) { it / 24 } },
        exitTransition = { fadeOut(tween(100)) },
        popEnterTransition = { fadeIn(tween(280, delayMillis = 80)) },
        popExitTransition = { fadeOut(tween(100)) + slideOutVertically(tween(200)) { it / 24 } },
    ) {
        composable(Tab.Photos.route) { AndroidFragment<PhotosFragment>(Modifier.fillMaxSize()) } // XML screen
        composable(Tab.People.route) {
            PeopleScreen(onOpenMap = { person ->
                navController.navigate(
                    "map/${person.latitude ?: 0.0}/${person.longitude ?: 0.0}" +
                        "?name=${Uri.encode(listOfNotNull(person.firstName, person.lastName).joinToString(" "))}" +
                        "&address=${Uri.encode(listOf(person.city, person.state, person.country).filter { !it.isNullOrBlank() }.joinToString(", "))}",
                )
            })
        }
        composable(Tab.Posts.route) {
            PostsScreen(onOpenPost = { post ->
                navController.currentBackStackEntry?.savedStateHandle?.set(KEY_POST, post)
                navController.navigate(ROUTE_POST)
            })
        }
        composable(
            route = ROUTE_MAP,
            arguments = listOf(
                navArgument("lat") { type = NavType.StringType },
                navArgument("lng") { type = NavType.StringType },
                navArgument("name") { type = NavType.StringType; defaultValue = "" },
                navArgument("address") { type = NavType.StringType; defaultValue = "" },
            ),
        ) { entry ->
            PersonMapScreen(
                name = entry.arguments?.getString("name").orEmpty(),
                address = entry.arguments?.getString("address").orEmpty(),
                latitude = entry.arguments?.getString("lat")?.toDoubleOrNull() ?: 0.0,
                longitude = entry.arguments?.getString("lng")?.toDoubleOrNull() ?: 0.0,
                onBack = { navController.popBackStack() },
            )
        }
        composable(ROUTE_POST) {
            val post: ResponseClass.UserData? =
                navController.previousBackStackEntry?.savedStateHandle?.get(KEY_POST)
            if (post != null) {
                PostDetailScreen(post = post, onBack = { navController.popBackStack() })
            }
        }
    }
}

private fun NavDestination?.isIn(route: String): Boolean =
    this?.hierarchy?.any { it.route == route } == true

private fun NavHostController.switchTab(tab: Tab) {
    navigate(tab.route) {
        popUpTo(graph.findStartDestination().id) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
}
