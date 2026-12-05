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
                    value = kondisiText, onValueChange = { kondisiText = it },
                    label = { Text("Catatan Kondisi Kendaraan") }, minLines = 2,
                    shape = RoundedCornerShape(radius), colors = colors, modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = biayaKerusakanText, onValueChange = { biayaKerusakanText = it.filter(Char::isDigit) },
                    label = { Text("Biaya Kerusakan (Rp)") }, placeholder = { Text("0") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true,
                    shape = RoundedCornerShape(radius), colors = colors, modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(kondisiText, biayaKerusakanText) },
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
    val damageAmount = biayaKerusakan.toDoubleOrNull() ?: 0.0
