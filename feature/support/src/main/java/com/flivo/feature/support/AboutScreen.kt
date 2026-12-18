package com.flivo.feature.support

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.TrendingUp
import androidx.compose.material.icons.outlined.CreditCard
import androidx.compose.material.icons.outlined.Payments
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.flivo.core.designsystem.components.FiHeader
import com.flivo.core.designsystem.components.FiHeaderLeading
import com.flivo.core.designsystem.components.FlivoLogo
import com.flivo.core.designsystem.components.FlivoLogoLayout
import com.flivo.core.designsystem.components.IconTile
import com.flivo.core.designsystem.components.SectionHeader
import com.flivo.core.designsystem.components.fiCard
import com.flivo.core.designsystem.theme.FiColors
import com.flivo.core.designsystem.theme.poppins

private data class AboutFeature(
    val icon: ImageVector,
    val title: String
)

@Composable
fun AboutScreen(
    appVersionDisplay: String,
    onBack: () -> Unit
) {
    var isShowingGame by remember { mutableStateOf(false) }

    val features = remember {
        listOf(
            AboutFeature(Icons.Outlined.ReceiptLong, "Ver mis fiados"),
            AboutFeature(Icons.Outlined.Payments, "Historial de pagos"),
            AboutFeature(Icons.Outlined.CreditCard, "Consultar mi límite"),
            AboutFeature(Icons.AutoMirrored.Outlined.TrendingUp, "Ver mi score")
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(FiColors.FiCanvas)
            .navigationBarsPadding()
    ) {
        FiHeader(
            title = "Acerca de Flivo",
            leading = FiHeaderLeading.BACK,
            trailingIcon = null,
            onLeading = onBack
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(top = 24.dp, bottom = 24.dp)
        ) {
            // Brand card
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .padding(bottom = 28.dp)
                    .fiCard(padding = 24.dp, cornerRadius = 20.dp)
            ) {
                FlivoLogo(
                    layout = FlivoLogoLayout.VERTICAL,
                    iconHeight = 64.dp,
                    modifier = Modifier.clickable { isShowingGame = true }
                )
                Text(
                    text = "Digitalizando la confianza",
                    style = poppins(14.sp),
                    color = FiColors.FiTextSecondary
                )
                Text(
                    text = appVersionDisplay,
                    style = poppins(12.sp),
                    color = FiColors.FiTextTertiary
                )
            }

            SectionHeader(
                title = "Quiénes somos",
                modifier = Modifier.padding(bottom = 8.dp)
            )
            Text(
                text = "Flivo te permite ver tus fiados y pagos en cada tienda de forma clara y transparente.",
                style = poppins(14.sp),
                color = FiColors.FiTextSecondary,
                modifier = Modifier
                    .padding(bottom = 28.dp)
                    .fiCard()
            )

            SectionHeader(
                title = "Qué puedes hacer",
                modifier = Modifier.padding(bottom = 12.dp)
            )

            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.padding(bottom = 28.dp)
            ) {
                features.chunked(2).forEach { rowItems ->
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        rowItems.forEach { feature ->
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center,
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 110.dp)
                                    .fiCard()
                            ) {
                                IconTile(icon = feature.icon, size = 40.dp)
                                Text(
                                    text = feature.title,
                                    style = poppins(14.sp, FontWeight.SemiBold),
                                    color = FiColors.FiTextPrimary,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.padding(top = 10.dp)
                                )
                            }
                        }
                    }
                }
            }

            Text(
                text = "© 2026 Flivo",
                style = poppins(12.sp),
                color = FiColors.FiTextTertiary,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }

    if (isShowingGame) {
        FlivoMarketGameDialog(onDismiss = { isShowingGame = false })
    }
}
