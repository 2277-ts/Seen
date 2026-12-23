package com.seen.app.navigation

/**
 * 导航路由定义
 */
sealed class Screen(val route: String) {
    data object Login : Screen("login")
    data object Home : Screen("home")
    data object Leaderboard : Screen("leaderboard")
    data object Dashboard : Screen("dashboard")
    data object Profile : Screen("profile")
    data object CreateWork : Screen("create")
    data object WorkDetail : Screen("work/{workId}") {
        fun createRoute(workId: Int) = "work/$workId"
    }
    data object Gallery : Screen("gallery/{userId}") {
        fun createRoute(userId: Int) = "gallery/$userId"
    }
}
