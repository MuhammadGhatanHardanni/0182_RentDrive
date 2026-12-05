package com.example.rentdrive.ui.screens.archive

import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Download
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
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.rentdrive.R
import com.example.rentdrive.data.local.LocalDocumentItem
import com.example.rentdrive.ui.components.ConfirmActionDialog
import com.example.rentdrive.ui.components.EmptyStateView
import com.example.rentdrive.ui.components.LoadingView
import com.example.rentdrive.ui.theme.BorderSubtle
import com.example.rentdrive.ui.theme.BrandPrimary
import com.example.rentdrive.ui.theme.BrandTintBg
import com.example.rentdrive.ui.theme.CanvasBg
import com.example.rentdrive.ui.theme.InkPrimary
import com.example.rentdrive.ui.theme.InkSecondary
import com.example.rentdrive.ui.theme.StatusDangerBg
import com.example.rentdrive.ui.theme.StatusDangerFg
import com.example.rentdrive.ui.theme.SurfaceWhite
import com.example.rentdrive.viewmodel.LocalArchiveViewModel
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LocalArchiveScreen(
    viewModel: LocalArchiveViewModel,
    title: String = stringResource(R.string.archive_title_customer),
    subtitle: String = stringResource(R.string.archive_subtitle_customer),
    showBackButton: Boolean = true,
    onNavigateBack: () -> Unit = {}
) {
    val snackbarHostState = remember { SnackbarHostState() }

    Scaffold(
        containerColor = CanvasBg,
        topBar = {
            Column {
                TopAppBar(
                    title = {
                        Column {
                            Text(title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = InkPrimary)
                            Text(subtitle, style = MaterialTheme.typography.labelSmall, color = InkSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = SurfaceWhite),
                    navigationIcon = {
                        if (showBackButton) {
                            IconButton(onClick = onNavigateBack) {
                                Icon(Icons.AutoMirrored.Filled.ArrowBack, stringResource(R.string.action_back), tint = InkPrimary)
                            }
                        }
                    },
                    actions = {
                        IconButton(onClick = { viewModel.loadDocuments() }) {
                            Icon(Icons.Default.Refresh, stringResource(R.string.action_refresh), tint = BrandPrimary)
                        }
                    }
                )
                HorizontalDivider(color = BorderSubtle)
            }
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->
        LocalDocumentListContent(
            viewModel = viewModel,
            snackbarHostState = snackbarHostState,
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .then(if (showBackButton) Modifier.navigationBarsPadding() else Modifier)
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LocalDocumentListContent(
    viewModel: LocalArchiveViewModel,
    snackbarHostState: SnackbarHostState,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var pendingDeleteDoc by remember { mutableStateOf<LocalDocumentItem?>(null) }
    var pendingExportDoc by remember { mutableStateOf<LocalDocumentItem?>(null) }

    val exportPdfLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/pdf")) { uri ->
        pendingExportDoc?.let { if (uri != null) viewModel.exportDocument(it.fileName, uri) }
        pendingExportDoc = null
    }
    val exportTxtLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("text/plain")) { uri ->
        pendingExportDoc?.let { if (uri != null) viewModel.exportDocument(it.fileName, uri) }
        pendingExportDoc = null
    }

    LaunchedEffect(Unit) { viewModel.loadDocuments() }
    LaunchedEffect(uiState.errorMessage, uiState.successMessage) {
        uiState.errorMessage?.let { snackbarHostState.showSnackbar(it); viewModel.clearMessages() }
        uiState.successMessage?.let { snackbarHostState.showSnackbar(it); viewModel.clearMessages() }
    }

    PullToRefreshBox(
        isRefreshing = uiState.isLoading && uiState.documents.isNotEmpty(),
        onRefresh = { viewModel.loadDocuments() },
        modifier = modifier
    ) {
        when {
            uiState.isLoading && uiState.documents.isEmpty() -> LoadingView()
            uiState.documents.isEmpty() -> EmptyStateView(
                title = stringResource(R.string.archive_empty_title),
                subtitle = stringResource(R.string.archive_empty_subtitle),
                icon = Icons.Default.PictureAsPdf
            )
            else -> {
                val formatter = remember { SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.forLanguageTag("id-ID")) }
                LazyColumn(
                    modifier = Modifier.fillMaxSize().padding(horizontal = dimensionResource(R.dimen.padding_medium)),
                    contentPadding = PaddingValues(top = 14.dp, bottom = dimensionResource(R.dimen.padding_xl)),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    item {
                        Text(
                            text = "${uiState.documents.size} dokumen tersimpan · Dapat dibuka tanpa internet",
                            style = MaterialTheme.typography.labelMedium,
                            color = InkSecondary
                        )
                    }
                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(dimensionResource(R.dimen.radius_card)),
                            colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
                            border = BorderStroke(1.dp, BorderSubtle),
                            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                        ) {
                            Column(modifier = Modifier.fillMaxWidth()) {
                                uiState.documents.forEachIndexed { index, doc ->
                                    LocalDocumentRow(
                                        doc = doc,
                                        formattedDate = formatter.format(Date(doc.lastModifiedMillis)),
                                        onOpen = { viewModel.openDocument(doc.fileName) },
                                        onExport = {
                                            pendingExportDoc = doc
                                            if (doc.isPdf) exportPdfLauncher.launch(doc.fileName)
                                            else exportTxtLauncher.launch(doc.fileName)
                                        },
                                        onOpenExternal = {
                                            viewModel.createExternalViewIntent(doc.fileName)
                                                .onSuccess { intent ->
                                                    runCatching { context.startActivity(Intent.createChooser(intent, "Buka berkas")) }
                                                        .onFailure { scope.launch { snackbarHostState.showSnackbar("Tidak ada aplikasi penampil dokumen.") } }
                                                }
                                                .onFailure { err ->
                                                    scope.launch { snackbarHostState.showSnackbar(err.localizedMessage ?: "Gagal membuka berkas.") }
                                                }
                                        },
                                        onDelete = { pendingDeleteDoc = doc }
                                    )
                                    if (index < uiState.documents.lastIndex) {
                                        HorizontalDivider(color = BorderSubtle, modifier = Modifier.padding(horizontal = 14.dp))
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    val selectedFile = uiState.selectedFileName
    val preview = uiState.selectedPreview
    if (selectedFile != null && preview != null) {
        DocumentPreviewDialog(selectedFile, preview, viewModel::closeDocumentPreview)
    }

    pendingDeleteDoc?.let { doc ->
        ConfirmActionDialog(
            title = "Hapus Dokumen",
            message = "Apakah Anda yakin ingin menghapus '${doc.fileName}' dari penyimpanan perangkat?",
            confirmText = stringResource(R.string.action_delete),
            onConfirm = { viewModel.deleteDocument(doc.fileName); pendingDeleteDoc = null },
            onDismiss = { pendingDeleteDoc = null }
        )
    }
}

@Composable
private fun LocalDocumentRow(
    doc: LocalDocumentItem,
    formattedDate: String,
    onOpen: () -> Unit,
    onExport: () -> Unit,
    onOpenExternal: () -> Unit,
    onDelete: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onOpen)
            .padding(horizontal = 14.dp, vertical = dimensionResource(R.dimen.padding_card))
    ) {
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = if (doc.isPdf) StatusDangerBg else BrandTintBg,
                modifier = Modifier.size(42.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = if (doc.isPdf) Icons.Default.PictureAsPdf else Icons.Default.Description,
                        contentDescription = null,
                        tint = if (doc.isPdf) StatusDangerFg else BrandPrimary,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.width(dimensionResource(R.dimen.padding_card)))
            Column(modifier = Modifier.weight(1f)) {
                Text(doc.fileName, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = InkPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Spacer(modifier = Modifier.height(2.dp))
                Text("${doc.documentType} · $formattedDate · ${formatFileSize(doc.sizeBytes)}", style = MaterialTheme.typography.bodySmall, color = InkSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth().padding(top = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Ketuk untuk pratinjau", style = MaterialTheme.typography.labelSmall, color = BrandPrimary, fontWeight = FontWeight.SemiBold)
            Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                IconButton(onClick = onExport, modifier = Modifier.size(34.dp)) {
                    Icon(Icons.Default.Download, "Simpan", tint = BrandPrimary, modifier = Modifier.size(19.dp))
                }
                IconButton(onClick = onOpenExternal, modifier = Modifier.size(34.dp)) {
                    Icon(Icons.AutoMirrored.Filled.OpenInNew, "Buka eksternal", tint = InkPrimary, modifier = Modifier.size(19.dp))
                }
                IconButton(onClick = onDelete, modifier = Modifier.size(34.dp)) {
                    Icon(Icons.Default.Delete, stringResource(R.string.action_delete), tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(19.dp))
                }
            }
        }
    }
}

private fun formatFileSize(bytes: Long): String = when {
    bytes < 1024 -> "$bytes B"
    bytes < 1024 * 1024 -> "${bytes / 1024} KB"
    else -> String.format(Locale.US, "%.1f MB", bytes / (1024f * 1024f))
}
