package com.flivo.core.designsystem.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.flivo.core.designsystem.R
import com.flivo.core.designsystem.theme.FiColors
import com.flivo.core.designsystem.theme.poppins

enum class FlivoLogoLayout {
    ICON_ONLY,
    HORIZONTAL,
    VERTICAL
}

@Composable
fun FlivoLogo(
    modifier: Modifier = Modifier,
    layout: FlivoLogoLayout = FlivoLogoLayout.VERTICAL,
    iconHeight: Dp = 60.dp
) {
    when (layout) {
        FlivoLogoLayout.ICON_ONLY -> {
            LogoIcon(iconHeight = iconHeight, modifier = modifier)
        }
        FlivoLogoLayout.HORIZONTAL -> {
            Row(
                modifier = modifier,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                LogoIcon(iconHeight = iconHeight)
                Wordmark(size = (iconHeight.value * 0.5f).sp)
            }
        }
        FlivoLogoLayout.VERTICAL -> {
            Column(
                modifier = modifier,
                verticalArrangement = Arrangement.spacedBy(6.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                LogoIcon(iconHeight = iconHeight)
                Wordmark(size = (iconHeight.value * 0.4f).sp)
            }
        }
    }
}

@Composable
private fun LogoIcon(iconHeight: Dp, modifier: Modifier = Modifier) {
    Image(
        painter = painterResource(id = R.drawable.logo),
        contentDescription = null,
        contentScale = ContentScale.Fit,
        modifier = modifier.height(iconHeight)
    )
}

@Composable
private fun Wordmark(size: TextUnit) {
    Text(
        text = "FLIVO",
        style = poppins(size, FontWeight.Bold).copy(letterSpacing = 1.5.sp),
        color = FiColors.FiNavy
    )
}
