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
import com.example.redznet.model.Paket
import com.example.redznet.ui.components.AppTopBar
import com.example.redznet.ui.components.ConfirmDeleteDialog
import com.example.redznet.ui.components.EmptyStateView
import com.example.redznet.ui.components.ErrorBanner
import com.example.redznet.ui.components.LoadingBox
import com.example.redznet.ui.components.SearchInputField
import com.example.redznet.viewmodel.PaketViewModel
import java.util.Locale

@Composable
fun PaketsScreen(
    paketViewModel: PaketViewModel,
    onNavigateBack: () -> Unit
) {
    val uiState by paketViewModel.uiState.collectAsState()
    var showFormDialog by remember { mutableStateOf(false) }
    var editingPaket by remember { mutableStateOf<Paket?>(null) }
    var paketToDelete by remember { mutableStateOf<Paket?>(null) }

    LaunchedEffect(Unit) {
        paketViewModel.loadPakets()
    }

    Scaffold(
        topBar = {
            AppTopBar(
                title = if (uiState.isAdmin) "Kelola Paket Layanan" else "Daftar Paket Layanan",
                canNavigateBack = true,
                onNavigateBack = onNavigateBack
            )
        },
        floatingActionButton = {
            if (uiState.isAdmin) {
                FloatingActionButton(
                    onClick = {
                        editingPaket = null
                        showFormDialog = true
                    }
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Tambah Paket")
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
                onQueryChange = { paketViewModel.loadPakets(query = it) },
                placeholderText = "Cari nama paket...",
                onSearch = { paketViewModel.loadPakets() }
            )

            uiState.errorMessage?.let {
                ErrorBanner(message = it, onRetry = { paketViewModel.loadPakets() })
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
                uiState.isLoading -> LoadingBox(message = "Memuat daftar paket...")
                uiState.pakets.isEmpty() -> EmptyStateView(
                    title = "Belum Ada Paket",
                    message = "Tidak ada paket layanan yang cocok dengan pencarian."
                )
                else -> {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        items(uiState.pakets, key = { it.id }) { paket ->
                            PaketItemCard(
                                paket = paket,
                                isAdmin = uiState.isAdmin,
                                onEdit = {
                                    editingPaket = paket
                                    showFormDialog = true
                                },
                                onDelete = { paketToDelete = paket }
                            )
                        }
                        item { Spacer(modifier = Modifier.height(72.dp)) }
                    }
                }
            }
        }
    }

    if (showFormDialog) {
        PaketFormDialog(
            initialPaket = editingPaket,
            onDismiss = { showFormDialog = false },
            onSave = { namaPaket, durasiStr, hargaStr, deskripsi ->
                if (editingPaket == null) {
                    paketViewModel.createPaket(namaPaket, durasiStr, hargaStr, deskripsi)
                } else {
                    paketViewModel.updatePaket(
                        id = editingPaket!!.id,
                        namaPaket = namaPaket,
                        durasiStr = durasiStr,
                        hargaStr = hargaStr,
                        deskripsi = deskripsi
                    )
                }
                showFormDialog = false
            }
        )
    }

    ConfirmDeleteDialog(
        showDialog = paketToDelete != null,
        title = "Hapus Paket",
        message = "Yakin ingin menghapus paket '${paketToDelete?.namaPaket}'?",
        onConfirm = {
            paketToDelete?.let { paketViewModel.deletePaket(it.id) }
        },
        onDismiss = { paketToDelete = null }
    )
}

@Composable
private fun PaketItemCard(
    paket: Paket,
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
                    text = paket.namaPaket,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "${paket.durasiJam} Jam — Rp ${String.format(Locale.US, "%,.0f", paket.harga)}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                if (paket.deskripsi.isNotBlank()) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = paket.deskripsi,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            if (isAdmin) {
                Row {
                    IconButton(onClick = onEdit) {
                        Icon(Icons.Default.Edit, contentDescription = "Edit Paket")
                    }
                    IconButton(onClick = onDelete) {
                        Icon(
                            Icons.Default.Delete,
                            contentDescription = "Hapus Paket",
                            tint = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PaketFormDialog(
    initialPaket: Paket?,
    onDismiss: () -> Unit,
    onSave: (namaPaket: String, durasiStr: String, hargaStr: String, deskripsi: String) -> Unit
) {
    var namaPaket by remember { mutableStateOf(initialPaket?.namaPaket.orEmpty()) }
    var durasiStr by remember {
        mutableStateOf(
            if (initialPaket != null && initialPaket.durasiJam > 0) initialPaket.durasiJam.toString() else ""
        )
    }
    var hargaStr by remember {
        mutableStateOf(
            if (initialPaket != null && initialPaket.harga > 0) initialPaket.harga.toInt().toString() else ""
        )
    }
    var deskripsi by remember { mutableStateOf(initialPaket?.deskripsi.orEmpty()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initialPaket == null) "Tambah Paket" else "Edit Paket") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = namaPaket,
                    onValueChange = { namaPaket = it },
                    label = { Text("Nama Paket (mis. Paket Hemat 3 Jam)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = durasiStr,
                    onValueChange = { durasiStr = it },
                    label = { Text("Durasi (Jam)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = hargaStr,
                    onValueChange = { hargaStr = it },
                    label = { Text("Harga (Rp)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = deskripsi,
                    onValueChange = { deskripsi = it },
                    label = { Text("Deskripsi Paket") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(onClick = { onSave(namaPaket, durasiStr, hargaStr, deskripsi) }) {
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