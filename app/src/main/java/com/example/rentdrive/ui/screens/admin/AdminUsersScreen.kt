package com.example.rentdrive.ui.screens.admin

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.rentdrive.R
import com.example.rentdrive.data.model.UserDto
import com.example.rentdrive.ui.components.ConfirmActionDialog
import com.example.rentdrive.ui.components.EmptyStateView
import com.example.rentdrive.ui.components.ErrorStateView
import com.example.rentdrive.ui.components.LoadingView
import com.example.rentdrive.ui.components.RentDrivePillTab
import com.example.rentdrive.ui.components.RentDriveSearchBar
import com.example.rentdrive.ui.components.StatusBadge
import com.example.rentdrive.ui.theme.BorderSubtle
import com.example.rentdrive.ui.theme.BrandOnSoft
import com.example.rentdrive.ui.theme.BrandPrimary
import com.example.rentdrive.ui.theme.BrandSoftBg
import com.example.rentdrive.ui.theme.CanvasBg
import com.example.rentdrive.ui.theme.InkPrimary
import com.example.rentdrive.ui.theme.InkSecondary
import com.example.rentdrive.ui.theme.StatusWarningFg
import com.example.rentdrive.ui.theme.SurfaceWhite
import com.example.rentdrive.utils.AppConstants
import com.example.rentdrive.viewmodel.UserManagementViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminUsersScreen(
    viewModel: UserManagementViewModel,
    accessToken: String?,
    onNavigateBack: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    var showFormDialog by remember { mutableStateOf(false) }
    var editingUser by remember { mutableStateOf<UserDto?>(null) }
    var reviewingUser by remember { mutableStateOf<UserDto?>(null) }
    var deletingUser by remember { mutableStateOf<UserDto?>(null) }

    LaunchedEffect(Unit) { viewModel.loadUsers() }
    LaunchedEffect(uiState.errorMessage, uiState.successMessage) {
        uiState.errorMessage?.let { snackbarHostState.showSnackbar(it); viewModel.clearMessages() }
        uiState.successMessage?.let { snackbarHostState.showSnackbar(it); viewModel.clearMessages() }
    }

    Scaffold(
        containerColor = CanvasBg,
        topBar = {
            Column {
                TopAppBar(
                    title = {
                        Column {
                            Text(stringResource(R.string.admin_users_title), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold, color = InkPrimary)
                            Text("${uiState.filteredUsers.size} akun terdaftar", style = MaterialTheme.typography.labelSmall, color = InkSecondary)
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = SurfaceWhite),
                    navigationIcon = {
                        IconButton(onClick = onNavigateBack) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, stringResource(R.string.action_back), tint = InkPrimary)
                        }
                    },
                    actions = {
                        IconButton(onClick = { viewModel.loadUsers() }) {
                            Icon(Icons.Default.Refresh, stringResource(R.string.action_refresh), tint = BrandPrimary)
                        }
                    }
                )
                HorizontalDivider(color = BorderSubtle)
            }
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { editingUser = null; showFormDialog = true },
                containerColor = BrandPrimary,
                contentColor = Color.White,
                shape = RoundedCornerShape(dimensionResource(R.dimen.padding_medium)),
                modifier = Modifier.navigationBarsPadding()
            ) { Icon(Icons.Default.Add, contentDescription = "Tambah pengguna") }
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->
        PullToRefreshBox(
            isRefreshing = uiState.isLoading && uiState.allUsers.isNotEmpty(),
            onRefresh = { viewModel.loadUsers() },
            modifier = Modifier.fillMaxSize().padding(padding).navigationBarsPadding()
        ) {
            Column(modifier = Modifier.fillMaxSize().padding(horizontal = dimensionResource(R.dimen.padding_medium))) {
                Spacer(modifier = Modifier.height(14.dp))
                RentDriveSearchBar(uiState.searchQuery, viewModel::onSearchQueryChange, "Cari nama, email, atau nomor KTP…")
                Spacer(modifier = Modifier.height(10.dp))

                LazyRow(horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_small))) {
                    items(AppConstants.VerificationStatus.FILTER_OPTIONS) { st ->
                        RentDrivePillTab(st, uiState.selectedStatusFilter == st, { viewModel.onStatusFilterChange(st) })
                    }
                }
                Spacer(modifier = Modifier.height(dimensionResource(R.dimen.padding_card)))

                when {
                    uiState.isLoading && uiState.allUsers.isEmpty() -> LoadingView()
                    uiState.errorMessage != null && uiState.allUsers.isEmpty() -> ErrorStateView(uiState.errorMessage.orEmpty(), viewModel::loadUsers)
                    uiState.filteredUsers.isEmpty() -> EmptyStateView(
                        title = "Pengguna Tidak Ditemukan",
                        subtitle = "Belum ada akun pengguna yang sesuai kriteria filter.",
                        icon = Icons.Default.Group
                    )
                    else -> {
                        LazyColumn(
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            contentPadding = PaddingValues(bottom = 84.dp)
                        ) {
                            items(uiState.filteredUsers, key = { it.id }) { user ->
                                UserListCard(
                                    user = user,
                                    isCurrentUser = user.id == viewModel.currentUserId,
                                    onEdit = { editingUser = user; showFormDialog = true },
                                    onDelete = { deletingUser = user },
                                    onReviewDocs = { reviewingUser = user }
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    reviewingUser?.let { user ->
        UserVerificationReviewDialog(
            user = user,
            accessToken = accessToken,
            isSubmitting = uiState.isSubmitting,
            onReject = { viewModel.verifyUser(user.id, AppConstants.VerificationStatus.DITOLAK); reviewingUser = null },
            onApprove = { viewModel.verifyUser(user.id, AppConstants.VerificationStatus.TERVERIFIKASI); reviewingUser = null },
            onDismiss = { reviewingUser = null }
        )
    }

    if (showFormDialog) {
        UserFormDialog(
            editingUser = editingUser,
            isSubmitting = uiState.isSubmitting,
            onDismiss = { showFormDialog = false },
            onSave = { nama, email, telp, password, role ->
                if (editingUser == null) {
                    viewModel.createUser(nama, email, telp, password, role) { showFormDialog = false }
                } else {
                    viewModel.updateUser(editingUser!!.id, nama, telp, role, password) { showFormDialog = false }
                }
            }
        )
    }

    deletingUser?.let { user ->
        ConfirmActionDialog(
            title = "Hapus Akun Pengguna",
            message = "Apakah Anda yakin ingin menghapus akun '${user.namaLengkap}' (${user.email})?",
            confirmText = stringResource(R.string.action_delete),
            onConfirm = { viewModel.deleteUser(user); deletingUser = null },
            onDismiss = { deletingUser = null }
        )
    }
}

@Composable
private fun UserListCard(
    user: UserDto,
    isCurrentUser: Boolean,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onReviewDocs: () -> Unit
) {
    val isPending = user.statusVerifikasi.equals(AppConstants.VerificationStatus.MENUNGGU, ignoreCase = true)
    val isPelanggan = !user.role.equals(AppConstants.Roles.ADMIN, ignoreCase = true)
    val initials = user.namaLengkap.split(" ").mapNotNull { it.firstOrNull()?.uppercaseChar() }.take(2).joinToString("").ifBlank { "U" }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(dimensionResource(R.dimen.radius_card)),
        colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
        border = BorderStroke(if (isPending) 1.5.dp else 1.dp, if (isPending) StatusWarningFg.copy(alpha = 0.55f) else BorderSubtle),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Surface(shape = CircleShape, color = BrandSoftBg, modifier = Modifier.size(44.dp)) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(initials, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = BrandOnSoft)
                    }
                }
                Spacer(modifier = Modifier.width(dimensionResource(R.dimen.padding_card)))
                Column(modifier = Modifier.weight(1f)) {
                    Text(user.namaLengkap, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = InkPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text("${user.email} · ${user.noTelepon}", style = MaterialTheme.typography.bodySmall, color = InkSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        StatusBadge(user.role)
                        if (isPelanggan) StatusBadge(user.statusVerifikasi)
                    }
                }
                IconButton(onClick = onEdit) { Icon(Icons.Default.Edit, stringResource(R.string.action_edit), tint = BrandPrimary) }
                IconButton(onClick = onDelete, enabled = !isCurrentUser) {
                    Icon(Icons.Default.Delete, stringResource(R.string.action_delete), tint = if (isCurrentUser) BorderSubtle else MaterialTheme.colorScheme.error)
                }
            }
            if (isPelanggan && (!user.noKtp.isNullOrBlank() || isPending)) {
                HorizontalDivider(color = BorderSubtle)
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("KTP: ${user.noKtp ?: "-"} · SIM: ${user.noSim ?: "-"}", style = MaterialTheme.typography.labelSmall, color = InkSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
                    OutlinedButton(
                        onClick = onReviewDocs,
                        shape = RoundedCornerShape(dimensionResource(R.dimen.radius_small)),
                        border = BorderStroke(1.dp, BrandPrimary),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Icon(Icons.Default.VerifiedUser, null, tint = BrandPrimary, modifier = Modifier.size(15.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(if (isPending) "Tinjau KTP & SIM" else "Lihat Dokumen", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = BrandPrimary)
                    }
                }
            }
        }
    }
}
