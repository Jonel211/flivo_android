package com.flivo.feature.notifications

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.EventBusy
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.flivo.core.designsystem.theme.FiColors
import com.flivo.core.designsystem.theme.poppins
import com.flivo.core.model.AppNotification

@Composable
fun NotificationCardView(
    item: AppNotification,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val icon = when (item.kind) {
        AppNotification.Kind.OVERDUE -> Icons.Outlined.EventBusy
        AppNotification.Kind.REMINDER -> Icons.Outlined.NotificationsActive
        AppNotification.Kind.DUE_SOON -> Icons.Outlined.Schedule
    }

    Row(
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 14.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = FiColors.FiTeal,
            modifier = Modifier.size(22.dp)
        )

        Column(
            verticalArrangement = Arrangement.spacedBy(4.dp),
            modifier = Modifier.weight(1f)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = item.title,
                    style = poppins(15.sp, if (item.unread) FontWeight.SemiBold else FontWeight.Normal),
                    color = FiColors.FiTextPrimary,
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.size(8.dp))
                Text(
                    text = item.time,
                    style = poppins(12.sp),
                    color = FiColors.FiTextTertiary
                )
            }

            Text(
                text = item.message,
                style = poppins(13.sp),
                color = FiColors.FiTextSecondary
            )
        }

        Box(
            modifier = Modifier
                .padding(top = 7.dp)
                .size(8.dp)
                .clip(CircleShape)
                .background(if (item.unread) FiColors.FiTeal else Color.Transparent)
        )
    }
}
