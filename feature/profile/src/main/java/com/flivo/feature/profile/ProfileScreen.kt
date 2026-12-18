package com.flivo.feature.profile

import android.graphics.BitmapFactory
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.outlined.Badge
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Phone
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.flivo.core.data.ProfileStore
import com.flivo.core.designsystem.components.FiDivider
import com.flivo.core.designsystem.components.FiHeader
import com.flivo.core.designsystem.components.GroupLabel
import com.flivo.core.designsystem.components.IconTile
import com.flivo.core.designsystem.components.fiCard
import com.flivo.core.designsystem.theme.FiColors
import com.flivo.core.designsystem.theme.poppins
import com.flivo.core.network.SummaryService
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun ProfileScreen(
    profileStore: ProfileStore,
    summaryService: SummaryService,
    onOpenMenu: () -> Unit,
    onEditProfile: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val state by profileStore.state.collectAsStateWithLifecycle()

    var isChoosingPhoto by remember { mutableStateOf(false) }
    var hasLoadedOnce by remember { mutableStateOf(false) }

    val galleryLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            val bitmap = runCatching {
                context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it) }
            }.getOrNull()
            if (bitmap != null) {
                scope.launch { profileStore.uploadPhotoToBackend(bitmap) }
            }
        }
    }

    val cameraLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.TakePicturePreview()
    ) { bitmap ->
        if (bitmap != null) {
            scope.launch { profileStore.uploadPhotoToBackend(bitmap) }
        }
    }

    LaunchedEffect(Unit) {
        if (!hasLoadedOnce) {
            profileStore.refreshFromBackend()
            runCatching { summaryService.fetchMySummary() }.getOrNull()?.let { summary ->
                profileStore.updateScoring(summary.score, summary.category)
            }
            hasLoadedOnce = true
        }
    }

    LaunchedEffect(state.successBannerMessage) {
        if (state.successBannerMessage != null) {
            delay(2500L)
            profileStore.clearBanners()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(FiColors.FiCanvas)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            FiHeader(
                title = "Perfil",
                trailingIcon = Icons.Outlined.Edit,
                trailingLabel = "Editar perfil",
                onLeading = onOpenMenu,
                onTrailing = onEditProfile
            )

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp)
                    .padding(top = 20.dp, bottom = 24.dp)
            ) {
                // Tarjeta de perfil
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 28.dp)
                        .shadow(4.dp, RoundedCornerShape(20.dp))
                        .clip(RoundedCornerShape(20.dp))
                        .background(Color.White)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(90.dp)
                            .background(Brush.verticalGradient(listOf(FiColors.FiTealSoft, Color.White)))
                    )

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 24.dp)
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .padding(bottom = 10.dp)
                                .clickable(enabled = !state.isUploading) { isChoosingPhoto = true }
                        ) {
                            ProfileAvatarView(
                                photo = state.photoBitmap,
                                initials = state.profile.initials,
                                size = 92.dp
                            )
                            if (state.isUploading) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier
                                        .size(92.dp)
                                        .clip(CircleShape)
                                        .background(Color.Black.copy(alpha = 0.4f))
                                ) {
                                    CircularProgressIndicator(color = Color.White, strokeWidth = 2.dp)
                                }
                            }
                        }

                        Text(
                            text = state.profile.fullName,
                            style = poppins(21.sp, FontWeight.SemiBold),
                            color = FiColors.FiTextPrimary
                        )
                        Text(
                            text = state.profile.phone,
                            style = poppins(14.sp),
                            color = FiColors.FiTextSecondary
                        )
                    }
                }

                GroupLabel(
                    title = "Información personal",
                    modifier = Modifier.padding(bottom = 8.dp)
                )

                Column(
                    modifier = Modifier
                        .padding(bottom = 24.dp)
                        .fiCard(padding = 0.dp)
                ) {
                    ProfileRow(
                        icon = Icons.Outlined.Person,
                        title = "Nombres",
                        value = state.profile.firstName,
                        onClick = onEditProfile
                    )
                    FiDivider(leadingInset = 64.dp)
                    ProfileRow(
                        icon = Icons.Outlined.Badge,
                        title = "Apellidos",
                        value = state.profile.lastName,
                        onClick = onEditProfile
                    )
                    FiDivider(leadingInset = 64.dp)
                    ProfileRow(
                        icon = Icons.Outlined.LocationOn,
                        title = "Dirección",
                        value = state.profile.address ?: "Agregar dirección",
                        isPlaceholder = state.profile.address == null,
                        onClick = onEditProfile
                    )
                }

                GroupLabel(
                    title = "Contacto",
                    modifier = Modifier.padding(bottom = 8.dp)
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    modifier = Modifier
                        .fiCard(padding = 0.dp)
                        .padding(horizontal = 14.dp, vertical = 12.dp)
                ) {
                    IconTile(icon = Icons.Outlined.Phone, size = 36.dp)
                    Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                        Text(
                            text = "Teléfono",
                            style = poppins(12.sp),
                            color = FiColors.FiTextSecondary
                        )
                        Text(
                            text = state.profile.phone,
                            style = poppins(15.sp, FontWeight.Medium),
                            color = FiColors.FiTextPrimary
                        )
                    }
                }
            }
        }

        AnimatedVisibility(
            visible = state.successBannerMessage != null,
            enter = slideInVertically { it } + fadeIn(),
            exit = slideOutVertically { it } + fadeOut(),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 20.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier
                    .shadow(8.dp, CircleShape)
                    .clip(CircleShape)
                    .background(FiColors.FiTealDark)
                    .padding(horizontal = 18.dp, vertical = 12.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.CheckCircle,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = state.successBannerMessage.orEmpty(),
                    style = poppins(14.sp, FontWeight.SemiBold),
                    color = Color.White
                )
            }
        }
    }

    if (isChoosingPhoto) {
        AlertDialog(
            onDismissRequest = { isChoosingPhoto = false },
            title = { Text("Foto de perfil", style = poppins(17.sp, FontWeight.SemiBold)) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    TextButton(
                        onClick = {
                            isChoosingPhoto = false
                            galleryLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        }
                    ) {
                        Text("Elegir de la galería", color = FiColors.FiTeal, style = poppins(15.sp, FontWeight.Medium))
                    }
                    TextButton(
                        onClick = {
                            isChoosingPhoto = false
                            cameraLauncher.launch(null)
                        }
                    ) {
                        Text("Tomar foto", color = FiColors.FiTeal, style = poppins(15.sp, FontWeight.Medium))
                    }
                    if (state.photoBitmap != null) {
                        TextButton(
                            onClick = {
                                isChoosingPhoto = false
                                profileStore.setPhoto(null)
                            }
                        ) {
                            Text("Eliminar foto", color = FiColors.FiDanger, style = poppins(15.sp, FontWeight.Medium))
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { isChoosingPhoto = false }) {
                    Text("Cancelar", color = FiColors.FiTextSecondary)
                }
            }
        )
    }
}

@Composable
private fun ProfileRow(
    icon: ImageVector,
    title: String,
    value: String,
    isPlaceholder: Boolean = false,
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
            style = poppins(15.sp),
            color = FiColors.FiTextSecondary
        )
        Spacer(modifier = Modifier.weight(1f))
        Text(
            text = value,
            style = poppins(15.sp, if (isPlaceholder) FontWeight.Normal else FontWeight.SemiBold),
            color = if (isPlaceholder) FiColors.FiTextTertiary else FiColors.FiTextPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Icon(
            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
            contentDescription = null,
            tint = FiColors.FiTextTertiary,
            modifier = Modifier.size(18.dp)
        )
    }
}
