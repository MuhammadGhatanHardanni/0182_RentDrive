package com.example.rentdrive.viewmodel

import android.content.Intent
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.rentdrive.data.local.LocalDocumentItem
import com.example.rentdrive.data.local.LocalDocumentPreview
import com.example.rentdrive.data.local.LocalFileStorageManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class LocalArchiveUiState(
    val isLoading: Boolean = false,
    val documents: List<LocalDocumentItem> = emptyList(),
    val selectedFileName: String? = null,
    val selectedPreview: LocalDocumentPreview? = null,
    val errorMessage: String? = null,
    val successMessage: String? = null
)

class LocalArchiveViewModel(
    private val fileStorageManager: LocalFileStorageManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(LocalArchiveUiState())
    val uiState: StateFlow<LocalArchiveUiState> = _uiState.asStateFlow()

    fun loadDocuments() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            fileStorageManager.listDocuments()
                .onSuccess { docs ->
                    _uiState.update { it.copy(isLoading = false, documents = docs) }
                }
                .onFailure { err ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = err.localizedMessage ?: "Gagal memuat daftar arsip lokal."
                        )
                    }
                }
        }
    }

    fun openDocument(fileName: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            fileStorageManager.openDocumentPreview(fileName)
                .onSuccess { preview ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            selectedFileName = fileName,
                            selectedPreview = preview
                        )
                    }
                }
                .onFailure { err ->
                    // REQ-59: tangani berkas terhapus/rusak secara aman tanpa crash
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            selectedFileName = null,
                            selectedPreview = null,
                            errorMessage = err.localizedMessage
                                ?: "Berkas tidak ditemukan atau mengalami kerusakan."
                        )
                    }
                    loadDocuments()
                }
        }
    }

    fun closeDocumentPreview() {
        _uiState.update { it.copy(selectedFileName = null, selectedPreview = null) }
    }

    fun exportDocument(fileName: String, uri: Uri) {
        viewModelScope.launch {
            fileStorageManager.exportDocumentToUri(fileName, uri)
                .onSuccess {
                    _uiState.update {
                        it.copy(successMessage = "Berkas '$fileName' berhasil diekspor.")
                    }
                }
                .onFailure { err ->
                    _uiState.update {
                        it.copy(errorMessage = err.localizedMessage ?: "Gagal mengekspor berkas.")
                    }
                }
        }
    }

    fun createExternalViewIntent(fileName: String): Result<Intent> =
        fileStorageManager.createOpenExternalIntent(fileName)

    fun deleteDocument(fileName: String) {
        viewModelScope.launch {
            fileStorageManager.deleteDocument(fileName)
                .onSuccess {
                    _uiState.update {
                        it.copy(
                            selectedFileName = if (it.selectedFileName == fileName) null else it.selectedFileName,
                            selectedPreview = if (it.selectedFileName == fileName) null else it.selectedPreview,
                            successMessage = "Berkas '$fileName' dihapus dari perangkat."
                        )
                    }
                    loadDocuments()
                }
                .onFailure { err ->
                    _uiState.update {
                        it.copy(errorMessage = err.localizedMessage ?: "Gagal menghapus berkas.")
                    }
                }
        }
    }

    fun clearMessages() {
        _uiState.update { it.copy(errorMessage = null, successMessage = null) }
    }
}
