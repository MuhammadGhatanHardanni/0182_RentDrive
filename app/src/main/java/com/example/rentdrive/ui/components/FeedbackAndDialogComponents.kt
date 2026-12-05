package com.example.rentdrive.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Inbox
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.rentdrive.R
import com.example.rentdrive.ui.theme.BrandOnSoft
import com.example.rentdrive.ui.theme.BrandPrimary
import com.example.rentdrive.ui.theme.BrandSoftBg
import com.example.rentdrive.ui.theme.BrandTintBg
import com.example.rentdrive.ui.theme.InkPrimary
import com.example.rentdrive.ui.theme.InkSecondary
import com.example.rentdrive.ui.theme.StatusDangerBg
import com.example.rentdrive.ui.theme.StatusDangerFg
import com.example.rentdrive.ui.theme.StatusInfoBg
import com.example.rentdrive.ui.theme.StatusInfoFg
import com.example.rentdrive.ui.theme.StatusNeutralBg
import com.example.rentdrive.ui.theme.StatusNeutralFg
import com.example.rentdrive.ui.theme.StatusSuccessBg
import com.example.rentdrive.ui.theme.StatusSuccessFg
import com.example.rentdrive.ui.theme.StatusWarningBg
import com.example.rentdrive.ui.theme.StatusWarningFg
import com.example.rentdrive.ui.theme.SurfaceWhite
import com.example.rentdrive.utils.AppConstants

fun statusAccentColor(status: String): Color = when (status) {
    AppConstants.VehicleStatus.TERSEDIA,
    AppConstants.RentalStatus.DISETUJUI,
    AppConstants.RentalStatus.SELESAI,
    AppConstants.VerificationStatus.TERVERIFIKASI -> StatusSuccessFg

    AppConstants.RentalStatus.MENUNGGU,
    AppConstants.VehicleStatus.PERAWATAN,
    AppConstants.VerificationStatus.MENUNGGU -> StatusWarningFg

    AppConstants.VehicleStatus.DISEWA,
    AppConstants.RentalStatus.BERJALAN -> StatusInfoFg

    AppConstants.RentalStatus.DITOLAK,
    AppConstants.RentalStatus.DIBATALKAN,
    AppConstants.VerificationStatus.DITOLAK -> StatusDangerFg

    else -> InkSecondary
}

@Composable
fun StatusBadge(status: String, modifier: Modifier = Modifier) {
    val (bg, fg) = when (status) {
        AppConstants.VehicleStatus.TERSEDIA,
        AppConstants.RentalStatus.DISETUJUI,
        AppConstants.RentalStatus.SELESAI,
        AppConstants.VerificationStatus.TERVERIFIKASI -> StatusSuccessBg to StatusSuccessFg

        AppConstants.RentalStatus.MENUNGGU,
        AppConstants.VehicleStatus.PERAWATAN,
        AppConstants.VerificationStatus.MENUNGGU -> StatusWarningBg to StatusWarningFg

        AppConstants.VehicleStatus.DISEWA,
        AppConstants.RentalStatus.BERJALAN -> StatusInfoBg to StatusInfoFg

        AppConstants.RentalStatus.DITOLAK,
        AppConstants.RentalStatus.DIBATALKAN,
        AppConstants.VerificationStatus.DITOLAK -> StatusDangerBg to StatusDangerFg

        AppConstants.VerificationStatus.BELUM -> StatusNeutralBg to StatusNeutralFg
        AppConstants.Roles.ADMIN -> BrandSoftBg to BrandOnSoft
        else -> StatusNeutralBg to StatusNeutralFg
    }

    Surface(modifier = modifier, color = bg, shape = RoundedCornerShape(50)) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Box(modifier = Modifier.size(6.dp).clip(CircleShape).background(fg))
            Text(
                text = status,
                color = fg,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                maxLines = 1
            )
        }
    }
}

@Composable
fun SummaryBox(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(dimensionResource(R.dimen.radius_card)),
        color = BrandTintBg,
        border = BorderStroke(1.dp, BrandSoftBg)
    ) {
        Column(
            modifier = Modifier.padding(dimensionResource(R.dimen.padding_medium)),
            verticalArrangement = Arrangement.spacedBy(6.dp),
            content = content
        )
    }
}

@Composable
fun InfoRow(label: String, value: String, emphasize: Boolean = false) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = InkSecondary,
            modifier = Modifier.weight(0.46f)
        )
        Text(
            text = value,
            style = if (emphasize) MaterialTheme.typography.titleSmall else MaterialTheme.typography.bodyMedium,
            fontWeight = if (emphasize) FontWeight.ExtraBold else FontWeight.SemiBold,
            color = if (emphasize) BrandPrimary else InkPrimary,
            textAlign = TextAlign.End,
            modifier = Modifier.weight(0.54f)
        )
    }
}

@Composable
fun ConfirmActionDialog(
    title: String,
    message: String,
    confirmText: String = stringResource(R.string.action_confirm),
    dismissText: String = stringResource(R.string.action_cancel),
    isDestructive: Boolean = true,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = SurfaceWhite,
        shape = RoundedCornerShape(dimensionResource(R.dimen.radius_dialog)),
        title = { Text(title, fontWeight = FontWeight.Bold, color = InkPrimary) },
        text = { Text(message, style = MaterialTheme.typography.bodyMedium, color = InkSecondary) },
        confirmButton = {
            Button(
                onClick = onConfirm,
                shape = RoundedCornerShape(dimensionResource(R.dimen.padding_card)),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isDestructive) MaterialTheme.colorScheme.error else BrandPrimary
                )
            ) {
                Text(confirmText, fontWeight = FontWeight.SemiBold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(dismissText, color = InkSecondary, fontWeight = FontWeight.Medium)
            }
        }
    )
}

@Composable
fun LoadingView(message: String = stringResource(R.string.state_loading)) {
    Box(
        modifier = Modifier.fillMaxSize().padding(dimensionResource(R.dimen.padding_xl)),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            CircularProgressIndicator(color = BrandPrimary, strokeWidth = 3.dp)
            Spacer(modifier = Modifier.height(14.dp))
            Text(message, style = MaterialTheme.typography.bodyMedium, color = InkSecondary)
        }
    }
}

@Composable
fun EmptyStateView(
    title: String,
    subtitle: String,
    icon: ImageVector = Icons.Default.Inbox,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null
) {
    Box(
        modifier = Modifier.fillMaxSize().padding(dimensionResource(R.dimen.padding_extra_large)),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Surface(shape = CircleShape, color = BrandSoftBg, modifier = Modifier.size(72.dp)) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(icon, contentDescription = null, modifier = Modifier.size(32.dp), tint = BrandPrimary)
                }
            }
            Spacer(modifier = Modifier.height(dimensionResource(R.dimen.padding_medium)))
            Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = InkPrimary, textAlign = TextAlign.Center)
            Spacer(modifier = Modifier.height(6.dp))
            Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = InkSecondary, textAlign = TextAlign.Center)
            if (actionLabel != null && onAction != null) {
                Spacer(modifier = Modifier.height(18.dp))
                Button(
                    onClick = onAction,
                    shape = RoundedCornerShape(dimensionResource(R.dimen.radius_input)),
                    colors = ButtonDefaults.buttonColors(containerColor = BrandPrimary)
                ) {
                    Text(actionLabel, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}

@Composable
fun ErrorStateView(message: String, onRetry: () -> Unit) {
    Box(
        modifier = Modifier.fillMaxSize().padding(dimensionResource(R.dimen.padding_extra_large)),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Surface(shape = CircleShape, color = StatusDangerBg, modifier = Modifier.size(70.dp)) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(Icons.Default.ErrorOutline, contentDescription = null, modifier = Modifier.size(32.dp), tint = StatusDangerFg)
                }
            }
            Spacer(modifier = Modifier.height(14.dp))
            Text(stringResource(R.string.state_error_title), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = InkPrimary)
            Spacer(modifier = Modifier.height(6.dp))
            Text(message, style = MaterialTheme.typography.bodyMedium, color = InkSecondary, textAlign = TextAlign.Center)
            Spacer(modifier = Modifier.height(18.dp))
            Button(
                onClick = onRetry,
                shape = RoundedCornerShape(dimensionResource(R.dimen.radius_input)),
                colors = ButtonDefaults.buttonColors(containerColor = BrandPrimary)
            ) {
                Text(stringResource(R.string.action_retry), fontWeight = FontWeight.SemiBold)
            }
        }
    }
}
