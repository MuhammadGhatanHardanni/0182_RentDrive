package com.example.rentdrive

import com.example.rentdrive.data.model.ReturnDto
import com.example.rentdrive.utils.Formatters
import com.example.rentdrive.utils.Validators
import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class FormattersAndValidatorsTest {

    @Test
    fun calculateRentalDays_sameDay_returnsMinimumOneDay() {
        // Sesuai REQ-35: max(1, selisihHari)
        assertEquals(1, Formatters.calculateRentalDays("2026-12-05", "2026-12-05"))
    }

    @Test
    fun calculateRentalDays_multiDay_returnsCorrectDaysAndCost() {
        assertEquals(3, Formatters.calculateRentalDays("2026-12-05", "2026-12-08"))
        assertEquals(1_200_000.0, Formatters.calculateEstimatedCost("2026-12-05", "2026-12-08", 400_000.0), 0.01)
    }

    @Test
    fun calculateLateDays_onTimeOrEarly_returnsZero() {
        // Sesuai REQ-47: tepat waktu atau lebih awal -> 0 hari, denda Rp 0
        assertEquals(0, Formatters.calculateLateDays("2026-12-08", "2026-12-08"))
        assertEquals(0, Formatters.calculateLateDays("2026-12-08", "2026-12-07"))
        assertEquals(0.0, Formatters.calculateLateFee(0, 150_000.0), 0.01)
    }

    @Test
    fun calculateLateDays_overdue_returnsPositiveDaysAndLateFee() {
        // Sesuai REQ-46: selisih positif * denda harian
        val lateDays = Formatters.calculateLateDays("2026-12-08", "2026-12-10")
        assertEquals(2, lateDays)
        assertEquals(300_000.0, Formatters.calculateLateFee(lateDays, 150_000.0), 0.01)
    }

    @Test
    fun validators_validateEmailPasswordKtpSimAndNumbers() {
        val referenceToday = LocalDate.of(2026, 12, 8)

        assertNull(Validators.validateEmail("pelanggan@rentdrive.id"))
        assertNotNull(Validators.validateEmail("bukan-email"))
        assertNull(Validators.validatePassword("rahasia123", required = true))
        assertNotNull(Validators.validatePassword("12345", required = true))

        // Validasi KTP (16 digit angka) & SIM (REQ-10/REQ-11)
        assertNull(Validators.validateKtp("3404071205010001"))
        assertNotNull(Validators.validateKtp("12345"))
        assertNotNull(Validators.validateKtp("340407120501000A"))
        assertNull(Validators.validateSim("SIM-A-0123456789"))
        assertNotNull(Validators.validateSim("123"))
        assertNotNull(Validators.validateSim("SIM@INVALID#123"))

        // Validasi tarif harian (> 0) dan biaya kerusakan/denda (>= 0)
        assertNull(Validators.validatePositiveNumber("350000", "Tarif Harian"))
        assertNotNull(Validators.validatePositiveNumber("0", "Tarif Harian"))
        assertNotNull(Validators.validatePositiveNumber("-100", "Tarif Harian"))
        assertNull(Validators.validateNonNegativeNumber("0", "Biaya Kerusakan"))
        assertNull(Validators.validateNonNegativeNumber("250000", "Biaya Kerusakan"))
        assertNotNull(Validators.validateNonNegativeNumber("-100", "Biaya Kerusakan"))

        // Validasi rentang tanggal sewa & pengembalian
        assertNotNull(Validators.validateRentalDateRange("2026-12-10", "2026-12-08", today = referenceToday))
        assertNull(Validators.validateRentalDateRange("2026-12-08", "2026-12-10", today = referenceToday))
        assertNotNull(Validators.validateReturnDate("2026-12-08", "2026-12-07"))
        assertNull(Validators.validateReturnDate("2026-12-08", "2026-12-08"))
    }

    @Test
    fun validators_validateLicensePlateAndNormalize() {
        assertEquals("AB 1024 RD", Validators.normalizeLicensePlate("  ab   1024  rd "))
        assertNull(Validators.validateLicensePlate("AB 1024 RD"))
        assertNull(Validators.validateLicensePlate("b 9999 xyz"))
        assertNull(Validators.validateLicensePlate("D 1234"))
        assertNotNull(Validators.validateLicensePlate(""))
        assertNotNull(Validators.validateLicensePlate("1234 ABCD"))
        assertNotNull(Validators.validateLicensePlate("ABC 12345 XY"))
    }

    @Test
    fun validators_validateIndonesianPhoneFormats() {
        assertNull(Validators.validatePhone("081234567890"))
        assertNull(Validators.validatePhone("+62 812-3456-7890"))
        assertNull(Validators.validatePhone("6285678901234"))
        assertNotNull(Validators.validatePhone("1234567890"))
        assertNotNull(Validators.validatePhone("08123"))
        assertNotNull(Validators.validatePhone("0812ABCD5678"))
    }

    @Test
    fun validators_validateRentalPastDateAndMaxDuration() {
        val referenceToday = LocalDate.of(2026, 12, 21)

        // Tanggal mulai di masa lalu harus ditolak secara default
        assertNotNull(Validators.validateRentalDateRange("2026-12-20", "2026-12-22", today = referenceToday))
        // Hari ini valid
        assertNull(Validators.validateRentalDateRange("2026-12-21", "2026-12-24", today = referenceToday))
        // Durasi melebihi batas maksimal 60 hari ditolak
        assertNotNull(Validators.validateRentalDateRange("2026-12-21", "2027-03-01", today = referenceToday))
    }

    @Test
    fun validators_validateDamageConditionAndOptionalImageUrl() {
        // Tanpa biaya kerusakan -> catatan "Baik" diperbolehkan
        assertNull(Validators.validateDamageCondition("0", "Baik"))
        // Ada biaya kerusakan -> catatan generik "Baik", default bawaan, atau terlalu singkat ditolak
        assertNotNull(Validators.validateDamageCondition("250000", "Baik"))
        assertNotNull(Validators.validateDamageCondition("250000", "Baik, tidak ada kerusakan"))
        assertNotNull(Validators.validateDamageCondition("250000", "lec"))
        // Ada biaya kerusakan + rincian jelas -> valid
        assertNull(Validators.validateDamageCondition("250000", "Bemper depan kiri tergores"))

        // Konfirmasi kata sandi
        assertNotNull(Validators.validatePasswordConfirmation("rahasia123", ""))
        assertNotNull(Validators.validatePasswordConfirmation("rahasia123", "rahasia124"))
        assertNull(Validators.validatePasswordConfirmation("rahasia123", "rahasia123"))

        // URL foto opsional
        assertNull(Validators.validateOptionalImageUrl(""))
        assertNull(Validators.validateOptionalImageUrl("https://cdn.rentdrive.id/brio.jpg"))
        assertNotNull(Validators.validateOptionalImageUrl("ftp://invalid.url/car.jpg"))
        assertNotNull(Validators.validateOptionalImageUrl("https://cdn.rentdrive.id/brio rs.jpg"))
    }

    @Test
    fun validators_validateDocumentImageMimeAndSizeLimit() {
        val exactLimit = Validators.MAX_DOCUMENT_IMAGE_BYTES

        // Format JPG & PNG dengan ukuran <= 2 MB harus valid
        assertNull(Validators.validateDocumentImage("image/jpeg", 512_000L, "foto KTP"))
        assertNull(Validators.validateDocumentImage("image/png", exactLimit, "foto SIM"))
        assertNull(Validators.validateDocumentImage("IMAGE/JPG", null, "foto KTP"))

        // Format selain JPG/PNG ditolak
        assertNotNull(Validators.validateDocumentImage("image/webp", 100_000L, "foto KTP"))
        assertNotNull(Validators.validateDocumentImage("application/pdf", 100_000L, "foto SIM"))
        assertNotNull(Validators.validateDocumentImage(null, 100_000L, "foto KTP"))

        // Berkas kosong atau melebihi batas 2 MB ditolak
        assertNotNull(Validators.validateDocumentImage("image/jpeg", 0L, "foto KTP"))
        assertNotNull(Validators.validateDocumentImage("image/png", exactLimit + 1L, "foto SIM"))

        // Pemformatan ukuran berkas ramah pengguna
        assertEquals("0 B", Validators.formatFileSizeReadable(0L))
        assertEquals("500 KB", Validators.formatFileSizeReadable(500L * 1024L))
        assertEquals("1,50 MB", Validators.formatFileSizeReadable((1.5 * 1024 * 1024).toLong()))
    }

    @Test
    fun returnDto_totalBiayaAkhir_includesDamageCost() {
        val dto = ReturnDto(
            id = 1,
            kodePengembalian = "RET-20261208-001",
            rentalId = 10,
            tanggalKembali = "2026-12-10",
            hariTerlambat = 2,
            totalDenda = 200_000.0,
            biayaKerusakan = 350_000.0,
            kondisiKendaraan = "Bemper depan tergores",
            totalBiaya = 900_000.0
        )
        // Total akhir = 900.000 + 200.000 + 350.000 = 1.450.000 (REQ-46 & REQ-48)
        assertEquals(1_450_000.0, dto.totalBiayaAkhir, 0.01)
    }

    @Test
    fun formatters_displayDateRangeEllipsisAndCancelEligibility() {
        assertEquals("Rp 450.000", Formatters.formatRupiah(450_000.0))
        assertEquals("29/12/2026", Formatters.formatDisplayDate("2026-12-29"))
        assertEquals("29/12/2026 s.d. 01/01/2027", Formatters.formatDateRangeDisplay("2026-12-29", "2027-01-01"))
        assertEquals("tidak-valid", Formatters.formatDisplayDate("tidak-valid"))

        // Truncate teks panjang untuk PDF agar tidak keluar margin
        assertEquals("-", Formatters.truncateWithEllipsis("   ", 20))
        assertEquals("Bemper lecet", Formatters.truncateWithEllipsis("Bemper   lecet", 20))
        assertEquals("Bemper de…", Formatters.truncateWithEllipsis("Bemper depan kanan lecet", 10))

        // REQ-42: Pembatalan hanya sebelum hari mulai & status Menunggu Konfirmasi
        val today = LocalDate.of(2026, 12, 29)
        assertEquals(true, Formatters.canCancelRental("Menunggu Konfirmasi", "2026-12-30", today))
        assertEquals(false, Formatters.canCancelRental("Menunggu Konfirmasi", "2026-12-29", today))
        assertEquals(false, Formatters.canCancelRental("Sedang Berjalan", "2026-12-30", today))
    }
}
