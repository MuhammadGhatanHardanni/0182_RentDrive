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

    suspend fun deleteDocument(fileName: String): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            val file = File(docsDir, fileName)
            if (file.exists() && !file.delete()) {
                throw IllegalStateException("Gagal menghapus berkas '$fileName'.")
            }
        }
    }

    suspend fun exportDocumentToUri(fileName: String, destinationUri: Uri): Result<Unit> =
        withContext(Dispatchers.IO) {
            runCatching {
                val file = File(docsDir, fileName)
                if (!file.exists() || !file.isFile || file.length() == 0L) {
                    throw IllegalStateException("Berkas '$fileName' tidak ditemukan atau rusak.")
                }
                val outputStream = context.contentResolver.openOutputStream(destinationUri)
                    ?: throw IllegalStateException("Tidak dapat membuka tujuan ekspor berkas.")
                outputStream.use { out ->
                    file.inputStream().use { it.copyTo(out) }
                    out.flush()
                }
            }
        }

    fun createOpenExternalIntent(fileName: String): Result<Intent> = runCatching {
        val file = File(docsDir, fileName)
        if (!file.exists() || file.length() == 0L) {
            throw IllegalStateException("Berkas '$fileName' tidak ditemukan atau rusak di penyimpanan lokal.")
        }
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        val mimeType = if (fileName.endsWith(".pdf", ignoreCase = true)) "application/pdf" else "text/plain"
        Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, mimeType)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
    }

    private fun renderPdfPages(file: File): List<Bitmap> {
        val bitmaps = mutableListOf<Bitmap>()
        ParcelFileDescriptor.open(file, ParcelFileDescriptor.MODE_READ_ONLY).use { pfd ->
            PdfRenderer(pfd).use { renderer ->
                val count = renderer.pageCount.coerceAtMost(15)
                for (i in 0 until count) {
                    renderer.openPage(i).use { page ->
                        val width = (page.width * 2f).toInt().coerceAtLeast(1)
                        val height = (page.height * 2f).toInt().coerceAtLeast(1)
                        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
                        bitmap.eraseColor(Color.WHITE)
                        page.render(bitmap, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
                        bitmaps.add(bitmap)
                    }
                }
            }
        }
        return bitmaps
    }

    private fun ensureSufficientStorage() {
        if (docsDir.usableSpace < 128 * 1024L) {
            throw IllegalStateException("Ruang penyimpanan internal perangkat tidak mencukupi.")
        }
    }

    private fun File.toDocumentItem(): LocalDocumentItem {
        val type = when {
            name.startsWith("Bukti_Sewa_") -> "Bukti Pemesanan"
            name.startsWith("Laporan_Pengembalian_") -> "Laporan Pengembalian"
            name.startsWith("Laporan_Transaksi_") -> "Laporan Transaksi"
            else -> "Dokumen Lokal"
        }
        return LocalDocumentItem(
            fileName = name,
            absolutePath = absolutePath,
            sizeBytes = length(),
            lastModifiedMillis = lastModified(),
            documentType = type,
            isPdf = name.endsWith(".pdf", ignoreCase = true)
        )
    }

    companion object {
        const val DOCS_DIR_NAME = "rentdrive_docs"
    }
}
