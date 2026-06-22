package com.deveshsharma.chattingapp.presentation.main

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Contacts
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.deveshsharma.chattingapp.presentation.navigation.BottomBarScreen

import androidx.compose.material.icons.filled.Notifications

@Composable
fun MainScreen(
    onContactSelected: (String, String, String) -> Unit,
    onLogout: () -> Unit,
) {
    val navController = rememberNavController()
    Scaffold(
        bottomBar = {
            BottomBar(navController = navController)
        }
    ) { innerPadding ->
        BottomNavGraph(
            navController = navController,
            onContactSelected = onContactSelected,
            onLogout = onLogout,
            modifier = Modifier.padding(innerPadding)
        )
    }
}

@Composable
fun BottomBar(navController: NavHostController) {
    val screens = listOf(
        BottomBarScreen.Contacts,
        BottomBarScreen.Search,
        BottomBarScreen.Pending,
        BottomBarScreen.Profile,
    )
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination

    NavigationBar {
        screens.forEach { screen ->
            val icon = when (screen) {
                BottomBarScreen.Contacts -> Icons.Default.Contacts
                BottomBarScreen.Search -> Icons.Default.Search
                BottomBarScreen.Pending -> Icons.Default.Notifications
                BottomBarScreen.Profile -> Icons.Default.Person
            }
            NavigationBarItem(
                label = { Text(text = screen.title) },
                icon = { Icon(imageVector = icon, contentDescription = "Navigation Icon") },
                selected = currentDestination?.hierarchy?.any { it.route == screen.route } == true,
                onClick = {
                    navController.navigate(screen.route) {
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

@Composable
fun BottomNavGraph(
    navController: NavHostController,
    onContactSelected: (String, String, String) -> Unit,
    onLogout: () -> Unit,
    modifier: Modifier = Modifier
) {
    NavHost(
        navController = navController,
        startDestination = BottomBarScreen.Contacts.route,
        modifier = modifier
    ) {
        composable(route = BottomBarScreen.Contacts.route) {
            ContactScreen(onContactSelected = onContactSelected)
        }
        composable(route = BottomBarScreen.Search.route) {
            SearchScreen(onContactSelected = onContactSelected)
        }
        composable(route = BottomBarScreen.Pending.route) {
            PendingScreen()
        }
        composable(route = BottomBarScreen.Profile.route) {
            ProfileScreen(onLogout = onLogout)
        }
    }
}
