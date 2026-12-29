package com.example.rentdrive.utils

import java.text.NumberFormat
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit
import java.util.Locale
import kotlin.math.max

object Formatters {
    private val indonesianLocale = Locale.forLanguageTag("id-ID")
    private val wibZone: ZoneId = ZoneId.of("Asia/Jakarta")
    private val isoDateFormatter: DateTimeFormatter = DateTimeFormatter.ISO_LOCAL_DATE
    private val displayDateFormatter: DateTimeFormatter =
        DateTimeFormatter.ofPattern("dd/MM/yyyy", indonesianLocale)

    fun formatRupiah(amount: Double): String {
        val numberFormat = NumberFormat.getNumberInstance(indonesianLocale).apply {
            maximumFractionDigits = 0
            minimumFractionDigits = 0
        }
        return "Rp ${numberFormat.format(amount)}"
    }

    fun todayIsoDate(): String = LocalDate.now(wibZone).format(isoDateFormatter)

    fun parseIsoDate(dateStr: String?): LocalDate? {
        if (dateStr.isNullOrBlank()) return null
        return runCatching {
            LocalDate.parse(dateStr.take(10), isoDateFormatter)
        }.getOrNull()
    }

    fun formatDisplayDate(isoDate: String?): String {
        val parsed = parseIsoDate(isoDate) ?: return isoDate.orEmpty()
        return parsed.format(displayDateFormatter)
    }

    fun formatDateRangeDisplay(startIso: String?, endIso: String?): String {
        return "${formatDisplayDate(startIso)} s.d. ${formatDisplayDate(endIso)}"
    }

    fun truncateWithEllipsis(text: String?, maxChars: Int): String {
        val normalized = text.orEmpty().replace(Regex("\\s+"), " ").trim()
        if (normalized.isEmpty()) return "-"
        if (maxChars <= 1 || normalized.length <= maxChars) return normalized
        return normalized.take(maxChars - 1).trimEnd() + "…"
    }

    fun calculateRentalDays(startIso: String, endIso: String): Int {
        val start = parseIsoDate(startIso) ?: return 0
        val end = parseIsoDate(endIso) ?: return 0
        if (end.isBefore(start)) return 0
        val diff = ChronoUnit.DAYS.between(start, end).toInt()
        return max(1, diff)
    }

    fun calculateEstimatedCost(startIso: String, endIso: String, tarifHarian: Double): Double {
        val days = calculateRentalDays(startIso, endIso)
        return days * tarifHarian
    }

    fun calculateLateDays(scheduledEndIso: String, actualReturnIso: String): Int {
        val end = parseIsoDate(scheduledEndIso) ?: return 0
        val actual = parseIsoDate(actualReturnIso) ?: return 0
        val diff = ChronoUnit.DAYS.between(end, actual).toInt()
        return max(0, diff)
    }

    fun calculateLateFee(lateDays: Int, dendaPerHari: Double): Double {
        return max(0, lateDays) * max(0.0, dendaPerHari)
    }

    fun canCancelRental(
        statusSewa: String,
        tanggalMulaiIso: String,
        today: LocalDate = LocalDate.now(wibZone)
    ): Boolean {
        if (statusSewa != "Menunggu Konfirmasi") return false
        val start = parseIsoDate(tanggalMulaiIso) ?: return false
        return today.isBefore(start)
    }
}
