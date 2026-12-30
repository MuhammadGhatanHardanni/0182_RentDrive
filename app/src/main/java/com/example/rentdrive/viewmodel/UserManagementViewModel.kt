package com.example.rentdrive.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.rentdrive.data.local.SessionManager
import com.example.rentdrive.data.model.CreateUserRequest
import com.example.rentdrive.data.model.UpdateUserRequest
import com.example.rentdrive.data.model.UserDto
import com.example.rentdrive.data.repository.Resource
import com.example.rentdrive.data.repository.UserRepository
import com.example.rentdrive.utils.AppConstants
import com.example.rentdrive.utils.Validators
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class UserManagementUiState(
    val isLoading: Boolean = false,
    val isSubmitting: Boolean = false,
    val allUsers: List<UserDto> = emptyList(),
    val filteredUsers: List<UserDto> = emptyList(),
    val searchQuery: String = "",
    val selectedStatusFilter: String = AppConstants.VerificationStatus.ALL_FILTER,
    val errorMessage: String? = null,
    val successMessage: String? = null
)

class UserManagementViewModel(
    private val userRepository: UserRepository,
    private val sessionManager: SessionManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(UserManagementUiState())
    val uiState: StateFlow<UserManagementUiState> = _uiState.asStateFlow()

    val currentUserId: Int
        get() = sessionManager.sessionState.value.userId

    val accessToken: String
        get() = sessionManager.getAccessToken()

    fun loadUsers(search: String = "") {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            when (val result = userRepository.getUsers(search.takeIf { it.isNotBlank() })) {
                is Resource.Success -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            allUsers = result.data,
                            filteredUsers = filterList(result.data, it.searchQuery, it.selectedStatusFilter)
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
                filteredUsers = filterList(it.allUsers, query, it.selectedStatusFilter)
            )
        }
    }

    fun onStatusFilterChange(status: String) {
        _uiState.update {
            it.copy(
                selectedStatusFilter = status,
                filteredUsers = filterList(it.allUsers, it.searchQuery, status)
            )
        }
    }

    private fun filterList(
        list: List<UserDto>,
        query: String,
        statusFilter: String
    ): List<UserDto> {
        val q = query.trim().lowercase()
        return list.filter { u ->
            val matchQuery = q.isBlank() ||
                u.namaLengkap.lowercase().contains(q) ||
                u.email.lowercase().contains(q) ||
                u.role.lowercase().contains(q) ||
                u.noKtp.orEmpty().lowercase().contains(q) ||
                u.statusVerifikasi.lowercase().contains(q)
            val matchStatus = statusFilter == AppConstants.VerificationStatus.ALL_FILTER ||
                u.statusVerifikasi.equals(statusFilter, ignoreCase = true)
            matchQuery && matchStatus
        }
    }

    fun verifyUser(userId: Int, statusVerifikasi: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, errorMessage = null) }
            when (val result = userRepository.verifyUser(userId, statusVerifikasi)) {
                is Resource.Success -> {
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            successMessage = result.message.ifBlank {
                                "Status verifikasi diperbarui menjadi $statusVerifikasi."
                            }
                        )
                    }
                    loadUsers()
                }
                is Resource.Error -> {
                    _uiState.update { it.copy(isSubmitting = false, errorMessage = result.message) }
                }
            }
        }
    }

    fun createUser(
        namaLengkap: String,
        email: String,
        noTelepon: String,
        password: String,
        role: String,
        onSuccess: () -> Unit
    ) {
        val err = Validators.validateRequired(namaLengkap, "Nama lengkap")
            ?: Validators.validateMaxLength(namaLengkap, "Nama lengkap", 100)
            ?: Validators.validateEmail(email)
            ?: Validators.validatePhone(noTelepon)
            ?: Validators.validatePassword(password, required = true)
        if (err != null) {
            _uiState.update { it.copy(errorMessage = err) }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, errorMessage = null) }
            val req = CreateUserRequest(
                namaLengkap = namaLengkap.trim(),
                email = email.trim(),
                noTelepon = noTelepon.trim(),
                password = password,
                role = role
            )
            when (val result = userRepository.createUser(req)) {
                is Resource.Success -> {
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            successMessage = result.message.ifBlank { "Akun pengguna berhasil ditambahkan." }
                        )
                    }
                    onSuccess()
                    loadUsers()
                }
                is Resource.Error -> {
                    _uiState.update { it.copy(isSubmitting = false, errorMessage = result.message) }
                }
            }
        }
    }

    fun updateUser(
        id: Int,
        namaLengkap: String,
        noTelepon: String,
        role: String,
        password: String,
        statusVerifikasi: String? = null,
        onSuccess: () -> Unit
    ) {
        val err = Validators.validateRequired(namaLengkap, "Nama lengkap")
            ?: Validators.validateMaxLength(namaLengkap, "Nama lengkap", 100)
            ?: Validators.validatePhone(noTelepon)
            ?: Validators.validatePassword(password, required = false)
        if (err != null) {
            _uiState.update { it.copy(errorMessage = err) }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, errorMessage = null) }
            val req = UpdateUserRequest(
                namaLengkap = namaLengkap.trim(),
                noTelepon = noTelepon.trim(),
                role = role,
                statusVerifikasi = statusVerifikasi,
                password = password.takeIf { it.isNotBlank() }
            )
            when (val result = userRepository.updateUser(id, req)) {
                is Resource.Success -> {
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            successMessage = result.message.ifBlank { "Data pengguna berhasil diperbarui." }
                        )
                    }
                    onSuccess()
                    loadUsers()
                }
                is Resource.Error -> {
                    _uiState.update { it.copy(isSubmitting = false, errorMessage = result.message) }
                }
            }
        }
    }

    fun deleteUser(user: UserDto) {
        if (user.id == currentUserId) {
            _uiState.update { it.copy(errorMessage = "Tidak dapat menghapus akun Anda sendiri.") }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, errorMessage = null) }
            when (val result = userRepository.deleteUser(user.id)) {
                is Resource.Success -> {
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            successMessage = result.data.ifBlank { "Akun pengguna berhasil dihapus." }
                        )
                    }
                    loadUsers()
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
