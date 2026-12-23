package com.example.rentdrive.data.repository

import android.content.Context
import android.net.Uri
import com.example.rentdrive.data.local.SessionManager
import com.example.rentdrive.data.model.AuthData
import com.example.rentdrive.data.model.LoginRequest
import com.example.rentdrive.data.model.RefreshTokenRequest
import com.example.rentdrive.data.model.RegisterRequest
import com.example.rentdrive.data.model.UpdateProfileRequest
import com.example.rentdrive.data.model.UserDto
import com.example.rentdrive.data.remote.RentDriveApiService
import com.example.rentdrive.utils.DocumentFileValidator
import com.example.rentdrive.utils.Validators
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

    suspend fun submitVerification(
        context: Context,
        alamat: String,
        noKtp: String,
        noSim: String,
        ktpUri: Uri?,
        simUri: Uri?
    ): Resource<UserDto> {
        val ktpPartResult = if (ktpUri != null) {
            buildImagePart(context, ktpUri, "foto_ktp", "foto KTP")
        } else {
            Result.success(null)
        }
        if (ktpPartResult.isFailure) {
            return Resource.Error(ktpPartResult.exceptionOrNull()?.message ?: "Berkas foto KTP tidak valid.")
        }

        val simPartResult = if (simUri != null) {
            buildImagePart(context, simUri, "foto_sim", "foto SIM")
        } else {
            Result.success(null)
        }
        if (simPartResult.isFailure) {
            return Resource.Error(simPartResult.exceptionOrNull()?.message ?: "Berkas foto SIM tidak valid.")
        }

        val textMedia = "text/plain".toMediaType()
        val result = safeApiCall {
            api.submitVerification(
                alamat = alamat.trim().toRequestBody(textMedia),
                noKtp = noKtp.trim().toRequestBody(textMedia),
                noSim = noSim.trim().toRequestBody(textMedia),
                fotoKtp = ktpPartResult.getOrNull(),
                fotoSim = simPartResult.getOrNull()
            )
        }
        if (result is Resource.Success) {
            sessionManager.updateUserProfile(result.data)
        }
        return result
    }

    private suspend fun buildImagePart(
        context: Context,
        uri: Uri,
        fieldName: String,
        documentLabel: String
    ): Result<MultipartBody.Part> = withContext(Dispatchers.IO) {
        runCatching {
            val meta = DocumentFileValidator.inspect(context, uri)
            val preCheckError = Validators.validateDocumentImage(
                mimeType = meta.mimeType,
                sizeBytes = meta.sizeBytes,
                documentLabel = documentLabel
            )
            if (preCheckError != null) {
                throw IllegalArgumentException(preCheckError)
            }

            val bytes = context.contentResolver.openInputStream(uri)?.use { it.readBytes() }
                ?: throw IllegalStateException("Tidak dapat membaca berkas $documentLabel dari perangkat.")
            val actualError = Validators.validateDocumentImage(
                mimeType = meta.mimeType,
                sizeBytes = bytes.size.toLong(),
                documentLabel = documentLabel
            )
            if (actualError != null) {
                throw IllegalArgumentException(actualError)
            }

            val mimeType = meta.mimeType ?: "image/jpeg"
            val ext = if (mimeType == "image/png") "png" else "jpg"
            val fileName = meta.fileName ?: "${fieldName}.$ext"
            val body = bytes.toRequestBody(mimeType.toMediaTypeOrNull())
            MultipartBody.Part.createFormData(fieldName, fileName, body)
        }
    }

    suspend fun logout() {
        val refreshToken = sessionManager.getRefreshToken()
        if (refreshToken.isNotBlank()) {
            runCatching { api.logout(RefreshTokenRequest(refreshToken)) }
        }
        sessionManager.clearSession()
    }
}
