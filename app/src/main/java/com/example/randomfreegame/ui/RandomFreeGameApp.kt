package com.example.randomfreegame.ui

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.randomfreegame.R
import com.example.randomfreegame.ui.navigation.AppRoutes
import com.example.randomfreegame.ui.screens.AboutScreen
import com.example.randomfreegame.ui.screens.BrowseScreen
import com.example.randomfreegame.ui.screens.FavoritesScreen
import com.example.randomfreegame.ui.screens.GameDetailsScreen
import com.example.randomfreegame.ui.screens.HomeScreen

private data class BottomItem(
    val route: String,
    val labelRes: Int,
    val icon: @Composable () -> Unit
)

@Composable
fun RandomFreeGameApp() {
    val navController = rememberNavController()
    val items = listOf(
        BottomItem(AppRoutes.HOME, R.string.tab_home) { Icon(Icons.Filled.Home, null) },
        BottomItem(AppRoutes.FAVORITES, R.string.tab_favorites) { Icon(Icons.Filled.Favorite, null) },
        BottomItem(AppRoutes.BROWSE, R.string.tab_browse) { Icon(Icons.Filled.Explore, null) }
    )
    val entry by navController.currentBackStackEntryAsState()
    val currentRoute = entry?.destination?.route

    Scaffold(
        bottomBar = {
            if (currentRoute == AppRoutes.HOME ||
                currentRoute == AppRoutes.FAVORITES ||
                currentRoute == AppRoutes.BROWSE
            ) {
                AppBottomBar(navController, items)
            }
        }
    ) { padding ->
        NavHost(
            navController = navController,
            startDestination = AppRoutes.HOME,
            modifier = Modifier
        ) {
            composable(AppRoutes.HOME) {
                HomeScreen(
                    outerPadding = padding,
                    onOpenDetails = { navController.navigate(AppRoutes.details(it)) },
                    onOpenAbout = { navController.navigate(AppRoutes.ABOUT) }
                )
            }
            composable(AppRoutes.FAVORITES) {
                FavoritesScreen(
                    outerPadding = padding,
                    onOpenDetails = { navController.navigate(AppRoutes.details(it)) },
                    onOpenAbout = { navController.navigate(AppRoutes.ABOUT) }
                )
            }
            composable(AppRoutes.BROWSE) {
                BrowseScreen(
                    outerPadding = padding,
                    onOpenDetails = { navController.navigate(AppRoutes.details(it)) },
                    onOpenAbout = { navController.navigate(AppRoutes.ABOUT) }
                )
            }
            composable(
                route = AppRoutes.DETAILS,
                arguments = listOf(navArgument("id") { type = NavType.IntType })
            ) {
                GameDetailsScreen(
                    outerPadding = padding,
                    onOpenAbout = { navController.navigate(AppRoutes.ABOUT) },
                    onNavigateBack = { navController.popBackStack() }
                )
            }
            composable(AppRoutes.ABOUT) {
                AboutScreen(
                    outerPadding = padding,
                    onNavigateBack = { navController.popBackStack() }
                )
            }
        }
    }
}

@Composable
private fun AppBottomBar(
    navController: NavHostController,
    items: List<BottomItem>
) {
    val entry by navController.currentBackStackEntryAsState()
    val currentRoute = entry?.destination?.route
    NavigationBar {
        items.forEach { item ->
            val selected = currentRoute == item.route
            NavigationBarItem(
                selected = selected,
                onClick = {
                    navController.navigate(item.route) {
                        popUpTo(navController.graph.findStartDestination().id) {
                            saveState = true
                        }
                        launchSingleTop = true
                        restoreState = true
                    }
                },
                icon = item.icon,
                label = { Text(stringResource(id = item.labelRes)) }
            )
        }
    }
}
