package com.example.rentdrive.ui.screens.admin

import android.app.DatePickerDialog
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.rentdrive.R
import com.example.rentdrive.data.model.RentalDto
import com.example.rentdrive.data.model.ReturnDto
import com.example.rentdrive.ui.components.InfoRow
import com.example.rentdrive.ui.components.RentDrivePillTab
import com.example.rentdrive.ui.components.SummaryBox
import com.example.rentdrive.ui.components.rentDriveInputColors
import com.example.rentdrive.ui.theme.BrandPrimary
import com.example.rentdrive.ui.theme.InkPrimary
import com.example.rentdrive.ui.theme.InkSecondary
import com.example.rentdrive.ui.theme.StatusWarningFg
import com.example.rentdrive.ui.theme.SurfaceWhite
import com.example.rentdrive.utils.AppConstants
import com.example.rentdrive.utils.Formatters
import com.example.rentdrive.utils.Validators
import java.time.LocalDate
import java.time.format.DateTimeFormatter

@Composable
internal fun EditReturnDialog(
    item: ReturnDto,
    isSubmitting: Boolean,
    onSave: (kondisi: String, biayaKerusakan: String) -> Unit,
    onDismiss: () -> Unit
) {
    var kondisiText by remember(item) { mutableStateOf(item.kondisiKendaraan) }
    var biayaKerusakanText by remember(item) { mutableStateOf(item.biayaKerusakan.toLong().toString()) }
    var kondisiErr by remember(item) { mutableStateOf<String?>(null) }
    var biayaErr by remember(item) { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = SurfaceWhite,
        shape = RoundedCornerShape(dimensionResource(R.dimen.radius_dialog)),
        title = { Text("Perbarui Pengembalian", fontWeight = FontWeight.Bold, color = InkPrimary) },
        text = {
            val colors = rentDriveInputColors()
            val radius = dimensionResource(R.dimen.radius_input)
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = kondisiText,
                    onValueChange = { kondisiText = it; kondisiErr = null },
                    label = { Text("Catatan Kondisi Kendaraan") },
                    isError = kondisiErr != null,
                    supportingText = kondisiErr?.let { { Text(it) } },
                    minLines = 2,
                    shape = RoundedCornerShape(radius), colors = colors, modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = biayaKerusakanText,
                    onValueChange = { biayaKerusakanText = it.filter(Char::isDigit); biayaErr = null; kondisiErr = null },
                    label = { Text("Biaya Kerusakan (Rp)") }, placeholder = { Text("0") },
                    isError = biayaErr != null,
                    supportingText = biayaErr?.let { { Text(it) } },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true,
                    shape = RoundedCornerShape(radius), colors = colors, modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val cleanDamage = biayaKerusakanText.trim().ifBlank { "0" }
                    biayaErr = Validators.validateNonNegativeNumber(cleanDamage, "Biaya kerusakan")
                    kondisiErr = Validators.validateRequired(kondisiText, "Catatan kondisi kendaraan")
                        ?: Validators.validateDamageCondition(cleanDamage, kondisiText)
                    if (biayaErr == null && kondisiErr == null) {
                        onSave(kondisiText, cleanDamage)
                    }
                },
                enabled = !isSubmitting,
                colors = ButtonDefaults.buttonColors(containerColor = BrandPrimary),
                shape = RoundedCornerShape(dimensionResource(R.dimen.padding_card))
            ) { Text(stringResource(R.string.action_save), fontWeight = FontWeight.SemiBold) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_cancel), color = InkSecondary) }
        }
    )
}

@Composable
internal fun CreateReturnDialog(
    activeRentals: List<RentalDto>,
    isSubmitting: Boolean,
    onDismiss: () -> Unit,
    onSave: (rental: RentalDto, tanggalKembali: String, kondisi: String, biayaKerusakan: String, statusBaru: String) -> Unit
) {
    val context = LocalContext.current
    var selectedRental by remember(activeRentals) { mutableStateOf(activeRentals.firstOrNull()) }
    var tanggalKembali by remember { mutableStateOf(Formatters.todayIsoDate()) }
    var statusKendaraanBaru by remember { mutableStateOf(AppConstants.VehicleStatus.TERSEDIA) }
    var kondisiCatatan by remember { mutableStateOf("Baik, tidak ada kerusakan") }
    var biayaKerusakan by remember { mutableStateOf("0") }
    var tanggalErr by remember { mutableStateOf<String?>(null) }
    var biayaErr by remember { mutableStateOf<String?>(null) }
    var kondisiErr by remember { mutableStateOf<String?>(null) }
    val damageAmount = biayaKerusakan.toDoubleOrNull() ?: 0.0

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = SurfaceWhite,
        shape = RoundedCornerShape(dimensionResource(R.dimen.radius_dialog)),
        title = { Text("Catat Pengembalian", fontWeight = FontWeight.Bold, color = InkPrimary) },
        text = {
            val colors = rentDriveInputColors()
            val radius = dimensionResource(R.dimen.radius_input)
            Column(modifier = Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                if (activeRentals.isEmpty()) {
                    Text("Tidak ada transaksi berstatus 'Sedang Berjalan' saat ini.", color = MaterialTheme.colorScheme.error)
                } else {
                    Text("Pilih Transaksi Sedang Berjalan:", style = MaterialTheme.typography.labelMedium, color = InkSecondary)
                    activeRentals.forEach { rental ->
                        RentDrivePillTab("${rental.kodeTransaksi} - ${rental.vehicleDisplayName}", selectedRental?.id == rental.id, { selectedRental = rental })
                    }

                    OutlinedTextField(
                        value = tanggalKembali, onValueChange = { tanggalKembali = it; tanggalErr = null },
                        label = { Text("Tanggal Kembali (YYYY-MM-DD)") },
                        isError = tanggalErr != null,
                        supportingText = tanggalErr?.let { { Text(it) } },
                        trailingIcon = {
                            IconButton(onClick = {
                                val parsed = Formatters.parseIsoDate(tanggalKembali) ?: LocalDate.now()
                                DatePickerDialog(
                                    context,
                                    { _, y, m, d ->
                                        tanggalKembali = LocalDate.of(y, m + 1, d).format(DateTimeFormatter.ISO_LOCAL_DATE)
                                        tanggalErr = null
                                    },
                                    parsed.year, parsed.monthValue - 1, parsed.dayOfMonth
                                ).show()
                            }) { Icon(Icons.Default.CalendarToday, "Pilih tanggal", tint = BrandPrimary) }
                        },
                        singleLine = true, shape = RoundedCornerShape(radius), colors = colors, modifier = Modifier.fillMaxWidth()
                    )

                    Text("Status Kondisi Fisik Unit:", style = MaterialTheme.typography.labelMedium, color = InkSecondary)
                    Row(horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_small))) {
                        RentDrivePillTab(
                            label = "Baik (Tersedia)",
                            selected = statusKendaraanBaru == AppConstants.VehicleStatus.TERSEDIA && damageAmount == 0.0,
                            onClick = {
                                statusKendaraanBaru = AppConstants.VehicleStatus.TERSEDIA
                                biayaKerusakan = "0"
                                if (kondisiCatatan.startsWith("Rusak")) kondisiCatatan = "Baik, tidak ada kerusakan"
                            }
                        )
                        RentDrivePillTab(
                            label = "Rusak (Perawatan)",
                            selected = statusKendaraanBaru == AppConstants.VehicleStatus.PERAWATAN || damageAmount > 0.0,
                            onClick = {
                                statusKendaraanBaru = AppConstants.VehicleStatus.PERAWATAN
                                if (kondisiCatatan.startsWith("Baik")) kondisiCatatan = "Rusak / perlu servis sebelum disewa ulang"
                            }
                        )
                    }

                    OutlinedTextField(
                        value = biayaKerusakan,
                        onValueChange = { input ->
                            val clean = input.filter(Char::isDigit)
                            biayaKerusakan = clean
                            biayaErr = null
                            kondisiErr = null
                            if ((clean.toDoubleOrNull() ?: 0.0) > 0.0) statusKendaraanBaru = AppConstants.VehicleStatus.PERAWATAN
                        },
                        label = { Text("Biaya Kerusakan (Rp)") }, placeholder = { Text("0") },
                        isError = biayaErr != null,
                        supportingText = biayaErr?.let { { Text(it) } },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true,
                        shape = RoundedCornerShape(radius), colors = colors, modifier = Modifier.fillMaxWidth()
                    )
                    if (damageAmount > 0.0) {
                        Text("Unit otomatis berstatus Perawatan karena terdapat biaya kerusakan.", style = MaterialTheme.typography.labelSmall, color = StatusWarningFg)
                    }

                    OutlinedTextField(
                        value = kondisiCatatan, onValueChange = { kondisiCatatan = it; kondisiErr = null },
                        label = { Text("Catatan Kondisi Kendaraan") },
                        isError = kondisiErr != null,
                        supportingText = kondisiErr?.let { { Text(it) } },
                        minLines = 2,
                        shape = RoundedCornerShape(radius), colors = colors, modifier = Modifier.fillMaxWidth()
                    )

                    selectedRental?.let { r ->
                        val lateDays = Formatters.calculateLateDays(r.tanggalSelesai, tanggalKembali)
                        val lateFee = Formatters.calculateLateFee(lateDays, r.dendaPerHari)
                        val finalTotal = r.totalBiaya + lateFee + damageAmount
                        SummaryBox {
                            Text("Ringkasan Biaya Akhir", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = InkPrimary)
                            InfoRow("Jadwal Selesai", Formatters.formatDisplayDate(r.tanggalSelesai))
                            InfoRow("Hari Terlambat", "$lateDays hari")
                            InfoRow("Denda Keterlambatan", Formatters.formatRupiah(lateFee))
                            InfoRow("Biaya Kerusakan", Formatters.formatRupiah(damageAmount))
                            InfoRow("Total Biaya Akhir", Formatters.formatRupiah(finalTotal), emphasize = true)
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val rental = selectedRental ?: return@Button
                    val cleanDamage = biayaKerusakan.trim().ifBlank { "0" }
                    tanggalErr = Validators.validateReturnDate(rental.tanggalMulai, tanggalKembali)
                    biayaErr = Validators.validateNonNegativeNumber(cleanDamage, "Biaya kerusakan")
                    kondisiErr = Validators.validateRequired(kondisiCatatan, "Catatan kondisi kendaraan")
                        ?: Validators.validateDamageCondition(cleanDamage, kondisiCatatan)
                    if (tanggalErr == null && biayaErr == null && kondisiErr == null) {
                        onSave(rental, tanggalKembali, kondisiCatatan, cleanDamage, statusKendaraanBaru)
                    }
                },
                enabled = !isSubmitting && selectedRental != null,
                colors = ButtonDefaults.buttonColors(containerColor = BrandPrimary),
                shape = RoundedCornerShape(dimensionResource(R.dimen.padding_card))
            ) { Text(stringResource(R.string.action_save), fontWeight = FontWeight.SemiBold) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_cancel), color = InkSecondary) }
        }
    )
}
