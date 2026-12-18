package com.flivo.feature.payments

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.outlined.CreditCard
import androidx.compose.material.icons.outlined.Payments
import androidx.compose.material.icons.outlined.ShoppingCart
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material.icons.outlined.Tag
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.flivo.core.data.ProfileStore
import com.flivo.core.designsystem.components.FiDivider
import com.flivo.core.designsystem.components.FiHeader
import com.flivo.core.designsystem.components.FiHeaderLeading
import com.flivo.core.designsystem.components.GroupLabel
import com.flivo.core.designsystem.components.IconTile
import com.flivo.core.designsystem.components.StatusBadge
import com.flivo.core.designsystem.components.fiCard
import com.flivo.core.designsystem.theme.FiColors
import com.flivo.core.designsystem.theme.poppins
import com.flivo.core.model.Payment
import java.util.Locale

@Composable
fun PaymentDetailScreen(
    payment: Payment?,
    profileStore: ProfileStore,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val profileState by profileStore.state.collectAsStateWithLifecycle()
    var showShareError by remember { mutableStateOf(false) }

    val displayStore = payment?.store ?: "Bodega Don Pepe"
    val displayAmount = payment?.amount ?: "S/ 50.00"
    val displayTime = payment?.time ?: "4:15 pm"
    val displayDate = payment?.date?.takeIf { it.isNotEmpty() } ?: "06 de sep 2026"
    val displayMethod = payment?.method ?: "Efectivo"
    val displayReference = payment?.reference
    val displayFiadoTotal = payment?.fiadoTotal?.let { String.format(Locale.US, "S/ %.2f", it) }
    val displayFiadoEstado = payment?.fiadoEstado?.replaceFirstChar { it.uppercase() }

    val displayProducts = remember(payment) {
        val generic = setOf(
            "abono correspondiente a cuenta",
            "abono a cuenta",
            "abono víveres",
            "null"
        )
        val filtered = payment?.products?.filter {
            val lower = it.lowercase().trim()
            lower.isNotEmpty() && lower !in generic
        }.orEmpty()

        if (filtered.isNotEmpty()) {
            filtered
        } else {
            val concept = payment?.concept.orEmpty()
            val lowerConcept = concept.lowercase().trim()
            if (concept.isNotEmpty() && lowerConcept !in generic) {
                when {
                    "," in concept -> concept.split(",").map { it.trim() }
                    " y " in concept -> concept.split(" y ").map { it.trim() }
                    else -> listOf(concept)
                }
            } else {
                listOf("Abono correspondiente a cuenta")
            }
        }
    }

    val receiptPayment = remember(payment, displayProducts) {
        Payment(
            id = payment?.id.orEmpty(),
            store = displayStore,
            concept = payment?.concept ?: "Abono a cuenta",
            products = displayProducts,
            amount = displayAmount,
            amountValue = payment?.amountValue ?: 0.0,
            time = displayTime,
            date = displayDate,
            method = displayMethod,
            reference = displayReference,
            fiadoId = payment?.fiadoId,
            fiadoTotal = payment?.fiadoTotal,
            fiadoEstado = payment?.fiadoEstado
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(FiColors.FiCanvas)
            .navigationBarsPadding()
    ) {
        FiHeader(
            title = "Detalle del pago",
            leading = FiHeaderLeading.BACK,
            trailingIcon = null,
            onLeading = onBack
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(top = 20.dp, bottom = 28.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier
                    .padding(bottom = 24.dp)
                    .fiCard()
            ) {
                IconTile(
                    icon = Icons.Filled.Verified,
                    size = 48.dp,
                    isCircle = true
                )
                Column(
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = "Pago registrado",
                        style = poppins(17.sp, FontWeight.SemiBold),
                        color = FiColors.FiTextPrimary
                    )
                    Text(
                        text = "$displayDate · $displayTime · $displayMethod",
                        style = poppins(13.sp),
                        color = FiColors.FiTextSecondary
                    )
                }
                StatusBadge(text = "Exitoso", icon = Icons.Filled.Check)
            }

            GroupLabel(
                title = "Información del pago",
                modifier = Modifier.padding(bottom = 8.dp)
            )

            Column(
                modifier = Modifier
                    .padding(bottom = 24.dp)
                    .fiCard(padding = 0.dp)
            ) {
                DetailRow("Tienda", displayStore, Icons.Outlined.Storefront)
                FiDivider(leadingInset = 16.dp)

                // Productos / Detalle
                Row(
                    verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.ShoppingCart,
                        contentDescription = null,
                        tint = FiColors.FiTeal,
                        modifier = Modifier
                            .size(20.dp)
                            .padding(top = 2.dp)
                    )
                    Text(
                        text = "Productos / Detalle",
                        style = poppins(14.sp),
                        color = FiColors.FiTextSecondary
                    )
                    Spacer(modifier = Modifier.weight(1f))
                    Column(
                        horizontalAlignment = Alignment.End,
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        displayProducts.forEach { product ->
                            Text(
                                text = product,
                                style = poppins(14.sp, FontWeight.Medium),
                                color = FiColors.FiTextPrimary,
                                textAlign = TextAlign.End
                            )
                        }
                    }
                }

                FiDivider(leadingInset = 16.dp)
                DetailRow(
                    title = "Monto abonado",
                    value = displayAmount,
                    icon = Icons.Outlined.Payments,
                    valueColor = FiColors.FiTeal,
                    isBold = true
                )
                FiDivider(leadingInset = 16.dp)
                DetailRow("Método de pago", displayMethod, Icons.Outlined.CreditCard)

                if (!displayReference.isNullOrEmpty()) {
                    FiDivider(leadingInset = 16.dp)
                    DetailRow("Nº de referencia", displayReference, Icons.Outlined.Tag)
                }
            }

            // Resumen de cuenta
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 24.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(FiColors.FiSkySoft)
                    .border(1.dp, FiColors.FiSky, RoundedCornerShape(16.dp))
                    .padding(18.dp)
            ) {
                Text(
                    text = "Resumen de cuenta",
                    style = poppins(17.sp, FontWeight.SemiBold),
                    color = FiColors.FiTealDark
                )

                if (displayFiadoTotal != null) {
                    SummaryRow("Total fiado relacionado", displayFiadoTotal)
                }
                if (displayFiadoEstado != null) {
                    SummaryRow("Estado del fiado", displayFiadoEstado)
                }
                SummaryRow("Abono aplicado", displayAmount)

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
                        text = "Total abonado",
                        style = poppins(15.sp, FontWeight.SemiBold),
                        color = FiColors.FiTextPrimary,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        text = displayAmount,
                        style = poppins(20.sp, FontWeight.Bold),
                        color = FiColors.FiTeal
                    )
                }
            }

            // Botón compartir comprobante
            Row(
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(FiColors.FiTealSoft)
                    .border(1.dp, FiColors.FiTeal.copy(alpha = 0.3f), RoundedCornerShape(14.dp))
                    .clickable {
                        val ok = PaymentReceiptSharer.shareReceipt(
                            context = context,
                            payment = receiptPayment,
                            customerName = profileState.profile.fullName
                        )
                        if (!ok) showShareError = true
                    }
            ) {
                Icon(
                    imageVector = Icons.Filled.Share,
                    contentDescription = null,
                    tint = FiColors.FiTealDark,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.size(8.dp))
                Text(
                    text = "Compartir comprobante",
                    style = poppins(15.sp, FontWeight.SemiBold),
                    color = FiColors.FiTealDark
                )
            }
        }
    }

    if (showShareError) {
        AlertDialog(
            onDismissRequest = { showShareError = false },
            title = { Text("No se pudo generar el comprobante", style = poppins(17.sp, FontWeight.SemiBold)) },
            text = { Text("Intenta nuevamente.", style = poppins(14.sp)) },
            confirmButton = {
                TextButton(onClick = { showShareError = false }) {
                    Text("Aceptar", color = FiColors.FiTeal)
                }
            }
        )
    }
}

@Composable
private fun DetailRow(
    title: String,
    value: String,
    icon: ImageVector,
    valueColor: Color = FiColors.FiTextPrimary,
    isBold: Boolean = false
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = FiColors.FiTeal,
            modifier = Modifier.size(20.dp)
        )
        Text(
            text = title,
            style = poppins(14.sp),
            color = FiColors.FiTextSecondary
        )
        Spacer(modifier = Modifier.weight(1f))
        Text(
            text = value,
            style = poppins(14.sp, if (isBold) FontWeight.Bold else FontWeight.Medium),
            color = valueColor,
            textAlign = TextAlign.End
        )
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
            style = poppins(14.sp),
            color = FiColors.FiTextPrimary
        )
    }
}
