package com.example.rentdrive.ui.screens.archive

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.DialogProperties
import com.example.rentdrive.R
import com.example.rentdrive.data.local.LocalDocumentPreview
import com.example.rentdrive.ui.theme.BorderSubtle
import com.example.rentdrive.ui.theme.BrandPrimary
import com.example.rentdrive.ui.theme.InkPrimary
import com.example.rentdrive.ui.theme.InkSecondary
import com.example.rentdrive.ui.theme.SurfaceMuted
import com.example.rentdrive.ui.theme.SurfaceWhite

@Composable
internal fun DocumentPreviewDialog(
    fileName: String,
    preview: LocalDocumentPreview,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
        modifier = Modifier
            .fillMaxWidth()
            .padding(
                horizontal = dimensionResource(R.dimen.padding_medium),
                vertical = dimensionResource(R.dimen.padding_xl)
            ),
        containerColor = SurfaceWhite,
        shape = RoundedCornerShape(dimensionResource(R.dimen.radius_dialog)),
        title = {
            Column {
                Text(
                    text = if (preview is LocalDocumentPreview.PdfPages) "Pratinjau Dokumen PDF" else "Pratinjau Dokumen",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = InkPrimary
                )
                Text(
                    text = fileName,
                    style = MaterialTheme.typography.bodySmall,
                    color = InkSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        },
        text = {
            when (preview) {
                is LocalDocumentPreview.PdfPages -> {
                    Column(
                        modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_card))
                    ) {
                        preview.pages.forEachIndexed { index, bitmap ->
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                if (preview.pages.size > 1) {
                                    Text(
                                        text = "Halaman ${index + 1} dari ${preview.pages.size}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = InkSecondary
                                    )
                                }
                                Surface(
                                    shape = RoundedCornerShape(dimensionResource(R.dimen.padding_card)),
                                    color = Color.White,
                                    border = BorderStroke(1.dp, BorderSubtle),
                                    shadowElevation = 2.dp
                                ) {
                                    Image(
                                        bitmap = bitmap.asImageBitmap(),
                                        contentDescription = "Halaman PDF ${index + 1}",
                                        contentScale = ContentScale.FillWidth,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .aspectRatio(bitmap.width.toFloat() / bitmap.height.toFloat())
                                            .clip(RoundedCornerShape(dimensionResource(R.dimen.padding_card)))
                                            .background(Color.White)
                                    )
                                }
                            }
                        }
                    }
                }
                is LocalDocumentPreview.PlainText -> {
                    Column(modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState())) {
                        Surface(shape = RoundedCornerShape(12.dp), color = SurfaceMuted) {
                            Text(
                                text = preview.text,
                                fontFamily = FontFamily.Monospace,
                                style = MaterialTheme.typography.bodySmall,
                                color = InkPrimary,
                                modifier = Modifier.padding(dimensionResource(R.dimen.padding_card))
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.action_close), color = BrandPrimary, fontWeight = FontWeight.Bold)
            }
        }
    )
}
