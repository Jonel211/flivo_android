package com.flivo.core.designsystem.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.flivo.core.designsystem.theme.FiColors
import com.flivo.core.designsystem.theme.PoppinsFontFamily
import com.flivo.core.designsystem.theme.poppins
import java.util.Locale

/** Crédito usado frente al límite, con barra de progreso. */
@Composable
fun CreditUsageBar(
    used: Double,
    limit: Double,
    modifier: Modifier = Modifier
) {
    val ratio = (used / limit.coerceAtLeast(1.0)).coerceIn(0.0, 1.0)
    val barColor = when {
        ratio < 0.75 -> FiColors.FiTeal
        ratio < 0.95 -> FiColors.FiGold
        else -> FiColors.FiDanger
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Bottom
        ) {
            Text(
                text = buildAnnotatedString {
                    withStyle(
                        SpanStyle(
                            fontFamily = PoppinsFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 13.sp,
                            color = FiColors.FiTextPrimary
                        )
                    ) {
                        append(String.format(Locale.US, "S/ %.2f", used))
                    }
                    withStyle(
                        SpanStyle(
                            fontFamily = PoppinsFontFamily,
                            fontWeight = FontWeight.Normal,
                            fontSize = 13.sp,
                            color = FiColors.FiTextSecondary
                        )
                    ) {
                        append(String.format(Locale.US, "  de S/ %.2f", limit))
                    }
                }
            )
            Spacer(modifier = Modifier.weight(1f))
            Text(
                text = "${(ratio * 100).toInt()}% usado",
                style = poppins(12.sp, FontWeight.Medium),
                color = barColor
            )
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(CircleShape)
                .background(FiColors.FiDivider)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(ratio.toFloat())
                    .fillMaxHeight()
                    .clip(CircleShape)
                    .background(barColor)
            )
        }
    }
}
