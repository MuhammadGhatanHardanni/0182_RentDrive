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
