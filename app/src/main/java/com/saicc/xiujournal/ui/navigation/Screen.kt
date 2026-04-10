package com.saicc.xiujournal.ui.navigation

sealed class Screen(val route: String) {
    object JournalHome : Screen("journal_home")
    object AddEntry : Screen("add_entry")
    object JournalSummary : Screen("journal_summary")
    object Profile : Screen("profile")
}

val bottomNavItems = listOf(
    BottomNavItem(route = Screen.JournalHome.route, title = "首页", icon = "home"),
    BottomNavItem(route = Screen.JournalSummary.route, title = "汇总", icon = "bar_chart"),
    BottomNavItem(route = Screen.Profile.route, title = "我的", icon = "person")
)

data class BottomNavItem(
    val route: String,
    val title: String,
    val icon: String
)
