package com.flivo.feature.auth

import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Phone
import androidx.compose.material.icons.outlined.QrCode2
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.flivo.core.data.PasswordRules
import com.flivo.core.designsystem.components.FiButton
import com.flivo.core.designsystem.components.FiButtonStyle
import com.flivo.core.designsystem.components.FiTextField
import com.flivo.core.designsystem.theme.FiColors
import com.flivo.core.designsystem.theme.poppins
import com.flivo.core.network.AuthService
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun RegisterContent(
    authService: AuthService,
    qrCode: String? = null,
    onSwitchToLogin: () -> Unit,
    onDismiss: () -> Unit
) {
    val scope = rememberCoroutineScope()
    var phone by remember { mutableStateOf("") }
    var fullName by remember { mutableStateOf("") }
    var lastName by remember { mutableStateOf("") }
    var address by remember { mutableStateOf("") }
    var autofilledAddress by remember { mutableStateOf<String?>(null) }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }

    var lookupJob by remember { mutableStateOf<Job?>(null) }
    var isFound by remember { mutableStateOf(false) }
    var isAlreadyRegistered by remember { mutableStateOf(false) }
    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    val passwordsMismatch = confirmPassword.isNotEmpty() && password != confirmPassword
    val phoneDigits = phone.filter { it.isDigit() }
    val canSubmit = phoneDigits.length == 9 &&
        address.trim().isNotEmpty() &&
        (isFound || (qrCode != null && fullName.trim().isNotEmpty() && lastName.trim().isNotEmpty())) &&
        !isAlreadyRegistered &&
        PasswordRules.isValid(password) &&
        password == confirmPassword &&
        !isLoading

    fun handlePhoneChange(digits: String) {
        lookupJob?.cancel()
        errorMessage = null
        isAlreadyRegistered = false
        if (address == autofilledAddress) address = ""
        autofilledAddress = null
        if (isFound) {
            fullName = ""
            lastName = ""
            isFound = false
        }

        if (digits.length != 9) {
            if (qrCode == null || isFound) {
                fullName = ""
                lastName = ""
            }
            isFound = false
            return
        }

        lookupJob = scope.launch {
            delay(300L)
            try {
                val r = authService.preRegistro(telefono = digits)
                isAlreadyRegistered = r.yaRegistrado == true
                if (r.encontrado && r.nombres != null && r.apellidos != null) {
                    fullName = if (qrCode == null) "${r.nombres} ${r.apellidos}" else r.nombres.orEmpty()
                    lastName = r.apellidos.orEmpty()
                    if (address.isEmpty() && !r.direccion.isNullOrEmpty()) {
                        address = r.direccion.orEmpty()
                        autofilledAddress = r.direccion
                    }
                    isFound = true
                } else {
                    if (qrCode == null) {
                        fullName = ""
                        lastName = ""
                    }
                    isFound = false
                    errorMessage = when {
                        r.yaRegistrado == true -> "Ya tienes una cuenta. Inicia sesión."
                        qrCode == null -> "Tu tienda aún no te ha registrado. Pídele que te agregue."
                        else -> null
                    }
                }
            } catch (e: Exception) {
                if (qrCode == null) {
                    fullName = ""
                    lastName = ""
                }
                isFound = false
                errorMessage = e.message
            }
        }
    }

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
                title = "Crear tu cuenta",
                subtitle = "Empieza a ver tus notas de crédito"
            )
            Spacer(modifier = Modifier.height(20.dp))

            if (qrCode != null) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.padding(bottom = 16.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.QrCode2,
                        contentDescription = null,
                        tint = FiColors.FiTeal,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "Código QR de tienda escaneado",
                        style = poppins(13.sp, FontWeight.Medium),
                        color = FiColors.FiTeal
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                FiTextField(
                    value = phone,
                    onValueChange = { newVal ->
                        val digits = newVal.filter { it.isDigit() }.take(9)
                        phone = digits
                        handlePhoneChange(digits)
                    },
                    label = "Número de celular",
                    placeholder = "999 999 999",
                    icon = Icons.Outlined.Phone,
                    keyboardType = KeyboardType.Phone
                )

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    val nameEditable = qrCode != null && !isFound
                    FiTextField(
                        value = fullName,
                        onValueChange = { if (nameEditable) fullName = it },
                        label = if (qrCode == null) "Nombres completos" else "Nombres",
                        placeholder = if (qrCode == null) "Se completará con tu número" else "Se completará con tu número o escríbelo",
                        icon = Icons.Outlined.Person,
                        capitalization = KeyboardCapitalization.Words,
                        modifier = Modifier.alpha(if (isFound || qrCode != null) 1f else 0.6f)
                    )
                    if (isFound) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.CheckCircle,
                                contentDescription = null,
                                tint = FiColors.FiTextSecondary,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = "Datos registrados por tu tienda",
                                style = poppins(12.sp),
                                color = FiColors.FiTextSecondary
                            )
                        }
                    }
                }

                if (qrCode != null) {
                    FiTextField(
                        value = lastName,
                        onValueChange = { if (!isFound) lastName = it },
                        label = "Apellidos",
                        placeholder = "Tus apellidos",
                        icon = Icons.Outlined.Person,
                        capitalization = KeyboardCapitalization.Words,
                        modifier = Modifier.alpha(if (!isFound) 1f else 0.7f)
                    )
                }

                FiTextField(
                    value = address,
                    onValueChange = { address = it },
                    label = "Dirección",
                    placeholder = "Tu dirección",
                    icon = Icons.Outlined.LocationOn,
                    capitalization = KeyboardCapitalization.Sentences
                )

                FiTextField(
                    value = password,
                    onValueChange = { password = PasswordRules.limit(it) },
                    label = "Crear una contraseña",
                    placeholder = "Mínimo 6 caracteres",
                    icon = Icons.Outlined.Lock,
                    isSecure = true,
                    keyboardType = KeyboardType.Password
                )

                if (password.isNotEmpty() && !PasswordRules.isValid(password)) {
                    ErrorLabel("La contraseña debe tener al menos 6 caracteres")
                }

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    FiTextField(
                        value = confirmPassword,
                        onValueChange = { confirmPassword = PasswordRules.limit(it) },
                        label = "Confirmar contraseña",
                        placeholder = "Repite tu contraseña",
                        icon = Icons.Outlined.Lock,
                        isSecure = true,
                        keyboardType = KeyboardType.Password
                    )
                    if (passwordsMismatch) {
                        ErrorLabel("Las contraseñas no coinciden")
                    }
                }
            }

            if (errorMessage != null) {
                Spacer(modifier = Modifier.height(12.dp))
                ErrorLabel(errorMessage.orEmpty())
            }

            Spacer(modifier = Modifier.height(24.dp))

            FiButton(
                title = if (isLoading) "Registrando..." else "Registrarme",
                style = FiButtonStyle.ACCENT,
                isEnabled = canSubmit,
                onClick = {
                    scope.launch {
                        isLoading = true
                        errorMessage = null
                        try {
                            authService.registro(
                                telefono = phoneDigits,
                                password = password,
                                direccion = address,
                                nombres = if (qrCode == null) null else fullName,
                                apellidos = if (qrCode == null) null else lastName,
                                qrCode = qrCode
                            )
                            onSwitchToLogin()
                        } catch (e: Exception) {
                            errorMessage = e.message ?: "No se pudo completar el registro."
                        } finally {
                            isLoading = false
                        }
                    }
                }
            )

            Spacer(modifier = Modifier.height(18.dp))

            AuthFooterLink(
                prompt = "¿Ya tienes una cuenta?",
                link = "Inicia sesión",
                onClick = onSwitchToLogin
            )
        }
    }
}

@Composable
private fun ErrorLabel(text: String) {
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
            text = text,
            style = poppins(12.sp),
            color = FiColors.FiDanger
        )
    }
}
