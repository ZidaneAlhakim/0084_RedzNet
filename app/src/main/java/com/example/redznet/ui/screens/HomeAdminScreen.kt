package com.example.redznet.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.redznet.ui.components.AppTopBar
import com.example.redznet.viewmodel.AuthViewModel

@Composable
fun HomeAdminScreen(
    authViewModel: AuthViewModel,
    onNavigateStations: () -> Unit,
    onNavigatePakets: () -> Unit,
    onNavigateBookings: () -> Unit,
    onNavigateUsers: () -> Unit,
    onNavigateLocalFiles: () -> Unit,
    onLogout: () -> Unit
) {
    val authState by authViewModel.uiState.collectAsState()

    Scaffold(
        topBar = {
            AppTopBar(
                title = "Dashboard Admin Redz Net",
                actions = {
                    IconButton(onClick = {
                        authViewModel.logout()
                        onLogout()
                    }) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ExitToApp,
                            contentDescription = "Logout"
                        )
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.secondaryContainer
                )
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Operator: ${authState.userName.ifBlank { "Administrator" }}",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Peran: ADMIN | Akses penuh CRUDS entitas & verifikasi pembayaran on-site.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                }
            }

            Button(
                onClick = onNavigateBookings,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Kelola & Verifikasi Transaksi Booking")
            }

            Button(
                onClick = onNavigateStations,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Kelola Unit Station PC (CRUDS)")
            }

            Button(
                onClick = onNavigatePakets,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Kelola Paket Layanan (CRUDS)")
            }

            Button(
                onClick = onNavigateUsers,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Kelola Akun & Pengguna (CRUDS)")
            }

            OutlinedButton(
                onClick = onNavigateLocalFiles,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Kelola File Lokal & Bukti Struk")
            }
        }
    }
}