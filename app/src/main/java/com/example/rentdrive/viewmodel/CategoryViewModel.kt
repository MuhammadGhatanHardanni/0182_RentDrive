package com.example.rentdrive.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.rentdrive.data.model.CategoryDto
import com.example.rentdrive.data.model.CategoryRequest
import com.example.rentdrive.data.repository.CategoryRepository
import com.example.rentdrive.data.repository.Resource
import com.example.rentdrive.utils.Validators
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class CategoryUiState(
    val isLoading: Boolean = false,
    val isSubmitting: Boolean = false,
    val allCategories: List<CategoryDto> = emptyList(),
    val filteredCategories: List<CategoryDto> = emptyList(),
    val searchQuery: String = "",
    val errorMessage: String? = null,
    val successMessage: String? = null
)

class CategoryViewModel(
    private val categoryRepository: CategoryRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(CategoryUiState())
    val uiState: StateFlow<CategoryUiState> = _uiState.asStateFlow()

    fun loadCategories() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            when (val result = categoryRepository.getCategories()) {
                is Resource.Success -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            allCategories = result.data,
                            filteredCategories = filterCategories(result.data, it.searchQuery)
                        )
                    }
                }
                is Resource.Error -> {
                    _uiState.update { it.copy(isLoading = false, errorMessage = result.message) }
                }
            }
        }
    }

    fun onSearchQueryChange(query: String) {
        _uiState.update {
            it.copy(
                searchQuery = query,
                filteredCategories = filterCategories(it.allCategories, query)
            )
        }
    }

    private fun filterCategories(list: List<CategoryDto>, query: String): List<CategoryDto> {
        if (query.isBlank()) return list
        val q = query.trim().lowercase()
        return list.filter {
            it.namaKategori.lowercase().contains(q) ||
                it.deskripsi.orEmpty().lowercase().contains(q)
        }
    }

    fun saveCategory(
        editingId: Int?,
        namaKategori: String,
        deskripsi: String,
        dendaRaw: String,
        onSuccess: () -> Unit
    ) {
        val err = Validators.validateRequired(namaKategori, "Nama kategori")
            ?: Validators.validateMaxLength(namaKategori, "Nama kategori", 50)
            ?: Validators.validateNonNegativeNumber(dendaRaw, "Denda keterlambatan per hari")
        if (err != null) {
            _uiState.update { it.copy(errorMessage = err) }
            return
        }

        val request = CategoryRequest(
            namaKategori = namaKategori.trim(),
            deskripsi = deskripsi.trim().takeIf { it.isNotBlank() },
            dendaPerHari = dendaRaw.toDouble()
        )

        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, errorMessage = null) }
            val result = if (editingId == null) {
                categoryRepository.createCategory(request)
            } else {
                categoryRepository.updateCategory(editingId, request)
            }

            when (result) {
                is Resource.Success -> {
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            successMessage = result.message.ifBlank {
                                if (editingId == null) "Kategori berhasil ditambahkan."
                                else "Kategori berhasil diperbarui."
                            }
                        )
                    }
                    onSuccess()
                    loadCategories()
                }
                is Resource.Error -> {
                    _uiState.update { it.copy(isSubmitting = false, errorMessage = result.message) }
                }
            }
        }
    }

    fun deleteCategory(category: CategoryDto) {
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, errorMessage = null) }
            when (val result = categoryRepository.deleteCategory(category.id)) {
                is Resource.Success -> {
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            successMessage = result.data.ifBlank { "Kategori berhasil dihapus." }
                        )
                    }
                    loadCategories()
                }
                is Resource.Error -> {
                    _uiState.update { it.copy(isSubmitting = false, errorMessage = result.message) }
                }
            }
        }
    }

    fun clearMessages() {
        _uiState.update { it.copy(errorMessage = null, successMessage = null) }
    }
}
