package com.example.rentdrive.ui.screens.admin

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Refresh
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
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.rentdrive.R
import com.example.rentdrive.data.model.VehicleDto
import com.example.rentdrive.ui.components.ConfirmActionDialog
import com.example.rentdrive.ui.components.EmptyStateView
import com.example.rentdrive.ui.components.ErrorStateView
import com.example.rentdrive.ui.components.LoadingView
import com.example.rentdrive.ui.components.RentDrivePillTab
import com.example.rentdrive.ui.components.RentDriveSearchBar
import com.example.rentdrive.ui.components.VehicleCard
import com.example.rentdrive.ui.theme.BorderSubtle
import com.example.rentdrive.ui.theme.BrandPrimary
import com.example.rentdrive.ui.theme.CanvasBg
import com.example.rentdrive.ui.theme.InkPrimary
import com.example.rentdrive.ui.theme.InkSecondary
import com.example.rentdrive.ui.theme.SurfaceWhite
import com.example.rentdrive.utils.AppConstants
import com.example.rentdrive.viewmodel.VehicleViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminVehiclesScreen(
    viewModel: VehicleViewModel,
    onVehicleDetailClick: (Int) -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    var showFormDialog by remember { mutableStateOf(false) }
    var editingVehicle by remember { mutableStateOf<VehicleDto?>(null) }
    var deletingVehicle by remember { mutableStateOf<VehicleDto?>(null) }

    LaunchedEffect(Unit) { viewModel.loadVehiclesAndCategories() }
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
                            Text(stringResource(R.string.admin_vehicles_title), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold, color = InkPrimary)
                            Text("${uiState.filteredVehicles.size} unit kendaraan", style = MaterialTheme.typography.labelSmall, color = InkSecondary)
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = SurfaceWhite),
                    actions = {
                        IconButton(onClick = { viewModel.loadVehiclesAndCategories() }) {
                            Icon(Icons.Default.Refresh, stringResource(R.string.action_refresh), tint = BrandPrimary)
                        }
                    }
                )
                HorizontalDivider(color = BorderSubtle)
            }
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { editingVehicle = null; showFormDialog = true },
                containerColor = BrandPrimary,
                contentColor = Color.White,
                shape = RoundedCornerShape(dimensionResource(R.dimen.padding_medium))
            ) { Icon(Icons.Default.Add, contentDescription = "Tambah kendaraan") }
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->
        PullToRefreshBox(
            isRefreshing = uiState.isLoading && uiState.allVehicles.isNotEmpty(),
            onRefresh = { viewModel.loadVehiclesAndCategories() },
            modifier = Modifier.fillMaxSize().padding(padding)
        ) {
            Column(modifier = Modifier.fillMaxSize().padding(horizontal = dimensionResource(R.dimen.padding_medium))) {
                Spacer(modifier = Modifier.height(14.dp))
                RentDriveSearchBar(uiState.searchQuery, viewModel::onSearchQueryChange, stringResource(R.string.catalog_search_hint))
                Spacer(modifier = Modifier.height(10.dp))

                LazyRow(horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_small))) {
                    item {
                        RentDrivePillTab(stringResource(R.string.label_all), uiState.selectedCategoryId == null, { viewModel.onCategoryFilterChange(null) })
                    }
                    items(uiState.categories, key = { it.id }) { cat ->
                        RentDrivePillTab(cat.namaKategori, uiState.selectedCategoryId == cat.id, { viewModel.onCategoryFilterChange(cat.id) })
                    }
                }
                Spacer(modifier = Modifier.height(dimensionResource(R.dimen.padding_small)))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_small))) {
                    items(AppConstants.VehicleStatus.FILTER_OPTIONS) { status ->
                        RentDrivePillTab(status, uiState.selectedStatus == status, { viewModel.onStatusFilterChange(status) })
                    }
                }
                Spacer(modifier = Modifier.height(dimensionResource(R.dimen.padding_card)))

                when {
                    uiState.isLoading && uiState.allVehicles.isEmpty() -> LoadingView()
                    uiState.errorMessage != null && uiState.allVehicles.isEmpty() -> ErrorStateView(uiState.errorMessage.orEmpty(), viewModel::loadVehiclesAndCategories)
                    uiState.filteredVehicles.isEmpty() -> EmptyStateView("Armada Kosong", "Tambahkan unit mobil atau ubah kriteria filter.", Icons.Default.DirectionsCar)
                    else -> {
                        LazyColumn(
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            contentPadding = PaddingValues(bottom = 84.dp)
                        ) {
                            items(uiState.filteredVehicles, key = { it.id }) { vehicle ->
                                VehicleCard(
                                    vehicle = vehicle,
                                    onClick = { onVehicleDetailClick(vehicle.id) },
                                    trailingActions = {
                                        TextButton(onClick = { editingVehicle = vehicle; showFormDialog = true }) {
                                            Icon(Icons.Default.Edit, null, tint = BrandPrimary, modifier = Modifier.size(16.dp))
                                            Spacer(modifier = Modifier.size(4.dp))
                                            Text(stringResource(R.string.action_edit), color = BrandPrimary, fontWeight = FontWeight.SemiBold)
                                        }
                                        TextButton(onClick = { deletingVehicle = vehicle }) {
                                            Icon(Icons.Default.Delete, null, tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(16.dp))
                                            Spacer(modifier = Modifier.size(4.dp))
                                            Text(stringResource(R.string.action_delete), color = MaterialTheme.colorScheme.error, fontWeight = FontWeight.SemiBold)
                                        }
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showFormDialog) {
        VehicleFormDialog(
            editingVehicle = editingVehicle,
            categories = uiState.categories,
            isSubmitting = uiState.isSubmitting,
            onDismiss = { showFormDialog = false },
            onSave = { catId, merek, model, nopol, tahun, transmisi, kapasitas, tarifHarian, foto, status ->
                viewModel.saveVehicle(editingVehicle?.id, catId, merek, model, nopol, tahun, transmisi, kapasitas, tarifHarian, foto, status) {
                    showFormDialog = false
                }
            }
        )
    }

    deletingVehicle?.let { vehicle ->
        ConfirmActionDialog(
            title = "Hapus Unit Armada",
            message = "Apakah Anda yakin ingin menghapus unit '${vehicle.displayName}' (${vehicle.nomorPolisi})?",
            confirmText = stringResource(R.string.action_delete),
            onConfirm = { viewModel.deleteVehicle(vehicle); deletingVehicle = null },
            onDismiss = { deletingVehicle = null }
        )
    }
}
