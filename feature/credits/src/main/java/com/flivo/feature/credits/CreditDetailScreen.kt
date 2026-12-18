package com.flivo.feature.credits

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.flivo.core.designsystem.components.FiDivider
import com.flivo.core.designsystem.components.FiHeader
import com.flivo.core.designsystem.components.FiHeaderLeading
import com.flivo.core.designsystem.components.fiCard
import com.flivo.core.designsystem.theme.FiColors
import com.flivo.core.designsystem.theme.poppins
import com.flivo.core.model.Credit
import java.util.Locale

@Composable
fun CreditDetailScreen(
    credit: Credit,
    onBack: () -> Unit
) {
    val formattedTotalOriginal = if (credit.totalAmountValue > 0) {
        String.format(Locale.US, "S/ %.2f", credit.totalAmountValue)
    } else {
        credit.amount
    }
    val formattedTotalPagado = String.format(Locale.US, "S/ %.2f", credit.paidAmountValue)
    val formattedTotalRestante = if (credit.totalAmountValue > 0 || credit.remainingAmountValue > 0) {
        String.format(Locale.US, "S/ %.2f", credit.remainingAmountValue)
    } else {
        credit.amount
    }
    val createdDateDisplay = when {
        credit.rawCreatedDate.isNotEmpty() -> credit.rawCreatedDate
        credit.createdAt != null -> credit.createdAt.orEmpty().replace("Fecha: ", "")
        else -> "-"
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(FiColors.FiCanvas)
            .navigationBarsPadding()
    ) {
        FiHeader(
            title = "Detalle del fiado",
            leading = FiHeaderLeading.BACK,
            trailingIcon = null,
            onLeading = onBack
        )

        Column(
            verticalArrangement = Arrangement.spacedBy(18.dp),
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(top = 20.dp, bottom = 28.dp)
        ) {
            // 1. Tarjeta Superior
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fiCard()
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = credit.storeName.ifEmpty { "Fiado registrado" },
                        style = poppins(17.sp, FontWeight.SemiBold),
                        color = FiColors.FiTeal,
                        modifier = Modifier.weight(1f)
                    )
                    if (credit.date.isNotEmpty()) {
                        Text(
                            text = credit.date,
                            style = poppins(12.sp),
                            color = FiColors.FiTextTertiary
                        )
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = "Creado: $createdDateDisplay",
                            style = poppins(13.sp),
                            color = FiColors.FiTextSecondary
                        )
                        CreditStatusBadge(status = credit.status)
                    }

                    Text(
                        text = formattedTotalOriginal,
                        style = poppins(18.sp, FontWeight.Bold),
                        color = FiColors.FiTextPrimary
                    )
                }
            }

            // 2. Tabla de Productos
            Column(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fiCard()
            ) {
                Text(
                    text = "Productos",
                    style = poppins(17.sp, FontWeight.SemiBold),
                    color = FiColors.FiTeal
                )

                Text(
                    text = "CREADO: $createdDateDisplay",
                    style = poppins(11.sp, FontWeight.SemiBold),
                    color = FiColors.FiTextSecondary
                )

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp)
                ) {
                    Text(
                        text = "Cant.",
                        style = poppins(12.sp, FontWeight.Medium),
                        color = FiColors.FiTextSecondary,
                        modifier = Modifier.width(54.dp)
                    )
                    Text(
                        text = "Producto",
                        style = poppins(12.sp, FontWeight.Medium),
                        color = FiColors.FiTextSecondary,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        text = "P. Unit.",
                        style = poppins(12.sp, FontWeight.Medium),
                        color = FiColors.FiTextSecondary,
                        textAlign = TextAlign.End,
                        modifier = Modifier.width(66.dp)
                    )
                    Text(
                        text = "Importe",
                        style = poppins(12.sp, FontWeight.Medium),
                        color = FiColors.FiTextSecondary,
                        textAlign = TextAlign.End,
                        modifier = Modifier.width(72.dp)
                    )
                }

                FiDivider()

                if (credit.itemDetails.isEmpty()) {
                    Text(
                        text = credit.items,
                        style = poppins(14.sp),
                        color = FiColors.FiTextPrimary,
                        modifier = Modifier.padding(vertical = 8.dp)
                    )
                } else {
                    Column {
                        credit.itemDetails.forEachIndexed { index, item ->
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 10.dp)
                            ) {
                                Text(
                                    text = item.quantityText,
                                    style = poppins(13.sp),
                                    color = FiColors.FiTextPrimary,
                                    modifier = Modifier.width(54.dp)
                                )
                                Text(
                                    text = item.name,
                                    style = poppins(14.sp),
                                    color = FiColors.FiTextPrimary,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                Text(
                                    text = String.format(Locale.US, "S/ %.2f", item.unitPrice),
                                    style = poppins(13.sp),
                                    color = FiColors.FiTextSecondary,
                                    textAlign = TextAlign.End,
                                    modifier = Modifier.width(66.dp)
                                )
                                Text(
                                    text = String.format(Locale.US, "S/ %.2f", item.subtotal),
                                    style = poppins(13.sp, FontWeight.SemiBold),
                                    color = FiColors.FiTextPrimary,
                                    textAlign = TextAlign.End,
                                    modifier = Modifier.width(72.dp)
                                )
                            }
                            if (index < credit.itemDetails.size - 1) {
                                FiDivider()
                            }
                        }
                    }
                }
            }

            // 3. Resumen de cuenta
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(FiColors.FiSkySoft)
                    .border(1.5.dp, FiColors.FiSky, RoundedCornerShape(16.dp))
                    .padding(18.dp)
            ) {
                Text(
                    text = "Resumen de cuenta",
                    style = poppins(17.sp, FontWeight.SemiBold),
                    color = FiColors.FiTealDark,
                    modifier = Modifier.padding(bottom = 2.dp)
                )

                SummaryRow("Total Deuda Original", formattedTotalOriginal)
                SummaryRow("Total Pagado", formattedTotalPagado)

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(1.dp)
                        .background(FiColors.FiTeal.copy(alpha = 0.25f))
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Total Deuda Actual Restante",
                        style = poppins(14.sp, FontWeight.Bold),
                        color = FiColors.FiTextPrimary,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        text = formattedTotalRestante,
                        style = poppins(16.sp, FontWeight.Bold),
                        color = FiColors.FiTextPrimary
                    )
                }
            }

            // 4. Total Deuda Final
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp, vertical = 4.dp)
            ) {
                Text(
                    text = "TOTAL DEUDA",
                    style = poppins(16.sp, FontWeight.Bold),
                    color = FiColors.FiTextPrimary
                )
                Spacer(modifier = Modifier.weight(1f))
                Text(
                    text = formattedTotalRestante,
                    style = poppins(20.sp, FontWeight.Bold),
                    color = FiColors.FiOrange
                )
            }
        }
    }
}

@Composable
private fun SummaryRow(title: String, value: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(
            text = title,
            style = poppins(14.sp),
            color = FiColors.FiTextSecondary,
            modifier = Modifier.weight(1f)
        )
        Text(
            text = value,
            style = poppins(14.sp, FontWeight.SemiBold),
            color = FiColors.FiTextPrimary
        )
    }
}
