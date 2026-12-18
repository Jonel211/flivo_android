package com.flivo.feature.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.outlined.MarkChatUnread
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.flivo.core.designsystem.components.FiButton
import com.flivo.core.designsystem.components.IconTile
import com.flivo.core.designsystem.components.OtpField
import com.flivo.core.designsystem.theme.FiColors
import com.flivo.core.designsystem.theme.PoppinsFontFamily
import com.flivo.core.designsystem.theme.poppins
import kotlinx.coroutines.delay
import java.util.Locale

@Composable
fun PhoneVerificationScreen(
    onBack: () -> Unit,
    onVerified: () -> Unit
) {
    var code by remember { mutableStateOf("") }
    var secondsLeft by remember { mutableIntStateOf(30) }

    LaunchedEffect(secondsLeft) {
        if (secondsLeft > 0) {
            delay(1000L)
            secondsLeft -= 1
        }
    }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .fillMaxSize()
            .background(FiColors.FiCanvas)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 24.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp)
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(42.dp)
                    .shadow(4.dp, CircleShape)
                    .clip(CircleShape)
                    .background(Color.White)
                    .clickable(onClick = onBack)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                    contentDescription = "Atrás",
                    tint = FiColors.FiTextPrimary
                )
            }
        }

        Spacer(modifier = Modifier.height(28.dp))

        IconTile(
            icon = Icons.Outlined.MarkChatUnread,
            size = 72.dp,
            isCircle = true
        )

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = "Verifica tu número",
            style = poppins(26.sp, FontWeight.Bold),
            color = FiColors.FiTextPrimary
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = buildAnnotatedString {
                append("Te enviamos un código de 6 dígitos al\n")
                withStyle(SpanStyle(fontFamily = PoppinsFontFamily, fontWeight = FontWeight.SemiBold, color = FiColors.FiTextPrimary)) {
                    append("+51 999 999 999")
                }
            },
            style = poppins(15.sp),
            color = FiColors.FiTextSecondary,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(32.dp))

        OtpField(
            code = code,
            onCodeChange = { code = it }
        )

        Spacer(modifier = Modifier.height(28.dp))

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = "¿No recibiste el código?",
                style = poppins(14.sp),
                color = FiColors.FiTextSecondary
            )
            if (secondsLeft > 0) {
                Text(
                    text = String.format(Locale.US, "Reenviar en 0:%02d", secondsLeft),
                    style = poppins(14.sp, FontWeight.Medium),
                    color = FiColors.FiTextTertiary
                )
            } else {
                Text(
                    text = "Reenviar ahora",
                    style = poppins(14.sp, FontWeight.SemiBold),
                    color = FiColors.FiTeal,
                    modifier = Modifier.clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = {
                            code = ""
                            secondsLeft = 30
                        }
                    )
                )
            }
        }

        Spacer(modifier = Modifier.weight(1f))

        FiButton(
            title = "Verificar",
            isEnabled = code.length == 6,
            onClick = onVerified,
            modifier = Modifier.padding(bottom = 16.dp)
        )
    }
}
