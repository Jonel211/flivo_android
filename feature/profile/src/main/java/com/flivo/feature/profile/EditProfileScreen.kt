package com.flivo.feature.profile

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.outlined.Badge
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Phone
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.flivo.core.data.ProfileStore
import com.flivo.core.designsystem.components.FiButton
import com.flivo.core.designsystem.components.FiButtonStyle
import com.flivo.core.designsystem.components.FiHeader
import com.flivo.core.designsystem.components.FiHeaderLeading
import com.flivo.core.designsystem.components.FiTextField
import com.flivo.core.designsystem.components.fiCard
import com.flivo.core.designsystem.theme.FiColors
import com.flivo.core.designsystem.theme.poppins
import com.flivo.core.model.UserProfile
import com.flivo.core.network.ProfileService
import kotlinx.coroutines.launch

@Composable
fun EditProfileScreen(
    profileStore: ProfileStore,
    profileService: ProfileService,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val state by profileStore.state.collectAsStateWithLifecycle()

    var firstName by remember(state.profile.firstName) { mutableStateOf(state.profile.firstName) }
    var lastName by remember(state.profile.lastName) { mutableStateOf(state.profile.lastName) }
    var address by remember(state.profile.address) { mutableStateOf(state.profile.address.orEmpty()) }
    var photo by remember { mutableStateOf<Bitmap?>(state.photoBitmap) }
    var didChangePhoto by remember { mutableStateOf(false) }
    var isChoosingPhoto by remember { mutableStateOf(false) }
    var isSaving by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    val galleryLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            val bitmap = runCatching {
                context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it) }
            }.getOrNull()
            if (bitmap != null) {
                photo = bitmap
                didChangePhoto = true
            }
        }
    }

    val cameraLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.TakePicturePreview()
    ) { bitmap ->
        if (bitmap != null) {
            photo = bitmap
            didChangePhoto = true
        }
    }

    val draftInitials = remember(firstName, lastName, state.profile.phone) {
        UserProfile(firstName, lastName, state.profile.phone).initials
    }
    val isValid = firstName.trim().length in 1..100 && lastName.trim().length in 1..100
    val hasChanges = didChangePhoto ||
        firstName.trim() != state.profile.firstName ||
        lastName.trim() != state.profile.lastName ||
        address.trim() != state.profile.address.orEmpty()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(FiColors.FiCanvas)
            .navigationBarsPadding()
    ) {
        FiHeader(
            title = "Editar perfil",
            leading = FiHeaderLeading.BACK,
            trailingIcon = null,
            onLeading = onBack
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(top = 28.dp, bottom = 24.dp)
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 28.dp)
                    .clickable { isChoosingPhoto = true }
            ) {
                ProfileAvatarView(
                    photo = photo,
                    initials = draftInitials,
                    size = 104.dp
                )
                Text(
                    text = if (photo == null) "Agregar foto" else "Cambiar foto",
                    style = poppins(15.sp, FontWeight.SemiBold),
                    color = FiColors.FiTeal
                )
            }

            Column(
                verticalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.fiCard(padding = 20.dp, cornerRadius = 20.dp)
            ) {
                FiTextField(
                    value = firstName,
                    onValueChange = { firstName = it },
                    label = "Nombres",
                    placeholder = "Tus nombres",
                    icon = Icons.Outlined.Person,
                    capitalization = KeyboardCapitalization.Words
                )

                FiTextField(
                    value = lastName,
                    onValueChange = { lastName = it },
                    label = "Apellidos",
                    placeholder = "Tus apellidos",
                    icon = Icons.Outlined.Badge,
                    capitalization = KeyboardCapitalization.Words
                )

                FiTextField(
                    value = address,
                    onValueChange = { address = it },
                    label = "Dirección",
                    placeholder = "Tu dirección (ej. Av. España 123)",
                    icon = Icons.Outlined.LocationOn,
                    capitalization = KeyboardCapitalization.Sentences
                )

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Teléfono",
                        style = poppins(14.sp, FontWeight.Medium),
                        color = FiColors.FiTextPrimary
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(FiColors.FiDivider)
                            .padding(horizontal = 14.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Phone,
                            contentDescription = null,
                            tint = FiColors.FiTextTertiary,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = state.profile.phone,
                            style = poppins(15.sp),
                            color = FiColors.FiTextTertiary,
                            modifier = Modifier.weight(1f)
                        )
                        Icon(
                            imageVector = Icons.Outlined.Lock,
                            contentDescription = null,
                            tint = FiColors.FiTextTertiary,
                            modifier = Modifier.size(15.dp)
                        )
                    }
                    Text(
                        text = "Tu número está verificado y no se puede cambiar desde aquí.",
                        style = poppins(12.sp),
                        color = FiColors.FiTextTertiary
                    )
                }
            }

            if (errorMessage != null) {
                Text(
                    text = errorMessage.orEmpty(),
                    style = poppins(12.sp),
                    color = FiColors.FiDanger,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 16.dp)
                )
            }

            Spacer(modifier = Modifier.height(28.dp))

            FiButton(
                title = if (isSaving) "Guardando..." else "Guardar cambios",
                style = FiButtonStyle.ACCENT,
                isEnabled = isValid && hasChanges && !isSaving,
                onClick = {
                    scope.launch {
                        isSaving = true
                        errorMessage = null
                        try {
                            val updated = profileService.updateProfile(
                                nombres = firstName.trim(),
                                apellidos = lastName.trim(),
                                direccion = address.trim()
                            )
                            profileStore.update(
                                firstName = updated.nombres,
                                lastName = updated.apellidos,
                                address = updated.direccion.orEmpty()
                            )
                            if (didChangePhoto) {
                                val selected = photo
                                if (selected != null) {
                                    profileStore.uploadPhotoToBackend(selected)
                                } else {
                                    profileStore.setPhoto(null)
                                }
                            }
                            onBack()
                        } catch (e: Exception) {
                            errorMessage = e.message ?: "No se pudieron guardar los cambios."
                        } finally {
                            isSaving = false
                        }
                    }
                }
            )
        }
    }

    if (isChoosingPhoto) {
        AlertDialog(
            onDismissRequest = { isChoosingPhoto = false },
            title = { Text("Foto de perfil", style = poppins(17.sp, FontWeight.SemiBold)) },
            text = {
                Column {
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
                    if (photo != null) {
                        TextButton(
                            onClick = {
                                isChoosingPhoto = false
                                photo = null
                                didChangePhoto = true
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
