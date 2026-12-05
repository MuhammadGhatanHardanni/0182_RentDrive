package com.example.rentdrive.ui.screens.admin

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.rentdrive.BuildConfig
import com.example.rentdrive.R
import com.example.rentdrive.data.model.UserDto
import com.example.rentdrive.ui.components.AuthenticatedDocumentImage
import com.example.rentdrive.ui.components.InfoRow
import com.example.rentdrive.ui.components.RentDrivePillTab
import com.example.rentdrive.ui.components.StatusBadge
import com.example.rentdrive.ui.components.rentDriveInputColors
import com.example.rentdrive.ui.theme.BorderSubtle
import com.example.rentdrive.ui.theme.BrandPrimary
import com.example.rentdrive.ui.theme.InkPrimary
import com.example.rentdrive.ui.theme.InkSecondary
import com.example.rentdrive.ui.theme.StatusDangerFg
import com.example.rentdrive.ui.theme.SurfaceWhite
import com.example.rentdrive.utils.AppConstants

@Composable
internal fun UserVerificationReviewDialog(
    user: UserDto,
    accessToken: String?,
    isSubmitting: Boolean,
    onReject: () -> Unit,
    onApprove: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = SurfaceWhite,
        shape = RoundedCornerShape(dimensionResource(R.dimen.radius_dialog)),
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Verifikasi Dokumen", fontWeight = FontWeight.Bold, color = InkPrimary)
                StatusBadge(user.statusVerifikasi)
            }
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                InfoRow("Nama", user.namaLengkap)
                InfoRow("Telepon", user.noTelepon)
                InfoRow("Alamat", user.alamat ?: "-")
                InfoRow(stringResource(R.string.field_ktp), user.noKtp ?: "-")
                InfoRow(stringResource(R.string.field_sim), user.noSim ?: "-")

                HorizontalDivider(color = BorderSubtle)

                Text("Foto KTP", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = InkPrimary)
                AuthenticatedDocumentImage(
                    url = user.ktpDocumentUrl(BuildConfig.BASE_URL),
                    accessToken = accessToken,
                    contentDescription = "Foto KTP ${user.namaLengkap}",
                    modifier = Modifier.fillMaxWidth().height(150.dp).clip(RoundedCornerShape(14.dp))
                )

                Text("Foto SIM", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = InkPrimary)
                AuthenticatedDocumentImage(
                    url = user.simDocumentUrl(BuildConfig.BASE_URL),
                    accessToken = accessToken,
                    contentDescription = "Foto SIM ${user.namaLengkap}",
                    modifier = Modifier.fillMaxWidth().height(150.dp).clip(RoundedCornerShape(14.dp))
                )
            }
        },
        confirmButton = {
            Row(horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_small))) {
                OutlinedButton(
                    onClick = onReject,
                    enabled = !isSubmitting,
                    shape = RoundedCornerShape(dimensionResource(R.dimen.padding_card)),
                    border = BorderStroke(1.dp, StatusDangerFg.copy(alpha = 0.45f)),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = StatusDangerFg)
                ) { Text(stringResource(R.string.admin_verify_reject), fontWeight = FontWeight.SemiBold) }
                Button(
                    onClick = onApprove,
                    enabled = !isSubmitting,
                    shape = RoundedCornerShape(dimensionResource(R.dimen.padding_card)),
                    colors = ButtonDefaults.buttonColors(containerColor = BrandPrimary)
                ) { Text(stringResource(R.string.admin_verify_approve), fontWeight = FontWeight.SemiBold) }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_close), color = InkSecondary) }
        }
    )
}

@Composable
internal fun UserFormDialog(
    editingUser: UserDto?,
    isSubmitting: Boolean,
    onDismiss: () -> Unit,
    onSave: (nama: String, email: String, telp: String, password: String, role: String) -> Unit
) {
    var nama by remember(editingUser) { mutableStateOf(editingUser?.namaLengkap.orEmpty()) }
    var email by remember(editingUser) { mutableStateOf(editingUser?.email.orEmpty()) }
    var telp by remember(editingUser) { mutableStateOf(editingUser?.noTelepon.orEmpty()) }
    var password by remember(editingUser) { mutableStateOf("") }
    var role by remember(editingUser) { mutableStateOf(editingUser?.role ?: AppConstants.Roles.PELANGGAN) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = SurfaceWhite,
        shape = RoundedCornerShape(dimensionResource(R.dimen.radius_dialog)),
        title = {
            Text(
                if (editingUser == null) "Tambah Pengguna Baru" else "Ubah Data Pengguna",
                fontWeight = FontWeight.Bold,
                color = InkPrimary
            )
        },
        text = {
            val colors = rentDriveInputColors()
            val radius = dimensionResource(R.dimen.radius_input)
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = nama, onValueChange = { nama = it },
                    label = { Text(stringResource(R.string.field_full_name)) }, singleLine = true,
                    shape = RoundedCornerShape(radius), colors = colors, modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = email, onValueChange = { email = it },
                    label = { Text(stringResource(R.string.field_email)) }, enabled = editingUser == null,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email), singleLine = true,
                    shape = RoundedCornerShape(radius), colors = colors, modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = telp, onValueChange = { telp = it },
                    label = { Text(stringResource(R.string.field_phone)) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone), singleLine = true,
                    shape = RoundedCornerShape(radius), colors = colors, modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = password, onValueChange = { password = it },
                    label = { Text(if (editingUser == null) stringResource(R.string.field_password) else "Kata Sandi Baru (Opsional)") },
                    visualTransformation = PasswordVisualTransformation(), singleLine = true,
                    shape = RoundedCornerShape(radius), colors = colors, modifier = Modifier.fillMaxWidth()
                )
                Text("Peran Pengguna:", style = MaterialTheme.typography.labelMedium, color = InkSecondary)
                Row(horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_small))) {
                    AppConstants.Roles.ALL.forEach { itemRole ->
                        RentDrivePillTab(label = itemRole, selected = role == itemRole, onClick = { role = itemRole })
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(nama, email, telp, password, role) },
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
