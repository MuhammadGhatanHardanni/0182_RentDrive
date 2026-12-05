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

    Scaffold(
        containerColor = CanvasBg,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        bottomBar = {
            if (vehicle != null) {
                Surface(
                    color = SurfaceWhite,
                    shadowElevation = 8.dp
                ) {
                    Column {
                        HorizontalDivider(color = BorderSubtle)
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .navigationBarsPadding()
                                .padding(horizontal = 20.dp, vertical = 14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Total Estimasi ($durationDays hari)",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = InkSecondary
                                )
                                Text(
                                    text = Formatters.formatRupiah(estimatedTotal),
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = BrandPrimary
                                )
                            }
                            RentDrivePrimaryButton(
                                text = if (isVerified) stringResource(R.string.booking_confirm) else "Lengkapi Verifikasi Profil",
                                isLoading = rentalState.isSubmitting,
                                onClick = {
                                    if (!isVerified) {
                                        onNavigateToVerification()
                                        return@RentDrivePrimaryButton
                                    }
                                    val err = Validators.validateRentalDateRange(tanggalMulai, tanggalSelesai)
                                    dateError = err
                                    if (err == null) {
                                        rentalViewModel.createRental(
                                            vehicleId = vehicle.id,
                                            tanggalMulai = tanggalMulai,
                                            tanggalSelesai = tanggalSelesai,
                                            catatan = catatan
                                        ) { created ->
                                            onBookingCreated(created.id)
                                        }
                                    }
                                }
                            )
                        }
                    }
                }
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = padding.calculateBottomPadding())
        ) {
            Column(modifier = Modifier.background(SurfaceWhite)) {
                RentDriveStepHeader(
                    currentStep = 2,
                    totalSteps = 2,
                    onBack = onNavigateBack,
                    darkSurface = false
                )
                HorizontalDivider(color = BorderSubtle)
            }

            if (vehicle == null) {
                LoadingView("Memuat informasi unit...")
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = dimensionResource(R.dimen.padding_medium), vertical = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Column {
                        Text(
                            text = stringResource(R.string.booking_title),
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.ExtraBold,
                            color = InkPrimary
                        )
                        Text(
                            text = stringResource(R.string.booking_subtitle),
                            style = MaterialTheme.typography.bodySmall,
                            color = InkSecondary
                        )
                    }

                    if (!isVerified) {
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .clickable(onClick = onNavigateToVerification),
                            shape = RoundedCornerShape(14.dp),
                            color = StatusWarningBg
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(Icons.Default.VerifiedUser, contentDescription = null, tint = StatusWarningFg)
                                Text(
                                    text = "Status verifikasi: $verificationStatus. Selesaikan verifikasi KTP & SIM di Profil untuk mengirim pesanan.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = InkPrimary
                                )
                            }
                        }
                    }

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
                        border = BorderStroke(1.dp, BorderSubtle),
                        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            VehiclePhoto(
                                photoUrl = vehicle.fotoKendaraan,
                                contentDescription = vehicle.displayName,
                                categoryName = vehicle.namaKategori,
                                modelName = vehicle.displayName,
                                cornerRadius = 12,
                                modifier = Modifier
                                    .width(92.dp)
                                    .height(68.dp)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${vehicle.displayName} ${vehicle.tahun}",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = InkPrimary
                                )
                                Text(
                                    text = "${vehicle.namaKategori ?: "Mobil"} · ${vehicle.transmisi} · ${vehicle.nomorPolisi}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = InkSecondary
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "${Formatters.formatRupiah(vehicle.tarifHarian)} / hari",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = BrandPrimary
                                )
                            }
                        }
                    }

                    // Date selector directly open on canvas (no excess nested boxes)
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Tanggal Sewa",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = InkPrimary
                            )
                            if (durationDays > 0) {
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = BrandSoftBg
                                ) {
                                    Text(
                                        text = "$durationDays Hari",
                                        color = BrandOnSoft,
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            DateSelectorBox(
                                label = "Mulai Sewa",
                                displayDate = Formatters.formatDisplayDate(tanggalMulai),
                                onClick = {
                                    showDatePicker(tanggalMulai) {
                                        tanggalMulai = it
                                        dateError = null
                                    }
                                },
                                modifier = Modifier.weight(1f)
                            )
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                contentDescription = null,
                                tint = BrandPrimary,
                                modifier = Modifier.size(18.dp)
                            )
                            DateSelectorBox(
                                label = "Selesai Sewa",
                                displayDate = Formatters.formatDisplayDate(tanggalSelesai),
                                onClick = {
                                    showDatePicker(tanggalSelesai) {
                                        tanggalSelesai = it
                                        dateError = null
                                    }
                                },
                                modifier = Modifier.weight(1f)
                            )
                        }

                        if (dateError != null) {
                            Text(
                                text = dateError.orEmpty(),
                                color = MaterialTheme.colorScheme.error,
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "Pilih Paket Durasi Cepat",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = InkPrimary
                        )
                        quickDurationOptions.forEach { days ->
                            val startParsed = Formatters.parseIsoDate(tanggalMulai) ?: LocalDate.now()
                            val optionTotal = days * vehicle.tarifHarian
                            SelectableOptionCard(
                                title = "Paket $days Hari",
                                subtitle = "${Formatters.formatRupiah(vehicle.tarifHarian)} × $days hari",
                                trailingValue = Formatters.formatRupiah(optionTotal),
                                selected = durationDays == days,
                                onClick = {
                                    tanggalSelesai = startParsed.plusDays(days.toLong())
                                        .format(DateTimeFormatter.ISO_LOCAL_DATE)
                                    dateError = null
                                }
                            )
                        }
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "Catatan Tambahan (Opsional)",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = InkPrimary
                        )
                        OutlinedTextField(
                            value = catatan,
                            onValueChange = { catatan = it },
                            placeholder = { Text("Contoh: Pengambilan unit jam 09.00 WIB") },
                            minLines = 2,
                            shape = RoundedCornerShape(14.dp),
                            colors = rentDriveInputColors(),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    SummaryBox {
                        Text(
                            text = "Ringkasan Biaya",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = InkPrimary
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        InfoRow("Durasi Sewa", "$durationDays hari")
                        InfoRow("Tarif Harian", Formatters.formatRupiah(vehicle.tarifHarian))
                        InfoRow("Denda Keterlambatan / Hari", Formatters.formatRupiah(vehicle.dendaPerHari))
                        HorizontalDivider(
                            color = BrandSoftBg,
                            modifier = Modifier.padding(vertical = 4.dp)
                        )
                        InfoRow(
                            "Estimasi Total Biaya",
                            Formatters.formatRupiah(estimatedTotal),
                            emphasize = true
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                }
            }
        }
    }
}

@Composable
private fun DateSelectorBox(
    label: String,
    displayDate: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        color = SurfaceWhite,
        border = BorderStroke(1.dp, BorderSubtle)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.CalendarToday,
                    contentDescription = null,
                    tint = BrandPrimary,
                    modifier = Modifier.size(14.dp)
                )
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall,
                    color = InkSecondary
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = displayDate,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = InkPrimary
            )
        }
    }
}
