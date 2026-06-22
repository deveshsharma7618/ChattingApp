package com.deveshsharma.chattingapp.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.deveshsharma.chattingapp.domain.repository.AuthRepository
import com.deveshsharma.chattingapp.presentation.auth.AuthViewModel
import com.deveshsharma.chattingapp.presentation.auth.LoginScreen
import com.deveshsharma.chattingapp.presentation.auth.OtpScreen
import com.deveshsharma.chattingapp.presentation.auth.SignupScreen
import com.deveshsharma.chattingapp.presentation.auth.SplashScreen
import com.deveshsharma.chattingapp.presentation.chat.ChatDetailScreen
import com.deveshsharma.chattingapp.presentation.chat.ChatViewModel
import com.deveshsharma.chattingapp.presentation.main.MainScreen
import javax.inject.Inject

@Composable
fun SetupNavGraph(
    navController: NavHostController,
    startDestination: String,
    authRepository: AuthRepository
) {
    NavHost(
        navController = navController,
        startDestination = startDestination
    ) {
        composable(route = Screen.Splash.route) {
            SplashScreen(
                onNavigateToLogin = {
                    navController.navigate(Screen.Login.route) {
                        popUpTo(Screen.Splash.route) { inclusive = true }
                    }
                },
                onNavigateToMain = {
                    navController.navigate(Screen.Main.route) {
                        popUpTo(Screen.Splash.route) { inclusive = true }
                    }
                },
                authRepository = authRepository
            )
        }
        composable(route = Screen.Login.route) {
            val viewModel: AuthViewModel = hiltViewModel()
            LoginScreen(
                onLoginSuccess = {
                    navController.navigate(Screen.Main.route) {
                        popUpTo(Screen.Login.route) { inclusive = true }
                    }
                },
                onNavigateToSignup = {
                    navController.navigate(Screen.Signup.route)
                },
                viewModel = viewModel
            )
        }
        composable(route = Screen.Signup.route) {
            val viewModel: AuthViewModel = hiltViewModel()
            SignupScreen(
                onSignupSuccess = { email ->
                    navController.navigate(Screen.Otp.createRoute(email))
                },
                onNavigateToLogin = {
                    navController.popBackStack()
                },
                viewModel = viewModel
            )
        }
        composable(
            route = Screen.Otp.route,
            arguments = listOf(navArgument("email") { type = NavType.StringType })
        ) { backStackEntry ->
            val email = backStackEntry.arguments?.getString("email") ?: ""
            val viewModel: AuthViewModel = hiltViewModel()
            OtpScreen(
                email = email,
                onVerificationSuccess = {
                    navController.navigate(Screen.Main.route) {
                        popUpTo(Screen.Login.route) { inclusive = true }
                    }
                },
                viewModel = viewModel
            )
        }
        composable(route = Screen.Main.route) {
            val authViewModel: AuthViewModel = hiltViewModel()
            MainScreen(
                onContactSelected = { id, name, email ->
                    navController.navigate(Screen.ChatDetail.createRoute(id, name, email))
                },
                onLogout = {
                    authViewModel.logout()
                    navController.navigate(Screen.Login.route) {
                        popUpTo(Screen.Main.route) { inclusive = true }
                    }
                }
            )
        }
        composable(
            route = Screen.ChatDetail.route,
            arguments = listOf(
                navArgument("username") { type = NavType.StringType },
                navArgument("email") { type = NavType.StringType }
            )
        ) { backStackEntry ->
            val username = backStackEntry.arguments?.getString("username") ?: ""
            val email = backStackEntry.arguments?.getString("email") ?: ""
            val viewModel: ChatViewModel = hiltViewModel()
            ChatDetailScreen(
                username = username,
                email = email,
                viewModel = viewModel
            )
        }
    }
}