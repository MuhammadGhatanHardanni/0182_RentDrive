package com.example.rentdrive.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.rentdrive.data.local.SessionManager
import com.example.rentdrive.data.local.UserSession
import com.example.rentdrive.data.repository.AuthRepository
import com.example.rentdrive.data.repository.Resource
import com.example.rentdrive.utils.Validators
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AuthUiState(
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val successMessage: String? = null,
    val loginRoleSuccess: String? = null,
    val registerSuccess: Boolean = false
)

class AuthViewModel(
    private val authRepository: AuthRepository,
    private val sessionManager: SessionManager
) : ViewModel() {

    val sessionState: StateFlow<UserSession> = sessionManager.sessionState
    val sessionExpiredEvent: SharedFlow<String> = sessionManager.sessionExpiredEvent

    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    fun login(email: String, password: String) {
        val emailError = Validators.validateEmail(email)
        val passError = Validators.validatePassword(password, required = true)
        if (emailError != null || passError != null) {
            _uiState.update { it.copy(errorMessage = emailError ?: passError) }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null, successMessage = null) }
            when (val result = authRepository.login(email, password)) {
                is Resource.Success -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            loginRoleSuccess = result.data.user.role,
                            successMessage = result.message.ifBlank { "Login berhasil." }
                        )
                    }
                }
                is Resource.Error -> {
                    _uiState.update { it.copy(isLoading = false, errorMessage = result.message) }
                }
            }
        }
    }

    fun register(namaLengkap: String, email: String, noTelepon: String, password: String) {
        val nameErr = Validators.validateRequired(namaLengkap, "Nama lengkap")
            ?: Validators.validateMaxLength(namaLengkap, "Nama lengkap", 100)
        val emailErr = Validators.validateEmail(email)
        val phoneErr = Validators.validatePhone(noTelepon)
        val passErr = Validators.validatePassword(password, required = true)
        val firstErr = nameErr ?: emailErr ?: phoneErr ?: passErr
        if (firstErr != null) {
            _uiState.update { it.copy(errorMessage = firstErr) }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null, registerSuccess = false) }
            when (val result = authRepository.register(namaLengkap, email, noTelepon, password)) {
                is Resource.Success -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            registerSuccess = true,
                            successMessage = result.message.ifBlank {
                                "Registrasi berhasil. Silakan masuk menggunakan akun Anda."
                            }
                        )
                    }
                }
                is Resource.Error -> {
                    _uiState.update { it.copy(isLoading = false, errorMessage = result.message) }
                }
            }
        }
    }

    fun logout(onComplete: () -> Unit) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            authRepository.logout()
            _uiState.value = AuthUiState()
            onComplete()
        }
    }

    fun clearMessages() {
        _uiState.update {
            it.copy(
                errorMessage = null,
                successMessage = null,
                loginRoleSuccess = null,
                registerSuccess = false
            )
        }
    }
}
