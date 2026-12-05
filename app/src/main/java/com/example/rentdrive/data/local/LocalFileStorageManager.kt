package com.example.rentdrive.data.local

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Color
import android.graphics.pdf.PdfRenderer
import android.net.Uri
import android.os.ParcelFileDescriptor
import androidx.core.content.FileProvider
import com.example.rentdrive.data.model.RentalDto
import com.example.rentdrive.data.model.ReturnDto
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class LocalDocumentItem(
    val fileName: String,
    val absolutePath: String,
    val sizeBytes: Long,
    val lastModifiedMillis: Long,
    val documentType: String,
    val isPdf: Boolean
)

sealed interface LocalDocumentPreview {
    data class PdfPages(val pages: List<Bitmap>) : LocalDocumentPreview
    data class PlainText(val text: String) : LocalDocumentPreview
}

class LocalFileStorageManager(private val context: Context) {

    private val docsDir: File
        get() = File(context.filesDir, DOCS_DIR_NAME).apply {
            if (!exists()) mkdirs()
        }

    suspend fun saveBookingReceipt(rental: RentalDto): Result<LocalDocumentItem> =
        withContext(Dispatchers.IO) {
            runCatching {
                ensureSufficientStorage()
                val safeCode = rental.kodeTransaksi.replace(Regex("[^A-Za-z0-9_-]"), "_")
                val targetFile = File(docsDir, "Bukti_Sewa_${safeCode}.pdf")
                PdfDocumentGenerator.writeBookingReceiptPdf(targetFile, rental)
                targetFile.toDocumentItem()
            }
        }

    suspend fun saveRentalsReport(rentals: List<RentalDto>): Result<LocalDocumentItem> =
        withContext(Dispatchers.IO) {
            runCatching {
                ensureSufficientStorage()
                val stamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())
                val targetFile = File(docsDir, "Laporan_Transaksi_${stamp}.pdf")
                PdfDocumentGenerator.writeRentalsReportPdf(targetFile, rentals)
                targetFile.toDocumentItem()
            }
        }

    suspend fun saveReturnsReport(returns: List<ReturnDto>): Result<LocalDocumentItem> =
        withContext(Dispatchers.IO) {
            runCatching {
                ensureSufficientStorage()
                val stamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())
                val targetFile = File(docsDir, "Laporan_Pengembalian_${stamp}.pdf")
                PdfDocumentGenerator.writeReturnsReportPdf(targetFile, returns)
                targetFile.toDocumentItem()
            }
        }

    suspend fun listDocuments(): Result<List<LocalDocumentItem>> = withContext(Dispatchers.IO) {
        runCatching {
            val files = docsDir.listFiles()?.filter {
                it.isFile && (it.name.endsWith(".pdf", ignoreCase = true) ||
                    it.name.endsWith(".txt", ignoreCase = true))
            } ?: emptyList()
            files.sortedByDescending { it.lastModified() }.map { it.toDocumentItem() }
        }
    }

    suspend fun openDocumentPreview(fileName: String): Result<LocalDocumentPreview> =
        withContext(Dispatchers.IO) {
            runCatching {
                val file = File(docsDir, fileName)
                if (!file.exists() || !file.isFile) {
                    throw IllegalStateException("Berkas '$fileName' tidak ditemukan atau telah dihapus.")
                }
                if (!file.canRead() || file.length() == 0L) {
                    throw IllegalStateException("Berkas '$fileName' kosong atau mengalami kerusakan.")
                }
                if (fileName.endsWith(".pdf", ignoreCase = true)) {
                    val pages = renderPdfPages(file)
                    if (pages.isEmpty()) {
                        throw IllegalStateException("Berkas PDF '$fileName' tidak memiliki halaman atau rusak.")
                    }
                    LocalDocumentPreview.PdfPages(pages)
                } else {
                    val text = file.readText(Charsets.UTF_8)
                    if (text.isBlank()) {
                        throw IllegalStateException("Isi berkas '$fileName' kosong atau rusak.")
                    }
                    LocalDocumentPreview.PlainText(text)
                }
            }
        }
