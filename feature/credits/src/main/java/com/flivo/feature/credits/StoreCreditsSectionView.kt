package com.flivo.feature.credits

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.SubcomposeAsyncImage
import com.flivo.core.designsystem.components.CreditUsageBar
import com.flivo.core.designsystem.components.FiDivider
import com.flivo.core.designsystem.components.IconTile
import com.flivo.core.designsystem.components.fiCard
import com.flivo.core.designsystem.theme.FiColors
import com.flivo.core.designsystem.theme.poppins
import com.flivo.core.model.Credit
import com.flivo.core.model.Store

@Composable
fun StoreCreditsSectionView(
    store: Store,
    credits: List<Credit>,
    isExpanded: Boolean,
    onToggle: () -> Unit,
    onSelectCredit: (Credit) -> Unit,
    modifier: Modifier = Modifier
) {
    val chevronRotation by animateFloatAsState(
        targetValue = if (isExpanded) 180f else 0f,
        animationSpec = tween(250),
        label = "ChevronRotation"
    )

    Column(modifier = modifier.fiCard()) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onToggle
                )
        ) {
            if (!store.imagenUrl.isNullOrEmpty()) {
                SubcomposeAsyncImage(
                    model = store.imagenUrl,
                    contentDescription = store.name,
                    contentScale = ContentScale.Crop,
                    loading = {
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.size(44.dp)) {
                            CircularProgressIndicator(
                                color = FiColors.FiTeal,
                                strokeWidth = 2.dp,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    },
                    error = {
                        IconTile(icon = Icons.Outlined.Storefront, size = 44.dp)
                    },
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(12.dp))
                )
            } else {
                IconTile(icon = Icons.Outlined.Storefront, size = 44.dp)
            }

            Column(
                verticalArrangement = Arrangement.spacedBy(2.dp),
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = store.name,
                    style = poppins(16.sp, FontWeight.SemiBold),
                    color = FiColors.FiTextPrimary
                )
                Text(
                    text = when {
                        credits.isEmpty() -> "Sin fiados"
                        credits.size == 1 -> "1 fiado"
                        else -> "${credits.size} fiados"
                    },
                    style = poppins(13.sp),
                    color = FiColors.FiTextSecondary
                )
            }

            Spacer(modifier = Modifier.size(4.dp))

            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(FiColors.FiTealSoft)
            ) {
                Icon(
                    imageVector = Icons.Filled.KeyboardArrowDown,
                    contentDescription = if (isExpanded) "Ocultar fiados" else "Mostrar fiados",
                    tint = FiColors.FiTeal,
                    modifier = Modifier
                        .size(20.dp)
                        .rotate(chevronRotation)
                )
            }
        }

        AnimatedVisibility(visible = isExpanded) {
            Column(modifier = Modifier.fillMaxWidth()) {
                CreditUsageBar(
                    used = store.used,
                    limit = store.limit,
                    modifier = Modifier.padding(top = 16.dp)
                )

                if (credits.isEmpty()) {
                    Text(
                        text = "No tienes fiados en esta tienda",
                        style = poppins(14.sp),
                        color = FiColors.FiTextSecondary,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 20.dp, bottom = 4.dp)
                    )
                } else {
                    Column(modifier = Modifier.padding(top = 14.dp)) {
                        credits.forEach { credit ->
                            FiDivider()
                            CreditCardView(
                                credit = credit,
                                showChevron = true,
                                onClick = { onSelectCredit(credit) }
                            )
                        }
                    }
                }
            }
        }
    }
}
