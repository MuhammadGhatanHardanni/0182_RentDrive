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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.rentdrive.R
import com.example.rentdrive.data.model.CategoryDto
import com.example.rentdrive.ui.components.ConfirmActionDialog
import com.example.rentdrive.ui.components.EmptyStateView
import com.example.rentdrive.ui.components.ErrorStateView
import com.example.rentdrive.ui.components.LoadingView
import com.example.rentdrive.ui.components.RentDriveSearchBar
import com.example.rentdrive.ui.components.rentDriveInputColors
import com.example.rentdrive.ui.theme.BorderSubtle
import com.example.rentdrive.ui.theme.BrandPrimary
import com.example.rentdrive.ui.theme.BrandSoftBg
import com.example.rentdrive.ui.theme.CanvasBg
import com.example.rentdrive.ui.theme.InkPrimary
import com.example.rentdrive.ui.theme.InkSecondary
import com.example.rentdrive.ui.theme.SurfaceWhite
import com.example.rentdrive.utils.Formatters
import com.example.rentdrive.utils.Validators
import com.example.rentdrive.viewmodel.CategoryViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminCategoriesScreen(
    viewModel: CategoryViewModel,
    onNavigateBack: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    var showFormDialog by remember { mutableStateOf(false) }
    var editingCategory by remember { mutableStateOf<CategoryDto?>(null) }
    var deletingCategory by remember { mutableStateOf<CategoryDto?>(null) }

    LaunchedEffect(Unit) {
        viewModel.loadCategories()
    }

    LaunchedEffect(uiState.errorMessage, uiState.successMessage) {
        uiState.errorMessage?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearMessages()
        }
        uiState.successMessage?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearMessages()
        }
    }

    Scaffold(
        containerColor = CanvasBg,
        topBar = {
            Column {
                TopAppBar(
                    title = {
                        Column {
                            Text(
                                stringResource(R.string.admin_categories_title),
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.ExtraBold,
                                color = InkPrimary
                            )
                            Text(
                                "${uiState.filteredCategories.size} kategori aktif",
                                style = MaterialTheme.typography.labelSmall,
                                color = InkSecondary
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = SurfaceWhite),
                    navigationIcon = {
                        IconButton(onClick = onNavigateBack) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali", tint = InkPrimary)
                        }
                    },
                    actions = {
                        IconButton(onClick = { viewModel.loadCategories() }) {
                            Icon(Icons.Default.Refresh, contentDescription = "Muat ulang", tint = BrandPrimary)
                        }
                    }
                )
                HorizontalDivider(color = BorderSubtle)
            }
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    editingCategory = null
                    showFormDialog = true
                },
                containerColor = BrandPrimary,
                contentColor = Color.White,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.navigationBarsPadding()
            ) {
                Icon(Icons.Default.Add, contentDescription = "Tambah kategori")
            }
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->
        PullToRefreshBox(
            isRefreshing = uiState.isLoading && uiState.allCategories.isNotEmpty(),
            onRefresh = { viewModel.loadCategories() },
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .navigationBarsPadding()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = dimensionResource(R.dimen.padding_medium))
            ) {
                Spacer(modifier = Modifier.height(14.dp))
                RentDriveSearchBar(
                    query = uiState.searchQuery,
                    onQueryChange = viewModel::onSearchQueryChange,
                    placeholder = "Cari nama kategori..."
                )
                Spacer(modifier = Modifier.height(12.dp))

                when {
                    uiState.isLoading && uiState.allCategories.isEmpty() -> LoadingView("Memuat kategori...")
                    uiState.errorMessage != null && uiState.allCategories.isEmpty() -> ErrorStateView(
                        message = uiState.errorMessage.orEmpty(),
                        onRetry = { viewModel.loadCategories() }
                    )
                    uiState.filteredCategories.isEmpty() -> EmptyStateView(
                        title = "Kategori Kosong",
                        subtitle = "Tambahkan kategori kendaraan beserta tarif denda keterlambatan per hari.",
                        icon = Icons.Default.Category
                    )
                    else -> {
                        LazyColumn(
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            contentPadding = PaddingValues(bottom = 84.dp)
                        ) {
                            items(uiState.filteredCategories, key = { it.id }) { cat ->
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(18.dp),
                                    colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
                                    border = BorderStroke(1.dp, BorderSubtle),
                                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(14.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Surface(
                                            shape = RoundedCornerShape(12.dp),
                                            color = BrandSoftBg,
                                            modifier = Modifier.size(44.dp)
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Icon(
                                                    Icons.Default.Category,
                                                    contentDescription = null,
                                                    tint = BrandPrimary,
                                                    modifier = Modifier.size(21.dp)
                                                )
                                            }
                                        }
                                        Spacer(modifier = Modifier.width(12.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = cat.namaKategori,
                                                style = MaterialTheme.typography.titleMedium,
                                                fontWeight = FontWeight.Bold,
                                                color = InkPrimary
                                            )
                                            if (!cat.deskripsi.isNullOrBlank()) {
                                                Text(
                                                    text = cat.deskripsi,
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = InkSecondary
                                                )
                                            }
                                            Spacer(modifier = Modifier.height(6.dp))
                                            Text(
                                                text = "Denda: ${Formatters.formatRupiah(cat.dendaPerHari)} / hari",
                                                style = MaterialTheme.typography.bodyMedium,
                                                fontWeight = FontWeight.Bold,
                                                color = BrandPrimary
                                            )
                                            cat.jumlahUnit?.let { count ->
                                                Text(
                                                    text = "$count unit terdaftar",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = InkSecondary
                                                )
                                            }
                                        }
                                        IconButton(onClick = {
                                            editingCategory = cat
                                            showFormDialog = true
                                        }) {
                                            Icon(Icons.Default.Edit, contentDescription = "Ubah", tint = BrandPrimary)
                                        }
                                        IconButton(onClick = { deletingCategory = cat }) {
                                            Icon(
                                                Icons.Default.Delete,
                                                contentDescription = "Hapus",
                                                tint = MaterialTheme.colorScheme.error
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showFormDialog) {
        CategoryFormDialog(
            editingCategory = editingCategory,
            isSubmitting = uiState.isSubmitting,
            onDismiss = { showFormDialog = false },
            onSave = { nama, desc, denda ->
                viewModel.saveCategory(editingCategory?.id, nama, desc, denda) {
                    showFormDialog = false
                }
            }
        )
    }

    deletingCategory?.let { cat ->
        ConfirmActionDialog(
            title = "Hapus Kategori",
            message = "Apakah Anda yakin ingin menghapus kategori '${cat.namaKategori}'?",
            confirmText = "Hapus",
            onConfirm = {
                viewModel.deleteCategory(cat)
                deletingCategory = null
            },
            onDismiss = { deletingCategory = null }
        )
    }
}

@Composable
private fun CategoryFormDialog(
    editingCategory: CategoryDto?,
    isSubmitting: Boolean,
    onDismiss: () -> Unit,
    onSave: (nama: String, deskripsi: String, dendaRaw: String) -> Unit
) {
    var nama by remember(editingCategory) { mutableStateOf(editingCategory?.namaKategori.orEmpty()) }
    var deskripsi by remember(editingCategory) { mutableStateOf(editingCategory?.deskripsi.orEmpty()) }
    var denda by remember(editingCategory) {
        mutableStateOf(editingCategory?.dendaPerHari?.toLong()?.toString().orEmpty())
    }
    var namaErr by remember(editingCategory) { mutableStateOf<String?>(null) }
    var dendaErr by remember(editingCategory) { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = SurfaceWhite,
        shape = RoundedCornerShape(24.dp),
        title = {
            Text(
                if (editingCategory == null) "Tambah Kategori Baru" else "Ubah Kategori & Denda",
                fontWeight = FontWeight.Bold,
                color = InkPrimary
            )
        },
        text = {
            val colors = rentDriveInputColors()
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = nama,
                    onValueChange = { nama = it; namaErr = null },
                    label = { Text("Nama Kategori") },
                    placeholder = { Text("Contoh: MPV, SUV, City Car") },
                    isError = namaErr != null,
                    supportingText = namaErr?.let { { Text(it) } },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = colors,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = deskripsi,
                    onValueChange = { deskripsi = it },
                    label = { Text("Deskripsi (Opsional)") },
                    minLines = 2,
                    shape = RoundedCornerShape(14.dp),
                    colors = colors,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = denda,
                    onValueChange = { denda = it.filter { c -> c.isDigit() }; dendaErr = null },
                    label = { Text("Denda Keterlambatan / Hari (Rp)") },
                    placeholder = { Text("Contoh: 50000") },
                    isError = dendaErr != null,
                    supportingText = dendaErr?.let { { Text(it) } },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = colors,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    namaErr = Validators.validateRequired(nama, "Nama kategori")
                        ?: Validators.validateMaxLength(nama, "Nama kategori", 50)
                    dendaErr = Validators.validateNonNegativeNumber(denda, "Denda keterlambatan per hari")
                    if (namaErr == null && dendaErr == null) {
                        onSave(nama, deskripsi, denda)
                    }
                },
                enabled = !isSubmitting,
                colors = ButtonDefaults.buttonColors(containerColor = BrandPrimary),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Simpan", fontWeight = FontWeight.SemiBold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Batal", color = InkSecondary) }
        }
    )
}
