package com.example.rentdrive.ui.screens.admin

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.rentdrive.R
import com.example.rentdrive.data.model.CategoryDto
import com.example.rentdrive.data.model.VehicleDto
import com.example.rentdrive.ui.components.RentDrivePillTab
import com.example.rentdrive.ui.components.VehiclePhoto
import com.example.rentdrive.ui.components.rentDriveInputColors
import com.example.rentdrive.ui.theme.BorderSubtle
import com.example.rentdrive.ui.theme.BrandPrimary
import com.example.rentdrive.ui.theme.InkPrimary
import com.example.rentdrive.ui.theme.InkSecondary
import com.example.rentdrive.ui.theme.SurfaceWhite
import com.example.rentdrive.utils.AppConstants
import com.example.rentdrive.utils.Validators
import java.time.LocalDate

@Composable
internal fun VehicleFormDialog(
    editingVehicle: VehicleDto?,
    categories: List<CategoryDto>,
    isSubmitting: Boolean,
    onDismiss: () -> Unit,
    onSave: (
        categoryId: Int?,
        merek: String,
        model: String,
        nomorPolisi: String,
        tahun: String,
        transmisi: String,
        kapasitas: String,
        tarifHarian: String,
        fotoUrl: String,
        status: String
    ) -> Unit
) {
    var selectedCategoryId by remember(editingVehicle, categories) { mutableStateOf(editingVehicle?.categoryId ?: categories.firstOrNull()?.id) }
    var merek by remember(editingVehicle) { mutableStateOf(editingVehicle?.merek.orEmpty()) }
    var model by remember(editingVehicle) { mutableStateOf(editingVehicle?.model.orEmpty()) }
    var nomorPolisi by remember(editingVehicle) { mutableStateOf(editingVehicle?.nomorPolisi.orEmpty()) }
    var tahun by remember(editingVehicle) { mutableStateOf(editingVehicle?.tahun?.toString() ?: LocalDate.now().year.toString()) }
    var transmisi by remember(editingVehicle) { mutableStateOf(editingVehicle?.transmisi ?: AppConstants.Transmission.OTOMATIS) }
    var kapasitas by remember(editingVehicle) { mutableStateOf(editingVehicle?.kapasitasPenumpang?.toString() ?: "5") }
    var tarifHarian by remember(editingVehicle) { mutableStateOf(editingVehicle?.tarifHarian?.toLong()?.takeIf { it > 0 }?.toString().orEmpty()) }
    var fotoUrl by remember(editingVehicle) { mutableStateOf(editingVehicle?.fotoKendaraan.orEmpty()) }
    var status by remember(editingVehicle) { mutableStateOf(editingVehicle?.status ?: AppConstants.VehicleStatus.TERSEDIA) }

    var categoryErr by remember(editingVehicle) { mutableStateOf<String?>(null) }
    var merekErr by remember(editingVehicle) { mutableStateOf<String?>(null) }
    var modelErr by remember(editingVehicle) { mutableStateOf<String?>(null) }
    var plateErr by remember(editingVehicle) { mutableStateOf<String?>(null) }
    var tarifErr by remember(editingVehicle) { mutableStateOf<String?>(null) }
    var tahunErr by remember(editingVehicle) { mutableStateOf<String?>(null) }
    var kapasitasErr by remember(editingVehicle) { mutableStateOf<String?>(null) }
    var fotoUrlErr by remember(editingVehicle) { mutableStateOf<String?>(null) }

    val selectedCategoryName = categories.firstOrNull { it.id == selectedCategoryId }?.namaKategori

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = SurfaceWhite,
        shape = RoundedCornerShape(dimensionResource(R.dimen.radius_dialog)),
        title = { Text(if (editingVehicle == null) "Tambah Unit Armada" else "Ubah Data Armada", fontWeight = FontWeight.Bold, color = InkPrimary) },
        text = {
            val colors = rentDriveInputColors()
            val radius = dimensionResource(R.dimen.radius_input)
            Column(modifier = Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Surface(shape = RoundedCornerShape(16.dp), border = BorderStroke(1.dp, BorderSubtle), modifier = Modifier.fillMaxWidth()) {
                    Column {
                        VehiclePhoto(
                            photoUrl = fotoUrl.ifBlank { null },
                            contentDescription = "$merek $model",
                            categoryName = selectedCategoryName,
                            modelName = "$merek $model",
                            cornerRadius = 0,
                            modifier = Modifier.fillMaxWidth().height(120.dp)
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 6.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(if (fotoUrl.isBlank()) "Foto studio otomatis" else "Pratinjau URL foto", style = MaterialTheme.typography.labelSmall, color = InkSecondary)
                            if (fotoUrl.isNotBlank()) {
                                TextButton(onClick = { fotoUrl = "" }, contentPadding = PaddingValues(horizontal = 6.dp)) {
                                    Text("Reset", style = MaterialTheme.typography.labelSmall, color = BrandPrimary)
                                }
                            }
                        }
                    }
                }

                Text("Kategori Kendaraan:", style = MaterialTheme.typography.labelMedium, color = InkSecondary)
                if (categories.isEmpty()) {
                    Text("Belum ada kategori. Tambahkan kategori terlebih dahulu.", color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                } else {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(categories, key = { it.id }) { cat ->
                            RentDrivePillTab(cat.namaKategori, selectedCategoryId == cat.id, {
                                selectedCategoryId = cat.id
                                categoryErr = null
                            })
                        }
                    }
                    categoryErr?.let {
                        Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                    }
                }

                OutlinedTextField(
                    value = merek,
                    onValueChange = { merek = it; merekErr = null },
                    label = { Text("Merek") },
                    placeholder = { Text("Toyota, Honda") },
                    isError = merekErr != null,
                    supportingText = merekErr?.let { { Text(it) } },
                    singleLine = true, shape = RoundedCornerShape(radius), colors = colors, modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = model,
                    onValueChange = { model = it; modelErr = null },
                    label = { Text("Model") },
                    placeholder = { Text("Avanza, Brio") },
                    isError = modelErr != null,
                    supportingText = modelErr?.let { { Text(it) } },
                    singleLine = true, shape = RoundedCornerShape(radius), colors = colors, modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = nomorPolisi,
                    onValueChange = { nomorPolisi = it.take(15); plateErr = null },
                    label = { Text("Nomor Polisi") },
                    placeholder = { Text("AB 1234 CD") },
                    isError = plateErr != null,
                    supportingText = plateErr?.let { { Text(it) } },
                    singleLine = true, shape = RoundedCornerShape(radius), colors = colors, modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = tarifHarian,
                    onValueChange = { tarifHarian = it.filter(Char::isDigit); tarifErr = null },
                    label = { Text("Tarif Sewa Harian (Rp)") },
                    placeholder = { Text("Contoh: 350000") },
                    isError = tarifErr != null,
                    supportingText = tarifErr?.let { { Text(it) } },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true, shape = RoundedCornerShape(radius), colors = colors, modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_small))) {
                    OutlinedTextField(
                        value = tahun,
                        onValueChange = { tahun = it.filter(Char::isDigit).take(4); tahunErr = null },
                        label = { Text("Tahun") },
                        isError = tahunErr != null,
                        supportingText = tahunErr?.let { { Text(it) } },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true, shape = RoundedCornerShape(radius), colors = colors, modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = kapasitas,
                        onValueChange = { kapasitas = it.filter(Char::isDigit).take(2); kapasitasErr = null },
                        label = { Text("Kursi") },
                        isError = kapasitasErr != null,
                        supportingText = kapasitasErr?.let { { Text(it) } },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true, shape = RoundedCornerShape(radius), colors = colors, modifier = Modifier.weight(1f)
                    )
                }

                Text("Transmisi:", style = MaterialTheme.typography.labelMedium, color = InkSecondary)
                Row(horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_small))) {
                    AppConstants.Transmission.ALL.forEach { tr -> RentDrivePillTab(tr, transmisi == tr, { transmisi = tr }) }
                }

                Text("Status Ketersediaan:", style = MaterialTheme.typography.labelMedium, color = InkSecondary)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(AppConstants.VehicleStatus.FORM_OPTIONS) { st -> RentDrivePillTab(st, status == st, { status = st }) }
                }

                OutlinedTextField(
                    value = fotoUrl,
                    onValueChange = { fotoUrl = it; fotoUrlErr = null },
                    label = { Text("URL Foto (Opsional)") },
                    isError = fotoUrlErr != null,
                    supportingText = fotoUrlErr?.let { { Text(it) } },
                    trailingIcon = { if (fotoUrl.isNotEmpty()) IconButton(onClick = { fotoUrl = ""; fotoUrlErr = null }) { Icon(Icons.Default.Close, null, tint = InkSecondary) } },
                    singleLine = true, shape = RoundedCornerShape(radius), colors = colors, modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    categoryErr = if (selectedCategoryId == null || selectedCategoryId!! <= 0) "Kategori kendaraan wajib dipilih" else null
                    merekErr = Validators.validateRequired(merek, "Merek kendaraan")
                        ?: Validators.validateMaxLength(merek, "Merek kendaraan", 50)
                    modelErr = Validators.validateRequired(model, "Model kendaraan")
                        ?: Validators.validateMaxLength(model, "Model kendaraan", 50)
                    plateErr = Validators.validateLicensePlate(nomorPolisi)
                    tarifErr = Validators.validatePositiveNumber(tarifHarian, "Tarif sewa harian")
                    tahunErr = Validators.validateVehicleYear(tahun)
                    kapasitasErr = Validators.validatePassengerCapacity(kapasitas)
                    fotoUrlErr = Validators.validateOptionalImageUrl(fotoUrl)
                    val hasError = listOf(categoryErr, merekErr, modelErr, plateErr, tarifErr, tahunErr, kapasitasErr, fotoUrlErr).any { it != null }
                    if (!hasError) {
                        onSave(selectedCategoryId, merek, model, nomorPolisi, tahun, transmisi, kapasitas, tarifHarian, fotoUrl, status)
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
