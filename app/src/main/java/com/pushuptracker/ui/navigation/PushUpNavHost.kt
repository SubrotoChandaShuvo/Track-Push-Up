package com.pushuptracker.ui.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Category
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material.icons.outlined.Today
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.pushuptracker.data.local.PreferencesManager
import com.pushuptracker.data.repository.PushUpRepository
import com.pushuptracker.ui.backup.BackupScreen
import com.pushuptracker.ui.backup.BackupViewModel
import com.pushuptracker.ui.history.DayDetailScreen
import com.pushuptracker.ui.history.HistoryScreen
import com.pushuptracker.ui.history.HistoryViewModel
import com.pushuptracker.ui.today.TodayScreen
import com.pushuptracker.ui.today.TodayViewModel
import com.pushuptracker.ui.timer.TimerScreen
import com.pushuptracker.ui.timer.TimerViewModel
import com.pushuptracker.ui.types.TypesScreen
import com.pushuptracker.ui.types.TypesViewModel

sealed class Route(val route: String) {
    data object Today : Route("today")
    data object Timer : Route("timer")
    data object History : Route("history")
    data object Types : Route("types")
    data object Backup : Route("backup")
    data object DayDetail : Route("day/{date}") {
        fun create(localDate: String) = "day/$localDate"
    }
}

private data class BottomTab(
    val route: Route,
    val label: String,
    val icon: ImageVector
)

private val bottomTabs = listOf(
    BottomTab(Route.Today, "Today", Icons.Outlined.Today),
    BottomTab(Route.Timer, "Timer", Icons.Outlined.Timer),
    BottomTab(Route.History, "History", Icons.Outlined.History),
    BottomTab(Route.Types, "Types", Icons.Outlined.Category)
)

@Composable
fun PushUpNavHost(
    repository: PushUpRepository,
    preferencesManager: PreferencesManager
) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = backStackEntry?.destination
    val showBottomBar = bottomTabs.any { tab ->
        currentDestination?.hierarchy?.any { it.route == tab.route.route } == true
    }

    val historyViewModel: HistoryViewModel = viewModel(
        factory = HistoryViewModel.Factory(repository, preferencesManager)
    )

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                NavigationBar {
                    bottomTabs.forEach { tab ->
                        val selected = currentDestination?.hierarchy?.any {
                            it.route == tab.route.route
                        } == true
                        NavigationBarItem(
                            selected = selected,
                            onClick = {
                                navController.navigate(tab.route.route) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = { Icon(tab.icon, contentDescription = tab.label) },
                            label = { Text(tab.label) }
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Route.Today.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Route.Today.route) {
                val vm: TodayViewModel = viewModel(
                    factory = TodayViewModel.Factory(repository, preferencesManager)
                )
                TodayScreen(viewModel = vm)
            }

            composable(Route.Timer.route) {
                val vm: TimerViewModel = viewModel(
                    factory = TimerViewModel.Factory(repository)
                )
                TimerScreen(viewModel = vm)
            }

            composable(Route.History.route) {
                HistoryScreen(
                    viewModel = historyViewModel,
                    onDayClick = { dateIso ->
                        navController.navigate(Route.DayDetail.create(dateIso))
                    }
                )
            }

            composable(
                route = Route.DayDetail.route,
                arguments = listOf(navArgument("date") { type = NavType.StringType })
            ) { entry ->
                val dateIso = entry.arguments?.getString("date") ?: return@composable
                DayDetailScreen(
                    localDate = dateIso,
                    viewModel = historyViewModel,
                    onBack = { navController.popBackStack() }
                )
            }

            composable(Route.Types.route) {
                val vm: TypesViewModel = viewModel(
                    factory = TypesViewModel.Factory(repository)
                )
                TypesScreen(
                    viewModel = vm,
                    onOpenBackup = { navController.navigate(Route.Backup.route) }
                )
            }

            composable(Route.Backup.route) {
                val vm: BackupViewModel = viewModel(
                    factory = BackupViewModel.Factory(repository)
                )
                BackupScreen(
                    viewModel = vm,
                    onBack = { navController.popBackStack() }
                )
            }
        }
    }
}

