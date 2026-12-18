package com.flivo.feature.notifications

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.NotificationsOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.flivo.core.data.NotificationsBadgeStore
import com.flivo.core.designsystem.components.FiDivider
import com.flivo.core.designsystem.components.FiHeader
import com.flivo.core.designsystem.components.FiHeaderLeading
import com.flivo.core.designsystem.theme.FiColors
import com.flivo.core.designsystem.theme.poppins
import com.flivo.core.model.AppNotification
import com.flivo.core.model.NotificationGroup
import com.flivo.core.network.DebtsService
import kotlinx.coroutines.launch
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotificationsScreen(
    debtsService: DebtsService,
    badgeStore: NotificationsBadgeStore,
    onBack: () -> Unit
) {
    val scope = rememberCoroutineScope()
    var groups by remember { mutableStateOf<List<NotificationGroup>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    var isRefreshing by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var isConfirmingDelete by remember { mutableStateOf(false) }

    val unreadCount = remember(groups) {
        groups.flatMap { it.items }.count { it.unread }
    }

    LaunchedEffect(unreadCount) {
        badgeStore.setUnreadCount(unreadCount)
    }

    suspend fun loadReminders(showSpinner: Boolean = true) {
        if (showSpinner) isLoading = true
        errorMessage = null
        try {
            val fiados = debtsService.fetchMyDebts()
            val read = badgeStore.getReadIds()
            val deleted = badgeStore.getDeletedIds()
            val items = fiados.mapNotNull { fiado ->
                val days = fiado.daysUntilDue ?: return@mapNotNull null
                if (days > 2) return@mapNotNull null
                val id = NotificationsBadgeStore.notificationId(fiado, days)
                if (id in deleted) return@mapNotNull null

                val title = when {
                    days < 0 -> "Pago vencido"
                    days == 0 -> "Tu fiado vence hoy"
                    days == 1 -> "Tu fiado vence mañana"
                    else -> "Tu fiado vence en 2 días"
                }
                val timeLabel = when {
                    days < 0 -> "Vencido"
                    days == 0 -> "Hoy"
                    days == 1 -> "1 día"
                    else -> "2 días"
                }
                val storeName = fiado.tienda?.nombre ?: "Tu tienda"
                val dueStr = fiado.fechaVencimiento?.take(10).orEmpty()
                val msg = "$storeName: saldo pendiente ${
                    String.format(Locale.US, "S/ %.2f", fiado.saldoPendiente)
                }. Vence el $dueStr."

                AppNotification(
                    id = id,
                    kind = if (days < 0) AppNotification.Kind.OVERDUE else AppNotification.Kind.DUE_SOON,
                    time = timeLabel,
                    title = title,
                    message = msg,
                    unread = id !in read
                )
            }
            groups = if (items.isEmpty()) emptyList() else listOf(NotificationGroup(title = "Avisos de tus fiados", items = items))
            badgeStore.setUnreadCount(items.count { it.unread })
        } catch (e: Exception) {
            errorMessage = "No se pudieron cargar los avisos: ${e.message}"
        } finally {
            isLoading = false
        }
    }

    LaunchedEffect(Unit) {
        loadReminders(showSpinner = true)
    }

    fun markAsRead(itemId: String) {
        groups = groups.map { group ->
            group.copy(
                items = group.items.map { item ->
                    if (item.id == itemId) item.copy(unread = false) else item
                }
            )
        }
        val updatedRead = badgeStore.getReadIds() + itemId
        badgeStore.saveReadIds(updatedRead)
    }

    fun markAllRead() {
        val allIds = groups.flatMap { it.items }.map { it.id }.toSet()
        groups = groups.map { group ->
            group.copy(items = group.items.map { it.copy(unread = false) })
        }
        badgeStore.saveReadIds(badgeStore.getReadIds() + allIds)
        badgeStore.setUnreadCount(0)
    }

    fun deleteAllNotifications() {
        val allIds = groups.flatMap { it.items }.map { it.id }.toSet()
        badgeStore.saveDeletedIds(badgeStore.getDeletedIds() + allIds)
        groups = emptyList()
        badgeStore.setUnreadCount(0)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .navigationBarsPadding()
    ) {
        FiHeader(
            title = "Notificaciones",
            leading = FiHeaderLeading.BACK,
            trailingIcon = if (groups.isEmpty()) null else Icons.Outlined.Delete,
            trailingLabel = "Eliminar todas",
            onLeading = onBack,
            onTrailing = { isConfirmingDelete = true }
        )

        when {
            isLoading -> {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.fillMaxSize()
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        CircularProgressIndicator(color = FiColors.FiTeal)
                        Text(
                            text = "Cargando avisos...",
                            style = poppins(14.sp),
                            color = FiColors.FiTextSecondary
                        )
                    }
                }
            }

            errorMessage != null -> {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp)
                ) {
                    Text(
                        text = errorMessage.orEmpty(),
                        style = poppins(14.sp),
                        color = FiColors.FiDanger
                    )
                }
            }

            groups.isEmpty() -> {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.fillMaxSize()
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.NotificationsOff,
                            contentDescription = null,
                            tint = FiColors.FiTextTertiary,
                            modifier = Modifier.size(38.dp)
                        )
                        Text(
                            text = "No tienes notificaciones",
                            style = poppins(16.sp, FontWeight.Medium),
                            color = FiColors.FiTextSecondary
                        )
                    }
                }
            }

            else -> {
                PullToRefreshBox(
                    isRefreshing = isRefreshing,
                    onRefresh = {
                        scope.launch {
                            isRefreshing = true
                            loadReminders(showSpinner = false)
                            isRefreshing = false
                        }
                    },
                    modifier = Modifier.fillMaxSize()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(horizontal = 20.dp)
                            .padding(bottom = 24.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 16.dp)
                        ) {
                            Text(
                                text = if (unreadCount == 0) "Todo al día" else "$unreadCount sin leer",
                                style = poppins(14.sp, FontWeight.Medium),
                                color = FiColors.FiTextSecondary
                            )
                            Spacer(modifier = Modifier.weight(1f))
                            if (unreadCount > 0) {
                                Text(
                                    text = "Marcar todas como leídas",
                                    style = poppins(14.sp, FontWeight.Medium),
                                    color = FiColors.FiTeal,
                                    modifier = Modifier.clickable(onClick = ::markAllRead)
                                )
                            }
                        }

                        groups.forEach { group ->
                            Text(
                                text = group.title,
                                style = poppins(15.sp, FontWeight.SemiBold),
                                color = FiColors.FiTextPrimary,
                                modifier = Modifier.padding(top = 24.dp, bottom = 2.dp)
                            )

                            group.items.forEachIndexed { index, item ->
                                NotificationCardView(
                                    item = item,
                                    onClick = { markAsRead(item.id) }
                                )
                                if (index < group.items.size - 1) {
                                    FiDivider(leadingInset = 36.dp)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (isConfirmingDelete) {
        AlertDialog(
            onDismissRequest = { isConfirmingDelete = false },
            title = { Text("¿Eliminar todas las notificaciones?", style = poppins(17.sp, FontWeight.SemiBold)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        isConfirmingDelete = false
                        deleteAllNotifications()
                    }
                ) {
                    Text("Eliminar todas", color = FiColors.FiDanger, style = poppins(14.sp, FontWeight.SemiBold))
                }
            },
            dismissButton = {
                TextButton(onClick = { isConfirmingDelete = false }) {
                    Text("Cancelar", color = FiColors.FiTextSecondary, style = poppins(14.sp))
                }
            }
        )
    }
}
