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
import androidx.compose.ui.platform.LocalContext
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
import com.example.rentdrive.utils.DocumentFileValidator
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
    var ktpSizeLabel by remember { mutableStateOf<String?>(null) }
    var simSizeLabel by remember { mutableStateOf<String?>(null) }
    var verError by remember { mutableStateOf<String?>(null) }
    val context = LocalContext.current

    val ktpPicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) {
            val meta = DocumentFileValidator.inspect(context, uri)
            val err = Validators.validateDocumentImage(meta.mimeType, meta.sizeBytes, "foto KTP")
            if (err != null) {
                verError = err
            } else {
                ktpUri = uri
                ktpSizeLabel = meta.sizeBytes?.let(Validators::formatFileSizeReadable)
                verError = null
            }
        }
    }
    val simPicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) {
            val meta = DocumentFileValidator.inspect(context, uri)
            val err = Validators.validateDocumentImage(meta.mimeType, meta.sizeBytes, "foto SIM")
            if (err != null) {
                verError = err
            } else {
                simUri = uri
                simSizeLabel = meta.sizeBytes?.let(Validators::formatFileSizeReadable)
                verError = null
            }
        }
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

                val ktpUrl = profile?.ktpDocumentUrl(BuildConfig.BASE_URL)
                val simUrl = profile?.simDocumentUrl(BuildConfig.BASE_URL)
                if (ktpUrl != null || simUrl != null) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text("Foto KTP", style = MaterialTheme.typography.labelSmall, color = InkSecondary)
                            AuthenticatedDocumentImage(
                                url = ktpUrl, accessToken = accessToken, contentDescription = "Foto KTP",
                                modifier = Modifier.fillMaxWidth().height(92.dp).clip(RoundedCornerShape(12.dp))
                            )
                        }
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text("Foto SIM", style = MaterialTheme.typography.labelSmall, color = InkSecondary)
                            AuthenticatedDocumentImage(
                                url = simUrl, accessToken = accessToken, contentDescription = "Foto SIM",
                                modifier = Modifier.fillMaxWidth().height(92.dp).clip(RoundedCornerShape(12.dp))
                            )
                        }
                    }
                }
            } else {
                Text(
                    text = if (verificationStatus == AppConstants.VerificationStatus.DITOLAK) {
                        "Verifikasi sebelumnya ditolak. Perbaiki data dan unggah ulang foto KTP serta SIM yang jelas."
                    } else {
                        "Lengkapi alamat, nomor KTP, nomor SIM, serta foto dokumen (JPG/PNG maks. 2 MB) untuk menyewa kendaraan."
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = if (verificationStatus == AppConstants.VerificationStatus.DITOLAK) StatusDangerFg else InkSecondary
                )

                val colors = rentDriveInputColors()
                val radius = dimensionResource(R.dimen.radius_input)
                OutlinedTextField(
                    value = verAlamat, onValueChange = { verAlamat = it; verError = null },
                    label = { Text(stringResource(R.string.field_address)) }, minLines = 2,
                    shape = RoundedCornerShape(radius), colors = colors, modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = verKtp, onValueChange = { verKtp = it.filter(Char::isDigit).take(16); verError = null },
                    label = { Text(stringResource(R.string.field_ktp)) },
                    placeholder = { Text(stringResource(R.string.field_ktp_hint), color = InkTertiary) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true,
                    shape = RoundedCornerShape(radius), colors = colors, modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = verSim, onValueChange = { verSim = it; verError = null },
                    label = { Text(stringResource(R.string.field_sim)) }, singleLine = true,
                    shape = RoundedCornerShape(radius), colors = colors, modifier = Modifier.fillMaxWidth()
                )

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    DocumentPickerBox(
                        label = "Foto KTP",
                        selectedUri = ktpUri,
                        sizeLabel = ktpSizeLabel,
                        onClick = { ktpPicker.launch("image/*") },
                        modifier = Modifier.weight(1f)
                    )
                    DocumentPickerBox(
                        label = "Foto SIM",
                        selectedUri = simUri,
                        sizeLabel = simSizeLabel,
                        onClick = { simPicker.launch("image/*") },
                        modifier = Modifier.weight(1f)
                    )
                }

                verError?.let {
                    Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
                }

                RentDrivePrimaryButton(
                    text = stringResource(R.string.profile_submit_verification),
                    isLoading = isSubmitting,
                    showArrow = false,
                    onClick = {
                        verError = Validators.validateRequired(verAlamat, "Alamat")
                            ?: Validators.validateKtp(verKtp)
                            ?: Validators.validateSim(verSim)
                            ?: (if (ktpUri == null && profile?.fotoKtp.isNullOrBlank()) "Silakan pilih foto KTP terlebih dahulu." else null)
                            ?: (if (simUri == null && profile?.fotoSim.isNullOrBlank()) "Silakan pilih foto SIM terlebih dahulu." else null)
                        if (verError == null) {
                            onSubmit(verAlamat, verKtp, verSim, ktpUri, simUri) {
                                ktpUri = null
                                simUri = null
                                ktpSizeLabel = null
                                simSizeLabel = null
                            }
                        }
                    }
                )
            }
        }
    }
}

@Composable
private fun DocumentPickerBox(
    label: String,
    selectedUri: Uri?,
    sizeLabel: String?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.height(96.dp).clip(RoundedCornerShape(14.dp)).clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        color = SurfaceMuted,
        border = BorderStroke(1.dp, if (selectedUri != null) BrandPrimary else BorderSubtle)
    ) {
        if (selectedUri != null) {
            Box(modifier = Modifier.fillMaxSize()) {
                AsyncImage(model = selectedUri, contentDescription = label, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
                Surface(color = BrandPrimary.copy(alpha = 0.82f), shape = RoundedCornerShape(topStart = 8.dp), modifier = Modifier.align(Alignment.BottomEnd)) {
                    val badgeText = if (sizeLabel != null) "$label • $sizeLabel" else label
                    Text(badgeText, style = MaterialTheme.typography.labelSmall, color = Color.White, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp))
                }
            }
        } else {
            Column(
                modifier = Modifier.fillMaxSize().padding(10.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Icon(Icons.Default.AddPhotoAlternate, contentDescription = label, tint = BrandPrimary, modifier = Modifier.size(24.dp))
                Spacer(modifier = Modifier.height(6.dp))
                Text("Unggah $label", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.SemiBold, color = InkPrimary)
            }
        }
    }
}
