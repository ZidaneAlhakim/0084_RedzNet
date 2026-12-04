package com.example.redznet.ui.navigation

/**
 * Rute dasar navigasi aplikasi RedzNet.
 */
sealed class ScreenRoute(val route: String) {
    data object Login : ScreenRoute("login")
    data object Register : ScreenRoute("register")
    data object HomeUser : ScreenRoute("home_user")
    data object HomeAdmin : ScreenRoute("home_admin")
    data object Stations : ScreenRoute("stations")
    data object Pakets : ScreenRoute("pakets")
    data object Bookings : ScreenRoute("bookings")
    data object Profile : ScreenRoute("profile")
    data object LocalFiles : ScreenRoute("local_files")
}
