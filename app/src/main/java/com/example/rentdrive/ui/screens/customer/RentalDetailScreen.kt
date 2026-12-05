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
