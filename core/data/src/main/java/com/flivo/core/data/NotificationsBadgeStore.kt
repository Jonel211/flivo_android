package com.flivo.core.data

import android.content.Context
import com.flivo.core.network.DebtsService
import com.flivo.core.network.FiadoApi
import com.flivo.core.network.SessionStorage
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class NotificationsBadgeStore(
    context: Context,
    private val sessionStorage: SessionStorage,
    private val debtsService: DebtsService
) {
    private val prefs = context.applicationContext.getSharedPreferences("flivo_notifications", Context.MODE_PRIVATE)

    private val _unreadCount = MutableStateFlow(0)
    val unreadCount: StateFlow<Int> = _unreadCount.asStateFlow()

    val currentUserKey: String
        get() = sessionStorage.userId?.trim()?.ifEmpty { null } ?: "guest"

    private fun readKey(userKey: String = currentUserKey) = "readReminders_$userKey"
    private fun deletedKey(userKey: String = currentUserKey) = "deletedReminders_$userKey"

    fun getReadIds(): Set<String> = prefs.getStringSet(readKey(), emptySet()) ?: emptySet()
    fun getDeletedIds(): Set<String> = prefs.getStringSet(deletedKey(), emptySet()) ?: emptySet()

    fun saveReadIds(ids: Set<String>) {
        prefs.edit().putStringSet(readKey(), ids).apply()
    }

    fun saveDeletedIds(ids: Set<String>) {
        prefs.edit().putStringSet(deletedKey(), ids).apply()
    }

    suspend fun refresh() {
        try {
            val fiados = debtsService.fetchMyDebts()
            update(fiados)
        } catch (_: Exception) {
            // Conserva el último conteo conocido si hay error de red
        }
    }

    fun update(fiados: List<FiadoApi>) {
        val read = getReadIds()
        val deleted = getDeletedIds()
        val activeUnread = fiados.mapNotNull { fiado ->
            val days = fiado.daysUntilDue ?: return@mapNotNull null
            if (days > 2) return@mapNotNull null
            val id = notificationId(fiado, days)
            if (id in deleted || id in read) null else id
        }
        _unreadCount.value = activeUnread.size
    }

    fun setUnreadCount(count: Int) {
        _unreadCount.value = count.coerceAtLeast(0)
    }

    companion object {
        fun notificationId(fiado: FiadoApi, daysUntilDue: Int): String {
            val due = fiado.fechaVencimiento.orEmpty()
            val bucket = if (daysUntilDue < 0) "mora" else "upcoming"
            return "${fiado.id}-$due-$bucket"
        }
    }
}
