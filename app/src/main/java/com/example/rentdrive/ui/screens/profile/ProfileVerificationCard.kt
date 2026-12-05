package com.example.rentdrive.ui.screens.profile

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.rentdrive.BuildConfig
import com.example.rentdrive.R
import com.example.rentdrive.data.model.UserDto
import com.example.rentdrive.ui.components.AuthenticatedDocumentImage
import com.example.rentdrive.ui.components.InfoRow
import com.example.rentdrive.ui.components.RentDrivePrimaryButton
import com.example.rentdrive.ui.components.StatusBadge
import com.example.rentdrive.ui.components.rentDriveInputColors
import com.example.rentdrive.ui.theme.BorderSubtle
import com.example.rentdrive.ui.theme.BrandPrimary
import com.example.rentdrive.ui.theme.InkPrimary
import com.example.rentdrive.ui.theme.InkSecondary
import com.example.rentdrive.ui.theme.InkTertiary
import com.example.rentdrive.ui.theme.StatusDangerFg
import com.example.rentdrive.ui.theme.SurfaceMuted
import com.example.rentdrive.ui.theme.SurfaceWhite
import com.example.rentdrive.utils.AppConstants
import com.example.rentdrive.utils.Validators

@Composable
internal fun ProfileVerificationCard(
    profile: UserDto?,
    verificationStatus: String,
    accessToken: String?,
    isSubmitting: Boolean,
    onSubmit: (alamat: String, noKtp: String, noSim: String, ktpUri: Uri?, simUri: Uri?, onDone: () -> Unit) -> Unit
) {
    var verAlamat by remember(profile?.alamat) { mutableStateOf(profile?.alamat.orEmpty()) }
    var verKtp by remember(profile?.noKtp) { mutableStateOf(profile?.noKtp.orEmpty()) }
    var verSim by remember(profile?.noSim) { mutableStateOf(profile?.noSim.orEmpty()) }
    var ktpUri by remember { mutableStateOf<Uri?>(null) }
    var simUri by remember { mutableStateOf<Uri?>(null) }
    var verError by remember { mutableStateOf<String?>(null) }

    val ktpPicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) { ktpUri = uri; verError = null }
    }
    val simPicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) { simUri = uri; verError = null }
    }

    val canSubmit = verificationStatus == AppConstants.VerificationStatus.BELUM ||
        verificationStatus == AppConstants.VerificationStatus.DITOLAK

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(dimensionResource(R.dimen.radius_card)),
        colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
        border = BorderStroke(1.dp, BorderSubtle),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(
            modifier = Modifier.padding(dimensionResource(R.dimen.padding_medium)),
            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_card))
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(stringResource(R.string.profile_verification_title), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = InkPrimary)
                StatusBadge(verificationStatus)
            }

            if (!canSubmit) {
                Text(
                    text = if (verificationStatus == AppConstants.VerificationStatus.TERVERIFIKASI) {
                        "Akun Anda telah terverifikasi dan dapat langsung mengajukan penyewaan kendaraan."
                    } else {
                        "Dokumen Anda sedang ditinjau oleh admin. Mohon menunggu persetujuan."
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = InkSecondary
                )
                HorizontalDivider(color = BorderSubtle)
                InfoRow("Alamat", profile?.alamat ?: "-")
                InfoRow(stringResource(R.string.field_ktp), profile?.noKtp ?: "-")
                InfoRow(stringResource(R.string.field_sim), profile?.noSim ?: "-")
