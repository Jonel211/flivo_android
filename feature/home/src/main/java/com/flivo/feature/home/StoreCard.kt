package com.flivo.feature.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.SubcomposeAsyncImage
import com.flivo.core.designsystem.components.CreditUsageBar
import com.flivo.core.designsystem.components.IconTile
import com.flivo.core.designsystem.components.fiCard
import com.flivo.core.designsystem.theme.FiColors
import com.flivo.core.designsystem.theme.poppins
import com.flivo.core.model.Store

@Composable
fun StoreCardView(
    store: Store,
    modifier: Modifier = Modifier
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(14.dp),
        modifier = modifier.fiCard()
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxWidth()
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
                    text = store.description,
                    style = poppins(13.sp),
                    color = FiColors.FiTextSecondary
                )
            }

            Spacer(modifier = Modifier.size(4.dp))

            Text(
                text = store.date,
                style = poppins(12.sp),
                color = FiColors.FiTextTertiary
            )
        }

        CreditUsageBar(used = store.used, limit = store.limit)
    }
}
