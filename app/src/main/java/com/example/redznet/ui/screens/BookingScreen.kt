package com.example.redznet.ui.screens

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.redznet.model.Booking
import com.example.redznet.model.Paket
import com.example.redznet.model.Station
import com.example.redznet.ui.components.AppTopBar
import com.example.redznet.ui.components.ConfirmDeleteDialog
import com.example.redznet.ui.components.EmptyStateView
import com.example.redznet.ui.components.ErrorBanner
import com.example.redznet.ui.components.LoadingBox
import com.example.redznet.ui.components.SearchInputField
import com.example.redznet.utils.Constants
import com.example.redznet.viewmodel.BookingViewModel
import java.util.Calendar
import java.util.Locale

@Composable
fun BookingsScreen(
    bookingViewModel: BookingViewModel,
    onNavigateBack: () -> Unit
) {
    val uiState by bookingViewModel.uiState.collectAsState()
    var showFormDialog by remember { mutableStateOf(false) }
    var editingBooking by remember { mutableStateOf<Booking?>(null) }
    var bookingToDelete by remember { mutableStateOf<Booking?>(null) }

    LaunchedEffect(Unit) {
        bookingViewModel.clearMessages()
        bookingViewModel.loadAllData()
    }

    // Opsional: notifikasi sukses otomatis hilang setelah 3 detik
    LaunchedEffect(uiState.successMessage) {
        if (uiState.successMessage != null) {
            kotlinx.coroutines.delay(3000)
            bookingViewModel.clearMessages()
        }
    }

    Scaffold(
        topBar = {
            AppTopBar(
                title = if (uiState.isAdmin) "Kelola Transaksi Booking" else "Reservasi & Riwayat Saya",
                canNavigateBack = true,
                onNavigateBack = onNavigateBack
            )
        },
        floatingActionButton = {
            if (!uiState.isAdmin && uiState.availableStations.isNotEmpty() && uiState.pakets.isNotEmpty()) {
                FloatingActionButton(
                    onClick = {
                        editingBooking = null
                        showFormDialog = true
                    }
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Buat Reservasi")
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
                onQueryChange = { bookingViewModel.onSearchOrFilterChange(query = it) },
                placeholderText = "Cari PC, paket, jadwal, atau nama...",
                onSearch = { bookingViewModel.onSearchOrFilterChange() }
            )

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val filters = listOf(
                    "" to "Semua",
                    Constants.BOOKING_PENDING to "Pending",
                    Constants.BOOKING_CONFIRMED to "Confirmed",
                    Constants.BOOKING_CANCELLED to "Cancelled"
                )
                filters.forEach { (value, label) ->
                    FilterChip(
                        selected = uiState.statusFilter == value,
                        onClick = { bookingViewModel.onSearchOrFilterChange(status = value) },
                        label = { Text(label, style = MaterialTheme.typography.labelSmall) }
                    )
                }
            }

            uiState.errorMessage?.let {
                ErrorBanner(message = it, onRetry = { bookingViewModel.loadAllData() })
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
                uiState.isLoading -> LoadingBox(message = "Memuat data reservasi...")
                uiState.filteredBookings.isEmpty() -> EmptyStateView(
                    title = "Belum Ada Reservasi",
                    message = if (uiState.isAdmin)
                        "Belum ada transaksi booking yang sesuai filter."
                    else
                        "Tekan tombol + untuk membuat reservasi unit PC iCafe."
                )
                else -> {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        items(uiState.filteredBookings, key = { it.id }) { booking ->
                            BookingItemCard(
                                booking = booking,
                                isAdmin = uiState.isAdmin,
                                onEdit = {
                                    editingBooking = booking
                                    showFormDialog = true
                                },
                                onDelete = { bookingToDelete = booking },
                                onStatusChange = { newStatus ->
                                    bookingViewModel.updateBookingStatusByAdmin(booking, newStatus)
                                }
                            )
                        }
                        item { Spacer(modifier = Modifier.height(72.dp)) }
                    }
                }
            }
        }
    }

    if (showFormDialog) {
        BookingFormDialog(
            initialBooking = editingBooking,
            stations = uiState.availableStations,
            pakets = uiState.pakets,
            onDismiss = { showFormDialog = false },
            onSave = { selectedStation, selectedPaket, jadwalWaktu, saveReceipt ->
                if (editingBooking == null) {
                    bookingViewModel.createBooking(
                        station = selectedStation,
                        paket = selectedPaket,
                        jadwalWaktu = jadwalWaktu,
                        saveLocalReceipt = saveReceipt
                    )
                } else {
                    bookingViewModel.updateUserBooking(
                        booking = editingBooking!!,
                        newStationId = selectedStation.id,
                        newPaket = selectedPaket,
                        newJadwalWaktu = jadwalWaktu
                    )
                }
                showFormDialog = false
            }
        )
    }

    ConfirmDeleteDialog(
        showDialog = bookingToDelete != null,
        title = if (uiState.isAdmin) "Hapus Transaksi Booking" else "Batalkan Reservasi",
        message = "Yakin ingin menghapus/membatalkan reservasi jadwal '${bookingToDelete?.jadwalWaktu}'?",
        confirmButtonText = if (uiState.isAdmin) "Hapus" else "Batalkan",
        onConfirm = {
            bookingToDelete?.let { bookingViewModel.deleteBooking(it) }
        },
        onDismiss = { bookingToDelete = null }
    )
}

@Composable
private fun BookingItemCard(
    booking: Booking,
    isAdmin: Boolean,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onStatusChange: (String) -> Unit
) {
    val isPending = booking.statusBooking == Constants.BOOKING_PENDING
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "${booking.station?.nomorPc ?: booking.stationId.take(8)} • ${booking.paket?.namaPaket ?: "Paket"}",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    if (isAdmin && booking.user != null) {
                        Text(
                            text = "Pelanggan: ${booking.user.nama}",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                    Text(
                        text = "Jadwal: ${booking.jadwalWaktu} (${booking.durasiJam} jam)",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Text(
                        text = "Total: Rp ${String.format(Locale.US, "%,.0f", booking.totalBiaya)} (Bayar On-Site)",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "Status: ${booking.statusBooking.uppercase()}",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold
                    )
                    if (!booking.buktiReservasiPath.isNullOrBlank()) {
                        Text(
                            text = "Struk Lokal: ${booking.buktiReservasiPath}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                // REQ-BKG-03 & 04: User hanya bisa Edit/Hapus selama status masih "pending"
                if (isAdmin || isPending) {
                    Row {
                        if (!isAdmin && isPending) {
                            IconButton(onClick = onEdit) {
                                Icon(Icons.Default.Edit, contentDescription = "Edit Reservasi")
                            }
                        }
                        IconButton(onClick = onDelete) {
                            Icon(
                                Icons.Default.Delete,
                                contentDescription = "Hapus / Batalkan Reservasi",
                                tint = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                }
            }

            if (isAdmin) {
                Spacer(modifier = Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (booking.statusBooking != Constants.BOOKING_CONFIRMED) {
                        Button(onClick = { onStatusChange(Constants.BOOKING_CONFIRMED) }) {
                            Text("Confirm")
                        }
                    }
                    if (booking.statusBooking != Constants.BOOKING_CANCELLED) {
                        OutlinedButton(onClick = { onStatusChange(Constants.BOOKING_CANCELLED) }) {
                            Text("Cancel")
                        }
                    }
                }
            } else if (!isPending) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Read-only: Reservasi sudah diproses oleh Admin.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun BookingFormDialog(
    initialBooking: Booking?,
    stations: List<Station>,
    pakets: List<Paket>,
    onDismiss: () -> Unit,
    onSave: (Station, Paket, String, Boolean) -> Unit
) {
    val context = LocalContext.current
    val calendar = remember { Calendar.getInstance() }

    var selectedStation by remember {
        mutableStateOf(
            stations.firstOrNull { it.id == initialBooking?.stationId } ?: stations.first()
        )
    }
    var selectedPaket by remember {
        mutableStateOf(
            pakets.firstOrNull { it.id == initialBooking?.paketId } ?: pakets.first()
        )
    }
    var jadwalWaktu by remember {
        mutableStateOf(
            initialBooking?.jadwalWaktu ?: String.format(
                Locale.getDefault(),
                "%04d-%02d-%02d %02d:00",
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH) + 1,
                calendar.get(Calendar.DAY_OF_MONTH),
                (calendar.get(Calendar.HOUR_OF_DAY) + 1).coerceAtMost(23)
            )
        )
    }
    var saveLocalReceipt by remember { mutableStateOf(true) }

    var stationExpanded by remember { mutableStateOf(false) }
    var paketExpanded by remember { mutableStateOf(false) }

    val openDateTimePicker = {
        DatePickerDialog(
            context,
            { _, year, month, dayOfMonth ->
                TimePickerDialog(
                    context,
                    { _, hourOfDay, minute ->
                        jadwalWaktu = String.format(
                            Locale.getDefault(),
                            "%04d-%02d-%02d %02d:%02d",
                            year,
                            month + 1,
                            dayOfMonth,
                            hourOfDay,
                            minute
                        )
                    },
                    calendar.get(Calendar.HOUR_OF_DAY),
                    calendar.get(Calendar.MINUTE),
                    true
                ).show()
            },
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH),
            calendar.get(Calendar.DAY_OF_MONTH)
        ).apply {
            datePicker.minDate = System.currentTimeMillis() - 1000
        }.show()
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initialBooking == null) "Buat Reservasi Baru" else "Edit Reservasi Pending") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                ExposedDropdownMenuBox(
                    expanded = stationExpanded,
                    onExpandedChange = { stationExpanded = !stationExpanded }
                ) {
                    OutlinedTextField(
                        value = "${selectedStation.nomorPc} (${selectedStation.kategori})",
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Pilih Unit PC") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = stationExpanded) },
                        modifier = Modifier
                            .menuAnchor()
                            .fillMaxWidth()
                    )
                    ExposedDropdownMenu(
                        expanded = stationExpanded,
                        onDismissRequest = { stationExpanded = false }
                    ) {
                        stations.forEach { station ->
                            DropdownMenuItem(
                                text = { Text("${station.nomorPc} — ${station.kategori} (${station.status})") },
                                onClick = {
                                    selectedStation = station
                                    stationExpanded = false
                                }
                            )
                        }
                    }
                }

                ExposedDropdownMenuBox(
                    expanded = paketExpanded,
                    onExpandedChange = { paketExpanded = !paketExpanded }
                ) {
                    OutlinedTextField(
                        value = "${selectedPaket.namaPaket} (${selectedPaket.durasiJam} jam)",
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Pilih Paket Layanan") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = paketExpanded) },
                        modifier = Modifier
                            .menuAnchor()
                            .fillMaxWidth()
                    )
                    ExposedDropdownMenu(
                        expanded = paketExpanded,
                        onDismissRequest = { paketExpanded = false }
                    ) {
                        pakets.forEach { paket ->
                            DropdownMenuItem(
                                text = {
                                    Text("${paket.namaPaket} — Rp${String.format(Locale.US, "%,.0f", paket.harga)}")
                                },
                                onClick = {
                                    selectedPaket = paket
                                    paketExpanded = false
                                }
                            )
                        }
                    }
                }

                // Field Jadwal Waktu: ketuk untuk buka Kalender -> Jam (24 jam)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { openDateTimePicker() }
                ) {
                    OutlinedTextField(
                        value = jadwalWaktu,
                        onValueChange = {},
                        readOnly = true,
                        enabled = false,
                        label = { Text("Jadwal Waktu (Tanggal & Jam)") },
                        placeholder = { Text("Ketuk untuk pilih tanggal & jam") },
                        trailingIcon = {
                            Icon(
                                imageVector = Icons.Default.DateRange,
                                contentDescription = "Pilih Tanggal dan Jam"
                            )
                        },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            disabledTextColor = MaterialTheme.colorScheme.onSurface,
                            disabledBorderColor = MaterialTheme.colorScheme.outline,
                            disabledLabelColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            disabledPlaceholderColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            disabledTrailingIconColor = MaterialTheme.colorScheme.onSurfaceVariant
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                Text(
                    text = "Estimasi Biaya: Rp ${String.format(Locale.US, "%,.0f", selectedPaket.harga)} (On-Site)",
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )

                if (initialBooking == null) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(
                            checked = saveLocalReceipt,
                            onCheckedChange = { saveLocalReceipt = it }
                        )
                        Text(
                            text = "Simpan bukti reservasi ke File Lokal",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = { onSave(selectedStation, selectedPaket, jadwalWaktu, saveLocalReceipt) }) {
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