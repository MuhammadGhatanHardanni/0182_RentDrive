package com.example.rentdrive.utils

object AppConstants {
    object Roles {
        const val ADMIN = "Admin"
        const val PELANGGAN = "Pelanggan"
        val ALL = listOf(PELANGGAN, ADMIN)
    }

    object VerificationStatus {
        const val ALL_FILTER = "Semua"
        const val BELUM = "Belum Verifikasi"
        const val MENUNGGU = "Menunggu"
        const val TERVERIFIKASI = "Terverifikasi"
        const val DITOLAK = "Ditolak"

        val FILTER_OPTIONS = listOf(ALL_FILTER, MENUNGGU, TERVERIFIKASI, BELUM, DITOLAK)
        val ADMIN_DECISIONS = listOf(TERVERIFIKASI, DITOLAK)
    }

    object VehicleStatus {
        const val ALL_FILTER = "Semua"
        const val TERSEDIA = "Tersedia"
        const val DISEWA = "Disewa"
        const val PERAWATAN = "Perawatan"

        val FILTER_OPTIONS = listOf(ALL_FILTER, TERSEDIA, DISEWA, PERAWATAN)
        val FORM_OPTIONS = listOf(TERSEDIA, PERAWATAN, DISEWA)
    }

    object Transmission {
        const val OTOMATIS = "Otomatis"
        const val MANUAL = "Manual"
        val ALL = listOf(OTOMATIS, MANUAL)
    }

    object RentalStatus {
        const val ALL_FILTER = "Semua"
        const val MENUNGGU = "Menunggu Konfirmasi"
        const val DISETUJUI = "Disetujui"
        const val DITOLAK = "Ditolak"
        const val BERJALAN = "Sedang Berjalan"
        const val SELESAI = "Selesai"
        const val DIBATALKAN = "Dibatalkan"

        val FILTER_OPTIONS = listOf(
            ALL_FILTER,
            MENUNGGU,
            DISETUJUI,
            BERJALAN,
            SELESAI,
            DITOLAK,
            DIBATALKAN
        )

        val REVENUE_STATUSES = listOf(DISETUJUI, BERJALAN, SELESAI)
        val ACTIVE_CUSTOMER_STATUSES = listOf(BERJALAN, DISETUJUI, MENUNGGU)
        val DELETABLE_BY_ADMIN = listOf(DIBATALKAN, DITOLAK)
        val UPDATABLE_BY_ADMIN = listOf(MENUNGGU, DISETUJUI)
    }
}
