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
fun HomeUserScreen(
    authViewModel: AuthViewModel,
    onNavigateStations: () -> Unit,
    onNavigatePakets: () -> Unit,
    onNavigateBookings: () -> Unit,
    onNavigateLocalFiles: () -> Unit,
    onNavigateProfile: () -> Unit,
    onLogout: () -> Unit
) {
    val authState by authViewModel.uiState.collectAsState()

    Scaffold(
        topBar = {
            AppTopBar(
                title = "Beranda Redz Net",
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
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                )
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Halo, ${authState.userName.ifBlank { "Pelanggan iCafe" }}",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Peran: USER | Pembayaran dilakukan on-site di kasir iCafe.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }

            Button(
                onClick = onNavigateBookings,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Reservasi & Riwayat Booking Saya")
            }

            Button(
                onClick = onNavigateStations,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Katalog Unit Station PC")
            }

            Button(
                onClick = onNavigatePakets,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Daftar Paket Layanan & Tarif")
            }

            OutlinedButton(
                onClick = onNavigateLocalFiles,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("File Bukti Reservasi Lokal (Android Storage)")
            }

            OutlinedButton(
                onClick = onNavigateProfile,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Profil Saya")
            }
        }
    }
}