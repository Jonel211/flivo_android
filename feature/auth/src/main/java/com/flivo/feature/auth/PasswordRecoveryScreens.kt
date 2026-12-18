package com.flivo.feature.auth

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Phone
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.flivo.core.designsystem.components.FiButton
import com.flivo.core.designsystem.components.FiTextField
import com.flivo.core.designsystem.components.OtpField
import com.flivo.core.designsystem.components.StepIndicator
import com.flivo.core.designsystem.theme.FiColors
import com.flivo.core.designsystem.theme.poppins

@Composable
fun RecoverPasswordContent(
    onSwitchToVerifyCode: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var phone by remember { mutableStateOf("") }

    Column(modifier = Modifier.fillMaxWidth()) {
        SheetBackRow(onBack = onDismiss)

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 28.dp)
                .padding(top = 8.dp, bottom = 32.dp)
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 24.dp)
            ) {
                StepIndicator(current = 1)
            }

            AuthTitle(
                title = "¡No te preocupes!",
                subtitle = "En Flivo no pierdes nada. Ingresa tu número de teléfono y te enviaremos un código de validación."
            )
            Spacer(modifier = Modifier.height(24.dp))

            FiTextField(
                value = phone,
                onValueChange = { newVal ->
                    phone = newVal.filter { it.isDigit() }.take(9)
                },
                label = "Número de teléfono",
                placeholder = "999 999 999",
                icon = Icons.Outlined.Phone,
                keyboardType = KeyboardType.Phone
            )

            Spacer(modifier = Modifier.height(28.dp))

            FiButton(
                title = "Enviar código",
                isEnabled = phone.length == 9,
                onClick = { onSwitchToVerifyCode(phone) }
            )
        }
    }
}

@Composable
fun VerifyCodeContent(
    onSwitchToNewPassword: () -> Unit,
    onDismiss: () -> Unit
) {
    var code by remember { mutableStateOf("") }

    Column(modifier = Modifier.fillMaxWidth()) {
        SheetBackRow(onBack = onDismiss)

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 28.dp)
                .padding(top = 8.dp, bottom = 32.dp)
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 24.dp)
            ) {
                StepIndicator(current = 2)
            }

            AuthTitle(
                title = "Ingresa el código",
                subtitle = "Flivo te ha enviado un código, revisa tu bandeja de mensajes."
            )
            Spacer(modifier = Modifier.height(24.dp))

            OtpField(
                code = code,
                onCodeChange = { code = it }
            )

            Row(
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 16.dp)
            ) {
                Icon(
                    imageVector = Icons.Outlined.Info,
                    contentDescription = null,
                    tint = FiColors.FiTextSecondary,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.size(6.dp))
                Text(
                    text = "El código es de un solo uso",
                    style = poppins(13.sp),
                    color = FiColors.FiTextSecondary
                )
            }

            Spacer(modifier = Modifier.height(28.dp))

            FiButton(
                title = "Verificar",
                isEnabled = code.length == 6,
                onClick = onSwitchToNewPassword
            )
        }
    }
}

@Composable
fun NewPasswordContent(
    onSwitchToLogin: () -> Unit,
    onDismiss: () -> Unit
) {
    var password by remember { mutableStateOf("") }
    var confirm by remember { mutableStateOf("") }
    val isValid = password.length == 6 && password == confirm

    Column(modifier = Modifier.fillMaxWidth()) {
        SheetBackRow(onBack = onDismiss)

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 28.dp)
                .padding(top = 8.dp, bottom = 32.dp)
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 24.dp)
            ) {
                StepIndicator(current = 3)
            }

            AuthTitle(
                title = "¡Actualiza tu contraseña!",
                subtitle = "Elige una contraseña que no hayas usado antes."
            )
            Spacer(modifier = Modifier.height(24.dp))

            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                FiTextField(
                    value = password,
                    onValueChange = { password = it.take(6) },
                    label = "Nueva contraseña",
                    placeholder = "Máximo 6 caracteres",
                    icon = Icons.Outlined.Lock,
                    isSecure = true,
                    keyboardType = KeyboardType.Password
                )

                FiTextField(
                    value = confirm,
                    onValueChange = { confirm = it.take(6) },
                    label = "Confirmar nueva contraseña",
                    placeholder = "Repite tu contraseña",
                    icon = Icons.Outlined.Lock,
                    isSecure = true,
                    keyboardType = KeyboardType.Password
                )
            }

            Spacer(modifier = Modifier.height(28.dp))

            FiButton(
                title = "Actualizar contraseña",
                isEnabled = isValid,
                onClick = onSwitchToLogin
            )
        }
    }
}
