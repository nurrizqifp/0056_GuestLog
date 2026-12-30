package com.rizqi.guestlog.uicontroller

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.rizqi.guestlog.R
import com.rizqi.guestlog.repositori.GuestLogApplication
import com.rizqi.guestlog.ui.theme.BgLavenderWhite
import com.rizqi.guestlog.uicontroller.route.CategoryListDestination
import com.rizqi.guestlog.uicontroller.route.EventListDestination
import com.rizqi.guestlog.uicontroller.route.LocalFilesDestination
import com.rizqi.guestlog.uicontroller.route.LoginDestination
import com.rizqi.guestlog.uicontroller.route.MempelaiAttendanceDestination
import com.rizqi.guestlog.uicontroller.route.MempelaiGreetingDestination
import com.rizqi.guestlog.uicontroller.route.MempelaiHomeDestination
import com.rizqi.guestlog.uicontroller.route.ModeSelectDestination
import com.rizqi.guestlog.uicontroller.route.PanitiaHomeDestination
import com.rizqi.guestlog.uicontroller.route.SplashDestination
import com.rizqi.guestlog.uicontroller.route.UserListDestination
import com.rizqi.guestlog.uicontroller.route.VerificationListDestination
import com.rizqi.guestlog.view.LogoutConfirmDialog
import com.rizqi.guestlog.viewmodel.AuthViewModel
import com.rizqi.guestlog.viewmodel.GuestLogViewModelProvider

@Composable
fun GuestLogApp(
    navController: NavHostController = rememberNavController(),
    modifier: Modifier = Modifier,
    authViewModel: AuthViewModel = viewModel(factory = GuestLogViewModelProvider.Factory)
) {
    val app = LocalContext.current.applicationContext as GuestLogApplication
    val snackbarHostState = remember { SnackbarHostState() }
    val sessionExpiredMsg = stringResource(R.string.session_expired_message)
    var showLogoutDialog by remember { mutableStateOf(false) }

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
            onLogoutClick = { showLogoutDialog = true },
            modifier = Modifier.padding(bottom = innerPadding.calculateBottomPadding())
        )
    }

    if (showLogoutDialog) {
        LogoutConfirmDialog(
            onConfirm = {
                showLogoutDialog = false
                authViewModel.logout {
                    navController.navigate(ModeSelectDestination.route) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            },
            onDismiss = { showLogoutDialog = false }
        )
    }
}

@Composable
private fun HostNavigation(
    navController: NavHostController,
    onLogoutClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    NavHost(
        navController = navController,
        startDestination = SplashDestination.route,
        modifier = modifier
    ) {
        authNavGraph(navController)
        panitiaNavGraph(navController, onLogoutClick)
        mempelaiNavGraph(navController, onLogoutClick)
        guestNavGraph(navController)
    }
}
