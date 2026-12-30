package com.rizqi.guestlog.uicontroller

import android.net.Uri
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.rizqi.guestlog.uicontroller.route.GuestCheckCodeDestination
import com.rizqi.guestlog.uicontroller.route.GuestEventListDestination
import com.rizqi.guestlog.uicontroller.route.GuestGreetingDestination
import com.rizqi.guestlog.uicontroller.route.GuestSubmitDestination
import com.rizqi.guestlog.uicontroller.route.GuideDestination
import com.rizqi.guestlog.uicontroller.route.ModeSelectDestination
import com.rizqi.guestlog.view.GuestCheckCodeScreen
import com.rizqi.guestlog.view.GuestEventListScreen
import com.rizqi.guestlog.view.GuestGreetingScreen
import com.rizqi.guestlog.view.GuestSubmitScreen

internal fun NavGraphBuilder.guestNavGraph(navController: NavHostController) {
    composable(GuestEventListDestination.route) {
        GuestEventListScreen(
            onNavigateBack = { navController.popBackStack() },
            onHelpClick = { navController.navigate(GuideDestination.createRoute("TAMU")) },
            onSelectEvent = { eventId, title ->
                val encodedTitle = Uri.encode(title)
                navController.navigate("${GuestSubmitDestination.route}/$eventId/$encodedTitle")
            },
            onCheckCodeClick = {
                navController.navigate(GuestCheckCodeDestination.createRoute())
            }
        )
    }

    composable(
        route = GuestSubmitDestination.routeWithArgs,
        arguments = listOf(
            navArgument(GuestSubmitDestination.eventIdArg) { type = NavType.IntType },
            navArgument(GuestSubmitDestination.eventTitleArg) { type = NavType.StringType }
        )
    ) { backStackEntry ->
        val eventId = backStackEntry.arguments?.getInt(GuestSubmitDestination.eventIdArg) ?: 0
        val eventTitle = Uri.decode(
            backStackEntry.arguments?.getString(GuestSubmitDestination.eventTitleArg).orEmpty()
        )
        GuestSubmitScreen(
            eventId = eventId,
            eventTitle = eventTitle,
            onNavigateBack = { navController.popBackStack() },
            onGoToCheckCode = { code ->
                navController.navigate(GuestCheckCodeDestination.createRoute(code)) {
                    popUpTo(ModeSelectDestination.route)
                }
            }
        )
    }

    composable(
        route = GuestCheckCodeDestination.routePattern,
        arguments = listOf(
            navArgument(GuestCheckCodeDestination.codeArg) {
                type = NavType.StringType
                nullable = true
                defaultValue = null
            }
        )
    ) { backStackEntry ->
        val initialCode = backStackEntry.arguments?.getString(GuestCheckCodeDestination.codeArg)
        GuestCheckCodeScreen(
            initialCode = initialCode,
            onNavigateBack = { navController.popBackStack() },
            onOpenGreeting = { code ->
                navController.navigate("${GuestGreetingDestination.route}/${Uri.encode(code)}")
            }
        )
    }

    composable(
        route = GuestGreetingDestination.routeWithArg,
        arguments = listOf(navArgument(GuestGreetingDestination.codeArg) { type = NavType.StringType })
    ) { backStackEntry ->
        val code = Uri.decode(
            backStackEntry.arguments?.getString(GuestGreetingDestination.codeArg).orEmpty()
        )
        GuestGreetingScreen(
            code = code,
            onNavigateBack = { navController.popBackStack() }
        )
    }
}
