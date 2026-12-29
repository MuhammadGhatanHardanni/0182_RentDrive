package com.example.rentdrive.data.local

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import com.example.rentdrive.data.model.RentalDto
import com.example.rentdrive.data.model.ReturnDto
import com.example.rentdrive.utils.Formatters
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

internal object PdfDocumentGenerator {

    private const val PAGE_WIDTH = 595
    private const val PAGE_HEIGHT = 842
    private const val MARGIN = 36f

    private fun timestamp(): String =
        SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.forLanguageTag("id-ID")).format(Date())

    fun writeBookingReceiptPdf(targetFile: File, rental: RentalDto) {
        val duration = Formatters.calculateRentalDays(rental.tanggalMulai, rental.tanggalSelesai)
        val doc = PdfDocument()
        val page = doc.startPage(PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, 1).create())
        val canvas = page.canvas

        drawHeader(canvas, "E-VOUCHER & BUKTI PEMESANAN KENDARAAN", "Dicetak: ${timestamp()}")
        var y = 136f

        val bannerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#E6F2F3") }
        val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#CFE0E1")
            style = Paint.Style.STROKE
            strokeWidth = 1.5f
        }
        val bannerRect = RectF(MARGIN, y, PAGE_WIDTH - MARGIN, y + 64f)
        canvas.drawRoundRect(bannerRect, 12f, 12f, bannerPaint)
        canvas.drawRoundRect(bannerRect, 12f, 12f, borderPaint)

        canvas.drawText("KODE TRANSAKSI", MARGIN + 16f, y + 24f, labelSmallPaint())
        canvas.drawText(rental.kodeTransaksi, MARGIN + 16f, y + 48f, titleLargePaint(Color.parseColor("#0B3A3F")))
        val statusPaint = bodyBoldPaint().apply { textAlign = Paint.Align.RIGHT }
        canvas.drawText("Status: ${rental.statusSewa}", PAGE_WIDTH - MARGIN - 16f, y + 38f, statusPaint)

        y += 88f
        y = drawSectionTitle(canvas, "Informasi Pelanggan & Kendaraan", y)
        y = drawKeyValueRow(canvas, "Nama Pelanggan", rental.namaPelanggan ?: "-", y)
        y = drawKeyValueRow(canvas, "Unit Kendaraan", rental.vehicleDisplayName, y)
        y = drawKeyValueRow(canvas, "Nomor Polisi", rental.nomorPolisi ?: "-", y)
        y = drawKeyValueRow(canvas, "Kategori Armada", rental.namaKategori ?: "-", y)

        y += 12f
        y = drawSectionTitle(canvas, "Jadwal & Rincian Biaya Sewa", y)
        y = drawKeyValueRow(canvas, "Tanggal Mulai", Formatters.formatDisplayDate(rental.tanggalMulai), y)
        y = drawKeyValueRow(canvas, "Tanggal Selesai", Formatters.formatDisplayDate(rental.tanggalSelesai), y)
        y = drawKeyValueRow(canvas, "Durasi Sewa", "$duration hari", y)
        y = drawKeyValueRow(canvas, "Tarif Harian", Formatters.formatRupiah(rental.tarifHarian), y)
        if (!rental.catatan.isNullOrBlank()) {
            y = drawKeyValueRow(canvas, "Catatan Pelanggan", rental.catatan, y)
        }

        y += 8f
        val totalBoxPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#0B3A3F") }
        canvas.drawRoundRect(RectF(MARGIN, y, PAGE_WIDTH - MARGIN, y + 52f), 12f, 12f, totalBoxPaint)
        canvas.drawText("TOTAL BIAYA SEWA", MARGIN + 16f, y + 31f, bodyBoldPaint(Color.parseColor("#67D9DE")))
        val totalValPaint = titleLargePaint(Color.WHITE).apply { textAlign = Paint.Align.RIGHT }
        canvas.drawText(Formatters.formatRupiah(rental.totalBiaya), PAGE_WIDTH - MARGIN - 16f, y + 33f, totalValPaint)
        y += 74f

        rental.returnDetail?.let { ret ->
            y = drawSectionTitle(canvas, "Rincian Pengembalian, Denda & Kerusakan", y)
            y = drawKeyValueRow(canvas, "Kode Pengembalian", ret.kodePengembalian, y)
            y = drawKeyValueRow(canvas, "Tanggal Kembali Aktual", Formatters.formatDisplayDate(ret.tanggalKembali), y)
            y = drawKeyValueRow(canvas, "Keterlambatan", "${ret.hariTerlambat} hari", y)
            y = drawKeyValueRow(canvas, "Total Denda", Formatters.formatRupiah(ret.totalDenda), y)
            y = drawKeyValueRow(canvas, "Biaya Kerusakan", Formatters.formatRupiah(ret.biayaKerusakan), y)
            y = drawKeyValueRow(canvas, "Kondisi Kendaraan", Formatters.truncateWithEllipsis(ret.kondisiKendaraan, 52), y)
            y += 6f
            val finalBoxPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#E6F2F3") }
            val finalRect = RectF(MARGIN, y, PAGE_WIDTH - MARGIN, y + 46f)
            canvas.drawRoundRect(finalRect, 10f, 10f, finalBoxPaint)
            canvas.drawRoundRect(finalRect, 10f, 10f, borderPaint)
            canvas.drawText("TOTAL BIAYA AKHIR", MARGIN + 16f, y + 28f, bodyBoldPaint(Color.parseColor("#0B3A3F")))
            val finalValPaint = titleLargePaint(Color.parseColor("#0B3A3F")).apply { textAlign = Paint.Align.RIGHT }
            canvas.drawText(
                Formatters.formatRupiah(rental.totalBiaya + ret.totalDenda + ret.biayaKerusakan),
                PAGE_WIDTH - MARGIN - 16f,
                y + 29f,
                finalValPaint
            )
        }

        drawFooter(canvas, "Simpan nota ini secara luring untuk verifikasi pengambilan kendaraan RentDrive.", 1)
        doc.finishPage(page)
        FileOutputStream(targetFile).use { doc.writeTo(it) }
        doc.close()
    }

    fun writeRentalsReportPdf(targetFile: File, rentals: List<RentalDto>) {
        val generatedAt = timestamp()
        val totalRevenue = rentals
            .filter { it.statusSewa !in listOf("Ditolak", "Dibatalkan") }
            .sumOf { it.totalAkhir }

        val doc = PdfDocument()
        var pageNum = 1
        var page = doc.startPage(PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, pageNum).create())
        var canvas = page.canvas

        drawHeader(canvas, "LAPORAN REKAPITULASI TRANSAKSI PENYEWAAN", "Dicetak: $generatedAt")
        var y = drawSummaryStrip(
            canvas, "Total Transaksi", "${rentals.size} Transaksi",
            "Total Pendapatan", Formatters.formatRupiah(totalRevenue), 136f
        ) + 20f
        y = drawSectionTitle(canvas, "Daftar Transaksi Penyewaan", y)

        if (rentals.isEmpty()) {
            canvas.drawText("Tidak ada data transaksi pada laporan ini.", MARGIN, y + 18f, bodyPaint())
        } else {
            rentals.forEachIndexed { idx, r ->
                if (y > PAGE_HEIGHT - 120f) {
                    drawFooter(canvas, "RentDrive — Laporan Transaksi Resmi", pageNum)
                    doc.finishPage(page)
                    pageNum++
                    page = doc.startPage(PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, pageNum).create())
                    canvas = page.canvas
                    drawHeader(canvas, "LAPORAN TRANSAKSI PENYEWAAN (LANJUTAN)", "Dicetak: $generatedAt")
                    y = 136f
                }
                drawCardBox(canvas, y, 72f)
                canvas.drawText("${idx + 1}. ${r.kodeTransaksi}  •  ${r.statusSewa}", MARGIN + 12f, y + 20f, bodyBoldPaint(Color.parseColor("#0B3A3F")))
                val pricePaint = bodyBoldPaint().apply { textAlign = Paint.Align.RIGHT }
                canvas.drawText(Formatters.formatRupiah(r.totalAkhir), PAGE_WIDTH - MARGIN - 12f, y + 20f, pricePaint)
                canvas.drawText(
                    Formatters.truncateWithEllipsis(
                        "Pelanggan: ${r.namaPelanggan ?: "-"}  |  Unit: ${r.vehicleDisplayName} (${r.nomorPolisi ?: "-"})",
                        76
                    ),
                    MARGIN + 12f, y + 40f, bodyPaint()
                )
                canvas.drawText(
                    "Periode: ${Formatters.formatDateRangeDisplay(r.tanggalMulai, r.tanggalSelesai)}",
                    MARGIN + 12f, y + 58f, labelSmallPaint()
                )
                y += 82f
            }
        }

        drawFooter(canvas, "RentDrive — Laporan Transaksi Resmi", pageNum)
        doc.finishPage(page)
        FileOutputStream(targetFile).use { doc.writeTo(it) }
        doc.close()
    }

    fun writeReturnsReportPdf(targetFile: File, returns: List<ReturnDto>) {
        val generatedAt = timestamp()
        val totalTambahan = returns.sumOf { it.totalDenda + it.biayaKerusakan }

        val doc = PdfDocument()
        var pageNum = 1
        var page = doc.startPage(PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, pageNum).create())
        var canvas = page.canvas

        drawHeader(canvas, "LAPORAN PENGEMBALIAN, DENDA & BIAYA KERUSAKAN", "Dicetak: $generatedAt")
        var y = drawSummaryStrip(
            canvas, "Total Pengembalian", "${returns.size} Catatan",
            "Total Denda & Kerusakan", Formatters.formatRupiah(totalTambahan), 136f
        ) + 20f
        y = drawSectionTitle(canvas, "Riwayat Pengembalian Unit", y)

        if (returns.isEmpty()) {
            canvas.drawText("Tidak ada data pengembalian pada laporan ini.", MARGIN, y + 18f, bodyPaint())
        } else {
            returns.forEachIndexed { idx, ret ->
                if (y > PAGE_HEIGHT - 135f) {
                    drawFooter(canvas, "RentDrive — Laporan Pengembalian & Denda Resmi", pageNum)
                    doc.finishPage(page)
                    pageNum++
                    page = doc.startPage(PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, pageNum).create())
                    canvas = page.canvas
                    drawHeader(canvas, "LAPORAN PENGEMBALIAN & DENDA (LANJUTAN)", "Dicetak: $generatedAt")
                    y = 136f
                }
                drawCardBox(canvas, y, 86f)
                canvas.drawText("${idx + 1}. ${ret.kodePengembalian}  (Sewa: ${ret.kodeTransaksi ?: "-"})", MARGIN + 12f, y + 20f, bodyBoldPaint(Color.parseColor("#0B3A3F")))
                val finalPaint = bodyBoldPaint().apply { textAlign = Paint.Align.RIGHT }
                canvas.drawText(Formatters.formatRupiah(ret.totalBiayaAkhir), PAGE_WIDTH - MARGIN - 12f, y + 20f, finalPaint)
                canvas.drawText(
                    Formatters.truncateWithEllipsis(
                        "Pelanggan: ${ret.namaPelanggan ?: "-"}  |  Unit: ${ret.vehicleDisplayName} (${ret.nomorPolisi ?: "-"})",
                        76
                    ),
                    MARGIN + 12f, y + 40f, bodyPaint()
                )
                canvas.drawText(
                    "Kembali: ${Formatters.formatDisplayDate(ret.tanggalKembali)}  •  Telat: ${ret.hariTerlambat} hari  •  Denda: ${Formatters.formatRupiah(ret.totalDenda)}  •  Kerusakan: ${Formatters.formatRupiah(ret.biayaKerusakan)}",
                    MARGIN + 12f, y + 58f, labelSmallPaint()
                )
                canvas.drawText(
                    "Kondisi: ${Formatters.truncateWithEllipsis(ret.kondisiKendaraan, 78)}",
                    MARGIN + 12f, y + 74f, labelSmallPaint()
                )
                y += 96f
            }
        }

        drawFooter(canvas, "RentDrive — Laporan Pengembalian & Denda Resmi", pageNum)
        doc.finishPage(page)
        FileOutputStream(targetFile).use { doc.writeTo(it) }
        doc.close()
    }

    private fun drawCardBox(canvas: Canvas, y: Float, height: Float) {
        val rect = RectF(MARGIN, y, PAGE_WIDTH - MARGIN, y + height)
        val bg = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#F6F8F8") }
        val stroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#E5EBEB")
            style = Paint.Style.STROKE
            strokeWidth = 1f
        }
        canvas.drawRoundRect(rect, 10f, 10f, bg)
        canvas.drawRoundRect(rect, 10f, 10f, stroke)
    }

    private fun drawHeader(canvas: Canvas, subtitle: String, metaRight: String) {
        val headerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#0B3A3F") }
        canvas.drawRect(0f, 0f, PAGE_WIDTH.toFloat(), 110f, headerPaint)
        val brandPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE; textSize = 24f; typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
        val subPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#67D9DE"); textSize = 11f; typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
        val metaPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE; textSize = 10f; textAlign = Paint.Align.RIGHT
        }
        canvas.drawText("RENTDRIVE", MARGIN, 52f, brandPaint)
        canvas.drawText(subtitle, MARGIN, 76f, subPaint)
        canvas.drawText(metaRight, PAGE_WIDTH - MARGIN, 52f, metaPaint)
    }

    private fun drawSummaryStrip(
        canvas: Canvas,
        leftLabel: String,
        leftValue: String,
        rightLabel: String,
        rightValue: String,
        y: Float
    ): Float {
        val boxPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#0B3A3F") }
        canvas.drawRoundRect(RectF(MARGIN, y, PAGE_WIDTH - MARGIN, y + 60f), 12f, 12f, boxPaint)
        canvas.drawText(leftLabel.uppercase(), MARGIN + 16f, y + 22f, labelSmallPaint(Color.parseColor("#CFE0E1")))
        canvas.drawText(leftValue, MARGIN + 16f, y + 44f, titleLargePaint(Color.WHITE))
        val rLabel = labelSmallPaint(Color.parseColor("#CFE0E1")).apply { textAlign = Paint.Align.RIGHT }
        val rVal = titleLargePaint(Color.parseColor("#67D9DE")).apply { textAlign = Paint.Align.RIGHT }
        canvas.drawText(rightLabel.uppercase(), PAGE_WIDTH - MARGIN - 16f, y + 22f, rLabel)
        canvas.drawText(rightValue, PAGE_WIDTH - MARGIN - 16f, y + 44f, rVal)
        return y + 60f
    }

    private fun drawSectionTitle(canvas: Canvas, title: String, y: Float): Float {
        canvas.drawText(title, MARGIN, y + 14f, titleMediumPaint())
        val line = Paint().apply { color = Color.parseColor("#E5EBEB"); strokeWidth = 1f }
        canvas.drawLine(MARGIN, y + 22f, PAGE_WIDTH - MARGIN, y + 22f, line)
        return y + 36f
    }

    private fun drawKeyValueRow(canvas: Canvas, label: String, value: String, y: Float, emphasize: Boolean = false): Float {
        canvas.drawText(label, MARGIN, y + 12f, bodyPaint(Color.parseColor("#5E7073")))
        val valPaint = bodyBoldPaint(if (emphasize) Color.parseColor("#0B3A3F") else Color.parseColor("#101E20"))
            .apply { textAlign = Paint.Align.RIGHT }
        canvas.drawText(Formatters.truncateWithEllipsis(value, 54), PAGE_WIDTH - MARGIN, y + 12f, valPaint)
        return y + 24f
    }

    private fun drawFooter(canvas: Canvas, note: String, pageNumber: Int) {
        val line = Paint().apply { color = Color.parseColor("#E5EBEB"); strokeWidth = 1f }
        canvas.drawLine(MARGIN, PAGE_HEIGHT - 54f, PAGE_WIDTH - MARGIN, PAGE_HEIGHT - 54f, line)
        canvas.drawText(note, MARGIN, PAGE_HEIGHT - 34f, labelSmallPaint())
        val pPaint = labelSmallPaint().apply { textAlign = Paint.Align.RIGHT }
        canvas.drawText("Halaman $pageNumber", PAGE_WIDTH - MARGIN, PAGE_HEIGHT - 34f, pPaint)
    }

    private fun titleLargePaint(color: Int = Color.parseColor("#101E20")) = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        this.color = color; textSize = 16f; typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
    }

    private fun titleMediumPaint(color: Int = Color.parseColor("#101E20")) = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        this.color = color; textSize = 13f; typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
    }

    private fun bodyBoldPaint(color: Int = Color.parseColor("#101E20")) = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        this.color = color; textSize = 11.5f; typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
    }

    private fun bodyPaint(color: Int = Color.parseColor("#374151")) = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        this.color = color; textSize = 11f
    }

    private fun labelSmallPaint(color: Int = Color.parseColor("#5E7073")) = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        this.color = color; textSize = 9.5f
    }
}
