package com.flivo.core.designsystem.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.flivo.core.designsystem.theme.FiColors
import com.flivo.core.designsystem.theme.poppins

enum class FiHeaderLeading {
    MENU,
    BACK
}

/** Barra superior verde de las pantallas internas. */
@Composable
fun FiHeader(
    title: String,
    modifier: Modifier = Modifier,
    leading: FiHeaderLeading = FiHeaderLeading.MENU,
    trailingIcon: ImageVector? = Icons.Outlined.Notifications,
    trailingLabel: String = "Notificaciones",
    trailingBadge: Boolean = false,
    badgeCount: Int = 0,
    secondaryTrailingIcon: ImageVector? = null,
    secondaryTrailingLabel: String = "",
    onLeading: () -> Unit = {},
    onTrailing: () -> Unit = {},
    onSecondaryTrailing: () -> Unit = {}
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(FiColors.FiTeal)
            .statusBarsPadding()
            .padding(top = 4.dp)
            .height(48.dp)
            .padding(horizontal = 8.dp)
    ) {
        // Leading + Trailing row
        Row(
            modifier = Modifier.fillMaxWidth().align(Alignment.Center),
            verticalAlignment = Alignment.CenterVertically
        ) {
            HeaderIconButton(
                icon = if (leading == FiHeaderLeading.MENU) Icons.Filled.Menu else Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                label = if (leading == FiHeaderLeading.MENU) "Menú" else "Atrás",
                onClick = onLeading
            )

            Spacer(modifier = Modifier.weight(1f))

            Row(
                horizontalArrangement = Arrangement.spacedBy(0.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (secondaryTrailingIcon != null) {
                    HeaderIconButton(
                        icon = secondaryTrailingIcon,
                        label = secondaryTrailingLabel.ifEmpty { "Acción" },
                        onClick = onSecondaryTrailing
                    )
                }

                if (trailingIcon != null) {
                    TrailingButtonWithBadge(
                        icon = trailingIcon,
                        label = trailingLabel,
                        trailingBadge = trailingBadge,
                        badgeCount = badgeCount,
                        onClick = onTrailing
                    )
                } else if (secondaryTrailingIcon == null) {
                    Spacer(modifier = Modifier.size(44.dp))
                }
            }
        }

        // Centered Title overlay
        Text(
            text = title,
            style = poppins(18.sp, FontWeight.SemiBold),
            color = Color.White,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier
                .align(Alignment.Center)
                .padding(horizontal = if (secondaryTrailingIcon != null) 96.dp else 56.dp)
        )
    }
}

@Composable
private fun TrailingButtonWithBadge(
    icon: ImageVector,
    label: String,
    trailingBadge: Boolean,
    badgeCount: Int,
    onClick: () -> Unit
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(44.dp)
            .clip(CircleShape)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick
            )
            .semantics { contentDescription = label }
    ) {
        Box {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(22.dp)
            )

            if (badgeCount > 0) {
                val badgeText = if (badgeCount > 99) "99+" else badgeCount.toString()
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .offset(x = 6.dp, y = (-5).dp)
                        .widthIn(min = 16.dp)
                        .height(16.dp)
                        .clip(CircleShape)
                        .background(FiColors.FiGold)
                        .border(1.5.dp, FiColors.FiTeal, CircleShape)
                        .padding(horizontal = if (badgeCount > 9) 4.dp else 3.dp)
                ) {
                    Text(
                        text = badgeText,
                        style = poppins(10.sp, FontWeight.Bold),
                        color = Color.Black
                    )
                }
            } else if (trailingBadge) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .offset(x = 3.dp, y = (-2).dp)
                        .size(9.dp)
                        .clip(CircleShape)
                        .background(FiColors.FiGold)
                        .border(1.5.dp, FiColors.FiTeal, CircleShape)
                )
            }
        }
    }
}

@Composable
private fun HeaderIconButton(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(44.dp)
            .clip(CircleShape)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick
            )
            .semantics { contentDescription = label }
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = Color.White,
            modifier = Modifier.size(22.dp)
        )
    }
}
