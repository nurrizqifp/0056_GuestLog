package com.rizqi.guestlog.uicontroller

import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.rizqi.guestlog.uicontroller.route.GuestCheckCodeDestination
import com.rizqi.guestlog.uicontroller.route.GuestEventListDestination
import com.rizqi.guestlog.uicontroller.route.GuideDestination
import com.rizqi.guestlog.uicontroller.route.LoginDestination
import com.rizqi.guestlog.uicontroller.route.MempelaiHomeDestination
import com.rizqi.guestlog.uicontroller.route.ModeSelectDestination
import com.rizqi.guestlog.uicontroller.route.PanitiaHomeDestination
import com.rizqi.guestlog.uicontroller.route.RegisterDestination
import com.rizqi.guestlog.uicontroller.route.SplashDestination
import com.rizqi.guestlog.view.GuideScreen
import com.rizqi.guestlog.view.LoginScreen
import com.rizqi.guestlog.view.ModeSelectScreen
import com.rizqi.guestlog.view.RegisterScreen
import com.rizqi.guestlog.view.SplashScreen

internal fun NavGraphBuilder.authNavGraph(navController: NavHostController) {
    composable(SplashDestination.route) {
        SplashScreen(
            onNavigateToModeSelect = {
                navController.navigate(ModeSelectDestination.route) {
                    popUpTo(SplashDestination.route) { inclusive = true }
                }
            },
            onNavigateToPanitiaHome = {
                navController.navigate(PanitiaHomeDestination.route) {
                    popUpTo(SplashDestination.route) { inclusive = true }
                }
            },
            onNavigateToMempelaiHome = {
                navController.navigate(MempelaiHomeDestination.route) {
                    popUpTo(SplashDestination.route) { inclusive = true }
                }
            }
        )
    }

    composable(ModeSelectDestination.route) {
        ModeSelectScreen(
            onGuestSubmitClick = { navController.navigate(GuestEventListDestination.route) },
            onGuestCheckCodeClick = {
                navController.navigate(GuestCheckCodeDestination.createRoute())
            },
            onMempelaiLoginClick = {
                navController.navigate(LoginDestination.createRoute("MEMPELAI"))
            },
            onPanitiaLoginClick = {
                navController.navigate(LoginDestination.createRoute("PANITIA"))
            },
            onHelpClick = { navController.navigate(GuideDestination.createRoute("TAMU")) }
        )
    }

    composable(
        route = GuideDestination.routeWithArg,
        arguments = listOf(navArgument(GuideDestination.roleArg) { type = NavType.StringType })
    ) { backStackEntry ->
        val role = backStackEntry.arguments?.getString(GuideDestination.roleArg) ?: "TAMU"
        GuideScreen(
            role = role,
            onNavigateBack = { navController.popBackStack() }
        )
    }

    composable(
        route = LoginDestination.routePattern,
        arguments = listOf(
            navArgument(LoginDestination.roleArg) {
                type = NavType.StringType
                defaultValue = "MEMPELAI"
            }
        )
    ) { backStackEntry ->
        val roleHint = backStackEntry.arguments?.getString(LoginDestination.roleArg) ?: "MEMPELAI"
        LoginScreen(
            roleHint = roleHint,
            onNavigateBack = {
                if (!navController.popBackStack()) {
                    navController.navigate(ModeSelectDestination.route) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            },
            onNavigateToRegister = { navController.navigate(RegisterDestination.route) },
            onLoginSuccess = { role ->
                val target = if (role == "PANITIA") {
                    PanitiaHomeDestination.route
                } else {
                    MempelaiHomeDestination.route
                }
                navController.navigate(target) {
                    popUpTo(0) { inclusive = true }
                }
            }
        )
    }

    composable(RegisterDestination.route) {
        RegisterScreen(
            onNavigateBack = { navController.popBackStack() },
            onNavigateToHome = {
                navController.navigate(ModeSelectDestination.route) {
                    popUpTo(0) { inclusive = true }
                }
            }
        )
    }
}
