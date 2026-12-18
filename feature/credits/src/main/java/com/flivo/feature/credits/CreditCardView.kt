package com.flivo.feature.credits

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.flivo.core.designsystem.components.StatusBadge
import com.flivo.core.designsystem.theme.FiColors
import com.flivo.core.designsystem.theme.poppins
import com.flivo.core.model.Credit

@Composable
fun CreditStatusBadge(status: Credit.Status) {
    when (status) {
        Credit.Status.OVERDUE -> StatusBadge(
            text = "Vencido",
            foreground = FiColors.FiDanger,
            background = FiColors.FiDangerSoft
        )
        Credit.Status.PENDING -> StatusBadge(
            text = "Pendiente",
            foreground = FiColors.FiWarning,
            background = FiColors.FiWarningSoft
        )
        Credit.Status.PARTIAL -> StatusBadge(
            text = "Pago parcial",
            foreground = FiColors.FiWarning,
            background = FiColors.FiWarningSoft
        )
        Credit.Status.PAID -> StatusBadge(text = "Pagado")
        Credit.Status.CANCELLED -> StatusBadge(
            text = "Cancelado",
            foreground = FiColors.FiTextSecondary,
            background = FiColors.FiDivider
        )
    }
}

@Composable
fun CreditCardView(
    credit: Credit,
    showChevron: Boolean = false,
    onClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val footnoteColor = if (credit.status == Credit.Status.OVERDUE) FiColors.FiDanger else FiColors.FiTextSecondary

    Column(
        verticalArrangement = Arrangement.spacedBy(6.dp),
        modifier = modifier
            .fillMaxWidth()
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(vertical = 14.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = credit.amount,
                style = poppins(20.sp, FontWeight.SemiBold),
                color = FiColors.FiTextPrimary
            )
            Spacer(modifier = Modifier.weight(1f))
            CreditStatusBadge(status = credit.status)
            if (showChevron) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = null,
                    tint = FiColors.FiTextTertiary,
                    modifier = Modifier.size(18.dp)
                )
            }
        }

        Text(
            text = credit.items,
            style = poppins(14.sp),
            color = FiColors.FiTextSecondary,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )

        Row(
            verticalAlignment = Alignment.Bottom,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 2.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                if (!credit.createdAt.isNullOrEmpty()) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Schedule,
                            contentDescription = null,
                            tint = FiColors.FiTextTertiary,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = credit.createdAt.orEmpty(),
                            style = poppins(12.sp),
                            color = FiColors.FiTextTertiary
                        )
                    }
                }
                if (credit.date.isNotEmpty()) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.CalendarToday,
                            contentDescription = null,
                            tint = FiColors.FiTextTertiary,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = credit.date,
                            style = poppins(12.sp),
                            color = FiColors.FiTextTertiary
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.weight(1f))
            Text(
                text = credit.footnote,
                style = poppins(12.sp, FontWeight.Medium),
                color = footnoteColor
            )
        }
    }
}
