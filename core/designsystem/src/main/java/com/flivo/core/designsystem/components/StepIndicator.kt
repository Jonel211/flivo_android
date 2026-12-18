package com.flivo.core.designsystem.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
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

/** Indicador de pasos 1 — 2 — 3 del flujo de recuperar contraseña. */
@Composable
fun StepIndicator(
    current: Int,
    modifier: Modifier = Modifier,
    total: Int = 3
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically
    ) {
        for (step in 1..total) {
            val isDone = step < current
            val isCurrent = step == current
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(if (isDone || isCurrent) FiColors.FiGold else Color.White)
                    .then(
                        if (!isDone && !isCurrent) {
                            Modifier.border(1.5.dp, FiColors.FiBorder, CircleShape)
                        } else {
                            Modifier
                        }
                    )
            ) {
                if (isDone) {
                    Icon(
                        imageVector = Icons.Filled.Check,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(16.dp)
                    )
                } else {
                    Text(
                        text = step.toString(),
                        style = poppins(14.sp, FontWeight.SemiBold),
                        color = if (isCurrent) Color.White else FiColors.FiTextTertiary
                    )
                }
            }

            if (step < total) {
                Box(
                    modifier = Modifier
                        .padding(horizontal = 6.dp)
                        .width(36.dp)
                        .height(3.dp)
                        .clip(CircleShape)
                        .background(if (step < current) FiColors.FiGold else FiColors.FiBorder)
                )
            }
        }
    }
}
