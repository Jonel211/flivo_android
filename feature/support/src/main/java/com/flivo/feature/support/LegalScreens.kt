package com.flivo.feature.support

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.flivo.core.data.LegalTextLoader
import com.flivo.core.designsystem.components.FiButton
import com.flivo.core.designsystem.components.FiButtonStyle
import com.flivo.core.designsystem.components.FiHeader
import com.flivo.core.designsystem.components.FiHeaderLeading
import com.flivo.core.designsystem.theme.FiColors
import com.flivo.core.designsystem.theme.poppins

@Composable
fun TermsScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val terms = remember { LegalTextLoader.load(context).terms }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(FiColors.FiCanvas)
            .navigationBarsPadding()
    ) {
        FiHeader(
            title = "Términos y condiciones",
            leading = FiHeaderLeading.BACK,
            trailingIcon = null,
            onLeading = onBack
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(Color.White)
                    .border(1.dp, FiColors.FiTeal.copy(alpha = 0.3f), RoundedCornerShape(18.dp))
                    .padding(20.dp)
            ) {
                LegalParagraph(terms.intro)
                LegalParagraph(terms.description)

                BulletList(terms.features)

                LegalParagraph(terms.responsibility)
                LegalParagraph(terms.accuracy)
                LegalParagraph(terms.internalUse)
                LegalParagraph(terms.consent)
                LegalParagraph(terms.reports)
                LegalParagraph(terms.noInvoice)
                LegalParagraph(terms.property)
                LegalParagraph(terms.balance)
                LegalParagraph(terms.availability)
                LegalParagraph(terms.updates)
                LegalParagraph(terms.contact)

                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 14.dp)
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .weight(1f)
                            .height(52.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0xFFE6AD40))
                            .clickable(onClick = onBack)
                    ) {
                        Text(
                            text = "Rechazar",
                            style = poppins(14.sp, FontWeight.Bold),
                            color = Color.White
                        )
                    }

                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .weight(1f)
                            .height(52.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(FiColors.FiTeal)
                            .clickable(onClick = onBack)
                    ) {
                        Text(
                            text = "Aceptar y\nContinúa",
                            style = poppins(13.sp, FontWeight.Bold),
                            color = Color.White,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun PrivacyScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val privacy = remember { LegalTextLoader.load(context).privacy }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(FiColors.FiCanvas)
            .navigationBarsPadding()
    ) {
        FiHeader(
            title = "Política de privacidad",
            leading = FiHeaderLeading.BACK,
            trailingIcon = null,
            onLeading = onBack
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(Color.White)
                    .border(1.dp, FiColors.FiTeal.copy(alpha = 0.3f), RoundedCornerShape(18.dp))
                    .padding(20.dp)
            ) {
                LegalParagraph(privacy.intro)
                LegalParagraph(privacy.collectIntro)
                BulletList(privacy.collectedData)
                LegalParagraph(privacy.purposesIntro)
                BulletList(privacy.purposes)
                LegalParagraph(privacy.dataSecurity)
                LegalParagraph(privacy.retention)
                LegalParagraph(privacy.thirdPartiesIntro)
                BulletList(privacy.thirdParties)
                LegalParagraph(privacy.rights)
                LegalParagraph(privacy.updates)
                LegalParagraph(privacy.contactIntro)
                BulletList(privacy.contactChannels)

                FiButton(
                    title = "Entendido",
                    style = FiButtonStyle.ACCENT,
                    onClick = onBack,
                    modifier = Modifier.padding(top = 14.dp)
                )
            }
        }
    }
}

@Composable
private fun LegalParagraph(text: String) {
    Text(
        text = text,
        style = poppins(14.sp),
        color = FiColors.FiTextPrimary
    )
}

@Composable
private fun BulletList(items: List<String>) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        items.forEach { item ->
            Row(
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = "•",
                    style = poppins(14.sp, FontWeight.Bold),
                    color = FiColors.FiTeal
                )
                Text(
                    text = item,
                    style = poppins(14.sp),
                    color = FiColors.FiTextPrimary,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}
