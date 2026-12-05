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
