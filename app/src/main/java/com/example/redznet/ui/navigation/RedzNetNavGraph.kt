package com.example.redznet.ui.navigation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.redznet.ui.components.AppTopBar

@Composable
fun RedzNetNavGraph(
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController(),
    startDestination: String = ScreenRoute.Login.route
) {
    NavHost(
        navController = navController,
        startDestination = startDestination,
        modifier = modifier
    ) {
        composable(ScreenRoute.Login.route) {
            PlaceholderScreen(
                title = "Login",
                description = "Layar Masuk Pengguna / Admin",
                primaryButtonText = "Masuk sebagai User",
                onPrimaryClick = { navController.navigate(ScreenRoute.HomeUser.route) },
                secondaryButtonText = "Masuk sebagai Admin",
                onSecondaryClick = { navController.navigate(ScreenRoute.HomeAdmin.route) },
                tertiaryButtonText = "Daftar Akun Baru",
                onTertiaryClick = { navController.navigate(ScreenRoute.Register.route) }
            )
        }
        composable(ScreenRoute.Register.route) {
            PlaceholderScreen(
                title = "Register",
                description = "Layar Pendaftaran Akun",
                canNavigateBack = true,
                onBack = { navController.popBackStack() },
                primaryButtonText = "Sudah Punya Akun? Login",
                onPrimaryClick = { navController.popBackStack() }
            )
        }
        composable(ScreenRoute.HomeUser.route) {
            PlaceholderScreen(
                title = "Home User",
                description = "Dasbor Pengguna RedzNet",
                primaryButtonText = "Lihat Stasiun PC",
                onPrimaryClick = { navController.navigate(ScreenRoute.Stations.route) },
                secondaryButtonText = "Lihat Paket Gaming",
                onSecondaryClick = { navController.navigate(ScreenRoute.Pakets.route) },
                tertiaryButtonText = "Riwayat Booking",
                onTertiaryClick = { navController.navigate(ScreenRoute.Bookings.route) },
                extraButtonText = "Profil Saya",
                onExtraClick = { navController.navigate(ScreenRoute.Profile.route) }
            )
        }
        composable(ScreenRoute.HomeAdmin.route) {
            PlaceholderScreen(
                title = "Home Admin",
                description = "Dasbor Kelola Sistem Admin",
                primaryButtonText = "Kelola Stasiun PC",
                onPrimaryClick = { navController.navigate(ScreenRoute.Stations.route) },
                secondaryButtonText = "Kelola Paket Gaming",
                onSecondaryClick = { navController.navigate(ScreenRoute.Pakets.route) },
                tertiaryButtonText = "Kelola Booking",
                onTertiaryClick = { navController.navigate(ScreenRoute.Bookings.route) },
                extraButtonText = "File Lokal / Struk",
                onExtraClick = { navController.navigate(ScreenRoute.LocalFiles.route) }
            )
        }
        composable(ScreenRoute.Stations.route) {
            PlaceholderScreen(
                title = "Daftar Stasiun PC",
                description = "Halaman Manajemen / Reservasi Stasiun PC",
                canNavigateBack = true,
                onBack = { navController.popBackStack() }
            )
        }
        composable(ScreenRoute.Pakets.route) {
            PlaceholderScreen(
                title = "Paket Gaming",
                description = "Halaman Daftar Paket Billing & Durasi",
                canNavigateBack = true,
                onBack = { navController.popBackStack() }
            )
        }
        composable(ScreenRoute.Bookings.route) {
            PlaceholderScreen(
                title = "Booking & Reservasi",
                description = "Halaman Kelola & Riwayat Reservasi",
                canNavigateBack = true,
                onBack = { navController.popBackStack() }
            )
        }
        composable(ScreenRoute.Profile.route) {
            PlaceholderScreen(
                title = "Profil Pengguna",
                description = "Halaman Pengaturan Akun & Logout",
                canNavigateBack = true,
                onBack = { navController.popBackStack() },
                primaryButtonText = "Logout",
                onPrimaryClick = {
                    navController.navigate(ScreenRoute.Login.route) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }
        composable(ScreenRoute.LocalFiles.route) {
            PlaceholderScreen(
                title = "Penyimpanan Lokal File",
                description = "Halaman Manajemen Struk & Export File Lokal",
                canNavigateBack = true,
                onBack = { navController.popBackStack() }
            )
        }
    }
}

@Composable
private fun PlaceholderScreen(
    title: String,
    description: String,
    canNavigateBack: Boolean = false,
    onBack: () -> Unit = {},
    primaryButtonText: String? = null,
    onPrimaryClick: () -> Unit = {},
    secondaryButtonText: String? = null,
    onSecondaryClick: () -> Unit = {},
    tertiaryButtonText: String? = null,
    onTertiaryClick: () -> Unit = {},
    extraButtonText: String? = null,
    onExtraClick: () -> Unit = {}
) {
    Scaffold(
        topBar = {
            AppTopBar(
                title = title,
                canNavigateBack = canNavigateBack,
                onNavigateBack = onBack
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = description,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(24.dp))

            primaryButtonText?.let {
                Button(
                    onClick = onPrimaryClick,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(text = it)
                }
                Spacer(modifier = Modifier.height(8.dp))
            }

            secondaryButtonText?.let {
                Button(
                    onClick = onSecondaryClick,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(text = it)
                }
                Spacer(modifier = Modifier.height(8.dp))
            }

            tertiaryButtonText?.let {
                OutlinedButton(
                    onClick = onTertiaryClick,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(text = it)
                }
                Spacer(modifier = Modifier.height(8.dp))
            }

            extraButtonText?.let {
                OutlinedButton(
                    onClick = onExtraClick,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(text = it)
                }
            }
        }
    }
}
