package com.flivo.feature.home

import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.WifiOff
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
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.flivo.core.data.DebtsStore
import com.flivo.core.data.NotificationsBadgeStore
import com.flivo.core.data.ProfileStore
import com.flivo.core.designsystem.R
import com.flivo.core.designsystem.components.FiHeader
import com.flivo.core.designsystem.components.SectionHeader
import com.flivo.core.designsystem.components.StatusBadge
import com.flivo.core.designsystem.components.fiCard
import com.flivo.core.designsystem.theme.FiColors
import com.flivo.core.designsystem.theme.poppins
import com.flivo.core.model.Store
import com.flivo.core.network.StoreLinkService
import kotlinx.coroutines.launch
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    profileStore: ProfileStore,
    debtsStore: DebtsStore,
    badgeStore: NotificationsBadgeStore,
    storeLinkService: StoreLinkService,
    onOpenMenu: () -> Unit,
    onOpenNotifications: () -> Unit
) {
    val scope = rememberCoroutineScope()
    val profileState by profileStore.state.collectAsStateWithLifecycle()
    val debtsState by debtsStore.state.collectAsStateWithLifecycle()
    val unreadCount by badgeStore.unreadCount.collectAsStateWithLifecycle()

    var isShowingScanner by remember { mutableStateOf(false) }
    var isRefreshingPull by remember { mutableStateOf(false) }

    val mappedStores = remember(debtsState.storeSummaries, debtsState.fiadosApi) {
        debtsState.storeSummaries.map { summary ->
            val fiados = debtsState.fiadosApi.filter { it.tienda?.id == summary.tienda.id }
            Store(
                id = summary.tienda.id,
                name = summary.tienda.nombre,
                description = "${fiados.size} fiados registrados",
                date = fiados.firstOrNull()?.fechaCreacion?.take(10).orEmpty(),
                used = summary.saldoActual,
                limit = summary.limiteCredito,
                imagenUrl = summary.tienda.imagenUrl
            )
        }.sortedBy { it.name }
    }

    LaunchedEffect(Unit) {
        badgeStore.update(debtsState.fiadosApi)
        badgeStore.refresh()
    }

    LaunchedEffect(debtsState.fiadosApi.size) {
        badgeStore.update(debtsState.fiadosApi)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(FiColors.FiCanvas)
    ) {
        FiHeader(
            title = "Bienvenido",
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
                    badgeStore.refresh()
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
                debtsState.refreshBannerMessage?.let { banner ->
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

                // Saludo y Botón de vincular
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 16.dp)
                ) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(2.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = "Hola, ${profileState.profile.firstName}",
                            style = poppins(22.sp, FontWeight.SemiBold),
                            color = FiColors.FiTextPrimary
                        )
                        Text(
                            text = "Este es el resumen de tus fiados",
                            style = poppins(14.sp),
                            color = FiColors.FiTextSecondary
                        )
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(FiColors.FiGold)
                            .clickable { isShowingScanner = true }
                            .padding(horizontal = 14.dp, vertical = 8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.QrCodeScanner,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "Vincular",
                            style = poppins(13.sp, FontWeight.SemiBold),
                            color = Color.White
                        )
                    }
                }

                if (debtsState.errorMessage != null && !debtsState.hasLoadedOnce) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 40.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.WifiOff,
                            contentDescription = null,
                            tint = FiColors.FiDanger,
                            modifier = Modifier.size(40.dp)
                        )
                        Text(
                            text = "No se pudo cargar tu resumen: ${debtsState.errorMessage}",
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
                } else {
                    TotalOwedCard(
                        total = String.format(Locale.US, "%.2f", debtsState.totalOwed),
                        score = debtsState.clientScore,
                        category = debtsState.clientCategory,
                        modifier = Modifier.padding(bottom = 28.dp)
                    )

                    SectionHeader(
                        title = "Tiendas vinculadas",
                        trailing = "${mappedStores.size} tiendas",
                        modifier = Modifier.padding(bottom = 12.dp)
                    )

                    if (mappedStores.isEmpty()) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier
                                .fiCard()
                                .padding(vertical = 12.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.ShoppingCart,
                                contentDescription = null,
                                tint = FiColors.FiTextTertiary,
                                modifier = Modifier.size(40.dp)
                            )
                            Text(
                                text = "Aún no tienes tiendas vinculadas.",
                                style = poppins(14.sp, FontWeight.Medium),
                                color = FiColors.FiTextSecondary
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(FiColors.FiGold)
                                    .clickable { isShowingScanner = true }
                                    .padding(horizontal = 16.dp, vertical = 10.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.QrCodeScanner,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = "Escanear QR de Tienda",
                                    style = poppins(13.sp, FontWeight.SemiBold),
                                    color = Color.White
                                )
                            }
                        }
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            mappedStores.forEach { store ->
                                StoreCardView(store = store)
                            }
                        }
                    }
                }
            }
        }
    }

    if (isShowingScanner) {
        LinkStoreScannerSheet(
            storeLinkService = storeLinkService,
            onDismiss = { isShowingScanner = false },
            onStoreLinked = {
                scope.launch {
                    debtsStore.refresh(profileStore)
                    badgeStore.refresh()
                }
            }
        )
    }
}

@Composable
private fun TotalOwedCard(
    total: String,
    score: Int?,
    category: String,
    modifier: Modifier = Modifier
) {
    val rightTop = Color(0xFF308C85)
    val rightBot = Color(0xFF267570)
    val orangeTop = Color(0xFFF5CD78)
    val orangeMid = FiColors.FiOrange
    val orangeBot = Color(0xFFBE821E)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .shadow(12.dp, RoundedCornerShape(22.dp))
            .clip(RoundedCornerShape(22.dp))
            .background(Brush.linearGradient(listOf(rightTop, rightBot)))
    ) {
        // Panel curvo izquierdo naranja
        Canvas(modifier = Modifier.matchParentSize()) {
            val w = size.width
            val h = size.height
            val path = Path().apply {
                moveTo(0f, 0f)
                lineTo(w * 0.51f, 0f)
                cubicTo(
                    w * 0.47f, h * 0.25f,
                    w * 0.38f, h * 0.62f,
                    w * 0.29f, h
                )
                lineTo(0f, h)
                close()
            }
            drawPath(
                path = path,
                brush = Brush.verticalGradient(listOf(orangeTop, orangeMid, orangeBot))
            )
        }

        Column(
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.padding(16.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Image(
                    painter = painterResource(id = R.drawable.card_tiendas),
                    contentDescription = null,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .size(width = 120.dp, height = 105.dp)
                        .scale(1.25f)
                        .offset(x = 8.dp)
                )

                Column(
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier
                        .weight(1f)
                        .padding(start = 24.dp)
                ) {
                    Text(
                        text = "Total debiendo",
                        style = poppins(18.sp, FontWeight.Medium),
                        color = Color.White.copy(alpha = 0.92f)
                    )
                    Text(
                        text = "S/ $total",
                        style = poppins(32.sp, FontWeight.Bold),
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            // Píldora del score
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(
                        Brush.horizontalGradient(
                            listOf(Color.White.copy(alpha = 0.24f), Color.White.copy(alpha = 0.07f))
                        )
                    )
                    .padding(horizontal = 14.dp, vertical = 10.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.BarChart,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = "Score crediticio",
                    style = poppins(12.sp, FontWeight.Medium),
                    color = Color.White,
                    maxLines = 1
                )

                Spacer(modifier = Modifier.weight(1f))

                Box(
                    modifier = Modifier
                        .width(1.dp)
                        .height(22.dp)
                        .background(Color.White.copy(alpha = 0.35f))
                )

                StatusBadge(
                    text = category,
                    icon = when {
                        (score ?: 0) >= 90 -> Icons.Filled.AutoAwesome
                        score == null -> Icons.Filled.Schedule
                        else -> Icons.Filled.Warning
                    },
                    foreground = Color.Black,
                    background = FiColors.FiOrange
                )
            }
        }
    }
}
