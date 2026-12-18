package com.flivo.feature.home

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.flivo.core.designsystem.theme.FiColors
import com.flivo.core.designsystem.theme.poppins

enum class MainTab(
    val title: String,
    val icon: ImageVector,
    val selectedIcon: ImageVector
) {
    HOME("Inicio", Icons.Outlined.Home, Icons.Filled.Home),
    CREDITS("Mis fiados", Icons.Outlined.ReceiptLong, Icons.Filled.ReceiptLong),
    PAYMENTS("Pagos", Icons.Outlined.AccountBalanceWallet, Icons.Filled.AccountBalanceWallet),
    PROFILE("Perfil", Icons.Outlined.Person, Icons.Filled.Person)
}

@Composable
fun MainTabBar(
    selected: MainTab,
    onSelect: (MainTab) -> Unit,
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current

    Row(
        modifier = modifier
            .fillMaxWidth()
            .shadow(8.dp)
            .background(Color.White)
            .navigationBarsPadding()
            .padding(horizontal = 8.dp)
    ) {
        MainTab.entries.forEach { item ->
            val isSelected = selected == item
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp),
                modifier = Modifier
                    .weight(1f)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = {
                            if (selected != item) {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onSelect(item)
                            }
                        }
                    )
                    .padding(vertical = 8.dp)
            ) {
                Icon(
                    imageVector = if (isSelected) item.selectedIcon else item.icon,
                    contentDescription = item.title,
                    tint = if (isSelected) FiColors.FiGold else FiColors.FiTextTertiary,
                    modifier = Modifier.size(24.dp)
                )
                Text(
                    text = item.title,
                    style = poppins(12.sp, if (isSelected) FontWeight.SemiBold else FontWeight.Medium),
                    color = if (isSelected) FiColors.FiGold else FiColors.FiTextTertiary
                )
            }
        }
    }
}
