package com.example.redznet.data.local

import android.content.Context
import com.example.redznet.data.Resource
import com.example.redznet.model.Booking
import com.example.redznet.model.LocalReceiptFile
import com.example.redznet.utils.Constants
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class LocalFileRepository(private val context: Context) {

    private fun getSubDirectory(directoryType: String): File {
        val validDir = when (directoryType) {
            Constants.RECEIPT_STORAGE_DIR,
            Constants.EXPORT_STORAGE_DIR,
            Constants.TEMP_STORAGE_DIR -> directoryType
            else -> Constants.RECEIPT_STORAGE_DIR
        }
        val rootDir = File(context.filesDir, Constants.LOCAL_STORAGE_ROOT_DIR)
        val targetDir = File(rootDir, validDir)
        if (!targetDir.exists()) {
            targetDir.mkdirs()
        }
        return targetDir
    }

    private fun sanitizeFileName(rawName: String): String {
        val cleaned = rawName.trim().replace(Regex("[^a-zA-Z0-9._-]"), "_")
        return if (cleaned.endsWith(".txt") || cleaned.endsWith(".json")) cleaned else "$cleaned.txt"
    }

    // CREATE (REQ-FILE-01): Simpan file bukti reservasi / berkas lokal baru
    suspend fun createReceiptFile(
        fileName: String,
        content: String,
        directoryType: String = Constants.RECEIPT_STORAGE_DIR
    ): Resource<LocalReceiptFile> = withContext(Dispatchers.IO) {
        try {
            if (fileName.isBlank()) {
                return@withContext Resource.Error("Nama file tidak boleh kosong.")
            }
            if (content.isBlank()) {
                return@withContext Resource.Error("Isi bukti reservasi tidak boleh kosong.")
            }

            val dir = getSubDirectory(directoryType)
            val safeName = sanitizeFileName(fileName)
            val file = File(dir, safeName)
            file.writeText(content, Charsets.UTF_8)

            Resource.Success(file.toLocalReceiptFile(directoryType, content))
        } catch (e: Exception) {
            Resource.Error("Gagal menyimpan file lokal: ${e.localizedMessage ?: "Error I/O"}")
        }
    }

    // Helper pembuat struk otomatis dari data Booking (pembayaran on-site di kasir)
    suspend fun generateBookingReceipt(booking: Booking): Resource<LocalReceiptFile> {
        val timestamp = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(Date())
        val shortId = booking.id.take(8).ifBlank { System.currentTimeMillis().toString().takeLast(6) }
        val fileName = "struk_booking_$shortId.txt"
        val receiptContent = buildString {
            appendLine("========================================")
            appendLine("         BUKTI RESERVASI REDZ NET       ")
            appendLine("========================================")
            appendLine("ID Reservasi   : ${booking.id}")
            appendLine("Pelanggan      : ${booking.user?.nama ?: booking.userId}")
            appendLine("Unit Station   : ${booking.station?.nomorPc ?: booking.stationId}")
            appendLine("Paket Layanan  : ${booking.paket?.namaPaket ?: booking.paketId}")
            appendLine("Jadwal Mulai   : ${booking.jadwalWaktu}")
            appendLine("Durasi         : ${booking.durasiJam} Jam")
            appendLine("Estimasi Biaya : Rp ${String.format(Locale.US, "%,.0f", booking.totalBiaya)}")
            appendLine("Status         : ${booking.statusBooking.uppercase()}")
            appendLine("Metode Bayar   : On-Site di Kasir iCafe")
            appendLine("Dicetak Lokal  : $timestamp")
            appendLine("========================================")
        }
        return createReceiptFile(fileName, receiptContent, Constants.RECEIPT_STORAGE_DIR)
    }

    // READ ALL (REQ-FILE-02): Membaca seluruh daftar berkas pada direktori tertentu
    suspend fun getAllFiles(
        directoryType: String = Constants.RECEIPT_STORAGE_DIR
    ): Resource<List<LocalReceiptFile>> = withContext(Dispatchers.IO) {
        try {
            val dir = getSubDirectory(directoryType)
            val files = dir.listFiles()
                ?.filter { it.isFile }
                ?.sortedByDescending { it.lastModified() }
                ?.map { it.toLocalReceiptFile(directoryType) }
                ?: emptyList()
            Resource.Success(files)
        } catch (e: Exception) {
            Resource.Error("Gagal membaca daftar file lokal: ${e.localizedMessage ?: "Error I/O"}")
        }
    }

    // READ DETAIL (REQ-FILE-02): Membaca isi lengkap satu berkas
    suspend fun readFileDetail(
        fileName: String,
        directoryType: String = Constants.RECEIPT_STORAGE_DIR
    ): Resource<LocalReceiptFile> = withContext(Dispatchers.IO) {
        try {
            val dir = getSubDirectory(directoryType)
            val file = File(dir, fileName)
            if (!file.exists() || !file.isFile) {
                return@withContext Resource.Error("File '$fileName' tidak ditemukan.")
            }
            val text = file.readText(Charsets.UTF_8)
            Resource.Success(file.toLocalReceiptFile(directoryType, text))
        } catch (e: Exception) {
            Resource.Error("Gagal membuka isi file: ${e.localizedMessage ?: "Error I/O"}")
        }
    }

    // UPDATE (REQ-FILE-03): Memperbarui isi atau nama berkas lokal yang sudah ada
    suspend fun updateReceiptFile(
        oldFileName: String,
        newFileName: String,
        newContent: String,
        directoryType: String = Constants.RECEIPT_STORAGE_DIR
    ): Resource<LocalReceiptFile> = withContext(Dispatchers.IO) {
        try {
            if (newFileName.isBlank() || newContent.isBlank()) {
                return@withContext Resource.Error("Nama file dan isi tidak boleh kosong.")
            }
            val dir = getSubDirectory(directoryType)
            val oldFile = File(dir, oldFileName)
            if (!oldFile.exists()) {
                return@withContext Resource.Error("File lama '$oldFileName' tidak ditemukan.")
            }

            val safeNewName = sanitizeFileName(newFileName)
            val targetFile = File(dir, safeNewName)
            if (oldFile.name != targetFile.name && oldFile.exists()) {
                oldFile.delete()
            }
            targetFile.writeText(newContent, Charsets.UTF_8)

            Resource.Success(targetFile.toLocalReceiptFile(directoryType, newContent))
        } catch (e: Exception) {
            Resource.Error("Gagal memperbarui file lokal: ${e.localizedMessage ?: "Error I/O"}")
        }
    }

    // DELETE (REQ-FILE-04): Menghapus file lokal setelah konfirmasi UI
    suspend fun deleteReceiptFile(
        fileName: String,
        directoryType: String = Constants.RECEIPT_STORAGE_DIR
    ): Resource<Boolean> = withContext(Dispatchers.IO) {
        try {
            val dir = getSubDirectory(directoryType)
            val file = File(dir, fileName)
            if (!file.exists()) {
                return@withContext Resource.Error("File '$fileName' sudah tidak ada.")
            }
            val deleted = file.delete()
            if (deleted) {
                Resource.Success(true)
            } else {
                Resource.Error("Gagal menghapus file '$fileName'.")
            }
        } catch (e: Exception) {
            Resource.Error("Gagal menghapus file lokal: ${e.localizedMessage ?: "Error I/O"}")
        }
    }

    // SEARCH (REQ-FILE-05): Menyaring berkas berdasarkan nama file atau isi teks
    suspend fun searchFiles(
        query: String,
        directoryType: String = Constants.RECEIPT_STORAGE_DIR
    ): Resource<List<LocalReceiptFile>> = withContext(Dispatchers.IO) {
        when (val allResult = getAllFiles(directoryType)) {
            is Resource.Success -> {
                val keyword = query.trim().lowercase()
                if (keyword.isEmpty()) {
                    Resource.Success(allResult.data)
                } else {
                    val filtered = allResult.data.filter { item ->
                        item.fileName.lowercase().contains(keyword) ||
                                item.relativePath.lowercase().contains(keyword)
                    }
                    Resource.Success(filtered)
                }
            }
            is Resource.Error -> allResult
            is Resource.Loading -> Resource.Loading
        }
    }

    private fun File.toLocalReceiptFile(
        directoryType: String,
        loadedContent: String = ""
    ): LocalReceiptFile {
        return LocalReceiptFile(
            fileName = name,
            relativePath = "$directoryType/$name",
            directoryType = directoryType,
            fileSize = length(),
            lastModified = lastModified(),
            content = loadedContent
        )
    }
}