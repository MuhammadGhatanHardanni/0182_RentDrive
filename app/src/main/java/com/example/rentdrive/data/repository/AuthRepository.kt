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

    suspend fun submitVerification(
        context: Context,
        alamat: String,
        noKtp: String,
        noSim: String,
        ktpUri: Uri?,
        simUri: Uri?
    ): Resource<UserDto> {
        val ktpPartResult = if (ktpUri != null) {
            buildImagePart(context, ktpUri, "foto_ktp")
        } else {
            Result.success(null)
        }
        if (ktpPartResult.isFailure) {
            return Resource.Error(ktpPartResult.exceptionOrNull()?.message ?: "Berkas foto KTP tidak valid.")
        }

        val simPartResult = if (simUri != null) {
            buildImagePart(context, simUri, "foto_sim")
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
        fieldName: String
    ): Result<MultipartBody.Part> = withContext(Dispatchers.IO) {
        runCatching {
            val resolver = context.contentResolver
            val mimeType = resolver.getType(uri)?.lowercase() ?: "image/jpeg"
            if (mimeType !in setOf("image/jpeg", "image/jpg", "image/png")) {
                throw IllegalArgumentException("Format foto identitas harus JPG atau PNG.")
            }

            val bytes = resolver.openInputStream(uri)?.use { it.readBytes() }
                ?: throw IllegalStateException("Tidak dapat membaca berkas gambar dari perangkat.")
            if (bytes.isEmpty()) {
                throw IllegalArgumentException("Berkas gambar kosong atau rusak.")
            }
            if (bytes.size > MAX_IMAGE_BYTES) {
                throw IllegalArgumentException("Ukuran berkas foto identitas maksimal 2 MB.")
            }

            val ext = if (mimeType == "image/png") "png" else "jpg"
            val fileName = resolveFileName(context, uri) ?: "${fieldName}.$ext"
            val body = bytes.toRequestBody(mimeType.toMediaTypeOrNull())
            MultipartBody.Part.createFormData(fieldName, fileName, body)
        }
    }

    private fun resolveFileName(context: Context, uri: Uri): String? {
        return runCatching {
            context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { c ->
                if (c.moveToFirst()) c.getString(0) else null
            }
        }.getOrNull()
    }

    suspend fun logout() {
        val refreshToken = sessionManager.getRefreshToken()
        if (refreshToken.isNotBlank()) {
            runCatching { api.logout(RefreshTokenRequest(refreshToken)) }
        }
        sessionManager.clearSession()
    }

    companion object {
        private const val MAX_IMAGE_BYTES = 2 * 1024 * 1024
    }
}
