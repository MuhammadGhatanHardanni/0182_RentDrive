package com.example.rentdrive.data.model

import com.google.gson.annotations.SerializedName

data class CategoryDto(
    @SerializedName("id") val id: Int = 0,
    @SerializedName("nama_kategori") val namaKategori: String = "",
    @SerializedName("deskripsi") val deskripsi: String? = null,
    @SerializedName("denda_per_hari") val dendaPerHari: Double = 0.0,
    @SerializedName("jumlah_unit") val jumlahUnit: Int? = null,
    @SerializedName("created_at") val createdAt: String? = null,
    @SerializedName("updated_at") val updatedAt: String? = null
)

data class CategoryRequest(
    @SerializedName("nama_kategori") val namaKategori: String,
    @SerializedName("deskripsi") val deskripsi: String?,
    @SerializedName("denda_per_hari") val dendaPerHari: Double
)
