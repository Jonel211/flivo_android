package com.flivo.core.designsystem.components

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.flivo.core.designsystem.theme.FiColors
import com.flivo.core.designsystem.theme.poppins

/** Título de sección dentro de una pantalla. */
@Composable
fun SectionHeader(
    title: String,
    modifier: Modifier = Modifier,
    trailing: String? = null
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Bottom
    ) {
        Text(
            text = title,
            style = poppins(17.sp, FontWeight.SemiBold),
            color = FiColors.FiTextPrimary
        )
        Spacer(modifier = Modifier.weight(1f))
        if (trailing != null) {
            Text(
                text = trailing,
                style = poppins(13.sp),
                color = FiColors.FiTextSecondary
            )
        }
    }
}

/** Título pequeño de grupo (estilo Ajustes). */
@Composable
fun GroupLabel(
    title: String,
    modifier: Modifier = Modifier
) {
    Text(
        text = title.uppercase(),
        style = poppins(12.sp, FontWeight.SemiBold).copy(letterSpacing = 0.6.sp),
        color = FiColors.FiTextSecondary,
        modifier = modifier.padding(start = 4.dp)
    )
}
