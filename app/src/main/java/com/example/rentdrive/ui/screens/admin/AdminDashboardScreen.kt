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
