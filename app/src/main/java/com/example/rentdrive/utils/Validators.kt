package com.example.rentdrive.utils

import java.time.LocalDate
import java.time.temporal.ChronoUnit

object Validators {
    private val emailRegex = Regex("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")
    private val ktpRegex = Regex("^\\d{16}$")
    private val simRegex = Regex("^[A-Za-z0-9\\-\\s]{8,20}$")
    private val licensePlateRegex = Regex("^[A-Z]{1,2}\\s?\\d{1,4}(\\s?[A-Z]{1,3})?$")
    private val genericGoodConditionNotes = setOf(
        "baik", "bagus", "normal", "aman", "mulus", "tanpa kerusakan", "baik, tidak ada kerusakan", "-"
    )

    const val MAX_RENTAL_DAYS = 60L
    const val MAX_DOCUMENT_IMAGE_BYTES = 2L * 1024L * 1024L
    private val allowedDocumentMimeTypes = setOf("image/jpeg", "image/jpg", "image/png")

    fun validateRequired(value: String, fieldName: String): String? =
        if (value.isBlank()) "$fieldName wajib diisi" else null

    fun validateMaxLength(value: String, fieldName: String, maxLength: Int): String? =
        if (value.trim().length > maxLength) "$fieldName maksimal $maxLength karakter" else null

    fun validateEmail(email: String): String? {
        val cleaned = email.trim()
        return when {
            cleaned.isBlank() -> "Alamat email wajib diisi"
            cleaned.length > 100 -> "Alamat email maksimal 100 karakter"
            !emailRegex.matches(cleaned) -> "Format alamat email tidak valid"
            else -> null
        }
    }

    fun validatePassword(password: String, required: Boolean = true): String? = when {
        password.isBlank() && required -> "Kata sandi wajib diisi"
        password.isNotBlank() && password.length < 6 -> "Kata sandi minimal 6 karakter"
        password.length > 72 -> "Kata sandi maksimal 72 karakter"
        else -> null
    }

    fun validatePasswordConfirmation(password: String, confirmPassword: String): String? = when {
        confirmPassword.isBlank() -> "Konfirmasi kata sandi wajib diisi"
        confirmPassword != password -> "Konfirmasi kata sandi tidak cocok"
        else -> null
    }

    fun validatePhone(phone: String): String? {
        val cleaned = phone.trim()
        if (cleaned.isBlank()) return "Nomor telepon wajib diisi"
        val normalized = cleaned.replace(" ", "").replace("-", "")
        val hasValidPrefix = normalized.startsWith("0") ||
            normalized.startsWith("+62") ||
            normalized.startsWith("62")
        val digitsOnly = normalized.removePrefix("+")
        return when {
            !digitsOnly.all(Char::isDigit) || !hasValidPrefix ->
                "Format nomor telepon tidak valid (gunakan awalan 08 atau +62)"
            digitsOnly.length !in 10..15 ->
                "Nomor telepon harus terdiri dari 10 hingga 15 digit"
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
            cleaned.length !in 8..20 -> "Nomor SIM A harus terdiri dari 8 hingga 20 karakter"
            !simRegex.matches(cleaned) -> "Nomor SIM A hanya boleh berisi huruf, angka, spasi, atau tanda hubung"
            else -> null
        }
    }

    fun normalizeLicensePlate(plate: String): String =
        plate.trim().uppercase().replace(Regex("\\s+"), " ")

    fun validateLicensePlate(plate: String): String? {
        val normalized = normalizeLicensePlate(plate)
        return when {
            normalized.isBlank() -> "Nomor polisi wajib diisi"
            normalized.length > 15 -> "Nomor polisi maksimal 15 karakter"
            !licensePlateRegex.matches(normalized) ->
                "Format nomor polisi tidak valid (contoh: AB 1234 XY)"
            else -> null
        }
    }

    fun validateOptionalImageUrl(url: String): String? {
        val cleaned = url.trim()
        if (cleaned.isBlank()) return null
        return when {
            cleaned.length > 255 -> "URL foto maksimal 255 karakter"
            cleaned.any(Char::isWhitespace) ||
                (!cleaned.startsWith("http://") && !cleaned.startsWith("https://")) ->
                "URL foto harus diawali http:// atau https:// tanpa spasi"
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

    fun validateRentalDateRange(
        startIso: String,
        endIso: String,
        allowPastDate: Boolean = false,
        maxDays: Long = MAX_RENTAL_DAYS,
        today: LocalDate = LocalDate.now()
    ): String? {
        val start = Formatters.parseIsoDate(startIso)
            ?: return "Tanggal mulai sewa harus berformat YYYY-MM-DD"
        val end = Formatters.parseIsoDate(endIso)
            ?: return "Tanggal selesai sewa harus berformat YYYY-MM-DD"
        if (!allowPastDate && start.isBefore(today)) {
            return "Tanggal mulai sewa tidak boleh lebih awal dari hari ini"
        }
        if (end.isBefore(start)) {
            return "Tanggal selesai tidak boleh lebih awal dari tanggal mulai"
        }
        val duration = ChronoUnit.DAYS.between(start, end).coerceAtLeast(1L)
        if (duration > maxDays) {
            return "Durasi penyewaan maksimal $maxDays hari per transaksi"
        }
        return null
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

    fun validateDamageCondition(damageCostRaw: String, conditionNote: String): String? {
        val cost = damageCostRaw.trim().ifBlank { "0" }.toDoubleOrNull() ?: return null
        if (cost <= 0.0) return null
        val cleaned = conditionNote.trim().lowercase()
        return if (cleaned.length < 5 || cleaned in genericGoodConditionNotes) {
            "Jika terdapat biaya kerusakan, jelaskan detail kerusakan pada catatan kondisi kendaraan"
        } else null
    }

    fun validateDocumentImage(
        mimeType: String?,
        sizeBytes: Long?,
        documentLabel: String
    ): String? {
        val normalizedMime = mimeType?.trim()?.lowercase()
        if (normalizedMime.isNullOrBlank() || normalizedMime !in allowedDocumentMimeTypes) {
            return "Format $documentLabel harus berupa JPG atau PNG"
        }
        if (sizeBytes != null && sizeBytes <= 0L) {
            return "Berkas $documentLabel kosong atau rusak"
        }
        if (sizeBytes != null && sizeBytes > MAX_DOCUMENT_IMAGE_BYTES) {
            return "Ukuran $documentLabel maksimal 2 MB"
        }
        return null
    }

    fun formatFileSizeReadable(sizeBytes: Long): String {
        if (sizeBytes <= 0L) return "0 B"
        val kb = sizeBytes / 1024.0
        if (kb < 1024.0) return "${kb.toInt().coerceAtLeast(1)} KB"
        val mb = kb / 1024.0
        return String.format(java.util.Locale.forLanguageTag("id-ID"), "%.2f MB", mb)
    }
}
