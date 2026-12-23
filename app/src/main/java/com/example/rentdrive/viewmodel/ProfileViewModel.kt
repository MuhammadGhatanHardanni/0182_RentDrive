package com.example.rentdrive.viewmodel

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.rentdrive.data.model.UserDto
import com.example.rentdrive.data.repository.AuthRepository
import com.example.rentdrive.data.repository.Resource
import com.example.rentdrive.utils.DocumentFileValidator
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
            ?: Validators.validateMaxLength(namaLengkap, "Nama lengkap", 100)
        val phoneErr = Validators.validatePhone(noTelepon)
        val passErr = Validators.validatePassword(newPassword, required = false)
        val firstErr = nameErr ?: phoneErr ?: passErr
        if (firstErr != null) {
            _uiState.update { it.copy(errorMessage = firstErr) }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true, errorMessage = null, successMessage = null) }
            when (
                val result = authRepository.updateProfile(
                    namaLengkap = namaLengkap,
                    noTelepon = noTelepon,
                    alamat = alamat,
                    newPassword = newPassword
                )
            ) {
                is Resource.Success -> {
                    _uiState.update {
                        it.copy(
                            isSaving = false,
                            profile = result.data,
                            successMessage = result.message.ifBlank { "Profil berhasil diperbarui." }
                        )
                    }
                    onSuccess()
                }
                is Resource.Error -> {
                    _uiState.update { it.copy(isSaving = false, errorMessage = result.message) }
                }
            }
        }
    }

    fun submitVerification(
        context: Context,
        alamat: String,
        noKtp: String,
        noSim: String,
        ktpUri: Uri?,
        simUri: Uri?,
        onSuccess: () -> Unit = {}
    ) {
        val current = _uiState.value.profile
        val err = Validators.validateRequired(alamat, "Alamat domisili")
            ?: Validators.validateKtp(noKtp)
            ?: Validators.validateSim(noSim)
            ?: (if (ktpUri == null && current?.fotoKtp.isNullOrBlank()) "Foto KTP wajib dipilih terlebih dahulu" else null)
            ?: (if (simUri == null && current?.fotoSim.isNullOrBlank()) "Foto SIM A wajib dipilih terlebih dahulu" else null)
            ?: ktpUri?.let { DocumentFileValidator.validateUri(context, it, "foto KTP") }
            ?: simUri?.let { DocumentFileValidator.validateUri(context, it, "foto SIM") }

        if (err != null) {
            _uiState.update { it.copy(errorMessage = err) }
            return
        }

        viewModelScope.launch {
            _uiState.update {
                it.copy(isSubmittingVerification = true, errorMessage = null, successMessage = null)
            }
            when (
                val result = authRepository.submitVerification(
                    context = context,
                    alamat = alamat,
                    noKtp = noKtp,
                    noSim = noSim,
                    ktpUri = ktpUri,
                    simUri = simUri
                )
            ) {
                is Resource.Success -> {
                    _uiState.update {
                        it.copy(
                            isSubmittingVerification = false,
                            profile = result.data,
                            successMessage = result.message.ifBlank {
                                "Dokumen verifikasi berhasil dikirim dan menunggu persetujuan Admin."
                            }
                        )
                    }
                    onSuccess()
                }
                is Resource.Error -> {
                    _uiState.update {
                        it.copy(isSubmittingVerification = false, errorMessage = result.message)
                    }
                }
            }
        }
    }

    fun clearMessages() {
        _uiState.update { it.copy(errorMessage = null, successMessage = null) }
    }
}
