package com.example.rentdrive.ui.screens.admin

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.rentdrive.R
import com.example.rentdrive.ui.components.RentDriveWordmark
import com.example.rentdrive.ui.components.StatusBadge
import com.example.rentdrive.ui.theme.AccentLime
import com.example.rentdrive.ui.theme.BorderSubtle
import com.example.rentdrive.ui.theme.BrandPrimary
import com.example.rentdrive.ui.theme.BrandSoftBg
import com.example.rentdrive.ui.theme.BrandTealMid
import com.example.rentdrive.ui.theme.CanvasBg
import com.example.rentdrive.ui.theme.InkPrimary
import com.example.rentdrive.ui.theme.InkSecondary
import com.example.rentdrive.ui.theme.InkTertiary
import com.example.rentdrive.ui.theme.StatusWarningBg
import com.example.rentdrive.ui.theme.StatusWarningFg
import com.example.rentdrive.ui.theme.SurfaceWhite
import com.example.rentdrive.utils.AppConstants
import com.example.rentdrive.utils.Formatters
import com.example.rentdrive.viewmodel.RentalViewModel
import com.example.rentdrive.viewmodel.UserManagementViewModel
import com.example.rentdrive.viewmodel.VehicleViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminDashboardScreen(
    adminName: String,
    vehicleViewModel: VehicleViewModel,
    rentalViewModel: RentalViewModel,
    userViewModel: UserManagementViewModel,
    onNavigateProfile: () -> Unit,
    onNavigateCategories: () -> Unit,
    onNavigateVehicles: () -> Unit,
    onNavigateRentals: () -> Unit,
    onNavigateReturns: () -> Unit,
    onNavigateUsers: () -> Unit,
    onNavigateLocalArchive: () -> Unit
) {
    val vehicleState by vehicleViewModel.uiState.collectAsStateWithLifecycle()
    val rentalState by rentalViewModel.uiState.collectAsStateWithLifecycle()
    val userState by userViewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        vehicleViewModel.loadVehiclesAndCategories()
        rentalViewModel.loadRentals()
        userViewModel.loadUsers()
    }

    val totalUnits = vehicleState.allVehicles.size
    val availableUnits = vehicleState.allVehicles.count { it.status == AppConstants.VehicleStatus.TERSEDIA }
    val pendingRentals = rentalState.allRentals.count { it.statusSewa == AppConstants.RentalStatus.MENUNGGU }
    val activeRentals = rentalState.allRentals.count { it.statusSewa == AppConstants.RentalStatus.BERJALAN }
    val pendingVerifications = userState.allUsers.count {
        it.statusVerifikasi.equals(AppConstants.VerificationStatus.MENUNGGU, ignoreCase = true)
    }
    val totalRevenue = rentalState.allRentals
        .filter { it.statusSewa in AppConstants.RentalStatus.REVENUE_STATUSES }
        .sumOf { it.totalAkhir }

    val followUpRentals = rentalState.allRentals
        .sortedBy {
            when (it.statusSewa) {
                AppConstants.RentalStatus.MENUNGGU -> 0
                AppConstants.RentalStatus.DISETUJUI -> 1
                AppConstants.RentalStatus.BERJALAN -> 2
                else -> 3
            }
        }
        .take(4)

    val initials = adminName.trim()
        .split(" ")
        .mapNotNull { it.firstOrNull()?.uppercaseChar() }
        .take(2)
        .joinToString("")
        .ifBlank { "AD" }

    val isRefreshing = (vehicleState.isLoading || rentalState.isLoading || userState.isLoading) &&
        (vehicleState.allVehicles.isNotEmpty() || rentalState.allRentals.isNotEmpty())

    PullToRefreshBox(
        isRefreshing = isRefreshing,
        onRefresh = {
            vehicleViewModel.loadVehiclesAndCategories()
            rentalViewModel.loadRentals()
            userViewModel.loadUsers()
        },
        modifier = Modifier
            .fillMaxSize()
            .background(CanvasBg)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = dimensionResource(R.dimen.padding_medium), vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_medium))
        ) {
            // 1. Editorial Header: RentDrive Wordmark + Refresh + Admin Profile Avatar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    RentDriveWordmark(fontSize = 22.sp)
                    Text(
                        text = stringResource(R.string.admin_dashboard_subtitle),
                        style = MaterialTheme.typography.labelSmall,
                        color = InkSecondary
                    )
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    IconButton(onClick = {
                        vehicleViewModel.loadVehiclesAndCategories()
                        rentalViewModel.loadRentals()
                        userViewModel.loadUsers()
                    }) {
                        Icon(Icons.Default.Refresh, contentDescription = "Segarkan", tint = InkSecondary)
                    }
                    Surface(
                        onClick = onNavigateProfile,
                        shape = CircleShape,
                        color = BrandPrimary,
                        modifier = Modifier.size(40.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = initials,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White
                            )
                        }
                    }
                }
            }

            // 2. Single Executive Deep Slate Teal Hero Card with Revenue + 4 Inline KPIs
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp))
                    .background(Brush.linearGradient(listOf(BrandPrimary, BrandTealMid)))
                    .padding(18.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = stringResource(R.string.admin_total_revenue),
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White.copy(alpha = 0.78f)
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = Formatters.formatRupiah(totalRevenue),
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = Color.White.copy(alpha = 0.16f)
                        ) {
                            Text(
                                text = "${rentalState.allRentals.size} Pesanan",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = AccentLime,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }

                    HorizontalDivider(color = Color.White.copy(alpha = 0.16f))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        HeroKpiItem("Armada", totalUnits.toString(), onNavigateVehicles, Modifier.weight(1f))
                        HeroKpiItem("Tersedia", availableUnits.toString(), onNavigateVehicles, Modifier.weight(1f))
                        HeroKpiItem("Menunggu", pendingRentals.toString(), onNavigateRentals, Modifier.weight(1f))
                        HeroKpiItem("Berjalan", activeRentals.toString(), onNavigateReturns, Modifier.weight(1f))
                    }
                }
            }

            // 3. Single Grouped Card for the 3 Non-Bottom-Nav Modules (Matches Revised Figma 09)
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = stringResource(R.string.admin_other_modules),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = InkPrimary,
                    modifier = Modifier.padding(horizontal = 2.dp)
                )
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
                    border = BorderStroke(1.dp, BorderSubtle),
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                ) {
                    Column {
                        AdminModuleRow(
                            icon = Icons.Default.VerifiedUser,
                            title = "Pengguna & Verifikasi KTP",
                            subtitle = if (pendingVerifications > 0) {
                                "$pendingVerifications akun menunggu persetujuan"
                            } else {
                                "${userState.allUsers.size} akun terdaftar"
                            },
                            badgeCount = pendingVerifications,
                            onClick = onNavigateUsers
                        )
                        HorizontalDivider(color = BorderSubtle, modifier = Modifier.padding(horizontal = 16.dp))
                        AdminModuleRow(
                            icon = Icons.Default.Category,
                            title = "Kategori & Tarif Denda",
                            subtitle = "${vehicleState.categories.size} kategori kendaraan aktif",
                            onClick = onNavigateCategories
                        )
                        HorizontalDivider(color = BorderSubtle, modifier = Modifier.padding(horizontal = 16.dp))
                        AdminModuleRow(
                            icon = Icons.Default.PictureAsPdf,
                            title = "Laporan Transaksi PDF",
                            subtitle = "Buka & ekspor rekap laporan tersimpan",
                            onClick = onNavigateLocalArchive
                        )
                    }
                }
            }

            // 4. Single Grouped Card: Perlu Tindak Lanjut / Transaksi Terbaru
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(R.string.admin_follow_up),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = InkPrimary,
                        modifier = Modifier.padding(horizontal = 2.dp)
                    )
                    TextButton(onClick = onNavigateRentals) {
                        Text(stringResource(R.string.admin_see_all), color = BrandPrimary, fontWeight = FontWeight.Bold)
                    }
                }

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
                    border = BorderStroke(1.dp, BorderSubtle),
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                ) {
                    if (followUpRentals.isEmpty()) {
                        Text(
                            text = "Belum ada transaksi penyewaan yang masuk.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = InkSecondary,
                            modifier = Modifier.padding(18.dp)
                        )
                    } else {
                        Column {
                            followUpRentals.forEachIndexed { index, rental ->
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable(onClick = onNavigateRentals)
                                        .padding(horizontal = 16.dp, vertical = 13.dp)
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
                                    Spacer(modifier = Modifier.height(4.dp))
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
                                }
                                if (index < followUpRentals.lastIndex) {
                                    HorizontalDivider(
                                        color = BorderSubtle,
                                        modifier = Modifier.padding(horizontal = 16.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
        }
    }
}

@Composable
private fun HeroKpiItem(
    label: String,
    value: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 2.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.ExtraBold,
            color = Color.White
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = Color.White.copy(alpha = 0.78f),
            maxLines = 1
        )
    }
}

@Composable
private fun AdminModuleRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    badgeCount: Int = 0,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = BrandSoftBg,
            modifier = Modifier.size(40.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = BrandPrimary,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = InkPrimary
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = InkSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        if (badgeCount > 0) {
            Surface(
                shape = RoundedCornerShape(50),
                color = StatusWarningBg
            ) {
                Text(
                    text = "$badgeCount",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.ExtraBold,
                    color = StatusWarningFg,
                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
                )
            }
            Spacer(modifier = Modifier.width(6.dp))
        }
        Icon(
            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
            contentDescription = null,
            tint = InkTertiary,
            modifier = Modifier.size(20.dp)
        )
    }
}
