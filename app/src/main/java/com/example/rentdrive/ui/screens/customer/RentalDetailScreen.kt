package com.example.rentdrive.ui.screens.customer

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.rentdrive.R
import com.example.rentdrive.ui.components.ConfirmActionDialog
import com.example.rentdrive.ui.components.ErrorStateView
import com.example.rentdrive.ui.components.InfoRow
import com.example.rentdrive.ui.components.LoadingView
import com.example.rentdrive.ui.components.RentDrivePrimaryButton
import com.example.rentdrive.ui.components.RentDriveStepHeader
import com.example.rentdrive.ui.components.StatusBadge
import com.example.rentdrive.ui.theme.BorderSubtle
import com.example.rentdrive.ui.theme.BrandPrimary
import com.example.rentdrive.ui.theme.CanvasBg
import com.example.rentdrive.ui.theme.InkPrimary
import com.example.rentdrive.ui.theme.InkSecondary
import com.example.rentdrive.ui.theme.StatusDangerBg
import com.example.rentdrive.ui.theme.StatusDangerFg
import com.example.rentdrive.ui.theme.SurfaceMuted
import com.example.rentdrive.ui.theme.SurfaceWhite
import com.example.rentdrive.utils.AppConstants
import com.example.rentdrive.utils.Formatters
import com.example.rentdrive.viewmodel.RentalViewModel

@Composable
fun RentalDetailScreen(
    rentalId: Int,
    rentalViewModel: RentalViewModel,
    isAdmin: Boolean,
    onNavigateBack: () -> Unit,
    onOpenLocalArchive: () -> Unit
) {
    val uiState by rentalViewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    var showCancelDialog by remember { mutableStateOf(false) }

    LaunchedEffect(rentalId) {
        rentalViewModel.loadRentalDetail(rentalId)
    }

    LaunchedEffect(uiState.errorMessage, uiState.successMessage) {
        uiState.errorMessage?.let {
            snackbarHostState.showSnackbar(it)
            rentalViewModel.clearMessages()
        }
        uiState.successMessage?.let {
            snackbarHostState.showSnackbar(it)
            rentalViewModel.clearMessages()
        }
    }

    Scaffold(
        containerColor = CanvasBg,
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { _ ->
        val rental = uiState.selectedRental
        Column(
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding()
        ) {
            Column(modifier = Modifier.background(SurfaceWhite)) {
                RentDriveStepHeader(
                    currentStep = 1,
                    totalSteps = 1,
                    onBack = onNavigateBack,
                    darkSurface = false,
                    title = stringResource(R.string.rental_detail_title)
                )
                HorizontalDivider(color = BorderSubtle)
            }

            when {
                uiState.isLoading && rental == null -> LoadingView("Memuat rincian transaksi...")
                uiState.errorMessage != null && rental == null -> ErrorStateView(
                    message = uiState.errorMessage.orEmpty(),
                    onRetry = { rentalViewModel.loadRentalDetail(rentalId) }
                )
                rental != null -> {
                    val duration = Formatters.calculateRentalDays(rental.tanggalMulai, rental.tanggalSelesai)
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        RentalStatusTimeline(status = rental.statusSewa)

                        // Unified Receipt Card (Matches Figma 05 — Rincian Penyewaan, zero excessive boxes)
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
                            border = BorderStroke(1.dp, BorderSubtle),
                            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = rental.kodeTransaksi,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = BrandPrimary
                                    )
                                    StatusBadge(rental.statusSewa)
                                }
                                HorizontalDivider(
                                    color = BorderSubtle,
                                    modifier = Modifier.padding(vertical = 12.dp)
                                )
                                InfoRow("Pelanggan", rental.namaPelanggan ?: "-")
                                InfoRow("Kendaraan", rental.vehicleDisplayName)
                                InfoRow("Nomor Polisi", rental.nomorPolisi ?: "-")
                                InfoRow("Kategori", rental.namaKategori ?: "-")
                                InfoRow("Tanggal Mulai", Formatters.formatDisplayDate(rental.tanggalMulai))
                                InfoRow("Tanggal Selesai", Formatters.formatDisplayDate(rental.tanggalSelesai))
                                InfoRow("Durasi", "$duration hari")
                                if (!rental.catatan.isNullOrBlank()) {
                                    InfoRow("Catatan", rental.catatan)
                                }

                                HorizontalDivider(
                                    color = BorderSubtle,
                                    modifier = Modifier.padding(vertical = 12.dp)
                                )
                                Text(
                                    text = "Rincian Pembayaran",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = InkPrimary
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                InfoRow("Tarif Harian", Formatters.formatRupiah(rental.tarifHarian))
                                InfoRow(
                                    "Total Biaya Sewa",
                                    Formatters.formatRupiah(rental.totalBiaya),
                                    emphasize = rental.returnDetail == null
                                )

                                rental.returnDetail?.let { ret ->
                                    HorizontalDivider(
                                        color = BorderSubtle,
                                        modifier = Modifier.padding(vertical = 12.dp)
                                    )
                                    Text(
                                        text = "Pengembalian, Denda & Kerusakan",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = InkPrimary
                                    )
                                    Spacer(modifier = Modifier.height(6.dp))
                                    InfoRow("Kode Pengembalian", ret.kodePengembalian)
                                    InfoRow("Tanggal Kembali", Formatters.formatDisplayDate(ret.tanggalKembali))
                                    InfoRow("Hari Terlambat", "${ret.hariTerlambat} hari")
                                    InfoRow("Denda Keterlambatan", Formatters.formatRupiah(ret.totalDenda))
                                    InfoRow("Biaya Kerusakan", Formatters.formatRupiah(ret.biayaKerusakan))
                                    InfoRow("Kondisi Kendaraan", ret.kondisiKendaraan)
                                    HorizontalDivider(
                                        color = BorderSubtle,
                                        modifier = Modifier.padding(vertical = 8.dp)
                                    )
                                    val finalTotal = rental.totalBiaya + ret.totalDenda + ret.biayaKerusakan
                                    InfoRow(
                                        "Total Biaya Akhir",
                                        Formatters.formatRupiah(finalTotal),
                                        emphasize = true
                                    )
                                }
                            }
                        }

                        RentDrivePrimaryButton(
                            text = stringResource(R.string.rental_save_pdf),
                            isLoading = uiState.isSubmitting,
                            showArrow = false,
                            onClick = { rentalViewModel.saveBookingReceiptToLocal(rental) }
                        )

                        OutlinedButton(
                            onClick = onOpenLocalArchive,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(dimensionResource(R.dimen.button_height)),
                            shape = RoundedCornerShape(dimensionResource(R.dimen.radius_input)),
                            border = BorderStroke(1.dp, BorderSubtle),
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = SurfaceWhite,
                                contentColor = InkPrimary
                            )
                        ) {
                            Icon(Icons.Default.PictureAsPdf, contentDescription = null, tint = BrandPrimary)
                            Spacer(modifier = Modifier.size(dimensionResource(R.dimen.padding_small)))
                            Text(
                                text = if (isAdmin) stringResource(R.string.archive_title_admin) else stringResource(R.string.rental_open_receipts),
                                fontWeight = FontWeight.SemiBold
                            )
                        }

                        if (!isAdmin && Formatters.canCancelRental(rental.statusSewa, rental.tanggalMulai)) {
                            OutlinedButton(
                                onClick = { showCancelDialog = true },
                                enabled = !uiState.isSubmitting,
                                border = BorderStroke(1.dp, StatusDangerFg.copy(alpha = 0.4f)),
                                colors = ButtonDefaults.outlinedButtonColors(
                                    containerColor = StatusDangerBg,
                                    contentColor = StatusDangerFg
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(dimensionResource(R.dimen.button_height)),
                                shape = RoundedCornerShape(dimensionResource(R.dimen.radius_input))
                            ) {
                                Icon(Icons.Default.Cancel, contentDescription = null)
                                Spacer(modifier = Modifier.size(dimensionResource(R.dimen.padding_small)))
                                Text(stringResource(R.string.rental_cancel_button), fontWeight = FontWeight.SemiBold)
                            }
                        }
                        Spacer(modifier = Modifier.height(14.dp))
                    }
                }
            }
        }
    }

    if (showCancelDialog) {
        ConfirmActionDialog(
            title = "Batalkan Pemesanan",
            message = "Apakah Anda yakin ingin membatalkan pesanan ini? Aksi ini tidak dapat dibatalkan.",
            confirmText = "Ya, Batalkan",
            onConfirm = {
                showCancelDialog = false
                rentalViewModel.cancelRental(rentalId)
            },
            onDismiss = { showCancelDialog = false }
        )
    }
}

@Composable
private fun RentalStatusTimeline(status: String) {
    val isTerminated = status == AppConstants.RentalStatus.DITOLAK ||
        status == AppConstants.RentalStatus.DIBATALKAN

    if (isTerminated) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            color = StatusDangerBg,
            border = BorderStroke(1.dp, StatusDangerFg.copy(alpha = 0.25f))
        ) {
            Row(
                modifier = Modifier.padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(Icons.Default.Cancel, contentDescription = null, tint = StatusDangerFg)
                Column {
                    Text(
                        text = "Transaksi $status",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = StatusDangerFg
                    )
                    Text(
                        text = "Pesanan ini tidak lagi aktif pada jadwal armada.",
                        style = MaterialTheme.typography.bodySmall,
                        color = StatusDangerFg.copy(alpha = 0.85f)
                    )
                }
            }
        }
        return
    }

    val steps = listOf("Menunggu", "Disetujui", "Berjalan", "Selesai")
    val activeIdx = when (status) {
        AppConstants.RentalStatus.MENUNGGU -> 0
        AppConstants.RentalStatus.DISETUJUI -> 1
        AppConstants.RentalStatus.BERJALAN -> 2
        AppConstants.RentalStatus.SELESAI -> 3
        else -> 0
    }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = SurfaceWhite,
        border = BorderStroke(1.dp, BorderSubtle)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            steps.forEachIndexed { idx, label ->
                val done = idx <= activeIdx
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(26.dp)
                            .clip(CircleShape)
                            .background(if (done) BrandPrimary else SurfaceMuted),
                        contentAlignment = Alignment.Center
                    ) {
                        if (done) {
                            Icon(
                                Icons.Default.Check,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(15.dp)
                            )
                        } else {
                            Text(
                                text = "${idx + 1}",
                                style = MaterialTheme.typography.labelSmall,
                                color = InkSecondary,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = if (idx == activeIdx) FontWeight.Bold else FontWeight.Medium,
                        color = if (done) InkPrimary else InkSecondary,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}
