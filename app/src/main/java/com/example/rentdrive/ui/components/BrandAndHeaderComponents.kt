package com.example.rentdrive.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.rentdrive.R
import com.example.rentdrive.ui.theme.AccentLime
import com.example.rentdrive.ui.theme.BorderSubtle
import com.example.rentdrive.ui.theme.BrandPrimary
import com.example.rentdrive.ui.theme.BrandTealMid
import com.example.rentdrive.ui.theme.InkPrimary
import com.example.rentdrive.ui.theme.InkSecondary
import com.example.rentdrive.ui.theme.SurfaceMuted
import com.example.rentdrive.ui.theme.SurfaceWhite

@Composable
fun RentDriveWordmark(
    modifier: Modifier = Modifier,
    darkSurface: Boolean = false,
    fontSize: TextUnit = 21.sp
) {
    Text(
        text = buildAnnotatedString {
            withStyle(SpanStyle(color = if (darkSurface) Color.White else InkPrimary, fontWeight = FontWeight.ExtraBold)) {
                append("Rent")
            }
            withStyle(SpanStyle(color = if (darkSurface) AccentLime else BrandTealMid, fontWeight = FontWeight.ExtraBold)) {
                append("Drive")
            }
        },
        fontSize = fontSize,
        letterSpacing = (-0.5).sp,
        modifier = modifier
    )
}

@Composable
fun RentDriveSegmentedTabs(
    options: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(dimensionResource(R.dimen.radius_input)),
        color = SurfaceMuted
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(dimensionResource(R.dimen.padding_xs)),
            horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_xs))
        ) {
            options.forEachIndexed { index, label ->
                val selected = index == selectedIndex
                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(dimensionResource(R.dimen.radius_small)))
                        .clickable { onSelect(index) },
                    shape = RoundedCornerShape(dimensionResource(R.dimen.radius_small)),
                    color = if (selected) SurfaceWhite else Color.Transparent,
                    shadowElevation = if (selected) 1.dp else 0.dp
                ) {
                    Box(
                        modifier = Modifier.padding(vertical = 10.dp, horizontal = dimensionResource(R.dimen.padding_small)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            color = if (selected) BrandPrimary else InkSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun CurvedSheetContainer(
    modifier: Modifier = Modifier,
    showHandle: Boolean = true,
    backgroundColor: Color = SurfaceWhite,
    content: @Composable ColumnScope.() -> Unit
) {
    val sheetRadius = dimensionResource(R.dimen.radius_sheet)
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(topStart = sheetRadius, topEnd = sheetRadius),
        color = backgroundColor
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            if (showHandle) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 10.dp, bottom = 6.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .width(38.dp)
                            .height(4.dp)
                            .clip(RoundedCornerShape(50))
                            .background(BorderSubtle)
                    )
                }
            }
            content()
        }
    }
}

@Composable
fun RentDriveStepHeader(
    currentStep: Int,
    totalSteps: Int,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    darkSurface: Boolean = true,
    title: String? = null
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(
                horizontal = dimensionResource(R.dimen.padding_medium),
                vertical = dimensionResource(R.dimen.padding_card)
            ),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Surface(
            onClick = onBack,
            shape = CircleShape,
            color = if (darkSurface) Color.White.copy(alpha = 0.2f) else SurfaceWhite,
            border = if (darkSurface) null else BorderStroke(1.dp, BorderSubtle),
            modifier = Modifier.size(dimensionResource(R.dimen.avatar_size_sm))
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = stringResource(R.string.action_back),
                    tint = if (darkSurface) Color.White else InkPrimary,
                    modifier = Modifier.size(dimensionResource(R.dimen.icon_size_md))
                )
            }
        }

        if (totalSteps > 1) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                for (step in 1..totalSteps) {
                    val active = step <= currentStep
                    Box(
                        modifier = Modifier
                            .width(if (step == currentStep) 34.dp else 22.dp)
                            .height(5.dp)
                            .clip(RoundedCornerShape(50))
                            .background(
                                when {
                                    darkSurface && active -> AccentLime
                                    darkSurface -> Color.White.copy(alpha = 0.3f)
                                    active -> BrandPrimary
                                    else -> BorderSubtle
                                }
                            )
                    )
                }
            }
            Text(
                text = "Langkah $currentStep/$totalSteps",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = if (darkSurface) Color.White else InkSecondary
            )
        } else {
            if (!title.isNullOrBlank()) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = if (darkSurface) Color.White else InkPrimary
                )
            }
            Spacer(modifier = Modifier.size(dimensionResource(R.dimen.avatar_size_sm)))
        }
    }
}
