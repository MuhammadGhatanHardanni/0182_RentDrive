package com.example.rentdrive.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.SubcomposeAsyncImage
import coil.request.ImageRequest
import com.example.rentdrive.R
import com.example.rentdrive.data.model.VehicleDto
import com.example.rentdrive.ui.theme.BorderSubtle
import com.example.rentdrive.ui.theme.BrandPrimary
import com.example.rentdrive.ui.theme.BrandPrimaryDark
import com.example.rentdrive.ui.theme.InkPrimary
import com.example.rentdrive.ui.theme.InkSecondary
import com.example.rentdrive.ui.theme.InkTertiary
import com.example.rentdrive.ui.theme.SurfaceMuted
import com.example.rentdrive.ui.theme.SurfaceWhite
import com.example.rentdrive.utils.AppConstants
import com.example.rentdrive.utils.Formatters

@DrawableRes
fun resolveFallbackCarDrawable(categoryName: String?, modelName: String? = null): Int {
    val key = "${categoryName.orEmpty()} ${modelName.orEmpty()}".lowercase()
    return when {
        key.contains("minibus") || key.contains("hiace") || key.contains("van") -> R.drawable.car_minibus
        key.contains("suv") || key.contains("pajero") || key.contains("fortuner") -> R.drawable.car_suv
        key.contains("mpv") || key.contains("avanza") || key.contains("xpander") || key.contains("innova") -> R.drawable.car_mpv
        else -> R.drawable.car_city
    }
}

@Composable
fun VehiclePhoto(
    photoUrl: String?,
    contentDescription: String,
    modifier: Modifier = Modifier,
    categoryName: String? = null,
    modelName: String? = null,
    cornerRadius: Int = 14
) {
    val fallbackRes = resolveFallbackCarDrawable(categoryName, modelName ?: contentDescription)
    val shape = RoundedCornerShape(cornerRadius.dp)

    if (photoUrl.isNullOrBlank()) {
        Image(
            painter = painterResource(id = fallbackRes),
            contentDescription = contentDescription,
            contentScale = ContentScale.Crop,
            modifier = modifier
                .clip(shape)
                .background(SurfaceMuted)
        )
    } else {
        SubcomposeAsyncImage(
            model = photoUrl,
            contentDescription = contentDescription,
            contentScale = ContentScale.Crop,
            modifier = modifier
                .clip(shape)
                .background(SurfaceMuted),
            loading = {
                Image(
                    painter = painterResource(id = fallbackRes),
                    contentDescription = contentDescription,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            },
            error = {
                Image(
                    painter = painterResource(id = fallbackRes),
                    contentDescription = contentDescription,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }
        )
    }
}

@Composable
fun AuthenticatedDocumentImage(
    url: String?,
    accessToken: String?,
    contentDescription: String,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    if (url.isNullOrBlank()) {
        Box(modifier = modifier.background(SurfaceMuted), contentAlignment = Alignment.Center) {
            Text("Belum diunggah", style = MaterialTheme.typography.labelSmall, color = InkTertiary)
        }
        return
    }
    val request = ImageRequest.Builder(context)
        .data(url)
        .apply {
            if (!accessToken.isNullOrBlank()) {
                addHeader("Authorization", "Bearer $accessToken")
            }
        }
        .crossfade(true)
        .build()

    SubcomposeAsyncImage(
        model = request,
        contentDescription = contentDescription,
        contentScale = ContentScale.Crop,
        modifier = modifier.background(SurfaceMuted),
        loading = {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(modifier = Modifier.size(22.dp), strokeWidth = 2.dp, color = BrandPrimary)
            }
        },
        error = {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(SurfaceMuted)
                    .padding(dimensionResource(R.dimen.padding_small)),
                contentAlignment = Alignment.Center
            ) {
                Text("Gagal memuat gambar", style = MaterialTheme.typography.labelSmall, color = InkSecondary, textAlign = TextAlign.Center)
            }
        }
    )
}

@Composable
fun CarShowcaseCard(
    vehicle: VehicleDto,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isAvailable = vehicle.status.equals(AppConstants.VehicleStatus.TERSEDIA, ignoreCase = true)

    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(dimensionResource(R.dimen.radius_card)),
        colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
        border = BorderStroke(1.dp, BorderSubtle),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(172.dp)
                    .background(SurfaceMuted)
            ) {
                VehiclePhoto(
                    photoUrl = vehicle.fotoKendaraan,
                    contentDescription = vehicle.displayName,
                    categoryName = vehicle.namaKategori,
                    modelName = vehicle.displayName,
                    cornerRadius = 0,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                0f to Color.Black.copy(alpha = 0.2f),
                                0.5f to Color.Transparent,
                                1f to Color.Black.copy(alpha = 0.22f)
                            )
                        )
                )
                Box(modifier = Modifier.align(Alignment.TopStart).padding(dimensionResource(R.dimen.padding_card))) {
                    StatusBadge(vehicle.status)
                }
                Surface(
                    shape = RoundedCornerShape(50),
                    color = BrandPrimaryDark.copy(alpha = 0.85f),
                    modifier = Modifier.align(Alignment.TopEnd).padding(dimensionResource(R.dimen.padding_card))
                ) {
                    Text(
                        text = vehicle.namaKategori ?: "Mobil",
                        color = Color.White,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
                Surface(
                    shape = RoundedCornerShape(dimensionResource(R.dimen.padding_small)),
                    color = SurfaceWhite.copy(alpha = 0.94f),
                    modifier = Modifier.align(Alignment.BottomStart).padding(dimensionResource(R.dimen.padding_card))
                ) {
                    Text(
                        text = vehicle.nomorPolisi,
                        color = InkPrimary,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            Column(
                modifier = Modifier.fillMaxWidth().padding(dimensionResource(R.dimen.padding_medium)),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = vehicle.displayName,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = InkPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "${vehicle.transmisi} · ${vehicle.kapasitasPenumpang} Kursi · ${vehicle.tahun}",
                            style = MaterialTheme.typography.bodySmall,
                            color = InkSecondary
                        )
                    }
                    Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = InkTertiary)
                }

                HorizontalDivider(color = BorderSubtle)

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("Tarif sewa", style = MaterialTheme.typography.labelSmall, color = InkSecondary)
                        Row(verticalAlignment = Alignment.Bottom) {
                            Text(
                                text = Formatters.formatRupiah(vehicle.tarifHarian),
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.ExtraBold,
                                color = BrandPrimary
                            )
                            Text(
                                text = " ${stringResource(R.string.label_per_day)}",
                                style = MaterialTheme.typography.bodySmall,
                                color = InkSecondary,
                                modifier = Modifier.padding(bottom = 2.dp)
                            )
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(dimensionResource(R.dimen.radius_input)),
                        color = if (isAvailable) BrandPrimary else SurfaceMuted
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = if (isAvailable) "Sewa" else "Detail",
                                color = if (isAvailable) Color.White else InkPrimary,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold
                            )
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                contentDescription = null,
                                tint = if (isAvailable) Color.White else InkPrimary,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun VehicleCard(
    vehicle: VehicleDto,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    trailingActions: (@Composable () -> Unit)? = null
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(dimensionResource(R.dimen.radius_card)),
        colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
        border = BorderStroke(1.dp, BorderSubtle),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(modifier = Modifier.padding(dimensionResource(R.dimen.padding_card))) {
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                VehiclePhoto(
                    photoUrl = vehicle.fotoKendaraan,
                    contentDescription = vehicle.displayName,
                    categoryName = vehicle.namaKategori,
                    modelName = vehicle.displayName,
                    cornerRadius = 12,
                    modifier = Modifier.width(100.dp).height(76.dp)
                )
                Spacer(modifier = Modifier.width(dimensionResource(R.dimen.padding_card)))
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = vehicle.namaKategori ?: "Mobil",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = BrandPrimary
                        )
                        StatusBadge(vehicle.status)
                    }
                    Spacer(modifier = Modifier.height(dimensionResource(R.dimen.padding_xs)))
                    Text(
                        text = "${vehicle.displayName} ${vehicle.tahun}",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = InkPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${vehicle.transmisi} · ${vehicle.kapasitasPenumpang} Kursi · ${vehicle.nomorPolisi}",
                        style = MaterialTheme.typography.bodySmall,
                        color = InkSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "${Formatters.formatRupiah(vehicle.tarifHarian)} ${stringResource(R.string.label_per_day)}",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = BrandPrimary
                    )
                }
            }
            if (trailingActions != null) {
                HorizontalDivider(color = BorderSubtle, modifier = Modifier.padding(top = 10.dp, bottom = 4.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    trailingActions()
                }
            }
        }
    }
}
