package com.example.rentdrive.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.rentdrive.data.local.LocalFileStorageManager
import com.example.rentdrive.data.model.CreateRentalRequest
import com.example.rentdrive.data.model.RentalDto
import com.example.rentdrive.data.repository.RentalRepository
import com.example.rentdrive.data.repository.Resource
import com.example.rentdrive.utils.Validators
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class RentalUiState(
    val isLoading: Boolean = false,
    val isSubmitting: Boolean = false,
    val allRentals: List<RentalDto> = emptyList(),
    val filteredRentals: List<RentalDto> = emptyList(),
    val selectedRental: RentalDto? = null,
    val searchQuery: String = "",
    val selectedStatus: String = "Semua",
    val errorMessage: String? = null,
    val successMessage: String? = null,
    val lastSavedFileName: String? = null
)

class RentalViewModel(
    private val rentalRepository: RentalRepository,
    private val fileStorageManager: LocalFileStorageManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(RentalUiState())
    val uiState: StateFlow<RentalUiState> = _uiState.asStateFlow()

    fun loadRentals() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            when (val res = rentalRepository.getRentals()) {
                is Resource.Success -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            allRentals = res.data,
                            filteredRentals = applyFilters(res.data, it.searchQuery, it.selectedStatus)
                        )
                    }
                }
                is Resource.Error -> {
                    _uiState.update { it.copy(isLoading = false, errorMessage = res.message) }
                }
            }
        }
    }

    fun loadRentalDetail(id: Int) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            when (val res = rentalRepository.getRentalById(id)) {
                is Resource.Success -> {
                    _uiState.update { it.copy(isLoading = false, selectedRental = res.data) }
                }
                is Resource.Error -> {
                    _uiState.update { it.copy(isLoading = false, errorMessage = res.message) }
                }
            }
        }
    }

    fun onSearchQueryChange(query: String) {
        _uiState.update {
            it.copy(
                searchQuery = query,
                filteredRentals = applyFilters(it.allRentals, query, it.selectedStatus)
            )
        }
    }

    fun onStatusFilterChange(status: String) {
        _uiState.update {
            it.copy(
                selectedStatus = status,
                filteredRentals = applyFilters(it.allRentals, it.searchQuery, status)
            )
        }
    }

    private fun applyFilters(
        list: List<RentalDto>,
        query: String,
        status: String
    ): List<RentalDto> {
        val q = query.trim().lowercase()
        return list.filter { r ->
            val matchQuery = q.isBlank() ||
                r.kodeTransaksi.lowercase().contains(q) ||
                r.namaPelanggan.orEmpty().lowercase().contains(q) ||
                r.vehicleDisplayName.lowercase().contains(q) ||
                r.nomorPolisi.orEmpty().lowercase().contains(q)
            val matchStatus = status == "Semua" || r.statusSewa.equals(status, ignoreCase = true)
            matchQuery && matchStatus
        }
    }

    fun createRental(
        vehicleId: Int,
        tanggalMulai: String,
        tanggalSelesai: String,
        catatan: String,
        onCreated: (RentalDto) -> Unit
    ) {
        val dateErr = Validators.validateRentalDateRange(tanggalMulai, tanggalSelesai)
        if (dateErr != null) {
            _uiState.update { it.copy(errorMessage = dateErr) }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, errorMessage = null) }
            val req = CreateRentalRequest(
                vehicleId = vehicleId,
                tanggalMulai = tanggalMulai.trim(),
                tanggalSelesai = tanggalSelesai.trim(),
                catatan = catatan.trim().takeIf { it.isNotBlank() }
            )
            when (val res = rentalRepository.createRental(req)) {
                is Resource.Success -> {
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            selectedRental = res.data,
                            successMessage = "Pemesanan berhasil diajukan (${res.data.kodeTransaksi})."
                        )
                    }
                    onCreated(res.data)
                    loadRentals()
                }
                is Resource.Error -> {
                    _uiState.update { it.copy(isSubmitting = false, errorMessage = res.message) }
                }
            }
        }
    }

    fun updateRentalStatus(rentalId: Int, newStatus: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, errorMessage = null) }
            when (val res = rentalRepository.updateRentalStatus(rentalId, newStatus)) {
                is Resource.Success -> {
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            selectedRental = res.data,
                            successMessage = res.message.ifBlank { "Status transaksi diperbarui menjadi $newStatus." }
                        )
                    }
                    loadRentals()
                }
                is Resource.Error -> {
                    _uiState.update { it.copy(isSubmitting = false, errorMessage = res.message) }
                }
            }
        }
    }

    fun cancelRental(rentalId: Int) {
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, errorMessage = null) }
            when (val res = rentalRepository.cancelRental(rentalId)) {
                is Resource.Success -> {
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            selectedRental = res.data,
                            successMessage = res.message.ifBlank { "Pemesanan berhasil dibatalkan." }
                        )
                    }
                    loadRentals()
                }
                is Resource.Error -> {
                    _uiState.update { it.copy(isSubmitting = false, errorMessage = res.message) }
                }
            }
        }
    }

    fun deleteRental(rental: RentalDto) {
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, errorMessage = null) }
            when (val res = rentalRepository.deleteRental(rental.id)) {
                is Resource.Success -> {
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            successMessage = res.data.ifBlank { "Transaksi berhasil dihapus." }
                        )
                    }
                    loadRentals()
                }
                is Resource.Error -> {
                    _uiState.update { it.copy(isSubmitting = false, errorMessage = res.message) }
                }
            }
        }
    }

    fun saveBookingReceiptToLocal(rental: RentalDto) {
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, errorMessage = null) }
            fileStorageManager.saveBookingReceipt(rental)
                .onSuccess { doc ->
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            lastSavedFileName = doc.fileName,
                            successMessage = "Bukti pemesanan disimpan: ${doc.fileName}"
                        )
                    }
                }
                .onFailure { err ->
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            errorMessage = err.localizedMessage ?: "Gagal menyimpan bukti pemesanan."
                        )
                    }
                }
        }
    }

    fun saveRentalsReportToLocal() {
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, errorMessage = null) }
            fileStorageManager.saveRentalsReport(_uiState.value.filteredRentals)
                .onSuccess { doc ->
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            lastSavedFileName = doc.fileName,
                            successMessage = "Laporan transaksi disimpan: ${doc.fileName}"
                        )
                    }
                }
                .onFailure { err ->
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            errorMessage = err.localizedMessage ?: "Gagal menyimpan laporan transaksi."
                        )
                    }
                }
        }
    }

    fun clearMessages() {
        _uiState.update { it.copy(errorMessage = null, successMessage = null, lastSavedFileName = null) }
    }
}
