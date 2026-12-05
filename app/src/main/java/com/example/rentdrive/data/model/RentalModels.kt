package com.example.rentdrive.data.model

import com.google.gson.annotations.SerializedName

data class RentalDto(
    @SerializedName("id") val id: Int = 0,
    @SerializedName("kode_transaksi") val kodeTransaksi: String = "",
    @SerializedName("user_id") val userId: Int = 0,
    @SerializedName("nama_pelanggan") val namaPelanggan: String? = null,
    @SerializedName("email_pelanggan") val emailPelanggan: String? = null,
    @SerializedName("no_telepon_pelanggan") val noTeleponPelanggan: String? = null,
    @SerializedName("alamat_pelanggan") val alamatPelanggan: String? = null,
    @SerializedName("no_ktp_pelanggan") val noKtpPelanggan: String? = null,
    @SerializedName("no_sim_pelanggan") val noSimPelanggan: String? = null,
    @SerializedName("status_verifikasi_pelanggan") val statusVerifikasiPelanggan: String? = null,
    @SerializedName("vehicle_id") val vehicleId: Int = 0,
    @SerializedName("merek") val merek: String? = null,
    @SerializedName("model") val model: String? = null,
    @SerializedName("nomor_polisi") val nomorPolisi: String? = null,
    @SerializedName("nama_kategori") val namaKategori: String? = null,
    @SerializedName("tarif_harian") val tarifHarian: Double = 0.0,
    @SerializedName("denda_per_hari") val dendaPerHari: Double = 0.0,
    @SerializedName("tanggal_mulai") val tanggalMulai: String = "",
    @SerializedName("tanggal_selesai") val tanggalSelesai: String = "",
    @SerializedName("total_biaya") val totalBiaya: Double = 0.0,
    @SerializedName("catatan") val catatan: String? = null,
    @SerializedName("status_sewa") val statusSewa: String = "Menunggu Konfirmasi",
    @SerializedName("return_detail") val returnDetail: ReturnDto? = null,
    @SerializedName("created_at") val createdAt: String? = null,
    @SerializedName("updated_at") val updatedAt: String? = null
) {
    val vehicleDisplayName: String
        get() = listOfNotNull(merek, model).joinToString(" ").ifBlank { "Unit #$vehicleId" }

    val totalAkhir: Double
        get() = returnDetail?.let { totalBiaya + it.totalDenda + it.biayaKerusakan } ?: totalBiaya
}

data class CreateRentalRequest(
    @SerializedName("vehicle_id") val vehicleId: Int,
    @SerializedName("tanggal_mulai") val tanggalMulai: String,
    @SerializedName("tanggal_selesai") val tanggalSelesai: String,
    @SerializedName("catatan") val catatan: String? = null
)

data class UpdateRentalStatusRequest(
    @SerializedName("status_sewa") val statusSewa: String
)
