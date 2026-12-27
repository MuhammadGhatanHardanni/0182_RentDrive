package com.example.rentdrive.data.repository

import com.example.rentdrive.data.model.ApiResponse
import com.google.gson.Gson
import com.google.gson.JsonSyntaxException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import retrofit2.Response
import java.io.IOException
import java.net.ConnectException
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import javax.net.ssl.SSLHandshakeException

sealed class Resource<out T> {
    data class Success<T>(val data: T, val message: String = "") : Resource<T>()
    data class Error(val message: String, val code: Int? = null) : Resource<Nothing>()
}

private val errorGson = Gson()

suspend fun <T> safeApiCall(
    apiCall: suspend () -> Response<ApiResponse<T>>
): Resource<T> = withContext(Dispatchers.IO) {
    executeSafely {
        val response = apiCall()
        if (response.isSuccessful) {
            val body = response.body()
            if (body != null && body.success && body.data != null) {
                Resource.Success(body.data, body.message)
            } else {
                Resource.Error(
                    body?.message?.ifBlank { null } ?: "Respons server tidak valid.",
                    response.code()
                )
            }
        } else {
            val parsedError = parseApiErrorMessage(response.errorBody()?.string())
            Resource.Error(
                parsedError ?: mapHttpError(response.code()),
                response.code()
            )
        }
    }
}

suspend fun safeUnitApiCall(
    apiCall: suspend () -> Response<ApiResponse<Any>>
): Resource<String> = withContext(Dispatchers.IO) {
    executeSafely {
        val response = apiCall()
        if (response.isSuccessful) {
            val body = response.body()
            if (body == null || body.success) {
                Resource.Success(body?.message ?: "Operasi berhasil.")
            } else {
                Resource.Error(body.message.ifBlank { "Operasi gagal diproses." }, response.code())
            }
        } else {
            val parsedError = parseApiErrorMessage(response.errorBody()?.string())
            Resource.Error(parsedError ?: mapHttpError(response.code()), response.code())
        }
    }
}

private inline fun <T> executeSafely(block: () -> Resource<T>): Resource<T> {
    return try {
        block()
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Resource.Error(mapNetworkException(e))
    }
}

internal fun mapNetworkException(throwable: Throwable): String = when (throwable) {
    is SocketTimeoutException ->
        "Batas waktu koneksi habis. Periksa koneksi internet atau status server."
    is ConnectException ->
        "Tidak dapat terhubung ke server RentDrive. Pastikan layanan backend aktif."
    is UnknownHostException ->
        "Koneksi jaringan tidak tersedia. Periksa Wi-Fi atau data seluler Anda."
    is SSLHandshakeException ->
        "Koneksi aman (SSL) ke server gagal diverifikasi. Periksa tanggal perangkat atau jaringan Anda."
    is JsonSyntaxException ->
        "Format respons dari server tidak dapat dibaca oleh aplikasi."
    is IOException ->
        "Terjadi gangguan koneksi jaringan. Silakan coba lagi."
    else ->
        throwable.localizedMessage?.takeIf { it.isNotBlank() } ?: "Terjadi kesalahan tak terduga."
}

internal fun parseApiErrorMessage(rawJson: String?): String? {
    if (rawJson.isNullOrBlank()) return null
    return runCatching {
        val parsed = errorGson.fromJson(rawJson, ApiResponse::class.java)
        val firstFieldError = parsed?.errors?.values?.flatten()?.firstOrNull { it.isNotBlank() }
        firstFieldError ?: parsed?.message?.ifBlank { null }
    }.getOrNull()
}

internal fun mapHttpError(code: Int): String = when (code) {
    400 -> "Data masukan tidak valid. Periksa kembali formulir Anda."
    401 -> "Sesi tidak valid atau kredensial salah. Silakan masuk kembali."
    403 -> "Anda tidak memiliki hak akses untuk melakukan tindakan ini."
    404 -> "Data yang diminta tidak ditemukan."
    409 -> "Data bertabrakan dengan data yang sudah ada di sistem."
    413 -> "Ukuran berkas yang diunggah melebihi batas maksimal server (2 MB)."
    422 -> "Data tidak dapat diproses karena melanggar aturan validasi."
    429 -> "Terlalu banyak permintaan dalam waktu singkat. Coba lagi sebentar lagi."
    in 500..599 -> "Terjadi kesalahan pada server. Silakan coba beberapa saat lagi."
    else -> "Permintaan gagal diproses (kode HTTP $code)."
}
