package com.flivo.feature.auth

import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Phone
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.flivo.core.data.ProfileStore
import com.flivo.core.designsystem.components.FiButton
import com.flivo.core.designsystem.components.FiTextField
import com.flivo.core.designsystem.theme.FiColors
import com.flivo.core.designsystem.theme.poppins
import com.flivo.core.network.AuthService
import kotlinx.coroutines.launch

@Composable
fun LoginContent(
    authService: AuthService,
    profileStore: ProfileStore,
    onLoginSuccess: () -> Unit,
    onSwitchToRegister: () -> Unit,
    onSwitchToRecoverPassword: () -> Unit,
    onDismiss: () -> Unit
) {
    val scope = rememberCoroutineScope()
    var phone by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    val canSubmit = phone.length == 9 && password.length == 6 && !isLoading

    Column(modifier = Modifier.fillMaxWidth()) {
        SheetBackRow(onBack = onDismiss)

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 28.dp)
                .padding(top = 12.dp, bottom = 32.dp)
        ) {
            AuthTitle(
                title = "¡Ingresa ya!",
                subtitle = "Revisa tus fiados y pagos en un solo lugar"
            )
            Spacer(modifier = Modifier.height(24.dp))

            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                FiTextField(
                    value = phone,
                    onValueChange = { newVal ->
                        phone = newVal.filter { it.isDigit() }.take(9)
                    },
                    label = "Teléfono",
                    placeholder = "999 999 999",
                    icon = Icons.Outlined.Phone,
                    keyboardType = KeyboardType.Phone
                )

                FiTextField(
                    value = password,
                    onValueChange = { newVal ->
                        password = newVal.take(6)
                    },
                    label = "Contraseña",
                    placeholder = "6 dígitos",
                    icon = Icons.Outlined.Lock,
                    isSecure = true,
                    keyboardType = KeyboardType.Password
                )
            }

            if (errorMessage != null) {
                Text(
                    text = errorMessage.orEmpty(),
                    style = poppins(12.sp),
                    color = FiColors.FiDanger,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp)
                )
            }

            Box(
                contentAlignment = Alignment.CenterEnd,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 14.dp)
            ) {
                Text(
                    text = "¿Olvidaste tu contraseña?",
                    style = poppins(14.sp, FontWeight.Medium),
                    color = FiColors.FiTeal,
                    modifier = Modifier.clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = onSwitchToRecoverPassword
                    )
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            FiButton(
                title = if (isLoading) "Ingresando..." else "Ver mi cuenta",
                isEnabled = canSubmit,
                onClick = {
                    scope.launch {
                        isLoading = true
                        errorMessage = null
                        try {
                            authService.login(
                                identificador = phone.filter { it.isDigit() },
                                password = password,
                                rol = "cliente"
                            )
                            profileStore.reload()
                            onLoginSuccess()
                        } catch (e: Exception) {
                            errorMessage = e.message ?: "Error al iniciar sesión."
                        } finally {
                            isLoading = false
                        }
                    }
                }
            )

            Spacer(modifier = Modifier.height(20.dp))

            AuthFooterLink(
                prompt = "¿No tienes una cuenta?",
                link = "Crear cuenta",
                onClick = onSwitchToRegister
            )
        }
    }
}
