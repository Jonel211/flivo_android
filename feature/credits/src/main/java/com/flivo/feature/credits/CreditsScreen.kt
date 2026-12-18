package com.flivo.feature.credits

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.WifiOff
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.flivo.core.data.DebtsStore
import com.flivo.core.data.NotificationsBadgeStore
import com.flivo.core.data.ProfileStore
import com.flivo.core.designsystem.components.FiHeader
import com.flivo.core.designsystem.theme.FiColors
import com.flivo.core.designsystem.theme.poppins
import com.flivo.core.model.Credit
import com.flivo.core.model.CreditItem
import com.flivo.core.model.Store
import kotlinx.coroutines.launch
import java.util.Locale

private data class StoreCreditsSection(
    val store: Store,
    val credits: List<Credit>
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreditsScreen(
    profileStore: ProfileStore,
    debtsStore: DebtsStore,
    badgeStore: NotificationsBadgeStore,
    onOpenMenu: () -> Unit,
    onOpenNotifications: () -> Unit,
    onSelectCredit: (Credit) -> Unit
) {
    val scope = rememberCoroutineScope()
    val debtsState by debtsStore.state.collectAsStateWithLifecycle()
    val unreadCount by badgeStore.unreadCount.collectAsStateWithLifecycle()

    var expandedIds by remember { mutableStateOf<Set<String>>(emptySet()) }
    var isRefreshingPull by remember { mutableStateOf(false) }

    val mappedSections = remember(debtsState.storeSummaries, debtsState.fiadosApi) {
        debtsState.storeSummaries.map { summary ->
            val fiados = debtsState.fiadosApi.filter { it.tienda?.id == summary.tienda.id }
            val store = Store(
                id = summary.tienda.id,
                name = summary.tienda.nombre,
                description = "${fiados.size} fiados registrados",
                date = "",
                used = summary.saldoActual,
                limit = summary.limiteCredito,
                imagenUrl = summary.tienda.imagenUrl ?: fiados.firstOrNull()?.tienda?.imagenUrl
            )
            val credits = fiados.map { f ->
                val itemsText = f.detalles.mapNotNull { d ->
                    d.producto?.let { prod ->
                        val qtyStr = formatQuantity(d.cantidad)
                        "${prod.nombre} x$qtyStr"
                    }
                }.joinToString(", ")

                val itemDetails = f.detalles.map { d ->
                    val rawUnit = d.producto?.unidadMedida?.trim()
                    val unit = if (!rawUnit.isNullOrEmpty()) rawUnit.lowercase() else "und"
                    CreditItem(
                        quantityText = "${formatQuantity(d.cantidad)} $unit",
                        name = d.producto?.nombre ?: "Producto",
                        unitPrice = d.precioUnitario,
                        subtotal = d.subtotal
                    )
                }

                val status = when {
                    f.estado == "pagado" -> Credit.Status.PAID
                    f.estado == "cancelado" -> Credit.Status.CANCELLED
                    (f.daysUntilDue ?: 0) < 0 -> Credit.Status.OVERDUE
                    f.estado == "parcial" -> Credit.Status.PARTIAL
                    else -> Credit.Status.PENDING
                }

                val rawDate = if (f.fechaCreacion == "Sin fecha") "" else f.fechaCreacion.take(10)
                val createdText = if (rawDate.isEmpty()) null else "Fecha: $rawDate"
                val dueText = f.fechaVencimiento?.let { "Vence: ${it.take(10)}" }.orEmpty()

                Credit(
                    id = f.id,
                    storeName = summary.tienda.nombre,
                    amount = String.format(Locale.US, "S/ %.2f", f.montoTotal),
                    totalAmountValue = f.montoTotal,
                    paidAmountValue = f.montoPagado,
                    remainingAmountValue = f.saldoPendiente,
                    items = itemsText.ifEmpty { "Fiado del $rawDate" },
                    itemDetails = itemDetails,
                    createdAt = createdText,
                    rawCreatedDate = rawDate,
                    date = dueText,
                    status = status,
                    footnote = "${f.estado.replaceFirstChar { it.uppercase() }} · Saldo: ${
                        String.format(Locale.US, "S/ %.2f", f.saldoPendiente)
                    }"
                )
            }
            StoreCreditsSection(store = store, credits = credits)
        }.sortedBy { it.store.name }
    }

    LaunchedEffect(mappedSections) {
        val firstId = mappedSections.firstOrNull()?.store?.id
        if (firstId != null && expandedIds.isEmpty()) {
            expandedIds = setOf(firstId)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(FiColors.FiCanvas)
    ) {
        FiHeader(
            title = "Mis fiados",
            trailingBadge = debtsState.fiadosApi.any { (it.daysUntilDue ?: Int.MAX_VALUE) <= 2 },
            badgeCount = unreadCount,
            onLeading = onOpenMenu,
            onTrailing = onOpenNotifications
        )

        PullToRefreshBox(
            isRefreshing = isRefreshingPull,
            onRefresh = {
                scope.launch {
                    isRefreshingPull = true
                    debtsStore.refresh(profileStore, manually = true)
                    isRefreshingPull = false
                }
            },
            modifier = Modifier.fillMaxSize()
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(14.dp),
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp)
                    .padding(top = 20.dp, bottom = 24.dp)
            ) {
                debtsState.refreshBannerMessage?.let { banner ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(FiColors.FiDanger.copy(alpha = 0.1f))
                            .padding(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.WifiOff,
                            contentDescription = null,
                            tint = FiColors.FiDanger,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = banner,
                            style = poppins(12.sp, FontWeight.Medium),
                            color = FiColors.FiDanger
                        )
                    }
                }

                when {
                    debtsState.errorMessage != null && !debtsState.hasLoadedOnce -> {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 40.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.WifiOff,
                                contentDescription = null,
                                tint = FiColors.FiDanger,
                                modifier = Modifier.size(40.dp)
                            )
                            Text(
                                text = "No se pudieron cargar tus fiados: ${debtsState.errorMessage}",
                                style = poppins(14.sp),
                                color = FiColors.FiTextSecondary,
                                textAlign = TextAlign.Center
                            )
                            Text(
                                text = "Reintentar",
                                style = poppins(14.sp, FontWeight.SemiBold),
                                color = FiColors.FiTeal,
                                modifier = Modifier.clickable {
                                    scope.launch { debtsStore.refresh(profileStore, manually = true) }
                                }
                            )
                        }
                    }

                    mappedSections.isEmpty() -> {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(16.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 60.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Description,
                                contentDescription = null,
                                tint = FiColors.FiTextTertiary,
                                modifier = Modifier.size(60.dp)
                            )
                            Text(
                                text = "No tienes fiados registrados",
                                style = poppins(18.sp, FontWeight.SemiBold),
                                color = FiColors.FiTextPrimary
                            )
                        }
                    }

                    else -> {
                        mappedSections.forEach { section ->
                            val isExpanded = section.store.id in expandedIds
                            StoreCreditsSectionView(
                                store = section.store,
                                credits = section.credits,
                                isExpanded = isExpanded,
                                onToggle = {
                                    expandedIds = if (isExpanded) {
                                        expandedIds - section.store.id
                                    } else {
                                        expandedIds + section.store.id
                                    }
                                },
                                onSelectCredit = onSelectCredit
                            )
                        }
                    }
                }
            }
        }
    }
}

private fun formatQuantity(value: Double): String {
    return if (value % 1.0 == 0.0) value.toInt().toString() else String.format(Locale.US, "%.2f", value).trimEnd('0').trimEnd('.')
}
