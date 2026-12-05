package com.example.rentdrive.ui.screens.customer

import android.app.Activity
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.rentdrive.R
import com.example.rentdrive.ui.components.CurvedSheetContainer
import com.example.rentdrive.ui.components.ErrorStateView
import com.example.rentdrive.ui.components.InfoRow
import com.example.rentdrive.ui.components.LoadingView
import com.example.rentdrive.ui.components.RentDrivePrimaryButton
import com.example.rentdrive.ui.components.RentDriveStepHeader
import com.example.rentdrive.ui.components.StatusBadge
import com.example.rentdrive.ui.components.SummaryBox
import com.example.rentdrive.ui.components.VehiclePhoto
import com.example.rentdrive.ui.theme.BorderSubtle
import com.example.rentdrive.ui.theme.BrandOnSoft
import com.example.rentdrive.ui.theme.BrandPrimary
import com.example.rentdrive.ui.theme.BrandPrimaryDark
import com.example.rentdrive.ui.theme.BrandSoftBg
import com.example.rentdrive.ui.theme.CanvasBg
import com.example.rentdrive.ui.theme.InkPrimary
import com.example.rentdrive.ui.theme.InkSecondary
import com.example.rentdrive.ui.theme.StatusWarningBg
import com.example.rentdrive.ui.theme.StatusWarningFg
import com.example.rentdrive.ui.theme.SurfaceWhite
import com.example.rentdrive.utils.AppConstants
import com.example.rentdrive.utils.Formatters
import com.example.rentdrive.viewmodel.VehicleViewModel

@Composable
fun VehicleDetailScreen(
    vehicleId: Int,
    vehicleViewModel: VehicleViewModel,
    isAdmin: Boolean,
    isVerified: Boolean = true,
    verificationStatus: String = AppConstants.VerificationStatus.TERVERIFIKASI,
    onNavigateBack: () -> Unit,
    onNavigateToVerification: () -> Unit = {},
    onBookNow: (Int) -> Unit
) {
    val uiState by vehicleViewModel.uiState.collectAsStateWithLifecycle()
    val view = LocalView.current
    var showVerificationDialog by remember { mutableStateOf(false) }

    DisposableEffect(view) {
        val window = (view.context as? Activity)?.window
        val controller = window?.let { WindowCompat.getInsetsController(it, view) }
        val previous = controller?.isAppearanceLightStatusBars ?: true
        controller?.isAppearanceLightStatusBars = false
        onDispose {
            controller?.isAppearanceLightStatusBars = previous
        }
    }

    LaunchedEffect(vehicleId) {
        vehicleViewModel.loadVehicleDetail(vehicleId)
    }

    val vehicle = uiState.selectedVehicle

    Scaffold(
        containerColor = CanvasBg,
        bottomBar = {
            if (vehicle != null && !isAdmin) {
                val isAvailable = vehicle.status.equals(AppConstants.VehicleStatus.TERSEDIA, ignoreCase = true)
                Surface(
                    color = SurfaceWhite,
                    shadowElevation = 8.dp
                ) {
                    Column {
                        HorizontalDivider(color = BorderSubtle)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .navigationBarsPadding()
                                .padding(horizontal = 20.dp, vertical = 14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "Tarif Sewa",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = InkSecondary
                                )
                                Row(verticalAlignment = Alignment.Bottom) {
                                    Text(
                                        text = Formatters.formatRupiah(vehicle.tarifHarian),
                                        style = MaterialTheme.typography.titleLarge,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = BrandPrimary
                                    )
                                    Text(
                                        text = " /hari",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = InkSecondary,
                                        modifier = Modifier.padding(bottom = 2.dp)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(16.dp))
                            RentDrivePrimaryButton(
                                text = if (isAvailable) stringResource(R.string.vehicle_book_now) else vehicle.status,
                                enabled = isAvailable,
                                showArrow = isAvailable,
                                onClick = {
                                    if (isVerified) {
                                        onBookNow(vehicle.id)
                                    } else {
                                        showVerificationDialog = true
                                    }
                                },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
        }
    ) { padding ->
        when {
            uiState.isLoading && vehicle == null -> LoadingView("Memuat detail kendaraan...")
            uiState.errorMessage != null && vehicle == null -> ErrorStateView(
                message = uiState.errorMessage.orEmpty(),
                onRetry = { vehicleViewModel.loadVehicleDetail(vehicleId) }
            )
            vehicle != null -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(bottom = padding.calculateBottomPadding())
                        .verticalScroll(rememberScrollState())
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(280.dp)
                            .background(BrandPrimaryDark)
                    ) {
                        VehiclePhoto(
                            photoUrl = vehicle.fotoKendaraan,
                            contentDescription = vehicle.displayName,
                            categoryName = vehicle.namaKategori,
                            modelName = vehicle.displayName,
                            cornerRadius = 0,
                            modifier = Modifier.fillMaxSize()
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        0f to Color.Black.copy(alpha = 0.52f),
                                        0.42f to Color.Transparent,
                                        1f to Color.Black.copy(alpha = 0.35f)
                                    )
                                )
                        )
                        RentDriveStepHeader(
                            currentStep = 1,
                            totalSteps = if (isAdmin) 1 else 2,
                            onBack = onNavigateBack,
                            darkSurface = true,
                            title = stringResource(R.string.vehicle_detail_title)
                        )
                    }

                    CurvedSheetContainer(
                        modifier = Modifier.offset(y = (-24).dp),
                        showHandle = false,
                        backgroundColor = CanvasBg
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(dimensionResource(R.dimen.padding_large)),
                            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_medium))
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = BrandSoftBg
                                ) {
                                    Text(
                                        text = vehicle.namaKategori ?: "Mobil",
                                        color = BrandOnSoft,
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                                    )
                                }
                                StatusBadge(vehicle.status)
                            }

                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(
                                    text = "${vehicle.displayName} ${vehicle.tahun}",
                                    style = MaterialTheme.typography.headlineSmall,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = InkPrimary
                                )
                                Text(
                                    text = vehicle.deskripsiKategori?.takeIf { it.isNotBlank() }
                                        ?: "Armada terawat dan siap digunakan untuk perjalanan Anda.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = InkSecondary
                                )
                            }

                            // Clean borderless 4-icon spec strip (Matches revised Figma 04 — Detail & Sewa)
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(16.dp),
                                color = SurfaceWhite
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 14.dp, horizontal = 8.dp),
                                    horizontalArrangement = Arrangement.SpaceEvenly
                                ) {
                                    InlineSpecColumn(
                                        icon = Icons.Default.Settings,
                                        label = "Transmisi",
                                        value = vehicle.transmisi,
                                        modifier = Modifier.weight(1f)
                                    )
                                    InlineSpecColumn(
                                        icon = Icons.Default.People,
                                        label = "Kursi",
                                        value = "${vehicle.kapasitasPenumpang} Orang",
                                        modifier = Modifier.weight(1f)
                                    )
                                    InlineSpecColumn(
                                        icon = Icons.Default.CalendarToday,
                                        label = "Tahun",
                                        value = vehicle.tahun.toString(),
                                        modifier = Modifier.weight(0.85f)
                                    )
                                    InlineSpecColumn(
                                        icon = Icons.Default.Badge,
                                        label = "Plat",
                                        value = vehicle.nomorPolisi,
                                        modifier = Modifier.weight(1.1f)
                                    )
                                }
                            }

                            if (!isAdmin && !isVerified) {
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
                                        Icon(
                                            imageVector = Icons.Default.VerifiedUser,
                                            contentDescription = null,
                                            tint = StatusWarningFg,
                                            modifier = Modifier.size(20.dp)
                                        )
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = "Verifikasi KTP & SIM Diperlukan",
                                                style = MaterialTheme.typography.labelLarge,
                                                fontWeight = FontWeight.Bold,
                                                color = StatusWarningFg
                                            )
                                            Text(
                                                text = "Status akun Anda saat ini: $verificationStatus. Lengkapi verifikasi di menu Profil sebelum menyewa.",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = InkSecondary
                                            )
                                        }
                                    }
                                }
                            }

                            SummaryBox {
                                Text(
                                    text = "Ketentuan Tarif & Denda",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = InkPrimary
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                InfoRow(
                                    "Tarif Sewa Harian",
                                    Formatters.formatRupiah(vehicle.tarifHarian),
                                    emphasize = true
                                )
                                HorizontalDivider(
                                    color = BrandSoftBg,
                                    modifier = Modifier.padding(vertical = 4.dp)
                                )
                                InfoRow(
                                    "Denda Keterlambatan / Hari",
                                    Formatters.formatRupiah(vehicle.dendaPerHari)
                                )
                            }

                            if (isAdmin) {
                                Spacer(modifier = Modifier.navigationBarsPadding())
                            }
                        }
                    }
                }
            }
        }
    }

    if (showVerificationDialog) {
        AlertDialog(
            onDismissRequest = { showVerificationDialog = false },
            containerColor = SurfaceWhite,
            shape = RoundedCornerShape(22.dp),
            title = {
                Text(
                    text = "Akun Belum Terverifikasi",
                    fontWeight = FontWeight.Bold,
                    color = InkPrimary
                )
            },
            text = {
                Text(
                    text = if (verificationStatus == AppConstants.VerificationStatus.MENUNGGU) {
                        "Dokumen KTP & SIM Anda sedang ditinjau oleh admin. Pengajuan sewa dapat dilakukan segera setelah verifikasi disetujui."
                    } else {
                        "Untuk keamanan transaksi, silakan unggah data alamat, KTP, dan SIM Anda terlebih dahulu melalui menu Profil."
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = InkSecondary
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showVerificationDialog = false
                        onNavigateToVerification()
                    },
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = BrandPrimary)
                ) {
                    Text("Buka Profil", fontWeight = FontWeight.SemiBold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showVerificationDialog = false }) {
                    Text("Nanti", color = InkSecondary)
                }
            }
        )
    }
}

@Composable
private fun InlineSpecColumn(
    icon: ImageVector,
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.padding(horizontal = 2.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = BrandPrimary,
            modifier = Modifier.size(19.dp)
        )
        Text(
            text = value,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            color = InkPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = InkSecondary,
            maxLines = 1
        )
    }
}
