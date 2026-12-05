package com.example.rentdrive.ui.screens.customer

import android.app.DatePickerDialog
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.rentdrive.R
import com.example.rentdrive.ui.components.InfoRow
import com.example.rentdrive.ui.components.LoadingView
import com.example.rentdrive.ui.components.RentDrivePrimaryButton
import com.example.rentdrive.ui.components.RentDriveStepHeader
import com.example.rentdrive.ui.components.SelectableOptionCard
import com.example.rentdrive.ui.components.SummaryBox
import com.example.rentdrive.ui.components.VehiclePhoto
import com.example.rentdrive.ui.components.rentDriveInputColors
import com.example.rentdrive.ui.theme.BorderSubtle
import com.example.rentdrive.ui.theme.BrandOnSoft
import com.example.rentdrive.ui.theme.BrandPrimary
import com.example.rentdrive.ui.theme.BrandSoftBg
import com.example.rentdrive.ui.theme.CanvasBg
import com.example.rentdrive.ui.theme.InkPrimary
import com.example.rentdrive.ui.theme.InkSecondary
import com.example.rentdrive.ui.theme.StatusWarningBg
import com.example.rentdrive.ui.theme.StatusWarningFg
import com.example.rentdrive.ui.theme.SurfaceMuted
import com.example.rentdrive.ui.theme.SurfaceWhite
import com.example.rentdrive.utils.AppConstants
import com.example.rentdrive.utils.Formatters
import com.example.rentdrive.utils.Validators
import com.example.rentdrive.viewmodel.RentalViewModel
import com.example.rentdrive.viewmodel.VehicleViewModel
import java.time.LocalDate
import java.time.format.DateTimeFormatter

@Composable
fun BookingFormScreen(
    vehicleId: Int,
    vehicleViewModel: VehicleViewModel,
    rentalViewModel: RentalViewModel,
    isVerified: Boolean = true,
    verificationStatus: String = AppConstants.VerificationStatus.TERVERIFIKASI,
    onNavigateBack: () -> Unit,
    onNavigateToVerification: () -> Unit = {},
    onBookingCreated: (rentalId: Int) -> Unit
) {
    val vehicleState by vehicleViewModel.uiState.collectAsStateWithLifecycle()
    val rentalState by rentalViewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current

    val today = remember { Formatters.todayIsoDate() }
    val tomorrow = remember {
        LocalDate.now().plusDays(1).format(DateTimeFormatter.ISO_LOCAL_DATE)
    }

    var tanggalMulai by rememberSaveable { mutableStateOf(today) }
    var tanggalSelesai by rememberSaveable { mutableStateOf(tomorrow) }
    var catatan by rememberSaveable { mutableStateOf("") }
    var dateError by remember { mutableStateOf<String?>(null) }

    val quickDurationOptions = remember { listOf(1, 3, 5, 7) }

    LaunchedEffect(vehicleId) {
        if (vehicleState.selectedVehicle?.id != vehicleId) {
            vehicleViewModel.loadVehicleDetail(vehicleId)
        }
    }

    LaunchedEffect(rentalState.errorMessage) {
        rentalState.errorMessage?.let {
            snackbarHostState.showSnackbar(it)
            rentalViewModel.clearMessages()
        }
    }

    fun showDatePicker(initialIso: String, onPicked: (String) -> Unit) {
        val parsed = Formatters.parseIsoDate(initialIso) ?: LocalDate.now()
        DatePickerDialog(
            context,
            { _, y, m, d ->
                val picked = LocalDate.of(y, m + 1, d).format(DateTimeFormatter.ISO_LOCAL_DATE)
                onPicked(picked)
            },
            parsed.year,
            parsed.monthValue - 1,
            parsed.dayOfMonth
        ).show()
    }

    val vehicle = vehicleState.selectedVehicle
    val durationDays = Formatters.calculateRentalDays(tanggalMulai, tanggalSelesai)
    val estimatedTotal = if (vehicle != null) {
        Formatters.calculateEstimatedCost(tanggalMulai, tanggalSelesai, vehicle.tarifHarian)
    } else 0.0
