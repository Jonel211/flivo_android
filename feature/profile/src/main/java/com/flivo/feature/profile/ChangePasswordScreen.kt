package com.flivo.feature.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Key
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.flivo.core.data.PasswordRules
import com.flivo.core.designsystem.components.FiButton
import com.flivo.core.designsystem.components.FiButtonStyle
import com.flivo.core.designsystem.components.FiHeader
import com.flivo.core.designsystem.components.FiHeaderLeading
import com.flivo.core.designsystem.components.FiTextField
import com.flivo.core.designsystem.components.fiCard
import com.flivo.core.designsystem.theme.FiColors
import com.flivo.core.designsystem.theme.poppins
import com.flivo.core.network.ProfileService
import kotlinx.coroutines.launch

@Composable
fun ChangePasswordScreen(
    profileService: ProfileService,
    onBack: () -> Unit
) {
    val scope = rememberCoroutineScope()
    var current by remember { mutableStateOf("") }
    var newPin by remember { mutableStateOf("") }
    var confirmPin by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var showSuccessDialog by remember { mutableStateOf(false) }

    val pinMismatch = confirmPin.isNotEmpty() && newPin != confirmPin
    val canSave = PasswordRules.isValid(current) &&
        PasswordRules.isValid(newPin) &&
        PasswordRules.isValid(confirmPin) &&
        newPin == confirmPin &&
        !isLoading

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(FiColors.FiCanvas)
            .navigationBarsPadding()
    ) {
        FiHeader(
            title = "Cambiar contraseña",
            leading = FiHeaderLeading.BACK,
            trailingIcon = null,
            onLeading = onBack
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(top = 20.dp, bottom = 24.dp)
        ) {
            Row(
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 24.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(FiColors.FiTealSoft)
                    .padding(14.dp)
            ) {
                Icon(
                    imageVector = Icons.Outlined.Info,
                    contentDescription = null,
                    tint = FiColors.FiTeal,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = "Para cambiar tu contraseña o PIN, ingresa los siguientes datos.",
                    style = poppins(14.sp),
                    color = FiColors.FiTealDark
                )
            }

            Column(
                verticalArrangement = Arrangement.spacedBy(18.dp),
                modifier = Modifier.fiCard(padding = 20.dp, cornerRadius = 20.dp)
            ) {
                FiTextField(
                    value = current,
                    onValueChange = { current = PasswordRules.limit(it) },
                    label = "Contraseña / PIN actual",
                    placeholder = "Tu contraseña actual",
                    icon = Icons.Outlined.Lock,
                    isSecure = true,
                    keyboardType = KeyboardType.Password
                )

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    FiTextField(
                        value = newPin,
                        onValueChange = { newPin = PasswordRules.limit(it) },
                        label = "Nueva contraseña / PIN",
                        placeholder = "6 caracteres",
                        icon = Icons.Outlined.Key,
                        isSecure = true,
                        keyboardType = KeyboardType.Password
                    )
                    Text(
                        text = "Debe tener exactamente 6 caracteres.",
                        style = poppins(12.sp),
                        color = if (newPin.isEmpty() || PasswordRules.isValid(newPin)) FiColors.FiTextTertiary else FiColors.FiWarning
                    )
                }

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    FiTextField(
                        value = confirmPin,
                        onValueChange = { confirmPin = PasswordRules.limit(it) },
                        label = "Confirmar contraseña / PIN",
                        placeholder = "Repite la nueva contraseña",
                        icon = Icons.Outlined.Key,
                        isSecure = true,
                        keyboardType = KeyboardType.Password
                    )
                    if (pinMismatch) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.ErrorOutline,
                                contentDescription = null,
                                tint = FiColors.FiDanger,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = "Las contraseñas no coinciden",
                                style = poppins(12.sp),
                                color = FiColors.FiDanger
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(28.dp))

            FiButton(
                title = if (isLoading) "Guardando..." else "Guardar",
                style = FiButtonStyle.ACCENT,
                isEnabled = canSave,
                onClick = {
                    scope.launch {
                        isLoading = true
                        errorMessage = null
                        try {
                            profileService.changePassword(currentPassword = current, newPassword = newPin)
                            showSuccessDialog = true
                        } catch (e: Exception) {
                            errorMessage = e.message ?: "No se pudo actualizar la contraseña."
                        } finally {
                            isLoading = false
                        }
                    }
                }
            )
        }
    }

    if (showSuccessDialog) {
        AlertDialog(
            onDismissRequest = {
                showSuccessDialog = false
                onBack()
            },
            title = { Text("Contraseña actualizada", style = poppins(17.sp)) },
            text = { Text("Usa tu nueva contraseña la próxima vez que ingreses.", style = poppins(14.sp)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        showSuccessDialog = false
                        onBack()
                    }
                ) {
                    Text("Aceptar", color = FiColors.FiTeal)
                }
            }
        )
    }

    if (errorMessage != null) {
        AlertDialog(
            onDismissRequest = { errorMessage = null },
            title = { Text("Error", style = poppins(17.sp)) },
            text = { Text(errorMessage.orEmpty(), style = poppins(14.sp)) },
            confirmButton = {
                TextButton(onClick = { errorMessage = null }) {
                    Text("Aceptar", color = FiColors.FiTeal)
                }
            }
        )
    }
}
