package com.example.rentdrive.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.rentdrive.data.model.CategoryDto
import com.example.rentdrive.data.model.VehicleDto
import com.example.rentdrive.data.model.VehicleRequest
import com.example.rentdrive.data.repository.CategoryRepository
import com.example.rentdrive.data.repository.Resource
import com.example.rentdrive.data.repository.VehicleRepository
import com.example.rentdrive.utils.Validators
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class VehicleUiState(
    val isLoading: Boolean = false,
    val isSubmitting: Boolean = false,
    val allVehicles: List<VehicleDto> = emptyList(),
    val filteredVehicles: List<VehicleDto> = emptyList(),
    val categories: List<CategoryDto> = emptyList(),
    val selectedVehicle: VehicleDto? = null,
    val searchQuery: String = "",
    val selectedCategoryId: Int? = null,
    val selectedStatus: String = "Semua",
    val errorMessage: String? = null,
    val successMessage: String? = null
)

class VehicleViewModel(
    private val vehicleRepository: VehicleRepository,
    private val categoryRepository: CategoryRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(VehicleUiState())
    val uiState: StateFlow<VehicleUiState> = _uiState.asStateFlow()

    fun loadVehiclesAndCategories() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val categoriesRes = categoryRepository.getCategories()
            val vehiclesRes = vehicleRepository.getVehicles()

            val loadedCategories = (categoriesRes as? Resource.Success)?.data ?: _uiState.value.categories
            when (vehiclesRes) {
                is Resource.Success -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            categories = loadedCategories,
                            allVehicles = vehiclesRes.data,
                            filteredVehicles = applyFilters(
                                vehiclesRes.data,
                                it.searchQuery,
                                it.selectedCategoryId,
                                it.selectedStatus
                            )
                        )
                    }
                }
                is Resource.Error -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            categories = loadedCategories,
                            errorMessage = vehiclesRes.message
                        )
                    }
                }
            }
        }
    }

    fun loadVehicleDetail(id: Int) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            when (val res = vehicleRepository.getVehicleById(id)) {
                is Resource.Success -> {
                    _uiState.update { it.copy(isLoading = false, selectedVehicle = res.data) }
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
                filteredVehicles = applyFilters(it.allVehicles, query, it.selectedCategoryId, it.selectedStatus)
            )
        }
    }

    fun onCategoryFilterChange(categoryId: Int?) {
        _uiState.update {
            it.copy(
                selectedCategoryId = categoryId,
                filteredVehicles = applyFilters(it.allVehicles, it.searchQuery, categoryId, it.selectedStatus)
            )
        }
    }

    fun onStatusFilterChange(status: String) {
        _uiState.update {
            it.copy(
                selectedStatus = status,
                filteredVehicles = applyFilters(it.allVehicles, it.searchQuery, it.selectedCategoryId, status)
            )
        }
    }

    private fun applyFilters(
        list: List<VehicleDto>,
        query: String,
        categoryId: Int?,
        status: String
    ): List<VehicleDto> {
        val q = query.trim().lowercase()
        return list.filter { v ->
            val matchQuery = q.isBlank() ||
                v.merek.lowercase().contains(q) ||
                v.model.lowercase().contains(q) ||
                v.nomorPolisi.lowercase().contains(q) ||
                v.namaKategori.orEmpty().lowercase().contains(q)
            val matchCat = categoryId == null || v.categoryId == categoryId
            val matchStatus = status == "Semua" || v.status.equals(status, ignoreCase = true)
            matchQuery && matchCat && matchStatus
        }
    }

    fun saveVehicle(
        editingId: Int?,
        categoryId: Int?,
        merek: String,
        model: String,
        nomorPolisi: String,
        tahunRaw: String,
        transmisi: String,
        kapasitasRaw: String,
        tarifHarianRaw: String,
        fotoUrl: String,
        status: String,
        onSuccess: () -> Unit
    ) {
        val err = (if (categoryId == null || categoryId <= 0) "Kategori kendaraan wajib dipilih" else null)
            ?: Validators.validateRequired(merek, "Merek kendaraan")
            ?: Validators.validateMaxLength(merek, "Merek kendaraan", 50)
            ?: Validators.validateRequired(model, "Model kendaraan")
            ?: Validators.validateMaxLength(model, "Model kendaraan", 50)
            ?: Validators.validateLicensePlate(nomorPolisi)
            ?: Validators.validateVehicleYear(tahunRaw)
            ?: Validators.validatePassengerCapacity(kapasitasRaw)
            ?: Validators.validatePositiveNumber(tarifHarianRaw, "Tarif sewa harian")
            ?: Validators.validateOptionalImageUrl(fotoUrl)
        if (err != null) {
            _uiState.update { it.copy(errorMessage = err) }
            return
        }

        val req = VehicleRequest(
            categoryId = categoryId!!,
            merek = merek.trim(),
            model = model.trim(),
            nomorPolisi = Validators.normalizeLicensePlate(nomorPolisi),
            tahun = tahunRaw.toInt(),
            transmisi = transmisi,
            kapasitasPenumpang = kapasitasRaw.toInt(),
            tarifHarian = tarifHarianRaw.toDouble(),
            fotoKendaraan = fotoUrl.trim().takeIf { it.isNotBlank() },
            status = status
        )

        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, errorMessage = null) }
            val result = if (editingId == null) {
                vehicleRepository.createVehicle(req)
            } else {
                vehicleRepository.updateVehicle(editingId, req)
            }
            when (result) {
                is Resource.Success -> {
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            successMessage = result.message.ifBlank {
                                if (editingId == null) "Unit kendaraan berhasil ditambahkan."
                                else "Data unit kendaraan berhasil diperbarui."
                            }
                        )
                    }
                    onSuccess()
                    loadVehiclesAndCategories()
                }
                is Resource.Error -> {
                    _uiState.update { it.copy(isSubmitting = false, errorMessage = result.message) }
                }
            }
        }
    }

    fun deleteVehicle(vehicle: VehicleDto) {
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, errorMessage = null) }
            when (val res = vehicleRepository.deleteVehicle(vehicle.id)) {
                is Resource.Success -> {
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            successMessage = res.data.ifBlank { "Unit kendaraan berhasil dihapus." }
                        )
                    }
                    loadVehiclesAndCategories()
                }
                is Resource.Error -> {
                    _uiState.update { it.copy(isSubmitting = false, errorMessage = res.message) }
                }
            }
        }
    }

    fun clearMessages() {
        _uiState.update { it.copy(errorMessage = null, successMessage = null) }
    }
}
