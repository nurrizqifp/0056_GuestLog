package com.rizqi.guestlog.uicontroller

import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.rizqi.guestlog.uicontroller.route.GuideDestination
import com.rizqi.guestlog.uicontroller.route.LocalFilesDestination
import com.rizqi.guestlog.uicontroller.route.MempelaiAttendanceDestination
import com.rizqi.guestlog.uicontroller.route.MempelaiGreetingDestination
import com.rizqi.guestlog.uicontroller.route.MempelaiHomeDestination
import com.rizqi.guestlog.view.LocalFilesScreen
import com.rizqi.guestlog.view.MempelaiAttendanceScreen
import com.rizqi.guestlog.view.MempelaiGreetingScreen
import com.rizqi.guestlog.view.MempelaiHomeScreen

internal fun NavGraphBuilder.mempelaiNavGraph(
    navController: NavHostController,
    onLogoutClick: () -> Unit
) {
    composable(MempelaiHomeDestination.route) {
        MempelaiHomeScreen(
            onOpenAttendances = { eventId ->
                navController.navigate(MempelaiAttendanceDestination.createRoute(eventId))
            },
            onOpenGreetings = { eventId ->
                navController.navigate(MempelaiGreetingDestination.createRoute(eventId))
            },
            onHelpClick = { navController.navigate(GuideDestination.createRoute("MEMPELAI")) },
            onLogoutClick = onLogoutClick
        )
    }

    composable(
        route = MempelaiAttendanceDestination.routePattern,
        arguments = listOf(
            navArgument(MempelaiAttendanceDestination.eventIdArg) {
                type = NavType.IntType
                defaultValue = 0
            }
        )
    ) { backStackEntry ->
        val eventId = backStackEntry.arguments?.getInt(MempelaiAttendanceDestination.eventIdArg) ?: 0
        MempelaiAttendanceScreen(
            eventId = if (eventId > 0) eventId else null,
            onOpenLocalFiles = {
                navController.navigate(LocalFilesDestination.route) {
                    popUpTo(MempelaiHomeDestination.route) { saveState = true }
                    launchSingleTop = true
                }
            },
            onHelpClick = { navController.navigate(GuideDestination.createRoute("MEMPELAI")) },
            onLogoutClick = onLogoutClick
        )
    }

    composable(
        route = MempelaiGreetingDestination.routePattern,
        arguments = listOf(
            navArgument(MempelaiGreetingDestination.eventIdArg) {
                type = NavType.IntType
                defaultValue = 0
            }
        )
    ) { backStackEntry ->
        val eventId = backStackEntry.arguments?.getInt(MempelaiGreetingDestination.eventIdArg) ?: 0
        MempelaiGreetingScreen(
            eventId = if (eventId > 0) eventId else null,
            onHelpClick = { navController.navigate(GuideDestination.createRoute("MEMPELAI")) },
            onLogoutClick = onLogoutClick
        )
    }

    composable(LocalFilesDestination.route) {
        LocalFilesScreen(
            onHelpClick = { navController.navigate(GuideDestination.createRoute("MEMPELAI")) },
            onLogoutClick = onLogoutClick
        )
    }
}
