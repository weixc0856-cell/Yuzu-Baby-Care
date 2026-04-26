package com.yuzubaby.app.ui

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.navArgument
import com.yuzubaby.app.ui.screen.home.HomeScreen
import com.yuzubaby.app.ui.screen.record.RecordScreen
import com.yuzubaby.app.ui.screen.stats.StatsScreen
import com.yuzubaby.app.ui.screen.settings.SettingsScreen

sealed class NavRoute(
    val route: String,
    val label: String,
    val icon: ImageVector
) {
    data object Home : NavRoute("home", "首页", Icons.Default.Home)
    data object Record : NavRoute("record?recordId={recordId}", "记录", Icons.Default.AddCircle) {
        fun createRoute(recordId: String? = null): String =
            if (recordId != null) "record?recordId=$recordId" else "record"
    }
    data object Stats : NavRoute("stats", "统计", Icons.Default.BarChart)
    data object Settings : NavRoute("settings", "设置", Icons.Default.Settings)

    companion object {
        val bottomNavItems = listOf(Home, Stats, Record, Settings)
    }
}

@Composable
fun YuzuBabyNavHost(navController: NavHostController) {
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination

    Scaffold(
        bottomBar = {
            NavigationBar(modifier = Modifier.height(56.dp)) {
                NavRoute.bottomNavItems.forEach { screen ->
                    val selected = currentDestination?.hierarchy?.any {
                        it.route == screen.route
                    } == true

                    NavigationBarItem(
                        icon = {
                            Icon(
                                screen.icon,
                                contentDescription = screen.label,
                                modifier = Modifier.size(20.dp)
                            )
                        },
                        label = {
                            Text(
                                screen.label,
                                style = MaterialTheme.typography.labelSmall
                            )
                        },
                        selected = selected,
                        onClick = {
                            val targetRoute = when (screen) {
                                is NavRoute.Record -> NavRoute.Record.createRoute()
                                else -> screen.route
                            }
                            navController.navigate(targetRoute) {
                                popUpTo(navController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        }
                    )
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = NavRoute.Home.route,
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            composable(NavRoute.Home.route) {
                HomeScreen(navController = navController)
            }

            composable(
                route = NavRoute.Record.route,
                arguments = listOf(
                    navArgument("recordId") {
                        type = NavType.StringType
                        nullable = true
                        defaultValue = null
                    }
                )
            ) { backStackEntry ->
                val recordId = backStackEntry.arguments?.getString("recordId")
                RecordScreen(
                    navController = navController,
                    recordId = recordId
                )
            }

            composable(NavRoute.Stats.route) {
                StatsScreen(navController = navController)
            }

            composable(NavRoute.Settings.route) {
                SettingsScreen(navController = navController)
            }
        }
    }
}
