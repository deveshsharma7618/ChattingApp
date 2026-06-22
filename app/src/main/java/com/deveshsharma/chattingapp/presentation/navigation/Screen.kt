package com.deveshsharma.chattingapp.presentation.navigation

sealed class Screen(val route: String) {
    object Splash : Screen("splash")
    object Login : Screen("login")
    object Signup : Screen("signup")
    object Otp : Screen("otp/{email}") {
        fun createRoute(email: String) = "otp/$email"
    }
    object Main : Screen("main")
    object ChatDetail : Screen("chat_detail/{contactId}/{username}/{email}") {
        fun createRoute(contactId: String, username: String, email: String) = 
            "chat_detail/$contactId/$username/$email"
    }
}

sealed class BottomBarScreen(val route: String, val title: String, val icon: Int) {
    object Contacts : BottomBarScreen("contacts", "Contacts", 0)
    object Search : BottomBarScreen("search", "Search", 0)
    object Pending : BottomBarScreen("pending", "Pending", 0)
    object Profile : BottomBarScreen("profile", "Profile", 0)
}