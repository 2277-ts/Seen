package com.seen.app.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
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
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.seen.app.ui.screens.creatework.CreateWorkScreen
import com.seen.app.ui.screens.dashboard.DashboardScreen
import com.seen.app.ui.screens.gallery.GalleryScreen
import com.seen.app.ui.screens.home.HomeScreen
import com.seen.app.ui.screens.leaderboard.LeaderboardScreen
import com.seen.app.ui.screens.login.LoginScreen
import com.seen.app.ui.screens.profile.ProfileScreen
import com.seen.app.ui.screens.workdetail.WorkDetailScreen

data class BottomNavItem(
    val label: String,
    val route: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

val bottomNavItems = listOf(
    BottomNavItem("首页", Screen.Home.route, Icons.Filled.Home, Icons.Outlined.Home),
    BottomNavItem("排行", Screen.Leaderboard.route, Icons.Filled.EmojiEvents, Icons.Outlined.EmojiEvents),
    BottomNavItem("看板", Screen.Dashboard.route, Icons.Filled.BarChart, Icons.Outlined.BarChart),
    BottomNavItem("我的", Screen.Profile.route, Icons.Filled.Person, Icons.Outlined.Person),
)

val bottomNavRoutes = bottomNavItems.map { it.route }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SeenNavHost(
    startDestination: String = Screen.Login.route,
    onLogout: () -> Unit
) {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route
    val showBottomBar = currentRoute in bottomNavRoutes

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                SeenBottomNavBar(navController, currentRoute)
            }
        },
        floatingActionButton = {
            if (showBottomBar) {
                FloatingActionButton(
                    onClick = { navController.navigate(Screen.CreateWork.route) },
                    containerColor = MaterialTheme.colorScheme.primary
                ) {
                    Icon(
                        imageVector = Icons.Filled.Add,
                        contentDescription = "发布",
                        tint = MaterialTheme.colorScheme.onPrimary
                    )
                }
            }
        }
    ) { padding ->
        NavHost(
            navController = navController,
            startDestination = startDestination,
            modifier = Modifier.padding(padding)
        ) {
            composable(Screen.Login.route) {
                LoginScreen(
                    onLoginSuccess = {
                        navController.navigate(Screen.Home.route) {
                            popUpTo(Screen.Login.route) { inclusive = true }
                        }
                    }
                )
            }

            composable(Screen.Home.route) {
                HomeScreen(
                    onWorkClick = { workId ->
                        navController.navigate(Screen.WorkDetail.createRoute(workId))
                    },
                    onGalleryClick = { userId ->
                        navController.navigate(Screen.Gallery.createRoute(userId))
                    }
                )
            }

            composable(Screen.Leaderboard.route) {
                LeaderboardScreen(
                    onWorkClick = { workId ->
                        navController.navigate(Screen.WorkDetail.createRoute(workId))
                    }
                )
            }

            composable(Screen.Dashboard.route) {
                DashboardScreen(
                    onWorkClick = { workId ->
                        navController.navigate(Screen.WorkDetail.createRoute(workId))
                    }
                )
            }

            composable(Screen.Profile.route) {
                ProfileScreen(
                    onLogout = {
                        onLogout()
                        navController.navigate(Screen.Login.route) {
                            popUpTo(0) { inclusive = true }
                        }
                    },
                    onWorkClick = { workId ->
                        navController.navigate(Screen.WorkDetail.createRoute(workId))
                    },
                    onGalleryClick = { userId ->
                        navController.navigate(Screen.Gallery.createRoute(userId))
                    }
                )
            }

            composable(
                route = Screen.WorkDetail.route,
                arguments = listOf(navArgument("workId") { type = NavType.IntType })
            ) {
                val workId = it.arguments?.getInt("workId") ?: return@composable
                WorkDetailScreen(
                    workId = workId,
                    onBack = { navController.popBackStack() },
                    onGalleryClick = { userId ->
                        navController.navigate(Screen.Gallery.createRoute(userId))
                    }
                )
            }

            composable(
                route = Screen.Gallery.route,
                arguments = listOf(navArgument("userId") { type = NavType.IntType })
            ) {
                val userId = it.arguments?.getInt("userId") ?: return@composable
                GalleryScreen(
                    userId = userId,
                    onBack = { navController.popBackStack() },
                    onWorkClick = { workId ->
                        navController.navigate(Screen.WorkDetail.createRoute(workId))
                    }
                )
            }

            composable(Screen.CreateWork.route) {
                CreateWorkScreen(
                    onBack = { navController.popBackStack() },
                    onPublishSuccess = { navController.popBackStack() }
                )
            }
        }
    }
}

@Composable
fun SeenBottomNavBar(navController: NavHostController, currentRoute: String?) {
    NavigationBar(
        containerColor = MaterialTheme.colorScheme.surface,
        tonalElevation = 2.dp
    ) {
        bottomNavItems.forEach { item ->
            val selected = currentRoute == item.route
            NavigationBarItem(
                icon = {
                    Icon(
                        imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                        contentDescription = item.label
                    )
                },
                label = { Text(item.label) },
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
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = MaterialTheme.colorScheme.primary,
                    selectedTextColor = MaterialTheme.colorScheme.primary,
                    indicatorColor = MaterialTheme.colorScheme.primaryContainer
                )
            )
        }
    }
}
