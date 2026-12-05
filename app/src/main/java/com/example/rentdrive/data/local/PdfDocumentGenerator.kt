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
            y = drawKeyValueRow(canvas, "Kondisi Kendaraan", ret.kondisiKendaraan, y)
            drawKeyValueRow(
                canvas,
                "Total Biaya Akhir",
                Formatters.formatRupiah(rental.totalBiaya + ret.totalDenda + ret.biayaKerusakan),
                y,
                emphasize = true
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
                canvas.drawText("Pelanggan: ${r.namaPelanggan ?: "-"}  |  Unit: ${r.vehicleDisplayName} (${r.nomorPolisi ?: "-"})", MARGIN + 12f, y + 40f, bodyPaint())
                canvas.drawText("Periode: ${Formatters.formatDisplayDate(r.tanggalMulai)} s.d. ${Formatters.formatDisplayDate(r.tanggalSelesai)}", MARGIN + 12f, y + 58f, labelSmallPaint())
                y += 82f
            }
        }

        drawFooter(canvas, "RentDrive — Laporan Transaksi Resmi", pageNum)
        doc.finishPage(page)
        FileOutputStream(targetFile).use { doc.writeTo(it) }
        doc.close()
    }
