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

    val selectedCategoryName = categories.firstOrNull { it.id == selectedCategoryId }?.namaKategori
