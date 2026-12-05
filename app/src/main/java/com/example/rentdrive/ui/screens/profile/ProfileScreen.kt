package com.example.rentdrive.ui.screens.profile

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.rentdrive.R
import com.example.rentdrive.ui.components.ConfirmActionDialog
import com.example.rentdrive.ui.components.LoadingView
import com.example.rentdrive.ui.components.StatusBadge
import com.example.rentdrive.ui.theme.BorderSubtle
import com.example.rentdrive.ui.theme.BrandPrimary
import com.example.rentdrive.ui.theme.BrandTealMid
import com.example.rentdrive.ui.theme.BrandTintBg
import com.example.rentdrive.ui.theme.CanvasBg
import com.example.rentdrive.ui.theme.InkPrimary
import com.example.rentdrive.ui.theme.InkSecondary
import com.example.rentdrive.ui.theme.InkTertiary
import com.example.rentdrive.ui.theme.StatusDangerBg
import com.example.rentdrive.ui.theme.StatusDangerFg
import com.example.rentdrive.ui.theme.SurfaceWhite
import com.example.rentdrive.utils.AppConstants
import com.example.rentdrive.viewmodel.AuthViewModel
import com.example.rentdrive.viewmodel.ProfileViewModel

private enum class ProfileDialogType { PERSONAL_INFO, PASSWORD }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    profileViewModel: ProfileViewModel,
    authViewModel: AuthViewModel,
    accessToken: String?,
    showBackButton: Boolean = false,
    onNavigateBack: () -> Unit = {},
    onOpenLocalArchive: () -> Unit,
    onLoggedOut: () -> Unit
) {
    val uiState by profileViewModel.uiState.collectAsStateWithLifecycle()
    val session by authViewModel.sessionState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current

    var activeDialog by remember { mutableStateOf<ProfileDialogType?>(null) }
    var showLogoutDialog by remember { mutableStateOf(false) }

    val profile = uiState.profile
    val currentName = profile?.namaLengkap ?: session.namaLengkap
    val currentEmail = profile?.email ?: session.email
    val currentPhone = profile?.noTelepon ?: session.noTelepon
    val currentRole = profile?.role ?: session.role
    val currentAlamat = profile?.alamat ?: session.alamat.orEmpty()
    val verificationStatus = profile?.statusVerifikasi ?: session.statusVerifikasi
    val isAdmin = currentRole.equals(AppConstants.Roles.ADMIN, ignoreCase = true)

    LaunchedEffect(Unit) { profileViewModel.loadProfile() }

    LaunchedEffect(uiState.errorMessage, uiState.successMessage) {
        uiState.errorMessage?.let { snackbarHostState.showSnackbar(it); profileViewModel.clearMessages() }
        uiState.successMessage?.let { snackbarHostState.showSnackbar(it); profileViewModel.clearMessages() }
    }

    Scaffold(
        containerColor = CanvasBg,
        topBar = {
            Column {
                TopAppBar(
                    title = {
                        Text(
                            text = stringResource(if (isAdmin) R.string.profile_admin_title else R.string.profile_title),
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.ExtraBold,
                            color = InkPrimary
                        )
                    },
                    navigationIcon = {
                        if (showBackButton) {
                            IconButton(onClick = onNavigateBack) {
                                Icon(Icons.AutoMirrored.Filled.ArrowBack, stringResource(R.string.action_back), tint = InkPrimary)
                            }
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = SurfaceWhite),
                    actions = {
                        IconButton(onClick = { profileViewModel.loadProfile() }) {
                            Icon(Icons.Default.Refresh, stringResource(R.string.action_refresh), tint = BrandPrimary)
                        }
                    }
                )
                HorizontalDivider(color = BorderSubtle)
            }
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->
        if (uiState.isLoading && profile == null) {
            LoadingView()
        } else {
            val initials = currentName.split(" ").mapNotNull { it.firstOrNull()?.uppercaseChar() }.take(2).joinToString("").ifBlank { "RD" }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .then(if (showBackButton) Modifier.navigationBarsPadding() else Modifier)
                    .verticalScroll(rememberScrollState())
                    .padding(dimensionResource(R.dimen.padding_medium)),
                verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_medium))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(dimensionResource(R.dimen.radius_card)))
                        .background(Brush.linearGradient(listOf(BrandPrimary, BrandTealMid)))
                        .clickable { activeDialog = ProfileDialogType.PERSONAL_INFO }
                        .padding(18.dp)
                ) {
                    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            shape = CircleShape,
                            color = Color.White.copy(alpha = 0.2f),
                            border = BorderStroke(1.5.dp, Color.White.copy(alpha = 0.85f)),
                            modifier = Modifier.size(dimensionResource(R.dimen.avatar_size_lg))
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(initials, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold, color = Color.White)
                            }
                        }
                        Spacer(modifier = Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(currentName.ifBlank { "Pengguna RentDrive" }, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold, color = Color.White, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text(currentEmail, style = MaterialTheme.typography.bodySmall, color = Color.White.copy(alpha = 0.85f), maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Spacer(modifier = Modifier.height(dimensionResource(R.dimen.padding_small)))
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                Surface(shape = RoundedCornerShape(50), color = Color.White.copy(alpha = 0.18f)) {
                                    Text(currentRole.ifBlank { "Pelanggan" }, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = Color.White, modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp))
                                }
                                if (!isAdmin) StatusBadge(verificationStatus)
                            }
                        }
                    }
                }

                if (!isAdmin) {
                    ProfileVerificationCard(
                        profile = profile,
                        verificationStatus = verificationStatus,
                        accessToken = accessToken,
                        isSubmitting = uiState.isSubmittingVerification,
                        onSubmit = { alamat, noKtp, noSim, ktpUri, simUri, onDone ->
                            profileViewModel.submitVerification(context, alamat, noKtp, noSim, ktpUri, simUri, onDone)
                        }
                    )
                }

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(dimensionResource(R.dimen.radius_card)),
                    colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
                    border = BorderStroke(1.dp, BorderSubtle),
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                ) {
                    Column {
                        ProfileMenuRow(Icons.Default.Person, stringResource(R.string.profile_personal_info), "$currentName · ${currentPhone.ifBlank { "Belum diisi" }}") {
                            activeDialog = ProfileDialogType.PERSONAL_INFO
                        }
                        HorizontalDivider(color = BorderSubtle, modifier = Modifier.padding(horizontal = dimensionResource(R.dimen.padding_medium)))
                        ProfileMenuRow(Icons.Default.Lock, stringResource(R.string.profile_change_password), "Perbarui kata sandi akun Anda") {
                            activeDialog = ProfileDialogType.PASSWORD
                        }
                        HorizontalDivider(color = BorderSubtle, modifier = Modifier.padding(horizontal = dimensionResource(R.dimen.padding_medium)))
                        ProfileMenuRow(
                            icon = Icons.Default.PictureAsPdf,
                            title = stringResource(if (isAdmin) R.string.archive_title_admin else R.string.archive_title_customer),
                            subtitle = "Buka dokumen PDF tersimpan tanpa internet",
                            onClick = onOpenLocalArchive
                        )
                        HorizontalDivider(color = BorderSubtle, modifier = Modifier.padding(horizontal = dimensionResource(R.dimen.padding_medium)))
                        ProfileMenuRow(
                            icon = Icons.AutoMirrored.Filled.Logout,
                            title = stringResource(R.string.profile_logout),
                            subtitle = "Akhiri sesi login pada perangkat ini",
                            iconTint = StatusDangerFg,
                            iconBg = StatusDangerBg,
                            titleColor = StatusDangerFg,
                            onClick = { showLogoutDialog = true }
                        )
                    }
                }
            }
        }
    }

    when (activeDialog) {
        ProfileDialogType.PERSONAL_INFO -> EditPersonalInfoDialog(
            initialName = currentName,
            initialPhone = currentPhone,
            initialAlamat = currentAlamat,
            isSaving = uiState.isSaving,
            onSave = { name, phone, alamat ->
                profileViewModel.updateProfile(name, phone, alamat) { activeDialog = null }
            },
            onDismiss = { activeDialog = null }
        )
        ProfileDialogType.PASSWORD -> ChangePasswordDialog(
            isSaving = uiState.isSaving,
            onSave = { newPass ->
                profileViewModel.updateProfile(currentName, currentPhone, currentAlamat, newPass) { activeDialog = null }
            },
            onDismiss = { activeDialog = null }
        )
        null -> Unit
    }

    if (showLogoutDialog) {
        ConfirmActionDialog(
            title = stringResource(R.string.profile_logout_confirm_title),
            message = stringResource(R.string.profile_logout_confirm_msg),
            confirmText = stringResource(R.string.profile_logout_confirm_btn),
            onConfirm = { showLogoutDialog = false; authViewModel.logout(onLoggedOut) },
            onDismiss = { showLogoutDialog = false }
        )
    }
}

@Composable
private fun ProfileMenuRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    iconTint: Color = BrandPrimary,
    iconBg: Color = BrandTintBg,
    titleColor: Color = InkPrimary,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = dimensionResource(R.dimen.padding_medium), vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Surface(shape = RoundedCornerShape(12.dp), color = iconBg, modifier = Modifier.size(38.dp)) {
            Box(contentAlignment = Alignment.Center) {
                Icon(icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(19.dp))
            }
        }
        Spacer(modifier = Modifier.width(dimensionResource(R.dimen.padding_card)))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = titleColor)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = InkSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = InkTertiary, modifier = Modifier.size(20.dp))
    }
}
