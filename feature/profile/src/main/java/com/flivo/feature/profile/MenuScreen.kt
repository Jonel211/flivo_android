package com.flivo.feature.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.flivo.core.data.DebtsStore
import com.flivo.core.data.PaymentsStore
import com.flivo.core.data.ProfileStore
import com.flivo.core.designsystem.components.FiButton
import com.flivo.core.designsystem.components.FiButtonStyle
import com.flivo.core.designsystem.components.FiDivider
import com.flivo.core.designsystem.components.FiHeader
import com.flivo.core.designsystem.components.FiHeaderLeading
import com.flivo.core.designsystem.components.GroupLabel
import com.flivo.core.designsystem.components.IconTile
import com.flivo.core.designsystem.components.fiCard
import com.flivo.core.designsystem.theme.FiColors
import com.flivo.core.designsystem.theme.poppins
import com.flivo.core.network.AuthService
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MenuScreen(
    authService: AuthService,
    profileStore: ProfileStore,
    debtsStore: DebtsStore,
    paymentsStore: PaymentsStore,
    appVersion: String,
    onBack: () -> Unit,
    onGoToProfileTab: () -> Unit,
    onChangePassword: () -> Unit,
    onHelp: () -> Unit,
    onAbout: () -> Unit,
    onTerms: () -> Unit,
    onPrivacy: () -> Unit,
    onLoggedOut: () -> Unit
) {
    val profileState by profileStore.state.collectAsStateWithLifecycle()
    var isConfirmingLogout by remember { mutableStateOf(false) }
    var isShowingShareSheet by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(FiColors.FiCanvas)
            .navigationBarsPadding()
    ) {
        FiHeader(
            title = "Menú",
            leading = FiHeaderLeading.BACK,
            trailingIcon = null,
            onLeading = onBack
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(top = 20.dp)
        ) {
            // Tarjeta de perfil clickeable
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                modifier = Modifier
                    .padding(bottom = 24.dp)
                    .fiCard()
                    .clickable(onClick = onGoToProfileTab)
            ) {
                ProfileAvatarView(
                    photo = profileState.photoBitmap,
                    initials = profileState.profile.initials,
                    size = 56.dp,
                    showsCameraBadge = false
                )
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = profileState.profile.fullName,
                        style = poppins(17.sp, FontWeight.SemiBold),
                        color = FiColors.FiTextPrimary
                    )
                    Text(
                        text = profileState.profile.phone,
                        style = poppins(13.sp),
                        color = FiColors.FiTextSecondary
                    )
                }
            }

            GroupLabel(title = "Seguridad", modifier = Modifier.padding(bottom = 8.dp))
            Column(
                modifier = Modifier
                    .padding(bottom = 24.dp)
                    .fiCard(padding = 0.dp)
            ) {
                MenuRowView(
                    icon = Icons.Filled.Lock,
                    title = "Cambiar contraseña",
                    onClick = onChangePassword
                )
            }

            GroupLabel(title = "Soporte", modifier = Modifier.padding(bottom = 8.dp))
            Column(
                modifier = Modifier
                    .padding(bottom = 24.dp)
                    .fiCard(padding = 0.dp)
            ) {
                MenuRowView(
                    icon = Icons.AutoMirrored.Filled.HelpOutline,
                    title = "Centro de ayuda",
                    onClick = onHelp
                )
                FiDivider(leadingInset = 64.dp)
                MenuRowView(
                    icon = Icons.Filled.Info,
                    title = "Acerca de Flivo",
                    detail = appVersion,
                    onClick = onAbout
                )
                FiDivider(leadingInset = 64.dp)
                MenuRowView(
                    icon = Icons.Filled.Share,
                    title = "Compartir aplicación",
                    onClick = { isShowingShareSheet = true }
                )
            }

            GroupLabel(title = "Legal", modifier = Modifier.padding(bottom = 8.dp))
            Column(
                modifier = Modifier
                    .padding(bottom = 24.dp)
                    .fiCard(padding = 0.dp)
            ) {
                MenuRowView(
                    icon = Icons.Filled.Description,
                    title = "Términos y condiciones",
                    onClick = onTerms
                )
                FiDivider(leadingInset = 64.dp)
                MenuRowView(
                    icon = Icons.Filled.VerifiedUser,
                    title = "Política de privacidad",
                    onClick = onPrivacy
                )
            }
        }

        FiButton(
            title = "Cerrar sesión",
            style = FiButtonStyle.ACCENT,
            icon = Icons.AutoMirrored.Filled.Logout,
            onClick = { isConfirmingLogout = true },
            modifier = Modifier
                .padding(horizontal = 20.dp)
                .padding(bottom = 16.dp)
        )

        Text(
            text = "Flivo · versión $appVersion",
            style = poppins(12.sp),
            color = FiColors.FiTextTertiary,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 12.dp)
        )
    }

    if (isShowingShareSheet) {
        ModalBottomSheet(
            onDismissRequest = { isShowingShareSheet = false },
            containerColor = Color.White
        ) {
            ShareFlivoSheetContent(onDismiss = { isShowingShareSheet = false })
        }
    }

    if (isConfirmingLogout) {
        AlertDialog(
            onDismissRequest = { isConfirmingLogout = false },
            title = { Text("¿Quieres cerrar sesión?", style = poppins(17.sp, FontWeight.SemiBold)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        isConfirmingLogout = false
                        authService.logout()
                        debtsStore.resetOnLogout()
                        paymentsStore.resetOnLogout()
                        profileStore.reload()
                        onLoggedOut()
                    }
                ) {
                    Text("Cerrar sesión", color = FiColors.FiDanger, style = poppins(14.sp, FontWeight.SemiBold))
                }
            },
            dismissButton = {
                TextButton(onClick = { isConfirmingLogout = false }) {
                    Text("Cancelar", color = FiColors.FiTextSecondary)
                }
            }
        )
    }
}

@Composable
private fun MenuRowView(
    icon: ImageVector,
    title: String,
    detail: String? = null,
    onClick: () -> Unit
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 12.dp)
    ) {
        IconTile(icon = icon, size = 36.dp)
        Text(
            text = title,
            style = poppins(15.sp, FontWeight.Medium),
            color = FiColors.FiTextPrimary,
            modifier = Modifier.weight(1f)
        )
        if (detail != null) {
            Text(
                text = detail,
                style = poppins(13.sp),
                color = FiColors.FiTextSecondary
            )
        }
        Icon(
            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
            contentDescription = null,
            tint = FiColors.FiTextTertiary,
            modifier = Modifier.size(18.dp)
        )
    }
}

@Composable
private fun ShareFlivoSheetContent(onDismiss: () -> Unit) {
    val clipboard = LocalClipboardManager.current
    var copied by remember { mutableStateOf(false) }
    val link = "https://flivo.app/descargar"

    LaunchedEffect(copied) {
        if (copied) {
            delay(2000L)
            copied = false
        }
    }

    Column(
        verticalArrangement = Arrangement.spacedBy(24.dp),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .padding(bottom = 32.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(FiColors.FiTealSoft)
            ) {
                Icon(
                    imageVector = Icons.Filled.Share,
                    contentDescription = null,
                    tint = FiColors.FiTeal,
                    modifier = Modifier.size(22.dp)
                )
            }
            Column(
                verticalArrangement = Arrangement.spacedBy(3.dp),
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = "Compartir Flivo",
                    style = poppins(17.sp, FontWeight.SemiBold),
                    color = FiColors.FiTextPrimary
                )
                Text(
                    text = "Invita a clientes u otros tenderos",
                    style = poppins(13.sp),
                    color = FiColors.FiTextSecondary
                )
            }
            Icon(
                imageVector = Icons.Filled.Close,
                contentDescription = "Cerrar",
                tint = FiColors.FiTextSecondary,
                modifier = Modifier
                    .size(24.dp)
                    .clickable(onClick = onDismiss)
            )
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(FiColors.FiTealSoft.copy(alpha = 0.45f))
                .border(1.dp, FiColors.FiBorder, RoundedCornerShape(14.dp))
                .padding(16.dp)
        ) {
            Icon(
                imageVector = Icons.Filled.Link,
                contentDescription = null,
                tint = FiColors.FiTeal,
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = link,
                style = poppins(12.sp),
                color = FiColors.FiTextPrimary,
                modifier = Modifier.weight(1f)
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                modifier = Modifier.clickable {
                    clipboard.setText(AnnotatedString(link))
                    copied = true
                }
            ) {
                Icon(
                    imageVector = if (copied) Icons.Filled.Check else Icons.Filled.ContentCopy,
                    contentDescription = null,
                    tint = FiColors.FiTeal,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = if (copied) "Copiado" else "Copiar",
                    style = poppins(13.sp, FontWeight.SemiBold),
                    color = FiColors.FiTeal
                )
            }
        }
    }
}
