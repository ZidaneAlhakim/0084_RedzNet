package com.example.redznet.ui.screens

import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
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
import androidx.compose.ui.unit.dp
import com.example.redznet.model.LocalReceiptFile
import com.example.redznet.ui.components.AppTopBar
import com.example.redznet.ui.components.ConfirmDeleteDialog
import com.example.redznet.ui.components.EmptyStateView
import com.example.redznet.ui.components.ErrorBanner
import com.example.redznet.ui.components.LoadingBox
import com.example.redznet.ui.components.SearchInputField
import com.example.redznet.utils.Constants
import com.example.redznet.viewmodel.LocalFileViewModel

@Composable
fun LocalFilesScreen(
    localFileViewModel: LocalFileViewModel,
    onNavigateBack: () -> Unit
) {
    val uiState by localFileViewModel.uiState.collectAsState()
    var showCreateDialog by remember { mutableStateOf(false) }
    var fileToDelete by remember { mutableStateOf<LocalReceiptFile?>(null) }

    LaunchedEffect(Unit) {
        localFileViewModel.loadFiles()
    }

    Scaffold(
        topBar = {
            AppTopBar(
                title = "File Lokal (redznet_files)",
                canNavigateBack = true,
                onNavigateBack = onNavigateBack
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { showCreateDialog = true }) {
                Icon(Icons.Default.Add, contentDescription = "Tambah File Lokal")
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
                onQueryChange = { localFileViewModel.loadFiles(query = it) },
                placeholderText = "Cari nama file struk...",
                onSearch = { localFileViewModel.loadFiles() }
            )

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val dirs = listOf(
                    Constants.RECEIPT_STORAGE_DIR to "Receipts",
                    Constants.EXPORT_STORAGE_DIR to "Exports",
                    Constants.TEMP_STORAGE_DIR to "Temp"
                )
                dirs.forEach { (dirKey, label) ->
                    FilterChip(
                        selected = uiState.selectedDirectory == dirKey,
                        onClick = { localFileViewModel.loadFiles(directory = dirKey) },
                        label = { Text(label) }
                    )
                }
            }

            uiState.errorMessage?.let {
                ErrorBanner(message = it, onRetry = { localFileViewModel.loadFiles() })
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
                uiState.isLoading -> LoadingBox(message = "Membaca penyimpanan lokal...")
                uiState.files.isEmpty() -> EmptyStateView(
                    title = "Folder Kosong",
                    message = "Belum ada berkas bukti reservasi di direktori '${uiState.selectedDirectory}'."
                )
                else -> {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        items(uiState.files, key = { it.relativePath }) { file ->
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { localFileViewModel.openFileDetail(file.fileName) },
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
                                            text = file.fileName,
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = "${file.relativePath} • ${file.fileSize} bytes",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    IconButton(onClick = { fileToDelete = file }) {
                                        Icon(
                                            Icons.Default.Delete,
                                            contentDescription = "Hapus File",
                                            tint = MaterialTheme.colorScheme.error
                                        )
                                    }
                                }
                            }
                        }
                        item { Spacer(modifier = Modifier.height(72.dp)) }
                    }
                }
            }
        }
    }

    if (showCreateDialog) {
        LocalFileFormDialog(
            title = "Buat Berkas Bukti Lokal",
            initialName = "catatan_bukti.txt",
            initialContent = "",
            onDismiss = { showCreateDialog = false },
            onSave = { name, content ->
                localFileViewModel.createFile(name, content)
                showCreateDialog = false
            }
        )
    }

    uiState.selectedFile?.let { file ->
        LocalFileFormDialog(
            title = "Detail & Edit Berkas",
            initialName = file.fileName,
            initialContent = file.content,
            onDismiss = { localFileViewModel.dismissFileDetail() },
            onSave = { newName, newContent ->
                localFileViewModel.updateFile(
                    oldFileName = file.fileName,
                    newFileName = newName,
                    newContent = newContent
                )
            }
        )
    }

    ConfirmDeleteDialog(
        showDialog = fileToDelete != null,
        title = "Hapus Berkas Lokal",
        message = "Yakin ingin menghapus '${fileToDelete?.fileName}' dari perangkat?",
        onConfirm = {
            fileToDelete?.let { localFileViewModel.deleteFile(it.fileName) }
        },
        onDismiss = { fileToDelete = null }
    )
}

@Composable
private fun LocalFileFormDialog(
    title: String,
    initialName: String,
    initialContent: String,
    onDismiss: () -> Unit,
    onSave: (name: String, content: String) -> Unit
) {
    var fileName by remember { mutableStateOf(initialName) }
    var content by remember { mutableStateOf(initialContent) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = fileName,
                    onValueChange = { fileName = it },
                    label = { Text("Nama File (.txt / .json)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = content,
                    onValueChange = { content = it },
                    label = { Text("Isi Berkas / Struk") },
                    minLines = 4,
                    maxLines = 8,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(onClick = { onSave(fileName, content) }) {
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