package com.example.rentdrive.data.repository

import com.example.rentdrive.data.model.ApiResponse
import com.google.gson.Gson
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import retrofit2.Response
import java.io.IOException
import java.net.ConnectException
import java.net.SocketTimeoutException
import java.net.UnknownHostException

sealed class Resource<out T> {
    data class Success<T>(val data: T, val message: String = "") : Resource<T>()
    data class Error(val message: String, val code: Int? = null) : Resource<Nothing>()
}

private val errorGson = Gson()

suspend fun <T> safeApiCall(
    apiCall: suspend () -> Response<ApiResponse<T>>
): Resource<T> = withContext(Dispatchers.IO) {
    try {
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
            val parsedError = parseErrorMessage(response.errorBody()?.string())
            Resource.Error(
                parsedError ?: mapHttpError(response.code()),
                response.code()
            )
        }
    } catch (_: SocketTimeoutException) {
        Resource.Error("Batas waktu koneksi habis. Periksa koneksi internet atau status server.")
    } catch (_: ConnectException) {
        Resource.Error("Tidak dapat terhubung ke server RentDrive. Pastikan layanan backend aktif.")
    } catch (_: UnknownHostException) {
        Resource.Error("Koneksi jaringan tidak tersedia. Periksa Wi-Fi atau data seluler Anda.")
    } catch (_: IOException) {
        Resource.Error("Terjadi gangguan koneksi jaringan. Silakan coba lagi.")
    } catch (e: Exception) {
        Resource.Error(e.localizedMessage ?: "Terjadi kesalahan tak terduga.")
    }
}

suspend fun safeUnitApiCall(
    apiCall: suspend () -> Response<ApiResponse<Any>>
): Resource<String> = withContext(Dispatchers.IO) {
    try {
        val response = apiCall()
        if (response.isSuccessful) {
            val body = response.body()
            if (body == null || body.success) {
                Resource.Success(body?.message ?: "Operasi berhasil.")
            } else {
                Resource.Error(body.message.ifBlank { "Operasi gagal diproses." }, response.code())
            }
        } else {
            val parsedError = parseErrorMessage(response.errorBody()?.string())
            Resource.Error(parsedError ?: mapHttpError(response.code()), response.code())
        }
    } catch (_: SocketTimeoutException) {
        Resource.Error("Batas waktu koneksi habis. Periksa koneksi internet atau status server.")
    } catch (_: ConnectException) {
        Resource.Error("Tidak dapat terhubung ke server RentDrive. Pastikan layanan backend aktif.")
    } catch (_: UnknownHostException) {
        Resource.Error("Koneksi jaringan tidak tersedia. Periksa Wi-Fi atau data seluler Anda.")
    } catch (_: IOException) {
        Resource.Error("Terjadi gangguan koneksi jaringan. Silakan coba lagi.")
    } catch (e: Exception) {
        Resource.Error(e.localizedMessage ?: "Terjadi kesalahan tak terduga.")
    }
}

private fun parseErrorMessage(rawJson: String?): String? {
    if (rawJson.isNullOrBlank()) return null
    return runCatching {
        val parsed = errorGson.fromJson(rawJson, ApiResponse::class.java)
        val firstFieldError = parsed.errors?.values?.flatten()?.firstOrNull()
        firstFieldError ?: parsed.message.ifBlank { null }
    }.getOrNull()
}

private fun mapHttpError(code: Int): String = when (code) {
    400 -> "Data masukan tidak valid. Periksa kembali formulir Anda."
    401 -> "Sesi tidak valid atau kredensial salah. Silakan masuk kembali."
    403 -> "Anda tidak memiliki hak akses untuk melakukan tindakan ini."
    404 -> "Data yang diminta tidak ditemukan."
    409 -> "Data bertabrakan dengan data yang sudah ada di sistem."
    in 500..599 -> "Terjadi kesalahan pada server. Silakan coba beberapa saat lagi."
    else -> "Permintaan gagal diproses (kode HTTP $code)."
}
