package com.example.rentdrive.data.model

import com.example.rentdrive.utils.AppConstants
import com.google.gson.annotations.SerializedName

data class UserDto(
    @SerializedName("id") val id: Int = 0,
    @SerializedName("nama_lengkap") val namaLengkap: String = "",
    @SerializedName("email") val email: String = "",
    @SerializedName("no_telepon") val noTelepon: String = "",
    @SerializedName("alamat") val alamat: String? = null,
    @SerializedName("no_ktp") val noKtp: String? = null,
    @SerializedName("no_sim") val noSim: String? = null,
    @SerializedName("foto_ktp") val fotoKtp: String? = null,
    @SerializedName("foto_sim") val fotoSim: String? = null,
    @SerializedName("status_verifikasi") val statusVerifikasi: String = AppConstants.VerificationStatus.BELUM,
    @SerializedName("role") val role: String = "Pelanggan",
    @SerializedName("created_at") val createdAt: String? = null,
    @SerializedName("updated_at") val updatedAt: String? = null
) {
    val isVerified: Boolean
        get() = statusVerifikasi.equals(AppConstants.VerificationStatus.TERVERIFIKASI, ignoreCase = true)

    fun ktpDocumentUrl(baseUrl: String): String? {
        if (fotoKtp.isNullOrBlank()) return null
        val root = baseUrl.trimEnd('/')
        return "$root/users/$id/documents/ktp"
    }

    fun simDocumentUrl(baseUrl: String): String? {
        if (fotoSim.isNullOrBlank()) return null
        val root = baseUrl.trimEnd('/')
        return "$root/users/$id/documents/sim"
    }
}

data class UpdateProfileRequest(
    @SerializedName("nama_lengkap") val namaLengkap: String,
    @SerializedName("no_telepon") val noTelepon: String,
    @SerializedName("alamat") val alamat: String? = null,
    @SerializedName("password") val password: String? = null
)

data class CreateUserRequest(
    @SerializedName("nama_lengkap") val namaLengkap: String,
    @SerializedName("email") val email: String,
    @SerializedName("no_telepon") val noTelepon: String,
    @SerializedName("password") val password: String,
    @SerializedName("role") val role: String,
    @SerializedName("alamat") val alamat: String? = null,
    @SerializedName("no_ktp") val noKtp: String? = null,
    @SerializedName("no_sim") val noSim: String? = null,
    @SerializedName("status_verifikasi") val statusVerifikasi: String? = null
)

data class UpdateUserRequest(
    @SerializedName("nama_lengkap") val namaLengkap: String,
    @SerializedName("no_telepon") val noTelepon: String,
    @SerializedName("role") val role: String,
    @SerializedName("alamat") val alamat: String? = null,
    @SerializedName("no_ktp") val noKtp: String? = null,
    @SerializedName("no_sim") val noSim: String? = null,
    @SerializedName("status_verifikasi") val statusVerifikasi: String? = null,
    @SerializedName("password") val password: String? = null
)

data class VerifyUserRequest(
    @SerializedName("status_verifikasi") val statusVerifikasi: String
)
