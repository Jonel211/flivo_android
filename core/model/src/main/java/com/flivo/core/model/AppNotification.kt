package com.flivo.core.model

import java.util.UUID

data class AppNotification(
    val id: String = UUID.randomUUID().toString(),
    val kind: Kind,
    val time: String,
    val title: String,
    val message: String,
    val unread: Boolean
) {
    enum class Kind {
        OVERDUE,
        REMINDER,
        DUE_SOON
    }
}

data class NotificationGroup(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val items: List<AppNotification>
)
