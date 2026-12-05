package com.example.rentdrive.data.repository

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import com.example.rentdrive.data.local.SessionManager
import com.example.rentdrive.data.model.AuthData
import com.example.rentdrive.data.model.LoginRequest
import com.example.rentdrive.data.model.RefreshTokenRequest
import com.example.rentdrive.data.model.RegisterRequest
import com.example.rentdrive.data.model.UpdateProfileRequest
import com.example.rentdrive.data.model.UserDto
import com.example.rentdrive.data.remote.RentDriveApiService
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody

class AuthRepository(
    private val api: RentDriveApiService,
    private val sessionManager: SessionManager
) {
    suspend fun login(email: String, password: String): Resource<AuthData> {
        val result = safeApiCall { api.login(LoginRequest(email.trim(), password)) }
        if (result is Resource.Success) {
            sessionManager.saveAuthSession(
                accessToken = result.data.accessToken,
                refreshToken = result.data.refreshToken,
                user = result.data.user
            )
        }
        return result
    }

    suspend fun register(
        namaLengkap: String,
        email: String,
        noTelepon: String,
        password: String
    ): Resource<UserDto> {
        return safeApiCall {
            api.register(
                RegisterRequest(
                    namaLengkap = namaLengkap.trim(),
                    email = email.trim(),
                    noTelepon = noTelepon.trim(),
                    password = password
                )
            )
        }
    }

    suspend fun getProfile(): Resource<UserDto> {
        val result = safeApiCall { api.getProfile() }
        if (result is Resource.Success) {
            sessionManager.updateUserProfile(result.data)
        }
        return result
    }

    suspend fun updateProfile(
        namaLengkap: String,
        noTelepon: String,
        alamat: String? = null,
        newPassword: String? = null
    ): Resource<UserDto> {
        val result = safeApiCall {
            api.updateProfile(
                UpdateProfileRequest(
                    namaLengkap = namaLengkap.trim(),
                    noTelepon = noTelepon.trim(),
                    alamat = alamat?.trim(),
                    password = newPassword?.takeIf { it.isNotBlank() }
                )
            )
        }
        if (result is Resource.Success) {
            sessionManager.updateUserProfile(result.data)
        }
        return result
    }
