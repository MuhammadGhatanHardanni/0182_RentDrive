package com.example.rentdrive.data.model

import com.google.gson.annotations.SerializedName

data class ReturnDto(
    @SerializedName("id") val id: Int = 0,
    @SerializedName("kode_pengembalian") val kodePengembalian: String = "",
    @SerializedName("rental_id") val rentalId: Int = 0,
    @SerializedName("kode_transaksi") val kodeTransaksi: String? = null,
    @SerializedName("nama_pelanggan") val namaPelanggan: String? = null,
    @SerializedName("merek") val merek: String? = null,
    @SerializedName("model") val model: String? = null,
    @SerializedName("nomor_polisi") val nomorPolisi: String? = null,
    @SerializedName("tanggal_mulai") val tanggalMulai: String? = null,
    @SerializedName("tanggal_selesai") val tanggalSelesai: String? = null,
    @SerializedName("total_biaya") val totalBiaya: Double = 0.0,
    @SerializedName("tanggal_kembali") val tanggalKembali: String = "",
    @SerializedName("hari_terlambat") val hariTerlambat: Int = 0,
    @SerializedName("total_denda") val totalDenda: Double = 0.0,
    @SerializedName("kondisi_kendaraan") val kondisiKendaraan: String = "",
    @SerializedName("biaya_kerusakan") val biayaKerusakan: Double = 0.0,
    @SerializedName("total_akhir") val totalAkhir: Double? = null,
    @SerializedName("created_at") val createdAt: String? = null,
    @SerializedName("updated_at") val updatedAt: String? = null
) {
    val totalBiayaAkhir: Double
        get() = totalAkhir ?: (totalBiaya + totalDenda + biayaKerusakan)

    val vehicleDisplayName: String
        get() = listOfNotNull(merek, model).joinToString(" ").ifBlank { "-" }
}

data class CreateReturnRequest(
    @SerializedName("rental_id") val rentalId: Int,
    @SerializedName("tanggal_kembali") val tanggalKembali: String,
    @SerializedName("kondisi_kendaraan") val kondisiKendaraan: String,
    @SerializedName("biaya_kerusakan") val biayaKerusakan: Double = 0.0,
    @SerializedName("status_kendaraan_baru") val statusKendaraanBaru: String
)

data class UpdateReturnRequest(
    @SerializedName("kondisi_kendaraan") val kondisiKendaraan: String,
    @SerializedName("biaya_kerusakan") val biayaKerusakan: Double = 0.0
)
