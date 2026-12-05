package com.example.rentdrive.viewmodel

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.rentdrive.data.model.UserDto
import com.example.rentdrive.data.repository.AuthRepository
import com.example.rentdrive.data.repository.Resource
import com.example.rentdrive.utils.Validators
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ProfileUiState(
    val isLoading: Boolean = false,
    val isSaving: Boolean = false,
    val isSubmittingVerification: Boolean = false,
    val profile: UserDto? = null,
    val errorMessage: String? = null,
    val successMessage: String? = null
)

class ProfileViewModel(
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProfileUiState())
    val uiState: StateFlow<ProfileUiState> = _uiState.asStateFlow()

    fun loadProfile() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            when (val result = authRepository.getProfile()) {
                is Resource.Success -> {
                    _uiState.update { it.copy(isLoading = false, profile = result.data) }
                }
                is Resource.Error -> {
                    _uiState.update { it.copy(isLoading = false, errorMessage = result.message) }
                }
            }
        }
    }

    fun updateProfile(
        namaLengkap: String,
        noTelepon: String,
        alamat: String = "",
        newPassword: String = "",
        onSuccess: () -> Unit = {}
    ) {
        val nameErr = Validators.validateRequired(namaLengkap, "Nama lengkap")
        val phoneErr = Validators.validatePhone(noTelepon)
        val passErr = Validators.validatePassword(newPassword, required = false)
        val firstErr = nameErr ?: phoneErr ?: passErr
        if (firstErr != null) {
            _uiState.update { it.copy(errorMessage = firstErr) }
            return
        }
