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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.WifiOff
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.CreditCard
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.flivo.core.data.NotificationsBadgeStore
import com.flivo.core.data.PaymentsStore
import com.flivo.core.designsystem.components.FiDivider
import com.flivo.core.designsystem.components.FiHeader
import com.flivo.core.designsystem.components.GroupLabel
import com.flivo.core.designsystem.components.fiCard
import com.flivo.core.designsystem.theme.FiColors
import com.flivo.core.designsystem.theme.poppins
import com.flivo.core.model.Payment
import com.flivo.core.model.PaymentGroup
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale

private val SpanishLocale = Locale("es", "ES")

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PaymentsScreen(
    paymentsStore: PaymentsStore,
    badgeStore: NotificationsBadgeStore,
    onOpenMenu: () -> Unit,
    onOpenNotifications: () -> Unit,
    onSelectPayment: (Payment) -> Unit
) {
    val scope = rememberCoroutineScope()
    val paymentsState by paymentsStore.state.collectAsStateWithLifecycle()
    val unreadCount by badgeStore.unreadCount.collectAsStateWithLifecycle()

    var selectedStore by remember { mutableStateOf<String?>(null) }
    var selectedMonth by remember { mutableStateOf("") }
    var isRefreshingPull by remember { mutableStateOf(false) }

    val allGroups = remember(paymentsState.pagosApi) {
        val monthFormatter = DateTimeFormatter.ofPattern("MMMM yyyy", SpanishLocale)
        val dateTitleFormatter = DateTimeFormatter.ofPattern("dd 'de' MMM yyyy", SpanishLocale)
        val timeFormatter = DateTimeFormatter.ofPattern("h:mm a", SpanishLocale)
        val today = LocalDate.now()
        val yesterday = today.minusDays(1)

        data class TempGroup(
            val title: String,
            val month: String,
            val dateTime: ZonedDateTime,
            val payments: MutableList<Payment>
        )

        val dict = linkedMapOf<String, TempGroup>()

        paymentsState.pagosApi.forEach { api ->
            val zdt = parsePaymentDate(api.fechaPago)
            val localDate = zdt.toLocalDate()
            val title = when (localDate) {
                today -> "HOY"
                yesterday -> "AYER"
                else -> zdt.format(dateTitleFormatter).uppercase(SpanishLocale)
            }
            val monthString = zdt.format(monthFormatter).replaceFirstChar { it.titlecase(SpanishLocale) }
            val storeName = api.fiado?.tienda?.nombre ?: "Tienda"

            var extractedProducts = emptyList<String>()
            val serverProducts = api.fiado?.productos
            if (!serverProducts.isNullOrEmpty()) {
                extractedProducts = serverProducts
            } else {
                val rawNotes = api.notas.orEmpty()
                val lowerNotes = rawNotes.lowercase()
                if (rawNotes.isNotEmpty() && rawNotes != "null" &&
                    !lowerNotes.contains("abono a cuenta") &&
                    !lowerNotes.contains("abono correspondiente")
                ) {
                    extractedProducts = when {
                        "," in rawNotes -> rawNotes.split(",").map { it.trim() }
                        " y " in rawNotes -> rawNotes.split(" y ").map { it.trim() }
                        else -> listOf(rawNotes)
                    }
                }
            }
            if (extractedProducts.isEmpty()) {
                extractedProducts = listOf("Abono correspondiente a cuenta")
            }

            val payment = Payment(
                id = api.id,
                store = storeName,
                concept = api.notas?.takeIf { it.isNotEmpty() } ?: "Abono a cuenta",
                products = extractedProducts,
                amount = String.format(Locale.US, "S/ %.2f", api.monto),
                amountValue = api.monto,
                time = zdt.format(timeFormatter),
                date = zdt.format(dateTitleFormatter),
                method = api.metodoPago.replaceFirstChar { it.titlecase(SpanishLocale) },
                reference = api.referencia,
                fiadoId = api.fiado?.id,
                fiadoTotal = api.fiado?.montoTotal,
                fiadoEstado = api.fiado?.estado
            )

            val existing = dict[title]
            if (existing == null) {
                dict[title] = TempGroup(title, monthString, zdt, mutableListOf(payment))
            } else {
                existing.payments.add(payment)
            }
        }

        dict.values
            .sortedWith { g1, g2 ->
                when {
                    g1.title == "HOY" && g2.title != "HOY" -> -1
                    g2.title == "HOY" && g1.title != "HOY" -> 1
                    g1.title == "AYER" && g2.title != "AYER" -> -1
                    g2.title == "AYER" && g1.title != "AYER" -> 1
                    else -> g2.dateTime.compareTo(g1.dateTime)
                }
            }
            .map { PaymentGroup(title = it.title, month = it.month, payments = it.payments) }
    }

    val stores = remember(allGroups) {
        allGroups.flatMap { g -> g.payments.map { it.store } }.distinct().sorted()
    }
    val months = remember(allGroups) {
        allGroups.map { it.month }.distinct().sortedDescending()
    }
    val groups = remember(allGroups, selectedMonth, selectedStore) {
        allGroups
            .filter { selectedMonth.isEmpty() || it.month.equals(selectedMonth, ignoreCase = true) }
            .mapNotNull { group ->
                val storeFilter = selectedStore ?: return@mapNotNull group
                val filtered = group.payments.filter { it.store == storeFilter }
                if (filtered.isEmpty()) null else group.copy(payments = filtered)
            }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(FiColors.FiCanvas)
    ) {
        FiHeader(
            title = "Pagos",
            trailingBadge = unreadCount > 0,
            badgeCount = unreadCount,
            onLeading = onOpenMenu,
            onTrailing = onOpenNotifications
        )

        PullToRefreshBox(
            isRefreshing = isRefreshingPull,
            onRefresh = {
                scope.launch {
                    isRefreshingPull = true
                    paymentsStore.refresh(manually = true)
                    isRefreshingPull = false
                }
            },
            modifier = Modifier.fillMaxSize()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp)
                    .padding(top = 20.dp, bottom = 24.dp)
            ) {
                paymentsState.refreshBannerMessage?.let { banner ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 12.dp)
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
                    paymentsState.errorMessage != null && !paymentsState.hasLoadedOnce -> {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 60.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.WifiOff,
                                contentDescription = null,
                                tint = FiColors.FiDanger,
                                modifier = Modifier.size(40.dp)
                            )
                            Text(
                                text = "No se pudieron cargar tus pagos: ${paymentsState.errorMessage}",
                                style = poppins(14.sp),
                                color = FiColors.FiTextSecondary,
                                textAlign = TextAlign.Center
                            )
                            Text(
                                text = "Reintentar",
                                style = poppins(14.sp, FontWeight.SemiBold),
                                color = FiColors.FiTeal,
                                modifier = Modifier.clickable {
                                    scope.launch { paymentsStore.refresh(manually = true) }
                                }
                            )
                        }
                    }

                    paymentsState.pagosApi.isEmpty() -> {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(16.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 60.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.CreditCard,
                                contentDescription = null,
                                tint = FiColors.FiTextTertiary,
                                modifier = Modifier.size(56.dp)
                            )
                            Text(
                                text = "Aún no tienes pagos registrados",
                                style = poppins(16.sp, FontWeight.SemiBold),
                                color = FiColors.FiTextPrimary
                            )
                            Text(
                                text = "Tus abonos realizados en tienda aparecerán aquí.",
                                style = poppins(13.sp),
                                color = FiColors.FiTextSecondary,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(horizontal = 32.dp)
                            )
                        }
                    }

                    groups.isEmpty() -> {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(16.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 60.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.FilterList,
                                contentDescription = null,
                                tint = FiColors.FiTextTertiary,
                                modifier = Modifier.size(56.dp)
                            )
                            Text(
                                text = "No hay pagos con estos filtros",
                                style = poppins(16.sp, FontWeight.SemiBold),
                                color = FiColors.FiTextPrimary
                            )
                            Text(
                                text = "Restablecer filtros",
                                style = poppins(14.sp, FontWeight.SemiBold),
                                color = FiColors.FiTeal,
                                modifier = Modifier.clickable {
                                    selectedStore = null
                                    selectedMonth = ""
                                }
                            )
                        }
                    }

                    else -> {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 24.dp)
                        ) {
                            StoreFilterDropdown(
                                selectedStore = selectedStore,
                                stores = stores,
                                onSelect = { selectedStore = it },
                                modifier = Modifier.weight(1f)
                            )
                            MonthFilterDropdown(
                                selectedMonth = selectedMonth,
                                months = months,
                                onSelect = { selectedMonth = it },
                                modifier = Modifier.weight(1f)
                            )
                        }

                        groups.forEach { group ->
                            GroupLabel(
                                title = group.title,
                                modifier = Modifier.padding(bottom = 8.dp)
                            )

                            Column(
                                modifier = Modifier
                                    .padding(bottom = 24.dp)
                                    .fiCard(padding = 0.dp)
                            ) {
                                group.payments.forEachIndexed { index, payment ->
                                    PaymentRowView(
                                        payment = payment,
                                        onClick = { onSelectPayment(payment) }
                                    )
                                    if (index < group.payments.size - 1) {
                                        FiDivider(leadingInset = 56.dp)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StoreFilterDropdown(
    selectedStore: String?,
    stores: List<String>,
    onSelect: (String?) -> Unit,
    modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(false) }
    Box(modifier = modifier) {
        FilterPill(
            icon = Icons.Outlined.Storefront,
            title = selectedStore ?: "Todas las tiendas",
            onClick = { expanded = true }
        )
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            DropdownMenuItem(
                text = { Text("Todas las tiendas", style = poppins(14.sp)) },
                onClick = {
                    onSelect(null)
                    expanded = false
                }
            )
            stores.forEach { store ->
                DropdownMenuItem(
                    text = { Text(store, style = poppins(14.sp)) },
                    onClick = {
                        onSelect(store)
                        expanded = false
                    }
                )
            }
        }
    }
}

@Composable
private fun MonthFilterDropdown(
    selectedMonth: String,
    months: List<String>,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(false) }
    Box(modifier = modifier) {
        FilterPill(
            icon = Icons.Outlined.CalendarToday,
            title = selectedMonth.ifEmpty { "Todos los meses" },
            onClick = { expanded = true }
        )
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            DropdownMenuItem(
                text = { Text("Todos los meses", style = poppins(14.sp)) },
                onClick = {
                    onSelect("")
                    expanded = false
                }
            )
            months.forEach { month ->
                DropdownMenuItem(
                    text = {
                        Text(
                            text = if (selectedMonth == month) "✓ $month" else month,
                            style = poppins(14.sp)
                        )
                    },
                    onClick = {
                        onSelect(month)
                        expanded = false
                    }
                )
            }
        }
    }
}

@Composable
private fun FilterPill(
    icon: ImageVector,
    title: String,
    onClick: () -> Unit
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier
            .fillMaxWidth()
            .height(44.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(Color.White)
            .border(1.dp, FiColors.FiBorder, RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = FiColors.FiTeal,
            modifier = Modifier.size(16.dp)
        )
        Text(
            text = title,
            style = poppins(13.sp, FontWeight.Medium),
            color = FiColors.FiTextPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
        Icon(
            imageVector = Icons.Filled.KeyboardArrowDown,
            contentDescription = null,
            tint = FiColors.FiTextSecondary,
            modifier = Modifier.size(16.dp)
        )
    }
}

private fun parsePaymentDate(raw: String): ZonedDateTime {
    val zone = ZoneId.systemDefault()
    runCatching { return Instant.parse(raw).atZone(zone) }
    val patterns = listOf(
        "yyyy-MM-dd'T'HH:mm:ss.SSSZ",
        "yyyy-MM-dd'T'HH:mm:ssZ",
        "yyyy-MM-dd'T'HH:mm:ss",
        "yyyy-MM-dd HH:mm:ss",
        "yyyy-MM-dd"
    )
    for (p in patterns) {
        runCatching {
            val fmt = DateTimeFormatter.ofPattern(p, Locale.US)
            return if (p == "yyyy-MM-dd") {
                LocalDate.parse(raw.take(10), fmt).atStartOfDay(zone)
            } else {
                LocalDateTime.parse(raw, fmt).atZone(zone)
            }
        }
    }
    return ZonedDateTime.now(zone)
}
