package com.example.rentdrive.ui.screens.admin

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.AssignmentReturn
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.rentdrive.R
import com.example.rentdrive.data.model.ReturnDto
import com.example.rentdrive.ui.components.ConfirmActionDialog
import com.example.rentdrive.ui.components.EmptyStateView
import com.example.rentdrive.ui.components.ErrorStateView
import com.example.rentdrive.ui.components.InfoRow
import com.example.rentdrive.ui.components.LoadingView
import com.example.rentdrive.ui.components.RentDriveSearchBar
import com.example.rentdrive.ui.theme.BorderSubtle
import com.example.rentdrive.ui.theme.BrandPrimary
import com.example.rentdrive.ui.theme.CanvasBg
import com.example.rentdrive.ui.theme.InkPrimary
import com.example.rentdrive.ui.theme.InkSecondary
import com.example.rentdrive.ui.theme.SurfaceWhite
import com.example.rentdrive.utils.Formatters
import com.example.rentdrive.viewmodel.ReturnViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminReturnsScreen(viewModel: ReturnViewModel) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    var showCreateDialog by remember { mutableStateOf(false) }
    var editingReturn by remember { mutableStateOf<ReturnDto?>(null) }
    var deletingReturn by remember { mutableStateOf<ReturnDto?>(null) }

    LaunchedEffect(Unit) { viewModel.loadReturnsAndActiveRentals() }
    LaunchedEffect(uiState.errorMessage, uiState.successMessage) {
        uiState.errorMessage?.let { snackbarHostState.showSnackbar(it); viewModel.clearMessages() }
        uiState.successMessage?.let { snackbarHostState.showSnackbar(it); viewModel.clearMessages() }
    }

    Scaffold(
        containerColor = CanvasBg,
        topBar = {
            Column {
                TopAppBar(
                    title = {
                        Column {
                            Text(stringResource(R.string.admin_returns_title), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold, color = InkPrimary)
                            Text("${uiState.filteredReturns.size} catatan pengembalian", style = MaterialTheme.typography.labelSmall, color = InkSecondary)
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = SurfaceWhite),
                    actions = {
                        IconButton(onClick = { viewModel.saveReturnsReportToLocal() }) {
                            Icon(Icons.Default.PictureAsPdf, "Simpan laporan PDF", tint = BrandPrimary)
                        }
                        IconButton(onClick = { viewModel.loadReturnsAndActiveRentals() }) {
                            Icon(Icons.Default.Refresh, stringResource(R.string.action_refresh), tint = InkPrimary)
                        }
                    }
                )
                HorizontalDivider(color = BorderSubtle)
            }
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showCreateDialog = true },
                containerColor = BrandPrimary,
                contentColor = Color.White,
                shape = RoundedCornerShape(dimensionResource(R.dimen.padding_medium))
            ) { Icon(Icons.Default.Add, contentDescription = "Catat pengembalian") }
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->
        PullToRefreshBox(
            isRefreshing = uiState.isLoading && uiState.allReturns.isNotEmpty(),
            onRefresh = { viewModel.loadReturnsAndActiveRentals() },
            modifier = Modifier.fillMaxSize().padding(padding)
        ) {
            Column(modifier = Modifier.fillMaxSize().padding(horizontal = dimensionResource(R.dimen.padding_medium))) {
                Spacer(modifier = Modifier.height(14.dp))
                RentDriveSearchBar(uiState.searchQuery, viewModel::onSearchQueryChange, "Cari kode transaksi, pelanggan, merek, atau nopol…")
                Spacer(modifier = Modifier.height(dimensionResource(R.dimen.padding_card)))

                when {
                    uiState.isLoading && uiState.allReturns.isEmpty() -> LoadingView()
                    uiState.errorMessage != null && uiState.allReturns.isEmpty() -> ErrorStateView(uiState.errorMessage.orEmpty(), viewModel::loadReturnsAndActiveRentals)
                    uiState.filteredReturns.isEmpty() -> EmptyStateView(
                        title = "Belum Ada Riwayat Pengembalian",
                        subtitle = "Tekan tombol + untuk mencatat pengembalian transaksi yang Sedang Berjalan.",
                        icon = Icons.AutoMirrored.Filled.AssignmentReturn
                    )
                    else -> {
                        LazyColumn(
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            contentPadding = PaddingValues(bottom = 84.dp)
                        ) {
                            items(uiState.filteredReturns, key = { it.id }) { item ->
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(dimensionResource(R.dimen.radius_card)),
                                    colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
                                    border = BorderStroke(1.dp, BorderSubtle),
                                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                                ) {
                                    Column(modifier = Modifier.padding(dimensionResource(R.dimen.padding_medium))) {
                                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(item.kodePengembalian, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = BrandPrimary)
                                                Text("Sewa: ${item.kodeTransaksi ?: "-"} · ${item.namaPelanggan ?: "-"}", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = InkPrimary)
                                            }
                                            Row {
                                                IconButton(onClick = { editingReturn = item }) { Icon(Icons.Default.Edit, stringResource(R.string.action_edit), tint = BrandPrimary) }
                                                IconButton(onClick = { deletingReturn = item }) { Icon(Icons.Default.Delete, stringResource(R.string.action_delete), tint = MaterialTheme.colorScheme.error) }
                                            }
                                        }
                                        Text("${item.vehicleDisplayName} (${item.nomorPolisi ?: "-"})", style = MaterialTheme.typography.bodySmall, color = InkSecondary)
                                        HorizontalDivider(color = BorderSubtle, modifier = Modifier.padding(vertical = dimensionResource(R.dimen.padding_small)))
                                        InfoRow("Tanggal Kembali", Formatters.formatDisplayDate(item.tanggalKembali))
                                        InfoRow("Keterlambatan", "${item.hariTerlambat} hari")
                                        InfoRow("Denda Keterlambatan", Formatters.formatRupiah(item.totalDenda))
                                        InfoRow("Biaya Kerusakan", Formatters.formatRupiah(item.biayaKerusakan))
                                        InfoRow("Total Biaya Akhir", Formatters.formatRupiah(item.totalBiayaAkhir), emphasize = true)
                                        InfoRow("Kondisi Unit", item.kondisiKendaraan)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showCreateDialog) {
        CreateReturnDialog(
            activeRentals = uiState.activeRentals,
            isSubmitting = uiState.isSubmitting,
            onDismiss = { showCreateDialog = false },
            onSave = { rental, tanggalKembali, kondisi, biayaKerusakan, statusBaru ->
                viewModel.createReturn(rental, tanggalKembali, kondisi, biayaKerusakan, statusBaru) { showCreateDialog = false }
            }
        )
    }

    editingReturn?.let { item ->
        EditReturnDialog(
            item = item,
            isSubmitting = uiState.isSubmitting,
            onSave = { kondisi, biaya -> viewModel.updateReturn(item.id, kondisi, biaya) { editingReturn = null } },
            onDismiss = { editingReturn = null }
        )
    }

    deletingReturn?.let { item ->
        ConfirmActionDialog(
            title = "Hapus Data Pengembalian",
            message = "Menghapus '${item.kodePengembalian}' akan mengembalikan status transaksi menjadi 'Sedang Berjalan' dan unit menjadi 'Disewa'. Lanjutkan?",
            confirmText = stringResource(R.string.action_delete),
            onConfirm = { viewModel.deleteReturn(item); deletingReturn = null },
            onDismiss = { deletingReturn = null }
        )
    }
}
