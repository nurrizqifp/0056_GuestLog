package com.rizqi.guestlog.uicontroller

import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.rizqi.guestlog.uicontroller.route.CategoryListDestination
import com.rizqi.guestlog.uicontroller.route.EventDetailDestination
import com.rizqi.guestlog.uicontroller.route.EventFormDestination
import com.rizqi.guestlog.uicontroller.route.EventListDestination
import com.rizqi.guestlog.uicontroller.route.GuideDestination
import com.rizqi.guestlog.uicontroller.route.PanitiaHomeDestination
import com.rizqi.guestlog.uicontroller.route.UserListDestination
import com.rizqi.guestlog.uicontroller.route.VerificationDetailDestination
import com.rizqi.guestlog.uicontroller.route.VerificationListDestination
import com.rizqi.guestlog.view.CategoryScreen
import com.rizqi.guestlog.view.EventDetailScreen
import com.rizqi.guestlog.view.EventFormScreen
import com.rizqi.guestlog.view.EventListScreen
import com.rizqi.guestlog.view.PanitiaHomeScreen
import com.rizqi.guestlog.view.UserScreen
import com.rizqi.guestlog.view.VerificationDetailScreen
import com.rizqi.guestlog.view.VerificationListScreen

internal fun NavGraphBuilder.panitiaNavGraph(
    navController: NavHostController,
    onLogoutClick: () -> Unit
) {
    composable(PanitiaHomeDestination.route) {
        PanitiaHomeScreen(
            onOpenVerification = { eventId ->
                navController.navigate(VerificationListDestination.createRoute(eventId))
            },
            onOpenEvents = { navController.navigate(EventListDestination.route) },
            onOpenCategories = { navController.navigate(CategoryListDestination.route) },
            onOpenUsers = { navController.navigate(UserListDestination.route) },
            onOpenEventDetail = { eventId ->
                navController.navigate("${EventDetailDestination.route}/$eventId")
            },
            onHelpClick = { navController.navigate(GuideDestination.createRoute("PANITIA")) },
            onLogoutClick = onLogoutClick
        )
    }

    composable(EventListDestination.route) {
        EventListScreen(
            onCreateEvent = { navController.navigate("${EventFormDestination.route}/0") },
            onOpenEventDetail = { eventId ->
                navController.navigate("${EventDetailDestination.route}/$eventId")
            },
            onHelpClick = { navController.navigate(GuideDestination.createRoute("PANITIA")) },
            onLogoutClick = onLogoutClick
        )
    }

    composable(
        route = EventDetailDestination.routeWithArg,
        arguments = listOf(navArgument(EventDetailDestination.eventIdArg) { type = NavType.IntType })
    ) { backStackEntry ->
        val eventId = backStackEntry.arguments?.getInt(EventDetailDestination.eventIdArg) ?: 0
        EventDetailScreen(
            eventId = eventId,
            onNavigateBack = { navController.popBackStack() },
            onEditEvent = { id -> navController.navigate("${EventFormDestination.route}/$id") },
            onOpenVerification = { id ->
                navController.navigate(VerificationListDestination.createRoute(id))
            }
        )
    }

    composable(
        route = EventFormDestination.routeWithArg,
        arguments = listOf(navArgument(EventFormDestination.eventIdArg) { type = NavType.IntType })
    ) { backStackEntry ->
        val rawId = backStackEntry.arguments?.getInt(EventFormDestination.eventIdArg) ?: 0
        EventFormScreen(
            eventId = if (rawId > 0) rawId else null,
            onNavigateBack = { navController.popBackStack() }
        )
    }

    composable(CategoryListDestination.route) {
        CategoryScreen(
            onHelpClick = { navController.navigate(GuideDestination.createRoute("PANITIA")) },
            onLogoutClick = onLogoutClick
        )
    }

    composable(UserListDestination.route) {
        UserScreen(
            onHelpClick = { navController.navigate(GuideDestination.createRoute("PANITIA")) },
            onLogoutClick = onLogoutClick
        )
    }

    composable(
        route = VerificationListDestination.routePattern,
        arguments = listOf(
            navArgument(VerificationListDestination.eventIdArg) {
                type = NavType.IntType
                defaultValue = 0
            }
        )
    ) { backStackEntry ->
        val eventId = backStackEntry.arguments?.getInt(VerificationListDestination.eventIdArg) ?: 0
        VerificationListScreen(
            eventId = if (eventId > 0) eventId else null,
            onOpenDetail = { attendanceId ->
                navController.navigate("${VerificationDetailDestination.route}/$attendanceId")
            },
            onHelpClick = { navController.navigate(GuideDestination.createRoute("PANITIA")) },
            onLogoutClick = onLogoutClick
        )
    }

    composable(
        route = VerificationDetailDestination.routeWithArg,
        arguments = listOf(navArgument(VerificationDetailDestination.attendanceIdArg) { type = NavType.IntType })
    ) { backStackEntry ->
        val attendanceId =
            backStackEntry.arguments?.getInt(VerificationDetailDestination.attendanceIdArg) ?: 0
        VerificationDetailScreen(
            attendanceId = attendanceId,
            onNavigateBack = { navController.popBackStack() }
        )
    }
}
