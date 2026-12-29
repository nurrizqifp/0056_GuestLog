package com.rizqi.guestlog.uicontroller

import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.rizqi.guestlog.R
import com.rizqi.guestlog.repositori.GuestLogApplication
import com.rizqi.guestlog.ui.theme.BgLavenderWhite
import com.rizqi.guestlog.ui.theme.BorderSoft
import com.rizqi.guestlog.ui.theme.InkMuted
import com.rizqi.guestlog.ui.theme.LavenderSoft
import com.rizqi.guestlog.ui.theme.SurfaceWhite
import com.rizqi.guestlog.ui.theme.VioletPrimary
import com.rizqi.guestlog.uicontroller.route.CategoryListDestination
import com.rizqi.guestlog.uicontroller.route.EventDetailDestination
import com.rizqi.guestlog.uicontroller.route.EventFormDestination
import com.rizqi.guestlog.uicontroller.route.EventListDestination
import com.rizqi.guestlog.uicontroller.route.GuestCheckCodeDestination
import com.rizqi.guestlog.uicontroller.route.GuestEventListDestination
import com.rizqi.guestlog.uicontroller.route.GuestGreetingDestination
import com.rizqi.guestlog.uicontroller.route.GuestSubmitDestination
import com.rizqi.guestlog.uicontroller.route.GuideDestination
import com.rizqi.guestlog.uicontroller.route.LocalFilesDestination
import com.rizqi.guestlog.uicontroller.route.LoginDestination
import com.rizqi.guestlog.uicontroller.route.MempelaiAttendanceDestination
import com.rizqi.guestlog.uicontroller.route.MempelaiGreetingDestination
import com.rizqi.guestlog.uicontroller.route.MempelaiHomeDestination
import com.rizqi.guestlog.uicontroller.route.ModeSelectDestination
import com.rizqi.guestlog.uicontroller.route.PanitiaHomeDestination
import com.rizqi.guestlog.uicontroller.route.RegisterDestination
import com.rizqi.guestlog.uicontroller.route.SplashDestination
import com.rizqi.guestlog.uicontroller.route.UserListDestination
import com.rizqi.guestlog.uicontroller.route.VerificationDetailDestination
import com.rizqi.guestlog.uicontroller.route.VerificationListDestination
import com.rizqi.guestlog.view.CategoryScreen
import com.rizqi.guestlog.view.EventDetailScreen
import com.rizqi.guestlog.view.EventFormScreen
import com.rizqi.guestlog.view.EventListScreen
import com.rizqi.guestlog.view.GuestCheckCodeScreen
import com.rizqi.guestlog.view.GuestEventListScreen
import com.rizqi.guestlog.view.GuestGreetingScreen
import com.rizqi.guestlog.view.GuestSubmitScreen
import com.rizqi.guestlog.view.GuideScreen
import com.rizqi.guestlog.view.LocalFilesScreen
import com.rizqi.guestlog.view.LoginScreen
import com.rizqi.guestlog.view.MempelaiAttendanceScreen
import com.rizqi.guestlog.view.MempelaiGreetingScreen
import com.rizqi.guestlog.view.MempelaiHomeScreen
import com.rizqi.guestlog.view.ModeSelectScreen
import com.rizqi.guestlog.view.PanitiaHomeScreen
import com.rizqi.guestlog.view.RegisterScreen
import com.rizqi.guestlog.view.SplashScreen
import com.rizqi.guestlog.view.UserScreen
import com.rizqi.guestlog.view.VerificationDetailScreen
import com.rizqi.guestlog.view.VerificationListScreen

private data class BottomNavTab(
    val matchRoute: String,
    val navigateRoute: String,
    val label: String,
    val iconRes: Int
)

@Composable
fun GuestLogApp(
    navController: NavHostController = rememberNavController(),
    modifier: Modifier = Modifier
) {
    val app = LocalContext.current.applicationContext as GuestLogApplication
    val snackbarHostState = remember { SnackbarHostState() }
    val sessionExpiredMsg = stringResource(R.string.session_expired_message)

    LaunchedEffect(Unit) {
        app.container.authRepository.sessionExpiredEvent.collect {
            navController.navigate(LoginDestination.createRoute("MEMPELAI")) {
                popUpTo(0) { inclusive = true }
            }
            snackbarHostState.showSnackbar(sessionExpiredMsg)
        }
    }

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val panitiaTabs = listOf(
        BottomNavTab(PanitiaHomeDestination.route, PanitiaHomeDestination.route, "Beranda", R.drawable.ic_house),
        BottomNavTab(EventListDestination.route, EventListDestination.route, "Acara", R.drawable.ic_calendar_days),
        BottomNavTab(VerificationListDestination.routePattern, VerificationListDestination.createRoute(0), "Verifikasi", R.drawable.ic_clipboard_check),
        BottomNavTab(CategoryListDestination.route, CategoryListDestination.route, "Kategori", R.drawable.ic_tags),
        BottomNavTab(UserListDestination.route, UserListDestination.route, "Akun", R.drawable.ic_users_round)
    )

    val mempelaiTabs = listOf(
        BottomNavTab(MempelaiHomeDestination.route, MempelaiHomeDestination.route, "Acara", R.drawable.ic_calendar_heart),
        BottomNavTab(MempelaiAttendanceDestination.routePattern, MempelaiAttendanceDestination.createRoute(0), "Tamu", R.drawable.ic_users_round),
        BottomNavTab(MempelaiGreetingDestination.routePattern, MempelaiGreetingDestination.createRoute(0), "Ucapan", R.drawable.ic_message_circle_heart),
        BottomNavTab(LocalFilesDestination.route, LocalFilesDestination.route, "Berkas", R.drawable.ic_folder_down)
    )

    val activeTabs = when (currentRoute) {
        in panitiaTabs.map { it.matchRoute } -> panitiaTabs
        in mempelaiTabs.map { it.matchRoute } -> mempelaiTabs
        else -> emptyList()
    }

    Scaffold(
        containerColor = BgLavenderWhite,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        bottomBar = {
            if (activeTabs.isNotEmpty()) {
                PrototypeBottomBar(
                    tabs = activeTabs,
                    currentRoute = currentRoute,
                    onSelect = { tab ->
                        navController.navigate(tab.navigateRoute) {
                            popUpTo(navController.graph.findStartDestination().id) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                )
            }
        },
        modifier = modifier
    ) { innerPadding ->
        HostNavigation(
            navController = navController,
            modifier = Modifier.padding(bottom = innerPadding.calculateBottomPadding())
        )
    }
}

@Composable
private fun PrototypeBottomBar(
    tabs: List<BottomNavTab>,
    currentRoute: String?,
    onSelect: (BottomNavTab) -> Unit
) {
    Surface(color = SurfaceWhite) {
        Column(modifier = Modifier.navigationBarsPadding()) {
            HorizontalDivider(color = BorderSoft)
            Row(
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 6.dp, vertical = 10.dp)
            ) {
                tabs.forEach { tab ->
                    val selected = currentRoute == tab.matchRoute
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .weight(1f)
                            .clickable(
                                indication = null,
                                interactionSource = remember { MutableInteractionSource() }
                            ) { onSelect(tab) }
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(width = 56.dp, height = 38.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(if (selected) LavenderSoft else Color.Transparent)
                        ) {
                            Icon(
                                painter = painterResource(tab.iconRes),
                                contentDescription = tab.label,
                                tint = if (selected) VioletPrimary else InkMuted,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = tab.label,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            color = if (selected) VioletPrimary else InkMuted,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun HostNavigation(
    navController: NavHostController,
    modifier: Modifier = Modifier
) {
    NavHost(
        navController = navController,
        startDestination = SplashDestination.route,
        modifier = modifier
    ) {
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

        // Panitia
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
                onLoggedOut = {
                    navController.navigate(ModeSelectDestination.route) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }

        composable(EventListDestination.route) {
            EventListScreen(
                onCreateEvent = { navController.navigate("${EventFormDestination.route}/0") },
                onOpenEventDetail = { eventId ->
                    navController.navigate("${EventDetailDestination.route}/$eventId")
                },
                onHelpClick = { navController.navigate(GuideDestination.createRoute("PANITIA")) },
                onLoggedOut = {
                    navController.navigate(ModeSelectDestination.route) {
                        popUpTo(0) { inclusive = true }
                    }
                }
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
                onLoggedOut = {
                    navController.navigate(ModeSelectDestination.route) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }

        composable(UserListDestination.route) {
            UserScreen(
                onHelpClick = { navController.navigate(GuideDestination.createRoute("PANITIA")) },
                onLoggedOut = {
                    navController.navigate(ModeSelectDestination.route) {
                        popUpTo(0) { inclusive = true }
                    }
                }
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
                onLoggedOut = {
                    navController.navigate(ModeSelectDestination.route) {
                        popUpTo(0) { inclusive = true }
                    }
                }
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

        // Mempelai
        composable(MempelaiHomeDestination.route) {
            MempelaiHomeScreen(
                onOpenAttendances = { eventId ->
                    navController.navigate(MempelaiAttendanceDestination.createRoute(eventId))
                },
                onOpenGreetings = { eventId ->
                    navController.navigate(MempelaiGreetingDestination.createRoute(eventId))
                },
                onHelpClick = { navController.navigate(GuideDestination.createRoute("MEMPELAI")) },
                onLoggedOut = {
                    navController.navigate(ModeSelectDestination.route) {
                        popUpTo(0) { inclusive = true }
                    }
                }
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
                onLoggedOut = {
                    navController.navigate(ModeSelectDestination.route) {
                        popUpTo(0) { inclusive = true }
                    }
                }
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
                onLoggedOut = {
                    navController.navigate(ModeSelectDestination.route) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }

        composable(LocalFilesDestination.route) {
            LocalFilesScreen(
                onHelpClick = { navController.navigate(GuideDestination.createRoute("MEMPELAI")) },
                onLoggedOut = {
                    navController.navigate(ModeSelectDestination.route) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }

        // Tamu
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
}
