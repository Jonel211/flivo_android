package com.flivo.feature.support

import android.content.Intent
import android.net.Uri
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChatBubble
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.QuestionAnswer
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.flivo.core.data.FaqSamples
import com.flivo.core.designsystem.components.FiHeader
import com.flivo.core.designsystem.components.FiHeaderLeading
import com.flivo.core.designsystem.components.SectionHeader
import com.flivo.core.designsystem.components.fiCard
import com.flivo.core.designsystem.theme.FiColors
import com.flivo.core.designsystem.theme.poppins
import com.flivo.core.model.Faq

@Composable
fun HelpScreen(
    onBack: () -> Unit
) {
    val context = LocalContext.current
    var openFaqIds by remember { mutableStateOf<Set<String>>(emptySet()) }
    val faqs = remember { FaqSamples.samples }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(FiColors.FiCanvas)
            .navigationBarsPadding()
    ) {
        FiHeader(
            title = "Ayuda",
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
            Text(
                text = "¿Cómo podemos ayudarte hoy?",
                style = poppins(22.sp, FontWeight.SemiBold),
                color = FiColors.FiTextPrimary,
                modifier = Modifier.padding(bottom = 16.dp)
            )

            // Contact Card
            Row(
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 28.dp)
                    .shadow(10.dp, RoundedCornerShape(20.dp))
                    .clip(RoundedCornerShape(20.dp))
                    .background(Brush.linearGradient(listOf(FiColors.FiTeal, FiColors.FiTealDark)))
                    .padding(20.dp)
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = "¿Tienes alguna duda?",
                        style = poppins(18.sp, FontWeight.SemiBold),
                        color = Color.White
                    )
                    Text(
                        text = "Estamos aquí para ayudarte con tus fiados.",
                        style = poppins(14.sp),
                        color = Color.White.copy(alpha = 0.9f),
                        modifier = Modifier.padding(bottom = 12.dp)
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier
                            .height(40.dp)
                            .clip(CircleShape)
                            .background(Color.White)
                            .clickable {
                                val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://wa.me/+51999999999"))
                                runCatching { context.startActivity(intent) }
                            }
                            .padding(horizontal = 16.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.ChatBubble,
                            contentDescription = null,
                            tint = FiColors.FiTealDark,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "Escríbenos",
                            style = poppins(14.sp, FontWeight.SemiBold),
                            color = FiColors.FiTealDark
                        )
                    }
                }

                Icon(
                    imageVector = Icons.Filled.QuestionAnswer,
                    contentDescription = null,
                    tint = Color.White.copy(alpha = 0.25f),
                    modifier = Modifier.size(44.dp)
                )
            }

            SectionHeader(
                title = "Preguntas frecuentes",
                modifier = Modifier.padding(bottom = 12.dp)
            )

            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                faqs.forEach { faq ->
                    val isOpen = faq.id in openFaqIds
                    FaqRowView(
                        faq = faq,
                        isOpen = isOpen,
                        onToggle = {
                            openFaqIds = if (isOpen) openFaqIds - faq.id else openFaqIds + faq.id
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun FaqRowView(
    faq: Faq,
    isOpen: Boolean,
    onToggle: () -> Unit
) {
    val rotation by animateFloatAsState(
        targetValue = if (isOpen) 180f else 0f,
        animationSpec = tween(250),
        label = "FaqChevron"
    )

    Column(modifier = Modifier.fiCard(padding = 0.dp)) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onToggle)
                .padding(16.dp)
        ) {
            Text(
                text = faq.question,
                style = poppins(15.sp, FontWeight.Medium),
                color = FiColors.FiTextPrimary,
                modifier = Modifier.weight(1f)
            )
            Icon(
                imageVector = Icons.Filled.KeyboardArrowDown,
                contentDescription = null,
                tint = if (isOpen) FiColors.FiTeal else FiColors.FiTextTertiary,
                modifier = Modifier
                    .size(20.dp)
                    .rotate(rotation)
            )
        }

        AnimatedVisibility(visible = isOpen) {
            Text(
                text = faq.answer,
                style = poppins(14.sp),
                color = FiColors.FiTextSecondary,
                modifier = Modifier
                    .padding(horizontal = 16.dp)
                    .padding(bottom = 16.dp)
            )
        }
    }
}
