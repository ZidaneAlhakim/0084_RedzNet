package com.example.redznet.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.redznet.model.Station
import com.example.redznet.ui.components.AppTopBar
import com.example.redznet.ui.components.ConfirmDeleteDialog
import com.example.redznet.ui.components.EmptyStateView
import com.example.redznet.ui.components.ErrorBanner
import com.example.redznet.ui.components.LoadingBox
import com.example.redznet.ui.components.SearchInputField
import com.example.redznet.utils.Constants
import com.example.redznet.viewmodel.StationViewModel
import java.util.Locale

@Composable
fun StationsScreen(
    stationViewModel: StationViewModel,
    onNavigateBack: () -> Unit
) {
    val uiState by stationViewModel.uiState.collectAsState()
    var showFormDialog by remember { mutableStateOf(false) }
    var editingStation by remember { mutableStateOf<Station?>(null) }
    var stationToDelete by remember { mutableStateOf<Station?>(null) }

    LaunchedEffect(Unit) {
        stationViewModel.loadStations()
    }

    Scaffold(
        topBar = {
            AppTopBar(
                title = if (uiState.isAdmin) "Kelola Station PC" else "Katalog Station PC",
                canNavigateBack = true,
                onNavigateBack = onNavigateBack
            )
        },
        floatingActionButton = {
            if (uiState.isAdmin) {
                FloatingActionButton(
                    onClick = {
                        editingStation = null
                        showFormDialog = true
                    }
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Tambah Station")
                }
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 16.dp)
        ) {
            Spacer(modifier = Modifier.height(8.dp))

            SearchInputField(
                query = uiState.searchQuery,
                onQueryChange = { stationViewModel.loadStations(query = it) },
                placeholderText = "Cari nomor PC (contoh: PC-01)...",
                onSearch = { stationViewModel.loadStations() }
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Filter Status
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val filters = listOf(
                    "" to "Semua",
                    Constants.STATUS_AVAILABLE to "Available",
                    Constants.STATUS_OCCUPIED to "Occupied",
                    Constants.STATUS_MAINTENANCE to "Maintenance"
                )
                filters.forEach { (value, label) ->
                    FilterChip(
                        selected = uiState.statusFilter == value,
                        onClick = { stationViewModel.loadStations(status = value) },
                        label = { Text(label, style = MaterialTheme.typography.labelSmall) }
                    )
                }
            }

            uiState.errorMessage?.let {
                ErrorBanner(message = it, onRetry = { stationViewModel.loadStations() })
            }

            uiState.successMessage?.let { msg ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer
                    )
                ) {
                    Text(
                        text = msg,
                        modifier = Modifier.padding(12.dp),
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            when {
                uiState.isLoading -> LoadingBox(message = "Memuat daftar station...")
                uiState.stations.isEmpty() -> EmptyStateView(
                    title = "Belum Ada Unit PC",
                    message = "Data station tidak ditemukan untuk filter pencarian ini."
                )
                else -> {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        items(uiState.stations, key = { it.id }) { station ->
                            StationItemCard(
                                station = station,
                                isAdmin = uiState.isAdmin,
                                onEdit = {
                                    editingStation = station
                                    showFormDialog = true
                                },
                                onDelete = { stationToDelete = station }
                            )
                        }
                        item { Spacer(modifier = Modifier.height(72.dp)) }
                    }
                }
            }
        }
    }

    if (showFormDialog) {
        StationFormDialog(
            initialStation = editingStation,
            onDismiss = { showFormDialog = false },
            onSave = { nomorPc, kategori, tarifStr, status, spesifikasi ->
                if (editingStation == null) {
                    stationViewModel.createStation(nomorPc, kategori, tarifStr, status, spesifikasi)
                } else {
                    stationViewModel.updateStation(
                        id = editingStation!!.id,
                        nomorPc = nomorPc,
                        kategori = kategori,
                        tarifStr = tarifStr,
                        status = status,
                        spesifikasi = spesifikasi
                    )
                }
                showFormDialog = false
            }
        )
    }

    ConfirmDeleteDialog(
        showDialog = stationToDelete != null,
        title = "Hapus Unit PC",
        message = "Yakin ingin menghapus '${stationToDelete?.nomorPc}'?",
        onConfirm = {
            stationToDelete?.let { stationViewModel.deleteStation(it.id) }
        },
        onDismiss = { stationToDelete = null }
    )
}

@Composable
private fun StationItemCard(
    station: Station,
    isAdmin: Boolean,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "${station.nomorPc} — ${station.kategori}",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "Rp ${String.format(Locale.US, "%,.0f", station.tarifPerHour)} / jam",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "Status: ${station.status.uppercase()}",
                    style = MaterialTheme.typography.labelMedium
                )
                if (station.spesifikasi.isNotBlank()) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = station.spesifikasi,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            if (isAdmin) {
                Row {
                    IconButton(onClick = onEdit) {
                        Icon(Icons.Default.Edit, contentDescription = "Edit Station")
                    }
                    IconButton(onClick = onDelete) {
                        Icon(
                            Icons.Default.Delete,
                            contentDescription = "Hapus Station",
                            tint = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun StationFormDialog(
    initialStation: Station?,
    onDismiss: () -> Unit,
    onSave: (nomorPc: String, kategori: String, tarifStr: String, status: String, spesifikasi: String) -> Unit
) {
    var nomorPc by remember { mutableStateOf(initialStation?.nomorPc.orEmpty()) }
    var kategori by remember { mutableStateOf(initialStation?.kategori.orEmpty()) }
    var tarifStr by remember {
        mutableStateOf(
            if (initialStation != null && initialStation.tarifPerHour > 0)
                initialStation.tarifPerHour.toInt().toString()
            else ""
        )
    }
    var status by remember { mutableStateOf(initialStation?.status ?: Constants.STATUS_AVAILABLE) }
    var spesifikasi by remember { mutableStateOf(initialStation?.spesifikasi.orEmpty()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initialStation == null) "Tambah Station PC" else "Edit Station PC") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = nomorPc,
                    onValueChange = { nomorPc = it },
                    label = { Text("Nomor PC (mis. PC-01)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = kategori,
                    onValueChange = { kategori = it },
                    label = { Text("Kategori (Reguler / VIP / Streaming)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = tarifStr,
                    onValueChange = { tarifStr = it },
                    label = { Text("Tarif per Jam (Rp)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = status,
                    onValueChange = { status = it },
                    label = { Text("Status (available / occupied / maintenance)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = spesifikasi,
                    onValueChange = { spesifikasi = it },
                    label = { Text("Spesifikasi Hardware") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(onClick = { onSave(nomorPc, kategori, tarifStr, status, spesifikasi) }) {
                Text("Simpan")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Batal")
            }
        }
    )
}