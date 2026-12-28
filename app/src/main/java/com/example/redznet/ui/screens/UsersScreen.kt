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
import androidx.compose.ui.unit.dp
import com.example.redznet.model.User
import com.example.redznet.ui.components.AppTopBar
import com.example.redznet.ui.components.ConfirmDeleteDialog
import com.example.redznet.ui.components.EmptyStateView
import com.example.redznet.ui.components.ErrorBanner
import com.example.redznet.ui.components.LoadingBox
import com.example.redznet.ui.components.SearchInputField
import com.example.redznet.utils.Constants
import com.example.redznet.viewmodel.UserViewModel

@Composable
fun UsersScreen(
    userViewModel: UserViewModel,
    onNavigateBack: () -> Unit
) {
    val uiState by userViewModel.uiState.collectAsState()
    var showFormDialog by remember { mutableStateOf(false) }
    var editingUser by remember { mutableStateOf<User?>(null) }
    var userToDelete by remember { mutableStateOf<User?>(null) }

    LaunchedEffect(Unit) {
        userViewModel.loadAllUsers()
    }

    Scaffold(
        topBar = {
            AppTopBar(
                title = "Kelola Akun Pengguna",
                canNavigateBack = true,
                onNavigateBack = onNavigateBack
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    editingUser = null
                    showFormDialog = true
                }
            ) {
                Icon(Icons.Default.Add, contentDescription = "Tambah Pengguna")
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
                onQueryChange = { userViewModel.loadAllUsers(query = it) },
                placeholderText = "Cari nama pengguna...",
                onSearch = { userViewModel.loadAllUsers() }
            )

            uiState.errorMessage?.let {
                ErrorBanner(message = it, onRetry = { userViewModel.loadAllUsers() })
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
                uiState.isLoading -> LoadingBox(message = "Memuat daftar pengguna...")
                uiState.users.isEmpty() -> EmptyStateView(
                    title = "Pengguna Tidak Ditemukan",
                    message = "Belum ada akun pengguna yang sesuai dengan pencarian."
                )
                else -> {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        items(uiState.users, key = { it.id }) { user ->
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
                                            text = user.nama,
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = user.email,
                                            style = MaterialTheme.typography.bodyMedium
                                        )
                                        Text(
                                            text = "Peran: ${user.role.uppercase()}",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                    Row {
                                        IconButton(onClick = {
                                            editingUser = user
                                            showFormDialog = true
                                        }) {
                                            Icon(Icons.Default.Edit, contentDescription = "Edit Pengguna")
                                        }
                                        IconButton(onClick = { userToDelete = user }) {
                                            Icon(
                                                Icons.Default.Delete,
                                                contentDescription = "Hapus Pengguna",
                                                tint = MaterialTheme.colorScheme.error
                                            )
                                        }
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

    if (showFormDialog) {
        UserFormDialog(
            initialUser = editingUser,
            onDismiss = { showFormDialog = false },
            onSave = { nama, email, role ->
                if (editingUser == null) {
                    userViewModel.createUser(nama, email, role)
                } else {
                    userViewModel.updateUser(editingUser!!.id, nama, email, role)
                }
                showFormDialog = false
            }
        )
    }

    ConfirmDeleteDialog(
        showDialog = userToDelete != null,
        title = "Hapus Akun Pengguna",
        message = "Yakin ingin menghapus akun '${userToDelete?.nama}'?",
        onConfirm = {
            userToDelete?.let { userViewModel.deleteUser(it.id) }
        },
        onDismiss = { userToDelete = null }
    )
}

@Composable
private fun UserFormDialog(
    initialUser: User?,
    onDismiss: () -> Unit,
    onSave: (nama: String, email: String, role: String) -> Unit
) {
    var nama by remember { mutableStateOf(initialUser?.nama.orEmpty()) }
    var email by remember { mutableStateOf(initialUser?.email.orEmpty()) }
    var role by remember { mutableStateOf(initialUser?.role ?: Constants.ROLE_USER) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initialUser == null) "Tambah Pengguna" else "Edit Pengguna") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = nama,
                    onValueChange = { nama = it },
                    label = { Text("Nama Lengkap") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = { Text("Email") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = role,
                    onValueChange = { role = it },
                    label = { Text("Peran (admin / user)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(onClick = { onSave(nama, email, role) }) {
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