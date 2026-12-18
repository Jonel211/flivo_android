package com.flivo.feature.auth

import android.content.Intent
import android.net.Uri
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.QrCodeScanner
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.flivo.core.data.ProfileStore
import com.flivo.core.designsystem.R
import com.flivo.core.designsystem.theme.FiColors
import com.flivo.core.designsystem.theme.poppins
import com.flivo.core.network.AuthService

sealed interface AuthSheetMode {
    data object Welcome : AuthSheetMode
    data object Login : AuthSheetMode
    data class Register(val qrCode: String? = null) : AuthSheetMode
    data object RecoverPassword : AuthSheetMode
    data class VerifyCode(val phone: String) : AuthSheetMode
    data object NewPassword : AuthSheetMode
}

private val WelcomeTeal = Color(0xFF17948C)
private val WelcomeGold = Color(0xFFE6AD40)

@Composable
fun WelcomeScreen(
    authService: AuthService,
    profileStore: ProfileStore,
    onEnterApp: () -> Unit
) {
    val context = LocalContext.current
    var sheetMode by remember { mutableStateOf<AuthSheetMode>(AuthSheetMode.Welcome) }
    var showWhatsAppDialog by remember { mutableStateOf(false) }
    var isShowingScanner by remember { mutableStateOf(false) }

    val baseBackgroundColor by animateColorAsState(
        targetValue = if (sheetMode is AuthSheetMode.Welcome) WelcomeTeal else Color.White,
        label = "WelcomeBgColor"
    )

    val headerFraction by animateFloatAsState(
        targetValue = when (sheetMode) {
            is AuthSheetMode.Welcome -> 0.45f
            is AuthSheetMode.Login -> 0.36f
            is AuthSheetMode.RecoverPassword -> 0.40f
            is AuthSheetMode.VerifyCode -> 0.40f
            is AuthSheetMode.NewPassword -> 0.36f
            is AuthSheetMode.Register -> 0.20f
        },
        animationSpec = spring(dampingRatio = 0.85f, stiffness = Spring.StiffnessMediumLow),
        label = "HeaderFraction"
    )

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(baseBackgroundColor)
    ) {
        val headerHeight = maxHeight * headerFraction

        // 1. Header con imagen de fondo y logo + WhatsApp
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(headerHeight + 16.dp)
        ) {
            Image(
                painter = painterResource(id = R.drawable.fondo_flivo),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                alignment = Alignment.TopCenter,
                modifier = Modifier.fillMaxSize()
            )

            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(start = 12.dp, end = 24.dp, top = 12.dp, bottom = 12.dp)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.logo_completo),
                    contentDescription = "Flivo",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.height(52.dp)
                )

                Spacer(modifier = Modifier.weight(1f))

                Image(
                    painter = painterResource(id = R.drawable.whatsapp),
                    contentDescription = "Soporte por WhatsApp",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .size(42.dp)
                        .clip(CircleShape)
                        .clickable { showWhatsAppDialog = true }
                )
            }
        }

        // 2. Tarjeta inferior
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = (headerHeight - 20.dp).coerceAtLeast(0.dp))
                .shadow(
                    elevation = 10.dp,
                    shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
                )
                .clip(RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp))
                .background(if (sheetMode is AuthSheetMode.Welcome) WelcomeTeal else Color.White)
                .navigationBarsPadding()
        ) {
            if (sheetMode !is AuthSheetMode.Welcome) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 10.dp, bottom = 6.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .width(38.dp)
                            .height(5.dp)
                            .clip(CircleShape)
                            .background(Color.Gray.copy(alpha = 0.3f))
                    )
                }
            }

            when (val mode = sheetMode) {
                is AuthSheetMode.Welcome -> {
                    WelcomeSheetContent(
                        onLogin = { sheetMode = AuthSheetMode.Login },
                        onRegister = { sheetMode = AuthSheetMode.Register(qrCode = null) },
                        onOpenScanner = { isShowingScanner = true }
                    )
                }
                is AuthSheetMode.Login -> {
                    LoginContent(
                        authService = authService,
                        profileStore = profileStore,
                        onLoginSuccess = onEnterApp,
                        onSwitchToRegister = { sheetMode = AuthSheetMode.Register(qrCode = null) },
                        onSwitchToRecoverPassword = { sheetMode = AuthSheetMode.RecoverPassword },
                        onDismiss = { sheetMode = AuthSheetMode.Welcome }
                    )
                }
                is AuthSheetMode.Register -> {
                    RegisterContent(
                        authService = authService,
                        qrCode = mode.qrCode,
                        onSwitchToLogin = { sheetMode = AuthSheetMode.Login },
                        onDismiss = { sheetMode = AuthSheetMode.Welcome }
                    )
                }
                is AuthSheetMode.RecoverPassword -> {
                    RecoverPasswordContent(
                        onSwitchToVerifyCode = { phone -> sheetMode = AuthSheetMode.VerifyCode(phone) },
                        onDismiss = { sheetMode = AuthSheetMode.Login }
                    )
                }
                is AuthSheetMode.VerifyCode -> {
                    VerifyCodeContent(
                        onSwitchToNewPassword = { sheetMode = AuthSheetMode.NewPassword },
                        onDismiss = { sheetMode = AuthSheetMode.RecoverPassword }
                    )
                }
                is AuthSheetMode.NewPassword -> {
                    NewPasswordContent(
                        onSwitchToLogin = { sheetMode = AuthSheetMode.Login },
                        onDismiss = { sheetMode = AuthSheetMode.VerifyCode("") }
                    )
                }
            }
        }
    }

    if (isShowingScanner) {
        QrScannerSheet(
            onDismiss = { isShowingScanner = false },
            onNavigateToRegister = { code ->
                isShowingScanner = false
                sheetMode = AuthSheetMode.Register(qrCode = code)
            }
        )
    }

    if (showWhatsAppDialog) {
        AlertDialog(
            onDismissRequest = { showWhatsAppDialog = false },
            title = { Text("Soporte por WhatsApp", style = poppins(17.sp, FontWeight.SemiBold)) },
            text = {
                Text(
                    "¿Deseas abrir la aplicación de WhatsApp para contactar a soporte?",
                    style = poppins(14.sp)
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showWhatsAppDialog = false
                        val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://wa.me/+51999999999"))
                        runCatching { context.startActivity(intent) }
                    }
                ) {
                    Text("Abrir WhatsApp", color = FiColors.FiTeal, style = poppins(14.sp, FontWeight.SemiBold))
                }
            },
            dismissButton = {
                TextButton(onClick = { showWhatsAppDialog = false }) {
                    Text("Cancelar", color = FiColors.FiTextSecondary, style = poppins(14.sp))
                }
            }
        )
    }
}

@Composable
private fun WelcomeSheetContent(
    onLogin: () -> Unit,
    onRegister: () -> Unit,
    onOpenScanner: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 32.dp)
            .padding(top = 28.dp, bottom = 24.dp)
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 500.dp)
        ) {
            // Bloque superior: Título
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "BIENVENIDO",
                    style = poppins(28.sp, FontWeight.Bold),
                    color = Color.White
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "¡Nos alegra tenerte por aquí!",
                    style = poppins(16.sp, FontWeight.Medium),
                    color = Color.White.copy(alpha = 0.9f)
                )
            }

            // Bloque central: Botones
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.fillMaxWidth()
            ) {
                Button(
                    onClick = onLogin,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = WelcomeGold),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                ) {
                    Text(
                        text = "Inicia sesión",
                        style = poppins(16.sp, FontWeight.Bold),
                        color = Color.White
                    )
                }

                Spacer(modifier = Modifier.height(22.dp))

                Text(
                    text = "¿No tienes cuenta?",
                    style = poppins(14.sp, FontWeight.Bold),
                    color = Color.White
                )

                Spacer(modifier = Modifier.height(12.dp))

                Button(
                    onClick = onRegister,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = WelcomeGold),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                ) {
                    Text(
                        text = "Registrate",
                        style = poppins(16.sp, FontWeight.Bold),
                        color = Color.White
                    )
                }
            }

            // Bloque inferior: Escáner QR
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier
                    .padding(bottom = 8.dp)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = onOpenScanner
                    )
            ) {
                Icon(
                    imageVector = Icons.Outlined.QrCodeScanner,
                    contentDescription = "Escanear QR del Tendero",
                    tint = Color.Black,
                    modifier = Modifier.size(72.dp)
                )
                Text(
                    text = "Escanear QR del Tendero",
                    style = poppins(16.sp, FontWeight.Medium),
                    color = Color.White
                )
            }
        }
    }
}