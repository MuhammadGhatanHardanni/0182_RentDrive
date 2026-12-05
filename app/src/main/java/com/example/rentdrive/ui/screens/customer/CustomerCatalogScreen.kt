package com.example.rentdrive.ui.screens.customer

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.rentdrive.R
import com.example.rentdrive.ui.components.CarShowcaseCard
import com.example.rentdrive.ui.components.EmptyStateView
import com.example.rentdrive.ui.components.ErrorStateView
import com.example.rentdrive.ui.components.LoadingView
import com.example.rentdrive.ui.components.RentDriveSearchBar
import com.example.rentdrive.ui.components.RentDriveWordmark
import com.example.rentdrive.ui.theme.BorderSubtle
import com.example.rentdrive.ui.theme.BrandPrimary
import com.example.rentdrive.ui.theme.BrandSoftBg
import com.example.rentdrive.ui.theme.CanvasBg
import com.example.rentdrive.ui.theme.InkPrimary
import com.example.rentdrive.ui.theme.InkSecondary
import com.example.rentdrive.ui.theme.StatusWarningBg
import com.example.rentdrive.ui.theme.StatusWarningFg
import com.example.rentdrive.ui.theme.SurfaceWhite
import com.example.rentdrive.utils.AppConstants
import com.example.rentdrive.viewmodel.RentalViewModel
import com.example.rentdrive.viewmodel.VehicleViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CustomerCatalogScreen(
    customerName: String,
    verificationStatus: String,
    vehicleViewModel: VehicleViewModel,
    rentalViewModel: RentalViewModel,
    onVehicleClick: (Int) -> Unit,
    onOpenRentals: () -> Unit,
    onOpenProfile: () -> Unit
) {
    val uiState by vehicleViewModel.uiState.collectAsStateWithLifecycle()
    val rentalState by rentalViewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        vehicleViewModel.loadVehiclesAndCategories()
        rentalViewModel.loadRentals()
    }

    val isVerified = verificationStatus.equals(AppConstants.VerificationStatus.TERVERIFIKASI, ignoreCase = true)
    val activeRental = rentalState.allRentals.firstOrNull {
        it.statusSewa in AppConstants.RentalStatus.ACTIVE_CUSTOMER_STATUSES
    }
    val initials = customerName.trim()
        .split(" ")
        .mapNotNull { it.firstOrNull()?.uppercaseChar() }
        .take(2)
        .joinToString("")
        .ifBlank { "RD" }

    PullToRefreshBox(
        isRefreshing = uiState.isLoading && uiState.allVehicles.isNotEmpty(),
        onRefresh = {
            vehicleViewModel.loadVehiclesAndCategories()
            rentalViewModel.loadRentals()
        },
        modifier = Modifier
            .fillMaxSize()
            .background(CanvasBg)
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding(),
            contentPadding = PaddingValues(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // 1. Clean Editorial Top Bar (RentDrive Wordmark + Initials Avatar)
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 18.dp, end = 18.dp, top = 14.dp, bottom = 2.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RentDriveWordmark(fontSize = 23.sp)

                    Surface(
                        onClick = onOpenProfile,
                        shape = CircleShape,
                        color = BrandSoftBg,
                        border = BorderStroke(1.dp, BorderSubtle),
                        modifier = Modifier.size(40.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = initials,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.ExtraBold,
                                color = BrandPrimary
                            )
                        }
                    }
                }
            }

            // 2. Search Bar
            item {
                RentDriveSearchBar(
                    query = uiState.searchQuery,
                    onQueryChange = vehicleViewModel::onSearchQueryChange,
                    placeholder = stringResource(R.string.catalog_search_hint),
                    modifier = Modifier.padding(horizontal = dimensionResource(R.dimen.padding_medium))
                )
            }

            // 3. Category Pills (Horizontal Scroll)
            item {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = dimensionResource(R.dimen.padding_medium)),
                    horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_small))
                ) {
                    item {
                        CategoryFilterPill(
                            label = stringResource(R.string.label_all),
                            selected = uiState.selectedCategoryId == null,
                            onClick = { vehicleViewModel.onCategoryFilterChange(null) }
                        )
                    }
                    items(uiState.categories, key = { it.id }) { cat ->
                        CategoryFilterPill(
                            label = cat.namaKategori,
                            selected = uiState.selectedCategoryId == cat.id,
                            onClick = { vehicleViewModel.onCategoryFilterChange(cat.id) }
                        )
                    }
                }
            }

            // 4. Contextual Status Strip (Verification reminder if not verified, OR active rental shortcut)
            if (!isVerified) {
                item {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .clickable(onClick = onOpenProfile),
                        shape = RoundedCornerShape(14.dp),
                        color = StatusWarningBg
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.VerifiedUser,
                                contentDescription = null,
                                tint = StatusWarningFg,
                                modifier = Modifier.size(20.dp)
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (verificationStatus == AppConstants.VerificationStatus.MENUNGGU) {
                                        "Verifikasi KTP & SIM sedang ditinjau"
                                    } else {
                                        "Lengkapi verifikasi KTP & SIM"
                                    },
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = StatusWarningFg
                                )
                                Text(
                                    text = if (verificationStatus == AppConstants.VerificationStatus.MENUNGGU) {
                                        "Anda dapat menyewa segera setelah akun disetujui admin."
                                    } else {
                                        "Diperlukan sebelum mengajukan penyewaan kendaraan."
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = InkSecondary
                                )
                            }
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                contentDescription = null,
                                tint = StatusWarningFg,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            } else if (activeRental != null) {
                item {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .clickable(onClick = onOpenRentals),
                        shape = RoundedCornerShape(14.dp),
                        color = BrandSoftBg
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 11.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Pesanan Aktif · ${activeRental.statusSewa}",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = BrandPrimary
                                )
                                Text(
                                    text = activeRental.vehicleDisplayName,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = InkPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                contentDescription = null,
                                tint = BrandPrimary
                            )
                        }
                    }
                }
            }

            // 5. Status Filter Chips + Section Count
            item {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(AppConstants.VehicleStatus.FILTER_OPTIONS) { st ->
                            val selected = uiState.selectedStatus == st
                            Surface(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50))
                                    .clickable { vehicleViewModel.onStatusFilterChange(st) },
                                shape = RoundedCornerShape(50),
                                color = if (selected) BrandSoftBg else SurfaceWhite,
                                border = BorderStroke(
                                    1.dp,
                                    if (selected) BrandPrimary else BorderSubtle
                                )
                            ) {
                                Text(
                                    text = if (st == AppConstants.VehicleStatus.ALL_FILTER) "Semua Status" else st,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                    color = if (selected) BrandPrimary else InkSecondary,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = stringResource(R.string.catalog_section_title),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = InkPrimary
                        )
                        Text(
                            text = "${uiState.filteredVehicles.size} unit",
                            style = MaterialTheme.typography.labelMedium,
                            color = InkSecondary
                        )
                    }
                }
            }

            // 6. Vehicle Catalog List
            when {
                uiState.isLoading && uiState.allVehicles.isEmpty() -> {
                    item {
                        Box(modifier = Modifier.height(220.dp)) {
                            LoadingView("Memuat katalog armada...")
                        }
                    }
                }
                uiState.errorMessage != null && uiState.allVehicles.isEmpty() -> {
                    item {
                        Box(modifier = Modifier.height(240.dp)) {
                            ErrorStateView(
                                message = uiState.errorMessage.orEmpty(),
                                onRetry = { vehicleViewModel.loadVehiclesAndCategories() }
                            )
                        }
                    }
                }
                uiState.filteredVehicles.isEmpty() -> {
                    item {
                        Box(modifier = Modifier.height(220.dp)) {
                            EmptyStateView(
                                title = stringResource(R.string.catalog_empty_title),
                                subtitle = stringResource(R.string.catalog_empty_subtitle),
                                icon = Icons.Default.DirectionsCar
                            )
                        }
                    }
                }
                else -> {
                    items(uiState.filteredVehicles, key = { it.id }) { vehicle ->
                        CarShowcaseCard(
                            vehicle = vehicle,
                            onClick = { onVehicleClick(vehicle.id) },
                            modifier = Modifier.padding(horizontal = 16.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CategoryFilterPill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(50),
        color = if (selected) BrandPrimary else SurfaceWhite,
        border = if (selected) null else BorderStroke(1.dp, BorderSubtle)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            color = if (selected) Color.White else InkPrimary,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 9.dp)
        )
    }
}
