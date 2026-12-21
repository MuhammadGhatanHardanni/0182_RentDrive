package com.example.rentdrive.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.rentdrive.data.local.LocalFileStorageManager
import com.example.rentdrive.data.model.CreateReturnRequest
import com.example.rentdrive.data.model.RentalDto
import com.example.rentdrive.data.model.ReturnDto
import com.example.rentdrive.data.repository.RentalRepository
import com.example.rentdrive.data.repository.Resource
import com.example.rentdrive.data.repository.ReturnRepository
import com.example.rentdrive.utils.AppConstants
import com.example.rentdrive.utils.Validators
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ReturnUiState(
    val isLoading: Boolean = false,
    val isSubmitting: Boolean = false,
    val activeRentals: List<RentalDto> = emptyList(),
    val allReturns: List<ReturnDto> = emptyList(),
    val filteredReturns: List<ReturnDto> = emptyList(),
    val searchQuery: String = "",
    val errorMessage: String? = null,
    val successMessage: String? = null,
    val lastSavedFileName: String? = null
)

class ReturnViewModel(
    private val returnRepository: ReturnRepository,
    private val rentalRepository: RentalRepository,
    private val fileStorageManager: LocalFileStorageManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(ReturnUiState())
    val uiState: StateFlow<ReturnUiState> = _uiState.asStateFlow()

    fun loadReturnsAndActiveRentals() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val activeRentalsRes = rentalRepository.getRentals(status = "Sedang Berjalan")
            val returnsRes = returnRepository.getReturns()

            val active = (activeRentalsRes as? Resource.Success)?.data ?: emptyList()
            when (returnsRes) {
                is Resource.Success -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            activeRentals = active,
                            allReturns = returnsRes.data,
                            filteredReturns = filterReturns(returnsRes.data, it.searchQuery)
                        )
                    }
                }
                is Resource.Error -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            activeRentals = active,
                            errorMessage = returnsRes.message
                        )
                    }
                }
            }
        }
    }

    fun onSearchQueryChange(query: String) {
        _uiState.update {
            it.copy(
                searchQuery = query,
                filteredReturns = filterReturns(it.allReturns, query)
            )
        }
    }

    private fun filterReturns(list: List<ReturnDto>, query: String): List<ReturnDto> {
        if (query.isBlank()) return list
        val q = query.trim().lowercase()
        return list.filter { r ->
            r.kodePengembalian.lowercase().contains(q) ||
                r.kodeTransaksi.orEmpty().lowercase().contains(q) ||
                r.namaPelanggan.orEmpty().lowercase().contains(q) ||
                r.vehicleDisplayName.lowercase().contains(q) ||
                r.nomorPolisi.orEmpty().lowercase().contains(q)
        }
    }

    fun createReturn(
        rental: RentalDto,
        tanggalKembali: String,
        kondisiKendaraan: String,
        biayaKerusakanRaw: String,
        statusKendaraanBaru: String,
        onSuccess: () -> Unit
    ) {
        val cleanDamage = biayaKerusakanRaw.trim().ifBlank { "0" }
        val err = Validators.validateReturnDate(rental.tanggalMulai, tanggalKembali)
            ?: Validators.validateRequired(kondisiKendaraan, "Catatan kondisi kendaraan")
            ?: Validators.validateNonNegativeNumber(cleanDamage, "Biaya kerusakan")
            ?: Validators.validateDamageCondition(cleanDamage, kondisiKendaraan)
        if (err != null) {
            _uiState.update { it.copy(errorMessage = err) }
            return
        }

        val damageCost = cleanDamage.toDouble()
        val resolvedStatus = if (damageCost > 0.0 || statusKendaraanBaru == AppConstants.VehicleStatus.PERAWATAN) {
            AppConstants.VehicleStatus.PERAWATAN
        } else {
            AppConstants.VehicleStatus.TERSEDIA
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, errorMessage = null) }
            val req = CreateReturnRequest(
                rentalId = rental.id,
                tanggalKembali = tanggalKembali.trim(),
                kondisiKendaraan = kondisiKendaraan.trim(),
                biayaKerusakan = damageCost,
                statusKendaraanBaru = resolvedStatus
            )
            when (val res = returnRepository.createReturn(req)) {
                is Resource.Success -> {
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            successMessage = res.message.ifBlank {
                                "Pengembalian tercatat (${res.data.kodePengembalian})."
                            }
                        )
                    }
                    onSuccess()
                    loadReturnsAndActiveRentals()
                }
                is Resource.Error -> {
                    _uiState.update { it.copy(isSubmitting = false, errorMessage = res.message) }
                }
            }
        }
    }

    fun updateReturn(
        returnId: Int,
        kondisiKendaraan: String,
        biayaKerusakanRaw: String,
        onSuccess: () -> Unit
    ) {
        val cleanDamage = biayaKerusakanRaw.trim().ifBlank { "0" }
        val err = Validators.validateRequired(kondisiKendaraan, "Catatan kondisi kendaraan")
            ?: Validators.validateNonNegativeNumber(cleanDamage, "Biaya kerusakan")
            ?: Validators.validateDamageCondition(cleanDamage, kondisiKendaraan)
        if (err != null) {
            _uiState.update { it.copy(errorMessage = err) }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, errorMessage = null) }
            when (val res = returnRepository.updateReturn(returnId, kondisiKendaraan.trim(), cleanDamage.toDouble())) {
                is Resource.Success -> {
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            successMessage = res.message.ifBlank { "Catatan pengembalian berhasil diperbarui." }
                        )
                    }
                    onSuccess()
                    loadReturnsAndActiveRentals()
                }
                is Resource.Error -> {
                    _uiState.update { it.copy(isSubmitting = false, errorMessage = res.message) }
                }
            }
        }
    }

    fun deleteReturn(item: ReturnDto) {
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, errorMessage = null) }
            when (val res = returnRepository.deleteReturn(item.id)) {
                is Resource.Success -> {
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            successMessage = res.data.ifBlank {
                                "Data pengembalian dihapus. Transaksi dikembalikan menjadi Sedang Berjalan."
                            }
                        )
                    }
                    loadReturnsAndActiveRentals()
                }
                is Resource.Error -> {
                    _uiState.update { it.copy(isSubmitting = false, errorMessage = res.message) }
                }
            }
        }
    }

    fun saveReturnsReportToLocal() {
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, errorMessage = null) }
            fileStorageManager.saveReturnsReport(_uiState.value.filteredReturns)
                .onSuccess { doc ->
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            lastSavedFileName = doc.fileName,
                            successMessage = "Laporan pengembalian disimpan: ${doc.fileName}"
                        )
                    }
                }
                .onFailure { err ->
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            errorMessage = err.localizedMessage ?: "Gagal menyimpan laporan pengembalian."
                        )
                    }
                }
        }
    }

    fun clearMessages() {
        _uiState.update { it.copy(errorMessage = null, successMessage = null, lastSavedFileName = null) }
    }
}
