package com.example.rentdrive.data.model

import com.google.gson.annotations.SerializedName

data class VehicleDto(
    @SerializedName("id") val id: Int = 0,
    @SerializedName("category_id") val categoryId: Int = 0,
    @SerializedName("nama_kategori") val namaKategori: String? = null,
    @SerializedName("deskripsi_kategori") val deskripsiKategori: String? = null,
    @SerializedName("tarif_harian") val tarifHarian: Double = 0.0,
    @SerializedName("denda_per_hari") val dendaPerHari: Double = 0.0,
    @SerializedName("merek") val merek: String = "",
    @SerializedName("model") val model: String = "",
    @SerializedName("nomor_polisi") val nomorPolisi: String = "",
    @SerializedName("tahun") val tahun: Int = 2024,
    @SerializedName("transmisi") val transmisi: String = "Otomatis",
    @SerializedName("kapasitas_penumpang") val kapasitasPenumpang: Int = 5,
    @SerializedName("foto_kendaraan") val fotoKendaraan: String? = null,
    @SerializedName("status") val status: String = "Tersedia",
    @SerializedName("created_at") val createdAt: String? = null,
    @SerializedName("updated_at") val updatedAt: String? = null
) {
    val displayName: String
        get() = "$merek $model".trim()
}

data class VehicleRequest(
    @SerializedName("category_id") val categoryId: Int,
    @SerializedName("merek") val merek: String,
    @SerializedName("model") val model: String,
    @SerializedName("nomor_polisi") val nomorPolisi: String,
    @SerializedName("tahun") val tahun: Int,
    @SerializedName("transmisi") val transmisi: String,
    @SerializedName("kapasitas_penumpang") val kapasitasPenumpang: Int,
    @SerializedName("tarif_harian") val tarifHarian: Double,
    @SerializedName("foto_kendaraan") val fotoKendaraan: String?,
    @SerializedName("status") val status: String
)
