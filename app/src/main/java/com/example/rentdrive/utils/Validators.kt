package com.example.rentdrive.utils

object Validators {
    private val emailRegex = Regex("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")
    private val ktpRegex = Regex("^\\d{16}$")

    fun validateRequired(value: String, fieldName: String): String? =
        if (value.isBlank()) "$fieldName wajib diisi" else null

    fun validateEmail(email: String): String? = when {
        email.isBlank() -> "Alamat email wajib diisi"
        !emailRegex.matches(email.trim()) -> "Format alamat email tidak valid"
        else -> null
    }

    fun validatePassword(password: String, required: Boolean = true): String? = when {
        password.isBlank() && required -> "Kata sandi wajib diisi"
        password.isNotBlank() && password.length < 6 -> "Kata sandi minimal 6 karakter"
        else -> null
    }

    fun validatePhone(phone: String): String? {
        val cleaned = phone.trim()
        return when {
            cleaned.isBlank() -> "Nomor telepon wajib diisi"
            cleaned.length < 9 || !cleaned.all { it.isDigit() || it == '+' || it == '-' } ->
                "Format nomor telepon tidak valid"
            else -> null
        }
    }

    fun validateKtp(ktp: String): String? {
        val cleaned = ktp.trim()
        return when {
            cleaned.isBlank() -> "Nomor KTP wajib diisi"
            !ktpRegex.matches(cleaned) -> "Nomor KTP harus terdiri dari 16 digit angka"
            else -> null
        }
    }

    fun validateSim(sim: String): String? {
        val cleaned = sim.trim()
        return when {
            cleaned.isBlank() -> "Nomor SIM A wajib diisi"
            cleaned.length < 8 -> "Nomor SIM A minimal 8 karakter"
            else -> null
        }
    }

    fun validateNonNegativeNumber(raw: String, fieldName: String): String? {
        if (raw.isBlank()) return "$fieldName wajib diisi"
        val number = raw.toDoubleOrNull() ?: return "$fieldName harus berupa angka yang valid"
        return if (number < 0) "$fieldName tidak boleh bernilai negatif" else null
    }

    fun validatePositiveNumber(raw: String, fieldName: String): String? {
        if (raw.isBlank()) return "$fieldName wajib diisi"
        val number = raw.toDoubleOrNull() ?: return "$fieldName harus berupa angka yang valid"
        return if (number <= 0) "$fieldName harus lebih besar dari 0" else null
    }

    fun validateVehicleYear(raw: String): String? {
        if (raw.isBlank()) return "Tahun produksi wajib diisi"
        val year = raw.toIntOrNull() ?: return "Tahun produksi harus berupa angka"
        return if (year !in 1980..2100) "Tahun produksi harus antara 1980 hingga 2100" else null
    }

    fun validatePassengerCapacity(raw: String): String? {
        if (raw.isBlank()) return "Kapasitas penumpang wajib diisi"
        val cap = raw.toIntOrNull() ?: return "Kapasitas penumpang harus berupa angka"
        return if (cap !in 1..60) "Kapasitas penumpang harus antara 1 hingga 60" else null
    }

    fun validateRentalDateRange(startIso: String, endIso: String): String? {
        val start = Formatters.parseIsoDate(startIso)
            ?: return "Tanggal mulai sewa harus berformat YYYY-MM-DD"
        val end = Formatters.parseIsoDate(endIso)
            ?: return "Tanggal selesai sewa harus berformat YYYY-MM-DD"
        return if (end.isBefore(start)) {
            "Tanggal selesai tidak boleh lebih awal dari tanggal mulai"
        } else null
    }

    fun validateReturnDate(rentalStartIso: String, actualReturnIso: String): String? {
        val start = Formatters.parseIsoDate(rentalStartIso)
            ?: return "Tanggal mulai transaksi tidak valid"
        val actual = Formatters.parseIsoDate(actualReturnIso)
            ?: return "Tanggal pengembalian harus berformat YYYY-MM-DD"
        return if (actual.isBefore(start)) {
            "Tanggal pengembalian tidak boleh lebih awal dari tanggal mulai sewa"
        } else null
    }
}
