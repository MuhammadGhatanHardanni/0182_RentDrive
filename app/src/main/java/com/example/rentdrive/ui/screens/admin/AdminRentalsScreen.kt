package com.example.rentdrive.ui.screens.admin

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.rentdrive.R
import com.example.rentdrive.data.model.RentalDto
import com.example.rentdrive.ui.components.ConfirmActionDialog
import com.example.rentdrive.ui.components.EmptyStateView
import com.example.rentdrive.ui.components.ErrorStateView
import com.example.rentdrive.ui.components.LoadingView
import com.example.rentdrive.ui.components.RentDrivePillTab
import com.example.rentdrive.ui.components.RentDriveSearchBar
import com.example.rentdrive.ui.components.StatusBadge
import com.example.rentdrive.ui.components.statusAccentColor
import com.example.rentdrive.ui.theme.BorderSubtle
import com.example.rentdrive.ui.theme.BrandPrimary
import com.example.rentdrive.ui.theme.CanvasBg
import com.example.rentdrive.ui.theme.InkPrimary
import com.example.rentdrive.ui.theme.InkSecondary
import com.example.rentdrive.ui.theme.StatusDangerFg
import com.example.rentdrive.ui.theme.SurfaceWhite
import com.example.rentdrive.utils.AppConstants
import com.example.rentdrive.utils.Formatters
import com.example.rentdrive.viewmodel.RentalViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminRentalsScreen(
    viewModel: RentalViewModel,
    onRentalDetailClick: (Int) -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val statusList = AppConstants.RentalStatus.FILTER_OPTIONS

    var deletingRental by remember { mutableStateOf<RentalDto?>(null) }

    LaunchedEffect(Unit) {
        viewModel.loadRentals()
    }

    LaunchedEffect(uiState.errorMessage, uiState.successMessage) {
        uiState.errorMessage?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearMessages()
        }
        uiState.successMessage?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearMessages()
        }
    }

    Scaffold(
        containerColor = CanvasBg,
        topBar = {
            Column {
                TopAppBar(
                    title = {
                        Column {
                            Text(
                                stringResource(R.string.admin_rentals_title),
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.ExtraBold,
                                color = InkPrimary
                            )
                            Text(
                                "${uiState.filteredRentals.size} transaksi tampil",
                                style = MaterialTheme.typography.labelSmall,
                                color = InkSecondary
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = SurfaceWhite),
                    actions = {
                        IconButton(onClick = { viewModel.saveRentalsReportToLocal() }) {
                            Icon(Icons.Default.PictureAsPdf, contentDescription = "Simpan laporan PDF", tint = BrandPrimary)
                        }
                        IconButton(onClick = { viewModel.loadRentals() }) {
                            Icon(Icons.Default.Refresh, contentDescription = "Muat ulang", tint = InkPrimary)
                        }
                    }
                )
                HorizontalDivider(color = BorderSubtle)
            }
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->
        PullToRefreshBox(
            isRefreshing = uiState.isLoading && uiState.allRentals.isNotEmpty(),
            onRefresh = { viewModel.loadRentals() },
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = dimensionResource(R.dimen.padding_medium))
            ) {
                Spacer(modifier = Modifier.height(14.dp))
                RentDriveSearchBar(
                    query = uiState.searchQuery,
                    onQueryChange = viewModel::onSearchQueryChange,
                    placeholder = "Cari kode, nama pelanggan, atau mobil..."
                )
                Spacer(modifier = Modifier.height(10.dp))

                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(statusList) { status ->
                        RentDrivePillTab(
                            label = status,
                            selected = uiState.selectedStatus == status,
                            onClick = { viewModel.onStatusFilterChange(status) }
                        )
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))

                when {
                    uiState.isLoading && uiState.allRentals.isEmpty() -> LoadingView("Memuat daftar transaksi...")
                    uiState.errorMessage != null && uiState.allRentals.isEmpty() -> ErrorStateView(
                        message = uiState.errorMessage.orEmpty(),
                        onRetry = { viewModel.loadRentals() }
                    )
                    uiState.filteredRentals.isEmpty() -> EmptyStateView(
                        title = "Tidak Ada Transaksi",
                        subtitle = "Belum ada transaksi penyewaan yang sesuai filter.",
                        icon = Icons.AutoMirrored.Filled.ReceiptLong
                    )
                    else -> {
                        LazyColumn(
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            contentPadding = PaddingValues(bottom = 24.dp)
                        ) {
                            items(uiState.filteredRentals, key = { it.id }) { rental ->
                                Card(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { onRentalDetailClick(rental.id) },
                                    shape = RoundedCornerShape(18.dp),
                                    colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
                                    border = BorderStroke(1.dp, BorderSubtle),
                                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(IntrinsicSize.Min)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .width(4.dp)
                                                .fillMaxHeight()
                                                .background(statusAccentColor(rental.statusSewa))
                                        )
                                        Column(
                                            modifier = Modifier
                                                .weight(1f)
                                                .padding(14.dp)
                                        ) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text(
                                                    text = rental.kodeTransaksi,
                                                    style = MaterialTheme.typography.labelLarge,
                                                    fontWeight = FontWeight.Bold,
                                                    color = BrandPrimary
                                                )
                                                StatusBadge(rental.statusSewa)
                                            }
                                            Spacer(modifier = Modifier.height(6.dp))
                                            Text(
                                                text = "${rental.namaPelanggan ?: "Pelanggan"} · ${rental.vehicleDisplayName}",
                                                style = MaterialTheme.typography.titleSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = InkPrimary,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = "${Formatters.formatDisplayDate(rental.tanggalMulai)} – ${Formatters.formatDisplayDate(rental.tanggalSelesai)} · ${Formatters.formatRupiah(rental.totalAkhir)}",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = InkSecondary
                                            )

                                            when (rental.statusSewa) {
                                                AppConstants.RentalStatus.MENUNGGU -> {
                                                    Spacer(modifier = Modifier.height(10.dp))
                                                    Row(
                                                        modifier = Modifier.fillMaxWidth(),
                                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                                    ) {
                                                        OutlinedButton(
                                                            onClick = {
                                                                viewModel.updateRentalStatus(rental.id, AppConstants.RentalStatus.DITOLAK)
                                                            },
                                                            enabled = !uiState.isSubmitting,
                                                            shape = RoundedCornerShape(12.dp),
                                                            border = BorderStroke(1.dp, StatusDangerFg.copy(alpha = 0.45f)),
                                                            colors = ButtonDefaults.outlinedButtonColors(contentColor = StatusDangerFg),
                                                            modifier = Modifier.weight(1f)
                                                        ) {
                                                            Text("Tolak", fontWeight = FontWeight.SemiBold)
                                                        }
                                                        Button(
                                                            onClick = {
                                                                viewModel.updateRentalStatus(rental.id, AppConstants.RentalStatus.DISETUJUI)
                                                            },
                                                            enabled = !uiState.isSubmitting,
                                                            shape = RoundedCornerShape(12.dp),
                                                            colors = ButtonDefaults.buttonColors(containerColor = BrandPrimary),
                                                            modifier = Modifier.weight(1f)
                                                        ) {
                                                            Text("Setujui", fontWeight = FontWeight.SemiBold)
                                                        }
                                                    }
                                                }
                                                AppConstants.RentalStatus.DISETUJUI -> {
                                                    Spacer(modifier = Modifier.height(10.dp))
                                                    Button(
                                                        onClick = {
                                                            viewModel.updateRentalStatus(rental.id, AppConstants.RentalStatus.BERJALAN)
                                                        },
                                                        enabled = !uiState.isSubmitting,
                                                        shape = RoundedCornerShape(12.dp),
                                                        colors = ButtonDefaults.buttonColors(containerColor = BrandPrimary),
                                                        modifier = Modifier.fillMaxWidth()
                                                    ) {
                                                        Text("Serah Terima & Mulai Sewa", fontWeight = FontWeight.SemiBold)
                                                    }
                                                }
                                                AppConstants.RentalStatus.DIBATALKAN,
                                                AppConstants.RentalStatus.DITOLAK -> {
                                                    Row(
                                                        modifier = Modifier.fillMaxWidth(),
                                                        horizontalArrangement = Arrangement.End
                                                    ) {
                                                        IconButton(onClick = { deletingRental = rental }) {
                                                            Icon(
                                                                Icons.Default.Delete,
                                                                contentDescription = "Hapus transaksi",
                                                                tint = MaterialTheme.colorScheme.error,
                                                                modifier = Modifier.size(20.dp)
                                                            )
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    deletingRental?.let { rental ->
        ConfirmActionDialog(
            title = "Hapus Transaksi",
            message = "Apakah Anda yakin ingin menghapus transaksi '${rental.kodeTransaksi}'?",
            confirmText = "Hapus",
            onConfirm = {
                viewModel.deleteRental(rental)
                deletingRental = null
            },
            onDismiss = { deletingRental = null }
        )
    }
}
