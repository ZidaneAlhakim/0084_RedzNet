package com.example.redznet.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.redznet.data.Resource
import com.example.redznet.data.local.LocalFileRepository
import com.example.redznet.model.LocalReceiptFile
import com.example.redznet.utils.Constants
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class LocalFileUiState(
    val isLoading: Boolean = false,
    val selectedDirectory: String = Constants.RECEIPT_STORAGE_DIR,
    val files: List<LocalReceiptFile> = emptyList(),
    val selectedFile: LocalReceiptFile? = null,
    val searchQuery: String = "",
    val errorMessage: String? = null,
    val successMessage: String? = null
)

class LocalFileViewModel(
    private val localFileRepository: LocalFileRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(LocalFileUiState())
    val uiState: StateFlow<LocalFileUiState> = _uiState.asStateFlow()

    fun loadFiles(
        directory: String = _uiState.value.selectedDirectory,
        query: String = _uiState.value.searchQuery
    ) {
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isLoading = true,
                    selectedDirectory = directory,
                    searchQuery = query,
                    errorMessage = null
                )
            }
            when (val result = localFileRepository.searchFiles(query, directory)) {
                is Resource.Success -> _uiState.update {
                    it.copy(isLoading = false, files = result.data)
                }
                is Resource.Error -> _uiState.update {
                    it.copy(isLoading = false, errorMessage = result.message)
                }
                is Resource.Loading -> Unit
            }
        }
    }

    fun openFileDetail(fileName: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            when (val result = localFileRepository.readFileDetail(fileName, _uiState.value.selectedDirectory)) {
                is Resource.Success -> _uiState.update {
                    it.copy(isLoading = false, selectedFile = result.data)
                }
                is Resource.Error -> _uiState.update {
                    it.copy(isLoading = false, errorMessage = result.message)
                }
                is Resource.Loading -> Unit
            }
        }
    }

    fun dismissFileDetail() {
        _uiState.update { it.copy(selectedFile = null) }
    }

    fun createFile(fileName: String, content: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            when (val result = localFileRepository.createReceiptFile(fileName, content, _uiState.value.selectedDirectory)) {
                is Resource.Success -> {
                    _uiState.update { it.copy(isLoading = false, successMessage = "File '${result.data.fileName}' berhasil disimpan.") }
                    loadFiles()
                }
                is Resource.Error -> _uiState.update {
                    it.copy(isLoading = false, errorMessage = result.message)
                }
                is Resource.Loading -> Unit
            }
        }
    }

    fun updateFile(oldFileName: String, newFileName: String, newContent: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            when (val result = localFileRepository.updateReceiptFile(oldFileName, newFileName, newContent, _uiState.value.selectedDirectory)) {
                is Resource.Success -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            selectedFile = null,
                            successMessage = "File '${result.data.fileName}' berhasil diperbarui."
                        )
                    }
                    loadFiles()
                }
                is Resource.Error -> _uiState.update {
                    it.copy(isLoading = false, errorMessage = result.message)
                }
                is Resource.Loading -> Unit
            }
        }
    }

    fun deleteFile(fileName: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            when (val result = localFileRepository.deleteReceiptFile(fileName, _uiState.value.selectedDirectory)) {
                is Resource.Success -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            selectedFile = null,
                            successMessage = "File '$fileName' berhasil dihapus."
                        )
                    }
                    loadFiles()
                }
                is Resource.Error -> _uiState.update {
                    it.copy(isLoading = false, errorMessage = result.message)
                }
                is Resource.Loading -> Unit
            }
        }
    }

    fun clearMessages() {
        _uiState.update { it.copy(errorMessage = null, successMessage = null) }
    }
}