package com.flivo.core.designsystem.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.flivo.core.designsystem.theme.FiColors
import com.flivo.core.designsystem.theme.poppins

enum class FiButtonStyle {
    /** Verde azulado (acciones de acceso y verificación) */
    PRIMARY,
    /** Dorado (registrar, guardar) */
    ACCENT,
    /** Contorno verde */
    OUTLINE;

    val fill: Color
        get() = when (this) {
            PRIMARY -> FiColors.FiTeal
            ACCENT -> FiColors.FiGold
            OUTLINE -> Color.White
        }

    val foreground: Color
        get() = if (this == OUTLINE) FiColors.FiTeal else Color.White
}

@Composable
fun FiButton(
    title: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    style: FiButtonStyle = FiButtonStyle.PRIMARY,
    icon: ImageVector? = null,
    isEnabled: Boolean = true
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.98f else 1f,
        animationSpec = tween(durationMillis = 150),
        label = "FiButtonScale"
    )

    Button(
        onClick = onClick,
        enabled = isEnabled,
        interactionSource = interactionSource,
        shape = RoundedCornerShape(14.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = style.fill,
            contentColor = style.foreground,
            disabledContainerColor = style.fill,
            disabledContentColor = style.foreground
        ),
        border = if (style == FiButtonStyle.OUTLINE) {
            BorderStroke(1.5.dp, FiColors.FiTeal)
        } else {
            null
        },
        contentPadding = PaddingValues(horizontal = 16.dp),
        elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp, pressedElevation = 0.dp),
        modifier = modifier
            .fillMaxWidth()
            .height(52.dp)
            .scale(scale)
            .alpha(if (isEnabled) 1f else 0.45f)
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
            }
            Text(
                text = title,
                style = poppins(16.sp, FontWeight.SemiBold)
            )
        }
    }
}
