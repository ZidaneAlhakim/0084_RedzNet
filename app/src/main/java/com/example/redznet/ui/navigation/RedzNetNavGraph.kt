package com.example.redznet.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.redznet.ui.screens.BookingsScreen
import com.example.redznet.ui.screens.HomeAdminScreen
import com.example.redznet.ui.screens.HomeUserScreen
import com.example.redznet.ui.screens.LocalFilesScreen
import com.example.redznet.ui.screens.LoginScreen
import com.example.redznet.ui.screens.PaketsScreen
import com.example.redznet.ui.screens.ProfileScreen
import com.example.redznet.ui.screens.RegisterScreen
import com.example.redznet.ui.screens.StationsScreen
import com.example.redznet.ui.screens.UsersScreen
import com.example.redznet.utils.Constants
import com.example.redznet.viewmodel.AuthViewModel
import com.example.redznet.viewmodel.BookingViewModel
import com.example.redznet.viewmodel.LocalFileViewModel
import com.example.redznet.viewmodel.PaketViewModel
import com.example.redznet.viewmodel.RedzNetViewModelFactory
import com.example.redznet.viewmodel.StationViewModel
import com.example.redznet.viewmodel.UserViewModel

@Composable
fun RedzNetNavGraph(
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController(),
    startDestination: String = ScreenRoute.Login.route
) {
    val context = LocalContext.current
    val factory = remember(context) {
        RedzNetViewModelFactory(
            context = context,
            onUnauthorized = {
                navController.navigate(ScreenRoute.Login.route) {
                    popUpTo(0) { inclusive = true }
                }
            }
        )
    }

    val authViewModel: AuthViewModel = viewModel(factory = factory)
    val userViewModel: UserViewModel = viewModel(factory = factory)
    val stationViewModel: StationViewModel = viewModel(factory = factory)
    val paketViewModel: PaketViewModel = viewModel(factory = factory)
    val bookingViewModel: BookingViewModel = viewModel(factory = factory)
    val localFileViewModel: LocalFileViewModel = viewModel(factory = factory)

    val navigateToLogin: () -> Unit = {
        navController.navigate(ScreenRoute.Login.route) {
            popUpTo(0) { inclusive = true }
        }
    }

    val navigateHomeByRole: (String) -> Unit = { role ->
        val target = if (role.equals(Constants.ROLE_ADMIN, ignoreCase = true)) {
            ScreenRoute.HomeAdmin.route
        } else {
            ScreenRoute.HomeUser.route
        }
        navController.navigate(target) {
            popUpTo(0) { inclusive = true }
        }
    }

    NavHost(
        navController = navController,
        startDestination = startDestination,
        modifier = modifier
    ) {
        composable(ScreenRoute.Login.route) {
            LoginScreen(
                authViewModel = authViewModel,
                onLoginSuccess = navigateHomeByRole,
                onNavigateToRegister = { navController.navigate(ScreenRoute.Register.route) }
            )
        }
        composable(ScreenRoute.Register.route) {
            RegisterScreen(
                authViewModel = authViewModel,
                onNavigateBack = { navController.popBackStack() },
                onAutoLoginSuccess = navigateHomeByRole
            )
        }
        composable(ScreenRoute.HomeUser.route) {
            HomeUserScreen(
                authViewModel = authViewModel,
                onNavigateStations = { navController.navigate(ScreenRoute.Stations.route) },
                onNavigatePakets = { navController.navigate(ScreenRoute.Pakets.route) },
                onNavigateBookings = { navController.navigate(ScreenRoute.Bookings.route) },
                onNavigateLocalFiles = { navController.navigate(ScreenRoute.LocalFiles.route) },
                onNavigateProfile = { navController.navigate(ScreenRoute.Profile.route) },
                onLogout = navigateToLogin
            )
        }
        composable(ScreenRoute.HomeAdmin.route) {
            HomeAdminScreen(
                authViewModel = authViewModel,
                onNavigateStations = { navController.navigate(ScreenRoute.Stations.route) },
                onNavigatePakets = { navController.navigate(ScreenRoute.Pakets.route) },
                onNavigateBookings = { navController.navigate(ScreenRoute.Bookings.route) },
                onNavigateUsers = { navController.navigate(ScreenRoute.Users.route) },
                onNavigateLocalFiles = { navController.navigate(ScreenRoute.LocalFiles.route) },
                onLogout = navigateToLogin
            )
        }
        composable(ScreenRoute.Users.route) {
            UsersScreen(
                userViewModel = userViewModel,
                onNavigateBack = { navController.popBackStack() }
            )
        }
        composable(ScreenRoute.Stations.route) {
            StationsScreen(
                stationViewModel = stationViewModel,
                onNavigateBack = { navController.popBackStack() }
            )
        }
        composable(ScreenRoute.Pakets.route) {
            PaketsScreen(
                paketViewModel = paketViewModel,
                onNavigateBack = { navController.popBackStack() }
            )
        }
        composable(ScreenRoute.Bookings.route) {
            BookingsScreen(
                bookingViewModel = bookingViewModel,
                onNavigateBack = { navController.popBackStack() }
            )
        }
        composable(ScreenRoute.Profile.route) {
            ProfileScreen(
                userViewModel = userViewModel,
                authViewModel = authViewModel,
                onNavigateBack = { navController.popBackStack() },
                onLogout = navigateToLogin
            )
        }
        composable(ScreenRoute.LocalFiles.route) {
            LocalFilesScreen(
                localFileViewModel = localFileViewModel,
                onNavigateBack = { navController.popBackStack() }
            )
        }
    }
}