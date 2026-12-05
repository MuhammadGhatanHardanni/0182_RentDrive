package com.example.rentdrive

import com.example.rentdrive.data.model.ReturnDto
import com.example.rentdrive.utils.Formatters
import com.example.rentdrive.utils.Validators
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

        // Validasi tarif harian (> 0) dan biaya kerusakan/denda (>= 0)
        assertNull(Validators.validatePositiveNumber("350000", "Tarif Harian"))
        assertNotNull(Validators.validatePositiveNumber("0", "Tarif Harian"))
        assertNotNull(Validators.validatePositiveNumber("-100", "Tarif Harian"))
        assertNull(Validators.validateNonNegativeNumber("0", "Biaya Kerusakan"))
        assertNull(Validators.validateNonNegativeNumber("250000", "Biaya Kerusakan"))
        assertNotNull(Validators.validateNonNegativeNumber("-100", "Biaya Kerusakan"))

        // Validasi rentang tanggal sewa & pengembalian
        assertNotNull(Validators.validateRentalDateRange("2026-12-10", "2026-12-08"))
        assertNull(Validators.validateRentalDateRange("2026-12-08", "2026-12-10"))
        assertNotNull(Validators.validateReturnDate("2026-12-08", "2026-12-07"))
        assertNull(Validators.validateReturnDate("2026-12-08", "2026-12-08"))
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
}
