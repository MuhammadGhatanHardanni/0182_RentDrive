package com.example.rentdrive.ui.screens.profile

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import com.example.rentdrive.R
import com.example.rentdrive.ui.components.rentDriveInputColors
import com.example.rentdrive.ui.theme.BrandPrimary
import com.example.rentdrive.ui.theme.InkPrimary
import com.example.rentdrive.ui.theme.InkSecondary
import com.example.rentdrive.ui.theme.SurfaceWhite
import com.example.rentdrive.utils.Validators

@Composable
internal fun EditPersonalInfoDialog(
    initialName: String,
    initialPhone: String,
    initialAlamat: String,
    isSaving: Boolean,
    onSave: (name: String, phone: String, alamat: String) -> Unit,
    onDismiss: () -> Unit
) {
    var name by remember(initialName) { mutableStateOf(initialName) }
    var phone by remember(initialPhone) { mutableStateOf(initialPhone) }
    var alamat by remember(initialAlamat) { mutableStateOf(initialAlamat) }
    var nameErr by remember(initialName) { mutableStateOf<String?>(null) }
    var phoneErr by remember(initialPhone) { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = SurfaceWhite,
        shape = RoundedCornerShape(dimensionResource(R.dimen.radius_dialog)),
        title = { Text(stringResource(R.string.profile_personal_info), fontWeight = FontWeight.Bold, color = InkPrimary) },
        text = {
            val colors = rentDriveInputColors()
            val radius = dimensionResource(R.dimen.radius_input)
            Column(verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_small))) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it; nameErr = null },
                    label = { Text(stringResource(R.string.field_full_name)) },
                    isError = nameErr != null,
                    supportingText = nameErr?.let { { Text(it) } },
                    singleLine = true,
                    shape = RoundedCornerShape(radius),
                    colors = colors,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it; phoneErr = null },
                    label = { Text(stringResource(R.string.field_phone)) },
                    isError = phoneErr != null,
                    supportingText = phoneErr?.let { { Text(it) } },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    singleLine = true,
                    shape = RoundedCornerShape(radius),
                    colors = colors,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = alamat,
                    onValueChange = { alamat = it },
                    label = { Text(stringResource(R.string.field_address)) },
                    minLines = 2,
                    shape = RoundedCornerShape(radius),
                    colors = colors,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    nameErr = Validators.validateRequired(name, "Nama lengkap")
                        ?: Validators.validateMaxLength(name, "Nama lengkap", 100)
                    phoneErr = Validators.validatePhone(phone)
                    if (nameErr == null && phoneErr == null) {
                        onSave(name, phone, alamat)
                    }
                },
                enabled = !isSaving,
                colors = ButtonDefaults.buttonColors(containerColor = BrandPrimary),
                shape = RoundedCornerShape(dimensionResource(R.dimen.padding_card))
            ) { Text(stringResource(R.string.action_save)) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_cancel), color = InkSecondary) }
        }
    )
}

@Composable
internal fun ChangePasswordDialog(
    isSaving: Boolean,
    onSave: (newPassword: String) -> Unit,
    onDismiss: () -> Unit
) {
    var newPass by remember { mutableStateOf("") }
    var confirmPass by remember { mutableStateOf("") }
    var passErr by remember { mutableStateOf<String?>(null) }
    var confirmErr by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = SurfaceWhite,
        shape = RoundedCornerShape(dimensionResource(R.dimen.radius_dialog)),
        title = { Text(stringResource(R.string.profile_change_password), fontWeight = FontWeight.Bold, color = InkPrimary) },
        text = {
            val colors = rentDriveInputColors()
            val radius = dimensionResource(R.dimen.radius_input)
            Column(verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_small))) {
                OutlinedTextField(
                    value = newPass,
                    onValueChange = { newPass = it; passErr = null; if (confirmPass.isNotEmpty()) confirmErr = null },
                    label = { Text(stringResource(R.string.field_password_min_hint)) },
                    isError = passErr != null,
                    supportingText = passErr?.let { { Text(it) } },
                    visualTransformation = PasswordVisualTransformation(),
                    singleLine = true,
                    shape = RoundedCornerShape(radius),
                    colors = colors,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = confirmPass,
                    onValueChange = { confirmPass = it; confirmErr = null },
                    label = { Text("Konfirmasi Kata Sandi Baru") },
                    isError = confirmErr != null,
                    supportingText = confirmErr?.let { { Text(it) } },
                    visualTransformation = PasswordVisualTransformation(),
                    singleLine = true,
                    shape = RoundedCornerShape(radius),
                    colors = colors,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    passErr = Validators.validatePassword(newPass, required = true)
                    confirmErr = Validators.validatePasswordConfirmation(newPass, confirmPass)
                    if (passErr == null && confirmErr == null) {
                        onSave(newPass)
                    }
                },
                enabled = !isSaving,
                colors = ButtonDefaults.buttonColors(containerColor = BrandPrimary),
                shape = RoundedCornerShape(dimensionResource(R.dimen.padding_card))
            ) { Text(stringResource(R.string.action_save)) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_cancel), color = InkSecondary) }
        }
    )
}
