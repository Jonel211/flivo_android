package com.flivo.core.designsystem.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.flivo.core.designsystem.theme.FiColors

/** Tarjeta blanca con esquinas redondeadas y sombra suave. */
fun Modifier.fiCard(
    padding: Dp = 16.dp,
    cornerRadius: Dp = 16.dp
): Modifier = this
    .fillMaxWidth()
    .shadow(
        elevation = 4.dp,
        shape = RoundedCornerShape(cornerRadius),
        ambientColor = Color.Black.copy(alpha = 0.08f),
        spotColor = Color.Black.copy(alpha = 0.08f)
    )
    .background(Color.White, RoundedCornerShape(cornerRadius))
    .padding(padding)

/** Línea divisoria fina. */
@Composable
fun FiDivider(
    modifier: Modifier = Modifier,
    leadingInset: Dp = 0.dp
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(start = leadingInset)
            .height(1.dp)
            .background(FiColors.FiDivider)
    )
}
